package cozy.scaffold

import cozy.config.CozyProjectYamlConfig
import cozy.runtime.CozyRuntime
import io.circe.{Json, JsonObject}
import io.circe.parser.parse
import java.io.{ByteArrayInputStream, IOException, InputStream}
import java.net.URI
import java.nio.{ByteBuffer, ByteOrder}
import java.nio.channels.Channels
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, InvalidPathException, LinkOption, OpenOption, Path, Paths, StandardOpenOption}
import java.nio.file.attribute.{PosixFileAttributeView, PosixFilePermissions}
import java.security.MessageDigest
import java.util.{HexFormat, Locale}
import java.util.zip.ZipInputStream
import org.commonmark.node.{AbstractVisitor, Image, Link, LinkReferenceDefinition}
import org.commonmark.parser.Parser
import org.goldenport.RAISE
import scala.collection.JavaConverters._
import scala.collection.mutable.ArrayBuffer
import scala.util.Try
import scala.util.control.NonFatal

private[cozy] object CozyScaffoldAiBundle {
  final case class Selection(archive: Path, sha256: String, configPath: Option[Path])

  final class Installation private[CozyScaffoldAiBundle] (root: Path, files: Vector[InstallFile]) {
    def destinations: Vector[Path] = files.map(file => root.resolve(file.relative))

    def install(): Unit = {
      val createdfiles = ArrayBuffer.empty[Path]
      val createddirs = ArrayBuffer.empty[Path]
      try {
        files.foreach { file =>
          val path = root.resolve(file.relative)
          if (!_reuse(path, file)) {
            val parents = _ancestors(path).dropRight(1)
            _require_directories(parents)
            parents.filterNot(_exists).foreach { directory =>
              Files.createDirectory(directory)
              createddirs += directory
            }
            _require_directories(parents)
            val modes = PosixFilePermissions.fromString(file.permissions)
            val options = Set[OpenOption](StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS)
            val channel = Files.newByteChannel(path, options.asJava, PosixFilePermissions.asFileAttribute(modes))
            createdfiles += path
            val output = Channels.newOutputStream(channel)
            try output.write(file.bytes)
            finally output.close()
            _require_directories(parents)
            val attributes = Option(Files.getFileAttributeView(path, classOf[PosixFileAttributeView], LinkOption.NOFOLLOW_LINKS))
              .getOrElse(_invalid(s"Destination needs POSIX file permissions: $path"))
            attributes.setPermissions(modes)
            if (!_reuse(path, file))
              _invalid(s"Installed file is no longer available: $path")
          }
        }
      } catch {
        case NonFatal(error) =>
          (createdfiles.reverseIterator ++ createddirs.reverseIterator).foreach { path =>
            try {
              _require_directories(_ancestors(path).dropRight(1))
              Files.deleteIfExists(path)
            } catch {
              case NonFatal(cleanup) => error.addSuppressed(cleanup)
            }
          }
          error match {
            case io: IOException => _invalid(s"Cannot install files: ${io.getMessage}")
            case other => throw other
          }
      }
    }
  }

  private final case class ManifestFile(relative: Path, digest: String, mode: String)
  private final case class InstallFile(relative: Path, bytes: Array[Byte], permissions: String, executable: Boolean)

  private val _schema = "takumi.project-ai-bundle.v1"
  private val _bundle_id = "takumi-project-ai"
  private val _bundle_version = "0.1.0-dev.1"
  private val _producer = "textus-toolchain-runner"
  private val _contract = "p97-03-v1"
  private val _workflow_version = "0.1.1-SNAPSHOT"
  private val _wrapper = "scripts/takumi/run-workflow.sh"
  private val _receipt = ".cozy/ai-bundle.json"
  private val _skills = Vector("sm-delegate-task", "sm-goal-phase", "sm-goal-task",
    "sm-repository-sync", "sm-review-fix", "sm-split-phase", "sm-test-fix")
  private val _agent_names = Vector("analysis", "chat_waiter", "design", "implementation", "repair", "review")
    .map(name => s"sm_workflow_$name.toml")
  private val _skill_support = Set(
    ".agents/skills/sm-goal-phase/cost-role-mapping.json",
    ".agents/skills/sm-goal-phase/dispatch-mappings.json"
  )
  private val _support_files = Set(".agents/RULE.md", ".agents/install-sm-workflow.py",
    ".agents/sm-workflow-metals-bridge.py", ".agents/scripts/goal-phase-dispatch.py",
    ".agents/scripts/migrate-runtime-caller-format.py", ".agents/scripts/native-goal-authority.py",
    ".agents/scripts/native-goal-command.py")
  private val _fixed_paths = Map(
    "AGENTS.md" -> "project-instructions",
    ".codex/config.toml" -> "codex-config",
    ".codex/rules/takumi.rules" -> "codex-rule",
    _wrapper -> "workflow-wrapper"
  ) ++ _skills.map(skill => s".agents/skills/$skill/SKILL.md" -> "skill") ++
    _skill_support.iterator.map(_ -> "skill") ++
    Vector(".agents", ".codex").flatMap(base => _agent_names.map(name => s"$base/agents/$name" -> "agent")) ++
    _support_files.iterator.map(_ -> "supporting-file")
  private val _required_paths = _fixed_paths.keySet ++ Set("rules/RULE.md", "rules/AGENT.md",
    ".agents/docs/spec/label-driven-test-selection.md",
    ".agents/docs/spec/normal-typed-sbt-validation.md",
    ".agents/docs/spec/development-mode-validation.md")
  private val _maximum_archive_bytes = 16 * 1024 * 1024
  private val _maximum_payload_bytes = 32 * 1024 * 1024
  private val _maximum_entries = 512

  def requested(args: List[String]): Boolean = {
    val options = args.zipWithIndex.collect {
      case (argument, index) if argument == "--ai" || argument.startsWith("--ai=") => argument -> index
    }
    options match {
      case Nil => false
      case ("--ai", index) :: Nil if args.lift(index + 1).forall(_.startsWith("-")) => true
      case _ => _invalid("Use --ai once as a standalone switch")
    }
  }

  def select(args: List[String], configPath: Option[Path], config: CozyProjectYamlConfig.Config): Selection = {
    val archive = _option(args, "ai-bundle")
    val pin = _option(args, "ai-bundle-sha256")
    val (path, digest) = (archive, pin) match {
      case (Some(value), Some(hash)) => _path(CozyRuntime.cliPath(value)) -> hash
      case (None, None) =>
        (configPath, config.value("project.aiBundle.path"), config.value("project.aiBundle.sha256")) match {
          case (Some(file), Some(value), Some(hash)) => _path(file.getParent.resolve(value).normalize()) -> hash
          case _ => _invalid("--ai requires --ai-bundle and --ai-bundle-sha256, or both project.aiBundle keys in --config")
        }
      case _ => _invalid("Supply --ai-bundle and --ai-bundle-sha256 together")
    }
    if (!_is_digest(digest))
      _invalid("Archive SHA-256 must contain 64 hexadecimal characters")
    Selection(path, digest.toLowerCase(Locale.ROOT), configPath)
  }

  private def _option(args: List[String], name: String): Option[String] = {
    val flag = "--" + name
    val values = args.zipWithIndex.collect {
      case (argument, _) if argument.startsWith(flag + "=") => argument.drop(flag.length + 1)
      case (argument, index) if argument == flag => args.lift(index + 1).filterNot(_.startsWith("-")).getOrElse("")
    }
    values match {
      case Nil => None
      case value :: Nil if value.trim.nonEmpty => Some(value)
      case _ => _invalid(s"$flag requires exactly one nonempty value")
    }
  }

  private def _path(path: => Path): Path = try path
  catch {
    case _: InvalidPathException => _invalid("Invalid archive path")
  }

  def plan(
    selection: Selection,
    root: Path,
    sources: Vector[Path],
    scaffoldFiles: Vector[Path],
    scaffoldWrites: Vector[Path],
    scaffoldDirs: Vector[Path]
  ): Installation = try {
    val files = _admit(selection)
    val protectedinputs = Vector(selection.archive) ++ selection.configPath.toVector
    val destinations = files.map(file => root.resolve(file.relative))
    scaffoldWrites.foreach { path =>
      if (protectedinputs.exists(input => _overlaps(input, path) || _aliases(input, path)))
        _invalid(s"Scaffold destination conflicts with an AI bundle input: $path")
    }
    destinations.zipWithIndex.foreach { case (path, index) =>
      val reservedfiles = scaffoldFiles ++ destinations.take(index)
      val conflict = reservedfiles.exists(other => _overlaps(path, other) || _aliases(path, other)) ||
        scaffoldDirs.exists(other => _overlaps(path, other)) ||
        (sources ++ protectedinputs).exists(other => _overlaps(path, other) || _aliases(path, other))
      if (conflict)
        _invalid(s"Destination conflicts with a scaffold path or selected input: $path")
      val parents = _ancestors(path).dropRight(1)
      _require_directories(parents)
      if (!_reuse(path, files(index))) {
        val ancestor = parents.reverseIterator.find(_exists).getOrElse {
          _invalid(s"No existing destination ancestor for $path")
        }
        if (!Files.isWritable(ancestor) || !Files.getFileStore(ancestor).supportsFileAttributeView("posix"))
          _invalid(s"Destination needs writable POSIX permissions: $ancestor")
      }
    }
    new Installation(root, files)
  } catch {
    case e: IOException => _invalid(s"Cannot preflight files: ${e.getMessage}")
    case _: UnsupportedOperationException => _invalid("Destination needs POSIX file permissions")
  }

  private def _admit(selection: Selection): Vector[InstallFile] = {
    val archive = selection.archive
    _require_directories(_ancestors(archive).dropRight(1))
    if (!Files.isRegularFile(archive, LinkOption.NOFOLLOW_LINKS))
      _invalid(s"Archive must be a readable regular file without symbolic links: $archive")
    val stream = Files.newInputStream(archive, LinkOption.NOFOLLOW_LINKS)
    val snapshot = try _read(stream, _maximum_archive_bytes)
    finally stream.close()
    if (_sha256(snapshot) != selection.sha256)
      _invalid(s"Archive SHA-256 does not match the selected pin: $archive")
    val entries = _entries(snapshot)
    val inventory = entries.toMap
    val manifest = inventory.getOrElse("manifest.json", _invalid("ZIP must contain manifest.json"))
    val (declared, wrappersha) = _manifest(manifest)
    val expected = declared.map(file => "project/" + _portable(file.relative))
    if (expected != expected.sorted || expected.distinct.size != expected.size)
      _invalid("Manifest paths must be sorted and unique")
    if (inventory.keySet != expected.toSet + "manifest.json")
      _invalid("ZIP entries do not match the manifest inventory")
    val missing = _required_paths -- declared.map(file => _portable(file.relative))
    if (missing.nonEmpty)
      _invalid(s"Manifest is missing required project assets: ${missing.toVector.sorted.mkString(", ")}")
    val files = declared.zip(expected).map { case (file, entry) =>
      val bytes = inventory(entry)
      if (_sha256(bytes) != file.digest)
        _invalid(s"File SHA-256 does not match the manifest: ${file.relative}")
      if (_portable(file.relative) == _wrapper && file.digest != wrappersha)
        _invalid("Wrapper digest does not match the Toolchain source attribution")
      val executable = file.mode == "0755"
      InstallFile(file.relative, bytes, if (executable) "rwxr-xr-x" else "rw-r--r--", executable)
    }
    _check_references(files)
    val receipt = Json.obj(
      "schemaVersion" -> Json.fromString(_schema),
      "producer" -> Json.fromString(_producer),
      "bundleId" -> Json.fromString(_bundle_id),
      "bundleVersion" -> Json.fromString(_bundle_version),
      "cozyConsumerContract" -> Json.fromString(_contract),
      "archiveSha256" -> Json.fromString(selection.sha256),
      "manifestSha256" -> Json.fromString(_sha256(manifest))
    )
    files :+ InstallFile(Paths.get(_receipt), (receipt.spaces2 + "\n").getBytes(UTF_8), "rw-r--r--", executable = false)
  }

  private def _manifest(bytes: Array[Byte]): (Vector[ManifestFile], String) = {
    val text = _utf8(bytes)
    // Circe's JSON object model does not retain duplicate keys.
    val reader = new com.fasterxml.jackson.core.JsonFactory()
      .enable(com.fasterxml.jackson.core.JsonParser.Feature.STRICT_DUPLICATE_DETECTION).createParser(text)
    try Iterator.continually(Option(reader.nextToken())).takeWhile(_.nonEmpty).foreach(_ => ())
    finally reader.close()
    val json = parse(text).fold(_ => _invalid("Malformed manifest.json"), identity)
    val manifest = _object(json, Set("schemaVersion", "bundleId", "bundleVersion", "producer",
      "compatibility", "sources", "files"), "manifest")
    val compat = _object(manifest("compatibility").get, Set("cozyConsumerContract", "smWorkflowVersion"), "compatibility")
    if (_string(manifest, "schemaVersion") != _schema || _string(manifest, "bundleId") != _bundle_id ||
        _string(manifest, "bundleVersion") != _bundle_version || _string(manifest, "producer") != _producer ||
        _string(compat, "cozyConsumerContract") != _contract || _string(compat, "smWorkflowVersion") != _workflow_version)
      _invalid(s"Incompatible release. Expected ${_producer} ${_bundle_id} ${_bundle_version} with ${_schema} and ${_contract}")
    val sourcekeys = Set("smWorkflowSkillsSha256", "smWorkflowCarSha256", "textusRulesSha256", "hostWrapperSha256")
    val sources = _object(manifest("sources").get, sourcekeys + "textusRulesRevision", "sources")
    sourcekeys.foreach(key => _manifest_digest(sources, key))
    if (!_string(sources, "textusRulesRevision").matches("[a-f0-9]{40}"))
      _invalid("Manifest sources.textusRulesRevision must be a full Git revision")
    val files = manifest("files").flatMap(_.asArray).getOrElse(_invalid("Manifest files must be an array"))
    val declared = files.map { value =>
      val fields = _object(value, Set("path", "role", "sha256", "mode"), "file")
      val path = _string(fields, "path")
      val relative = _relative(path)
      val role = _string(fields, "role")
      if (!_role(path).contains(role))
        _invalid(s"Disallowed asset path or role: $path ($role)")
      val mode = _string(fields, "mode")
      if (mode != (if (path == _wrapper) "0755" else "0644"))
        _invalid(s"Unexpected installation mode for $path: $mode")
      ManifestFile(relative, _manifest_digest(fields, "sha256"), mode)
    }
    (declared, _manifest_digest(sources, "hostWrapperSha256"))
  }

  private def _role(path: String): Option[String] = _fixed_paths.get(path).orElse {
    if (path.matches("rules/[A-Za-z0-9][A-Za-z0-9_-]*\\.md")) Some("textus-rule")
    else if (path.matches("\\.agents/docs/spec/[A-Za-z0-9][A-Za-z0-9_-]*\\.md")) Some("supporting-file")
    else None
  }

  private def _relative(name: String): Path = {
    val parts = name.split("/", -1)
    if (parts.length > 16 || parts.exists(part => !part.matches("\\.?[A-Za-z0-9][A-Za-z0-9._-]*") || part.endsWith(".")))
      _invalid(s"Unsafe project-relative asset path: $name")
    Paths.get(name)
  }

  private def _check_references(files: Vector[InstallFile]): Unit = {
    val inventory = files.map(_.relative).toSet
    val parser = Parser.builder().build()
    files.filter { file =>
      val name = _portable(file.relative)
      name == "AGENTS.md" || name == ".agents/RULE.md" || name.endsWith("/SKILL.md")
    }.foreach { file =>
      val targets = Vector.newBuilder[String]
      val visitor = new AbstractVisitor {
        override def visit(node: Link): Unit = {
          targets += node.getDestination
          visitChildren(node)
        }
        override def visit(node: Image): Unit = {
          targets += node.getDestination
          visitChildren(node)
        }
        override def visit(node: LinkReferenceDefinition): Unit = {
          targets += node.getDestination
        }
      }
      parser.parse(_utf8(file.bytes)).accept(visitor)
      targets.result().distinct.foreach { target =>
        if (_portable(file.relative) != ".agents/skills/sm-delegate-task/SKILL.md" ||
            target != "../cncf-delegate-task/SKILL.md")
          _check_reference(file.relative, target, inventory)
      }
    }
  }

  private def _check_reference(file: Path, target: String, inventory: Set[Path]): Unit = {
    val uri = Try(new URI(target.replace(" ", "%20"))).getOrElse {
      _invalid(s"Invalid bundle reference in $file: $target")
    }
    val remote = Option(uri.getScheme).exists(scheme => Set("http", "https", "mailto").contains(scheme.toLowerCase(Locale.ROOT)))
    if (!remote) {
      val path = Option(uri.getPath).getOrElse("")
      if (uri.isAbsolute || Option(uri.getRawAuthority).nonEmpty || target.startsWith("//") ||
          path.startsWith("/") || path.contains('\\'))
        _invalid(s"Unsafe bundle reference in $file: $target")
      if (path.nonEmpty) {
        val relative = Try(Paths.get(path)).getOrElse(_invalid(s"Unsafe bundle reference in $file: $target"))
        val destination = Option(file.getParent).fold(relative)(_.resolve(relative)).normalize()
        if (destination.isAbsolute || destination.startsWith(".."))
          _invalid(s"Bundle reference escapes the application in $file: $target")
        if (!inventory.contains(destination))
          _invalid(s"Bundle reference is missing from the inventory in $file: $target")
      }
    }
  }

  private def _entries(bytes: Array[Byte]): Vector[(String, Array[Byte])] = {
    val names = _central_names(bytes)
    val stream = new ZipInputStream(new ByteArrayInputStream(bytes), UTF_8)
    try {
      var remaining = _maximum_payload_bytes
      val entries = names.map { name =>
        val entry = Option(stream.getNextEntry).getOrElse(_invalid(s"Missing ZIP entry: $name"))
        if (entry.getName != name || entry.isDirectory)
          _invalid(s"ZIP entry does not match the central inventory: $name")
        val payload = _read(stream, remaining)
        remaining -= payload.length
        name -> payload
      }
      if (Option(stream.getNextEntry).nonEmpty)
        _invalid("ZIP contains entries outside its central inventory")
      entries
    } finally stream.close()
  }

  // The pinned producer emits a single-disk, ordinary ZIP with no archive comment.
  // Validate the central file types as ZipInputStream exposes only local entry records.
  private def _central_names(bytes: Array[Byte]): Vector[String] = {
    val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    val end = bytes.length - 22
    if (end < 0 || buffer.getInt(end) != 0x06054b50 || buffer.getInt(end + 4) != 0 ||
        buffer.getShort(end + 20) != 0)
      _invalid("Invalid ZIP end record")
    val count = buffer.getShort(end + 10) & 0xffff
    var offset = buffer.getInt(end + 16)
    if (count < 2 || count > _maximum_entries || count != (buffer.getShort(end + 8) & 0xffff) ||
        offset < 0 || offset > end || buffer.getInt(end + 12) != end - offset)
      _invalid("Invalid ZIP central inventory")
    val names = Vector.fill(count) {
      if (offset > end - 46 || buffer.getInt(offset) != 0x02014b50 || buffer.getShort(offset + 34) != 0)
        _invalid("Invalid ZIP central entry")
      val attributes = buffer.getInt(offset + 38)
      val filetype = (attributes >>> 16) & 0xf000
      if ((attributes & 0x10) != 0 || (filetype != 0 && filetype != 0x8000))
        _invalid("ZIP payload entries must be regular files")
      val namesize = buffer.getShort(offset + 28) & 0xffff
      val extrasize = buffer.getShort(offset + 30) & 0xffff
      val commentsize = buffer.getShort(offset + 32) & 0xffff
      val next = offset + 46 + namesize + extrasize + commentsize
      if (namesize == 0 || next > end)
        _invalid("Invalid ZIP entry name or length")
      val name = _utf8(java.util.Arrays.copyOfRange(bytes, offset + 46, offset + 46 + namesize))
      if (name != "manifest.json") {
        if (!name.startsWith("project/"))
          _invalid(s"Unexpected ZIP entry: $name")
        _relative(name.stripPrefix("project/"))
      }
      offset = next
      name
    }
    if (offset != end || names.distinct.size != names.size)
      _invalid("ZIP must contain one central record per unique entry")
    names
  }

  private def _read(stream: InputStream, limit: Int): Array[Byte] = {
    val bytes = stream.readNBytes(limit + 1)
    if (bytes.length > limit)
      _invalid("ZIP exceeds the supported archive or payload size")
    bytes
  }

  private def _object(value: Json, keys: Set[String], label: String): JsonObject =
    value.asObject.filter(_.keys.toSet == keys).getOrElse {
      _invalid(s"Unexpected fields in $label. Expected ${keys.toVector.sorted.mkString(", ")}")
    }

  private def _string(value: JsonObject, key: String): String =
    value(key).flatMap(_.asString).filter(_.nonEmpty).getOrElse(_invalid(s"Manifest $key must be a nonempty string"))

  private def _manifest_digest(value: JsonObject, key: String): String = {
    val digest = _string(value, key)
    if (!digest.matches("[a-f0-9]{64}"))
      _invalid(s"Manifest $key must be a lowercase SHA-256")
    digest
  }

  private def _is_digest(value: String): Boolean = value.matches("[a-fA-F0-9]{64}")

  private def _sha256(bytes: Array[Byte]): String =
    HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))

  private def _utf8(bytes: Array[Byte]): String = UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString

  private def _portable(path: Path): String = path.iterator.asScala.mkString("/")

  private def _ancestors(path: Path): Vector[Path] =
    Iterator.iterate(Option(path))(_.flatMap(p => Option(p.getParent))).takeWhile(_.nonEmpty).flatten.toVector.reverse

  private def _exists(path: Path): Boolean = Files.exists(path, LinkOption.NOFOLLOW_LINKS)

  private def _require_directories(paths: Vector[Path]): Unit = paths.foreach { path =>
    if (_exists(path) && !Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS))
      _invalid(s"Unsafe directory component in AI bundle path: $path")
  }

  private def _overlaps(left: Path, right: Path): Boolean = {
    val first = Paths.get(left.toAbsolutePath.normalize().toString.toLowerCase(Locale.ROOT))
    val second = Paths.get(right.toAbsolutePath.normalize().toString.toLowerCase(Locale.ROOT))
    first.startsWith(second) || second.startsWith(first)
  }

  private def _aliases(left: Path, right: Path): Boolean =
    _exists(left) && _exists(right) && Files.isSameFile(left, right)

  private def _reuse(path: Path, file: InstallFile): Boolean = {
    _require_directories(_ancestors(path).dropRight(1))
    if (!_exists(path)) false
    else {
      if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) ||
          Files.size(path) != file.bytes.length.toLong ||
          !_matches_file_bytes(path, file.bytes) ||
          Files.getPosixFilePermissions(path, LinkOption.NOFOLLOW_LINKS) != PosixFilePermissions.fromString(file.permissions) ||
          (file.executable && !Files.isExecutable(path)))
        _invalid(s"Existing AI bundle destination differs in type, content or permissions: $path")
      true
    }
  }

  private def _matches_file_bytes(path: Path, expected: Array[Byte]): Boolean = {
    val stream = Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS)
    try java.util.Arrays.equals(stream.readNBytes(expected.length + 1), expected)
    finally stream.close()
  }

  private def _invalid(message: String): Nothing = RAISE.invalidArgumentFault(s"Toolchain AI bundle: $message")
}

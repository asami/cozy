package cozy.modeler

import java.nio.file.{Files, LinkOption, Path}
import java.security.MessageDigest
import java.util.HexFormat
import cozy.Cozy
import cozy.compatibility.CncfRuntimeDescriptorContract
import org.goldenport.RAISE
import org.simplemodeling.cozy.BuildInfo
import play.api.libs.json.{JsObject, JsString, Json}
import scala.util.control.NonFatal

/*
 * @since   Dec. 24, 2026
 * @version Dec. 24, 2026
 */
private[cozy] object CncfReleaseCandidate {
  private val _flag = "--cncf-release-candidate"
  private val _release_option = "--cozy-release-version"
  private val _commands = Set("modeler-scala-value", "generation-provenance-validate")
  private val _required_options = Vector(
    "--save", "--cncf-version", "--cozy-generator-version", _release_option,
    "--cncf-runtime-descriptor", "--generation-source-identity"
  )
  private val _options = _required_options.toSet + "--simplemodeling-model-version" + "--generation-target"
  private val _formal_version = "(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)".r

  final class Invocation private[CncfReleaseCandidate] (
    val command: String,
    val descriptor: CncfRuntimeDescriptorContract.ValidatedDescriptor,
    val outputRoot: Path,
    val sourceInput: GenerationProvenance.SourceInput,
    val inputs: GenerationProvenance.Inputs,
    releaseversion: String,
    descriptorsha: String,
    sourcesha: String
  ) {
    def generationArgs: List[String] = List(sourceInput.path.toString, s"--save=$outputRoot")

    def requireFreshOutput(): Unit = {
      _require_directory_route(outputRoot)
      if (Files.exists(outputRoot, LinkOption.NOFOLLOW_LINKS)) {
        val entries = Files.list(outputRoot)
        try {
          if (entries.findAny().isPresent)
            _fail("OUTPUT_NOT_EMPTY", s"Candidate generation requires an empty or new output root: $outputRoot")
        } finally entries.close()
      }
    }

    def evidence(artifacts: Vector[GenerationProvenance.Artifact]): JsObject = {
      if (_file_sha256(sourceInput.path, "CML source") != sourcesha)
        _fail("INPUT_CHANGED", s"CML source changed while checking candidate output: ${sourceInput.path}")
      if (_file_sha256(descriptor.path, "CNCF descriptor") != descriptorsha)
        _fail("INPUT_CHANGED", s"Runtime descriptor changed while checking candidate output: ${descriptor.path}")
      val target = outputRoot.resolve("target")
      val hashes = artifacts.map { artifact =>
        val path = outputRoot.resolve(artifact.path).normalize()
        if (!path.startsWith(target) || !artifact.path.endsWith(".scala"))
          _fail("INVALID_ARTIFACT", s"Expected a generated Scala file under target: ${artifact.path}")
        _require_directory_route(path.getParent)
        artifact.path -> JsString(_file_sha256(path, "generated Scala"))
      }
      Json.obj(
        "schemaVersion" -> "cozy.cncf-release-candidate.v1",
        "cozyReleaseVersion" -> releaseversion,
        "cncfRuntimeDescriptorSha256" -> descriptorsha,
        "sourceSha256" -> sourcesha,
        "generatedScalaSha256" -> JsObject(hashes)
      )
    }
  }

  def isRequested(args: List[String]): Boolean =
    args.exists(arg => arg == _flag || arg.startsWith(s"${_flag}=") ||
      arg == _release_option || arg.startsWith(s"${_release_option}="))

  def requireInvocation(args: List[String]): Invocation = args match {
    case command :: source :: rest if _commands(command) && source.nonEmpty && !source.startsWith("-") =>
      val options = _parse_options(rest)
      val missing = _required_options.filterNot(options.contains)
      if (missing.nonEmpty)
        _fail("MISSING_OPTION", s"Candidate mode requires ${missing.mkString(", ")}")
      if (options.get("--generation-target").exists(_ != "cncf"))
        _fail("INVALID_TARGET", "Candidate generation requires the CNCF target")
      val cncfversion = _release_version(options("--cncf-version"), "--cncf-version")
      val releaseversion = _release_version(options(_release_option), _release_option)
      val actualversion = options("--cozy-generator-version")
      if (actualversion != BuildInfo.version)
        _fail("COZY_VERSION_MISMATCH", s"Selected Cozy $actualversion differs from executing Cozy ${BuildInfo.version}")
      if (actualversion != releaseversion && actualversion != s"$releaseversion-SNAPSHOT")
        _fail("INCOMPATIBLE_RELEASE_VERSION", s"Executing Cozy $actualversion does not match the planned Cozy release $releaseversion")
      val modelversion = options.getOrElse("--simplemodeling-model-version", BuildInfo.simpleModelingModelVersion)
      if (modelversion != BuildInfo.simpleModelingModelVersion)
        _fail("MODEL_VERSION_MISMATCH", s"Selected Model $modelversion differs from executing Model ${BuildInfo.simpleModelingModelVersion}")
      val sourcepath = Cozy._cli_path(source)
      val output = Cozy._cli_path(options("--save"))
      val identity = GenerationProvenance.requireSourceIdentity(options.get("--generation-source-identity"), command)
      val sourceinput = GenerationProvenance.requireSourceInput(sourcepath, identity)
      val sourcesha = _file_sha256(sourcepath, "CML source")
      val descriptorpath = Cozy._cli_path(options("--cncf-runtime-descriptor"))
      val descriptorsha = _file_sha256(descriptorpath, "CNCF descriptor")
      val descriptor = CncfRuntimeDescriptorContract.requireValidDescriptor(descriptorpath, cncfversion, command)
      val module = s"org.goldenport:goldenport-cncf_3:$cncfversion"
      if (!descriptor.config.value("module").contains(module) || !descriptor.config.value("scalaBinaryVersion").contains("3"))
        _fail("DESCRIPTOR_COORDINATE_MISMATCH", s"Candidate descriptor must identify $module and Scala binary 3")
      if (_file_sha256(descriptor.path, "CNCF descriptor") != descriptorsha)
        _fail("INPUT_CHANGED", s"Runtime descriptor changed while validating candidate input: ${descriptor.path}")
      val inputs = GenerationProvenance.Inputs(
        cncfversion, actualversion, BuildInfo.simpleModelerVersion, modelversion, identity
      )
      new Invocation(command, descriptor, output, sourceinput, inputs, releaseversion, descriptorsha, sourcesha)
    case _ =>
      _fail("INVALID_COMMAND", s"${_flag} requires modeler-scala-value or generation-provenance-validate followed by a CML source")
  }

  private def _parse_options(args: List[String]): Map[String, String] = {
    @annotation.tailrec
    def _go_(remaining: List[String], values: Map[String, String], flagseen: Boolean): Map[String, String] =
      remaining match {
        case Nil =>
          if (!flagseen) _fail("MISSING_OPTION", s"Candidate mode requires ${_flag}")
          values
        case head :: tail if head == _flag =>
          if (flagseen) _fail("DUPLICATE_OPTION", s"${_flag} must occur once")
          _go_(tail, values, true)
        case head :: tail =>
          val split = head.indexOf('=')
          val name = if (split < 0) head else head.substring(0, split)
          if (!_options(name)) _fail("INVALID_OPTION", s"Unsupported candidate option: $name")
          if (values.contains(name)) _fail("DUPLICATE_OPTION", s"$name must occur once")
          val (value, rest) = if (split >= 0) (head.substring(split + 1), tail) else tail match {
            case value :: rest if !value.startsWith("-") => (value, rest)
            case _ => _fail("MISSING_VALUE", s"$name requires a value")
          }
          if (value.trim.isEmpty) _fail("MISSING_VALUE", s"$name requires a nonempty value")
          _go_(rest, values.updated(name, value), flagseen)
      }
    _go_(args, Map.empty, false)
  }

  private def _release_version(value: String, option: String): String =
    value match {
      case _formal_version(_, _, _) => value
      case _ => _fail("INVALID_RELEASE_VERSION", s"$option must contain a formal major.minor.patch release version")
    }

  private def _require_directory_route(path: Path): Unit = {
    val route = Iterator.iterate(Option(path))(_.flatMap(p => Option(p.getParent))).takeWhile(_.nonEmpty).flatten
    route.foreach { directory =>
      if (Files.exists(directory, LinkOption.NOFOLLOW_LINKS) && !Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS))
        _fail("INVALID_OUTPUT_PATH", s"Expected a directory without symlinks: $directory")
    }
  }

  private def _file_sha256(path: Path, label: String): String = {
    if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) || !Files.isReadable(path))
      _fail("UNREADABLE_FILE", s"Expected a readable regular $label file: $path")
    try {
      val digest = MessageDigest.getInstance("SHA-256")
      val stream = Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS)
      try {
        val buffer = new Array[Byte](8192)
        Iterator.continually(stream.read(buffer)).takeWhile(_ >= 0).foreach(size => digest.update(buffer, 0, size))
        HexFormat.of().formatHex(digest.digest())
      } finally stream.close()
    } catch {
      case NonFatal(error) => _fail("UNREADABLE_FILE", s"Cannot read $label file $path: ${error.getMessage}")
    }
  }

  private def _fail(code: String, message: String): Nothing =
    RAISE.invalidArgumentFault(s"CNCF_RELEASE_CANDIDATE_$code: $message")
}

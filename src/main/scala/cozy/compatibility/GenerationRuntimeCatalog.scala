package cozy.compatibility

import java.io.InputStream
import java.net.{HttpURLConnection, URI}
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path, Paths, StandardCopyOption}
import org.goldenport.RAISE
import org.yaml.snakeyaml.{LoaderOptions, Yaml}
import org.yaml.snakeyaml.constructor.SafeConstructor
import scala.collection.JavaConverters._
import scala.util.DynamicVariable
import scala.util.control.NonFatal

/*
 * @since   Dec. 27, 2026
 * @version Dec. 27, 2026
 */
private[cozy] object GenerationRuntimeCatalog {
  private val _url = URI.create("https://www.simplemodeling.org/repository/cozy/runtime-catalog.yaml")
  private val _option = "--compatibility-catalog"
  private val _max_bytes = 1024 * 1024
  private val _stable_version = "[0-9]+(?:\\.[0-9]+){1,3}"
  private val _current = new DynamicVariable[Option[Selection]](None)

  private final class Selection(val file: Option[Path], default: () => Path, retrieve: () => Array[Byte]) {
    lazy val path: Path = file.getOrElse(default())
    lazy val entries: Either[Vector[GenerationDiagnostic], Vector[GenerationPairEvidence]] =
      if (file.isEmpty && Files.notExists(path)) Right(Vector.empty)
      else _attempt(path.toString)(_read(path))
    lazy val refreshed: Either[Vector[GenerationDiagnostic], Vector[GenerationPairEvidence]] =
      _refresh_from(path)(retrieve())
  }

  def defaultPath: Path =
    Paths.get(sys.props("user.home"), ".textus", "catalog", "cozy", "runtime-catalog.yaml")

  def selectedPath: Path = _current.value.map(_.path).getOrElse(defaultPath)

  def withArguments[A](args: List[String])(body: List[String] => A): A = {
    @annotation.tailrec
    def _select_(rest: List[String], kept: List[String], selected: Option[Path]): (List[String], Option[Path]) = rest match {
      case Nil => (kept.reverse, selected)
      case "--" :: _ => (kept.reverse ::: rest, selected)
      case `_option` :: value :: tail if !value.startsWith("--") =>
        _select_(tail, kept, Some(_path(value, selected)))
      case `_option` :: _ =>
        RAISE.invalidArgumentFault(s"${_option} requires a local catalog file.")
      case head :: tail if head.startsWith(_option + "=") =>
        _select_(tail, kept, Some(_path(head.drop(_option.length + 1), selected)))
      case head :: tail => _select_(tail, head :: kept, selected)
    }
    val (arguments, file) = _select_(args, Nil, None)
    _current.withValue(Some(new Selection(file, () => defaultPath, () => _fetch())))(body(arguments))
  }

  private[compatibility] def withDefaultPath[A](path: Path, retrieve: () => Array[Byte])(body: => A): A =
    _current.withValue(Some(new Selection(None, () => path, retrieve)))(body)

  def augment(evidence: GenerationCompatibilityEvidence, pair: Option[GenerationPair]): Either[Vector[GenerationDiagnostic], GenerationCompatibilityEvidence] =
    _current.value match {
      case None => Right(evidence)
      case Some(selection) if selection.file.nonEmpty => selection.entries.map { saved =>
        evidence.copy(
          evidenceOwner = GenerationEvidenceOwner("Selected Cozy runtime catalog", selection.path.toString),
          entries = saved, publishedDefault = None
        )
      }
      case Some(selection) =>
        pair.filterNot(value => GenerationCompatibility.isMutable(value) || evidence.pairs.contains(value)) match {
          case None => Right(evidence)
          case Some(value) => selection.entries.flatMap { saved =>
            if (saved.exists(_.pair == value)) Right(_merge(evidence, selection.path, saved))
            else _resolve_after_refresh(evidence, selection, value)
          }
        }
    }

  private def _resolve_after_refresh(evidence: GenerationCompatibilityEvidence, selection: Selection,
    pair: GenerationPair): Either[Vector[GenerationDiagnostic], GenerationCompatibilityEvidence] = {
    val name = GenerationCompatibility.pairName(pair)
    selection.refreshed.left.map(_.map(diagnostic => diagnostic.copy(
      code = GenerationDiagnosticCode.CatalogRefreshFailed,
      message = s"Could not refresh the official runtime catalog for $name: ${diagnostic.message}"
    ))).flatMap { entries =>
      if (entries.exists(_.pair == pair)) Right(_merge(evidence, selection.path, entries))
      else Left(Vector(GenerationDiagnostic(
        GenerationDiagnosticCode.UnregisteredPairAfterCatalogRefresh, None, Some("registered generation pair"),
        None, Some(name), s"The official runtime catalog was refreshed, but does not register $name."
      )))
    }
  }

  private def _merge(evidence: GenerationCompatibilityEvidence, path: Path,
    catalog: Vector[GenerationPairEvidence]): GenerationCompatibilityEvidence = {
    val bundled = evidence.pairs.toSet
    val additions = catalog.filterNot(entry => bundled(entry.pair))
    if (additions.isEmpty) evidence
    else evidence.copy(
      evidenceOwner = GenerationEvidenceOwner(evidence.evidenceOwner.owner, s"${evidence.evidenceOwner.location}; $path"),
      entries = evidence.entries ++ additions
    )
  }

  def refresh(path: Path): Either[Vector[GenerationDiagnostic], Path] =
    refreshFrom(path)(_fetch())

  private def _fetch(): Array[Byte] = {
    val connection = _url.toURL.openConnection().asInstanceOf[HttpURLConnection]
    connection.setConnectTimeout(3000)
    connection.setReadTimeout(7000)
    connection.setInstanceFollowRedirects(false)
    try {
      val status = connection.getResponseCode
      require(status == 200, s"${_url} returned HTTP $status")
      _bytes(connection.getInputStream)
    } finally connection.disconnect()
  }

  private[compatibility] def refreshFrom(path: Path)(read: => Array[Byte]): Either[Vector[GenerationDiagnostic], Path] =
    _refresh_from(path)(read).map(_ => path.toAbsolutePath.normalize())

  private def _refresh_from(path: Path)(read: => Array[Byte]): Either[Vector[GenerationDiagnostic], Vector[GenerationPairEvidence]] =
    _attempt(path.toString) {
      val bytes = read
      val entries = _parse(bytes)
      val dest = path.toAbsolutePath.normalize()
      val directory = Files.createDirectories(dest.getParent)
      val staged = Files.createTempFile(directory, ".runtime-catalog-", ".tmp")
      try {
        Files.write(staged, bytes)
        Files.move(staged, dest, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
      } finally Files.deleteIfExists(staged)
      entries
    }

  private def _path(value: String, previous: Option[Path]): Path = {
    if (previous.nonEmpty || value.trim.isEmpty)
      RAISE.invalidArgumentFault(s"Specify ${_option} once with a nonempty local file path.")
    Paths.get(value).toAbsolutePath.normalize()
  }

  private def _read(path: Path): Vector[GenerationPairEvidence] = {
    require(Files.isRegularFile(path), "Expected a regular local catalog file")
    _parse(_bytes(Files.newInputStream(path)))
  }

  private def _bytes(stream: InputStream): Array[Byte] =
    try stream.readNBytes(_max_bytes + 1)
    finally stream.close()

  private def _parse(bytes: Array[Byte]): Vector[GenerationPairEvidence] = {
    require(bytes.length <= _max_bytes, "Catalog exceeds 1 MiB")
    val yaml = new LoaderOptions()
    yaml.setAllowDuplicateKeys(false)
    yaml.setMaxAliasesForCollections(0)
    val text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString
    val root = _object(new Yaml(new SafeConstructor(yaml)).load[Any](text), "catalog")
    require(root.get("schemaVersion") == Integer.valueOf(1), "Expected runtime catalog schemaVersion 1")
    val rows = root.get("versions") match {
      case entries: java.util.List[_] if !entries.isEmpty =>
        entries.asScala.toVector.map(_object(_, "version entry"))
      case _ => throw new IllegalArgumentException("Expected a nonempty versions sequence")
    }
    val versions = rows.map(_string(_, "version"))
    require(versions.distinct == versions, "Duplicate Cozy runtime version")
    rows.zip(versions).flatMap { case (row, version) =>
      if (row.get("status") == "active" && row.get("channel") == "stable" && row.containsKey("cncfVersions")) {
        require(version.matches(_stable_version), s"Invalid stable Cozy version $version")
        require(_string(row, "scalaBinaryVersion") == "2.12" &&
          _string(row, "module") == s"org.simplemodeling:cozy_2.12:$version", s"Invalid Cozy module for $version")
        val targets = _string(row, "cncfVersions").split(",", -1).iterator.map(_.trim).toVector
        require(targets.forall(_.matches(_stable_version)) && targets.distinct == targets,
          s"Invalid cncfVersions for Cozy $version")
        targets.map(target => GenerationPairEvidence(
          GenerationCompatibilityBoundary.createPair(target, version), GenerationPairStatus.Proven
        ))
      } else Vector.empty
    }
  }

  private def _object(value: Any, label: String): java.util.Map[_, _] = value match {
    case x: java.util.Map[_, _] => x
    case _ => throw new IllegalArgumentException(s"Expected a mapping for $label")
  }

  private def _string(row: java.util.Map[_, _], key: String): String = row.get(key) match {
    case x: String if x.trim.nonEmpty => x
    case _ => throw new IllegalArgumentException(s"Expected a nonempty string for $key")
  }

  private def _attempt[A](location: String)(body: => A): Either[Vector[GenerationDiagnostic], A] =
    try Right(body)
    catch {
      case NonFatal(e) => Left(Vector(GenerationDiagnostic(
        GenerationDiagnosticCode.MalformedEvidence, None, Some("valid Cozy runtime catalog"), None,
        Some(location), Option(e.getMessage).getOrElse(e.getClass.getSimpleName)
      )))
    }
}

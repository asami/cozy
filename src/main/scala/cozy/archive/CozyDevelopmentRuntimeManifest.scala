package cozy.archive

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path}
import scala.collection.JavaConverters._
import scala.util.control.NonFatal

import cozy.compatibility.CarMetadataCompatibility
import cozy.config.CozyProjectYamlConfig
import org.goldenport.RAISE
import play.api.libs.json.{JsArray, JsObject, Json}

/*
 * CNCF-owned runtime admission evidence for a mutable CAR development root.
 *
 * This deliberately differs from CozyCarRuntimeManifest.  A development root
 * declares its project contract and validates current runtime inputs; it never
 * claims that compiled class bytes or the whole directory are immutable.
 *
 * @since   Jul. 29, 2026
 *  version Aug. 26, 2026
 * @version Oct.  9, 2026
 * @author  ASAMI, Tomoharu
 */
private[cozy] object CozyDevelopmentRuntimeManifest {
  val FILE_NAME = "car-runtime-manifest.json"
  val MANIFEST_IDENTITY = s"target/cncf.d/$FILE_NAME"
  val SCHEMA_VERSION = "cncf.car-development-runtime-manifest.v2"
  val SOURCE_KIND = "development-directory"
  val RUNTIME_CLASSPATH_IDENTITY = "target/cncf.d/runtime-classpath.txt"
  val COMPONENT_DESCRIPTOR_IDENTITY = "target/cncf.d/component-descriptor.json"
  val COMPONENT_KNOWLEDGE_IDENTITY = CozyComponentKnowledgeCarrier.DEVELOPMENT_IDENTITY
  val ABI_MANIFEST_IDENTITY = "src/main/car/abi-manifest.json"

  def write(
    projectRoot: Path,
    runtimeClasspathFile: Path,
    output: Path,
    cmlSourceDir: Option[Path] = None
  ): Unit = {
    val projectroot = projectRoot.toAbsolutePath.normalize()
    val outputpath = output.toAbsolutePath.normalize()
    Files.deleteIfExists(outputpath)
    val config = CozyProjectYamlConfig.loadProjectConfig(projectroot)
    val generated = CozyArchivePackager._has_cml_sources(projectroot, config, cmlSourceDir)
    val abiidentity = if (generated) CozyCarAbiManifest.GENERATED_IDENTITY else ABI_MANIFEST_IDENTITY
    val abipath = projectroot.resolve(abiidentity)
    val classpath = _require_evidence_file(projectroot, runtimeClasspathFile, RUNTIME_CLASSPATH_IDENTITY)
    val metadata = CozyProjectYamlConfig.loadProjectMetadata(projectroot)
    val contract = CarMetadataCompatibility.requireValidDevelopmentCarProject(metadata)
    val declaredcoordinate = CozyComponentReleaseCoordinateCodec.fromProjectMetadata(metadata, "development-runtime-project")
    val generatedabi =
      if (generated) {
        try Some(CozyCarAbiManifest.createGenerated(
          CozyArchivePackager._development_model_metadata(projectroot), declaredcoordinate, CozyCarAbiManifest.dependencies(config)
        )) catch {
          case NonFatal(error) =>
            Files.deleteIfExists(abipath)
            throw error
        }
      } else
        None
    val descriptoroutput = projectroot.resolve(COMPONENT_DESCRIPTOR_IDENTITY)
    CozyArchivePackager._write_development_component_descriptor(projectroot, descriptoroutput)
    val generateddescriptor = _require_evidence_file(
      projectroot,
      descriptoroutput,
      COMPONENT_DESCRIPTOR_IDENTITY
    )
    val schemaversion = _descriptor_schema(generateddescriptor)
    val descriptoridentity = COMPONENT_DESCRIPTOR_IDENTITY
    val descriptor = generateddescriptor
    val coordinate = _coordinate(descriptor)
    CozyComponentReleaseCoordinateCodec.requireExact(declaredcoordinate, coordinate.coordinate, "development-runtime-project")
    if (!generated) {
      val abi = _require_evidence_file(projectroot, abipath, abiidentity)
      val json = _read_json(abi, abiidentity)
      CozyCarAbiManifest._validate_source_manifest(json, coordinate.coordinate, abiidentity)
    }
    val componentknowledge = CozyComponentKnowledgeCarrier.fromProject(projectroot, coordinate.coordinate).map { carrier =>
      val output = projectroot.resolve(COMPONENT_KNOWLEDGE_IDENTITY)
      carrier.copyTo(output)
      val prepared = _require_evidence_file(projectroot, output, COMPONENT_KNOWLEDGE_IDENTITY)
      CozyComponentKnowledgeCarrier.requireDeclaredArchiveCarrier(
        _read_json(descriptor, COMPONENT_DESCRIPTOR_IDENTITY),
        Some(Files.readAllBytes(prepared)),
        COMPONENT_DESCRIPTOR_IDENTITY
      )
      prepared
    }
    if (componentknowledge.isEmpty)
      CozyComponentKnowledgeCarrier.removeDevelopmentCopy(projectroot)
    val runtime = contract.runtimeCompatibility
    _validate_classpath(classpath)
    val evidence = Vector(
      _evidence_entry(RUNTIME_CLASSPATH_IDENTITY),
      _evidence_entry(descriptoridentity)
    ) ++ componentknowledge.toVector.map { _ =>
      _evidence_entry(COMPONENT_KNOWLEDGE_IDENTITY)
    } ++ Vector(
      _evidence_entry(abiidentity)
    )
    val manifest = Json.obj(
      "schemaVersion" -> schemaversion,
      "sourceKind" -> SOURCE_KIND,
      "car" -> Json.obj(
        "name" -> coordinate.mavenArtifactId,
        "version" -> coordinate.version,
        "component" -> coordinate.id
      ),
      "runtime" -> Json.obj(
        "cncf" -> Json.obj(
          "minimum" -> runtime.minimum,
          "maximum" -> runtime.maximum,
          "excluded" -> runtime.excluded,
          "tested" -> runtime.tested
        )
      ),
      "evidence" -> JsArray(evidence)
    )
    generatedabi.foreach(CozyCarAbiManifest.writeGenerated(abipath, _))
    CozyCarAbiManifest.writeGenerated(outputpath, Json.prettyPrint(manifest) + "\n")
  }

  private final case class Coordinate(
    coordinate: CozyComponentReleaseCoordinateCodec.Coordinate
  ) {
    def id: String = coordinate.id
    def version: String = coordinate.version
    def mavenArtifactId: String = coordinate.mavenArtifactId
  }

  private def _descriptor_schema(path: Path): String = {
    val json = _read_json(path, COMPONENT_DESCRIPTOR_IDENTITY)
    (json \ "schemaVersion").asOpt[Int] match {
      case Some(3) => SCHEMA_VERSION
      case Some(value) =>
        RAISE.invalidArgumentFault(s"component.descriptor.schema.unsupported source=$COMPONENT_DESCRIPTOR_IDENTITY actual=$value")
      case None if (json \ "schemaVersion").toOption.isEmpty =>
        RAISE.invalidArgumentFault(s"component.descriptor.schema.unsupported source=$COMPONENT_DESCRIPTOR_IDENTITY actual=missing")
      case None =>
        RAISE.invalidArgumentFault(s"component.descriptor.schema.unsupported source=$COMPONENT_DESCRIPTOR_IDENTITY actual=non-numeric")
    }
  }

  private def _coordinate(path: Path): Coordinate = {
    val json = _read_json(path, COMPONENT_DESCRIPTOR_IDENTITY)
    Coordinate(CozyComponentReleaseCoordinateCodec.readComponent(json, COMPONENT_DESCRIPTOR_IDENTITY))
  }

  private def _require_evidence_file(root: Path, path: Path, identity: String): Path = {
    _require_safe_identity(identity)
    val normalized = path.toAbsolutePath.normalize()
    if (!normalized.startsWith(root))
      RAISE.invalidArgumentFault(s"Development runtime evidence escapes project root: $identity")
    if (!Files.isRegularFile(normalized) || Files.size(normalized) == 0L)
      RAISE.invalidArgumentFault(s"Development runtime evidence is missing or empty: $normalized")
    normalized
  }

  private def _evidence_entry(identity: String): JsObject =
    Json.obj("path" -> identity)

  private def _validate_classpath(path: Path): Unit = {
    Files.readAllLines(path, StandardCharsets.UTF_8).asScala.toVector
      .flatMap(_.split(java.util.regex.Pattern.quote(java.io.File.pathSeparator)).toVector)
      .map(_.trim)
      .filter(_.nonEmpty)
      .foreach { value =>
        val entry = try Path.of(value).toAbsolutePath.normalize()
        catch {
          case exception: Exception =>
            RAISE.invalidArgumentFault(s"Development runtime classpath entry is invalid: $value (declared by $path): ${Option(exception.getMessage).getOrElse(exception.getClass.getName)}")
        }
        if (!Files.exists(entry))
          RAISE.invalidArgumentFault(s"Development runtime classpath entry is missing: $entry (declared by $path)")
      }
  }

  private def _read_json(path: Path, source: String): play.api.libs.json.JsValue =
    try Json.parse(Files.readString(path, StandardCharsets.UTF_8))
    catch {
      case exception: Exception =>
        RAISE.invalidArgumentFault(s"$source is not valid JSON: ${Option(exception.getMessage).getOrElse(exception.getClass.getName)}")
    }

  private def _require_safe_identity(value: String): Unit =
    if (value.isEmpty || value.startsWith("/") || value.contains("\\") || value.split('/').contains(".."))
      RAISE.invalidArgumentFault(s"Development runtime evidence has unsafe identity: $value")

}

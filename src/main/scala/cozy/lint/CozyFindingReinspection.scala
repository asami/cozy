package cozy.lint

import java.nio.file.{Files, Path}
import org.goldenport.kaleidox.{Config => KaleidoxConfig, Model => KaleidoxModel}
import cozy.modeler.{CmlModelInspection, GenerationProvenance, CmlFindingDisposition}
import scala.util.control.NonFatal

/** Bounded evaluation of the existing entity raw-string rule.  The source
  * owner supplies revisions; they are references, not inferred identities. */
object CozyFindingReinspection {
  val entityStringRule = "cml.domain.string-attribute"

  final case class Selection(sourceIdentity: String, entity: String, attribute: String)
  final case class Occurrence(rule: String, sourceIdentity: String, entity: String, attribute: String,
    level: String, message: String, path: String, line: Int)
  final case class Result(sourceRevision: String, inspectionRevision: String, selection: Selection,
    evaluation: String, dispositionMapping: String, findings: Vector[Occurrence], detail: Option[String])

  final case class PortableKey(rule: String, finding: String, scope: String, target: String)
  final case class PortableObservation(sourceRevision: String, inspectionRevision: String,
    status: String, key: Option[PortableKey], findings: Vector[Occurrence], detail: Option[String])

  final case class EntityStringPolicy(enabled: Boolean, allowRawString: Boolean = false)
  final case class PolicyObservation(effectivePolicy: EntityStringPolicy, rawFindings: Vector[Occurrence],
    observation: PortableObservation)

  /** Policy is scoped to the selected subject, independent of declarations.
    * The underlying raw rule is evaluated before an allowance is applied.
    * A disabled rule is skipped and never claims completed coverage. */
  def inspectPortableEntityStringWithPolicy(path: Path, sourceRevision: String, inspectionRevision: String,
      selection: Selection, policy: EntityStringPolicy): PolicyObservation = {
    val raw = if (policy.enabled)
      inspectPortableEntityString(path, sourceRevision, inspectionRevision, selection)
    else PortableObservation(sourceRevision, inspectionRevision, "unsupported", None, Vector.empty,
      Some("rule disabled by effective inspection policy; no completed coverage"))
    val effective = if (raw.status == "completed" && policy.allowRawString)
      raw.copy(findings = Vector.empty) else raw
    PolicyObservation(policy, raw.findings, effective)
  }

  /** The completed key is available only when the authored and projected
    * component/member resolve exactly. Revisions remain host-bound references. */
  def inspectPortableEntityString(path: Path, sourceRevision: String, inspectionRevision: String,
      selection: Selection): PortableObservation = {
    def result(status: String, key: Option[PortableKey] = None,
        findings: Vector[Occurrence] = Vector.empty, detail: Option[String] = None): PortableObservation =
      PortableObservation(sourceRevision, inspectionRevision, status, key, findings, detail)
    if (Vector(sourceRevision, inspectionRevision, selection.sourceIdentity, selection.entity, selection.attribute)
        .exists(x => x.trim.isEmpty || x != x.trim))
      result("failed", detail = Some("Explicit nonblank source and inspection revisions and subject are required"))
    else if (!Files.isRegularFile(path) || !Files.isReadable(path))
      result("failed", detail = Some("Selected CML file is not readable"))
    else try {
      val model = KaleidoxModel.load(KaleidoxConfig.default, path.toFile)
      if (model.errors.nonEmpty) result("failed", detail = Some("CML parser reported invalid input"))
      else CmlFindingDisposition.entityAttributeScope(model, selection.entity, selection.attribute) match {
        case Right(scope) =>
          val key = PortableKey(entityStringRule, "raw-string", scope,
            "entity-attribute:" + selection.entity + "#" + selection.attribute)
          val subject = CozyCmlLint.Subject("entity-attribute", selection.entity, selection.attribute)
          val findings = CozyCmlLint.lintInspections(Vector(path -> CmlModelInspection.from(model)))
            .filter(f => f.code == entityStringRule && f.subject.contains(subject)).map(f =>
              Occurrence(f.code, selection.sourceIdentity, selection.entity, selection.attribute,
                f.level.name, f.message, f.path.toString, f.line))
          result("completed", Some(key), findings)
        case Left(detail) => result("unsupported", detail = Some(detail))
      }
    } catch {
      case NonFatal(e) => result("failed", detail = Some("CML resolution failed: " + e.getClass.getSimpleName))
    }
  }

  final case class EntityParameterAttribution(sourceRevision: String, generationRevision: String,
    scope: String, cmlTarget: String, generatedOwner: String, generatedMember: String,
    memberMode: String, artifact: String)

  /** Bind a directly authored member to an ordinary value-generation case-class
    * parameter only after reproducing the selected emitted artifact. The caller
    * must independently bind revisions and validate generation provenance. */
  def attributeEntityParameter(source: Path, outputRoot: Path, sourceRevision: String,
      generationRevision: String, entity: String, attribute: String): Either[String, EntityParameterAttribution] = {
    if (Vector(sourceRevision, generationRevision).exists(x => x.trim.isEmpty || x != x.trim))
      Left("Explicit source and generation revisions are required")
    else GenerationProvenance.attributeEntityParameter(source, outputRoot, entity, attribute).map {
      case (scope, owner, artifact) => EntityParameterAttribution(sourceRevision, generationRevision, scope,
        "entity-attribute:" + entity + "#" + attribute, owner, attribute, "CaseClassParameter", artifact)
    }
  }

  final case class DeclarationAttribution(owner: String, heading: String,
    properties: CmlFindingDisposition.Properties, symbol: String, artifact: String)
  final case class Attribution(sourceRevision: String, generationRevision: String,
    declarations: Vector[DeclarationAttribution])

  /** Check the current source projection against the actual emitted files. The
    * caller must supply and bind revisions and validate generation provenance. */
  def attributeDeclarations(source: Path, outputRoot: Path, sourceRevision: String,
      generationRevision: String): Either[String, Attribution] = {
    if (Vector(sourceRevision, generationRevision).exists(x => x.trim.isEmpty || x != x.trim))
      Left("Explicit source and generation revisions are required")
    else GenerationProvenance.attributeDispositions(source, outputRoot).map { entries =>
      Attribution(sourceRevision, generationRevision, entries.map { case (declaration, path, symbol) =>
        DeclarationAttribution(declaration.owner.scope, declaration.identity, declaration.properties, symbol, path)
      })
    }
  }

  /** This API does not convert its member subject into a CNCF target. */
  def inspectEntityString(path: Path, sourceRevision: String, inspectionRevision: String,
      selection: Selection): Result = {
    def _result_(status: String, detail: Option[String], findings: Vector[Occurrence] = Vector.empty): Result =
      Result(sourceRevision, inspectionRevision, selection, status, "unsupported", findings, detail)
    if (Vector(sourceRevision, inspectionRevision, selection.sourceIdentity, selection.entity, selection.attribute)
        .exists(x => x.trim.isEmpty || x != x.trim))
      _result_("failed", Some("Explicit nonblank source and inspection revisions and subject are required"))
    else if (!Files.isRegularFile(path) || !Files.isReadable(path))
      _result_("failed", Some("Selected CML file is not readable"))
    else try {
      val model = KaleidoxModel.load(KaleidoxConfig.default, path.toFile)
      if (model.errors.nonEmpty)
        _result_("failed", Some("CML parser reported invalid input"))
      else {
        val inspected = CmlModelInspection.from(model)
        val matches = inspected.attributes.filter(a => a.kind == CmlModelInspection.DeclarationKind.Entity &&
          a.owner == selection.entity && a.name == selection.attribute)
        if (matches.size != 1)
          _result_("unsupported", Some("Selected entity attribute is absent or ambiguous"))
        else {
          val subject = CozyCmlLint.Subject("entity-attribute", selection.entity, selection.attribute)
          val findings = CozyCmlLint.lintInspections(Vector(path -> inspected)).filter(f =>
            f.code == entityStringRule && f.subject.contains(subject)).map(f =>
            Occurrence(f.code, selection.sourceIdentity, selection.entity, selection.attribute,
              f.level.name, f.message, f.path.toString, f.line))
          _result_("completed", None, findings)
        }
      }
    } catch {
      case NonFatal(e) => _result_("failed", Some(s"CML inspection failed: ${e.getClass.getSimpleName}"))
    }
  }
}

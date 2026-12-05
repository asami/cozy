package cozy.modeler

import org.simplemodeling.model._
import org.simplemodeling.SimpleModeler.Config
import org.simplemodeling.SimpleModeler.Context
import org.simplemodeling.SimpleModeler.transformer.maker.PContext
import org.simplemodeling.SimpleModeler.transformers.Scala3RealmTransformer
import org.simplemodeling.SimpleModeler.generator.componentapi.ComponentApiContractMetadata
import org.simplemodeling.SimpleModeler.generator.scala.model.ScalaModel
import org.goldenport.sexpr._
import org.goldenport.cli.Environment
import org.goldenport.realm.Realm

/*
 * @since   May.  5, 2025
 *  version Jul. 12, 2026
 *  version Sep. 28, 2026
 *  version Oct. 19, 2026
 * @version Dec.  2, 2026
 * @author  ASAMI, Tomoharu
 */
class ScalaGenerator(
  environment: Environment,
  model: SimpleModel,
  compositeStateMachines: Vector[CompositeStateMachineDefinition] = Vector.empty,
  workflows: Vector[WorkflowDefinition] = Vector.empty,
  generationTarget: ModelGenerationTarget = ModelGenerationTarget.Cncf,
  failureModels: Vector[ComponentFailureModel] = Vector.empty,
  logicalUi: Option[Realm] = None,
  validationMetadata: Option[Realm] = None
) {
  private val _transformer = {
    val config = Config.create(environment)
    val context = new Context(environment, config)
    val pcontext = new PContext(context)
    new Scala3RealmTransformer(pcontext, ScalaModel.DocumentationMode.SemanticScaladoc)
  }

  def generate(p: MPackage): STree = {
    PowertypePersistenceCodes.requireValid(model)
    ModelGenerationTarget.requireLogicalUiInput(logicalUi)
    ValidationMetadataScalaGenerator.requireInput(validationMetadata)
    generationTarget match {
      case ModelGenerationTarget.Library =>
        ValidationMetadataScalaGenerator.requireLibrary(validationMetadata)
        ModelGenerationTarget.requireLibraryLogicalUi(logicalUi)
        ModelGenerationTarget.requireLibraryGeneratorInput(model, compositeStateMachines, workflows, failureModels)
        STree(_transformer.transform(model).realm)
      case ModelGenerationTarget.Cncf =>
        _generate_cncf(_transformer.transform(model).realm)
    }
  }

  private def _generate_cncf(realm: Realm): STree = {
    val projectionmetadata = CompositeStateMachineProjectionMetadata.canonicalJson(compositeStateMachines)
    val actionproducermetadatajson = CompositeStateMachineActionProducerMetadata.canonicalJson(compositeStateMachines)
    val actionprogramdefinitions = compositeStateMachines ++ workflows.map(_.compositeStateMachine)
    val corec3 = sys.props.get("cozy.generation.logical-action-membership") match {
      case None | Some("") => false
      case Some("core-c3") => true
      case Some(value) => throw new IllegalArgumentException(s"Unsupported cozy.generation.logical-action-membership: $value")
    }
    val actionprogramjson = CompositeStateMachineActionProgram.canonicalJson(actionprogramdefinitions)
    val statemachineworkflowabijson = StateMachineWorkflowAbiGenerator.canonicalJson(workflows)
    val hasprovidedapi = StateMachineProvidedApiAbiGenerator.hasProvidedOperations(workflows)
    val providedapiabi = if (hasprovidedapi) Some(StateMachineProvidedApiAbiGenerator.generate(workflows)) else None
    val providedapiabijson = if (hasprovidedapi) Some(StateMachineProvidedApiAbiGenerator.canonicalJson(workflows)) else None
    val hascandidateadmission = CandidateAdmissionProducerAbiGenerator.hasCandidateAdmission(compositeStateMachines, workflows)
    val candidateadmissionproducerabi = if (hascandidateadmission)
      Some(CandidateAdmissionProducerAbiGenerator.generate(compositeStateMachines, workflows))
    else
      None
    val candidateadmissionproducerabijson = if (hascandidateadmission)
      Some(CandidateAdmissionProducerAbiGenerator.canonicalJson(compositeStateMachines, workflows))
    else
      None
    val metadata = ComponentApiContractMetadata.generate(model) match {
      case Right(document) => document
      case Left(message) => org.goldenport.RAISE.invalidArgumentFault(message)
    }
    val builder = Realm.Builder()
    if (failureModels.nonEmpty)
      builder.set(FailureModelAbiGenerator.metadataPath, FailureModelAbiGenerator.canonicalJson(failureModels))
    builder.set(CompositeStateMachineProjectionMetadata.metadataPath, projectionmetadata)
    builder.set(CompositeStateMachineActionProducerMetadata.metadataPath, actionproducermetadatajson)
    builder.set(CompositeStateMachineActionProgram.metadataPath, actionprogramjson)
    builder.set(StateMachineWorkflowAbiGenerator.metadataPath, statemachineworkflowabijson)
    providedapiabijson.foreach(value => builder.set(StateMachineProvidedApiAbiGenerator.metadataPath, value))
    candidateadmissionproducerabijson.foreach { value =>
      builder.set(CandidateAdmissionProducerAbiGenerator.metadataPath, value)
    }
    if (!metadata.isEmpty)
      builder.set("target/cozy/component-api-model.json", metadata.toCanonicalJson)
    val withcomposites = if (compositeStateMachines.nonEmpty)
      realm + CompositeStateMachineScalaGenerator.generate(compositeStateMachines) +
        CompositeStateMachineActionProducerMetadata.generate(compositeStateMachines)
    else realm
    val withactionprogram = if (actionprogramdefinitions.nonEmpty)
      withcomposites + CompositeStateMachineActionProgram.generate(actionprogramdefinitions, corec3)
    else withcomposites
    val withworkflows = if (workflows.nonEmpty)
      withactionprogram + StateMachineWorkflowAbiGenerator.generate(workflows)
    else withactionprogram
    val generatedrealm = withworkflows + builder.build()
    val withcandidateadmission = candidateadmissionproducerabi.fold(generatedrealm)(generatedrealm + _)
    val withprovidedapi = providedapiabi.fold(withcandidateadmission)(withcandidateadmission + _)
    val withfailuremodel = if (failureModels.isEmpty) withprovidedapi else withprovidedapi + FailureModelAbiGenerator.generate(failureModels)
    val withlogicalui = logicalUi.fold(withfailuremodel)(withfailuremodel + _)
    STree(validationMetadata.fold(withlogicalui)(withlogicalui + _))
  }
}

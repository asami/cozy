package cozy.modeler

import org.goldenport.context.Conclusion
import org.goldenport.kaleidox.{Model => KaleidoxModel}
import org.goldenport.realm.Realm
import LogicalUiProducer.{Diagnostic, SourceComponent}
import LogicalUiCncfAbiProjection._

/*
 * @since   Oct.  4, 2026
 *  version Oct.  4, 2026
 * @version Nov. 20, 2026
 * @author  ASAMI, Tomoharu
 */
/** Renders only completely admitted static definitions into the public CNCF source ABI. */
private[modeler] object LogicalUiScalaGenerator {
  def generate(components: Vector[SourceComponent]): Either[Diagnostic, Realm] =
    if (components != null && components.exists(component => component != null && Option(component.v2).exists(_.nonEmpty)))
      Left(Diagnostic(LogicalUiProducer.DiagnosticCode.ComponentInvalid, "logicalUi.v2",
        "v2 generation requires CQRS-resolved component contracts"))
    else LogicalUiCncfAbiProjection.admitAll(components).map(projected => _render(projected))

  def fromModel(model: KaleidoxModel): Either[Diagnostic, Option[Realm]] =
    fromModel(model, Vector.empty)

  def fromModel(model: KaleidoxModel, contracts: => Vector[CqrsModelProjection.Root]): Either[Diagnostic, Option[Realm]] =
    LogicalUiProducerCml.definitions(model).flatMap { source =>
      LogicalUiCncfAbiProjection.admitAll(source).flatMap { components =>
        val bindings = source.filter(_.v2.nonEmpty).map { component =>
          val selection = component.v2.get
          val candidates = contracts.filter(root => root.componentName == component.owner.componentName &&
            root.reads.exists(_.viewName == selection.listView) && root.reads.exists(_.viewName == selection.detailView))
          if (candidates.size != 1) Left(Diagnostic(LogicalUiProducer.DiagnosticCode.ComponentInvalid,
            "logicalUi.v2", "v2 selections require exactly one owning CQRS root"))
          else {
            val root = candidates.head
            val selected = root.displays match {
              case Vector(display) => display.definition.screenId
              case _ => CqrsModelSource.invalid("incompatible binding", selection.source, "v2 requires one selected Display")
            }
            val screens = LogicalUiV2Contract.selectScreens(component, selection, selected)
            Right((component, LogicalUiV2Contract.resolve(model, root, selection), screens))
          }
        }
        bindings.collectFirst { case Left(problem) => problem } match {
          case Some(problem) => Left(problem)
          case None =>
            val admitted = bindings.collect { case Right(value) => value }
            Right(if (components.isEmpty) None else Some(_render(components, admitted)))
        }
      }
    }

  def conclusion(diagnostic: Diagnostic): Conclusion =
    Conclusion.invalidArgumentFault(
      s"${diagnostic.code.code}: path=${diagnostic.path}; reason=${diagnostic.reason}"
    ).withData(diagnostic)

  private def _render(components: Vector[ProjectedComponent],
    v2: Vector[(SourceComponent, LogicalUiV2Contract.Resolved, LogicalUiV2Contract.Screens)] = Vector.empty): Realm = {
    val builder = Realm.Builder()
    components.foreach { component =>
      val stem = component.owner.componentName
      val namespace = component.owner.packageName + ".logicalui"
      val root = "target/scala-3.3.8/src_managed/main/scala/" + namespace.replace('.', '/')
      builder.set(s"$root/${stem}LogicalUiDefinitions.scala", _definitions_source(component, namespace, stem))
      builder.set(s"$root/${stem}LogicalUiMetadataProvider.scala", _provider_source(namespace, stem))
    }
    v2.foreach { case (component, binding, screens) =>
      val namespace = component.owner.packageName + ".logicalui"
      val stem = component.owner.componentName
      val root = "target/scala-3.3.8/src_managed/main/scala/" + namespace.replace('.', '/')
      builder.set(s"$root/${stem}DisplayV2Provider.scala", _v2_provider_source(binding, screens, namespace, stem))
    }
    if (v2.nonEmpty) {
      val names = v2.map { case (component, _, _) =>
        s"${component.owner.packageName}.logicalui.${component.owner.componentName}DisplayV2Provider"
      }
      builder.set("target/scala-3.3.8/resource_managed/main/META-INF/services/org.goldenport.cncf.display.DisplayV2Provider",
        names.mkString("", "\n", "\n"))
    }
    builder.build()
  }

  private def _definitions_source(component: ProjectedComponent, namespace: String, stem: String): String = {
    val definitions = component.definitions.map(_definition).mkString(",\n")
    s"""package $namespace
       |
       |import scala.language.strictEquality
       |
       |import org.goldenport.cncf.display.GeneratedLogicalUiAbi
       |
       |object ${stem}LogicalUiDefinitions {
       |  val definitions: Vector[GeneratedLogicalUiAbi.Definition] = Vector(
       |$definitions
       |  )
       |}
       |""".stripMargin
  }

  private def _provider_source(namespace: String, stem: String): String =
    s"""package $namespace
       |
       |import scala.language.strictEquality
       |
       |import org.goldenport.cncf.display.GeneratedLogicalUiAbi
       |
       |trait ${stem}LogicalUiMetadataProvider extends org.goldenport.cncf.display.GeneratedLogicalUiMetadataProvider {
       |  override def generatedLogicalUiDefinitions: Vector[GeneratedLogicalUiAbi.Definition] =
       |    ${stem}LogicalUiDefinitions.definitions
       |}
       |""".stripMargin

  private def _v2_provider_source(resolved: LogicalUiV2Contract.Resolved,
    screens: LogicalUiV2Contract.Screens, namespace: String, stem: String): String = {
    val selection = resolved.selection
    val listfields = screens.list.itemFields
    val detailfields = screens.detail.sections.flatMap(_.fields)
    val listamount = listfields.find(_.value.bindingId == selection.listAmount).get.id
    val detailamount = detailfields.find(_.value.bindingId == selection.detailAmount).get.id
    val listbinding = resolved.list.binding.asInstanceOf[CqrsModelProjection.ListReadBinding].declaration
    val detailbinding = resolved.detail.binding.asInstanceOf[CqrsModelProjection.ByIdReadBinding]
    def _ordered_(values: Vector[String]): String = values.map(_quote).mkString("Vector(", ", ", ")")
    def _refs_(values: Vector[LogicalUiV2Contract.FieldRef]): String =
      values.map(value => s"${_quote(value.shape)} -> ${_quote(value.field)}").mkString("Set(", ", ", ")")
    val commandcheck = resolved.action match {
      case None => "detailView.group.action.isEmpty"
      case Some(command) =>
        s"detailView.group.action.exists(value => value.id == ${_quote(command.name)} && " +
          s"value.operation.componentId == component.componentId && " +
          s"value.operation.service == ${_quote(command.operation.serviceName)} && " +
          s"value.operation.operation == ${_quote(command.operation.definition.name)})"
    }
    val groups = selection.groupFields.map(_.field).filterNot(_ == selection.lineKey)
    s"""package $namespace
       |
       |import org.goldenport.Consequence
       |import org.goldenport.cncf.display.{DisplayProjectionV2, DisplayV2Provider}
       |import org.goldenport.cncf.dataintegration.ExchangeDescriptor.Direction
       |
       |final class ${stem}DisplayV2Provider extends DisplayV2Provider {
       |  private def _money[A](field: DisplayProjectionV2.FieldBinding[A]): DisplayProjectionV2.FieldBinding[A] =
       |    field.copy(read = value => field.read(value) match {
       |      case result @ DisplayProjectionV2.Value.Money(_, currency) if currency.getCurrencyCode == ${_quote(selection.currency)} => result
       |      case _ => throw new IllegalArgumentException("Display currency does not match CML")
       |    })
       |
       |  private def _quantity[A](field: DisplayProjectionV2.FieldBinding[A]): DisplayProjectionV2.FieldBinding[A] =
       |    field.copy(read = value => field.read(value) match {
       |      case result @ DisplayProjectionV2.Value.Quantity(_, unit) if unit == ${_quote(selection.unit)} => result
       |      case _ => throw new IllegalArgumentException("Display unit does not match CML")
       |    })
       |
       |  override def bindings(component: org.goldenport.cncf.component.Component): Consequence[Vector[DisplayV2Provider.Binding]] =
       |    try {
       |      val (source, summary, detail, list, detailView) = _root_.${selection.factory}(component)
       |      def _operation_(identity: String, service: String, operation: String, shape: String): Boolean =
       |        source.declaration.operations.count(value => value.identity == identity && value.direction == Direction.Output &&
       |          value.service == service && value.operation == operation && value.shape == shape) == 1
       |      def _localized_(label: DisplayProjectionV2.Label): Boolean =
       |        label.translations.contains(${_quote(selection.locale)}) || label.translations.contains(${_quote(java.util.Locale.forLanguageTag(selection.locale).getLanguage)})
       |      val valid = summary.outputType == ${_quote(resolved.list.operation.output.name)} &&
       |        detail.outputType == ${_quote(resolved.detail.operation.output.name)} &&
       |        summary.fields == ${_refs_(selection.listFields)} &&
       |        detail.fields == ${_refs_(selection.detailFields ++ selection.groupFields)} &&
       |        _operation_(summary.operation, ${_quote(resolved.list.operation.serviceName)}, ${_quote(resolved.list.operation.definition.name)}, summary.outputType) &&
       |        _operation_(detail.operation, ${_quote(resolved.detail.operation.serviceName)}, ${_quote(resolved.detail.operation.definition.name)}, detail.outputType) &&
       |        source.maxRows == ${listbinding.maxRows} && source.entityIdField == ${_quote(listbinding.identityField)} &&
       |        source.detailIdProperty == ${_quote(detailbinding.targetId)} &&
       |        list.screenId == ${_quote(screens.listId)} && list.detailScreenId == ${_quote(screens.detailId)} &&
       |        detailView.screenId == ${_quote(screens.detailId)} && detailView.group.id == ${_quote(selection.groupField)} &&
       |        list.row.fields.map(_.id) == ${_ordered_(listfields.map(_.id))} &&
       |        detailView.row.fields.map(_.id) == ${_ordered_(detailfields.map(_.id))} &&
       |        detailView.group.fields.map(_.id) == ${_ordered_(groups)} && $commandcheck &&
       |        (Vector(list.title, detailView.title, detailView.group.title) ++ list.row.fields.map(_.label) ++
       |          detailView.row.fields.map(_.label) ++ detailView.group.fields.map(_.label)).forall(_localized_)
       |      if (!valid) Consequence.argumentInvalid("Display v2 factory does not match CML selections")
       |      else {
       |        val checkedList = list.copy(row = list.row.copy(fields = list.row.fields.map { field =>
       |          if (field.id == ${_quote(listamount)}) _money(field) else field
       |        }))
       |        val checkedDetail = detailView.copy(
       |          row = detailView.row.copy(fields = detailView.row.fields.map { field =>
       |            if (field.id == ${_quote(detailamount)}) _money(field) else field
       |          }),
       |          group = detailView.group.copy(fields = detailView.group.fields.map { field =>
       |            if (field.id == ${_quote(selection.quantity)}) _quantity(field) else field
       |          }))
       |        Consequence.success(Vector(DisplayV2Provider.queryBinding(${_quote(selection.bindingId)}, ${_quote(selection.resourceType)},
       |          DisplayProjectionV2.definitionIdentity, DisplayProjectionV2.version, source, summary, detail, checkedList, checkedDetail)))
       |      }
       |    } catch { case scala.util.control.NonFatal(_) => Consequence.argumentInvalid("Invalid Display v2 factory") }
       |}
       |""".stripMargin
  }

  private def _definition(value: ProjectedDefinition): String =
    s"""    GeneratedLogicalUiAbi.Definition(
       |      ${_quote(value.abiIdentity)}, ${value.abiVersion},
       |      ${_contract(value.semanticContract)},
       |      ${_provenance(value.provenance)},
       |      ${_quote(value.screenId)}, ${_quote(value.definitionRevision)}, ${_quote(value.viewBindingId)},
       |      ${_screen(value.screen)}
       |    )""".stripMargin

  private def _contract(value: ProjectedSemanticContract): String = {
    val driver = value.driver
    s"GeneratedLogicalUiAbi.SemanticContract(${_quote(value.schema)}, ${value.version}, " +
      s"${_quote(value.semanticAuthoritySchema)}, ${_quote(value.assurance)}, " +
      s"GeneratedLogicalUiAbi.DriverReference(${_quote(driver.repository)}, ${_quote(driver.revision)}, " +
      s"${_quote(driver.path)}, ${_quote(driver.scenarioId)}))"
  }

  private def _provenance(value: ProjectedSourceProvenance): String =
    s"GeneratedLogicalUiAbi.SourceProvenance(${_quote(value.producerId)}, ${_quote(value.sourceId)}, ${_quote(value.revision)})"

  private def _screen(value: ProjectedScreen): String = value match {
    case list: ProjectedListDefinition =>
      s"GeneratedLogicalUiAbi.ListDefinition(${_quote(list.title)}, ${_vector(list.itemFields.map(_field))}, " +
        s"GeneratedLogicalUiAbi.DetailTarget(${_quote(list.detailTarget.screenId)}), " +
        s"${_vector(list.actions.map(_action))}, ${_vector(list.itemActions.map(_action))})"
    case detail: ProjectedDetailDefinition =>
      s"GeneratedLogicalUiAbi.DetailDefinition(${_quote(detail.title)}, " +
        s"${_vector(detail.sections.map(_section))}, ${_vector(detail.actions.map(_action))})"
  }

  private def _section(value: ProjectedSectionDefinition): String = {
    val title = value.title.map(text => s"Some(${_quote(text)})").getOrElse("None")
    s"GeneratedLogicalUiAbi.SectionDefinition(${_quote(value.id)}, $title, ${_vector(value.fields.map(_field))})"
  }

  private def _field(value: ProjectedFieldDefinition): String =
    s"GeneratedLogicalUiAbi.FieldDefinition(${_quote(value.id)}, ${_quote(value.label)}, " +
      s"${value.role.constructorReference}, GeneratedLogicalUiAbi.ValueDefinition(${_quote(value.value.bindingId)}, " +
      s"${_vector(value.value.allowedKinds.map(_.constructorReference))}))"

  private def _action(value: ProjectedActionDefinition): String =
    s"GeneratedLogicalUiAbi.ActionDefinition(${_quote(value.id)}, ${_quote(value.label)}, ${_quote(value.bindingId)})"

  private def _vector(values: Vector[String]): String = values.mkString("Vector(", ", ", ")")

  private def _quote(value: String): String = {
    val escaped = value.flatMap {
      case '"' => "\\\""
      case '\\' => "\\\\"
      case '\n' => "\\n"
      case '\r' => "\\r"
      case '\t' => "\\t"
      case '\b' => "\\b"
      case '\f' => "\\f"
      case character if Character.isISOControl(character) =>
        val hex = Integer.toHexString(character.toInt)
        "\\u" + ("0" * (4 - hex.length)) + hex
      case character => character.toString
    }
    "\"" + escaped + "\""
  }
}

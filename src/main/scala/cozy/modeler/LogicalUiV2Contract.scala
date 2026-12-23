package cozy.modeler

import org.goldenport.kaleidox.{Model => KaleidoxModel}
import org.goldenport.record.v2.MOne
import CqrsModelSource._
import CqrsModelProjection._

/** Explicit v2 selections resolved against the component's actual CQRS outputs. */
private[modeler] object LogicalUiV2Contract {
  final case class FieldRef(shape: String, field: String)
  final case class Selection(
    factory: String,
    bindingId: String,
    resourceType: String,
    listView: String,
    detailView: String,
    listFields: Vector[FieldRef],
    detailFields: Vector[FieldRef],
    groupField: String,
    groupFields: Vector[FieldRef],
    lineKey: String,
    listAmount: String,
    detailAmount: String,
    quantity: String,
    currency: String,
    unit: String,
    locale: String,
    action: Option[String],
    source: Location
  )
  final case class Resolved(selection: Selection, list: Read, detail: Read, group: ValueShape, action: Option[Command])

  final case class Screens(listId: String, list: LogicalUiProducer.ListScreen, detailId: String, detail: LogicalUiProducer.DetailScreen)

  def selectScreens(component: LogicalUiProducer.SourceComponent, selection: Selection,
    selectedDetail: String): Screens = {
    val lists = component.definitions.collect {
      case definition if definition.viewBindingId == selection.listView => definition.screen match {
        case screen: LogicalUiProducer.ListScreen => Some((definition.screenId, screen))
        case _ => None
      }
    }.flatten
    val details = component.definitions.collect {
      case definition if definition.viewBindingId == selection.detailView => definition.screen match {
        case screen: LogicalUiProducer.DetailScreen => Some((definition.screenId, screen))
        case _ => None
      }
    }.flatten
    (lists, details) match {
      case (Vector((listid, list)), Vector((id, detail))) if id == selectedDetail && list.detailTarget.screenId == id =>
        Screens(listid, list, id, detail)
      case _ => invalid("incompatible binding", selection.source, "v2 selection requires one linked List and selected Detail")
    }
  }

  def resolve(model: KaleidoxModel, root: Root, selection: Selection): Resolved = {
    val source = selection.source
    if (selection.factory == null || !selection.factory.matches("[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)+"))
      invalid("unsupported declaration", source, "v2 factory must be a qualified Scala method")
    if (!Vector(selection.bindingId, selection.resourceType).forall(value =>
      value != null && value.matches("[A-Za-z][A-Za-z0-9_-]*")))
      invalid("unsupported declaration", source, "v2 binding and resource identities must be explicit identifiers")
    def _read_(name: String): Read = root.reads.filter(_.viewName == name) match {
      case Vector(value) => value
      case Vector() => invalid("missing declaration", source, s"VIEW '$name' has no Query")
      case _ => invalid("ambiguous declaration", source, s"VIEW '$name' has multiple Queries")
    }
    val list = _read_(selection.listView)
    val detail = _read_(selection.detailView)
    if (list == detail || !list.binding.isInstanceOf[ListReadBinding] || !detail.binding.isInstanceOf[ByIdReadBinding])
      invalid("incompatible binding", source, "v2 requires distinct bounded-list and by-ID Queries")
    val groupfield = detail.operation.output.fields.filter(_.name == selection.groupField) match {
      case Vector(value) if Set("*", "+")(value.multiplicity.mark) => value
      case _ => invalid("incompatible binding", source, "group must select one repeated detail field")
    }
    val groupdecl = declarations(model, "value").filter(_.name == groupfield.typeName) match {
      case Vector(value) => value
      case Vector() => invalid("missing declaration", source, s"group type '${groupfield.typeName}' is not declared")
      case _ => invalid("ambiguous declaration", source, s"group type '${groupfield.typeName}' is ambiguous")
    }
    val group = ValueShape(groupdecl.name, groupdecl.fields, groupdecl.source)
    def _fields_(shape: ValueShape, refs: Vector[FieldRef]): Unit = {
      if (refs.isEmpty || refs.distinct.size != refs.size)
        invalid("incompatible binding", source, s"'${shape.name}' requires unique selected fields")
      refs.foreach { ref =>
        if (ref.shape != shape.name || shape.fields.count(_.name == ref.field) != 1)
          invalid("incompatible binding", source, s"'${ref.shape}.${ref.field}' is not a field of '${shape.name}'")
        val field = shape.fields.find(_.name == ref.field).get
        val scalar = Set("string", "integer", "boolean", "decimal", "date", "instant")
        val isgroup = shape.name == detail.operation.output.name && field.name == selection.groupField && field.typeName == group.name
        if (!scalar(field.typeName.toLowerCase(java.util.Locale.ROOT)) &&
            !isgroup)
          invalid("unsupported declaration", source, s"'${ref.shape}.${ref.field}' requires an Exchange-compatible explicit type")
        if (!isgroup && field.multiplicity != MOne)
          invalid("incompatible binding", source, s"'${ref.shape}.${ref.field}' must be required and single-valued")
      }
    }
    _fields_(list.operation.output, selection.listFields)
    _fields_(detail.operation.output, selection.detailFields)
    _fields_(group, selection.groupFields)
    val identity = list.binding.asInstanceOf[ListReadBinding].declaration.identityField
    def _required_(shape: ValueShape, refs: Vector[FieldRef], name: String, types: Set[String]): Unit = {
      val matches = shape.fields.filter(_.name == name)
      if (matches.size != 1 || matches.head.multiplicity != MOne ||
          !types(matches.head.typeName.toLowerCase(java.util.Locale.ROOT)) ||
          !refs.contains(FieldRef(shape.name, name)))
        invalid("incompatible binding", source, s"'${shape.name}.$name' must be a selected required compatible field")
    }
    val numbertypes = Set("integer")
    Vector(list.operation.output -> selection.listFields, detail.operation.output -> selection.detailFields).foreach {
      case (shape, refs) =>
        _required_(shape, refs, identity, Set("string"))
        _required_(shape, refs, "revision", Set("integer"))
    }
    _required_(list.operation.output, selection.listFields, selection.listAmount, numbertypes)
    _required_(detail.operation.output, selection.detailFields, selection.detailAmount, numbertypes)
    _required_(group, selection.groupFields, selection.quantity, numbertypes)
    if (selection.quantity == selection.lineKey)
      invalid("incompatible binding", source, "group quantity and line key must be distinct")
    if (!selection.detailFields.contains(FieldRef(detail.operation.output.name, selection.groupField)))
      invalid("incompatible binding", source, "detail selection must include its repeated group field")
    val key = group.fields.filter(_.name == selection.lineKey)
    if (key.size != 1 || key.head.multiplicity != MOne ||
        !key.head.typeName.equalsIgnoreCase("integer") ||
        !selection.groupFields.contains(FieldRef(group.name, selection.lineKey)))
      invalid("incompatible binding", source, "group line key requires a selected single integer field")
    if (scala.util.Try(java.util.Currency.getInstance(selection.currency)).isFailure)
      invalid("unsupported declaration", source, "currency must be an explicit ISO currency")
    if (selection.unit.isEmpty || selection.unit != selection.unit.trim || selection.unit.exists(_.isControl))
      invalid("unsupported declaration", source, "unit must be explicit nonempty text")
    if (selection.locale.isEmpty || java.util.Locale.forLanguageTag(selection.locale).toLanguageTag != selection.locale)
      invalid("unsupported declaration", source, "locale must be a canonical language tag")
    val action = selection.action.map { name =>
      root.commands.filter(_.name == name) match {
        case Vector(value) => value
        case _ => invalid("incompatible binding", source, s"action '$name' must select one aggregate command")
      }
    }
    Resolved(selection, list, detail, group, action)
  }
}

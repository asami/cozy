package cozy.modeler

import org.goldenport.kaleidox.{Model => KaleidoxModel}
import org.goldenport.kaleidox.model.OperationModel
import org.goldenport.record.v2.{MOne, Multiplicity}
import org.simplemodeling.model.MBuiltinStructuredDataType
import CqrsModelSource._

/** Resolves explicit Aggregate and View bindings before generation can select conventional services. */
private[modeler] object CqrsModelProjection {
  final case class ValueShape(name: String, fields: Vector[Field], source: Location)
  final case class OwnedValue(field: Field, value: ValueShape, localKey: Field, source: Location)
  final case class Operation(
    serviceName: String,
    definition: OperationModel.NormalizedOperationDefinition,
    input: ValueShape,
    output: ValueShape,
    source: Location
  )
  final case class Command(
    name: String,
    operation: Operation,
    events: Vector[Location],
    implementation: String,
    targetId: String,
    observedRevision: String,
    source: Location
  )
  sealed trait ReadBinding { def implementation: String }
  final case class ByIdReadBinding(implementation: String, targetId: String) extends ReadBinding
  final case class ListReadBinding(implementation: String, declaration: CqrsListQuery.Declaration) extends ReadBinding
  final case class Read(name: String, viewName: String, operation: Operation, binding: ReadBinding, source: Location)
  final case class Display(definition: LogicalUiProducer.Definition, source: Location)
  final case class Root(
    componentName: String,
    entityName: String,
    fields: Vector[Field],
    ownedValues: Vector[OwnedValue],
    commands: Vector[Command],
    reads: Vector[Read],
    sourceEvents: Vector[Location],
    displays: Vector[Display],
    source: Location
  )

  private val _qualified_implementation = "[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)+"

  def contracts(
    model: KaleidoxModel,
    builder: Modeler.ModelBuilder,
    operations: ModelServiceOperationProjector
  ): Vector[Root] = {
    val entities = declarations(model, "entity")
    val explicit = entities.filter { entity =>
      val commands = _leaves(entity, "aggregate", "command")
      val queries = _leaves(entity, "view", "query")
      (commands ++ queries).exists(_.properties.exists(_._1 == "operation")) ||
        commands.exists(_.properties.exists { case (key, value) =>
          key == "target id" || key == "observed revision" ||
            (key == "implementation" && value.matches(_qualified_implementation))
        }) ||
        (commands.exists(_.properties.exists(_._1 == "input")) &&
          queries.exists(_.properties.exists(_._1 == "view")))
    }
    if (explicit.isEmpty) Vector.empty
    else {
      val roots = explicit.map { candidate =>
        val entity = requireOne(candidate, candidate.name, entities.filter(_.name == candidate.name))
        val schema = builder.entity.classes.get(entity.name).getOrElse(
          invalid("missing normalization", entity.source, s"ENTITY '${entity.name}' has no normalized schema")
        ).schemaClass
        val aggregate = schema.aggregate.getOrElse(
          invalid("missing normalization", entity.source, "AGGREGATE metadata was not retained")
        )
        val view = schema.view
        val commanddeclarations = _leaves(entity, "aggregate", "command")
        val querydeclarations = _leaves(entity, "view", "query")
        val commands = commanddeclarations.map { declaration =>
          requireOne(declaration, declaration.name, commanddeclarations.filter(_.name == declaration.name))
          val command = aggregate.commands.find(_.name == declaration.name).getOrElse(
            invalid("missing normalization", declaration.source, s"COMMAND '${declaration.name}' was not retained")
          )
          val operation = _operation(model, builder, operations, entity, declaration, "command")
          val declaredinput = declaration.requireProperty("input")
          if (operation.input.name != declaredinput)
            invalid("incompatible binding", declaration.source, s"INPUT '$declaredinput' differs from '${operation.input.name}'")
          val events = _events(model, declaration, command.events)
          val implementation = declaration.requireProperty("implementation")
          val target = declaration.requireProperty("target id")
          val revision = declaration.requireProperty("observed revision")
          if (!implementation.matches(_qualified_implementation))
            invalid("incompatible binding", declaration.source, s"invalid IMPLEMENTATION '$implementation'")
          def _required_field_(name: String, typename: String): Unit = {
            val fields = operation.input.fields.filter(_.name == name)
            if (fields.size != 1 || !fields.head.typeName.equalsIgnoreCase(typename) || fields.head.multiplicity != MOne)
              invalid("incompatible binding", declaration.source, s"'$name' requires a single required $typename input")
          }
          _required_field_(target, "entityid")
          _required_field_(revision, "long")
          if (target == revision)
            invalid("incompatible binding", declaration.source, "TARGET ID and OBSERVED REVISION must be distinct")
          if (operation.output.fields.exists { output =>
            !operation.input.fields.exists(input => input.name == output.name &&
              input.typeName.equalsIgnoreCase(output.typeName) && input.multiplicity == output.multiplicity)
          })
            invalid("incompatible binding", declaration.source, "OUTPUT fields must resolve to matching input fields")
          if ((operation.input.fields ++ operation.output.fields).exists(field =>
            !field.name.matches("[A-Za-z_][A-Za-z0-9_]*")))
            invalid("incompatible binding", declaration.source, "typed binding fields must be Scala identifiers")
          val conventional = Set(s"update${entity.name}", s"update${entity.name}Record")
          if (conventional.contains(operation.definition.name))
            invalid("ambiguous binding", declaration.source,
              s"operation '${operation.serviceName}.${operation.definition.name}' collides with a conventional update")
          Command(declaration.name, operation, events, implementation, target, revision, declaration.source)
        }
        val reads = querydeclarations.map { declaration =>
          requireOne(declaration, declaration.name, querydeclarations.filter(_.name == declaration.name))
          val normalizedview = view.getOrElse(
            invalid("missing normalization", declaration.source, "VIEW metadata was not retained")
          )
          val name = declaration.requireProperty("view")
          if (!normalizedview.viewNames.contains(name))
            invalid("missing declaration", declaration.source, s"VIEW '$name' is not declared on '${entity.name}'")
          if (!normalizedview.queries.exists(_.name == declaration.name))
            invalid("missing normalization", declaration.source, s"QUERY '${declaration.name}' was not retained")
          val operation = _operation(model, builder, operations, entity, declaration, "query")
          val binding = {
            val implementation = declaration.requireProperty("implementation")
            if (!implementation.matches(_qualified_implementation))
              invalid("incompatible binding", declaration.source, s"invalid IMPLEMENTATION '$implementation'")
            CqrsListQuery.resolve(declaration, operation.input.fields, operation.output.fields) match {
              case Some(list) => ListReadBinding(implementation, list)
              case None =>
                val target = declaration.requireProperty("target id")
                val fields = operation.input.fields.filter(_.name == target)
                if (operation.input.fields.size != 1 || fields.size != 1 || !fields.head.typeName.equalsIgnoreCase("entityid") || fields.head.multiplicity != MOne)
                  invalid("incompatible binding", declaration.source, s"'$target' requires exactly one input field, a required entityid")
                ByIdReadBinding(implementation, target)
            }
          }
          Read(declaration.name, name, operation, binding, declaration.source)
        }
        reads.foreach { read =>
          val conflicts = reads.filter(_.viewName == read.viewName)
          if (conflicts.size > 1)
            invalid("ambiguous declaration", read.source, s"VIEW '${read.viewName}' identifies ${conflicts.map(_.source).mkString(", ")}")
          val operations = reads.filter(x => x.operation.serviceName == read.operation.serviceName &&
            x.operation.definition.name == read.operation.definition.name)
          if (operations.size > 1)
            invalid("ambiguous binding", read.source, s"operation '${read.operation.serviceName}.${read.operation.definition.name}' identifies multiple reads")
        }
        val references = (commands.map(_.operation.serviceName) ++ reads.map(_.operation.serviceName)).distinct
        val components = declarations(model, "component").filter { component =>
          val services = component.childrenNamed("service").flatMap(_.children).map(_.name)
          references.exists(services.contains)
        }
        val component = requireOne(entity, "COMPONENT owner", components)
        val ownedservices = component.childrenNamed("service").flatMap(_.children).map(_.name)
        references.filterNot(ownedservices.contains).headOption.foreach { name =>
          invalid("missing declaration", entity.source, s"SERVICE '$name' is not owned by COMPONENT '${component.name}'")
        }
        val fields = entity.fields
        val ownedvalues = _owned_values(model, builder, entity, fields)
        val viewdeclarations = entity.childrenNamed("view")
        val events = if (viewdeclarations.isEmpty) Vector.empty else {
          val declaration = requireOne(entity, "VIEW", viewdeclarations)
          val normalizedview = view.getOrElse(
            invalid("missing normalization", declaration.source, "VIEW metadata was not retained")
          )
          _events(model, declaration, normalizedview.sourceEvents)
        }
        _validate_field_types(model, fields ++ ownedvalues.flatMap(_.value.fields) ++
          commands.flatMap(x => x.operation.input.fields ++ x.operation.output.fields) ++
          reads.flatMap(x => x.operation.input.fields ++ x.operation.output.fields))
        Root(component.name, entity.name, fields, ownedvalues, commands, reads, events, Vector.empty, entity.source)
      }
      _with_displays(model, roots)
    }
  }

  private def _leaves(entity: Declaration, section: String, group: String): Vector[Declaration] =
    entity.childrenNamed(section).flatMap { parent =>
      parent.children.filter { child =>
        child.section.keyForModel.equalsIgnoreCase(group) || child.section.keyForModel.equalsIgnoreCase(group + "s")
      }
    }.flatMap(_.children)

  private def _events(model: KaleidoxModel, declaration: Declaration, names: Vector[String]): Vector[Location] = {
    val events = declarations(model, "event")
    names.map(name => requireOne(declaration, name, events.filter(_.name == name)).source)
  }

  private def _shape(declaration: Declaration): ValueShape =
    ValueShape(declaration.name, declaration.fields, declaration.source)

  private def _validate_field_types(model: KaleidoxModel, fields: Vector[Field]): Unit = {
    val types = Vector("value", "entity", "datatype", "powertype", "command", "query")
      .flatMap(kind => declarations(model, kind))
    def _visit_(pending: Vector[Field], seen: Set[String]): Unit = pending.headOption.foreach { field =>
      val name = field.typeName.trim
      val normalized = name.toLowerCase(java.util.Locale.ROOT)
      val builtin = MBuiltinStructuredDataType.get(name).isDefined ||
        org.goldenport.record.v2.DataType.get(normalized).exists(x =>
          x != org.goldenport.record.v2.XString || normalized == "string") ||
        Set("entityid", "year", "yearmonth", "month", "monthday", "day", "duration", "blob", "clob",
          "datetime", "date_time", "instant", "localdate", "localtime", "localdatetime", "uuid").contains(normalized) ||
        PredefinedScalarCatalog.get(normalized).isDefined
      if (builtin || seen.contains(name)) _visit_(pending.tail, seen)
      else {
        val candidates = types.filter(_.name == name)
        val declaration = candidates match {
          case Vector(value) => value
          case Vector() => invalid("missing declaration", field.source, s"type '$name' is not declared")
          case _ => invalid("ambiguous declaration", field.source, s"type '$name' is declared at ${candidates.map(_.source).mkString(", ")}")
        }
        _visit_(declaration.fields ++ pending.tail, seen + name)
      }
    }
    _visit_(fields, Set.empty)
  }

  private def _operation(
    model: KaleidoxModel,
    builder: Modeler.ModelBuilder,
    operations: ModelServiceOperationProjector,
    entity: Declaration,
    referrer: Declaration,
    kind: String
  ): Operation = {
    val reference = referrer.requireProperty("operation")
    val (servicename, operationname) = reference.split("\\.", -1).toVector match {
      case Vector(owner, name) if owner.nonEmpty && name.nonEmpty => owner -> name
      case _ => invalid("unsupported declaration", referrer.source, s"operation '$reference' requires SERVICE.operation")
    }
    val service = requireOne(referrer, servicename, declarations(model, "service").filter(_.name == servicename))
    val declaration = requireOne(referrer, reference, service.childrenNamed("operation").flatMap(_.children).filter(_.name == operationname))
    val serviceclass = builder.service.classes.get(servicename)
    val contract = serviceclass.flatMap(_.operations.operations.get(operationname)).getOrElse(
      invalid("missing normalization", declaration.source, s"operation '$reference' was not retained")
    )
    val leaf = builder.serviceOperationLeafContractsByService.get(servicename).flatMap(_.get(operationname))
    val types = declarations(model, "command") ++ declarations(model, "query") ++
      declarations(model, "value") ++ declarations(model, "entity") ++ declarations(model, "datatype") ++
      declarations(model, "powertype")
    val input = _operation_shape(declaration, contract.input.tpe.orElse(leaf.flatMap(_.inputType)), "INPUT", kind, types)
    val output = _operation_shape(declaration, contract.output.tpe.orElse(leaf.flatMap(_.outputType)), "OUTPUT", "value", types)
    val definition = operations.normalizedServiceOperationDefinition(servicename, operationname).getOrElse(
      invalid("missing normalization", declaration.source, s"operation '$reference' has no normalized definition")
    )
    if (!definition.kind.toString.equalsIgnoreCase(kind))
      invalid("incompatible binding", referrer.source, s"operation '$reference' must have type $kind")
    if (!definition.entityName.contains(entity.name))
      invalid("incompatible binding", declaration.source, s"operation '$reference' must name ENTITY '${entity.name}'")
    if (definition.inputType != input.name || definition.outputType != output.name)
      invalid("missing normalization", declaration.source, s"operation '$reference' did not retain the declared INPUT and OUTPUT")
    Operation(servicename, definition, input, output, declaration.source)
  }

  private def _operation_shape(
    operation: Declaration,
    typename: Option[String],
    direction: String,
    kind: String,
    declarations: Vector[Declaration]
  ): ValueShape = {
    val name = typename.getOrElse(invalid("missing declaration", operation.source, s"requires $direction TYPE"))
    val declaration = requireOne(operation, name, declarations.filter(_.name == name))
    if (!declaration.source.sectionPath.head.equalsIgnoreCase(kind))
      invalid("incompatible binding", operation.source, s"$direction '$name' must name a $kind declaration")
    _shape(declaration)
  }

  private def _owned_values(
    model: KaleidoxModel,
    builder: Modeler.ModelBuilder,
    root: Declaration,
    fields: Vector[Field]
  ): Vector[OwnedValue] = {
    val relationships = declarations(model, "relationship")
    val owned = builder.relationships.filter(_.sourceEntityName == root.name)
      .filter(_.storageMode == "embedded-value-object")
    owned.map { relationship =>
      val declaration = requireOne(root, relationship.name, relationships.filter(_.name == relationship.name))
        val fieldname = declaration.childText("value field")
        if (owned.count(_.valueField.contains(fieldname)) != 1)
          invalid("ambiguous ownership", declaration.source, s"'${root.name}.$fieldname' has multiple embedded relationships")
        val field = fields.find(_.name == fieldname).getOrElse(
          invalid("missing declaration", declaration.source, s"VALUE FIELD '$fieldname' is not declared on '${root.name}'")
        )
        val target = relationship.targetEntityName
        val candidates = declarations(model, "value") ++ declarations(model, "entity")
        val value = requireOne(declaration, target, candidates.filter(_.name == target))
        if (field.typeName != target || !value.source.sectionPath.head.equalsIgnoreCase("value"))
          invalid("incompatible binding", declaration.source, s"VALUE FIELD '$fieldname' must reference VALUE '$target'")
        val repeated = Set("*", "+").contains(field.multiplicity.mark)
        if (!repeated || !relationship.multiplicity.flatMap(Multiplicity.get).contains(field.multiplicity))
          invalid("incompatible binding", declaration.source, s"VALUE FIELD '$fieldname' requires matching repeated multiplicities")
        val shape = _shape(value)
        val keyname = declaration.childText("local key field")
        val key = shape.fields.find(_.name == keyname).getOrElse(
          invalid("missing declaration", declaration.source, s"LOCAL KEY FIELD '$keyname' is not declared on '$target'")
        )
        if (key.multiplicity != MOne)
          invalid("incompatible binding", key.source, s"LOCAL KEY FIELD '$keyname' must have multiplicity 1")
        OwnedValue(field, shape, key, declaration.source)
    }
  }

  private def _with_displays(model: KaleidoxModel, roots: Vector[Root]): Vector[Root] = {
    val components = LogicalUiProducerCml.definitions(model).fold(
      diagnostic => invalid("unsupported declaration", Location(Vector(diagnostic.path), None), diagnostic.reason),
      identity
    )
    roots.map { root =>
      val entity = declarations(model, "entity").find(_.name == root.entityName).get
      val viewdeclarations = entity.childrenNamed("view")
      if (viewdeclarations.isEmpty) root else {
        val view = requireOne(entity, "VIEW", viewdeclarations)
        if (!view.properties.exists(_._1 == "display") &&
            components.exists(component => component.owner.componentName == root.componentName && component.v2.nonEmpty))
          invalid("missing declaration", view.source, "v2 requires an explicitly selected DISPLAY")
        val displays = if (!view.properties.exists(_._1 == "display")) Vector.empty else {
          val name = view.requireProperty("display")
          val candidates = components.filter(_.owner.componentName == root.componentName)
            .flatMap(_.definitions).filter(_.screenId == name)
          val definition = candidates match {
            case Vector(value) => value
            case Vector() => invalid("missing declaration", view.source, s"DISPLAY '$name' is not declared")
            case _ => invalid("ambiguous declaration", view.source, s"DISPLAY '$name' identifies multiple displays")
          }
          components.filter(_.owner.componentName == root.componentName).foreach { component =>
            component.v2.foreach { selection =>
              val screens = LogicalUiV2Contract.selectScreens(component, selection, definition.screenId)
              val resolved = LogicalUiV2Contract.resolve(model, root, selection)
              val listfields = screens.list.itemFields
              val detailfields = screens.detail.sections.flatMap(_.fields)
              def _selected_(fields: Vector[LogicalUiProducer.Field], shape: ValueShape,
                selected: Vector[LogicalUiV2Contract.FieldRef], amount: String): Unit = {
                if (fields.exists(field => !selected.contains(LogicalUiV2Contract.FieldRef(shape.name, field.value.bindingId))) ||
                    fields.count(_.value.bindingId == amount) != 1)
                  invalid("incompatible binding", selection.source, s"v2 presentation fields must select declared '${shape.name}' fields and one amount")
                fields.foreach { field =>
                  val declaration = shape.fields.find(_.name == field.value.bindingId).get
                  val kind = declaration.typeName.toLowerCase(java.util.Locale.ROOT) match {
                    case "string" => Some(LogicalUiProducer.StaticValueKind.Text)
                    case "integer" | "decimal" => Some(LogicalUiProducer.StaticValueKind.Number)
                    case _ => None
                  }
                  if (!kind.exists(k => field.value.allowedKinds == Vector(k)))
                    invalid("incompatible binding", selection.source, s"presentation field '${field.id}' has incompatible kind or cardinality for '${shape.name}.${declaration.name}'")
                }
              }
              _selected_(listfields, resolved.list.operation.output, selection.listFields, selection.listAmount)
              _selected_(detailfields, resolved.detail.operation.output, selection.detailFields, selection.detailAmount)
            }
          }
          val source = Location(Vector("LOGICAL-UI", definition.screenId), None)
          val reads = root.reads.filter(_.viewName == definition.viewBindingId)
          val read = reads match {
            case Vector(value) => value
            case Vector() => invalid("missing declaration", source, s"VIEW '${definition.viewBindingId}' is not declared")
            case _ => invalid("ambiguous declaration", source, s"VIEW '${definition.viewBindingId}' identifies multiple reads")
          }
          val fields = definition.screen match {
            case screen: LogicalUiProducer.ListScreen => screen.itemFields
            case screen: LogicalUiProducer.DetailScreen => screen.sections.flatMap(_.fields)
          }
          fields.foreach { field =>
            val binding = field.value.bindingId
            if (!read.operation.output.fields.exists(_.name == binding))
              invalid("missing declaration", source, s"field '${field.id}' refers to '$binding' absent from '${read.operation.output.name}'")
          }
          Vector(Display(definition, source))
        }
        root.copy(displays = displays)
      }
    }
  }
}

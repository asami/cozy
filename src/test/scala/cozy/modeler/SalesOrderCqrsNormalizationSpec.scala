package cozy.modeler

import java.nio.file.{Files, Paths}
import org.goldenport.cli.Environment
import org.goldenport.kaleidox.{Config => KaleidoxConfig, Model => KaleidoxModel}
import org.goldenport.realm.Realm
import org.goldenport.tree.TreeNode
import org.scalacheck.{Gen, Prop, Test}
import org.scalatest.{GivenWhenThen, LoneElement}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.simplemodeling.model.{MComponent, MEntity, MValue}

final class SalesOrderCqrsNormalizationSpec extends AnyWordSpec with Matchers with GivenWhenThen with LoneElement {
  private val _fixture = Paths.get("src/test/fixtures/sales-order-cqrs/sales-order.cml")
  private val _config = KaleidoxConfig.default.withoutLocation
  private val _line_fields = Vector(
    "| lineNo | int | 1 |",
    "| sku | string | 1 |",
    "| unitPrice | long | 1 |",
    "| quantity | int | 1 |",
    "| subtotal | long | 1 |"
  )

  "SalesOrder CQRS normalization" should {
    "select the committed-event writer only for a valid embedded request-key command" in {
      Given("the existing command and an embedded version of the same model")
      val source = Files.readString(_fixture)
      val base = "# ENTITY\n\n## SimpleEntity\n\n### ATTRIBUTE\n\n| name | type | multiplicity |\n|------|------|--------------|\n| id | entityid | 1 |\n\n## SalesOrder\n\n### features\n\nextends = [\"SimpleEntity\"]"
      val withbase = _replace_first(source, "# ENTITY\n\n## SalesOrder", base)
      val embedded = _replace_first(withbase, "| id | entityid | 1 |\n| orderNumber | string | 1 |", "| orderNumber | string | 1 |")
      val command = "## ChangeLineQuantity\n\n| name | type | multiplicity |\n|------|------|--------------|\n| orderId | entityid | 1 |\n| lineNo | int | 1 |\n| quantity | int | 1 |\n| observedRevision | long | 1 |"
      def _with_key_(text: String, field: String): String = _replace_first(text, command, command + "\n" + field)
      def _generated_(text: String): String = {
        val model = _builder(text).build()
        val realm = new ScalaGenerator(Environment.createJaJp(), model).generate(model.root).tree
        def _contents_(node: TreeNode[Realm.Data]): Vector[String] =
          node.getContent.collect { case data: Realm.StringData => data.string }.toVector ++
            node.children.toVector.flatMap(_contents_)
        _contents_(realm.backendRoot).mkString("\n")
      }

      When("the embedded model declares the required request key")
      val generated = _generated_(_with_key_(embedded, "| requestKey | string | 1 |"))
      Then("the normal command uses the typed writer and its supplied canonical arguments")
      generated should include ("aggregate_update_observed_with_events_c")
      And("the same declared command generates without View or Display metadata")
      val commandonly = _with_key_(embedded, "| requestKey | string | 1 |")
        .replaceAll("(?s)### VIEW\\n.*?(?=# VALUE)", "")
        .replaceAll("(?s)# LOGICAL-UI.*", "")
      val commandgenerated = _generated_(commandonly)
      commandgenerated should include ("aggregate_update_observed_with_events_c")
      commandgenerated should include ("salesorder.application.SalesOrderCommands.changeLineQuantity(current, value0.toInt, value1.toInt)")
      And("each remaining typed command marker requires the rest of its binding")
      val markers = Vector(
        "- OPERATION :: SalesOrderService.changeLineQuantity\n",
        "- IMPLEMENTATION :: salesorder.application.SalesOrderCommands.changeLineQuantity\n",
        "- TARGET ID :: orderId\n",
        "- OBSERVED REVISION :: observedRevision\n"
      )
      markers.zipWithIndex.foreach { case (remaining, index) =>
        val partial = markers.filterNot(_ == remaining).foldLeft(commandonly) { (text, marker) =>
          _replace_first(text, marker, "")
        }
        val error = intercept[Exception](_generated_(partial))
        error.getMessage should include ("ENTITY/SalesOrder/AGGREGATE/COMMAND/changeLineQuantity")
        val missing = if (index == 0) "implementation" else "operation"
        error.getMessage should include (s"requires '$missing'")
      }
      And("an independent conventional Display remains generatable without an aggregate View")
      val conventional = _with_key_(embedded, "| requestKey | string | 1 |")
        .replaceAll("(?s)### VIEW\\n.*?(?=# VALUE)", "")
      _generated_(conventional) should include ("aggregate_update_observed_with_events_c")
      generated should include ("ComponentMutationArguments.ObjectValue(Vector(")
      generated should include ("salesorder.entity.aggregate.SalesOrder.createC")
      generated should include ("salesorder.application.SalesOrderCommands.changeLineQuantity(current, value0.toInt, value1.toInt)")
      And("the existing detached command retains its prior path")
      val legacy = _generated_(source)
      legacy should include ("aggregate_update_observed_snapshot_c")
      legacy should not include "aggregate_update_observed_with_events_c"
      And("malformed opt-ins do not silently fall back")
      Vector(_with_key_(source, "| requestKey | string | 1 |"),
        _with_key_(embedded, "| requestKey | int | 1 |"),
        _with_key_(embedded, "| requestKey | string | ? |")).foreach { invalid =>
        intercept[Exception](_builder(invalid).build())
      }
    }

    "admit an explicit bounded list declaration and reject malformed bindings" in {
      Given("a list declaration with one limit and a revision-bearing row shape")
      val source = Files.readString(_fixture)
      val old = "- TARGET ID :: orderId\n\n##### readDetail"
      val list = "- READ MODE :: list\n- LIMIT FIELD :: limit\n- MAX ROWS :: 64\n- IDENTITY FIELD :: id\n\n##### readDetail"
      def _declaration_(text: String): CqrsModelSource.Declaration = {
        val model = KaleidoxModel.parse(_config, _replace_first(source, old, text))
        val entity = CqrsModelSource.declarations(model, "entity").find(_.name == "SalesOrder").get
        entity.childrenNamed("view").head.childrenNamed("query").head.children.find(_.name == "readSummary").get
      }
      val declaration = _declaration_(list)
      val location = declaration.source
      def _field_(name: String, kind: String): CqrsModelSource.Field =
        CqrsModelSource.Field(name, kind, org.goldenport.record.v2.MOne, location)
      val input = Vector(_field_("limit", "int"))
      val output = Vector(_field_("id", "string"), _field_("revision", "integer"))

      When("the explicit declaration is resolved")
      val resolved = CqrsListQuery.resolve(declaration, input, output)
      Then("the bound and limit identity are retained")
      resolved shouldBe Some(CqrsListQuery.Declaration("limit", 64, "id"))

      And("missing, ambiguous and incompatible inputs are refused")
      val invalid = Vector(
        () => CqrsListQuery.resolve(_declaration_(list.replace("- MAX ROWS :: 64\n", "")), input, output),
        () => CqrsListQuery.resolve(_declaration_(list.replace("64", "0")), input, output),
        () => CqrsListQuery.resolve(_declaration_(list.replace("- MAX ROWS :: 64", "- MAX ROWS :: 64\n- MAX ROWS :: 32")), input, output),
        () => CqrsListQuery.resolve(_declaration_(list.replace("- READ MODE :: list", "- READ MODE :: list\n- TARGET ID :: orderId")), input, output),
        () => CqrsListQuery.resolve(_declaration_(list.replace("- READ MODE :: list\n", "")), input, output),
        () => CqrsListQuery.resolve(_declaration_(list.replace("- LIMIT FIELD :: limit", "- LIMIT FIELD :: pageSize")), input, output),
        () => CqrsListQuery.resolve(_declaration_(list.replace("- IDENTITY FIELD :: id", "- IDENTITY FIELD :: missing")), input, output),
        () => CqrsListQuery.resolve(declaration, input :+ _field_("extra", "int"), output),
        () => CqrsListQuery.resolve(declaration, input, output.filterNot(_.name == "revision")),
        () => CqrsListQuery.resolve(declaration, input, Vector(_field_("id", "string"), _field_("revision", "long")))
      )
      invalid.foreach { run =>
        val error = intercept[Exception](run())
        error.getMessage should include ("ENTITY/SalesOrder/VIEW/QUERY/readSummary")
      }
      CqrsListQuery.resolve(_declaration_(old), Vector.empty, Vector.empty) shouldBe None
    }

    "refuse an explicit list over a detached revision entity" in {
      Given("a list declaration on the existing detached model")
      val source = _list_source(Files.readString(_fixture))
      When("the ordinary generator encounters this declaration")
      val error = intercept[Exception](_builder(source).build())
      Then("it refuses instead of generating a by-ID read or synthesizing revisions")
      error.getMessage should include ("ENTITY/SalesOrder/VIEW/QUERY/readSummary")
      error.getMessage should include ("list snapshots require an embedded revision entity")
    }

    "generate a bounded Store list from embedded snapshots" in {
      Given("the same list declaration with an explicit SimpleEntity revision model")
      val source = _list_source(Files.readString(_fixture))
      val base = "# ENTITY\n\n## SimpleEntity\n\n### ATTRIBUTE\n\n| name | type | multiplicity |\n|------|------|--------------|\n| id | entityid | 1 |\n\n## SalesOrder\n\n### features\n\nextends = [\"SimpleEntity\"]"
      val withbase = _replace_first(source, "# ENTITY\n\n## SalesOrder", base)
      val embedded = _replace_first(withbase,
        "| id | entityid | 1 |\n| orderNumber | string | 1 |",
        "| orderNumber | string | 1 |")
      When("the ordinary modeler generates the Scala operation")
      val model = _builder(embedded).build()
      val realm = new ScalaGenerator(Environment.createJaJp(), model).generate(model.root).tree
      def _contents_(node: TreeNode[Realm.Data]): Vector[String] =
        node.getContent.collect { case data: Realm.StringData => data.string }.toVector ++
          node.children.toVector.flatMap(_contents_)
      val generated = _contents_(realm.backendRoot).mkString("\n")
      Then("the query is bounded, uses authorized Store search, and checks the same snapshot identity and revision")
      generated should include ("EntitySearchScope.Store")
      generated should include ("EntityQuerySnapshots.embeddedC(found)")
      generated should include ("found.data.size < limit")
      generated should include ("snapshot.entity.id.value")
      generated should include ("snapshot.revision.value")
      generated should include ("OperationResponse.Json(io.circe.Json.fromValues(rows))")
    }

    "resolve v2 selections only against the explicitly named Query shapes" in {
      Given("a bounded list and separate detail with Exchange-compatible row types")
      val source = _list_source(Files.readString(_fixture))
      val summary = _replace_first(source,
        "| lineCount | int | 1 |\n| total | long | 1 |",
        "| lineCount | integer | 1 |\n| total | integer | 1 |")
      val detail = _replace_first(summary,
        "## SalesOrderDetail\n\n### EXTENDS\n\nOperationResult\n\n### ATTRIBUTE\n\n| name | type | multiplicity |\n|------|------|--------------|\n| id | entityid | 1 |\n| orderNumber | string | 1 |\n| total | long | 1 |\n| observedRevision | long | 1 |",
        "## SalesOrderDetail\n\n### EXTENDS\n\nOperationResult\n\n### ATTRIBUTE\n\n| name | type | multiplicity |\n|------|------|--------------|\n| id | string | 1 |\n| orderNumber | string | 1 |\n| total | integer | 1 |\n| revision | integer | 1 |")
      val lines = _replace_first(detail,
        "## SalesOrderDetailLine\n\n### ATTRIBUTE\n\n| name | type | multiplicity |\n|------|------|--------------|\n| lineNo | int | 1 |\n| sku | string | 1 |\n| unitPrice | long | 1 |\n| quantity | int | 1 |",
        "## SalesOrderDetailLine\n\n### ATTRIBUTE\n\n| name | type | multiplicity |\n|------|------|--------------|\n| lineNo | integer | 1 |\n| sku | string | 1 |\n| unitPrice | long | 1 |\n| quantity | integer | 1 |")
      val model = KaleidoxModel.parse(_config, lines)
      val root = Modeler.ModelBuilder(model).cqrsContracts.loneElement
      def _refs_(shape: String, names: String*): Vector[LogicalUiV2Contract.FieldRef] =
        names.toVector.map(name => LogicalUiV2Contract.FieldRef(shape, name))
      val selection = LogicalUiV2Contract.Selection("salesorder.display.Bindings.create", "orders", "SalesOrder",
        "SalesOrderSummaryView", "SalesOrderDetailView",
        _refs_("SalesOrderSummary", "id", "revision", "orderNumber", "total"),
        _refs_("SalesOrderDetail", "id", "revision", "orderNumber", "total", "lines"),
        "lines", _refs_("SalesOrderDetailLine", "lineNo", "quantity"), "lineNo", "total", "total", "quantity",
        "JPY", "EA", "ja-JP", Some("changeLineQuantity"), root.source)

      When("the v2 contract is resolved")
      val resolved = LogicalUiV2Contract.resolve(model, root, selection)
      Then("the distinct operations and nested group retain their declaration identities")
      resolved.list.operation.definition.name shouldBe "readSummary"
      resolved.detail.operation.definition.name shouldBe "readDetail"
      resolved.group.name shouldBe "SalesOrderDetailLine"
      And("wrong shapes, unselected keys and unsupported presentation semantics are refused")
      Vector(
        selection.copy(listFields = selection.listFields :+ LogicalUiV2Contract.FieldRef("SalesOrderDetail", "lines")),
        selection.copy(groupFields = _refs_("SalesOrderDetailLine", "quantity")),
        selection.copy(currency = "not-a-currency"),
        selection.copy(unit = ""),
        selection.copy(action = Some("missing"))
      ).foreach { invalid =>
        intercept[Exception](LogicalUiV2Contract.resolve(model, root, invalid))
      }

      And("an explicit v2 CML selection produces a provider and service registration")
      val prologue = """sourceRevision = "1"
v2Factory = "salesorder.display.Bindings.create"
v2BindingId = "orders"
v2ResourceType = "SalesOrder"
v2ListView = "SalesOrderSummaryView"
v2DetailView = "SalesOrderDetailView"
v2ListFields = ["SalesOrderSummary.id", "SalesOrderSummary.revision", "SalesOrderSummary.orderNumber", "SalesOrderSummary.total"]
v2DetailFields = ["SalesOrderDetail.id", "SalesOrderDetail.revision", "SalesOrderDetail.orderNumber", "SalesOrderDetail.total", "SalesOrderDetail.lines"]
v2GroupField = "lines"
v2GroupFields = ["SalesOrderDetailLine.lineNo", "SalesOrderDetailLine.quantity"]
v2LineKey = "lineNo"
v2ListAmount = "total"
v2DetailAmount = "total"
v2Quantity = "quantity"
v2Currency = "JPY"
v2Unit = "EA"
v2Locale = "ja-JP"
v2Action = "changeLineQuantity"
"""
      val listscreen = """## LIST
screenId = "sales-order-list"
definitionRevision = "1"
viewBindingId = "SalesOrderSummaryView"
title = "Sales orders"
detailTarget = "sales-order-detail"

### ITEM-FIELDS

#### FIELD
id = "order-number"
label = "Order number"
role = "content"
bindingId = "orderNumber"
allowedKinds = ["text"]

#### FIELD
id = "total"
label = "Total"
role = "content"
bindingId = "total"
allowedKinds = ["number"]

"""
      val withprologue = _replace_first(lines, "sourceRevision = \"1\"", prologue)
      val v2source = _replace_first(withprologue, "## DETAIL\nscreenId = \"sales-order-detail\"",
        listscreen + "## DETAIL\nscreenId = \"sales-order-detail\"")
      val v2model = KaleidoxModel.parse(_config, v2source)
      val v2builder = Modeler.ModelBuilder(v2model)
      val generated = LogicalUiScalaGenerator.fromModel(v2model, v2builder.cqrsContracts).toOption.flatten.get
      def _contents_(node: TreeNode[Realm.Data]): Vector[String] =
        node.getContent.collect { case data: Realm.StringData => data.string }.toVector ++ node.children.toVector.flatMap(_contents_)
      val emitted = _contents_(generated.backendRoot).mkString("\n")
      emitted should include ("_root_.salesorder.display.Bindings.create(component)")
      emitted should include ("DisplayV2Provider.queryBinding")
      emitted should include ("salesorder.logicalui.SalesOrderCqrsDisplayV2Provider")
      emitted should include ("\"SalesOrderSummary\" -> \"total\"")
      emitted should include ("value.operation.componentId == component.componentId")

      And("a differently typed screen sharing the detail view does not change typed selection")
      val component = LogicalUiProducerCml.definitions(v2model).toOption.get.loneElement
      val chosen = component.definitions.find(_.screenId == "sales-order-detail").get
      val list = component.definitions.find(_.screenId == "sales-order-list").get
      val auxiliary = list.copy(screenId = "auxiliary-list", viewBindingId = "SalesOrderDetailView")
      val reordered = component.copy(definitions = auxiliary +: component.definitions)
      val screens = LogicalUiV2Contract.selectScreens(reordered, component.v2.get, chosen.screenId)
      screens.list shouldBe list.screen
      screens.detail shouldBe chosen.screen
      val auxiliarysource = listscreen.replace("sales-order-list", "auxiliary-list")
        .replace("SalesOrderSummaryView", "SalesOrderDetailView")
      val reorderedsource = _replace_first(v2source, "## LIST\nscreenId = \"sales-order-list\"",
        auxiliarysource + "## LIST\nscreenId = \"sales-order-list\"")
      val reorderedmodel = KaleidoxModel.parse(_config, reorderedsource)
      val reorderedbuilder = Modeler.ModelBuilder(reorderedmodel)
      val reorderedgenerated = LogicalUiScalaGenerator.fromModel(reorderedmodel, reorderedbuilder.cqrsContracts).toOption.flatten.get
      _contents_(reorderedgenerated.backendRoot).mkString("\n") should include ("DisplayV2Provider.queryBinding")

      And("incompatible presentation kinds and repeated ordinary fields are rejected")
      val wrongkind = _replace_first(v2source,
        "bindingId = \"orderNumber\"\nallowedKinds = [\"text\"]",
        "bindingId = \"orderNumber\"\nallowedKinds = [\"number\"]")
      val repeated = _replace_first(v2source,
        "| revision | integer | 1 |\n| id | string | 1 |\n| orderNumber | string | 1 |",
        "| revision | integer | 1 |\n| id | string | 1 |\n| orderNumber | string | * |")
      Vector(
        wrongkind -> "presentation field 'order-number' has incompatible kind or cardinality for 'SalesOrderSummary.orderNumber'",
        repeated -> "'SalesOrderSummary.orderNumber' must be required and single-valued"
      ).foreach { case (invalid, diagnostic) =>
        val error = intercept[Exception] {
          val invalidmodel = KaleidoxModel.parse(_config, invalid)
          Modeler.ModelBuilder(invalidmodel).cqrsContracts
        }
        error.getMessage should include ("LOGICAL-UI")
        error.getMessage should include (diagnostic)
      }
    }

    "retain query declaration provenance on the generated typed mapper call" in {
      Given("the ordinary authored fixture and its projected read declarations")
      val builder = Modeler.ModelBuilder(KaleidoxModel.load(_config, _fixture.toFile))
      val model = builder.build()
      val reads = builder.cqrsContracts.loneElement.reads

      When("the ordinary Scala generator produces its in-memory source realm")
      val realm = new ScalaGenerator(Environment.createJaJp(), model).generate(model.root).tree
      def _contents_(node: TreeNode[Realm.Data]): Vector[String] =
        node.getContent.collect { case data: Realm.StringData => data.string }.toVector ++
          node.children.toVector.flatMap(_contents_)
      val lines = _contents_(realm.backendRoot).flatMap(_.split("\n").toVector)

      Then("each typed call and its CML location occur on the same compiler-diagnosed line")
      reads.foreach { read =>
        val calls = lines.filter(_.contains(read.binding.implementation + "(snapshot.entity, snapshot.revision)"))
        calls.size shouldBe 1
        calls.head should include (s"org.goldenport.Consequence[")
        calls.head should include (s"/* CML ${read.source.toString.replaceAll("[^A-Za-z0-9_./() -]", "_")} */")
      }
    }

    "resolve the authored component and keep a single persistent root" in {
      Given("the standalone SalesOrder CML file")
      val model = KaleidoxModel.load(_config, _fixture.toFile)
      model.errors shouldBe empty

      When("the ordinary ModelBuilder resolves and projects the fixture")
      val builder = Modeler.ModelBuilder(model)
      val projected = builder.build()
      val root = builder.cqrsContracts.loneElement

      Then("the owned line type is a Value and its required local key belongs to the repeated root field")
      projected.elements.collect { case entity: MEntity => entity.name } shouldBe Vector("SalesOrder")
      projected.elements.collect { case value: MValue => value.name } should contain ("SalesOrderItem")
      val component = projected.elements.collect {
        case item: MComponent with MComponent.Core.Holder if item.entities.exists(_.name == "SalesOrder") => item
      }.loneElement
      component.aggregateDefinitions.flatMap(_.commands.map(_.name)) should contain ("changeLineQuantity")
      component.relationshipDefinitions.map(_.targetEntityName) should contain ("SalesOrderItem")
      root.componentName shouldBe "SalesOrderCqrs"
      root.entityName shouldBe "SalesOrder"
      root.source.sectionPath shouldBe Vector("ENTITY", "SalesOrder")
      root.fields.map(field => field.name -> field.multiplicity.mark) shouldBe Vector(
        "id" -> "1", "orderNumber" -> "1", "customerReference" -> "?", "lines" -> "*", "total" -> "1"
      )
      val lines = root.ownedValues.loneElement
      (lines.field.name, lines.field.typeName, lines.field.multiplicity.mark) shouldBe ("lines", "SalesOrderItem", "*")
      (lines.localKey.name, lines.localKey.typeName, lines.localKey.multiplicity.mark) shouldBe ("lineNo", "int", "1")
      lines.source.sectionPath shouldBe Vector("RELATIONSHIP", "SalesOrder.lines")
      lines.value.fields.map(_.name) shouldBe Vector("lineNo", "sku", "unitPrice", "quantity", "subtotal")

      And("the named command resolves its ordered inputs, event and supplied implementation")
      val command = root.commands.loneElement
      command.name shouldBe "changeLineQuantity"
      command.operation.serviceName shouldBe "SalesOrderService"
      command.operation.definition.entityName shouldBe Some("SalesOrder")
      command.operation.definition.inputType shouldBe "ChangeLineQuantity"
      command.operation.definition.outputType shouldBe "ChangeLineQuantityResult"
      command.operation.input.fields.map(field => (field.name, field.typeName, field.multiplicity.mark)) shouldBe Vector(
        ("orderId", "entityid", "1"), ("lineNo", "int", "1"), ("quantity", "int", "1"), ("observedRevision", "long", "1")
      )
      command.events.map(_.sectionPath) shouldBe Vector(Vector("EVENT", "salesOrderLineQuantityChanged"))
      root.sourceEvents shouldBe command.events
      command.implementation shouldBe "salesorder.application.SalesOrderCommands.changeLineQuantity"
      command.targetId shouldBe "orderId"
      command.observedRevision shouldBe "observedRevision"

      And("the reads preserve distinct View and output identities and bind the Display to the detail shape")
      root.reads.map(read => (read.name, read.viewName, read.operation.output.name)) shouldBe Vector(
        ("readSummary", "SalesOrderSummaryView", "SalesOrderSummary"),
        ("readDetail", "SalesOrderDetailView", "SalesOrderDetail")
      )
      And("each read belongs to the View that declares the anticipated root event")
      val eventpaths = root.sourceEvents.map(_.sectionPath)
      root.reads.map(read => (read.name, read.viewName, eventpaths)) shouldBe Vector(
        ("readSummary", "SalesOrderSummaryView", Vector(Vector("EVENT", "salesOrderLineQuantityChanged"))),
        ("readDetail", "SalesOrderDetailView", Vector(Vector("EVENT", "salesOrderLineQuantityChanged")))
      )
      root.reads.map(_.operation.output.fields.map(_.name)) shouldBe Vector(
        Vector("id", "orderNumber", "lineCount", "total"), Vector("id", "orderNumber", "total", "observedRevision", "lines")
      )
      root.reads.map(_.binding) shouldBe Vector(
        CqrsModelProjection.ByIdReadBinding("salesorder.application.SalesOrderReads.readSummary", "orderId"),
        CqrsModelProjection.ByIdReadBinding("salesorder.application.SalesOrderReads.readDetail", "orderId")
      )
      component.operationDefinitions.filter(x => Set("readSummary", "readDetail").contains(x.name))
        .map(_.parameters.map(x => (x.name, x.datatype, x.multiplicity))) shouldBe
        Vector.fill(2)(Vector(("orderId", "entityid", "1")))
      root.reads(1).operation.output.fields.last.typeName shouldBe "SalesOrderDetailLine"
      root.reads(1).operation.source.sectionPath shouldBe Vector("SERVICE", "SalesOrderService", "OPERATION", "readDetail")
      root.displays.map(display => (display.definition.screenId, display.definition.viewBindingId)) shouldBe Vector(
        "sales-order-detail" -> "SalesOrderDetailView"
      )
    }

    "keep the aggregate command identity distinct from its typed service operation" in {
      Given("a command alias that still selects the original service operation")
      val source = _replace_first(Files.readString(_fixture), "##### changeLineQuantity", "##### reviseQuantity")
      val builder = _builder(source)

      When("the component and service are projected")
      val component = builder.build().elements.collect {
        case item: MComponent with MComponent.Core.Holder if item.entities.exists(_.name == "SalesOrder") => item
      }.loneElement
      val command = builder.cqrsContracts.loneElement.commands.loneElement
      val operation = component.operationDefinitions.filter(item =>
        item.serviceName.contains("SalesOrderService") && item.name == "changeLineQuantity").loneElement

      Then("the selected service preserves all input contracts while the command retains its authored alias")
      command.name shouldBe "reviseQuantity"
      command.operation.serviceName shouldBe "SalesOrderService"
      operation.parameters.map(item => (item.name, item.datatype, item.multiplicity)) shouldBe Vector(
        ("orderId", "entityid", "1"), ("lineNo", "int", "1"), ("quantity", "int", "1"),
        ("observedRevision", "long", "1")
      )
      component.aggregateDefinitions.flatMap(_.commands.map(_.name)) should contain ("reviseQuantity")
      component.operationDefinitions.filter(item =>
        item.kind == "COMMAND" && item.inputValueKind == "ENTITY_UPDATE").map(_.name).toSet shouldBe
        Set("updateSalesOrder", "updateSalesOrderRecord")
    }

    "retain declared access on the bound service and operation" in {
      Given("the same binding with a service-operation access declaration")
      val source = _replace_first(Files.readString(_fixture),
        "##### TYPE\n\nCOMMAND\n\n##### INPUT",
        "##### TYPE\n\nCOMMAND\n\n##### ACCESS\n\n###### POLICY\n\nmanager_only\n\n##### INPUT")

      When("the producer projects the component")
      val component = _builder(source).build().elements.collect {
        case item: MComponent with MComponent.Core.Holder if item.entities.exists(_.name == "SalesOrder") => item
      }.loneElement

      Then("both the operation definition and executable service retain the access policy")
      component.operationDefinitions.find(_.name == "changeLineQuantity").flatMap(_.access).map(_.policy) shouldBe Some("manager_only")
      component.services.find(_.name == "SalesOrderService").get.operations
        .find(_.name == "changeLineQuantity").flatMap(_.access).map(_.policy) shouldBe Some("manager_only")
    }

    "preserve the projection when the same file is loaded from an otherwise empty directory" in {
      Given("an isolated copy of the one fixture")
      val directory = Files.createTempDirectory("sales-order-cqrs-model")
      val copy = directory.resolve("sales-order.cml")
      try {
        Files.copy(_fixture, copy)

        When("two independent ordinary model reads and builds resolve the same source")
        val original = Modeler.ModelBuilder(KaleidoxModel.load(_config, _fixture.toFile))
        val isolated = Modeler.ModelBuilder(KaleidoxModel.load(_config, copy.toFile))
        original.build()
        isolated.build()

        Then("the ordered metadata and source section paths are independent of the absolute file location")
        isolated.cqrsContracts shouldBe original.cqrsContracts
      } finally {
        Files.deleteIfExists(copy)
        Files.deleteIfExists(directory)
      }
    }

    "track authored changes to line field order" in {
      Given("a standalone fixture with a repeated embedded line record")
      val source = Files.readString(_fixture)
      val authored = _line_fields.mkString("\n")

      When("the fixture is re-read with fields moved through different positions")
      val property = Prop.forAll(Gen.choose(1, _line_fields.size - 1), Gen.oneOf(true, false)) { (shift, reverse) =>
        val rotated = _line_fields.drop(shift) ++ _line_fields.take(shift)
        val fields = if (reverse) rotated.reverse else rotated
        val builder = _builder(_replace_first(source, authored, fields.mkString("\n")))
        val owned = builder.cqrsContracts.loneElement.ownedValues.loneElement
        val expected = fields.map(_.split("\\|")(1).trim)
        owned.value.fields.map(_.name) == expected && owned.localKey.name == "lineNo"
      }

      Then("normalized fields follow source order and the key retains its declaration identity")
      Test.check(Test.Parameters.default.withMinSuccessfulTests(30), property).passed shouldBe true
    }

    "identify a missing, ambiguous, wrong-kind or malformed binding at its declaration" in {
      Given("a valid fixture and independent edits to its authored references")
      val source = Files.readString(_fixture)
      val mutations = Vector(
        ("SalesOrderService.readSummary", "SalesOrderService.missingQuery", "ENTITY/SalesOrder/VIEW/QUERY/readSummary", "missingQuery"),
        ("- IMPLEMENTATION :: salesorder.application.SalesOrderReads.readSummary\n", "", "ENTITY/SalesOrder/VIEW/QUERY/readSummary", "implementation"),
        ("- IMPLEMENTATION :: salesorder.application.SalesOrderReads.readSummary\n- TARGET ID :: orderId\n", "", "ENTITY/SalesOrder/VIEW/QUERY/readSummary", "implementation"),
        ("- TARGET ID :: orderId\n\n##### readDetail", "- TARGET ID :: missing\n\n##### readDetail", "ENTITY/SalesOrder/VIEW/QUERY/readSummary", "missing"),
        ("## ReadSalesOrderSummary\n\n| name | type | multiplicity |\n|------|------|--------------|\n| orderId | entityid | 1 |", "## ReadSalesOrderSummary\n\n| name | type | multiplicity |\n|------|------|--------------|\n| orderId | entityid | 1 |\n| extra | string | 1 |", "ENTITY/SalesOrder/VIEW/QUERY/readSummary", "exactly one input field"),
        ("- IMPLEMENTATION :: salesorder.application.SalesOrderReads.readSummary", "- IMPLEMENTATION :: invalid", "ENTITY/SalesOrder/VIEW/QUERY/readSummary", "IMPLEMENTATION"),
        ("- IMPLEMENTATION :: salesorder.application.SalesOrderReads.readSummary", "- IMPLEMENTATION :: salesorder.application.SalesOrderReads.readSummary\n- IMPLEMENTATION :: salesorder.application.SalesOrderReads.readDetail", "ENTITY/SalesOrder/VIEW/QUERY/readSummary", "implementation"),
        ("- OPERATION :: SalesOrderService.readDetail", "- OPERATION :: SalesOrderService.readSummary", "ENTITY/SalesOrder/VIEW/QUERY/readSummary", "multiple reads"),
        ("#### SalesOrderService\n\n# ENTITY", "# ENTITY", "ENTITY/SalesOrder", "COMPONENT owner"),
        ("### LOCAL KEY FIELD\n\nlineNo\n\n", "", "RELATIONSHIP/SalesOrder.lines", "local key field"),
        ("### LOCAL KEY FIELD\n\nlineNo", "### LOCAL KEY FIELD\n\nmissingLine", "RELATIONSHIP/SalesOrder.lines", "missingLine"),
        ("### LOCAL KEY FIELD\n\nlineNo", "### LOCAL KEY FIELD\n\nlineNo\n\n### LOCAL KEY FIELD\n\nlineNo", "RELATIONSHIP/SalesOrder.lines", "local key field"),
        ("| lineNo | int | 1 |", "| lineNo | int | 1 |\n| lineNo | int | 1 |", "VALUE/SalesOrderItem", "duplicate field 'lineNo'"),
        ("| lineNo | int | 1 |", "| lineNo | int | nonsense |", "VALUE/SalesOrderItem/ATTRIBUTE/lineNo", "invalid multiplicity 'nonsense'"),
        ("| lines | SalesOrderDetailLine | * |", "| lines | MissingDetailLine | * |", "VALUE/SalesOrderDetail/ATTRIBUTE/lines", "MissingDetailLine"),
        ("- IMPLEMENTATION :: salesorder.application.SalesOrderCommands.changeLineQuantity\n", "", "ENTITY/SalesOrder/AGGREGATE/COMMAND/changeLineQuantity", "implementation"),
        ("- IMPLEMENTATION :: salesorder.application.SalesOrderCommands.changeLineQuantity\n- TARGET ID :: orderId\n- OBSERVED REVISION :: observedRevision\n", "", "ENTITY/SalesOrder/AGGREGATE/COMMAND/changeLineQuantity", "implementation"),
        ("- TARGET ID :: orderId", "- TARGET ID :: missing", "ENTITY/SalesOrder/AGGREGATE/COMMAND/changeLineQuantity", "missing"),
        ("- OBSERVED REVISION :: observedRevision", "- OBSERVED REVISION :: quantity", "ENTITY/SalesOrder/AGGREGATE/COMMAND/changeLineQuantity", "quantity"),
        ("- OPERATION :: SalesOrderService.changeLineQuantity", "- OPERATION :: SalesOrderService.missing", "ENTITY/SalesOrder/AGGREGATE/COMMAND/changeLineQuantity", "missing"),
        ("##### ENTITY\n\nSalesOrder\n\n##### TYPE\n\nCOMMAND", "##### ENTITY\n\nOtherOrder\n\n##### TYPE\n\nCOMMAND", "SERVICE/SalesOrderService/OPERATION/changeLineQuantity", "SalesOrder"),
        ("- INPUT :: ChangeLineQuantity", "- INPUT :: ReadSalesOrderSummary", "ENTITY/SalesOrder/AGGREGATE/COMMAND/changeLineQuantity", "INPUT"),
        ("###### TYPE\n\nChangeLineQuantityResult", "###### TYPE\n\nMissingResult", "SERVICE/SalesOrderService/OPERATION/changeLineQuantity", "MissingResult"),
        ("- TARGET ID :: orderId", "- TARGET ID :: orderId\n- TARGET ID :: orderId", "ENTITY/SalesOrder/AGGREGATE/COMMAND/changeLineQuantity", "target id"),
        ("\nReadSalesOrderSummary\n", "\nChangeLineQuantity\n", "SERVICE/SalesOrderService/OPERATION/readSummary", "must name a query"),
        ("- DISPLAY :: sales-order-detail", "- DISPLAY :: missing-display", "ENTITY/SalesOrder/VIEW", "missing-display"),
        ("viewBindingId = \"SalesOrderDetailView\"", "viewBindingId = \"MissingView\"", "LOGICAL-UI/sales-order-detail", "MissingView"),
        ("bindingId = \"orderNumber\"", "bindingId = \"unknownField\"", "LOGICAL-UI/sales-order-detail", "unknownField")
      )

      When("each malformed source enters the ordinary producer independently")
      val failures = mutations.map { case (original, replacement, path, details) =>
        val error = intercept[Exception](_builder(_replace_first(source, original, replacement)).build())
        (error.getMessage, path, details)
      }

      Then("no malformed source yields a projected model, and the diagnostics retain the source path and identity")
      failures.foreach { case (message, path, details) =>
        message should include (path)
        message should include (details)
      }
    }


    "reject a declared contract whose operation bindings are all absent" in {
      Given("the CQRS command input and query view declarations without operation bindings")
      val source = Files.readString(_fixture).linesIterator.filterNot(_.startsWith("- OPERATION ::")).mkString("\n")

      When("the producer resolves the declared contract")
      val error = intercept[Exception](_builder(source).build())

      Then("it reports the missing binding at the command")
      error.getMessage should include ("ENTITY/SalesOrder/AGGREGATE/COMMAND/changeLineQuantity")
      error.getMessage should include ("operation")
    }

    "reject duplicate service definitions while treating component service names as references" in {
      Given("the standalone fixture and a second authored service definition")
      val source = Files.readString(_fixture)
      val duplicate = source + """
# SERVICE

## SalesOrderService

### OPERATION

#### extra

##### ENTITY

SalesOrder

##### TYPE

QUERY

##### INPUT

###### TYPE

ReadSalesOrderSummary

##### OUTPUT

###### TYPE

SalesOrderSummary
"""

      When("the ordinary producer resolves the command's service")
      val error = intercept[Exception](_builder(duplicate).build())

      Then("the duplicate definition is reported as ambiguous")
      error.getMessage should include ("ambiguous declaration")
      error.getMessage should include ("SalesOrderService")
    }

    "resolve component ownership and leave conventional Displays alone" in {
      Given("a second component and conventional Displays in both components")
      val source = Files.readString(_fixture)
      val components = "## Other\n\n### PACKAGE\n\nother\n\n# ENTITY"
      val other = """
# LOGICAL-UI
component = "Other"
producerId = "other"
sourceId = "other"
sourceRevision = "1"

## DETAIL
screenId = "other-detail"
definitionRevision = "1"
viewBindingId = "ConventionalView"
title = "Other"

### SECTIONS

#### SECTION
id = "other"

##### FIELDS

###### FIELD
id = "name"
label = "Name"
role = "title"
bindingId = "name"
allowedKinds = ["text"]
"""
      val sameowner = other.substring(other.indexOf("## DETAIL"))
        .replace("other-detail", "same-owner-detail")
      val input = _replace_first(source, "# ENTITY", components) + "\n" + sameowner + other

      When("the ordinary producer resolves the model")
      val builder = _builder(input)
      builder.build()

      Then("the CQRS root belongs to its declared service owner and includes only its own Display")
      val root = builder.cqrsContracts.loneElement
      root.componentName shouldBe "SalesOrderCqrs"
      root.displays.map(_.definition.screenId) shouldBe Vector("sales-order-detail")
    }

    "preserve conventional SimpleEntity projection without explicit CQRS bindings" in {
      Given("the existing SimpleEntity fixture")
      val input = Paths.get("src/test/resources/modeler/simpleentity-parent.dox")

      When("the ordinary builder projects that fixture")
      val builder = Modeler.ModelBuilder(KaleidoxModel.load(_config, input.toFile))
      val model = builder.build()

      Then("conventional component construction runs without explicit CQRS metadata")
      builder.cqrsContracts shouldBe empty
      model.elements.collect { case entity: MEntity => entity.name } should contain ("Person")
      val views = model.elements.collect {
        case component: MComponent with MComponent.Core.Holder => component.viewDefinitions
      }.flatten
      views.find(_.entityName == "person").toVector.flatMap(_.viewNames) shouldBe Vector("summary", "detail")
    }
  }

  private def _builder(source: String): Modeler.ModelBuilder =
    Modeler.ModelBuilder(KaleidoxModel.parse(_config, source))

  private def _list_source(source: String): String = {
    val withbinding = _replace_first(source, "- TARGET ID :: orderId\n\n##### readDetail",
      "- READ MODE :: list\n- LIMIT FIELD :: limit\n- MAX ROWS :: 64\n- IDENTITY FIELD :: id\n\n##### readDetail")
    val withinput = _replace_first(withbinding,
      "## ReadSalesOrderSummary\n\n| name | type | multiplicity |\n|------|------|--------------|\n| orderId | entityid | 1 |",
      "## ReadSalesOrderSummary\n\n| name | type | multiplicity |\n|------|------|--------------|\n| limit | int | 1 |")
    _replace_first(withinput,
      "## SalesOrderSummary\n\n### EXTENDS\n\nOperationResult\n\n### ATTRIBUTE\n\n| name | type | multiplicity |\n|------|------|--------------|\n| id | entityid | 1 |",
      "## SalesOrderSummary\n\n### EXTENDS\n\nOperationResult\n\n### ATTRIBUTE\n\n| name | type | multiplicity |\n|------|------|--------------|\n| revision | integer | 1 |\n| id | string | 1 |")
  }

  private def _replace_first(source: String, original: String, replacement: String): String = {
    val index = source.indexOf(original)
    index should be >= 0
    source.take(index) + replacement + source.drop(index + original.length)
  }
}

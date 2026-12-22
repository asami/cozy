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
      root.reads.map(x => (x.binding.implementation, x.binding.targetId)) shouldBe Vector(
        ("salesorder.application.SalesOrderReads.readSummary", "orderId"),
        ("salesorder.application.SalesOrderReads.readDetail", "orderId")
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

  private def _replace_first(source: String, original: String, replacement: String): String = {
    val index = source.indexOf(original)
    index should be >= 0
    source.take(index) + replacement + source.drop(index + original.length)
  }
}

import java.io.{File, FileOutputStream}
import java.net.URLClassLoader
import java.nio.file.Files
import java.util.jar.{JarFile, JarOutputStream}
import java.util.zip.ZipFile
import io.circe.parser.parse
import org.scalatest.GivenWhenThen
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import salesorder.SalesOrderCqrsComponent

final class SalesOrderPackageSpec extends AnyWordSpec with Matchers with GivenWhenThen {
  "The generated SalesOrder baseline" should {
    "expose one persistent root and record the unimplemented event delivery" in {
      Given("the generated component from the standalone model")
      val component = new SalesOrderCqrsComponent()

      When("its runtime and view definitions are inspected")
      val entities = component.componentDescriptors.flatMap(_.entityRuntimeDescriptors)
      val views = component.viewDefinitions

      Then("only SalesOrder has a persistent runtime descriptor")
      entities.map(_.entityName) shouldBe Vector("SalesOrder")
      component.relationshipDefinitions.map(_.targetModelKind) shouldBe Vector("value")
      component.operationDefinitions.map(_.name).toSet shouldBe Set(
        "changeLineQuantity", "readSummary", "readDetail", "updateSalesOrder", "updateSalesOrderRecord"
      )
      component.operationDefinitions.flatMap(_.entityName).distinct shouldBe Vector("SalesOrder")
      val commands = component.operationDefinitions.filter(_.name == "changeLineQuantity")
      commands.size shouldBe 1
      commands.head.parameters.map(field => (field.name, field.datatype, field.multiplicity)) shouldBe Vector(
        ("orderId", "entityid", "1"), ("lineNo", "int", "1"), ("quantity", "int", "1"),
        ("observedRevision", "long", "1")
      )
      commands.head.resultFields.map(field => (field.name, field.datatype)) shouldBe Vector("orderId" -> "entityid")
      val fields: (SalesOrderCqrsComponent.SalesOrderServiceService.ChangeLineQuantity =>
        (org.simplemodeling.model.datatype.EntityId, Int, Int, Long)) = action =>
          (action.orderId, action.lineNo, action.quantity, action.observedRevision)
      fields should not be null
      component.aggregateDefinitions.flatMap(_.commands).map(command => (command.name, command.implementation)) shouldBe
        Vector("changeLineQuantity" -> Some("salesorder.application.SalesOrderCommands.changeLineQuantity"))
      views.flatMap(_.queries.map(_.name)) shouldBe Vector("read_summary", "read_detail")
      views.flatMap(_.sourceEvents) shouldBe Vector("sales_order_line_quantity_changed")
      And("event routing and subscriptions remain explicitly unsupported at this baseline")
      component.eventRoutingDefinitions shouldBe empty
      component.eventSubscriptionDefinitions shouldBe empty
    }

    "load its generated component from the actual CAR payload" in {
      Given("the CAR returned by the fixture build and only declared runtime dependencies")
      val car = new File(sys.props("salesorder.fixture.car"))
      val dependencies = sys.props("salesorder.fixture.dependencies").split(File.pathSeparator).toVector
        .filter(_.nonEmpty).map(new File(_))
      val archive = new ZipFile(car)
      val directory = Files.createTempDirectory("sales-order-car")
      val jar = directory.resolve("main.jar")
      val empty = directory.resolve("empty.jar")
      try {
        val descriptor = Option(archive.getEntry("component-descriptor.json"))
          .getOrElse(fail("CAR lacks component descriptor"))
        val descriptorstream = archive.getInputStream(descriptor)
        val descriptorjson = try parse(new String(descriptorstream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8))
          finally descriptorstream.close()
        descriptorjson.flatMap(_.hcursor.downField("component").get[String]("namespace")) shouldBe Right("org.example.fixture")
        descriptorjson.flatMap(_.hcursor.downField("component").get[String]("id")) shouldBe Right("SalesOrderCqrs")
        descriptorjson.flatMap(_.hcursor.downField("component").get[String]("version")) shouldBe Right("0.1.0-SNAPSHOT")
        Option(archive.getEntry("abi-manifest.json")) should not be empty
        val main = Option(archive.getEntry("component/main.jar")).getOrElse(fail("CAR lacks component/main.jar"))
        val in = archive.getInputStream(main)
        try Files.copy(in, jar) finally in.close()
        val jarfile = new JarFile(jar.toFile)
        try {
          Option(jarfile.getEntry("salesorder/SalesOrderCqrsComponent.class")) should not be empty
          Option(jarfile.getEntry("salesorder/impl/ComponentFactory.class")) should not be empty
          Option(jarfile.getEntry("META-INF/cozy/statemachine-workflow-abi.json")) should not be empty
        } finally jarfile.close()

        When("the component is loaded from the extracted main JAR without loose fixture classes")
        val loader = new URLClassLoader((jar.toFile +: dependencies).map(_.toURI.toURL).toArray,
          ClassLoader.getPlatformClassLoader)
        try {
          val loaded = Class.forName("salesorder.SalesOrderCqrsComponent", true, loader)
          loaded.getProtectionDomain.getCodeSource.getLocation.toURI shouldBe jar.toUri
          loaded.getDeclaredConstructor().newInstance() should not be null
          Class.forName("salesorder.impl.ComponentFactory", true, loader).getDeclaredConstructor().newInstance() should not be null
        } finally loader.close()

        Then("a payload missing the generated component cannot satisfy the check")
        val emptyjar = new JarOutputStream(new FileOutputStream(empty.toFile))
        emptyjar.close()
        val missing = new URLClassLoader((empty.toFile +: dependencies).map(_.toURI.toURL).toArray,
          ClassLoader.getPlatformClassLoader)
        try intercept[ClassNotFoundException] {
          Class.forName("salesorder.SalesOrderCqrsComponent", true, missing)
        } finally missing.close()
      } finally {
        archive.close()
        Files.deleteIfExists(jar)
        Files.deleteIfExists(empty)
        Files.deleteIfExists(directory)
      }
    }
  }
}

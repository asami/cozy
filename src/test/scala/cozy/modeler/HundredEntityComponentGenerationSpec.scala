package cozy.modeler

import java.nio.file.{Files, Path}
import scala.collection.JavaConverters._
import play.api.libs.json.{JsObject, Json}
import org.scalatest.GivenWhenThen
import org.scalatest.tags.Slow
import org.scalatest.wordspec.AnyWordSpec

/*
 * @since   Dec. 20, 2026
 * @version Dec. 20, 2026
 */
@Slow
final class HundredEntityComponentGenerationSpec extends AnyWordSpec with GivenWhenThen with ModelerSpecSupport {
  private val _field_names = Vector("id") ++ (1 to 19).map(number => f"attribute$number%02d")
  private val _inputs = (1 to 30).map(number => f"LookupInput$number%02d").toVector
  private val _operation_literal = "\"(readCatalogEntry[0-9]{3}Variant[0-9]{2})\"".r

  "CML component generation" should {
    "generate one component with all 100 entities, 20 attributes and 30 authored operations per entity" in {
      Given("one component with 100 entities and 30 authored operations for each entity")
      val work = Path.of("target/test-generated/hundred-entity-capacity").toAbsolutePath.normalize()
      delete_recursively(work)
      val names = (1 to 100).map(number => f"CatalogEntry$number%03d").toVector
      val input = work.resolve("inventory.cml")
      val project = work.resolve("project")
      val model = _model(names)
      write_file(input, model)

      When("Cozy initializes the sbt project and generates Scala from the installed model")
      cozy.Cozy.main(Array("init", "component", "--kind", "car", "--version", "0.0.1-SNAPSHOT",
        "--model", input.toString, "--save", project.toString))
      val installed = project.resolve("inventory.cml")
      val output = work.resolve("generated")
      val diagnostics = run_modeler_scala(installed, output)

      Then("the scaffold keeps the model and the generator emits all entities, attributes and authored operations")
      Files.readString(installed) shouldBe model
      Files.isRegularFile(project.resolve("build.sbt")) shouldBe true
      Files.isRegularFile(project.resolve("project/plugins.sbt")) shouldBe true
      withClue(diagnostics) {
        val managed = output.resolve("target/scala-3.3.8/src_managed/main/scala")
        Files.isDirectory(managed) shouldBe true
        val files = Files.walk(managed)
        val sources = try files.iterator().asScala.filter(path =>
          Files.isRegularFile(path) && path.getFileName.toString.endsWith(".scala")
        ).toVector finally files.close()
        val components = sources.filter(_.getFileName.toString.endsWith("Component.scala"))
        components.map(_.getFileName.toString) shouldBe Vector("InventoryComponent.scala")
        val entities = sources.filter(_.getParent.getFileName.toString == "entity")
          .map(_.getFileName.toString).filter(_.startsWith("CatalogEntry"))
        entities.sorted shouldBe names.map(_ + ".scala")
        val operations = sources.iterator.flatMap { path =>
          _operation_literal.findAllMatchIn(Files.readString(path)).map(_.group(1))
        }.toSet
        operations shouldBe names.flatMap(_operation_names).toSet
        _verify_metadata(output.resolve("target/cozy/model-metadata.json"), names)
      }
    }
  }

  private def _operation_names(entity: String): Vector[String] =
    _inputs.indices.map(index => f"read${entity}Variant${index + 1}%02d").toVector

  private def _verify_metadata(path: Path, entities: Vector[String]): Unit = {
    val metadata = Json.parse(Files.readString(path))
    val models = (metadata \ "modelElements").as[Vector[JsObject]]
    val fields = models.filter(model => (model \ "kind").as[String].equalsIgnoreCase("entity"))
      .map { model =>
        val names = (model \ "fields").as[Vector[JsObject]].map(field => (field \ "name").as[String])
        (model \ "name").as[String] -> names
      }
    fields.map(_._1).sorted shouldBe entities
    fields.foreach { case (entity, names) =>
      withClue(s"$entity fields: ") { names shouldBe _field_names }
    }
    val component = metadata \ "surface" \ "component"
    val services = (component \ "services").as[Vector[JsObject]].map { service =>
      val names = (service \ "operations").as[Vector[JsObject]].map(operation => (operation \ "name").as[String])
      (service \ "name").as[String] -> names
    }
    services.sortBy(_._1) shouldBe entities.map(entity => s"${entity}Service" -> _operation_names(entity))
  }

  private def _model(names: Vector[String]): String = {
    val attrs = _field_names.map { name =>
      val datatype = if (name == "id") "entityid" else "string"
      s"| $name | $datatype | 1 |"
    }.mkString("\n")
    val entities = names.map { name =>
      s"""## $name
         |
         |### ATTRIBUTE
         |
         || name  | type     | multiplicity |
         ||-------+----------+--------------|
         |""".stripMargin + attrs + "\n"
    }
    val services = names.map { entity =>
      val operations = _operation_names(entity).zip(_inputs).map { case (name, input) =>
        s"""#### $name
           |
           |##### TYPE
           |
           |QUERY
           |
           |##### INPUT
           |
           |###### TYPE
           |
           |$input
           |
           |##### OUTPUT
           |
           |###### TYPE
           |
           |LookupResult
           |""".stripMargin
      }
      s"## ${entity}Service\n\n### ENTITY\n\n$entity\n\n### OPERATION\n\n" + operations.mkString("\n")
    }
    val inputs = _inputs.map { input =>
      s"""## $input
         |
         |- input-kind :: QUERY
         |
         |### ATTRIBUTE
         |
         || name | type   | multiplicity |
         ||------+--------+--------------|
         || key  | string | 1            |
         |
         |""".stripMargin
    }.mkString
    val header = """# COMPONENT
      |
      |## Inventory
      |
      |### PACKAGE
      |
      |org.example.inventory
      |
      |# VALUE
      |
      |""".stripMargin
    val result = """## LookupResult
      |
      |### ATTRIBUTE
      |
      || name  | type    | multiplicity |
      ||-------+---------+--------------|
      || found | boolean | 1            |
      |
      |# ENTITY
      |
      |""".stripMargin
    header + inputs + result + entities.mkString("\n") + "\n# SERVICE\n\n" + services.mkString("\n")
  }
}

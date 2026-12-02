package cozy.modeler

import java.nio.file.{Path, Paths}
import java.nio.file.Files
import org.scalatest.GivenWhenThen
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

/*
 * @since   Dec.  2, 2026
 * @version Dec.  2, 2026
 */
final class SemanticScaladocProjectionSpec
    extends AnyWordSpec with Matchers with GivenWhenThen with ModelerSpecSupport {
  "CML semantic ScalaDoc projection" should {
    "attach each authored public contract to its owning generated declaration deterministically" in {
      Given("distinct Component, Service and Operation descriptions and an operation contract with a declared Result")
      val input = _input("public-contracts", _source(Some("authored")))
      val first = _output("public-contracts-first")
      val second = _output("public-contracts-second")

      When("the ordinary modeler-scala entry point generates the same CML twice")
      _generate(input, first)
      _generate(input, second)

      Then("genuine ScalaDoc immediately precedes each intended public declaration")
      val source = _read_scala(first, "domain/DomainComponent.scala")
      val componentdoc = _required_scaladoc(source, "(?:final\\s+)?class\\s+DomainComponent\\b")
      val servicedoc = _required_scaladoc(source, "object\\s+CatalogService\\s+extends\\s+ServiceDefinition\\b")
      val operationdoc = _required_scaladoc(source, "object\\s+InspectOperation\\s+extends\\s+OperationDefinition\\b")
      componentdoc should include (_component_text)
      componentdoc should not include _service_text
      componentdoc should not include _operation_text
      servicedoc should include (_service_text)
      servicedoc should not include _component_text
      servicedoc should not include _operation_text
      operationdoc should include (_operation_text)
      operationdoc should include (_precondition_text)
      operationdoc should include (_postcondition_text)
      operationdoc should not include _component_text
      operationdoc should not include _service_text

      And("existing service and operation runtime descriptions retain their authored meaning")
      source should include (s""".description("${_service_text}")""")
      source should include ("OperationDefinition.Specification.Builder(\"inspect\")")
      source should include ("request = RequestDefinition.empty,")

      And("all emitted Scala paths and bytes repeat independently of the selected output directory")
      val firstsources = tree_snapshot(first.resolve(_scala_root))
      firstsources should not be empty
      tree_snapshot(second.resolve(_scala_root)) shouldBe firstsources
    }

    "document authored domain attributes without changing Web help" in {
      Given("entity and value attributes with independent source documentation and explicit Web help")
      val input = _input("domain-attributes", _source(Some("authored")))
      val out = _output("domain-attributes")

      When("the ordinary CML generator produces domain APIs and their existing schema metadata")
      _generate(input, out)

      Then("both owning case classes document authored parameters and leave undocumented parameters absent")
      Vector("entity/CatalogEntry.scala", "value/CatalogLabel.scala").foreach { relative =>
        withClue(s"domain/$relative: ") {
          val source = _read_scala(out, s"domain/$relative")
          val name = relative.stripSuffix(".scala").split('/').last
          val documentation = _required_scaladoc(source, s"(?:final\\s+)?case\\s+class\\s+$name\\b")
          documentation should include (_attribute_text)
          documentation should include (_source_only_text)
          documentation should include regex ("@param\\s+title\\b")
          documentation should include regex ("@param\\s+reference\\b")
          documentation should not include regex ("@param\\s+note\\b")
          documentation should not include _web_help_text

          And("the domain field types remain intact without treating documentation as Web help")
          source should include regex ("title\\s*:\\s*String\\b")
          source should include regex ("reference\\s*:\\s*String\\b")
          source should include regex ("note\\s*:\\s*Option\\[String\\]")
          source should not include (s"""help = Some("${_attribute_text}")""")
          source should not include (s"""help = Some("${_source_only_text}")""")
        }
      }

      And("the entity schema retains its independently authored Web help")
      val entry = _read_scala(out, "domain/entity/CatalogEntry.scala")
      entry should include (s"""help = Some("${_web_help_text}")""")
    }

    "leave omitted and blank prose absent instead of inventing ScalaDoc" in {
      Vector(None, Some("   ")).zipWithIndex.foreach { case (description, index) =>
        Given(s"the same public APIs and domain fields with absent or blank prose: $description")
        val input = _input(s"absent-$index", _source(description))
        val out = _output(s"absent-$index")

        When("the ordinary CML generator emits these undocumented declarations")
        _generate(input, out)

        Then("no filler ScalaDoc is attached to the public component, service or operation")
        val component = _read_scala(out, "domain/DomainComponent.scala")
        Vector(
          "(?:final\\s+)?class\\s+DomainComponent\\b",
          "object\\s+CatalogService\\s+extends\\s+ServiceDefinition\\b",
          "object\\s+InspectOperation\\s+extends\\s+OperationDefinition\\b"
        ).foreach { declaration =>
          _scaladoc_before(component, declaration) shouldBe None
        }

        And("domain names and field types remain available without fabricated documentation or help")
        Vector("entity/CatalogEntry.scala", "value/CatalogLabel.scala").foreach { relative =>
          val source = _read_scala(out, s"domain/$relative")
          val name = relative.stripSuffix(".scala").split('/').last
          _scaladoc_before(source, s"(?:final\\s+)?case\\s+class\\s+$name\\b") shouldBe None
          source should include regex ("title\\s*:\\s*String\\b")
          source should include regex ("reference\\s*:\\s*String\\b")
          source should include regex ("note\\s*:\\s*Option\\[String\\]")
          source should not include (s"""help = Some("${_attribute_text}")""")
          source should not include (s"""help = Some("${_source_only_text}")""")
        }

        And("the entity schema retains Web help independently of absent or blank prose")
        _read_scala(out, "domain/entity/CatalogEntry.scala") should include (s"""help = Some("${_web_help_text}")""")
      }
    }
  }

  private val _scala_root = "target/scala-3.3.8/src_managed/main/scala"
  private val _component_text = "Expose the catalog snapshot without changing publication state."
  private val _service_text = "Group read-only catalog inspection operations."
  private val _operation_text = "Return the published catalog title without advancing its lifecycle."
  private val _precondition_text = "The catalog snapshot has been published."
  private val _postcondition_text = "The publication state remains unchanged."
  private val _attribute_text = "Customer-visible catalog title; retain the published spelling."
  private val _source_only_text = "Internal catalog reference used to reconcile imported records."
  private val _web_help_text = "Enter the title shown in the catalog."

  private def _input(name: String, source: String): Path = {
    val input = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
      .resolve(s"target/test-generated/semantic-scaladoc/$name.cml")
    write_file(input, source)
    input
  }

  private def _output(name: String): Path = {
    val out = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
      .resolve(s"target/test-generated/semantic-scaladoc/$name")
    delete_recursively(out)
    out
  }

  private def _read_scala(out: Path, relative: String): String = {
    val path = out.resolve(_scala_root).resolve(relative)
    withClue(s"expected generated public Scala source: $path: ") {
      Files.isRegularFile(path) shouldBe true
    }
    Files.readString(path)
  }

  private def _generate(input: Path, out: Path): Unit = {
    val diagnostics = run_modeler_scala(input, out)
    val log = out.resolveSibling(s"${out.getFileName}.log")
    write_file(log, diagnostics)
    withClue(s"modeler-scala input: $input; output: $out; captured stdout/stderr ($log):\n$diagnostics\n") {
      Files.isDirectory(out.resolve(_scala_root)) shouldBe true
    }
  }

  private def _required_scaladoc(source: String, declaration: String): String =
    _scaladoc_before(source, declaration).getOrElse(fail(s"Missing attached ScalaDoc for $declaration"))

  private def _scaladoc_before(source: String, declaration: String): Option[String] = {
    val definition = ("(?m)^[ \\t]*" + declaration).r.findFirstMatchIn(source)
      .getOrElse(fail(s"Missing generated declaration: $declaration"))
    val prefix = source.substring(0, definition.start)
    // Accept any indentation; the first closing delimiter must end the attached comment.
    "(?s)/\\*\\*((?:(?!\\*/).)*)\\*/\\s*\\z".r.findFirstMatchIn(prefix).map(_.group(1))
  }

  private def _source(description: Option[String]): String = {
    def _text_(authored: String): String = description match {
      case Some("authored") => authored
      case Some(blank) => blank
      case None => ""
    }
    def _section_(level: String, title: String, text: String): String =
      description.map(_ => s"$level $title\n\n${_text_(text)}\n\n").getOrElse("")
    val descriptionheader = description.map(_ => " description |").getOrElse("")
    val descriptionseparator = description.map(_ => "-------------|").getOrElse("")
    def _cell_(text: String): String = description.map(_ => s" ${_text_(text)} |").getOrElse("")
    val componentdescription = _section_("###", "DESCRIPTION", _component_text)
    val servicedescription = _section_("###", "DESCRIPTION", _service_text)
    val operationdescription = _section_("#####", "DESCRIPTION", _operation_text)
    val precondition = _section_("#####", "PRECONDITION", _precondition_text)
    val postcondition = _section_("#####", "POSTCONDITION", _postcondition_text)
    val attributes =
      s"""### ATTRIBUTE
         |
         || name      | type   | multiplicity | web-help |$descriptionheader
         ||-----------+--------+--------------+----------|$descriptionseparator
         || title     | string | 1            | ${_web_help_text} |${_cell_(_attribute_text)}
         || reference | string | 1            |          |${_cell_(_source_only_text)}
         || note      | string | ?            |          |${_cell_("")}
         |""".stripMargin
    val prefix = s"""# COMPONENT
       |
       |## Domain
       |
       |### PACKAGE
       |
       |domain
       |
       |${componentdescription}# SERVICE
       |
       |## Catalog
       |
       |${servicedescription}### OPERATION
       |
       |#### inspect
       |
       |${operationdescription}${precondition}${postcondition}##### TYPE
       |
       |QUERY
       |
       |##### INPUT
       |###### TYPE
       |void
       |
       |##### OUTPUT
       |###### TYPE
       |CatalogInspectionResult
       |
       |# ENTITY
       |
       |## CatalogEntry
       |
       |""".stripMargin
    val result = """
       |## CatalogInspectionResult
       |
       |### EXTENDS
       |
       |OperationResult
       |
       |### ATTRIBUTE
       |
       || name  | type   | multiplicity |
       ||-------+--------+--------------|
       || title | string | 1            |
       |""".stripMargin
    prefix + attributes + "\n# VALUE\n\n## CatalogLabel\n\n" + attributes + result
  }
}

package cozy.lint

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path, Paths}
import org.scalatest.GivenWhenThen
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class CozyFindingReinspectionSpec extends AnyWordSpec with Matchers with GivenWhenThen {
  import CozyFindingReinspection._

  "Entity string reinspection" should {
    "retain a semantic subject across line shifts and evaluate the changed source" in {
      val root = Paths.get("target", "cozy-finding-reinspection-spec")
      Files.createDirectories(root)
      val path = Files.createTempFile(root, "model-", ".cml")
      try {
        Given("two raw-string members and an explicitly selected member")
        val selection = Selection("model:orders", "Exhibition", "name")
        _write(path, _source("string"))
        val before = inspectEntityString(path, "source:1", "inspection:1", selection)

        When("the source gains lines without changing its subject")
        _write(path, "\n\n" + _source("string"))
        val shifted = inspectEntityString(path, "source:2", "inspection:2", selection)

        Then("the evaluator reports the same subject without using the location as identity")
        before.evaluation shouldBe "completed"
        before.findings.size shouldBe 1
        shifted.findings.size shouldBe 1
        shifted.findings.head.sourceIdentity shouldBe before.findings.head.sourceIdentity
        shifted.findings.head.entity shouldBe before.findings.head.entity
        shifted.findings.head.attribute shouldBe before.findings.head.attribute
        shifted.findings.head.line should not be before.findings.head.line
        shifted.dispositionMapping shouldBe "unsupported"

        When("the selected attribute is changed to a semantic type")
        _write(path, _source("entityid"))
        val after = inspectEntityString(path, "source:3", "inspection:3", selection)

        Then("the selected rule completes without that finding, but no disposition target is claimed")
        after.evaluation shouldBe "completed"
        after.findings shouldBe empty
        after.dispositionMapping shouldBe "unsupported"
        val other = inspectEntityString(path, "source:3", "inspection:4", selection.copy(attribute = "title"))
        other.findings.size shouldBe 1
        other.findings.head.attribute shouldBe "title"
        val missing = inspectEntityString(path, "source:3", "inspection:5", selection.copy(attribute = "absent"))
        missing.evaluation shouldBe "unsupported"
        missing.findings shouldBe empty
        after.sourceRevision shouldBe "source:3"
      } finally Files.deleteIfExists(path)
    }

    "resolve an exact portable key from persisted authored source and retain it after a type repair" in {
      val root = Paths.get("target", "cozy-finding-reinspection-spec")
      Files.createDirectories(root)
      val path = Files.createTempFile(root, "owned-model-", ".cml")
      val selection = Selection("model:orders", "Exhibition", "name")
      val component = "# COMPONENT\n\n## Orders\n\n### PACKAGE\n\norg.example\n\n"
      try {
        _write(path, component + _source("string"))
        val before = inspectPortableEntityString(path, "source:1", "inspection:1", selection)
        before.status shouldBe "completed"
        before.key shouldBe Some(PortableKey(entityStringRule, "raw-string", "component:org.example.Orders",
          "entity-attribute:Exhibition#name"))
        before.findings.size shouldBe 1
        val enabled = inspectPortableEntityStringWithPolicy(path, "source:1", "inspection:policy:1", selection, EntityStringPolicy(true))
        val disabled = inspectPortableEntityStringWithPolicy(path, "source:1", "inspection:policy:2", selection, EntityStringPolicy(false))
        enabled.observation.findings.size shouldBe 1
        enabled.observation.status shouldBe "completed"
        val allowed = inspectPortableEntityStringWithPolicy(path, "source:1", "inspection:policy:allow", selection,
          EntityStringPolicy(enabled = true, allowRawString = true))
        allowed.effectivePolicy.allowRawString shouldBe true
        allowed.rawFindings.size shouldBe 1
        allowed.observation.status shouldBe "completed"
        allowed.observation.key shouldBe enabled.observation.key
        allowed.observation.findings shouldBe empty
        disabled.effectivePolicy.enabled shouldBe false
        disabled.observation.status shouldBe "unsupported"
        disabled.observation.key shouldBe None
        disabled.observation.findings shouldBe empty
        _write(path, component + _source("entityid"))
        val after = inspectPortableEntityString(path, "source:2", "inspection:2", selection)
        after.status shouldBe "completed"
        after.key shouldBe before.key
        after.findings shouldBe empty
        _write(path, component + _source("string").replace("| title | string | 1 |", "| name | string | 1 |"))
        val duplicate = inspectPortableEntityString(path, "source:3", "inspection:3", selection)
        duplicate.status shouldBe "unsupported"
        duplicate.key shouldBe None
      } finally Files.deleteIfExists(path)
    }

    "retain an observed key through persisted accept and defer declarations" in {
      val root = Files.createTempDirectory(Files.createDirectories(Paths.get("target", "cozy-finding-reinspection-spec")), "disposition-").toAbsolutePath
      val source = root.resolve("model.cml")
      val selection = Selection("model:orders", "Exhibition", "name")
      val component = "# COMPONENT\n\n## Orders\n\n### PACKAGE\n\norg.example\n\n"
      val header = "# FINDING-DISPOSITION\n\n## Orders\n\n### decision\n\n"
      def declaration(kind: String): String = header +
        "rule = \"cml.domain.string-attribute\"\nfinding = \"raw-string\"\n" +
        "target = \"entity-attribute:Exhibition#name\"\nkind = \"" + kind +
        "\"\nreason = \"scoped decision\"\nprovenance = \"issue:orders:1\"\n"
      Vector("accept", "defer").foreach { kind =>
        _write(source, component + _source("string") + "\n" + declaration(kind))
        val observed = inspectPortableEntityString(source, "source:" + kind, "inspection:" + kind, selection)
        observed.status shouldBe "completed"
        observed.findings.size shouldBe 1
        val output = root.resolve("output-" + kind)
        cozy.Cozy.main(Array("modeler-scala-value", source.toString, "--save", output.toString))
        val generated = attributeDeclarations(source, output, "source:" + kind, "generation:" + kind)
        generated.isRight shouldBe true
        generated.right.get.declarations.head.properties.kind shouldBe kind
        generated.right.get.declarations.head.properties.target shouldBe observed.key.get.target
      }
    }

    "attribute an actual ordinary generated entity parameter and reject changed output" in {
      val root = Files.createTempDirectory(Files.createDirectories(Paths.get("target", "cozy-finding-reinspection-spec")), "generation-")
        .toAbsolutePath
      val source = root.resolve("model.cml")
      val output = root.resolve("generated")
      val component = "# COMPONENT\n\n## Orders\n\n### PACKAGE\n\norg.example\n\n"
      _write(source, component + _source("string"))
      cozy.Cozy.main(Array("modeler-scala-value", source.toString, "--save", output.toString))
      val attributed = attributeEntityParameter(source, output, "source:1", "generation:1", "Exhibition", "name")
      attributed.isRight shouldBe true
      val item = attributed.right.get
      item.scope shouldBe "component:org.example.Orders"
      item.cmlTarget shouldBe "entity-attribute:Exhibition#name"
      item.generatedOwner shouldBe "org.example.entity.Exhibition"
      item.generatedMember shouldBe "name"
      item.memberMode shouldBe "CaseClassParameter"
      val artifact = output.resolve(item.artifact)
      Files.write(artifact, "altered".getBytes(StandardCharsets.UTF_8))
      attributeEntityParameter(source, output, "source:1", "generation:1", "Exhibition", "name").isLeft shouldBe true
      Files.delete(artifact)
      attributeEntityParameter(source, output, "source:1", "generation:1", "Exhibition", "name").isLeft shouldBe true
    }

    "keep missing subjects and unreadable sources outside completed coverage" in {
      val path = Paths.get("target", "missing-reinspection-source.cml")
      Given("a missing source")
      val selection = Selection("model:orders", "Exhibition", "name")
      When("the rule is requested")
      val result = inspectEntityString(path, "source:1", "inspection:1", selection)
      Then("the evaluation fails without claiming coverage")
      result.evaluation shouldBe "failed"
      result.findings shouldBe empty
    }
  }

  private def _write(path: Path, value: String): Unit = {
    Files.write(path, value.getBytes(StandardCharsets.UTF_8))
    ()
  }

  private def _source(datatype: String): String = s"""# ENTITY
    |
    |## Exhibition
    |
    |### Attribute
    |
    || name | type | multiplicity |
    ||------+------|--------------|
    || name | $datatype | 1 |
    || title | string | 1 |
    |""".stripMargin
}

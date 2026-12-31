package cozy.modeler

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path, Paths}
import java.nio.file.attribute.PosixFilePermissions
import java.security.MessageDigest
import java.util.HexFormat
import java.util.zip.{ZipEntry, ZipOutputStream}
import io.circe.Json
import org.scalacheck.{Gen, Prop, Test}
import scala.collection.JavaConverters._
import org.scalatest.GivenWhenThen
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

/*
 * @since   Jun. 23, 2026
 *  version Jun. 27, 2026
 *  version Jul. 31, 2026
 *  version Aug. 30, 2026
 *  version Sep. 27, 2026
 * @version Nov. 12, 2026
 * @author  ASAMI, Tomoharu
 */
class ModelerScaffoldSpec extends AnyWordSpec with Matchers with GivenWhenThen with ModelerSpecSupport {
  private val _authored_cml =
    """# COMPONENT
      |
      |## Inventory
      |
      |### PACKAGE
      |
      |com.example.inventory
      |
      |# WEB
      |
      |expose:
      |  inventory.stock.read: public
      |""".stripMargin

  private def _with_model_work(body: Path => Unit): Unit = {
    val parent = Paths.get("target/test-generated").toAbsolutePath.normalize()
    Files.createDirectories(parent)
    val work = Files.createTempDirectory(parent, "scaffold-model-")
    try body(work)
    finally delete_recursively(work)
  }

  private def _check_test_dependencies(projectyaml: java.nio.file.Path): Unit = {
    val metadata = cozy.config.CozyProjectYamlConfig.load(projectyaml)
    metadata.list("build.dependencies.test") shouldBe Vector(
      "org.scalatest::scalatest:3.2.19",
      "org.scalatestplus::scalacheck-1-18:3.2.19.0"
    )
    metadata.list("build.dependencies.compile") should not contain (
      "org.scalatestplus::scalacheck-1-18:3.2.19.0"
    )
  }

  private val _ai_wrapper = "scripts/takumi/run-workflow.sh"
  private val _ai_skills = Vector("sm-delegate-task", "sm-goal-phase", "sm-goal-task",
    "sm-repository-sync", "sm-review-fix", "sm-split-phase", "sm-test-fix")
  private val _ai_assets = Vector(
    ("AGENTS.md", "project-instructions", "0644", "[rules](rules/RULE.md)\n[skill](.agents/skills/sm-goal-phase/SKILL.md)\n"),
    (".codex/config.toml", "codex-config", "0644", "# Local fixture\n"),
    (".codex/rules/takumi.rules", "codex-rule", "0644", "# Rule fixture\n"),
    ("rules/AGENT.md", "textus-rule", "0644", "# Guidance\n"),
    ("rules/RULE.md", "textus-rule", "0644", "# Rules\r\n"),
    (_ai_wrapper, "workflow-wrapper", "0755", "#!/bin/sh\ntouch wrapper-invoked\n")
  ) ++ _ai_skills.map { skill =>
    (s".agents/skills/$skill/SKILL.md", "skill", "0644", "[support](../../docs/spec/label-driven-test-selection.md)\n")
  } ++ Vector("cost-role-mapping", "dispatch-mappings").map { name =>
    (s".agents/skills/sm-goal-phase/$name.json", "skill", "0644", "{}\n")
  } ++ Vector(".agents", ".codex").flatMap { base =>
    Vector("analysis", "chat_waiter", "design", "implementation", "repair", "review").map { name =>
      (s"$base/agents/sm_workflow_$name.toml", "agent", "0644", "# Agent fixture\n")
    }
  } ++ Vector(".agents/RULE.md", ".agents/install-sm-workflow.py", ".agents/sm-workflow-metals-bridge.py",
    ".agents/scripts/goal-phase-dispatch.py", ".agents/scripts/migrate-runtime-caller-format.py",
    ".agents/scripts/native-goal-authority.py", ".agents/scripts/native-goal-command.py",
    ".agents/docs/spec/label-driven-test-selection.md", ".agents/docs/spec/normal-typed-sbt-validation.md",
    ".agents/docs/spec/development-mode-validation.md").map(path => (path, "supporting-file", "0644", "fixture\n"))

  private def _ai_archive(
    path: Path,
    assets: Vector[(String, String, String, String)] = _ai_assets,
    version: String = "0.1.0-dev.1",
    schema: String = "takumi.project-ai-bundle.v1",
    extras: Vector[(String, String)] = Vector.empty,
    workflowversion: String = "0.1.1-SNAPSHOT"
  ): String = {
    val zero = "0" * 64
    val wrapper = assets.find(_._1 == _ai_wrapper).fold(zero)(entry => _ai_digest(entry._4.getBytes(StandardCharsets.UTF_8)))
    val sorted = assets.sortBy(_._1)
    val files = sorted.map { case (name, role, mode, content) =>
      Json.obj("path" -> Json.fromString(name), "role" -> Json.fromString(role),
        "mode" -> Json.fromString(mode), "sha256" -> Json.fromString(_ai_digest(content.getBytes(StandardCharsets.UTF_8))))
    }
    val manifest = Json.obj(
      "schemaVersion" -> Json.fromString(schema), "bundleId" -> Json.fromString("takumi-project-ai"),
      "bundleVersion" -> Json.fromString(version), "producer" -> Json.fromString("textus-toolchain-runner"),
      "compatibility" -> Json.obj("cozyConsumerContract" -> Json.fromString("p97-03-v1"),
        "smWorkflowVersion" -> Json.fromString(workflowversion)),
      "sources" -> Json.obj("smWorkflowSkillsSha256" -> Json.fromString(zero),
        "smWorkflowCarSha256" -> Json.fromString(zero), "textusRulesSha256" -> Json.fromString(zero),
        "textusRulesRevision" -> Json.fromString("0" * 40), "hostWrapperSha256" -> Json.fromString(wrapper)),
      "files" -> Json.arr(files: _*)
    )
    val overrides = extras.toMap
    val payload =
      sorted.map { case (name, _, _, content) =>
        val entry = "project/" + name
        entry -> overrides.getOrElse(entry, content)
      }.foldLeft(Vector.empty[(String, String)]) { (entries, entry) =>
        if (entries.exists(_._1 == entry._1)) entries else entries :+ entry
      }
    val entries = Vector("manifest.json" -> manifest.noSpaces) ++ payload ++
      extras.filterNot { case (name, _) => payload.exists(_._1 == name) }
    val stream = new ZipOutputStream(Files.newOutputStream(path))
    try entries.foreach { case (name, content) =>
      stream.putNextEntry(new ZipEntry(name))
      stream.write(content.getBytes(StandardCharsets.UTF_8))
      stream.closeEntry()
    } finally stream.close()
    _ai_digest(Files.readAllBytes(path))
  }

  private def _ai_digest(bytes: Array[Byte]): String =
    HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))

  private def _ai_options(archive: Path, digest: String): Vector[String] =
    Vector("--ai", s"--ai-bundle=$archive", "--ai-bundle-sha256", digest)

  private def _initialize_ai(root: Path, options: Seq[String]): Unit =
    cozy.Cozy.main((Vector("init", "component", "--save", root.toString) ++ options).toArray)

  "CML modeler scaffold generation" should {
    "initialize an application from an authored CML" which {
      "preserves its basename and uses the same build input contract across commands and layouts" in {
        Given("a component model with package and WEB declarations, and portable CML filenames")
        val filenames = Gen.choose(1, 10000).map(value => s"inventory model-$value.cml")

        When("both commands scaffold each layout with those filenames")
        val property = Prop.forAll(filenames) { filename =>
          _with_model_work { work =>
            val input = Files.writeString(work.resolve(filename), _authored_cml)
            Vector("car", "car-sar").foreach { layout =>
              val init = work.resolve(s"init-$layout")
              val legacy = work.resolve(s"legacy-$layout")
              val relative = if (layout == "car-sar") Paths.get("component") else Paths.get("")
              Vector(init, legacy).foreach { root =>
                write_file(root.resolve(relative).resolve("src/main/scala/Kept.scala"), "object Kept")
                write_file(root.resolve(relative).resolve("target/kept.txt"), "existing target")
              }
              cozy.Cozy.main(Array("init", "component", "--save", init.toString, "--kind", layout, s"--model=$input"))
              cozy.Cozy.main(Array("car-sbt-project", "--save", legacy.toString, "--style", layout, input.toString))

              val build = Files.readString(init.resolve("build.sbt"))
              Files.readString(legacy.resolve("build.sbt")) shouldBe build
              build should include ("\"" + filename + "\"")
              build should include ("cozyGenerate := (cozyGenerate dependsOn cozyPrepareAuthoredModel).value")
              build should include ("cozyCncfRuntimeDescriptorSelection := (cozyCncfRuntimeDescriptorSelection dependsOn cozyPrepareAuthoredModel).value")
              build should include ("scaffold-model-input")
              if (layout == "car-sar")
                build should include ("baseDirectory.value.getParentFile")
              Vector(init, legacy).foreach { root =>
                val component = root.resolve(relative)
                Files.readString(root.resolve(filename)) shouldBe _authored_cml
                Files.exists(component.resolve("src/main/cozy")) shouldBe false
                Files.readString(component.resolve("src/main/scala/Kept.scala")) shouldBe "object Kept"
                Files.readString(component.resolve("target/kept.txt")) shouldBe "existing target"
                Files.exists(component.resolve("src/main/scala/com/example/inventory/impl/ComponentFactory.scala")) shouldBe false
                Files.readString(component.resolve("src/main/web-inf/form.yaml")) should include ("inventory.stock.read: public")
                val metadata = cozy.config.CozyProjectYamlConfig.load(component.resolve("project.yaml"))
                metadata.value("project.namespace") shouldBe Some("com.example")
                metadata.value("project.id") shouldBe Some("Inventory")
                if (layout == "car-sar") Files.exists(root.resolve("project.yaml")) shouldBe false
              }
            }
            Files.readString(input) shouldBe _authored_cml
          }
          true
        }

        Then("the two commands preserve the authoring and build contract for each generated filename")
        val result = Test.check(Test.Parameters.default.withMinSuccessfulTests(8).withWorkers(1), property)
        withClue(result.toString) { result.passed shouldBe true }
      }

      "uses the canonical project configuration when it differs from the CML identity" in {
        Given("a canonical configuration and a CML declaring a different component")
        _with_model_work { work =>
          val input = Files.writeString(work.resolve("inventory.cml"), _authored_cml)
          val config = Files.writeString(work.resolve("configuration.yaml"),
            "project:\n  namespace: org.example\n  id: Configured\n  component:\n    version: 0.8.0-SNAPSHOT\n")
          val root = work.resolve("application")

          When("the configured component is initialized with the supplied CML and legacy identity options")
          cozy.Cozy.main(Array("init", "component", "--model", input.toString, "--config", config.toString,
            "--save", root.toString, "--kind", "car-sar", "--name", "legacy-ignored", "--component", "Ignored"))

          Then("component project metadata retains the configuration and the root model retains its bytes")
          val metadata = cozy.config.CozyProjectYamlConfig.load(root.resolve("component/project.yaml"))
          metadata.value("project.namespace") shouldBe Some("org.example")
          metadata.value("project.id") shouldBe Some("Configured")
          metadata.value("project.component.version") shouldBe Some("0.8.0-SNAPSHOT")
          Files.readString(root.resolve("inventory.cml")) shouldBe _authored_cml
          Files.exists(root.resolve("project.yaml")) shouldBe false
        }
      }

      "rejects an inadmissible model before changing any project files" in {
        Given("a missing CML, a directory named like one, and an existing application with custom content")
        _with_model_work { work =>
          val missing = work.resolve("missing.cml")
          val directory = Files.createDirectory(work.resolve("directory.cml"))
          val absent = work.resolve("absent")
          val existing = Files.createDirectory(work.resolve("existing"))
          val marker = Files.writeString(existing.resolve("build.sbt"), "custom build")

          When("the commands receive the bad model paths or are missing an explicit option value")
          val commands = Vector(
            Array("init", "component", "--model", "--save", absent.toString),
            Array("init", "component", "--save", absent.toString, s"--model=$missing"),
            Array("init", "component", "--save", existing.toString, s"--model=$directory", "--overwrite-project-files"),
            Array("car-sbt-project", "--save", absent.toString, directory.toString),
            Array("car-sbt-project", "--save", existing.toString, missing.toString, "--overwrite-project-files")
          )
          val failures = commands.map(args => intercept[Exception] { cozy.Cozy.main(args) })

          Then("every diagnostic identifies model admission and the output inventory is unchanged")
          failures.foreach(_.getMessage.toLowerCase(java.util.Locale.ROOT) should include ("model"))
          Files.exists(absent) shouldBe false
          Files.readString(marker) shouldBe "custom build"
          val entries = Files.list(existing)
          try entries.iterator.asScala.toVector shouldBe Vector(marker)
          finally entries.close()
        }
      }

      "preserves a root input selected through an alias and rejects differing CML even in overwrite mode" in {
        Given("a real root model, an alias to it, and another CML with the same basename")
        _with_model_work { work =>
          val root = Files.createDirectory(work.resolve("application"))
          val model = Files.writeString(root.resolve("inventory.cml"), _authored_cml)
          val aliasdir = Files.createDirectory(work.resolve("alias"))
          val alias = Files.createSymbolicLink(aliasdir.resolve("inventory.cml"), model)
          val otherdir = Files.createDirectory(work.resolve("other"))
          val other = Files.writeString(otherdir.resolve("inventory.cml"), "# Different model\n")

          When("the initializer receives the alias and then a conflicting authored model")
          cozy.Cozy.main(Array("init", "component", "--save", root.toString, "--model", alias.toString))
          val build = Files.writeString(root.resolve("build.sbt"), "preserved build")
          val failure = intercept[Exception] {
            cozy.Cozy.main(Array("car-sbt-project", other.toString, "--save", root.toString, "--overwrite-project-files"))
          }

          Then("the selected file, its alias, and the project survive without an authored backup")
          failure.getMessage should include ("Existing authored model")
          Files.isSameFile(model, alias) shouldBe true
          Files.readString(model) shouldBe _authored_cml
          Files.readString(other) shouldBe "# Different model\n"
          Files.readString(build) shouldBe "preserved build"
          Files.exists(root.resolve("inventory.cml.bak")) shouldBe false
        }
      }

      "protects a selected model when a generated project path is its alias" in {
        Given("a project whose build.sbt is a symbolic link to the selected source")
        _with_model_work { work =>
          val input = Files.writeString(work.resolve("inventory.cml"), _authored_cml)
          val root = Files.createDirectory(work.resolve("application"))
          val alias = Files.createSymbolicLink(root.resolve("build.sbt"), input)

          When("overwrite mode requests the supplied model and scaffold together")
          val failure = intercept[Exception] {
            cozy.Cozy.main(Array("init", "component", "--model", input.toString, "--save", root.toString, "--overwrite-project-files"))
          }

          Then("preflight preserves the selected model and creates no new files")
          failure.getMessage should include ("Scaffold destination conflicts")
          Files.isSameFile(input, alias) shouldBe true
          Files.readString(input) shouldBe _authored_cml
          val entries = Files.list(root)
          try entries.iterator.asScala.toVector shouldBe Vector(alias)
          finally entries.close()
        }
      }
    }

    "import authored development documents" which {
      "ignores indented code examples when diagnosing references" in {
        Given("an indented code example and a real missing link")
        _with_model_work { work =>
          val phase = Files.writeString(work.resolve("phase-code.md"),
            "Example:\n\n    [example](ignored-indented.md)\n\n[real](missing-real.md)\n")
          val root = work.resolve("code-project")
          val errors = new ByteArrayOutputStream()
          val stream = new PrintStream(errors)
          When("the document is imported")
          try Console.withErr(stream) {
            cozy.Cozy.main(Array("init", "component", "--save", root.toString, "--phase", phase.toString))
          } finally stream.close()
          Then("only the real missing target is reported")
          errors.toString("UTF-8") should include ("missing-real.md")
          errors.toString("UTF-8") should not include ("ignored-indented.md")
        }
      }

      "resolves percent-encoded relative destinations" in {
        Given("existing files with spaces and plus signs and an encoded missing target")
        _with_model_work { work =>
          val outside = Files.writeString(work.resolve("outside.md"), "present")
          val absolute = "%2F" + outside.toAbsolutePath.toString.stripPrefix("/")
          val phase = Files.writeString(work.resolve("phase-encoded.md"),
            "[space](existing%20file.md#part)\n[plus](a+b.md)\n[missing](missing%20file.md)\n" +
              s"[absolute]($absolute)\n")
          val root = Files.createDirectories(work.resolve("encoded-project"))
          Files.writeString(root.resolve("existing file.md"), "present")
          Files.writeString(root.resolve("a+b.md"), "present")
          val errors = new ByteArrayOutputStream()
          val stream = new PrintStream(errors)
          When("the document is imported")
          try Console.withErr(stream) {
            cozy.Cozy.main(Array("init", "component", "--save", root.toString, "--phase", phase.toString))
          } finally stream.close()
          Then("existing destinations resolve and the missing target retains its spelling")
          val output = errors.toString("UTF-8")
          output should not include ("existing%20file.md")
          output should not include ("a+b.md")
          output should include ("missing%20file.md")
          output should include (absolute)
          Files.readAllBytes(root.resolve("phase-encoded.md")).toVector shouldBe Files.readAllBytes(phase).toVector
        }
      }

      "diagnoses reference definitions and angle-bracket destinations" in {
        Given("reference links and inline links to existing and missing paths with spaces")
        _with_model_work { work =>
          val phase = Files.writeString(work.resolve("references.md"),
            "[guide][ref]\n[available][ok]\n\n[ref]: missing.md\n[ok]: <existing file.md#part>\n\n" +
              "[inline](<existing file.md> \"title\")\n[missing](<missing file.md>)\n" +
              "```\n[code]: ignored.md\n```\n")
          val root = Files.createDirectories(work.resolve("reference-project"))
          Files.writeString(root.resolve("existing file.md"), "present")
          val errors = new ByteArrayOutputStream()
          val stream = new PrintStream(errors)
          When("the document is imported")
          try Console.withErr(stream) {
            cozy.Cozy.main(Array("init", "component", "--save", root.toString, "--phase", phase.toString))
          } finally stream.close()
          Then("missing targets are reported and existing targets and code are ignored")
          val output = errors.toString("UTF-8")
          output should include ("missing.md")
          output should include ("missing file.md")
          output should not include ("existing file.md")
          output should not include ("ignored.md")
          Files.readAllBytes(root.resolve("references.md")).toVector shouldBe Files.readAllBytes(phase).toVector
        }
      }

      "preserves a readable document whose references cannot be decoded as UTF-8" in {
        Given("a document containing invalid UTF-8 bytes")
        _with_model_work { work =>
          val bytes = Array[Byte](0x66, 0x80.toByte, 0x0a)
          val phase = Files.write(work.resolve("binary-phase.md"), bytes)
          val root = work.resolve("binary-project")
          val errors = new ByteArrayOutputStream()
          val stream = new PrintStream(errors)
          When("the document is imported")
          try Console.withErr(stream) {
            cozy.Cozy.main(Array("init", "component", "--save", root.toString, "--phase", phase.toString))
          } finally stream.close()
          Then("the original bytes are retained and the skipped analysis is reported")
          Files.readAllBytes(root.resolve("binary-phase.md")).toVector shouldBe bytes.toVector
          Files.readAllBytes(phase).toVector shouldBe bytes.toVector
          errors.toString("UTF-8") should include ("Cannot analyze references")
          errors.toString("UTF-8") should include ("binary-phase.md")
        }
      }

      "preserves independent documents and diagnoses unresolved links in both layouts" in {
        Given("two documents with CRLF bytes, sibling links, a missing link, and external AI settings")
        _with_model_work { work =>
          val phase = Files.writeString(work.resolve("phase.md"), "[Checklist](checklist.md#item)\r\n[Missing](missing.md)\r\n`[example](ignored.md)`\r\n")
          val checklist = Files.writeString(work.resolve("checklist.md"), "# Item\r\n")
          val model = Files.writeString(work.resolve("inventory.cml"), _authored_cml)
          Vector("car", "car-sar").foreach { layout =>
            Vector(0, 1, 2, 3).foreach { selection =>
              val root = work.resolve(s"$layout-$selection")
              write_file(root.resolve(".external-ai/settings"), "keep")
              val opts = (if ((selection & 1) != 0) Vector("--phase", phase.toString) else Vector.empty) ++
                (if ((selection & 2) != 0) Vector(s"--checklist=$checklist") else Vector.empty) ++
                (if (selection % 2 == 0) Vector("--model", model.toString) else Vector.empty)
              val errors = new ByteArrayOutputStream()
              val stream = new PrintStream(errors)
              When("initialization imports the selected inputs without AI")
              try Console.withErr(stream) {
                cozy.Cozy.main((Vector("init", "component", "--save", root.toString, "--kind", layout) ++ opts).toArray)
              } finally stream.close()
              Then("content and external settings remain unchanged and missing targets are reported")
              Files.readString(root.resolve(".external-ai/settings")) shouldBe "keep"
              Files.exists(root.resolve("phase.md")) shouldBe ((selection & 1) != 0)
              Files.exists(root.resolve("checklist.md")) shouldBe ((selection & 2) != 0)
              if ((selection & 1) != 0) {
                Files.readAllBytes(root.resolve("phase.md")).toVector shouldBe Files.readAllBytes(phase).toVector
                errors.toString("UTF-8") should include ("missing.md")
                errors.toString("UTF-8") should not include ("ignored.md")
                if ((selection & 2) != 0) errors.toString("UTF-8") should not include ("checklist.md#item")
              }
              if ((selection & 2) != 0)
                Files.readAllBytes(root.resolve("checklist.md")).toVector shouldBe Files.readAllBytes(checklist).toVector
            }
          }
        }
      }

      "diagnoses selected document links against the existing layout when project files are skipped" in {
        Given("a phase linking to a selected checklist and two output layouts")
        _with_model_work { work =>
          val phase = Files.writeString(work.resolve("phase.md"), "[Checklist](checklist.md#item)\n")
          val checklist = Files.writeString(work.resolve("checklist.md"), "# Item\n")
          Vector(false, true).foreach { existing =>
            val root = work.resolve(if (existing) "existing" else "absent")
            if (existing) write_file(root.resolve("checklist.md"), "# Item\n")
            val errors = new ByteArrayOutputStream()
            val stream = new PrintStream(errors)
            When("initialization skips project files")
            try Console.withErr(stream) {
              cozy.Cozy.main(Array("init", "component", "--save", root.toString, "--phase", phase.toString,
                "--checklist", checklist.toString, "--no-project-files"))
            } finally stream.close()
            Then("only an absent checklist is reported and source files remain unchanged")
            errors.toString("UTF-8").contains("checklist.md#item") shouldBe !existing
            Files.exists(root.resolve("phase.md")) shouldBe false
            Files.exists(root.resolve("checklist.md")) shouldBe existing
            Files.readString(phase) shouldBe "[Checklist](checklist.md#item)\n"
            Files.readString(checklist) shouldBe "# Item\n"
          }
        }
      }

      "rejects case variants of generated paths before creating either layout" in {
        Given("authored documents whose names overlap generated files or directories by case")
        _with_model_work { work =>
          val build = Files.writeString(work.resolve("BUILD.SBT"), "authored build")
          val directory = Files.writeString(work.resolve("PROJECT"), "authored directory")
          Vector("car", "car-sar").foreach { layout =>
            Vector(false, true).foreach { overwrite =>
              Vector(build, directory).foreach { document =>
                val root = work.resolve(s"generated-$layout-$overwrite-${document.getFileName}")
                val policy = if (overwrite) Vector("--overwrite-project-files") else Vector.empty
                When("initialization preflights a fresh destination")
                val failure = intercept[Exception] {
                  _initialize_ai(root, Vector("--kind", layout, "--phase", document.toString) ++ policy)
                }
                Then("the destination is absent and both source documents are unchanged")
                failure.getMessage should include ("Authored destination conflicts with a scaffold path")
                failure.getMessage should include (document.getFileName.toString)
                Files.exists(root) shouldBe false
                Files.readString(build) shouldBe "authored build"
                Files.readString(directory) shouldBe "authored directory"
              }
            }
          }
        }
      }

      "rejects authored names differing only by case before creating either layout" in {
        Given("two authored documents with case-variant basenames in separate directories")
        _with_model_work { work =>
          val first = Files.createDirectories(work.resolve("first"))
          val second = Files.createDirectories(work.resolve("second"))
          val phase = Files.writeString(first.resolve("Phase.md"), "phase content")
          val checklist = Files.writeString(second.resolve("phase.md"), "checklist content")
          Vector("car", "car-sar").foreach { layout =>
            Vector(false, true).foreach { overwrite =>
              val root = work.resolve(s"authored-$layout-$overwrite")
              val policy = if (overwrite) Vector("--overwrite-project-files") else Vector.empty
              When("initialization preflights both documents")
              val failure = intercept[Exception] {
                _initialize_ai(root, Vector("--kind", layout, "--phase", phase.toString,
                  "--checklist", checklist.toString) ++ policy)
              }
              Then("the destination is absent and both inputs retain their content")
              failure.getMessage should include ("Authored inputs have conflicting destination names")
              Files.exists(root) shouldBe false
              Files.readString(phase) shouldBe "phase content"
              Files.readString(checklist) shouldBe "checklist content"
            }
          }
        }
      }

      "rejects Unicode-equivalent authored and generated destinations before writes" in {
        Given("authored names that fold to generated or other authored names")
        _with_model_work { work =>
          val first = Files.createDirectories(work.resolve("unicode-first"))
          val second = Files.createDirectories(work.resolve("unicode-second"))
          val build = Files.writeString(first.resolve("build.ſbt"), "authored build")
          val pairs = Vector(("phase-Σ.md", "phase-ς.md"), ("phase-ß.md", "phase-SS.md"),
            ("phase-é.md", "phase-e\u0301.md"))
          val documents = pairs.map { case (left, right) =>
            Files.writeString(first.resolve(left), "first document") ->
              Files.writeString(second.resolve(right), "second document")
          }
          Vector("car", "car-sar").foreach { layout =>
            Vector(false, true).foreach { overwrite =>
              val policy = if (overwrite) Vector("--overwrite-project-files") else Vector.empty
              val buildroot = work.resolve(s"unicode-build-$layout-$overwrite")
              When("a generated path aliases an authored destination")
              val buildfailure = intercept[Exception] {
                _initialize_ai(buildroot, Vector("--kind", layout, "--phase", build.toString) ++ policy)
              }
              Then("the conflict is diagnosed before creating the project")
              buildfailure.getMessage should include ("Authored destination conflicts with a scaffold path")
              Files.exists(buildroot) shouldBe false
              Files.readString(build) shouldBe "authored build"
              documents.zipWithIndex.foreach { case ((phase, checklist), index) =>
                val root = work.resolve(s"unicode-authored-$layout-$overwrite-$index")
                val failure = intercept[Exception] {
                  _initialize_ai(root, Vector("--kind", layout, "--phase", phase.toString,
                    "--checklist", checklist.toString) ++ policy)
                }
                failure.getMessage should include ("Authored inputs have conflicting destination names")
                Files.exists(root) shouldBe false
                Files.readString(phase) shouldBe "first document"
                Files.readString(checklist) shouldBe "second document"
              }
            }
          }
        }
      }

      "rejects collisions and invalid options before touching the destination" in {
        Given("documents with colliding names and scaffold paths")
        _with_model_work { work =>
          val first = Files.createDirectories(work.resolve("one"))
          val second = Files.createDirectories(work.resolve("two"))
          val phase = Files.writeString(first.resolve("phase.md"), "phase")
          val duplicate = Files.writeString(second.resolve("phase.md"), "other")
          val build = Files.writeString(first.resolve("build.sbt"), "authored")
          val directory = Files.writeString(first.resolve("project"), "authored")
          val root = work.resolve("absent")
          val commands = Vector(
            Vector("--phase", phase.toString, "--checklist", duplicate.toString),
            Vector("--phase", build.toString), Vector("--phase", directory.toString),
            Vector("--phase"), Vector("--phase", phase.toString, "--phase", phase.toString),
            Vector("--checklist", work.resolve("missing.md").toString)
          )
          When("each invalid selection is initialized in overwrite mode")
          commands.foreach { options =>
            intercept[Exception] {
              cozy.Cozy.main((Vector("init", "component", "--save", root.toString, "--overwrite-project-files") ++ options).toArray)
            }
            Files.exists(root) shouldBe false
          }
          val cml = Files.writeString(first.resolve("same.cml"), _authored_cml)
          val cmlcollision = Files.writeString(second.resolve("same.cml"), "document")
          intercept[Exception] {
            cozy.Cozy.main(Array("init", "component", "--save", root.toString, "--model", cml.toString, "--phase", cmlcollision.toString))
          }
          Files.exists(root) shouldBe false
          val backroot = Files.createDirectory(work.resolve("backup"))
          Files.writeString(backroot.resolve("build.sbt"), "custom")
          val backupsource = Files.writeString(first.resolve("build.sbt.bak"), "authored")
          intercept[Exception] {
            cozy.Cozy.main(Array("init", "component", "--save", backroot.toString, "--phase", backupsource.toString))
          }
          Files.readString(backroot.resolve("build.sbt")) shouldBe "custom"
          Files.exists(backroot.resolve("build.sbt.bak")) shouldBe false
          val existing = Files.createDirectory(work.resolve("existing"))
          val retained = Files.writeString(existing.resolve("phase.md"), "retained")
          intercept[Exception] {
            cozy.Cozy.main(Array("init", "component", "--save", existing.toString, "--phase", phase.toString, "--overwrite-project-files"))
          }
          Then("sources and existing authored files survive without backups")
          Files.readString(retained) shouldBe "retained"
          Files.readString(phase) shouldBe "phase"
          Files.exists(existing.resolve("phase.md.bak")) shouldBe false
          val entries = Files.list(existing)
          try entries.iterator.asScala.toVector shouldBe Vector(retained) finally entries.close()
        }
      }
    }

    "install an explicitly selected Toolchain AI bundle" which {
      "reject a Unicode-equivalent authored destination before installing the bundle" in {
        Given("a pinned bundle and a document whose name aliases AGENTS.md")
        _with_model_work { work =>
          val archive = work.resolve("toolchain.zip")
          val digest = _ai_archive(archive)
          val phase = Files.writeString(work.resolve("AGENTſ.md"), "authored instructions")
          Vector("car", "car-sar").foreach { layout =>
            Vector(false, true).foreach { overwrite =>
              val root = work.resolve(s"unicode-ai-$layout-$overwrite")
              val policy = if (overwrite) Vector("--overwrite-project-files") else Vector.empty
              When("the selected bundle and document are preflighted together")
              val failure = intercept[Exception] {
                _initialize_ai(root, Vector("--kind", layout, "--phase", phase.toString) ++
                  _ai_options(archive, digest) ++ policy)
              }
              Then("the conflict is diagnosed without creating the project or changing inputs")
              failure.getMessage should include ("Destination conflicts with a scaffold path or selected input")
              Files.exists(root) shouldBe false
              Files.readString(phase) shouldBe "authored instructions"
              Files.exists(archive) shouldBe true
            }
          }
        }
      }

      "keep build and metadata identical across independent document and AI selections" in {
        Given("one authored model, two linked documents, and a pinned fixture bundle")
        _with_model_work { work =>
          val archive = work.resolve("toolchain.zip")
          val digest = _ai_archive(archive)
          val model = Files.writeString(work.resolve("inventory.cml"), _authored_cml)
          val phase = Files.writeString(work.resolve("phase.md"), "[Checklist](checklist.md)\n")
          val checklist = Files.writeString(work.resolve("checklist.md"), "[Phase](phase.md)\n")
          val documents = Vector("phase.md", "checklist.md")
          val assets = _ai_assets.map(_._1) :+ ".cozy/ai-bundle.json"

          def _files_(root: Path): Map[String, Vector[Byte]] = {
            val walk = Files.walk(root)
            try walk.iterator.asScala.filter(path => Files.isRegularFile(path)).map { path =>
              root.relativize(path).toString -> Files.readAllBytes(path).toVector
            }.toMap finally walk.close()
          }

          Vector("car", "car-sar").foreach { layout =>
            val routes = Vector((false, false), (true, false), (false, true), (true, true))
            val roots = routes.map { case (docs, ai) =>
              val root = work.resolve(s"comparison-$layout-$docs-$ai")
              write_file(root.resolve(".external-ai/settings"), "keep")
              val imports = if (docs) Vector("--phase", phase.toString, "--checklist", checklist.toString) else Vector.empty
              val bundle = if (ai) _ai_options(archive, digest) else Vector.empty
              (root, imports ++ bundle)
            }

            When("each route initializes the same supplied model")
            roots.foreach { case (root, options) =>
              _initialize_ai(root, Vector("--kind", layout, "--model", model.toString) ++ options)
            }

            Then("only requested authored documents and admitted bundle files differ")
            val baseline = _files_(roots.head._1)
            routes.zip(roots).foreach { case ((docs, ai), (root, _)) =>
              val actual = _files_(root)
              val additions = (if (docs) documents else Vector.empty) ++ (if (ai) assets else Vector.empty)
              actual.keySet shouldBe (baseline.keySet ++ additions)
              baseline.foreach { case (name, bytes) => actual(name) shouldBe bytes }
              if (docs) {
                actual("phase.md") shouldBe Files.readAllBytes(phase).toVector
                actual("checklist.md") shouldBe Files.readAllBytes(checklist).toVector
              }
              if (ai) _ai_assets.foreach { case (name, _, _, content) =>
                actual(name) shouldBe content.getBytes(StandardCharsets.UTF_8).toVector
              }
              if (ai) actual(".cozy/ai-bundle.json") shouldBe _files_(roots(2)._1)(".cozy/ai-bundle.json")
              Files.readString(root.resolve(".external-ai/settings")) shouldBe "keep"
              Files.readString(root.resolve("inventory.cml")) shouldBe _authored_cml
            }
          }
          Files.readString(model) shouldBe _authored_cml
        }
      }

      "uses one pinned archive with the supplied model and independent documents in either layout" in {
        Given("a pinned bundle, an authored CML, and documents linking to the installed instructions")
        _with_model_work { work =>
          val archive = work.resolve("toolchain.zip")
          val digest = _ai_archive(archive)
          val model = Files.writeString(work.resolve("inventory.cml"), _authored_cml)
          val phase = Files.writeString(work.resolve("phase.md"), "[Instructions](AGENTS.md)\n")
          val checklist = Files.writeString(work.resolve("checklist.md"), "[Phase](phase.md)\n")
          Vector("car", "car-sar").foreach { layout =>
            Vector(false, true).foreach { documents =>
              val root = work.resolve(s"$layout-$documents")
              write_file(root.resolve(".external-ai/settings"), "keep")
              val imports = if (documents) Vector("--phase", phase.toString, "--checklist", checklist.toString) else Vector.empty
              val options = Vector("--kind", layout, "--model", model.toString) ++ _ai_options(archive, digest) ++ imports
              val errors = new ByteArrayOutputStream()
              val stream = new PrintStream(errors)

              When("initialization installs the pinned bundle and is repeated with overwrite enabled")
              try Console.withErr(stream) { _initialize_ai(root, options) }
              finally stream.close()
              val wrapper = root.resolve(_ai_wrapper)
              val modified = Files.getLastModifiedTime(wrapper)
              _initialize_ai(root, options :+ "--overwrite-project-files")

              Then("the declared bytes and modes are retained, and the wrapper has never run")
              _ai_assets.foreach { case (name, _, mode, content) =>
                val path = root.resolve(name)
                Files.readAllBytes(path).toVector shouldBe content.getBytes(StandardCharsets.UTF_8).toVector
                PosixFilePermissions.toString(Files.getPosixFilePermissions(path)) shouldBe
                  (if (mode == "0755") "rwxr-xr-x" else "rw-r--r--")
              }
              Files.isExecutable(wrapper) shouldBe true
              Files.getLastModifiedTime(wrapper) shouldBe modified
              Files.exists(root.resolve("wrapper-invoked")) shouldBe false
              Files.readString(root.resolve(".cozy/ai-bundle.json")) should include (digest)
              Files.readString(root.resolve(".cozy/ai-bundle.json")) should not include (archive.toString)
              Files.readString(root.resolve(".external-ai/settings")) shouldBe "keep"
              Files.readString(root.resolve("inventory.cml")) shouldBe _authored_cml
              Files.exists(root.resolve("phase.md")) shouldBe documents
              Files.exists(root.resolve("checklist.md")) shouldBe documents
              val metadata = if (layout == "car") "project.yaml" else "component/project.yaml"
              Files.readString(root.resolve(metadata)) should not include ("aiBundle")
              Files.readString(root.resolve("build.sbt")) should not include (_ai_wrapper)
              errors.toString("UTF-8") should not include ("Unresolved reference")
            }
          }
          _ai_digest(Files.readAllBytes(archive)) shouldBe digest
          Files.readString(model) shouldBe _authored_cml
        }
      }

      "install a pinned bundle declaring sm-workflow 0.1.1 in either layout" in {
        Given("a valid Toolchain bundle pinned to formal sm-workflow 0.1.1")
        _with_model_work { work =>
          val archive = work.resolve("formal.zip")
          val digest = _ai_archive(archive, workflowversion = "0.1.1")
          val layouts = Vector("car", "car-sar")

          When("each layout is initialized with the pinned bundle")
          val roots = layouts.map { layout =>
            val root = work.resolve(layout)
            _initialize_ai(root, Vector("--kind", layout) ++ _ai_options(archive, digest))
            root
          }

          Then("both layouts contain the declared assets and a receipt for the archive")
          roots.foreach { root =>
            _ai_assets.foreach { case (name, _, _, content) =>
              Files.readString(root.resolve(name)) shouldBe content
            }
            Files.isExecutable(root.resolve(_ai_wrapper)) shouldBe true
            Files.readString(root.resolve(".cozy/ai-bundle.json")) should include (digest)
          }
        }
      }

      "reject unrecognized workflow versions before writing scaffold files" in {
        Given("valid pinned archives declaring a nearby release or a differently spelled version")
        _with_model_work { work =>
          val versions = Vector("0.1.2", "0.1.1 ")
          versions.zipWithIndex.foreach { case (version, index) =>
            val archive = work.resolve(s"unsupported-$index.zip")
            val digest = _ai_archive(archive, workflowversion = version)
            val root = work.resolve(s"project-$index")

            When("component initialization selects the archive by its matching digest")
            val failure = intercept[Exception] { _initialize_ai(root, _ai_options(archive, digest)) }

            Then("the version is rejected and the destination stays absent")
            failure.getMessage should include ("Incompatible release")
            Files.exists(root) shouldBe false
          }
        }
      }

      "reads an explicit config selector only when requested and lets a complete CLI pair take precedence" in {
        Given("a valid config-relative archive, invalid selectors, and an application using external AI settings")
        _with_model_work { work =>
          val configdir = Files.createDirectory(work.resolve("config"))
          val archive = configdir.resolve("toolchain.zip")
          val digest = _ai_archive(archive)
          val config = Files.writeString(configdir.resolve("init.yaml"),
            s"project:\n  aiBundle:\n    path: toolchain.zip\n    sha256: $digest\n")
          val invalid = Files.writeString(configdir.resolve("invalid.yaml"),
            "project:\n  aiBundle:\n    path: missing.zip\n    sha256: bad\n")
          val ordinary = work.resolve("ordinary")
          write_file(ordinary.resolve(".codex/config.toml"), "external configuration")

          When("initialization uses the config, a paired CLI override, no AI, and skip mode")
          val configured = work.resolve("configured")
          val overridden = work.resolve("override")
          _initialize_ai(configured, Vector("--config", config.toString, "--ai"))
          _initialize_ai(overridden, Vector("--config", invalid.toString) ++ _ai_options(archive, digest))
          _initialize_ai(ordinary, Vector("--config", invalid.toString, "--ai-bundle", "missing.zip"))
          val skipped = work.resolve("skipped")
          _initialize_ai(skipped, Vector("--config", invalid.toString, "--ai", "--no-project-files"))

          Then("bundle availability matters only for requested installation")
          Files.isExecutable(configured.resolve(_ai_wrapper)) shouldBe true
          Files.isExecutable(overridden.resolve(_ai_wrapper)) shouldBe true
          Files.exists(ordinary.resolve("build.sbt")) shouldBe true
          Files.readString(ordinary.resolve(".codex/config.toml")) shouldBe "external configuration"
          Files.exists(ordinary.resolve("AGENTS.md")) shouldBe false
          Files.exists(skipped) shouldBe false

          Vector(Vector("--ai"), Vector("--ai=true"), Vector("--ai", "true"), Vector("--ai", "--ai"),
            Vector("--ai", "--config", config.toString, "--ai-bundle", archive.toString),
            _ai_options(work.resolve("missing.zip"), digest), _ai_options(archive, "z" * 64),
            _ai_options(archive, "0" * 64)).foreach { options =>
            val absent = work.resolve("absent")
            intercept[Exception] { _initialize_ai(absent, options) }.getMessage should include ("AI bundle")
            Files.exists(absent) shouldBe false
          }
        }
      }

      "rejects incompatible manifests and unadmitted payloads before writing any scaffold files" in {
        Given("archives with incompatible identity, incorrect integrity, unsafe references, or invalid inventory")
        _with_model_work { work =>
          val badmode = _ai_assets.map { case (name, role, mode, content) =>
            (name, role, if (name == _ai_wrapper) "0644" else mode, content)
          }
          val badrefs = Vector("nonexistent.md", "%2e%2e/outside.md", "%2Foutside.md", "file:///outside.md")
            .map { target =>
              _ai_assets.map { case (name, role, mode, content) =>
                (name, role, mode, if (name == "AGENTS.md") s"[link]($target)\n" else content)
              }
            }
          val tampered = work.resolve("tampered.zip")
          val tampereddigest = _ai_archive(tampered, extras = Vector("project/rules/RULE.md" -> "different bytes"))
          val tamperedformal = work.resolve("tampered-formal.zip")
          val tamperedformaldigest = _ai_archive(tamperedformal,
            extras = Vector("project/rules/RULE.md" -> "different bytes"), workflowversion = "0.1.1")
          val incompatible = work.resolve("incompatible.zip")
          val incompatibledigest = _ai_archive(incompatible, version = "future-release")
          val wrongschema = work.resolve("wrong-schema.zip")
          val wrongschemadigest = _ai_archive(wrongschema, schema = "other-schema")
          val extraneous = work.resolve("extraneous.zip")
          val extraneousdigest = _ai_archive(extraneous, extras = Vector("project/unknown.txt" -> "extra"))
          val variants = Vector(badmode, _ai_assets.filterNot(_._1 == _ai_wrapper),
            _ai_assets :+ ((".codex/auth.json", "supporting-file", "0644", "credential fixture")),
            _ai_assets :+ (("rules/RULE.md", "textus-rule", "0644", "# Duplicate"))) ++ badrefs
          val archives = variants.zipWithIndex.map { case (assets, index) =>
            val archive = work.resolve(s"invalid-$index.zip")
            archive -> _ai_archive(archive, assets)
          } ++ Vector(tampered -> tampereddigest, tamperedformal -> tamperedformaldigest, incompatible -> incompatibledigest,
            wrongschema -> wrongschemadigest, extraneous -> extraneousdigest)

          When("each bundle is selected with its actual archive digest")
          val root = Files.createDirectory(work.resolve("project"))
          val retained = Files.writeString(root.resolve("build.sbt"), "authored build")
          archives.foreach { case (archive, digest) =>
            intercept[Exception] { _initialize_ai(root, _ai_options(archive, digest)) }.getMessage should include ("AI bundle")

            Then("the original build is untouched and neither a backup nor an AI file appears")
            Files.readString(retained) shouldBe "authored build"
            Files.exists(root.resolve("build.sbt.bak")) shouldBe false
            Files.exists(root.resolve("AGENTS.md")) shouldBe false
            _ai_digest(Files.readAllBytes(archive)) shouldBe digest
          }
        }
      }

      "rejects portable path escapes in pinned inventories" in {
        Given("generated traversal paths, absolute paths, Windows drive names, and ambiguous separators")
        val paths = Gen.choose(1, 1000).flatMap { number =>
          Gen.oneOf(s"../outside-$number", s"/outside-$number", s"C:/outside-$number",
            s"rules\\outside-$number.md", s"rules//outside-$number.md", s"rules/./outside-$number.md")
        }
        When("each path is placed in the manifest and ZIP")
        val property = Prop.forAll(paths) { name =>
          _with_model_work { work =>
            val root = work.resolve("destination")
            val archive = work.resolve("invalid.zip")
            val digest = _ai_archive(archive, _ai_assets :+ ((name, "supporting-file", "0644", "unexpected")))
            val failure = intercept[Exception] { _initialize_ai(root, _ai_options(archive, digest)) }
            failure.getMessage should include ("Unsafe project-relative asset path")
            Files.exists(root) shouldBe false
          }
          true
        }
        Then("every unsafe path is rejected before creating the project")
        Test.check(Test.Parameters.default.withMinSuccessfulTests(12), property).passed shouldBe true
      }

      "rejects symbolic links, aliases, authored collisions and differing existing AI assets" in {
        Given("an admitted bundle and independent destinations with protected files and links")
        _with_model_work { work =>
          val archive = work.resolve("toolchain.zip")
          val digest = _ai_archive(archive)
          val options = _ai_options(archive, digest)
          val external = Files.createDirectory(work.resolve("external"))
          val sentinel = Files.writeString(external.resolve("sentinel"), "keep")
          val directorylink = Files.createSymbolicLink(work.resolve("external-link"), external)
          val archivelink = Files.createSymbolicLink(work.resolve("archive-link.zip"), archive)
          val bundlehome = Files.createDirectory(work.resolve("bundle-home"))
          Files.copy(archive, bundlehome.resolve("toolchain.zip"))
          val homelink = Files.createSymbolicLink(work.resolve("bundle-home-link"), bundlehome)
          val root = work.resolve("absent")

          When("bundle sources or project destination paths traverse directory or file symlinks")
          Vector(_ai_options(archivelink, digest), _ai_options(homelink.resolve("toolchain.zip"), digest)).foreach { selector =>
            intercept[Exception] { _initialize_ai(root, selector) }
            Files.exists(root) shouldBe false
          }
          intercept[Exception] { _initialize_ai(directorylink.resolve("project"), options) }
          Files.exists(external.resolve("project")) shouldBe false
          val existing = Files.createDirectory(work.resolve("existing"))
          val link = Files.createSymbolicLink(existing.resolve(".agents"), external)
          intercept[Exception] { _initialize_ai(existing, options) }
          Files.delete(link)
          val dangling = Files.createSymbolicLink(existing.resolve("AGENTS.md"), external.resolve("missing"))
          intercept[Exception] { _initialize_ai(existing, options) }
          Files.delete(dangling)

          When("a bundle destination aliases an input or would replace an authored or external file")
          val authored = Files.writeString(work.resolve("AGENTS.md"), "authored instructions")
          intercept[Exception] { _initialize_ai(existing, options ++ Vector("--phase", authored.toString)) }
          val phase = Files.writeString(work.resolve("phase.md"), "shared")
          val alias = Files.createLink(existing.resolve("AGENTS.md"), phase)
          intercept[Exception] { _initialize_ai(existing, options ++ Vector("--phase", phase.toString)) }
          Files.delete(alias)
          val existingconfig = existing.resolve(".codex/config.toml")
          write_file(existingconfig, "external setup")
          Vector(Vector.empty[String], Vector("--overwrite-project-files")).foreach { policy =>
            intercept[Exception] { _initialize_ai(existing, options ++ policy) }
          }

          Then("none of the rejected installations writes scaffold files or changes the inputs")
          Files.readString(authored) shouldBe "authored instructions"
          Files.readString(sentinel) shouldBe "keep"
          Files.readString(phase) shouldBe "shared"
          Files.readString(existingconfig) shouldBe "external setup"
          Files.exists(existing.resolve("AGENTS.md")) shouldBe false
          Files.exists(existing.resolve("build.sbt")) shouldBe false
          Files.exists(existing.resolve("build.sbt.bak")) shouldBe false

          val modes = work.resolve("modes")
          _initialize_ai(modes, options)
          val wrapper = modes.resolve(_ai_wrapper)
          Files.setPosixFilePermissions(wrapper, PosixFilePermissions.fromString("rw-r--r--"))
          intercept[Exception] { _initialize_ai(modes, options :+ "--overwrite-project-files") }
          Files.isExecutable(wrapper) shouldBe false
        }
      }
    }

    "generate CAR project scaffolds" which {
      "car-sbt-project generates sbt project scaffold" in {
        Given("a modeler scaffold source or requested project layout")
        val base = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
        val input = base.resolve("src/test/resources/modeler/test.dox")
        val out = base.resolve("target/test-generated/car-sbt-project")
        delete_recursively(out)
        Files.createDirectories(out.getParent)

        When("Cozy generates the project scaffold")
        cozy.Cozy.main(Array("car-sbt-project", input.toString, "--save", out.toString.toString))

        val buildsbt = out.resolve("build.sbt")
        val projectyaml = out.resolve("project.yaml")
        val pluginssbt = out.resolve("project/plugins.sbt")
        val projectyamlbuild = out.resolve("project/ProjectYamlBuild.scala")
        val buildproperties = out.resolve("project/build.properties")
        val launcher = out.resolve("bin/launcher")
        val commonscript = out.resolve("scripts/cncf-common.sh")
        val updateclasspathscript = out.resolve("scripts/update-runtime-classpath.sh")
        val runserverscript = out.resolve("scripts/run-server.sh")
        val runserverdebugscript = out.resolve("scripts/run-server-debug.sh")
        val webappdescriptor = out.resolve("src/main/web-inf/web.yaml")
        val formdescriptor = out.resolve("src/main/web-inf/form.yaml")
        val sourcecomponentdescriptor = out.resolve("src/main/car/component-descriptor.json")
        val samplecml = out.resolve("src/main/cozy/sample.cml")
        Then("the generated project files satisfy the scaffold contract")
        withClue(s"build.sbt not found: $buildsbt") {
        Files.exists(buildsbt) shouldBe true
      }
        withClue(s"project.yaml not found: $projectyaml") {
        Files.exists(projectyaml) shouldBe true
      }
        withClue(s"ProjectYamlBuild.scala not found: $projectyamlbuild") {
        Files.exists(projectyamlbuild) shouldBe true
      }
        withClue(s"plugins.sbt not found: $pluginssbt") {
        Files.exists(pluginssbt) shouldBe true
      }
        withClue(s"build.properties not found: $buildproperties") {
        Files.exists(buildproperties) shouldBe true
      }
        withClue(s"launcher not found: $launcher") {
        Files.exists(launcher) shouldBe true
      }
        withClue(s"common script not found: $commonscript") {
        Files.exists(commonscript) shouldBe true
      }
        withClue(s"update script not found: $updateclasspathscript") {
        Files.exists(updateclasspathscript) shouldBe true
      }
        withClue(s"server script not found: $runserverscript") {
        Files.exists(runserverscript) shouldBe true
      }
        withClue(s"debug server script not found: $runserverdebugscript") {
        Files.exists(runserverdebugscript) shouldBe true
      }
        withClue(s"web app descriptor not found: $webappdescriptor") {
        Files.exists(webappdescriptor) shouldBe true
      }
        withClue(s"form descriptor not found: $formdescriptor") {
        Files.exists(formdescriptor) shouldBe true
      }
        withClue(s"source component descriptor must be packaging-derived: $sourcecomponentdescriptor") {
        Files.exists(sourcecomponentdescriptor) shouldBe false
      }
        withClue(s"sample model not found: $samplecml") {
        Files.exists(samplecml) shouldBe true
      }
        withClue(s"launcher must be executable: $launcher") {
        Files.isExecutable(launcher) shouldBe true
      }
        withClue(s"update script must be executable: $updateclasspathscript") {
        Files.isExecutable(updateclasspathscript) shouldBe true
      }
        withClue(s"server script must be executable: $runserverscript") {
        Files.isExecutable(runserverscript) shouldBe true
      }
        withClue(s"debug server script must be executable: $runserverdebugscript") {
        Files.isExecutable(runserverdebugscript) shouldBe true
      }
        val buildsbtcontent = Files.readString(buildsbt)
        val projectyamlcontent = Files.readString(projectyaml)
        val projectyamlbuildcontent = Files.readString(projectyamlbuild)
        val pluginssbtcontent = Files.readString(pluginssbt)
        val updateclasspathcontent = Files.readString(updateclasspathscript)
        val runservercontent = Files.readString(runserverscript)
        val runserverdebugcontent = Files.readString(runserverdebugscript)
        val formdescriptorcontent = Files.readString(formdescriptor)
        buildsbtcontent should include ("enablePlugins(org.goldenport.cozy.CozyPlugin)")
        buildsbtcontent should not include ("lazy val packageCar = taskKey[File]")
        buildsbtcontent should not include ("""target.value / "car" / s"${name.value}-${version.value}.car"""")
        buildsbtcontent should not include ("""val cncfVersion = """)
        buildsbtcontent should not include ("configuredVersion")
        buildsbtcontent should not include ("CNCF_SAMPLES_ROOT")
        buildsbtcontent should include ("libraryDependencies ++= ProjectYamlBuild.dependencies")
        buildsbtcontent should include ("projectIdentityEvidence := ProjectYamlBuild.admitted")
        buildsbtcontent should include ("cozyCarName := ProjectYamlBuild.carBaseName(projectIdentityEvidence.value")
        buildsbtcontent should include ("cozyManifestMetadata ++= ProjectYamlBuild.manifestMetadata(projectIdentityEvidence.value")
        buildsbtcontent should include ("ProjectYamlBuild.organization(projectIdentityEvidence.value")
        buildsbtcontent should include ("ProjectYamlBuild.version(projectIdentityEvidence.value")
        buildsbtcontent should include ("build.scalaVersion")
        buildsbtcontent should include ("resolvers += Resolver.defaultLocal")
        buildsbtcontent should not include ("useCoursier := false")
        buildsbtcontent should not include ("Resolver.mavenLocal")
        buildsbtcontent should not include ("Local Ivy")
        pluginssbtcontent should include ("resolvers += Resolver.defaultLocal")
        pluginssbtcontent should not include ("Resolver.mavenLocal")
        buildsbtcontent should not include ("cozyPublishCar.value")
        buildsbtcontent should not include ("cozyPublishLocalCar.value")
        buildsbtcontent should not include ("cozyDelegateCommand :=")
        buildsbtcontent should not include ("--runtime")
        buildsbtcontent should not include ("""ProjectYamlBuild.requiredValue(cozyProjectMetadata.value, "build.cozyVersion")""")
        buildsbtcontent should not include ("junit-interface")
        buildsbtcontent should not include ("cats-core")
        buildsbtcontent should not include ("kittens")
        buildsbtcontent should not include ("spire")
        buildsbtcontent should not include ("circe-core")
        buildsbtcontent should not include ("cats-testkit")
        buildsbtcontent should not include ("discipline-core")
        buildsbtcontent should not include ("simplemodeling-model")
        buildsbtcontent should not include ("cncf-collaborator-api")
        buildsbtcontent should not include ("dependencyOverrides")
        buildsbtcontent should not include ("simpleModelingModelVersion")
        buildsbtcontent should not include ("cncfCollaboratorApiVersion")
        buildsbtcontent should not include ("object BuildVersion")
        buildsbtcontent should not include ("lazy val cozyBundleFactoryClassName = settingKey[Option[String]]")
        buildsbtcontent should not include ("""Some("domain.impl.ComponentFactory")""")
        buildsbtcontent should not include ("org.goldenport.cncf.component.Component$BundleFactory")
        projectyamlcontent should include (
          s"""scalaVersion: "${org.simplemodeling.cozy.BuildInfo.scaffoldScalaVersion}"""
        )
        projectyamlcontent should include ("org.goldenport::goldenport-cncf:")
        projectyamlcontent should not include ("cozyVersion:")
        _check_test_dependencies(projectyaml)
        projectyamlcontent should include ("manifest_metadata:")
        projectyamlcontent should include ("abi:")
        projectyamlcontent should include ("dependencies: []")
        projectyamlcontent should include ("minimum:")
        projectyamlcontent should include ("tested:")
        projectyamlcontent should not include ("componentStyle")
        projectyamlcontent should not include ("componentCapabilities")
        projectyamlbuildcontent should include ("object ProjectYamlBuild")
        projectyamlbuildcontent should include ("CozyProjectIdentityContract.requireAdmitted")
        projectyamlbuildcontent should include ("evidence.organization.getOrElse(requiredValue(config, \"project.organization\"))")
        projectyamlbuildcontent should include ("evidence.moduleName.getOrElse(requiredValue(config, \"project.name\"))")
        projectyamlbuildcontent should include ("build.dependencies.$scope")
        updateclasspathcontent should include ("exec sbt --batch cozyPrepareRuntime")
        val commonscriptcontent = Files.readString(commonscript)
        commonscriptcontent should include ("CNCF_VERSION_FILE")
        commonscriptcontent should include ("versions/cncf-version.conf")
        runservercontent should include ("$CNCF_LAUNCHER")
        runservercontent should not include ("sbt --batch")
        runserverdebugcontent should include ("-J-agentlib:jdwp")
        runserverdebugcontent should include ("runMain $CNCF_MAIN_CLASS")
        formdescriptorcontent should include ("sample.notice.post-notice")
        formdescriptorcontent should include ("successRedirect: /web/${component}/admin/entities/notice/${result.id}")
        formdescriptorcontent should include ("type: textarea")
        Files.exists(out.resolve("src/main/scala/domain/impl/ComponentFactory.scala")) shouldBe true
        pluginssbtcontent should include ("""addSbtPlugin("org.goldenport" % "sbt-cozy"""")
        pluginssbtcontent should include (""""SimpleModeling.org" at "https://www.simplemodeling.org/repository/maven"""")
        pluginssbtcontent should include ("SBT_COZY_VERSION")
        pluginssbtcontent should include (org.simplemodeling.cozy.BuildInfo.sbtCozyVersion)
        pluginssbtcontent should include ("""addSbtPlugin("org.goldenport" % "sbt-cozy" % sbtCozyVersion)""")
      }

      "car-sbt-project preserves differing project files by writing bak files" in {
        Given("a modeler scaffold source or requested project layout")
        val base = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
        val out = base.resolve("target/test-generated/car-sbt-project-bak")
        delete_recursively(out)
        Files.createDirectories(out.resolve("src/main/scala/domain/impl"))
        val buildsbt = out.resolve("build.sbt")
        val factory = out.resolve("src/main/scala/domain/impl/ComponentFactory.scala")
        Files.writeString(buildsbt, "custom build", StandardCharsets.UTF_8)
        Files.writeString(factory, "custom factory", StandardCharsets.UTF_8)

        When("Cozy generates the project scaffold")
        cozy.Cozy.main(Array("car-sbt-project", "--save", out.toString.toString))

        Then("the generated project files satisfy the scaffold contract")
        Files.readString(buildsbt) shouldBe "custom build"
        Files.readString(factory) shouldBe "custom factory"
        Files.readString(out.resolve("build.sbt.bak")) should include ("enablePlugins(org.goldenport.cozy.CozyPlugin)")
        Files.readString(Paths.get(factory.toString + ".bak")) should include ("final class ComponentFactory extends Component.BundleFactory")
      }

      "car-sbt-project can skip project and src scaffold files" in {
        Given("a modeler scaffold source or requested project layout")
        val base = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
        val out = base.resolve("target/test-generated/car-sbt-project-skip")
        delete_recursively(out)
        Files.createDirectories(out.getParent)

        When("Cozy generates the project scaffold")
        cozy.Cozy.main(Array("car-sbt-project", "--save", out.toString.toString, "--no-project-files"))

        Then("the generated project files satisfy the scaffold contract")
        Files.exists(out.resolve("build.sbt")) shouldBe false
        Files.exists(out.resolve("project/build.properties")) shouldBe false
        Files.exists(out.resolve("src/main/cozy/sample.cml")) shouldBe false
        Files.exists(out.resolve("src/main/car/component-descriptor.json")) shouldBe false
        Files.exists(out.resolve("src/main/web-inf/form.yaml")) shouldBe false
        Files.exists(out.resolve("src/main/scala/domain/impl/ComponentFactory.scala")) shouldBe false
      }

      "car-sbt-project can overwrite project and src scaffold files" in {
        Given("a modeler scaffold source or requested project layout")
        val base = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
        val out = base.resolve("target/test-generated/car-sbt-project-overwrite")
        delete_recursively(out)
        Files.createDirectories(out.resolve("src/main/scala/domain/impl"))
        val buildsbt = out.resolve("build.sbt")
        val factory = out.resolve("src/main/scala/domain/impl/ComponentFactory.scala")
        Files.writeString(buildsbt, "custom build", StandardCharsets.UTF_8)
        Files.writeString(factory, "custom factory", StandardCharsets.UTF_8)

        When("Cozy generates the project scaffold")
        cozy.Cozy.main(Array("car-sbt-project", "--save", out.toString.toString, "--overwrite-project-files"))

        Then("the generated project files satisfy the scaffold contract")
        Files.readString(buildsbt) should include ("enablePlugins(org.goldenport.cozy.CozyPlugin)")
        Files.readString(factory) should include ("final class ComponentFactory extends Component.BundleFactory")
        Files.exists(out.resolve("build.sbt.bak")) shouldBe false
        Files.exists(Paths.get(factory.toString + ".bak")) shouldBe false
      }

      "car-sbt-project generates CAR+SAR application scaffold when style is car-sar" in {
        Given("a modeler scaffold source or requested project layout")
        val base = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
        val input = base.resolve("src/test/resources/modeler/test.dox")
        val out = base.resolve("target/test-generated/car-sar-sbt-project")
        delete_recursively(out)
        Files.createDirectories(out.getParent)

        When("Cozy generates the project scaffold")
        cozy.Cozy.main(Array(
          "car-sbt-project",
          input.toString,
          "--save",
          out.toString,
          "--style",
          "car-sar",
          "--version",
          "0.4.2-SNAPSHOT"
        ))

        val rootbuild = out.resolve("build.sbt")
        val pluginssbt = out.resolve("project/plugins.sbt")
        val componentmodel = out.resolve("component/src/main/cozy/car-sar-sbt-project.cml")
        val componentweb = out.resolve("component/src/main/web-inf/form.yaml")
        val sourcecomponentdescriptor = out.resolve("component/src/main/car/component-descriptor.json")
        val subsystemdescriptor = out.resolve("subsystem/subsystem-descriptor.yaml")
        val repositorydreadme = out.resolve("repository.d/README.md")
        val subsystemscriptsreadme = out.resolve("subsystem/scripts/README.md")
        val generatedout = out.resolve("component-generated")

        Then("the generated project files satisfy the scaffold contract")
        withClue(s"root build.sbt not found: $rootbuild") {
        Files.exists(rootbuild) shouldBe true
      }
        withClue(s"plugins.sbt not found: $pluginssbt") {
        Files.exists(pluginssbt) shouldBe true
      }
        withClue(s"component model not found: $componentmodel") {
        Files.exists(componentmodel) shouldBe true
      }
        withClue(s"component web descriptor not found: $componentweb") {
        Files.exists(componentweb) shouldBe true
      }
        withClue(s"source component descriptor must be packaging-derived: $sourcecomponentdescriptor") {
        Files.exists(sourcecomponentdescriptor) shouldBe false
      }
        withClue(s"subsystem descriptor not found: $subsystemdescriptor") {
        Files.exists(subsystemdescriptor) shouldBe true
      }
        withClue(s"repository.d README not found: $repositorydreadme") {
        Files.exists(repositorydreadme) shouldBe true
      }
        withClue(s"subsystem scripts README not found: $subsystemscriptsreadme") {
        Files.exists(subsystemscriptsreadme) shouldBe true
      }
        withClue(s"component/build.sbt must not exist under CAR+SAR scaffold") {
        Files.exists(out.resolve("component/build.sbt")) shouldBe false
      }
        withClue(s"subsystem/build.sbt must not exist under CAR+SAR scaffold") {
        Files.exists(out.resolve("subsystem/build.sbt")) shouldBe false
      }

        val rootbuildcontent = Files.readString(rootbuild)
        val subsystemdescriptorcontent = Files.readString(subsystemdescriptor)
        _check_test_dependencies(out.resolve("component/project.yaml"))
        rootbuildcontent should include ("lazy val component = project")
        rootbuildcontent should include ("lazy val subsystem = project")
        rootbuildcontent should not include ("lazy val cozyBundleFactoryClassName = settingKey[Option[String]]")
        rootbuildcontent should include ("libraryDependencies ++= ProjectYamlBuild.dependencies(componentMetadata)")
        rootbuildcontent should include ("componentIdentityEvidence := ProjectYamlBuild.admitted")
        rootbuildcontent should include ("cozyCarName := ProjectYamlBuild.carBaseName(componentIdentityEvidence.value")
        rootbuildcontent should include ("cozyManifestMetadata ++= ProjectYamlBuild.manifestMetadata(componentIdentityEvidence.value")
        rootbuildcontent should include ("build.scalaVersion")
        rootbuildcontent should include ("resolvers += Resolver.defaultLocal")
        rootbuildcontent should not include ("useCoursier := false")
        rootbuildcontent should not include ("Resolver.mavenLocal")
        rootbuildcontent should not include ("Local Ivy")
        rootbuildcontent should include ("(component / publish).value")
        rootbuildcontent should include ("(subsystem / publish).value")
        rootbuildcontent should include ("(component / publishLocal).value")
        rootbuildcontent should include ("(subsystem / publishLocal).value")
        rootbuildcontent should include ("val componentpublication =")
        rootbuildcontent should include ("val subsystempublication =")
        rootbuildcontent should not include ("cozyPublishCar.value")
        rootbuildcontent should not include ("cozyPublishSar.value")
        rootbuildcontent should not include ("cozyPublishLocalCar.value")
        rootbuildcontent should not include ("cozyPublishLocalSar.value")
        rootbuildcontent should not include ("simplemodeling-model")
        rootbuildcontent should not include ("cncf-collaborator-api")
        rootbuildcontent should not include ("dependencyOverrides")
        rootbuildcontent should not include ("simpleModelingModelVersion")
        rootbuildcontent should not include ("cncfCollaboratorApiVersion")
        rootbuildcontent should not include ("org.goldenport.cncf.component.Component$BundleFactory")
        rootbuildcontent should include ("cozyGenerateApp")
        rootbuildcontent should include ("ProjectYamlBuild.moduleName(componentIdentityEvidence.value")
        subsystemdescriptorcontent should include ("subsystem: car-sar-sbt-project")
        subsystemdescriptorcontent should include (
          """version: 0.4.2-SNAPSHOT
            |components:
            |  - name: car-sar-sbt-project
            |    version: 0.4.2-SNAPSHOT""".stripMargin
        )
        subsystemdescriptorcontent should include ("name: textus-user-account")
        subsystemdescriptorcontent should include (
          s"version: ${org.simplemodeling.cozy.BuildInfo.scaffoldTextusUserAccountVersion}"
        )
        Files.readString(repositorydreadme) should include ("repository.d/textus-user-account.car")

        cozy.Cozy.main(Array("modeler-scala", componentmodel.toString, "--save", generatedout.toString.toString))
        val generatedscala = Files.find(generatedout, 32, (p, attr) => attr.isRegularFile && p.toString.endsWith(".scala"))
        try {
        withClue(s"generated component model did not produce Scala sources: $componentmodel") {
          generatedscala.findAny().isPresent shouldBe true
        }
      } finally {
        generatedscala.close()
      }
      }

      "car-sbt-project generates sample model scaffold when model file is omitted" in {
        Given("a modeler scaffold source or requested project layout")
        val base = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
        val out = base.resolve("target/test-generated/car-sbt-project-scaffold")
        delete_recursively(out)
        Files.createDirectories(out.getParent)

        When("Cozy generates the project scaffold")
        cozy.Cozy.main(Array("car-sbt-project", "--save", out.toString.toString))

        val buildsbt = out.resolve("build.sbt")
        val projectyaml = out.resolve("project.yaml")
        val pluginssbt = out.resolve("project/plugins.sbt")
        val samplecml = out.resolve("src/main/cozy/sample.cml")
        val webdescriptor = out.resolve("src/main/web-inf/form.yaml")
        val sourcecomponentdescriptor = out.resolve("src/main/car/component-descriptor.json")
        Then("the generated project files satisfy the scaffold contract")
        withClue(s"build.sbt not found: $buildsbt") {
        Files.exists(buildsbt) shouldBe true
      }
        withClue(s"project.yaml not found: $projectyaml") {
        Files.exists(projectyaml) shouldBe true
      }
        withClue(s"plugins.sbt not found: $pluginssbt") {
        Files.exists(pluginssbt) shouldBe true
      }
        withClue(s"sample model not found: $samplecml") {
        Files.exists(samplecml) shouldBe true
        }
        val modelcontent = Files.readString(samplecml)
        modelcontent should include ("# VALUE")
        modelcontent should include ("#### postNotice")
        modelcontent should include ("#### searchNotices")
        modelcontent should include ("##### INPUT\n\n###### TYPE\nPostNotice")
        modelcontent should include ("##### INPUT\n\n###### TYPE\nSearchNotices")
        modelcontent should include ("###### TYPE\nPostNoticeResult")
        modelcontent should include ("###### TYPE\nSearchNoticesResult")
        modelcontent should include ("## PostNoticeResult")
        modelcontent should include ("## SearchNoticesResult")
        modelcontent should include ("| text   | NoticeSearchText | ?")
        modelcontent should include ("## NoticeSearchText")
        modelcontent should include ("## PostNotice\n\n- input-kind :: COMMAND")
        modelcontent should include ("## SearchNotices\n\n- input-kind :: QUERY")
        modelcontent should not include ("# COMMAND")
        modelcontent should not include ("# QUERY")
        withClue(s"web descriptor not found: $webdescriptor") {
        Files.exists(webdescriptor) shouldBe true
      }
        withClue(s"source component descriptor must be packaging-derived: $sourcecomponentdescriptor") {
        Files.exists(sourcecomponentdescriptor) shouldBe false
      }
      }

      "car-sbt-project accepts component scaffold metadata parameters" in {
        Given("a modeler scaffold source or requested project layout")
        val base = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
        val out = base.resolve("target/test-generated/car-sbt-project-scaffold-parameters")
        delete_recursively(out)
        Files.createDirectories(out.getParent)

        When("Cozy generates the project scaffold")
        cozy.Cozy.main(Array(
        "car-sbt-project",
        "--save", out.toString.toString,
        "--component", "UserNotification",
        "--package", "org.simplemodeling.textus.usernotification",
        "--organization", "org.textus",
        "--name", "textus-user-notification",
        "--version", "0.1.0-SNAPSHOT",
        "--bounded-context", "user-notification",
        "--domain", "notification",
        "--gitignore",
        "--readme",
        "--tests"
        ))

        val buildsbt = out.resolve("build.sbt")
        val projectyaml = out.resolve("project.yaml")
        val model = out.resolve("src/main/cozy/textus-user-notification.cml")
        val factory = out.resolve("src/main/scala/org/simplemodeling/textus/usernotification/impl/ComponentFactory.scala")
        val readme = out.resolve("README.md")
        val gitignore = out.resolve(".gitignore")
        val spec = out.resolve("src/test/scala/org/simplemodeling/textus/usernotification/ComponentFactorySpec.scala")
        val webdescriptor = out.resolve("src/main/web-inf/form.yaml")
        val sourcecomponentdescriptor = out.resolve("src/main/car/component-descriptor.json")

        Then("the generated project files satisfy the scaffold contract")
        withClue(s"build.sbt not found: $buildsbt") {
        Files.exists(buildsbt) shouldBe true
      }
        withClue(s"project.yaml not found: $projectyaml") {
        Files.exists(projectyaml) shouldBe true
      }
        withClue(s"model not found: $model") {
        Files.exists(model) shouldBe true
      }
        withClue(s"factory not found: $factory") {
        Files.exists(factory) shouldBe true
      }
        withClue(s"README not found: $readme") {
        Files.exists(readme) shouldBe true
      }
        withClue(s".gitignore not found: $gitignore") {
        Files.exists(gitignore) shouldBe true
      }
        withClue(s"ComponentFactorySpec not found: $spec") {
        Files.exists(spec) shouldBe true
      }
        withClue(s"source component descriptor must be packaging-derived: $sourcecomponentdescriptor") {
        Files.exists(sourcecomponentdescriptor) shouldBe false
      }

        val buildsbtcontent = Files.readString(buildsbt)
        val projectyamlcontent = Files.readString(projectyaml)
        val modelcontent = Files.readString(model)
        val factorycontent = Files.readString(factory)
        val webcontent = Files.readString(webdescriptor)
        buildsbtcontent should include ("ProjectYamlBuild.requiredValue")
        buildsbtcontent should include ("libraryDependencies ++= ProjectYamlBuild.dependencies")
        buildsbtcontent should not include ("""organization := "org.textus"""")
        buildsbtcontent should not include ("""name := "textus-user-notification"""")
        buildsbtcontent should not include ("""version := "0.1.0-SNAPSHOT"""")
        buildsbtcontent should not include ("object BuildVersion")
        buildsbtcontent should not include ("""Some("org.simplemodeling.textus.usernotification.impl.ComponentFactory")""")
        projectyamlcontent should include ("""organization: "org.textus"""")
        projectyamlcontent should include ("""name: "textus-user-notification"""")
        projectyamlcontent should include ("""version: "0.1.0-SNAPSHOT"""")
        projectyamlcontent should include ("""boundedContext: "user-notification"""")
        projectyamlcontent should include ("""domain: "notification"""")
        modelcontent should include ("## UserNotification")
        modelcontent should include ("org.simplemodeling.textus.usernotification")
        factorycontent should include ("package org.simplemodeling.textus.usernotification.impl")
        factorycontent should include ("import org.simplemodeling.textus.usernotification.UserNotificationComponent")
        webcontent should include ("textus-user-notification.notice.post-notice")
        Files.readString(gitignore) should include ("target/")
        Files.readString(readme) should include ("textus-user-notification")
        val speccontent = Files.readString(spec)
        speccontent should include ("new impl.ComponentFactory()")
        speccontent should include ("extends AnyWordSpec")
        speccontent should include ("with GivenWhenThen")
        speccontent should include ("primary should not be null")
        speccontent should not include ("assert(")
      }

    }

    "initialize components and applications" which {
      "init component creates a configured CAR project from config" in {
        Given("a modeler scaffold source or requested project layout")
        val base = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
        val out = base.resolve("target/test-generated/init-component-config")
        delete_recursively(out)
        Files.createDirectories(out.getParent)
        val config = base.resolve("target/test-generated/init-component-config.yaml")
        Files.writeString(
        config,
        """project:
          |  name: textus-knowledge-editor
          |  organization: org.goldenport
          |  component:
          |    name: textus-knowledge-editor
          |    displayName: Textus Knowledge Editor
          |    version: 0.1.0-SNAPSHOT
          |    kind: car
          |  scaffold:
          |    readme: true
          |    tests: true
          |cml:
          |  package: org.goldenport.textus.knowledge.editor
          |  component:
          |    name: TextusKnowledgeEditor
          |""".stripMargin,
        StandardCharsets.UTF_8
        )

        When("Cozy generates the project scaffold")
        cozy.Cozy.main(Array("init", "component", "--save", out.toString.toString, "--config", config.toString.toString))

        val buildsbt = out.resolve("build.sbt")
        val projectyaml = out.resolve("project.yaml")
        val projectyamlbuild = out.resolve("project/ProjectYamlBuild.scala")
        val model = out.resolve("src/main/cozy/textus-knowledge-editor.cml")
        val factory = out.resolve("src/main/scala/org/goldenport/textus/knowledge/editor/impl/ComponentFactory.scala")
        val spec = out.resolve("src/test/scala/org/goldenport/textus/knowledge/editor/ComponentFactorySpec.scala")
        val readme = out.resolve("README.md")
        val sourcecomponentdescriptor = out.resolve("src/main/car/component-descriptor.json")

        Then("the generated project files satisfy the scaffold contract")
        withClue(s"build.sbt not found: $buildsbt") {
        Files.exists(buildsbt) shouldBe true
      }
        withClue(s"project.yaml not found: $projectyaml") {
        Files.exists(projectyaml) shouldBe true
      }
        withClue(s"ProjectYamlBuild.scala not found: $projectyamlbuild") {
        Files.exists(projectyamlbuild) shouldBe true
      }
        withClue(s"model not found: $model") {
        Files.exists(model) shouldBe true
      }
        withClue(s"factory not found: $factory") {
        Files.exists(factory) shouldBe true
      }
        withClue(s"spec not found: $spec") {
        Files.exists(spec) shouldBe true
      }
        withClue(s"README not found: $readme") {
        Files.exists(readme) shouldBe true
      }
        withClue(s"source component descriptor must be packaging-derived: $sourcecomponentdescriptor") {
        Files.exists(sourcecomponentdescriptor) shouldBe false
      }

        val buildsbtcontent = Files.readString(buildsbt)
        val projectyamlcontent = Files.readString(projectyaml)
        val modelcontent = Files.readString(model)
        buildsbtcontent should include ("ProjectYamlBuild.requiredValue")
        buildsbtcontent should include ("libraryDependencies ++= ProjectYamlBuild.dependencies")
        buildsbtcontent should not include ("""organization := "org.goldenport"""")
        buildsbtcontent should not include ("""name := "textus-knowledge-editor"""")
        buildsbtcontent should not include ("""version := "0.1.0-SNAPSHOT"""")
        buildsbtcontent should not include ("cozyPublishCar.value")
        buildsbtcontent should not include ("cozyPublishLocalCar.value")
        buildsbtcontent should not include ("dependencyOverrides")
        projectyamlcontent should include ("""name: "textus-knowledge-editor"""")
        projectyamlcontent should include ("""title: "Textus Knowledge Editor"""")
        projectyamlcontent should include ("""scalaPackage: "org.goldenport.textus.knowledge.editor"""")
        projectyamlcontent should include (
          s"""scalaVersion: "${org.simplemodeling.cozy.BuildInfo.scaffoldScalaVersion}"""
        )
        projectyamlcontent should include ("org.goldenport::goldenport-cncf:")
        projectyamlcontent should not include ("cozyVersion:")
        _check_test_dependencies(projectyaml)
        projectyamlcontent should include ("manifest_metadata:")
        projectyamlcontent should include ("""minimum: """)
        projectyamlcontent should include ("""modules:""")
        modelcontent should include ("## TextusKnowledgeEditor")
        modelcontent should include ("org.goldenport.textus.knowledge.editor")
      }

      "init component CLI options override config values" in {
        Given("a modeler scaffold source or requested project layout")
        val base = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
        val out = base.resolve("target/test-generated/init-component-override")
        delete_recursively(out)
        Files.createDirectories(out.getParent)
        val config = base.resolve("target/test-generated/init-component-override.yaml")
        Files.writeString(
        config,
        """project:
          |  name: wrong-name
          |  organization: org.wrong
          |  scalaPackage: org.wrong
          |  component:
          |    name: wrong-component
          |    displayName: Wrong Name
          |    version: 0.0.1
          |    kind: car
          |""".stripMargin,
        StandardCharsets.UTF_8
        )

        When("Cozy generates the project scaffold")
        cozy.Cozy.main(Array(
        "init",
        "component",
        "--save", out.toString.toString,
        "--config", config.toString.toString,
        "--name", "override-artifact",
        "--component-name", "OverrideComponent",
        "--display-name", "Override Component",
        "--organization", "org.override",
        "--package", "org.override.component",
        "--version", "0.2.0-SNAPSHOT"
        ))

        val buildsbtcontent = Files.readString(out.resolve("build.sbt"))
        val projectyamlcontent = Files.readString(out.resolve("project.yaml"))
        val modelcontent = Files.readString(out.resolve("src/main/cozy/override-artifact.cml"))
        Then("the generated project files satisfy the scaffold contract")
        buildsbtcontent should include ("ProjectYamlBuild.requiredValue")
        buildsbtcontent should not include ("""organization := "org.override"""")
        buildsbtcontent should not include ("""name := "override-artifact"""")
        buildsbtcontent should not include ("""version := "0.2.0-SNAPSHOT"""")
        projectyamlcontent should include ("""organization: "org.override"""")
        projectyamlcontent should include ("""name: "override-artifact"""")
        projectyamlcontent should include ("""version: "0.2.0-SNAPSHOT"""")
        projectyamlcontent should include ("""title: "Override Component"""")
        projectyamlcontent should include ("""scalaPackage: "org.override.component"""")
        modelcontent should include ("## OverrideComponent")
        modelcontent should include ("org.override.component")
      }

      "init component accepts service entity and operation scaffold parameters" in {
        Given("a modeler scaffold source or requested project layout")
        val base = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
        val out = base.resolve("target/test-generated/init-component-surface-parameters")
        delete_recursively(out)
        Files.createDirectories(out.getParent)

        When("Cozy generates the project scaffold")
        cozy.Cozy.main(Array(
        "init",
        "component",
        "--save", out.toString.toString,
        "--name", "textus-art-scene",
        "--component-name", "ArtScene",
        "--service-name", "ExhibitionCandidate",
        "--entity", "Exhibition",
        "--command-operation", "RegisterFacility",
        "--query-operation", "ListCandidates",
        "--display-name", "Textus Art Scene",
        "--organization", "org.textus",
        "--package", "org.simplemodeling.textus.artscene",
        "--version", "0.1.0-SNAPSHOT",
        "--mcp-ready-service"
        ))

        val modelcontent = Files.readString(out.resolve("src/main/cozy/textus-art-scene.cml"))
        val factorycontent = Files.readString(out.resolve("src/main/scala/org/simplemodeling/textus/artscene/impl/ComponentFactory.scala"))
        val webcontent = Files.readString(out.resolve("src/main/web-inf/form.yaml"))
        val generated = out.resolve("target/scaffold-model")
        val generationoutput = run_modeler_scala(out.resolve("src/main/cozy/textus-art-scene.cml"), generated)
        withClue(generationoutput) {
          generationoutput should not include "is not defined"
          Files.exists(generated) shouldBe true
        }
        val componentpath = Paths.get("src_managed/main/scala/org/simplemodeling/textus/artscene/ArtSceneComponent.scala")
        val paths = Files.walk(generated)
        val components = try paths.iterator().asScala.filter(path =>
          Files.isRegularFile(path) && path.endsWith(componentpath)
        ).toVector
        finally paths.close()
        components should have size 1
        val componentcontent = Files.readString(components.head)
        Then("the generated project files satisfy the scaffold contract")
        modelcontent should include ("## ArtScene")
        modelcontent should include ("## ExhibitionCandidate")
        modelcontent should include ("## Exhibition")
        modelcontent should include ("| name        | name     | 1")
        modelcontent should include ("#### registerFacility")
        modelcontent should include ("#### listCandidates")
        modelcontent should include ("##### INPUT\n\n###### TYPE\nRegisterFacility")
        modelcontent should include ("##### INPUT\n\n###### TYPE\nListCandidates")
        modelcontent should include ("## RegisterFacility\n\n- input-kind :: COMMAND")
        modelcontent should include ("## ListCandidates\n\n- input-kind :: QUERY")
        modelcontent should not include ("# COMMAND")
        modelcontent should not include ("# QUERY")
        modelcontent should not include ("- input ::")
        modelcontent should not include ("- output ::")
        modelcontent should include ("## RegisterFacilityResult")
        modelcontent should include ("## ListCandidatesResult")
        modelcontent should include ("| text   | ExhibitionSearchText | ?")
        modelcontent should include ("## ExhibitionSearchText")
        componentcontent should include ("""inputType = "RegisterFacility"""")
        componentcontent should include ("""inputValueKind = "COMMAND_VALUE"""")
        componentcontent should include ("""inputType = "ListCandidates"""")
        componentcontent should include ("""inputValueKind = "QUERY_VALUE"""")
        componentcontent should include ("""outputType = "RegisterFacilityResult"""")
        componentcontent should include ("""outputType = "ListCandidatesResult"""")
        factorycontent should include ("override val ExhibitionCandidate: ArtSceneComponent.ExhibitionCandidateServiceFactory")
        factorycontent should include ("override def mcpReadyServices: Set[String]")
        factorycontent should include ("Set(\"ExhibitionCandidate\")")
        factorycontent should include ("final class DefaultExhibitionCandidateServiceFactory")
        factorycontent should include ("override def createRegisterFacilityActionCall")
        factorycontent should include ("override def createListCandidatesActionCall")
        webcontent should include ("textus-art-scene.exhibition-candidate.register-facility")
        webcontent should include ("textus-art-scene.exhibition-candidate.list-candidates")
        webcontent should include ("entity.exhibition")
      }

      "init component reads service entity and operation scaffold parameters from config" in {
        Given("a modeler scaffold source or requested project layout")
        val base = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
        val out = base.resolve("target/test-generated/init-component-surface-config")
        delete_recursively(out)
        Files.createDirectories(out.getParent)
        val config = base.resolve("target/test-generated/init-component-surface-config.yaml")
        Files.writeString(
        config,
        """project:
          |  name: textus-art-scene
          |  organization: org.textus
          |  component:
          |    displayName: Textus Art Scene
          |    version: 0.1.0-SNAPSHOT
          |    kind: car
          |cml:
          |  package: org.simplemodeling.textus.artscene
          |  component:
          |    name: ArtScene
          |  service:
          |    name: ExhibitionCandidate
          |  entity:
          |    name: Exhibition
          |  operation:
          |    command: RegisterFacility
          |    query: ListCandidates
          |""".stripMargin,
        StandardCharsets.UTF_8
        )

        When("Cozy generates the project scaffold")
        cozy.Cozy.main(Array("init", "component", "--save", out.toString.toString, "--config", config.toString.toString))

        val modelcontent = Files.readString(out.resolve("src/main/cozy/textus-art-scene.cml"))
        Then("the generated project files satisfy the scaffold contract")
        modelcontent should include ("## ArtScene")
        modelcontent should include ("## ExhibitionCandidate")
        modelcontent should include ("## Exhibition")
        modelcontent should include ("| name        | name     | 1")
        modelcontent should include ("#### registerFacility")
        modelcontent should include ("#### listCandidates")
        modelcontent should include ("##### INPUT\n\n###### TYPE\nRegisterFacility")
        modelcontent should include ("##### INPUT\n\n###### TYPE\nListCandidates")
        modelcontent should include ("###### TYPE\nRegisterFacilityResult")
        modelcontent should include ("###### TYPE\nListCandidatesResult")
        modelcontent should include ("## RegisterFacilityResult")
        modelcontent should include ("## ListCandidatesResult")
      }

      "init component can create a CAR plus SAR application layout" in {
        Given("a modeler scaffold source or requested project layout")
        val base = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
        val out = base.resolve("target/test-generated/init-component-car-sar")
        delete_recursively(out)
        Files.createDirectories(out.getParent)

        When("Cozy generates the project scaffold")
        cozy.Cozy.main(Array(
        "init",
        "component",
        "--save", out.toString.toString,
        "--kind", "car-sar",
        "--name", "textus-knowledge-editor",
        "--component-name", "TextusKnowledgeEditor",
        "--package", "org.goldenport.textus.knowledge.editor"
        ))

        Then("the generated project files satisfy the scaffold contract")
        Files.exists(out.resolve("build.sbt")) shouldBe true
        Files.exists(out.resolve("component/src/main/cozy/textus-knowledge-editor.cml")) shouldBe true
        Files.exists(out.resolve("component/src/main/car/component-descriptor.json")) shouldBe false
        Files.exists(out.resolve("component/src/main/web-inf/web.yaml")) shouldBe true
        Files.exists(out.resolve("component/src/main/web-inf/form.yaml")) shouldBe true
        Files.exists(out.resolve("component/project.yaml")) shouldBe true
        Files.exists(out.resolve("project/ProjectYamlBuild.scala")) shouldBe true
        Files.exists(out.resolve("subsystem/subsystem-descriptor.yaml")) shouldBe true
        val projectyamlcontent = Files.readString(out.resolve("component/project.yaml"))
        _check_test_dependencies(out.resolve("component/project.yaml"))
        projectyamlcontent should include ("""name: "textus-knowledge-editor"""")
        projectyamlcontent should include (
          s"""scalaVersion: "${org.simplemodeling.cozy.BuildInfo.scaffoldScalaVersion}"""
        )
        projectyamlcontent should include ("org.goldenport::goldenport-cncf:")
        projectyamlcontent should include ("""packaging:""")
      }

    }

    "expose project web and command surfaces" which {
      "car-sbt-project generates web descriptor scaffold from CML WEB metadata" in {
        Given("a modeler scaffold source or requested project layout")
        val base = Paths.get(sys.props("user.dir")).toAbsolutePath.normalize()
        val out = base.resolve("target/test-generated/car-sbt-project-web-metadata")
        delete_recursively(out)
        Files.createDirectories(out)
        val input = out.resolve("web-metadata.cml")
        Files.writeString(
        input,
        """# COMPONENT
          |
          |## Sample
          |
          |# WEB
          |
          |expose:
          |  sample.notice.post-notice: public
          |form:
          |  sample.notice.post-notice:
          |    enabled: true
          |    stayOnError: true
          |    resultTemplate: |
          |      <article>
          |        <h2>${operation.label}</h2>
          |        <textus-property-list source="result"></textus-property-list>
          |      </article>
          |
          |# SERVICE
          |
          |## Notice
          |""".stripMargin,
        StandardCharsets.UTF_8
        )

        When("Cozy generates the project scaffold")
        cozy.Cozy.main(Array("car-sbt-project", input.toString, "--save", out.toString.toString))

        val webdescriptor = out.resolve("src/main/web-inf/form.yaml")
        val content = Files.readString(webdescriptor)
        Then("the generated project files satisfy the scaffold contract")
        content should include ("sample.notice.post-notice: public")
        content should include ("stayOnError: true")
        content should include ("resultTemplate: |")
        content should include ("""<textus-property-list source="result"></textus-property-list>""")
        content should not include ("sample.notice.search-notices")
      }

      "cozy help lists commands without entering repl" in {
        Given("a modeler scaffold source or requested project layout")
        val out = new ByteArrayOutputStream()

        Console.withOut(new PrintStream(out, true, StandardCharsets.UTF_8.name())) {
        When("Cozy generates the project scaffold")
        cozy.Cozy.main(Array("--help"))
      }

        val help = out.toString(StandardCharsets.UTF_8.name())
        Then("the generated project files satisfy the scaffold contract")
        help should include ("Usage:")
        help should include ("Commands:")
        help should include ("init component")
        help should include ("car-sbt-project")
        help should include ("lint build")
        help should include ("lint cml")
        help should include ("lint abi")
        help should include ("lint car")
        help should include ("--service-name")
        help should include ("--command-operation")
        help should include ("--query-operation")
        help should include ("--style car|car-sar")
        help should include ("modeler-scala")
        help should include ("package-car")
        help should include ("sbt-bridge")
        help should include ("With no arguments, cozy starts the interactive REPL.")
        help should not include ("cozy>")
      }

    }
  }
}

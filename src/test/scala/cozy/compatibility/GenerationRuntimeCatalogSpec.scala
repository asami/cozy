package cozy.compatibility

import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Path, Paths}
import org.scalatest.GivenWhenThen
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

/*
 * @since   Dec. 27, 2026
 * @version Dec. 27, 2026
 */
final class GenerationRuntimeCatalogSpec extends AnyWordSpec with Matchers with GivenWhenThen {
  "The local Cozy runtime catalog" should {
    "admit a later verified CNCF version with the same Cozy binary coordinate" in {
      Given("a local copy of an official catalog with two verified targets for one Cozy version")
      _with_catalog(_catalog("0.5.10,0.5.11")) { path =>
        When("the CLI selects the file for an ordinary generation or CAR operation")
        GenerationRuntimeCatalog.withArguments(List("modeler-scala-value", s"--compatibility-catalog=$path", "input.cml")) { args =>
          args shouldBe List("modeler-scala-value", "input.cml")
          val evidence = GenerationCompatibilityEvidenceLoader.load().toOption.get

          Then("both exact release pairs are admitted, without treating other targets as verified")
          Vector("0.5.10", "0.5.11").foreach { version =>
            _admit(version, "0.3.6", evidence) shouldBe GenerationAdmission.Supported
          }
          _admit("0.5.12", "0.3.6", evidence) shouldBe GenerationAdmission.Unsupported
          _admit("0.5.1", "0.3.0", evidence) shouldBe GenerationAdmission.Unsupported
          evidence.publishedDefault shouldBe None
          val missing = GenerationCompatibilityBoundary.createPair("0.5.12", "0.3.6")
          GenerationCompatibilityEvidenceLoader.loadFor(Some(missing)).isRight shouldBe true
        }
        And("the selected file does not affect a later invocation or library caller")
        _admit("0.5.11", "0.3.6", GenerationCompatibilityEvidenceLoader.load().toOption.get) shouldBe
          GenerationAdmission.Unsupported
      }
    }

    "refresh once for an unregistered immutable pair and retry the same selection" in {
      Given("a cached catalog that knows an older CNCF version for this Cozy")
      val existing = _catalog("0.5.10")
      val updated = _catalog("0.5.10,0.5.11")
      _with_catalog(existing) { path =>
        val calls = new java.util.concurrent.atomic.AtomicInteger()
        GenerationRuntimeCatalog.withDefaultPath(path, () => {
          calls.incrementAndGet()
          updated.getBytes(UTF_8)
        }) {
          val known = GenerationCompatibilityBoundary.createPair("0.5.10", "0.3.6")
          val newpair = GenerationCompatibilityBoundary.createPair("0.5.11", "0.3.6")
          val missing = GenerationCompatibilityBoundary.createPair("0.5.12", "0.3.6")
          val mutable = GenerationCompatibilityBoundary.createPair("0.5.12-SNAPSHOT", "0.3.6")

          When("registered and development pairs are checked")
          GenerationCompatibilityEvidenceLoader.loadFor(Some(known)).isRight shouldBe true
          GenerationCompatibilityEvidenceLoader.loadFor(Some(mutable)).isRight shouldBe true
          calls.get() shouldBe 0

          Then("a new immutable pair is checked after one refresh, and absence has a distinct diagnostic")
          GenerationCompatibilityEvidenceLoader.loadFor(Some(newpair)).toOption.get.pairs should contain (newpair)
          GenerationCompatibilityEvidenceLoader.loadFor(Some(missing)).left.toOption.get.head.code shouldBe
            GenerationDiagnosticCode.UnregisteredPairAfterCatalogRefresh
          calls.get() shouldBe 1
          Files.readString(path, UTF_8) shouldBe updated
        }
      }
    }

    "report an automatic retrieval failure without changing the cached file" in {
      Given("a saved catalog and an unreachable official site")
      val existing = _catalog("0.5.10")
      _with_catalog(existing) { path =>
        GenerationRuntimeCatalog.withDefaultPath(path, () => throw new java.io.IOException("offline")) {
          When("a missing release pair is checked")
          val pair = GenerationCompatibilityBoundary.createPair("0.5.11", "0.3.6")
          val diagnostic = GenerationCompatibilityEvidenceLoader.loadFor(Some(pair)).left.toOption.get.head

          Then("the original failure is visible and the prior copy is retained")
          diagnostic.code shouldBe GenerationDiagnosticCode.CatalogRefreshFailed
          diagnostic.message should include ("offline")
          Files.readString(path, UTF_8) shouldBe existing
        }
      }
    }

    "retain the bundled decision when the optional saved catalog is unreadable" in {
      Given("an invalid cached catalog and a pair already covered by bundled evidence")
      _with_catalog("invalid: [") { path =>
        val pair = GenerationCompatibilityBoundary.createPair("0.5.9", "0.3.6")
        GenerationRuntimeCatalog.withDefaultPath(path, () => fail("The pair needs no network access")) {
          When("an ordinary invocation asks for this pair")
          val evidence = GenerationCompatibilityEvidenceLoader.loadFor(Some(pair)).toOption.get

          Then("its existing local decision still applies")
          _admit("0.5.9", "0.3.6", evidence) shouldBe GenerationAdmission.Supported
        }
      }
    }

    "reject a missing, malformed, or mutable explicit catalog" in {
      Given("an explicit local file with invalid evidence")
      Vector(_catalog("0.5.10-SNAPSHOT"), _catalog("0.5.10").replace("schemaVersion: 1", "schemaVersion: 2"),
        _catalog("0.5.10").replace("org.simplemodeling:cozy_2.12:0.3.6", "org.simplemodeling:cozy_2.12:0.3.7")).foreach { text =>
        _with_catalog(text) { path =>
          When("the file is selected for compatibility checking")
          GenerationRuntimeCatalog.withArguments(List("--compatibility-catalog", path.toString)) { _ =>
            Then("the invalid data is reported as malformed evidence")
            GenerationCompatibilityEvidenceLoader.load().left.toOption.get.map(_.code) shouldBe
              Vector(GenerationDiagnosticCode.MalformedEvidence)
          }
          GenerationRuntimeCatalog.withArguments(List("--compatibility-catalog", path.resolveSibling("missing.yaml").toString)) { _ =>
            GenerationCompatibilityEvidenceLoader.load().isLeft shouldBe true
          }
        }
      }
    }

    "preserve the previous copy when a refresh cannot supply a valid replacement" in {
      Given("a valid saved catalog")
      val existing = _catalog("0.5.10")
      _with_catalog(existing) { path =>
        When("a refresh receives malformed data or the request fails")
        GenerationRuntimeCatalog.refreshFrom(path)("invalid: [".getBytes(UTF_8)).isLeft shouldBe true
        GenerationRuntimeCatalog.refreshFrom(path)(throw new java.io.IOException("offline")).isLeft shouldBe true

        Then("the saved file stays readable and a valid later refresh replaces it")
        Files.readString(path, UTF_8) shouldBe existing
        val update = _catalog("0.5.10,0.5.11")
        GenerationRuntimeCatalog.refreshFrom(path)(update.getBytes(UTF_8)) shouldBe Right(path)
        Files.readString(path, UTF_8) shouldBe update
      }
    }
  }

  private def _admit(target: String, cozy: String, evidence: GenerationCompatibilityEvidence): GenerationAdmission =
    GenerationCompatibility.admit(
      GenerationCompatibilityBoundary.createPair(target, cozy), GenerationLifecycle.Release, evidence
    ).result

  private def _catalog(targets: String): String =
    s"""schemaVersion: 1
       |versions:
       |  - version: 0.3.6
       |    status: active
       |    channel: stable
       |    cncfVersions: $targets
       |    scalaBinaryVersion: "2.12"
       |    module: org.simplemodeling:cozy_2.12:0.3.6
       |  - version: 0.3.7
       |    status: retired
       |    channel: stable
       |    cncfVersions: 0.5.12
       |    scalaBinaryVersion: "2.12"
       |    module: org.simplemodeling:cozy_2.12:0.3.7
       |""".stripMargin

  private def _with_catalog[A](text: String)(body: Path => A): A = {
    val root = Files.createDirectories(Paths.get("target", "generation-runtime-catalog-spec"))
    val dir = Files.createTempDirectory(root, "catalog-")
    val path = dir.resolve("runtime-catalog.yaml").toAbsolutePath
    try body(Files.writeString(path, text, UTF_8))
    finally {
      Files.deleteIfExists(path)
      Files.delete(dir)
    }
  }
}

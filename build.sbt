import sbt.ScriptedPlugin
import sbt.ScriptedPlugin.autoImport._
import org.goldenport.cozy.CozyPlugin.autoImport._
import cozy.build.CozySimpleModelerDevelopmentBuild

lazy val simpleModelerSourceDirectory =
  CozySimpleModelerDevelopmentBuild.resolveSourceDirectory(
    file("."), sys.env.get("TEXTUS_SIMPLEMODELER_CNCF_SOURCE_ROOT")
  ).fold(errors => sys.error(errors.mkString("\n")), directory => directory)

lazy val simpleModelerSourceProject =
  simpleModelerSourceDirectory.map(source => RootProject(source.toURI))

lazy val validateCozySimpleModelerDevelopment =
  settingKey[Unit]("Validate loaded SimpleModeler development coordinates against Cozy")

validateCozySimpleModelerDevelopment := { () }

lazy val simpleModelerSourceSettings: Seq[Def.Setting[_]] =
  simpleModelerSourceProject.toSeq.flatMap { source =>
    Seq(
      validateCozySimpleModelerDevelopment :=
        CozySimpleModelerDevelopmentBuild.validateCoordinates(
          (source / organization).value,
          (source / moduleName).value,
          (source / version).value,
          (source / scalaVersion).value,
          simplemodelerVersion,
          scalaVersion.value
        ).fold(errors => sys.error(errors.mkString("\n")), identity)
    )
  }

cozyCoursierChannelPath := "repository/cozy/coursier-channel.json"

cozyCoursierChannelEntries := Seq(CozyCoursierChannelEntry(
  name = "cozy-runtime",
  repositories = Seq("central", "https://www.simplemodeling.org/repository/maven"),
  dependencies = Seq(s"org.simplemodeling:cozy_2.12:${version.value}"),
  mainClass = "cozy.Cozy"
))

organization := "org.simplemodeling"

name := "cozy"

version := "1.0.2-SNAPSHOT"

// Generated-project defaults. Keep every scaffolded version here so release
// preparation has one authoritative inventory.
lazy val scaffoldSbtVersion = "1.9.7"

lazy val sbtCozyVersion = "1.0.0"

lazy val scaffoldScalaVersion = "3.9.0"

lazy val scaffoldCozyVersion = "1.0.1"

lazy val scaffoldInitialVersion = "0.0.1"

lazy val scaffoldTextusUserAccountVersion = "0.1.4"

lazy val cncfVersion = "1.0.0"

lazy val simpleModelingModelVersion = "1.0.0"

lazy val cncfCollaboratorApiVersion = "1.0.0"

scalaVersion := "2.12.21"
// Tests temporarily change JVM-global Locale and must not overlap.
Test / parallelExecution := false
// FULL retains basic integration routes; repeated generation and native media
// toolchains are opt-in HEAVY, using the same ScalaTest tag as CNCF.
Test / test / testOptions += Tests.Argument(TestFrameworks.ScalaTest, "-l", "org.scalatest.tags.Slow")
// Native focused validation verifies the selected suite names in this report.
Test / testOnly / testOptions := Seq(Tests.Argument(TestFrameworks.ScalaTest, "-o"))

lazy val testAdmission = taskKey[Unit]("Run Cozy's short repository admission check")
lazy val admissionTestOnly = inputKey[Unit]("Run the admission selection without consumer fixture tasks")

inConfig(Test)(Defaults.testTaskOptions(admissionTestOnly) ++
  Defaults.defaultTestTasks(admissionTestOnly) ++ Seq(
    admissionTestOnly / testFilter := (Defaults.selectedFilter _),
    admissionTestOnly / testOptions := Seq(Tests.Argument(TestFrameworks.ScalaTest, "-o")),
    admissionTestOnly := Defaults.inputTests(admissionTestOnly).evaluated
  ))

testAdmission := Def.taskDyn {
  val suite = "cozy.compatibility.GenerationRuntimeCatalogSpec"
  val test = "The local Cozy runtime catalog should admit a later verified CNCF version with the same Cozy binary coordinate"
  val log = streams.value.log
  require((Test / definedTests).value.exists(_.name == suite), s"Admission suite is unavailable: $suite")
  val encoder = java.util.Base64.getUrlEncoder.withoutPadding()
  val selection = Seq(suite, test).map(value =>
    encoder.encodeToString(value.getBytes(java.nio.charset.StandardCharsets.UTF_8))).mkString(":")
  log.info("CNCF-ADMISSION-V1 selected " + selection)
  val run = (Test / admissionTestOnly).toTask(
    " " + suite + " -- -C cozy.testing.AdmissionSuccessReporter -t \"" + test + "\"")
  val complete = Def.task { streams.value.log.info("CNCF-ADMISSION-V1 completed") }
  Def.sequential(run, complete)
}.value
// crossScalaVersions := Seq("2.10.39.2", "2.9.1")

scalacOptions += "-deprecation"

scalacOptions += "-unchecked"

scalacOptions += "-feature"

javacOptions ++= Seq("--release", "17")

// resolvers += "Scalaz Bintray Repo" at "http://dl.bintray.com/scalaz/releases"

// resolvers += "GitHab releases 2019" at "https://raw.github.com/asami/maven-repository/2019/releases"

resolvers += Resolver.defaultLocal

resolvers += "GitHab releases 2020" at "https://raw.github.com/asami/maven-repository/2020/releases"

// resolvers += "GitHab releases 2021" at "https://raw.github.com/asami/maven-repository/2021/releases"

// resolvers += "GitHab releases 2022" at "https://raw.github.com/asami/maven-repository/2022/releases"

// resolvers += "GitHab releases 2023" at "https://raw.github.com/asami/maven-repository/2023/releases"

// resolvers += "GitHab releases" at "https://raw.github.com/asami/maven-repository/2024/releases"

resolvers += "GitHab releases" at "https://raw.github.com/asami/maven-repository/2025/releases"

resolvers += "GitHub Packages" at "https://maven.pkg.github.com/asami/maven-repository"

resolvers += "SimpleModeling.org" at "https://www.simplemodeling.org/repository/maven"

// resolvers += "Asami Maven Repository" at "http://www.asamioffice.com/maven"

// override arcadia
libraryDependencies += "org.goldenport" %% "goldenport-scala-lib" % "2.3.32"

// override kaleidox
libraryDependencies += "org.goldenport" %% "goldenport-record" % "2.2.5"

// override kaleidox
// libraryDependencies += "org.goldenport" %% "goldenport-sexpr" % "2.0.13"

// override kaleidox
libraryDependencies += "org.smartdox" %% "smartdox" % "2.4.19"

libraryDependencies += "org.goldenport" %% "kaleidox" % "0.6.20"

val simplemodelerVersion =
  sys.props.getOrElse("simplemodeler.version", sys.env.getOrElse("SIMPLEMODELER_VERSION", "1.1.33"))

libraryDependencies ++= {
  validateCozySimpleModelerDevelopment.value
  if (simpleModelerSourceProject.isDefined) Seq.empty
  else Seq("org.simplemodeling" %% "simplemodeler" % simplemodelerVersion)
}

excludeDependencies ++= (if (simpleModelerSourceProject.isDefined)
  Seq(ExclusionRule("org.simplemodeling", "simplemodeler_2.12"))
  else Seq.empty)

Test / unmanagedSources += baseDirectory.value / "project" / "CozySimpleModelerDevelopmentBuild.scala"

libraryDependencies += "org.goldenport" % "cncf-collaborator-api" % cncfCollaboratorApiVersion

libraryDependencies += "org.goldenport" %% "arcadia" % "1.0.3"

libraryDependencies += "ch.qos.logback" % "logback-classic" % "1.4.11"

libraryDependencies += "com.typesafe.play" %% "play-json" % "2.9.4"

libraryDependencies += "org.scalaj" %% "scalaj-http" % "2.4.1"

libraryDependencies += "commons-jxpath" % "commons-jxpath" % "1.3"

libraryDependencies += "cat.inspiracio" % "rhino-js-engine" % "1.7.7.1"

libraryDependencies += "org.apache.commons" % "commons-jexl3" % "3.0"

libraryDependencies += "org.scalanlp" %% "breeze" % "0.13.2"

libraryDependencies += "org.scalanlp" %% "breeze-viz" % "0.13.2"

libraryDependencies += "org.scalafx" %% "scalafx" % "8.0.181-R13"

libraryDependencies += "org.apache.camel" % "camel-core" % "2.23.1"

libraryDependencies += "com.amazonaws" % "aws-java-sdk" % "1.11.519"

libraryDependencies += "com.zaxxer" % "HikariCP-java7" % "2.4.13"

libraryDependencies += "mysql" % "mysql-connector-java" % "5.1.46"

libraryDependencies += "postgresql" %  "postgresql" % "8.4-702.jdbc4"

libraryDependencies += "com.h2database" % "h2" % "1.4.199"

libraryDependencies += "org.apache.spark" %% "spark-core" % "3.5.5" % "provided" exclude("org.glassfish.hk2", "hk2-utils") exclude("org.glassfish.hk2", "hk2-locator") exclude("javax.validation", "validation-api") exclude("org.slf4j", "slf4j-log4j12") exclude("org.apache.logging.log4j", "log4j-slf4j2-impl") // Useing old version for Scala 2.10

libraryDependencies += "org.apache.spark" %% "spark-sql" % "3.5.5" % "provided" exclude("org.glassfish.hk2", "hk2-utils") exclude("org.glassfish.hk2", "hk2-locator") exclude("javax.validation", "validation-api") exclude("org.slf4j", "slf4j-log4j12") exclude("org.apache.logging.log4j", "log4j-slf4j2-impl") // Useing old version for Scala 2.10

libraryDependencies += "org.apache.felix" % "org.apache.felix.main" % "5.4.0"

libraryDependencies += "org.eclipse.jetty" % "jetty-server" % "9.4.38.v20210224"

// libraryDependencies += "com.typesafe.akka" % "akka-http" % "10.2.2"

// libraryDependencies += "org.xerial" % "sqlite-jdbc" % "3.27.2.1"

libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.19" % "test"

libraryDependencies += "org.apache.pdfbox" % "pdfbox" % "2.0.30"

libraryDependencies += "org.scalacheck" %% "scalacheck" % "1.19.0" % "test"

libraryDependencies += "junit" % "junit" % "4.10" % "test"

libraryDependencies ++= Seq(
  "org.scala-lang.modules" %% "scala-xml" % "2.1.0",
  "org.scala-lang.modules" %% "scala-parser-combinators" % "2.3.0"
)

dependencyOverrides ++= Seq(
  "org.scala-lang.modules" %% "scala-xml" % "2.1.0",
  "org.scala-lang.modules" %% "scala-parser-combinators" % "2.3.0"
)

dependencyOverrides ++= Seq(
  "org.apache.logging.log4j" % "log4j-core" % "2.20.0" % "provided",
  "org.apache.logging.log4j" % "log4j-api" % "2.20.0" % "provided"
)

excludeDependencies ++= Seq(
  ExclusionRule("org.apache.logging.log4j", "log4j-core"),
  ExclusionRule("org.apache.logging.log4j", "log4j-api"),
  ExclusionRule("org.apache.logging.log4j", "log4j-slf4j2-impl")
)

Compile / mainClass := Some("cozy.Cozy")

lazy val exportClasspath = taskKey[Unit]("Export full classpath to a file")

lazy val cozyExportRuntimeClasspath = taskKey[File]("Write the development runtime classpath before invoking cozy")

lazy val validateCozyPublishMetadata = taskKey[Unit]("Validate Cozy release publish metadata against public runtime catalogs.")

lazy val validateCozyPublishPrerequisites = taskKey[Unit]("Validate external runtime metadata before publishing the Cozy runtime catalog.")

lazy val publishCozyRuntimeCatalog = taskKey[Unit]("Publish Cozy runtime catalog metadata for the current release.")

exportClasspath := {
  val cp = (Compile / fullClasspath).value.files
  val out = (Compile / target).value / "classpath.txt"
  IO.write(out, cp.mkString(":"))
  println(s"Classpath written to: $out")
}

cozyExportRuntimeClasspath := Def.task {
  val file = target.value / "cozy.d" / "runtime-classpath.txt"
  IO.createDirectory(file.getParentFile)
  val classpath = (Runtime / fullClasspath).value.map(_.data.getAbsolutePath).mkString(java.io.File.pathSeparator)
  IO.write(file, classpath + "\n")
  IO.write(file.getParentFile / "runtime-version.txt", version.value + "\n")
  file
}.triggeredBy(Compile / compile).value

Compile / packageBin := (Compile / packageBin).dependsOn(exportClasspath).value

// Publish
publishTo := {
  val repo = sys.env.get("SIMPLEMODELING_MAVEN_LOCAL")
    .map(file)
    .getOrElse(baseDirectory.value / "maven-local")

  Some(
    Resolver.file(
      "local-simplemodeling-maven",
      repo
    )
  )
}

credentials += Credentials(Path.userHome / ".sbt" / ".credentials")

publishMavenStyle := true

Compile / packageDoc / publishArtifact := false

Compile / doc / sources := Seq.empty

def ensurePublishAllowed(version: String): Unit = {
  if (version.endsWith("-SNAPSHOT"))
    sys.error(s"Refusing to publish SNAPSHOT cozy version $version. Use publishLocal for development versions.")
}

def ensurePublishLocalAllowed(version: String): Unit = {
  if (!version.endsWith("-SNAPSHOT"))
    sys.error(s"Refusing to publishLocal release cozy version $version. Use publish for public release versions.")
}

def publicWarehouseRoot(base: File): File =
  base.toPath.resolve("../../maven-repository").normalize.toFile

def cozyRuntimeCatalogSource(base: File): File =
  base / "src" / "main" / "warehouse" / "repository" / "cozy" / "runtime-catalog.yaml"

def cozyRuntimeCatalogWarehouse(base: File): File =
  publicWarehouseRoot(base) / "repository" / "cozy" / "runtime-catalog.yaml"

def catalogScalar(catalog: File, key: String): Option[String] = {
  val text = IO.read(catalog)
  val pattern = ("""(?m)^\s*""" + java.util.regex.Pattern.quote(key) + """:\s*"?([^"#\n]+)"?\s*(?:#.*)?$""").r
  pattern.findFirstMatchIn(text).map(_.group(1).trim)
}

def catalogContainsVersion(catalog: File, version: String): Boolean = {
  val text = IO.read(catalog)
  val pattern = ("""(?m)^\s*-\s*version:\s*"?""" + java.util.regex.Pattern.quote(version) + """"?\s*$""").r
  pattern.findFirstIn(text).nonEmpty
}

def catalogContainsModule(catalog: File, module: String): Boolean = {
  val text = IO.read(catalog)
  val pattern = ("""(?m)^\s*module:\s*""" + java.util.regex.Pattern.quote(module) + """\s*$""").r
  pattern.findFirstIn(text).nonEmpty
}

def requireCatalogValue(catalog: File, key: String, expected: String): Unit = {
  val actual = catalogScalar(catalog, key)
    .getOrElse(sys.error(s"${catalog.getPath} is missing $key"))
  if (actual != expected)
    sys.error(s"${catalog.getPath} $key must be $expected, but was $actual")
}

def replaceCatalogScalar(text: String, key: String, value: String): String = {
  val pattern = ("""(?m)^(\s*)""" + java.util.regex.Pattern.quote(key) + """:.*$""").r
  if (pattern.findFirstIn(text).isEmpty)
    sys.error(s"Cozy runtime catalog is missing $key")
  pattern.replaceFirstIn(text, "$1" + key + ": " + value)
}

def utcNowIso(): String = {
  val formatter = java.time.format.DateTimeFormatter.ISO_INSTANT
  formatter.format(java.time.Instant.now())
}

def appendCozyRuntimeVersion(text: String, version: String, publishedAt: String): String = {
  if (catalogContainsVersionText(text, version)) {
    text
  } else {
    val stanza =
      s"""  - version: $version
         |    channel: stable
         |    status: active
         |    scalaBinaryVersion: "2.12"
         |    module: org.simplemodeling:cozy_2.12:$version
         |    publishedAt: $publishedAt
         |""".stripMargin
    text.stripSuffix("\n") + "\n" + stanza
  }
}

def catalogContainsVersionText(text: String, version: String): Boolean = {
  val pattern = ("""(?m)^\s*-\s*version:\s*"?""" + java.util.regex.Pattern.quote(version) + """"?\s*$""").r
  pattern.findFirstIn(text).nonEmpty
}

publishCozyRuntimeCatalog := {
  val currentVersion = version.value
  val log = streams.value.log
  if (currentVersion.endsWith("-SNAPSHOT")) {
    log.info(s"Skipping Cozy runtime catalog publication for SNAPSHOT version $currentVersion")
  } else {
    val allowNonLatest =
      sys.props.get("cozy.publish.allowNonLatest").exists(_.toBoolean) ||
      sys.env.get("COZY_PUBLISH_ALLOW_NON_LATEST").exists(_.toBoolean)
    val sourceCatalog = cozyRuntimeCatalogSource(baseDirectory.value)
    val warehouseCatalog = cozyRuntimeCatalogWarehouse(baseDirectory.value)
    if (!sourceCatalog.isFile)
      sys.error(s"Cozy source runtime catalog is missing: ${sourceCatalog.getPath}")
    val now = utcNowIso()
    val existing = IO.read(sourceCatalog)
    val withHeader =
      if (allowNonLatest) {
        replaceCatalogScalar(existing, "generatedAt", now)
      } else {
        val generated = replaceCatalogScalar(existing, "generatedAt", now)
        val recommended = replaceCatalogScalar(generated, "recommended", currentVersion)
        replaceCatalogScalar(recommended, "latestStable", currentVersion)
      }
    val updated = appendCozyRuntimeVersion(withHeader, currentVersion, now)
    if (updated != existing) {
      IO.write(sourceCatalog, updated)
      log.info(s"Published Cozy runtime catalog entry $currentVersion to ${sourceCatalog.getPath}")
    } else {
      log.info(s"Cozy runtime catalog already contains $currentVersion")
    }
    IO.createDirectory(warehouseCatalog.getParentFile)
    IO.write(warehouseCatalog, updated)
    log.info(s"Synchronized Cozy runtime catalog to ${warehouseCatalog.getPath}")
  }
}

validateCozyPublishPrerequisites := {
  val currentVersion = version.value
  val log = streams.value.log
  if (currentVersion.endsWith("-SNAPSHOT")) {
    log.info(s"Skipping Cozy release metadata prerequisite validation for SNAPSHOT version $currentVersion")
  } else {
    val allowNonLatest =
      sys.props.get("cozy.publish.allowNonLatest").exists(_.toBoolean) ||
      sys.env.get("COZY_PUBLISH_ALLOW_NON_LATEST").exists(_.toBoolean)
    val warehouse = publicWarehouseRoot(baseDirectory.value)
    val cozySourceCatalog = cozyRuntimeCatalogSource(baseDirectory.value)
    val cncfCatalog = warehouse / "repository" / "textus" / "runtime-catalog.yaml"
    if (!cozySourceCatalog.isFile)
      sys.error(s"Cozy source runtime catalog is missing: ${cozySourceCatalog.getPath}")
    if (!cncfCatalog.isFile)
      sys.error(s"CNCF runtime catalog is missing: ${cncfCatalog.getPath}")
    if (allowNonLatest) {
      log.warn("Skipping Cozy latest metadata checks because cozy.publish.allowNonLatest/COZY_PUBLISH_ALLOW_NON_LATEST is true.")
    } else {
      requireCatalogValue(cncfCatalog, "recommended", cncfVersion)
      requireCatalogValue(cncfCatalog, "latestStable", cncfVersion)
    }
    if (!catalogContainsVersion(cncfCatalog, cncfVersion))
      sys.error(s"${cncfCatalog.getPath} must contain CNCF runtime version $cncfVersion")
  }
}

validateCozyPublishMetadata := {
  val currentVersion = version.value
  val log = streams.value.log
  if (currentVersion.endsWith("-SNAPSHOT")) {
    log.info(s"Skipping Cozy release metadata validation for SNAPSHOT version $currentVersion")
  } else {
    val allowNonLatest =
      sys.props.get("cozy.publish.allowNonLatest").exists(_.toBoolean) ||
      sys.env.get("COZY_PUBLISH_ALLOW_NON_LATEST").exists(_.toBoolean)
    val cozyCatalog = cozyRuntimeCatalogWarehouse(baseDirectory.value)
    if (!cozyCatalog.isFile)
      sys.error(s"Cozy runtime catalog is missing: ${cozyCatalog.getPath}")
    if (allowNonLatest) {
      log.warn("Skipping Cozy latest metadata checks because cozy.publish.allowNonLatest/COZY_PUBLISH_ALLOW_NON_LATEST is true.")
    } else {
      requireCatalogValue(cozyCatalog, "recommended", currentVersion)
      requireCatalogValue(cozyCatalog, "latestStable", currentVersion)
    }
    if (!catalogContainsVersion(cozyCatalog, currentVersion))
      sys.error(s"${cozyCatalog.getPath} must contain version $currentVersion")
    val cozypublishedmodule = s"org.simplemodeling:cozy_2.12:$currentVersion"
    if (!catalogContainsModule(cozyCatalog, cozypublishedmodule))
      sys.error(s"${cozyCatalog.getPath} must contain module $cozypublishedmodule")
  }
}

publish / skip := {
  ensurePublishAllowed(version.value)
  false
}

publishLocal / skip := {
  ensurePublishLocalAllowed(version.value)
  false
}

publish / packagedArtifacts := {
  Def.sequential(
    validateCozyPublishPrerequisites,
    publishCozyRuntimeCatalog,
    validateCozyPublishMetadata,
    cozyPublishCoursierChannel
  ).value
  (publish / packagedArtifacts).value
}

// Docker
maintainer := "asami@asamioffice.com"

(Docker / dockerBaseImage).withRank(KeyRanks.Invisible) := "dockerfile/java"

// dockerExposedPorts in Docker := Seq(8080, 8080)

lazy val root = (project in file(".")).
  enablePlugins(BuildInfoPlugin).
  enablePlugins(ScriptedPlugin).
  enablePlugins(JavaAppPackaging).
  enablePlugins(org.goldenport.cozy.CozyPlugin).
  dependsOn(simpleModelerSourceProject.toSeq.map(source => source % "compile->compile;runtime->runtime"): _*).
  settings(
    buildInfoKeys := Seq[BuildInfoKey](
      name, version, scalaVersion, sbtVersion,
      BuildInfoKey.action("sourceRevision")(scala.sys.process.Process(Seq("git", "rev-parse", "HEAD")).!!.trim),
      BuildInfoKey.action("sourceModified")(scala.sys.process.Process(Seq("git", "status", "--porcelain")).!!.trim.nonEmpty),
      BuildInfoKey.action("scaffoldSbtVersion")(scaffoldSbtVersion),
      BuildInfoKey.action("sbtCozyVersion")(sbtCozyVersion),
      BuildInfoKey.action("scaffoldScalaVersion")(scaffoldScalaVersion),
      BuildInfoKey.action("scaffoldCozyVersion")(scaffoldCozyVersion),
      BuildInfoKey.action("scaffoldInitialVersion")(scaffoldInitialVersion),
      BuildInfoKey.action("scaffoldTextusUserAccountVersion")(scaffoldTextusUserAccountVersion),
      BuildInfoKey.action("cncfVersion")(cncfVersion),
      BuildInfoKey.action("simpleModelerVersion")(simplemodelerVersion),
      BuildInfoKey.action("simpleModelingModelVersion")(simpleModelingModelVersion),
      BuildInfoKey.action("cncfCollaboratorApiVersion")(cncfCollaboratorApiVersion),
      BuildInfoKey.action("build") {
        val fmt = new java.text.SimpleDateFormat("yyyyMMdd")
        fmt.setTimeZone(java.util.TimeZone.getTimeZone("JST"))
        fmt.format(new java.util.Date())
      }
    ),
    buildInfoPackage := "org.simplemodeling.cozy",
    scriptedBufferLog := false,
    scriptedLaunchOpts ++= Seq(
      s"-Dcozy.version=${version.value}",
      s"-Dcncf.version=${cncfVersion}",
      s"-Dsimplemodeling.model.version=${simpleModelingModelVersion}"
    ),
    scriptedDependencies := Def.taskDyn {
      val v = version.value
      if (v.endsWith("-SNAPSHOT")) {
        Def.task {
          streams.value.log.info(s"Publishing local SNAPSHOT for scripted: $v")
          (Compile / publishLocal).value
        }
      } else {
        Def.task {
          streams.value.log.info(
            s"Skipping publishLocal for scripted release version: $v"
          )
        }
      }
    }.value
  ).
  settings(simpleModelerSourceSettings)

// Compile and exercise Scala 3 output from the same CML route used by consumers.
lazy val nestedValueCodecFixture = (project in file("src/test/fixtures/nested-value-codecs"))
  .settings(
    scalaVersion := scaffoldScalaVersion,
    publish / skip := true,
    // Fixture results remain in its JUnit report; the root focused check owns the console summary.
    Test / logLevel := Level.Warn,
    resolvers := (root / resolvers).value,
    libraryDependencies ++= Seq(
      "org.goldenport" %% "goldenport-cncf" % cncfVersion,
      "org.simplemodeling" %% "simplemodeling-model" % simpleModelingModelVersion,
      "io.circe" %% "circe-generic" % "0.14.3",
      "io.circe" %% "circe-parser" % "0.14.3",
      "org.scalatest" %% "scalatest" % "3.2.19" % Test,
      "org.scalacheck" %% "scalacheck" % "1.19.0" % Test
    ),
    Compile / sourceGenerators += Def.task {
      val output = (Compile / sourceManaged).value / "nested-value-codecs"
      val input = baseDirectory.value / "model.cml"
      IO.delete(output)
      IO.createDirectory(output)
      val classpath = (root / Compile / fullClasspath).value.files
      val log = streams.value.log
      (root / Compile / runner).value.run(
        "cozy.Cozy", classpath,
        Seq("modeler-scala", input.getAbsolutePath, "--save", output.getAbsolutePath), log
      ).get
      (output ** "*.scala").get
    }.taskValue
  )

root / Test / testOnly := (root / Test / testOnly)
  .dependsOn(nestedValueCodecFixture / Test / test).evaluated

// This consumer is intentionally separate from the Scala 2 producer. Its only
// model input is the checked-in SalesOrder fixture, regenerated from scratch.
lazy val salesOrderCqrsFixture = (project in file("src/test/fixtures/sales-order-cqrs"))
  .enablePlugins(org.goldenport.cozy.CozyPlugin)
  .settings(
    name := "sales-order-cqrs-fixture",
    version := "0.1.0-SNAPSHOT",
    scalaVersion := scaffoldScalaVersion,
    cozyManifestMetadata ++= org.goldenport.cozy.CozyProjectIdentityContract
      .requireAdmitted(cozyProjectMetadata.value, scalaBinaryVersion.value).manifestMetadata,
    publish / skip := true,
    cozyWireStandardPublishTasks := false,
    cozyDelegateProjectDir := Some((root / baseDirectory).value),
    cozyDelegateCommand := Seq(
      "cozy", s"--compatibility-catalog=${cozyRuntimeCatalogSource((root / baseDirectory).value).getAbsolutePath}"
    ),
    resolvers := (root / resolvers).value,
    libraryDependencies ++= Seq(
      "org.goldenport" %% "goldenport-cncf" % cncfVersion,
      "org.simplemodeling" %% "simplemodeling-model" % simpleModelingModelVersion,
      "io.circe" %% "circe-generic" % "0.14.3",
      "io.circe" %% "circe-parser" % "0.14.3",
      "org.scalatest" %% "scalatest" % "3.2.19" % Test
    ),
    Compile / sourceGenerators := Seq(Def.task {
      val output = (Compile / sourceManaged).value / "sales-order-cqrs"
      val input = baseDirectory.value / "sales-order.cml"
      val metadata = target.value / "cozy"
      val log = streams.value.log
      val identity = org.goldenport.cozy.CozyProjectIdentityContract
        .requireAdmitted(cozyProjectMetadata.value, scalaBinaryVersion.value)
      val namespace = identity.canonicalNamespace.getOrElse(sys.error("SalesOrder fixture identity has no canonical namespace"))
      val componentid = identity.canonicalLocalId.getOrElse(sys.error("SalesOrder fixture identity has no canonical local ID"))
      IO.delete(output)
      IO.delete(metadata)
      IO.createDirectory(output)
      (root / Compile / runner).value.run(
        "cozy.Cozy", (root / Compile / fullClasspath).value.files,
        Seq("modeler-scala", input.getAbsolutePath, "--save", output.getAbsolutePath,
          "--component-namespace", namespace, "--component-id", componentid), log
      ).get
      val sources = (output ** "*.scala").get
      if (sources.isEmpty) sys.error("SalesOrder CML generation produced no Scala sources")
      val linesources = sources.filter { source =>
        val path = source.getAbsolutePath.replace('\\', '/')
        path.contains("/salesorder/entity/") && path.endsWith("/SalesOrderItem.scala")
      }
      if (linesources.nonEmpty) sys.error(s"Owned lines unexpectedly generated entity sources: $linesources")
      val generatedmetadata = output / "target" / "cozy"
      if (!(generatedmetadata / "model-metadata.json").isFile)
        sys.error("SalesOrder CML generation produced no model metadata")
      IO.copyDirectory(generatedmetadata, metadata)
      log.info(s"SalesOrder input: $input; Scala $scaffoldScalaVersion; CNCF $cncfVersion")
      sources.sortBy(_.getAbsolutePath).foreach(source => log.info(s"SalesOrder generated source: $source"))
      sources
    }.taskValue),
    // The plugin's default resource generator invokes cozyGenerate. Project the
    // sidecar from our one generator instead of starting a second route.
    Compile / resourceGenerators := Seq(Def.task {
      val _ = (Compile / managedSources).value
      val source = target.value / "cozy" / "statemachine-workflow-abi.json"
      val destination = (Compile / resourceManaged).value / "META-INF" / "cozy" / source.getName
      if (!source.isFile) sys.error("SalesOrder generation produced no runtime ABI sidecar")
      IO.copyFile(source, destination)
      Seq(destination)
    }.taskValue),
    Test / fork := true,
    Test / javaOptions ++= {
      val car = cozyBuildCar.value
      val dependencies = (Compile / dependencyClasspath).value.files.filter(_.isFile)
      streams.value.log.info(s"SalesOrder CAR: $car")
      Seq(s"-Dsalesorder.fixture.car=${car.getAbsolutePath}",
        s"-Dsalesorder.fixture.dependencies=${dependencies.map(_.getAbsolutePath).mkString(java.io.File.pathSeparator)}")
    }
  )

// The v2 fixture derives its opt-in embedded model from the same authored SalesOrder input.
lazy val salesOrderDisplayV2Fixture = (project in file("src/test/fixtures/sales-order-cqrs/display-v2"))
  .enablePlugins(org.goldenport.cozy.CozyPlugin)
  .settings(
    name := "sales-order-display-v2-fixture",
    version := "0.1.0-SNAPSHOT",
    scalaVersion := scaffoldScalaVersion,
    cozyManifestMetadata ++= org.goldenport.cozy.CozyProjectIdentityContract
      .requireAdmitted(cozyProjectMetadata.value, scalaBinaryVersion.value).manifestMetadata + ("displayV2Abi" -> "2"),
    publish / skip := true,
    cozyWireStandardPublishTasks := false,
    cozyDelegateProjectDir := Some((root / baseDirectory).value),
    cozyDelegateCommand := Seq(
      "cozy", s"--compatibility-catalog=${cozyRuntimeCatalogSource((root / baseDirectory).value).getAbsolutePath}"
    ),
    resolvers := (root / resolvers).value,
    libraryDependencies ++= Seq(
      "org.goldenport" %% "goldenport-cncf" % cncfVersion,
      "org.simplemodeling" %% "simplemodeling-model" % simpleModelingModelVersion,
      "io.circe" %% "circe-generic" % "0.14.3",
      "io.circe" %% "circe-parser" % "0.14.3",
      "org.scalatest" %% "scalatest" % "3.2.19" % Test
    ),
    Compile / unmanagedSources ++= {
      val shared = baseDirectory.value.getParentFile / "src" / "main" / "scala" / "salesorder" / "application"
      Seq(shared / "SalesOrderCommands.scala", shared / "SalesOrderReads.scala")
    },
    Compile / sourceGenerators := Seq(Def.task {
      val base = baseDirectory.value
      val original = IO.read(base.getParentFile / "sales-order.cml")
      def replaceOne(source: String, before: String, after: String): String = {
        val at = source.indexOf(before)
        if (at < 0 || source.indexOf(before, at + before.length) >= 0)
          sys.error(s"SalesOrder v2 variant expected exactly one declaration: $before")
        source.substring(0, at) + after + source.substring(at + before.length)
      }
      def fragment(name: String): String = IO.read(base / (name + ".cml.inc")) + "\n"
      val baseEntity = "# ENTITY\n\n## SimpleEntity\n\n### ATTRIBUTE\n\n| name | type | multiplicity |\n|------|------|--------------|\n| id | entityid | 1 |\n\n## SalesOrder\n\n### features\n\nextends = [\"SimpleEntity\"]"
      val embedded = replaceOne(original, "# ENTITY\n\n## SalesOrder", baseEntity)
      val entityAttributes = baseEntity + "\n\n### ATTRIBUTE\n\n| name | type | multiplicity |\n|------|------|--------------|\n"
      val noDuplicateId = replaceOne(embedded, entityAttributes + "| id | entityid | 1 |\n| orderNumber | string | 1 |", entityAttributes + "| orderNumber | string | 1 |")
      val commandInput = "## ChangeLineQuantity\n\n| name | type | multiplicity |\n|------|------|--------------|\n| orderId | entityid | 1 |\n| lineNo | int | 1 |\n| quantity | int | 1 |\n| observedRevision | long | 1 |"
      val eventInput = replaceOne(noDuplicateId, commandInput,
        commandInput + "\n| requestKey | string | 1 |")
      val views = replaceOne(eventInput, "- VIEWS :: SalesOrderSummaryView, SalesOrderDetailView",
        "- VIEWS :: SalesOrderSummaryView, SalesOrderDetailView, SalesOrderV2ListView, SalesOrderV2DetailView")
      val display = replaceOne(views, "- DISPLAY :: sales-order-detail", "- DISPLAY :: sales-order-v2-detail")
      val withViews = replaceOne(display, "\n# VALUE\n", "\n" + fragment("view") + "# VALUE\n")
      val withValues = replaceOne(withViews, "\n# RELATIONSHIP\n", "\n" + fragment("values") + "# RELATIONSHIP\n")
      val withQueries = replaceOne(withValues, "\n# SERVICE\n", "\n" + fragment("queries") + "# SERVICE\n")
      val withOperations = replaceOne(withQueries, "\n# EVENT\n", "\n" + fragment("operations") + "# EVENT\n")
      val logical = """# LOGICAL-UI
component = "SalesOrderCqrs"
producerId = "cozy-sales-order"
sourceId = "sales-order-cqrs-v2-embedded"
sourceRevision = "1"
v2Factory = "salesorder.display.Bindings.create"
v2BindingId = "orders"
v2ResourceType = "SalesOrder"
v2ListView = "SalesOrderV2ListView"
v2DetailView = "SalesOrderV2DetailView"
v2ListFields = ["SalesOrderV2Summary.id", "SalesOrderV2Summary.revision", "SalesOrderV2Summary.orderNumber", "SalesOrderV2Summary.total"]
v2DetailFields = ["SalesOrderV2Detail.id", "SalesOrderV2Detail.revision", "SalesOrderV2Detail.orderNumber", "SalesOrderV2Detail.total", "SalesOrderV2Detail.lines"]
v2GroupField = "lines"
v2GroupFields = ["SalesOrderV2Line.lineNo", "SalesOrderV2Line.quantity"]
v2LineKey = "lineNo"
v2ListAmount = "total"
v2DetailAmount = "total"
v2Quantity = "quantity"
v2Currency = "JPY"
v2Unit = "EA"
v2Locale = "ja-JP"
v2Action = "changeLineQuantity"

""" + fragment("display")
      val index = withOperations.indexOf("# LOGICAL-UI\n")
      if (index < 0 || withOperations.indexOf("# LOGICAL-UI\n", index + 1) >= 0)
        sys.error("SalesOrder v2 variant expected exactly one Logical UI declaration")
      val input = target.value / "sales-order-v2-derived.cml"
      IO.write(input, withOperations.substring(0, index) + logical)
      val output = (Compile / sourceManaged).value / "sales-order-v2"
      val metadata = target.value / "cozy"
      val identity = org.goldenport.cozy.CozyProjectIdentityContract
        .requireAdmitted(cozyProjectMetadata.value, scalaBinaryVersion.value)
      IO.delete(output)
      IO.delete(metadata)
      IO.createDirectory(output)
      (root / Compile / runner).value.run("cozy.Cozy", (root / Compile / fullClasspath).value.files,
        Seq("modeler-scala", input.getAbsolutePath, "--save", output.getAbsolutePath,
          "--component-namespace", identity.canonicalNamespace.getOrElse(sys.error("missing namespace")),
          "--component-id", identity.canonicalLocalId.getOrElse(sys.error("missing component id"))), streams.value.log).get
      IO.copyDirectory(output / "target" / "cozy", metadata)
      val sources = (output ** "*.scala").get
      if (sources.isEmpty) sys.error("SalesOrder v2 model generated no sources")
      sources
    }.taskValue),
    Compile / resourceGenerators := Seq(Def.task {
      val _ = (Compile / managedSources).value
      val output = (Compile / sourceManaged).value / "sales-order-v2"
      val spi = output / "target" / "scala-3.3.8" / "resource_managed" / "main" / "META-INF" / "services" /
        "org.goldenport.cncf.display.DisplayV2Provider"
      val sidecar = target.value / "cozy" / "statemachine-workflow-abi.json"
      if (!spi.isFile || !sidecar.isFile) sys.error("SalesOrder v2 generation omitted SPI or ABI metadata")
      val destination = (Compile / resourceManaged).value
      val service = destination / "META-INF" / "services" / spi.getName
      val abi = destination / "META-INF" / "cozy" / sidecar.getName
      IO.copyFile(spi, service)
      IO.copyFile(sidecar, abi)
      Seq(service, abi)
    }.taskValue),
    Test / fork := true,
    Test / javaOptions ++= {
      val car = cozyBuildCar.value
      val dependencies = (Compile / dependencyClasspath).value.files.filter(_.isFile)
      Seq(s"-Dsalesorder.v2.car=${car.getAbsolutePath}",
        s"-Dsalesorder.v2.dependencies=${dependencies.map(_.getAbsolutePath).mkString(java.io.File.pathSeparator)}") ++
        sys.props.get("salesorder.v2.cncf.sha256").toSeq.map(value => s"-Dsalesorder.v2.cncf.sha256=$value")
    }
  )

root / Test / test := (root / Test / test)
  .dependsOn(salesOrderCqrsFixture / Test / test, salesOrderDisplayV2Fixture / Test / test).value

Compile / scalafix / unmanagedSources := (Compile / unmanagedSources).value
Compile / scalafix / managedSources := Nil
addCommandAlias("fixCheck", "Compile / scalafix --check")

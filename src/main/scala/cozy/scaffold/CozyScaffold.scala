package cozy.scaffold

import org.goldenport.RAISE
import org.goldenport.value._
import cozy.config.CozyProjectYamlConfig
import cozy.runtime.{CozyCliArgs, CozyRuntime}
import org.goldenport.kaleidox.{Config => KaleidoxConfig, Model => KaleidoxModel}
import org.goldenport.cli.spec
import java.io.IOException
import java.net.URI
import java.nio.charset.{CharacterCodingException, StandardCharsets}
import java.nio.file.{Files, InvalidPathException, LinkOption, Path, Paths}
import java.text.Normalizer
import java.util.Locale
import scala.util.Try
import scala.collection.JavaConverters._

/*
 * @since   May. 20, 2026
 *  version May. 25, 2026
 *  version Jun. 27, 2026
 *  version Jul. 29, 2026
 * @version Aug. 26, 2026
 * @author  ASAMI, Tomoharu
 */
private[cozy] object CozyScaffold {
  private val _default_sbt_version = org.simplemodeling.cozy.BuildInfo.scaffoldSbtVersion
  private val _default_sbt_cozy_version = org.simplemodeling.cozy.BuildInfo.sbtCozyVersion
  private val _default_scaffold_version = org.simplemodeling.cozy.BuildInfo.scaffoldInitialVersion
  private val _default_scala_version = org.simplemodeling.cozy.BuildInfo.scaffoldScalaVersion
  private val _default_cozy_version = org.simplemodeling.cozy.BuildInfo.scaffoldCozyVersion
  private val _default_textus_user_account_version =
    org.simplemodeling.cozy.BuildInfo.scaffoldTextusUserAccountVersion

  case class CarDependencyVersions(
    cncfVersion: String,
    simpleModelingModelVersion: String,
    cncfCollaboratorApiVersion: String
  )
  object CarDependencyVersions {
    def default: CarDependencyVersions = CarDependencyVersions(
      org.simplemodeling.cozy.BuildInfo.cncfVersion,
      org.simplemodeling.cozy.BuildInfo.simpleModelingModelVersion,
      org.simplemodeling.cozy.BuildInfo.cncfCollaboratorApiVersion
    )

    def default(config: CozyProjectYamlConfig.Config): CarDependencyVersions = {
      val d = default
      CarDependencyVersions(
        config.value("generation.versions.cncf").getOrElse(d.cncfVersion),
        config.value("generation.versions.simplemodeling_model").getOrElse(d.simpleModelingModelVersion),
        config.value("generation.versions.cncf_collaborator_api").getOrElse(d.cncfCollaboratorApiVersion)
      )
    }

    def isOption(p: String): Boolean =
      isInlineOption(p) || isFlagOption(p)

    def isInlineOption(p: String): Boolean =
      false

    def isFlagOption(p: String): Boolean =
      p == "--cncf-version" ||
      p == "--simplemodeling-model-version" ||
      p == "--cncf-collaborator-api-version"

    def create(args: List[String]): CarDependencyVersions = {
      create(args, CozyProjectYamlConfig.loadOperationDefaults(Paths.get(".").toAbsolutePath.normalize()))
    }

    def create(args: List[String], config: CozyProjectYamlConfig.Config): CarDependencyVersions = {
      val d = default(config)
      CarDependencyVersions(
        _option(args, "cncf-version").getOrElse(d.cncfVersion),
        _option(args, "simplemodeling-model-version").getOrElse(d.simpleModelingModelVersion),
        _option(args, "cncf-collaborator-api-version").getOrElse(d.cncfCollaboratorApiVersion)
      )
    }

    private def _option(args: List[String], key: String): Option[String] = {
      CozyCliArgs.parse(spec.Parameter.property(key))(args).property(key)
    }
  }

  sealed trait ProjectLayoutStyle
  object ProjectLayoutStyle {
    case object CarOnly extends ProjectLayoutStyle
    case object CarSar extends ProjectLayoutStyle

    def isOption(p: String): Boolean =
      isInlineOption(p) || isFlagOption(p)

    def isInlineOption(p: String): Boolean =
      false

    def isFlagOption(p: String): Boolean =
      p == "--style"

    def create(args: List[String]): ProjectLayoutStyle =
      _option(args).map {
        case "car" => CarOnly
        case "car-sar" => CarSar
        case other => RAISE.invalidArgumentFault(s"Unsupported project style: ${other}")
      }.getOrElse(CarOnly)

    private def _option(args: List[String]): Option[String] = {
      CozyCliArgs.parse(spec.Parameter.property("style"))(args).property("style")
    }
  }

  sealed trait ProjectFilePolicy {
    def isSkip: Boolean = this == ProjectFilePolicy.Skip
  }
  object ProjectFilePolicy {
    case object Default extends ProjectFilePolicy
    case object Skip extends ProjectFilePolicy
    case object Overwrite extends ProjectFilePolicy

    def isPolicyOption(p: String): Boolean =
      isInlineOption(p) || isFlagOption(p)

    def isFlagOption(p: String): Boolean =
      p == "--no-project-files" ||
      p == "--no-scaffold-files" ||
      p == "--overwrite-project-files" ||
      p == "--force-project-files"

    def isInlineOption(p: String): Boolean =
      false

    def create(args: List[String]): ProjectFilePolicy =
      if (args.exists(x => x == "--no-project-files" || x == "--no-scaffold-files"))
        Skip
      else if (args.exists(x => x == "--overwrite-project-files" || x == "--force-project-files"))
        Overwrite
      else
        Default
  }

  final case class CarScaffoldConfig(
    componentName: String,
    serviceName: String,
    entityName: String,
    commandOperationName: String,
    queryOperationName: String,
    packageName: String,
    artifactName: String,
    organization: String,
    version: String,
    boundedContext: String,
    domain: String,
    gitignore: Boolean,
    readme: Boolean,
    tests: Boolean,
    mcpReadyService: Boolean = false
  ) {
    def componentClassStem: String = componentName
    def serviceClassStem: String = serviceName
    def entityClassStem: String = entityName
    def commandOperationClassStem: String = commandOperationName
    def queryOperationClassStem: String = queryOperationName
    def commandOperationMethodName: String = CarScaffoldConfig._lower_camel(commandOperationName)
    def queryOperationMethodName: String = CarScaffoldConfig._lower_camel(queryOperationName)

    def serviceSlug: String = CarScaffoldConfig.kebab(serviceName)
    def entitySlug: String = CarScaffoldConfig.kebab(entityName)
    def commandOperationSlug: String = CarScaffoldConfig.kebab(commandOperationName)
    def queryOperationSlug: String = CarScaffoldConfig.kebab(queryOperationName)
    def modelFileName: String =
      if (isDefault) "sample.cml" else s"${artifactName}.cml"

    def scalaPackageDir(root: String): Path =
      packageName.split("\\.").foldLeft(Paths.get(root))((z, x) => z.resolve(x))

    def serviceLoaderClassName: String =
      s"${packageName}.impl.ComponentFactory"

    def isDefault: Boolean =
      componentName == "Sample" &&
      serviceName == "Notice" &&
      entityName == "Notice" &&
      commandOperationName == "PostNotice" &&
      queryOperationName == "SearchNotices" &&
      packageName == "domain" &&
      artifactName == "sample" &&
      organization == "com.example" &&
      version == _default_scaffold_version &&
      boundedContext == "default" &&
      domain == "default"
  }
  object CarScaffoldConfig {
    private def _lower_camel(value: String): String =
      value.headOption.map(_.toLower).fold(value)(x => s"$x${value.drop(1)}")

    private val _value_options = Set(
      "component",
      "service-name",
      "entity",
      "entity-name",
      "command-operation",
      "query-operation",
      "package",
      "name",
      "organization",
      "version",
      "bounded-context",
      "domain"
    )
    private val _switch_options = Set("gitignore", "readme", "tests", "mcp-ready-service")

    def isFlagOption(p: String): Boolean =
      _value_options.exists(x => p == s"--${x}")

    def isInlineOption(p: String): Boolean =
      false

    def isSwitchOption(p: String): Boolean =
      _switch_options.exists(x => p == s"--${x}")

    def create(
      args: List[String],
      save: Path,
      style: ProjectLayoutStyle = ProjectLayoutStyle.CarOnly
    ): CarScaffoldConfig = {
      val component = _option(args, "component").map(_class_name).getOrElse("Sample")
      val service = _option(args, "service-name").map(_class_name).getOrElse("Notice")
      val entity = _option(args, "entity").orElse(_option(args, "entity-name")).map(_class_name).getOrElse("Notice")
      val commandoperation = _option(args, "command-operation").map(_class_name).getOrElse("PostNotice")
      val queryoperation = _option(args, "query-operation").map(_class_name).getOrElse("SearchNotices")
      val artifact = _option(args, "name").orElse {
        if (component != "Sample")
          Some(_kebab(component))
        else
          style match {
            case ProjectLayoutStyle.CarOnly => Some("sample")
            case ProjectLayoutStyle.CarSar => Some(appNameFromPath(save))
          }
      }.getOrElse("sample")
      CarScaffoldConfig(
        component,
        service,
        entity,
        commandoperation,
        queryoperation,
        _option(args, "package").getOrElse("domain"),
        artifact,
        _option(args, "organization").getOrElse("com.example"),
        _option(args, "version").getOrElse(_default_scaffold_version),
        _option(args, "bounded-context").getOrElse("default"),
        _option(args, "domain").getOrElse("default"),
        args.contains("--gitignore"),
        args.contains("--readme"),
        args.contains("--tests"),
        args.contains("--mcp-ready-service")
      )
    }

    private def _option(args: List[String], key: String): Option[String] = {
      CozyCliArgs.parse(spec.Parameter.property(key))(args).property(key)
    }

    private def _class_name(p: String): String =
      p.split("[^A-Za-z0-9]+").toVector.filter(_.nonEmpty).map { x =>
        x.head.toUpper + x.drop(1)
      }.mkString match {
        case "" => "Sample"
        case x => x
      }

    private[scaffold] def kebab(p: String): String =
      p.replaceAll("([a-z0-9])([A-Z])", "$1-$2").toLowerCase(java.util.Locale.ROOT)

    private def _kebab(p: String): String =
      kebab(p)
  }

  final case class ComponentInitConfig(
    save: Path,
    style: ProjectLayoutStyle,
    scaffold: CarScaffoldConfig,
    displayName: String,
    private[cozy] val projectidentity: Option[CozyProjectYamlConfig.ProjectIdentity] = None
  )
  object ComponentInitConfig {
    def unapply(config: ComponentInitConfig): Option[(Path, ProjectLayoutStyle, CarScaffoldConfig, String)] =
      Some((config.save, config.style, config.scaffold, config.displayName))

    def create(args: List[String]): ComponentInitConfig = {
      val save = savePath(args)
      createWithModel(args, save, None, loadConfig(args)._2)
    }

    private[CozyScaffold] def createWithModel(
      args: List[String],
      save: Path,
      modelIdentity: => Option[CozyProjectYamlConfig.ProjectIdentity],
      config: CozyProjectYamlConfig.Config
    ): ComponentInitConfig = _create(args, save, modelIdentity, config)

    private[CozyScaffold] def savePath(args: List[String]): Path =
      _path_option(args, "save").getOrElse {
        RAISE.invalidArgumentFault("Missing --save for init component")
      }

    private[CozyScaffold] def loadConfig(args: List[String]): (Option[Path], CozyProjectYamlConfig.Config) = {
      val path = _path_option(args, "config")
      val config = path.fold(CozyProjectYamlConfig.Config.empty) { file =>
        if (!Files.isRegularFile(file))
          RAISE.invalidArgumentFault(s"Config file not found: $file")
        CozyProjectYamlConfig.load(file)
      }
      path -> config
    }

    private def _create(
      args: List[String],
      save: Path,
      modelidentity: => Option[CozyProjectYamlConfig.ProjectIdentity],
      config: CozyProjectYamlConfig.Config
    ): ComponentInitConfig = {
      val kind = _option(args, "kind").
        orElse(config.value("project.component.kind")).
        orElse(config.value("project.kind")).
        getOrElse("car")
      val style = kind match {
        case "car" => ProjectLayoutStyle.CarOnly
        case "car-sar" => ProjectLayoutStyle.CarSar
        case other => RAISE.invalidArgumentFault(s"Unsupported component init kind: ${other}")
      }
      val projectidentity = config.projectIdentity match {
        case Right(identity) => identity.orElse {
          if (_has_cli_identity(args) || _legacy_config_identity_keys.exists(config.value(_).nonEmpty)) None
          else modelidentity
        }
        case Left(error) => RAISE.invalidArgumentFault(error.toString)
      }
      val artifact = projectidentity.map(_.projection.mavenArtifactId()).getOrElse {
        _option(args, "name").
          orElse(config.value("project.name")).
          getOrElse {
            val rawcomponent = _option(args, "component-name").
              orElse(_option(args, "component")).
              orElse(config.value("project.component.name")).
              getOrElse("Sample")
            _kebab(_class_name(rawcomponent))
          }
      }
      val rawcomponent = _option(args, "component-name").
        orElse(_option(args, "component")).
        orElse(config.value("cml.component.name")).
        orElse(config.value("cml.component.className")).
        orElse(config.value("project.component.className")).
        orElse(config.value("project.component.name")).
        getOrElse(artifact)
      val component = projectidentity.map(_.localId.value()).getOrElse(_class_name(rawcomponent))
      val service = _option(args, "service-name").
        orElse(config.value("cml.service.name")).
        map(_class_name).
        getOrElse("Notice")
      val entity = _option(args, "entity").
        orElse(_option(args, "entity-name")).
        orElse(config.value("cml.entity.name")).
        map(_class_name).
        getOrElse("Notice")
      val commandoperation = _option(args, "command-operation").
        orElse(config.value("cml.operation.command")).
        map(_class_name).
        getOrElse("PostNotice")
      val queryoperation = _option(args, "query-operation").
        orElse(config.value("cml.operation.query")).
        map(_class_name).
        getOrElse("SearchNotices")
      val packagename = projectidentity.map(_.projection.jvmPackage()).getOrElse {
        _option(args, "package").
          orElse(config.value("cml.package")).
          orElse(config.value("project.scalaPackage")).
          orElse(config.value("project.package")).
          getOrElse("domain")
      }
      val organization = projectidentity.map(_.projection.mavenGroupId()).getOrElse {
        _option(args, "organization").
          orElse(config.value("project.organization")).
          getOrElse("com.example")
      }
      val version = _option(args, "version").
        orElse(config.value("project.component.version")).
        orElse(config.value("project.version")).
        getOrElse(_default_scaffold_version)
      val displayname = _option(args, "display-name").
        orElse(config.value("project.component.displayName")).
        orElse(config.value("project.title")).
        getOrElse(_display_name(artifact))
      val boundedcontext = _option(args, "bounded-context").
        orElse(config.value("project.boundedContext")).
        getOrElse("default")
      val domain = _option(args, "domain").
        orElse(config.value("project.domain")).
        getOrElse("default")
      val scaffold = CarScaffoldConfig(
        component,
        service,
        entity,
        commandoperation,
        queryoperation,
        packagename,
        artifact,
        organization,
        version,
        boundedcontext,
        domain,
        args.contains("--gitignore") || config.boolean("project.scaffold.gitignore").getOrElse(false),
        args.contains("--readme") || config.boolean("project.scaffold.readme").getOrElse(false),
        args.contains("--tests") || config.boolean("project.scaffold.tests").getOrElse(false),
        args.contains("--mcp-ready-service") || config.boolean("cml.service.mcpReady").getOrElse(false)
      )
      ComponentInitConfig(save, style, scaffold, displayname, projectidentity)
    }

    private def _option(args: List[String], key: String): Option[String] = {
      CozyCliArgs.parse(spec.Parameter.property(key))(args).property(key)
    }

    private def _path_option(args: List[String], key: String): Option[Path] =
      CozyCliArgs.parse(spec.Parameter.propertyFileOption(key))(args).pathProperty(key)

    private def _class_name(p: String): String =
      p.split("[^A-Za-z0-9]+").toVector.filter(_.nonEmpty).map { x =>
        x.head.toUpper + x.drop(1)
      }.mkString match {
        case "" => "Sample"
        case x => x
      }

    private def _kebab(p: String): String =
      p.replaceAll("([a-z0-9])([A-Z])", "$1-$2").toLowerCase(java.util.Locale.ROOT)

    private def _display_name(p: String): String =
      p.split("[^A-Za-z0-9]+").toVector.filter(_.nonEmpty).map { x =>
        x.head.toUpper + x.drop(1)
      }.mkString(" ") match {
        case "" => "Sample"
        case x => x
      }
  }

  sealed trait ModelSelection
  object ModelSelection {
    case object Sample extends ModelSelection
    final case class SuppliedCml(source: Path) extends ModelSelection
    final case class Legacy(source: Path, arguments: List[String]) extends ModelSelection
  }

  final case class ComponentScaffoldRequest(
    init: ComponentInitConfig,
    policy: ProjectFilePolicy,
    versions: CarDependencyVersions,
    model: ModelSelection,
    phase: Option[Path] = None,
    checklist: Option[Path] = None,
    aiBundle: Option[CozyScaffoldAiBundle.Selection] = None
  )

  private final case class ScaffoldFile(path: Path, content: String, executable: Boolean = false)
  private final case class ScaffoldWrite(file: ScaffoldFile, destination: Option[Path])

  private val _cli_identity_keys = Set("--name", "--component", "--component-name", "--organization", "--package")
  private val _legacy_config_identity_keys = Vector(
    "project.name", "project.component.name", "project.component.className", "project.organization",
    "project.scalaPackage", "project.package", "cml.package", "cml.component.name", "cml.component.className"
  )

  private def _has_cli_identity(args: List[String]): Boolean =
    args.exists(arg => _cli_identity_keys.contains(arg.takeWhile(_ != '=')))

  def initRequest(args: List[String]): ComponentScaffoldRequest = {
    val ai = CozyScaffoldAiBundle.requested(args)
    val policy = ProjectFilePolicy.create(args)
    val model = _explicit_model(args) match {
      case Some(source) =>
        if (!isCmlSource(source))
          RAISE.invalidArgumentFault(s"--model requires a .cml file: $source")
        ModelSelection.SuppliedCml(source)
      case None => ModelSelection.Sample
    }
    val save = ComponentInitConfig.savePath(args)
    val (configpath, config) = ComponentInitConfig.loadConfig(args)
    val init = ComponentInitConfig.createWithModel(args, save, _model_identity(model), config)
    val bundle = if (ai && !policy.isSkip) Some(CozyScaffoldAiBundle.select(args, configpath, config)) else None
    ComponentScaffoldRequest(init, policy, CarDependencyVersions.create(args), model,
      _explicit_path(args, "phase"), _explicit_path(args, "checklist"), bundle)
  }

  def isCmlSource(source: Path): Boolean =
    Option(source.getFileName).exists(_.toString.endsWith(".cml"))

  def initialize(
    request: ComponentScaffoldRequest,
    generateLegacy: (List[String], Path) => Unit
  ): Unit = {
    val init = request.init
    val component = init.style match {
      case ProjectLayoutStyle.CarOnly => init.save
      case ProjectLayoutStyle.CarSar => init.save.resolve("component")
    }
    val source = request.model match {
      case ModelSelection.Sample => None
      case ModelSelection.SuppliedCml(path) => Some(path)
      case ModelSelection.Legacy(path, _) => Some(path)
    }
    source.foreach(_require_model_source)
    val authoredmodel = request.model match {
      case ModelSelection.SuppliedCml(path) => Some(path -> init.save.resolve(path.getFileName))
      case _ => None
    }
    val documents = Vector(request.phase, request.checklist).flatten
    documents.foreach(_require_document_source)
    val authored = authoredmodel.toVector ++ documents.map(path => path -> init.save.resolve(path.getFileName))
    val selected = source.toVector ++ documents
    val destinations = authored.map(_._2.normalize())
    if (destinations.zipWithIndex.exists { case (path, index) =>
      destinations.take(index).exists(_paths_overlap(path, _))
    })
      RAISE.invalidArgumentFault("Authored inputs have conflicting destination names")
    val copies = authored.filter { case (input, path) =>
      _require_directory_path(init.save, path.getParent)
      if (_exists(path)) {
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))
          RAISE.invalidArgumentFault(s"Unsafe authored destination: $path")
        if (!Files.isSameFile(path, input) && Files.mismatch(path, input) != -1L)
          RAISE.invalidArgumentFault(s"Existing authored ${if (authoredmodel.exists(_._2 == path)) "model" else "document"} differs from the selected input: $path")
        false
      } else true
    }
    val files = if (request.policy.isSkip) Vector.empty else _scaffold_files(request, component, source, authoredmodel.map(_._2))
    if (!request.policy.isSkip)
      _require_directory_path(init.save, component.resolve("src/main/car"))
    val writes = files.map { file =>
      _require_generated_path(init.save, file.path, selected, destinations)
      val destination = _write_destination(file, request.policy)
      destination.foreach(_require_generated_path(init.save, _, selected, destinations))
      ScaffoldWrite(file, destination)
    }
    val writedestinations = writes.flatMap(_.destination.map(_.normalize()))
    val generated = files.map(_.path.normalize()) ++ writedestinations
    destinations.foreach { path =>
      if (generated.exists(_paths_overlap(path, _)) ||
          (!request.policy.isSkip && _portable_path(component.resolve("src/main/car")).startsWith(_portable_path(path))))
        RAISE.invalidArgumentFault(s"Authored destination conflicts with a scaffold path: $path")
    }
    val bundle = request.aiBundle.filterNot(_ => request.policy.isSkip).map { selection =>
      CozyScaffoldAiBundle.plan(selection, init.save, selected, destinations ++ generated,
        copies.map(_._2) ++ writedestinations ++ files.filter(_.executable).map(_.path),
        Vector(component.resolve("src/main/car")))
    }
    val inventory = if (request.policy.isSkip) Set.empty[Path]
    else (destinations ++ generated ++ bundle.toVector.flatMap(_.destinations)).toSet
    documents.foreach(path => _report_document_references(path, init.save.resolve(path.getFileName), inventory))
    request.model match {
      case ModelSelection.Legacy(path, arguments) =>
        _materialize_legacy(init.save, component, path, arguments, generateLegacy)
      case _ => ()
    }
    if (!request.policy.isSkip) {
      bundle.foreach(_.install())
      Files.createDirectories(component.resolve("src/main/car"))
      copies.foreach { case (input, path) => Files.copy(input, path) }
      writes.foreach(_write_scaffold_file)
    }
  }

  private def _scaffold_files(
    request: ComponentScaffoldRequest,
    component: Path,
    source: Option[Path],
    rootmodel: Option[Path]
  ): Vector[ScaffoldFile] = {
    val init = request.init
    val root = init.save
    val scaffold = init.scaffold
    val versions = request.versions
    val filename = rootmodel.map(_.getFileName.toString)
    val buildsbt = init.style match {
      case ProjectLayoutStyle.CarOnly => CozyScaffoldComponentTemplates.carBuildSbt(versions, scaffold, filename)
      case ProjectLayoutStyle.CarSar => CozyScaffoldComponentTemplates.carSarBuildSbt(scaffold, versions, filename)
    }
    val common = Vector(
      ScaffoldFile(root.resolve("build.sbt"), buildsbt),
      ScaffoldFile(root.resolve("project/build.properties"), s"sbt.version=${detectSbtVersion()}"),
      ScaffoldFile(root.resolve("project/plugins.sbt"), carPluginsSbt()),
      ScaffoldFile(root.resolve("project/ProjectYamlBuild.scala"), carProjectYamlBuildScala()),
      ScaffoldFile(component.resolve("src/main/web-inf/web.yaml"), carWebAppYaml(scaffold)),
      ScaffoldFile(component.resolve("src/main/web-inf/form.yaml"), carWebDescriptorYaml(source, scaffold)),
      ScaffoldFile(component.resolve("project.yaml"), carProjectYaml(init, versions))
    )
    val sample = if (rootmodel.nonEmpty) Vector.empty else {
      val content = source.map(Files.readString(_, StandardCharsets.UTF_8)).getOrElse {
        init.style match {
          case ProjectLayoutStyle.CarOnly => carSampleCml(scaffold)
          case ProjectLayoutStyle.CarSar => carSarSampleCml(scaffold)
        }
      }
      Vector(ScaffoldFile(component.resolve("src/main/cozy").resolve(scaffold.modelFileName), content))
    }
    val layout = init.style match {
      case ProjectLayoutStyle.CarOnly => _car_only_files(request, source.isEmpty, rootmodel.isEmpty)
      case ProjectLayoutStyle.CarSar => _car_sar_files(init)
    }
    if (source.nonEmpty)
      _require_directory_path(root, component.resolve("src/main/car"))
    common ++ sample ++ layout
  }

  private def _car_only_files(
    request: ComponentScaffoldRequest,
    insertfactory: Boolean,
    allowtests: Boolean
  ): Vector[ScaffoldFile] = {
    val root = request.init.save
    val scaffold = request.init.scaffold
    val files = Vector.newBuilder[ScaffoldFile]
    if (insertfactory) {
      val path = root.resolve(scaffold.scalaPackageDir("src/main/scala")).resolve("impl/ComponentFactory.scala")
      files += ScaffoldFile(path, carComponentFactorySource(scaffold))
    }
    if (scaffold.gitignore)
      files += ScaffoldFile(root.resolve(".gitignore"), carGitignore())
    if (scaffold.readme)
      files += ScaffoldFile(root.resolve("README.md"), carReadme(scaffold))
    if (scaffold.tests && allowtests) {
      val path = root.resolve(scaffold.scalaPackageDir("src/test/scala")).resolve("ComponentFactorySpec.scala")
      files += ScaffoldFile(path, carComponentFactorySpecSource(scaffold))
    }
    files ++= Vector(
      ScaffoldFile(root.resolve("bin/launcher"), carLauncherScript(), executable = true),
      ScaffoldFile(root.resolve("scripts/cncf-common.sh"), carCncfCommonScript(request.versions)),
      ScaffoldFile(root.resolve("scripts/update-runtime-classpath.sh"), carUpdateRuntimeClasspathScript(), executable = true),
      ScaffoldFile(root.resolve("scripts/run-server.sh"), carRunServerScript(), executable = true),
      ScaffoldFile(root.resolve("scripts/run-server-debug.sh"), carRunServerDebugScript(), executable = true)
    )
    files.result()
  }

  private def _car_sar_files(init: ComponentInitConfig): Vector[ScaffoldFile] = {
    val root = init.save
    val scaffold = init.scaffold
    Vector(
      ScaffoldFile(root.resolve("README.md"), carSarReadme(scaffold)),
      ScaffoldFile(root.resolve("component/src/main/resources/.keep"), ""),
      ScaffoldFile(root.resolve("component/src/test/scala/.keep"), ""),
      ScaffoldFile(root.resolve("subsystem/subsystem-descriptor.yaml"), carSarSubsystemDescriptorYaml(scaffold)),
      ScaffoldFile(root.resolve("subsystem/src/main/resources/.keep"), ""),
      ScaffoldFile(root.resolve("subsystem/src/test/scala/.keep"), ""),
      ScaffoldFile(root.resolve("repository.d/README.md"), carSarRepositoryDReadme(scaffold.artifactName)),
      ScaffoldFile(root.resolve("subsystem/scripts/README.md"), carSarScriptsReadme(scaffold.artifactName))
    )
  }

  private def _require_document_source(path: Path): Unit = {
    if (!Files.isRegularFile(path))
      RAISE.invalidArgumentFault(s"Document source must be a readable regular file: $path")
    try Files.newInputStream(path).close()
    catch {
      case _: IOException => RAISE.invalidArgumentFault(s"Document source cannot be read: $path")
    }
  }

  private def _portable_path(path: Path): Path = {
    val normalized = Normalizer.normalize(path.toAbsolutePath.normalize().toString, Normalizer.Form.NFD)
    val folded = normalized.toLowerCase(Locale.ROOT).toUpperCase(Locale.ROOT)
    Paths.get(Normalizer.normalize(folded, Normalizer.Form.NFD))
  }

  private[scaffold] def _paths_overlap(left: Path, right: Path): Boolean = {
    val first = _portable_path(left)
    val second = _portable_path(right)
    first.startsWith(second) || second.startsWith(first)
  }

  private def _require_generated_path(root: Path, path: Path, sources: Vector[Path], authored: Vector[Path]): Unit = {
    val normalized = path.normalize()
    if (!normalized.startsWith(root))
      RAISE.invalidArgumentFault(s"Scaffold destination is outside the application root: $path")
    _require_directory_path(root, normalized.getParent)
    if (authored.contains(normalized) ||
        (_exists(normalized) && (!Files.isRegularFile(normalized, LinkOption.NOFOLLOW_LINKS) ||
          (sources ++ authored.filter(_exists)).exists(Files.isSameFile(normalized, _)))))
      RAISE.invalidArgumentFault(s"Scaffold destination conflicts with an authored input: $path")
  }

  private def _report_document_references(source: Path, destination: Path, inventory: Set[Path]): Unit = {
    val lines = try Files.readAllLines(source, StandardCharsets.UTF_8).asScala.toVector
    catch {
      case _: CharacterCodingException =>
        Console.err.println(s"Cannot analyze references in $destination: document is not valid UTF-8")
        return
    }
    val targets = Vector.newBuilder[String]
    val visitor = new org.commonmark.node.AbstractVisitor {
      override def visit(node: org.commonmark.node.Link): Unit = {
        targets += node.getDestination
        visitChildren(node)
      }
      override def visit(node: org.commonmark.node.Image): Unit = {
        targets += node.getDestination
        visitChildren(node)
      }
      override def visit(node: org.commonmark.node.LinkReferenceDefinition): Unit = {
        targets += node.getDestination
      }
    }
    org.commonmark.parser.Parser.builder().build().parse(lines.mkString("\n")).accept(visitor)
    targets.result().distinct.foreach { target =>
      val lookup = target.takeWhile(c => c != '#' && c != '?')
      if (lookup.nonEmpty && !lookup.startsWith("/") && !lookup.matches("^[A-Za-z][A-Za-z0-9+.-]*:.*")) {
        val decoded = Try(Option(new URI(lookup.replace(" ", "%20")).getPath).getOrElse(lookup)).getOrElse(lookup)
        val resolved = Try(Paths.get(decoded)).toOption.filterNot(_.isAbsolute)
          .map(destination.getParent.resolve(_).normalize())
        if (!resolved.exists(path => inventory.contains(path) || Files.exists(path)))
          Console.err.println(s"Unresolved reference in $destination: $target")
      }
    }
  }

  private def _require_model_source(path: Path): Unit = {
    if (!Files.isRegularFile(path))
      RAISE.invalidArgumentFault(s"Model source must be a readable regular file: $path")
    try Files.newInputStream(path).close()
    catch {
      case _: IOException => RAISE.invalidArgumentFault(s"Model source cannot be read: $path")
    }
  }

  private def _exists(path: Path): Boolean = Files.exists(path, LinkOption.NOFOLLOW_LINKS)

  private def _require_directory_path(root: Path, path: Path): Unit = {
    if (_exists(path) &&
        (!Files.isDirectory(path) || (path.startsWith(root) && Files.isSymbolicLink(path))))
      RAISE.invalidArgumentFault(s"Scaffold destination needs a directory: $path")
    Option(path.getParent).foreach(_require_directory_path(root, _))
  }

  private def _require_scaffold_file(root: Path, destination: Path, source: Path): Unit = {
    val path = destination.normalize()
    if (!path.startsWith(root))
      RAISE.invalidArgumentFault(s"Scaffold destination is outside the application root: $path")
    _require_directory_path(root, path.getParent)
    if (_exists(path) && (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) || Files.isSameFile(path, source)))
      RAISE.invalidArgumentFault(s"Scaffold destination conflicts with an existing path or the selected model: $path")
  }

  private def _write_destination(file: ScaffoldFile, policy: ProjectFilePolicy): Option[Path] =
    if (policy == ProjectFilePolicy.Overwrite || !Files.exists(file.path)) Some(file.path)
    else if (Files.readString(file.path, StandardCharsets.UTF_8) == file.content) None
    else Some(file.path.resolveSibling(file.path.getFileName.toString + ".bak"))

  private def _write_scaffold_file(write: ScaffoldWrite): Unit = {
    write.destination.foreach { path =>
      Files.createDirectories(path.getParent)
      Files.writeString(path, write.file.content, StandardCharsets.UTF_8)
    }
    if (write.file.executable && Files.exists(write.file.path))
      write.file.path.toFile.setExecutable(true, false)
  }

  private def _materialize_legacy(
    root: Path,
    component: Path,
    source: Path,
    arguments: List[String],
    generate: (List[String], Path) => Unit
  ): Unit = {
    val work = Paths.get("target/cozy-scaffold").toAbsolutePath.normalize()
    Files.createDirectories(work)
    val staging = Files.createTempDirectory(work, "legacy-")
    try {
      generate(arguments, staging)
      val dox = source.getFileName.toString.endsWith(".dox")
      val stream = Files.walk(staging)
      val files = try stream.iterator.asScala.filter(Files.isRegularFile(_, LinkOption.NOFOLLOW_LINKS)).toVector
      finally stream.close()
      val copies = files.map(path => path -> staging.relativize(path)).collect {
        case (path, relative) if !relative.startsWith("target") && (dox || !relative.startsWith("src/main/scala")) =>
          path -> component.resolve(relative)
      }.filterNot { case (_, destination) => _exists(destination) }
      copies.foreach { case (_, destination) => _require_scaffold_file(root, destination, source) }
      copies.foreach { case (path, destination) =>
        Files.createDirectories(destination.getParent)
        Files.copy(path, destination)
      }
    } finally {
      val stream = Files.walk(staging)
      try stream.iterator.asScala.toVector.reverse.foreach(Files.deleteIfExists)
      finally stream.close()
    }
  }

  def carSbtProjectRequest(
    args: List[String],
    save: Path,
    model: ModelSelection
  ): ComponentScaffoldRequest = {
    val style = ProjectLayoutStyle.create(args)
    val identity = if (_has_cli_identity(args)) None else _model_identity(model)
    val legacy = CarScaffoldConfig.create(args, save, style)
    val scaffold = identity.fold(legacy) { selected =>
      val projection = selected.projection
      legacy.copy(
        componentName = selected.localId.value(),
        organization = projection.mavenGroupId(),
        artifactName = projection.mavenArtifactId(),
        packageName = projection.jvmPackage()
      )
    }
    val init = ComponentInitConfig(save, style, scaffold, scaffold.componentName, identity)
    ComponentScaffoldRequest(init, ProjectFilePolicy.create(args), CarDependencyVersions.create(args), model)
  }

  private def _explicit_model(args: List[String]): Option[Path] = _explicit_path(args, "model")

  private def _explicit_path(args: List[String], key: String): Option[Path] = {
    val option = "--" + key
    val values = args.zipWithIndex.collect {
      case (arg, _) if arg.startsWith(option + "=") => arg.drop(option.length + 1)
      case (arg, index) if arg == option => args.lift(index + 1).filterNot(_.startsWith("-")).getOrElse("")
    }
    values match {
      case Nil => None
      case value :: Nil if value.trim.nonEmpty =>
        try Some(CozyRuntime.cliPath(value))
        catch {
          case _: InvalidPathException => RAISE.invalidArgumentFault(s"Invalid $option path: $value")
        }
      case _ => RAISE.invalidArgumentFault(s"$option requires exactly one file path")
    }
  }

  private def _model_identity(model: ModelSelection): Option[CozyProjectYamlConfig.ProjectIdentity] =
    model match {
      case ModelSelection.SuppliedCml(source) =>
        _require_model_source(source)
        val parsed = KaleidoxModel.load(KaleidoxConfig.default, source.toFile)
        parsed.takeComponentSubsystemModel.components match {
          case Vector(component) =>
            val suffix = "." + component.name.toLowerCase(java.util.Locale.ROOT)
            component.packageName.filter(_.endsWith(suffix)).flatMap { name =>
              val candidate = CozyProjectYamlConfig.Config(
                Map("project.namespace" -> name.stripSuffix(suffix), "project.id" -> component.name), Map.empty
              )
              candidate.projectIdentity.toOption.flatten
            }
          case _ => None
        }
      case _ => None
    }

  private[cozy] def detectSbtVersion(): String = {
    val path = Paths.get("project/build.properties")
    if (Files.exists(path))
      Try(Files.readAllLines(path, StandardCharsets.UTF_8)).
        toOption.
        flatMap(_.toArray.collectFirst {
          case s: String if s.startsWith("sbt.version=") => s.substring("sbt.version=".length).trim
        }).
        filter(_.nonEmpty).
        getOrElse(_default_sbt_version)
    else
      _default_sbt_version
  }

  private[cozy] def appNameFromPath(path: Path): String = {
    val name = Option(path.getFileName).map(_.toString).getOrElse("sample")
    name.trim match {
      case "" => "sample"
      case x => x
    }
  }

  private[cozy] def carBuildSbt(): String =
    CozyScaffoldComponentTemplates.carBuildSbt(
      CarDependencyVersions.default,
      CarScaffoldConfig.create(Nil, Paths.get("sample"))
    )

  private[cozy] def carBuildSbt(
    versions: CarDependencyVersions,
    scaffold: CarScaffoldConfig
  ): String =
    CozyScaffoldComponentTemplates.carBuildSbt(versions, scaffold)

  private[cozy] def carProjectYamlBuildScala(): String =
    CozyScaffoldComponentTemplates.carProjectYamlBuildScala()

  private[cozy] def carProjectYaml(
    init: ComponentInitConfig,
    versions: CarDependencyVersions
  ): String =
    CozyScaffoldComponentTemplates.carProjectYaml(init, versions)

  private[cozy] def carSarBuildSbt(scaffold: CarScaffoldConfig, versions: CarDependencyVersions): String =
    CozyScaffoldComponentTemplates.carSarBuildSbt(scaffold, versions)

  private[cozy] def carSarReadme(scaffold: CarScaffoldConfig): String =
    CozyScaffoldComponentTemplates.carSarReadme(scaffold)

  private[cozy] def carSarSampleCml(scaffold: CarScaffoldConfig): String =
    CozyScaffoldComponentTemplates.carSarSampleCml(scaffold)

  private[cozy] def carSarSubsystemDescriptorYaml(scaffold: CarScaffoldConfig): String =
    CozyScaffoldComponentTemplates.carSarSubsystemDescriptorYaml(scaffold)

  private[cozy] def carSarRepositoryDReadme(appName: String): String =
    CozyScaffoldComponentTemplates.carSarRepositoryDReadme(appName)

  private[cozy] def carSarScriptsReadme(appName: String): String =
    CozyScaffoldComponentTemplates.carSarScriptsReadme(appName)

  private[cozy] def carPluginsSbt(): String =
    CozyScaffoldComponentTemplates.carPluginsSbt()

  private[cozy] def carSampleCml(scaffold: CarScaffoldConfig = CarScaffoldConfig.create(Nil, Paths.get("sample"))): String =
    CozyScaffoldComponentTemplates.carSampleCml(scaffold)

  private[cozy] def carWebDescriptorYaml(
    modelpath: Option[Path] = None,
    scaffold: CarScaffoldConfig = CarScaffoldConfig.create(Nil, Paths.get("sample"))
  ): String =
    CozyScaffoldComponentTemplates.carWebDescriptorYaml(modelpath, scaffold)

  private[cozy] def carWebAppYaml(
    scaffold: CarScaffoldConfig = CarScaffoldConfig.create(Nil, Paths.get("sample"))
  ): String =
    CozyScaffoldComponentTemplates.carWebAppYaml(scaffold)

  private[cozy] def carComponentFactorySource(
    scaffold: CarScaffoldConfig = CarScaffoldConfig.create(Nil, Paths.get("sample"))
  ): String =
    CozyScaffoldComponentTemplates.carComponentFactorySource(scaffold)

  private[cozy] def carGitignore(): String =
    CozyScaffoldComponentTemplates.carGitignore()

  private[cozy] def carReadme(scaffold: CarScaffoldConfig): String =
    CozyScaffoldComponentTemplates.carReadme(scaffold)

  private[cozy] def carComponentFactorySpecSource(scaffold: CarScaffoldConfig): String =
    CozyScaffoldComponentTemplates.carComponentFactorySpecSource(scaffold)

  private[cozy] def carCncfCommonScript(versions: CarDependencyVersions): String =
    CozyScaffoldRuntimeScriptTemplates.carCncfCommonScript(versions)

  private[cozy] def carUpdateRuntimeClasspathScript(): String =
    CozyScaffoldRuntimeScriptTemplates.carUpdateRuntimeClasspathScript()

  private[cozy] def carRunServerScript(): String =
    CozyScaffoldRuntimeScriptTemplates.carRunServerScript()

  private[cozy] def carRunServerDebugScript(): String =
    CozyScaffoldRuntimeScriptTemplates.carRunServerDebugScript()

  private[cozy] def carLauncherScript(): String =
    CozyScaffoldRuntimeScriptTemplates.carLauncherScript()
  private[cozy] val helpText: String = CozyHelpText._text

}

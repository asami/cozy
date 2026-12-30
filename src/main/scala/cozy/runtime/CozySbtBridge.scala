package cozy.runtime

import org.goldenport.RAISE
import org.goldenport.cli.spec
import cozy.Cozy
import cozy.compatibility.{
  CncfRuntimeDescriptorContract,
  GenerationCompatibilityBoundary
}
import cozy.modeler.GenerationProvenance
import cozy.archive.{ComponentApiDependencyResolver, ComponentApiJarPackager, ComponentReleaseSourceProjection, ComponentSourceArchiveProjection, CozyArchivePackager, CozyCarPublisher, CozyDevelopmentRuntimeManifest, CozySarPublisher, SubcomponentReleasePackaging}
import cozy.config.CozyProjectYamlConfig
import cozy.publication.{CozyPublicationCompiler, CozySampleDistributor, CozyWarehouseIndexer}
import cozy.video.CozyVideoPublisher
import play.api.libs.json._
import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path, Paths}

/*
 * @since   May. 20, 2026
 *  version Jun. 27, 2026
 *  version Aug.  8, 2026
 *  version Aug. 20, 2026
 *  version Sep. 28, 2026
 *  version Oct.  9, 2026
 * @version Nov. 19, 2026
 * @author  ASAMI, Tomoharu
 */
private[cozy] object CozySbtBridge {
  private val _sbt_project_dir_setting = "sbt.project_dir"

  def execute(args: List[String]): Unit =
    args match {
      case "v1" :: rest =>
        _execute_v1(rest)
      case "v2" :: rest =>
        CozyDevelopmentGeneration.execute(_required_path(rest, "request"))
      case "v3" :: rest =>
        CozyDevelopmentGeneration.executeV3(_required_path(rest, "request"))
      case _ =>
        RAISE.invalidArgumentFault("Missing sbt-bridge version. Expected: sbt-bridge v1 --request <file>")
    }

  private def _execute_v1(args: List[String]): Unit = {
    val requestpath = _required_path(args, "request")
    val request = _load_request(requestpath)
    request.action match {
      case "generate" =>
        _run_generation(request.arguments, request.settings)
      case "rebind-generation-provenance" =>
        _rebind_generation_provenance(request.arguments)
      case "aggregate-rebind-generation-provenance" =>
        _aggregate_rebind_generation_provenance(request.arguments)
      case "prepare-development-runtime-evidence" =>
        _prepare_development_runtime_evidence(request.arguments)
      case "write-component-source-archive" =>
        _write_component_source_archive(request.arguments)
      case "write-component-release-source" =>
        _write_component_release_source(request.arguments)
      case "package-car" =>
        CozyArchivePackager.buildCar(request.arguments.toList)
      case "component-api-jar" =>
        ComponentApiJarPackager.build(request.arguments.toList)
      case "resolve-component-api-dependencies" =>
        ComponentApiDependencyResolver.resolve(request.arguments.toList)
      case "package-sar" =>
        CozyArchivePackager.buildSar(request.arguments.toList)
      case "package-subcomponent-release" =>
        SubcomponentReleasePackaging.packageRelease(request.arguments.toList)
      case "publish-car" =>
        CozyCarPublisher.publish(request.arguments.toList)
      case "publish-sar" =>
        CozySarPublisher.publish(request.arguments.toList)
      case "publish-subcomponent-release" =>
        SubcomponentReleasePackaging.publishRelease(request.arguments.toList)
      case "publish-project" =>
        CozyPublicationCompiler.publish(request.arguments.toList)
      case "publish-video" =>
        CozyVideoPublisher.publish(request.arguments.toList)
      case "unpublish-project" =>
        CozyPublicationCompiler.unpublish(request.arguments.toList)
      case "distribute-samples" =>
        CozySampleDistributor.distribute(request.arguments.toList)
      case "index-warehouse" =>
        CozyWarehouseIndexer.index(request.arguments.toList)
      case other =>
        RAISE.invalidArgumentFault(s"Unsupported sbt-bridge v1 action: $other")
    }
  }

  private[cozy] def runDevelopmentGeneration(args: Vector[String], settings: Map[String, String]): Unit =
    _run_generation(args, settings)

  private def _run_generation(args: Vector[String], settings: Map[String, String]): Unit =
    args.toList match {
      case command :: rest =>
        command match {
          case "modeler-scala" =>
            val cozy = Cozy.build(Array.empty)
            _require_cncf_target(settings)
            val modelerargs = rest ++ _modeler_args(settings)
            val descriptorinvocation = command :: modelerargs
            CncfRuntimeDescriptorContract.requireValidInvocation(
              descriptorinvocation,
              "sbt-bridge"
            )
            val invocation =
              command :: (modelerargs ++ _generation_source_identity_args(modelerargs, settings))
            GenerationCompatibilityBoundary.requireValidInvocation(
              invocation,
              "sbt-bridge"
            )
            GenerationProvenance.requireValidInvocation(invocation, "sbt-bridge")
            cozy.executeDirect(invocation.toArray)
          case "modeler-scala-value" =>
            val cozy = Cozy.build(Array.empty)
            val modelerargs = rest ++ _library_modeler_args(settings)
            cozy.executeDirect((command :: modelerargs).toArray)
          case "car-sbt-project" =>
            val cozy = Cozy.build(Array.empty)
            val config = _generation_config(settings)
            val invocation = command :: (rest ++ _version_args(config))
            GenerationCompatibilityBoundary.requireValidInvocation(
              invocation,
              "sbt-bridge"
            )
            CncfRuntimeDescriptorContract.requireValidInvocation(invocation, "sbt-bridge")
            cozy.executeDirect(invocation.toArray)
          case other =>
            RAISE.invalidArgumentFault(s"Unsupported sbt-bridge generation command: $other")
        }
      case Nil =>
        RAISE.invalidArgumentFault("Missing sbt-bridge generation arguments")
    }

  private def _rebind_generation_provenance(args: Vector[String]): Unit = {
    val delegatedprovenance = _required_path(args.toList, "delegated-provenance")
    val delegatedoutputroot = _required_path(args.toList, "delegated-output-root")
    val projectroot = _required_path(args.toList, "project-root")
    GenerationProvenance.rebindForPackaging(
      delegatedProvenancePath = delegatedprovenance,
      delegatedOutputRoot = delegatedoutputroot,
      projectRoot = projectroot
    )
  }

  private def _aggregate_rebind_generation_provenance(args: Vector[String]): Unit = {
    val delegatedinputs = _aggregate_delegated_inputs(
      _required_value(args.toList, "delegated-inputs-json")
    )
    val projectroot = _required_path(args.toList, "project-root")
    GenerationProvenance.aggregateForPackaging(
      delegatedInputs = delegatedinputs,
      projectRoot = projectroot
    )
  }

  private def _aggregate_delegated_inputs(value: String): Vector[GenerationProvenance.DelegatedInput] = {
    val json = try Json.parse(value)
    catch { case _: Throwable => _invalid_delegated_inputs("invalid JSON") }
    json match {
      case JsArray(values) if values.nonEmpty =>
        values.zipWithIndex.map { case (entry, index) =>
          _aggregate_delegated_input(entry, index)
        }.toVector
      case JsArray(_) =>
        _invalid_delegated_inputs("the array is empty")
      case _ =>
        _invalid_delegated_inputs("the value is not a JSON array")
    }
  }

  private def _aggregate_delegated_input(
    entry: JsValue,
    index: Int
  ): GenerationProvenance.DelegatedInput =
    entry match {
      case JsObject(fields) =>
        val values = fields.toMap
        val expected = Set("delegatedProvenance", "delegatedOutputRoot")
        if (values.keySet != expected)
          _invalid_delegated_inputs(
            s"element $index must contain exactly delegatedProvenance and delegatedOutputRoot"
          )
        GenerationProvenance.DelegatedInput(
          _aggregate_delegated_path(values, "delegatedProvenance", index),
          _aggregate_delegated_path(values, "delegatedOutputRoot", index)
        )
      case _ =>
        _invalid_delegated_inputs(s"element $index is not an object")
    }

  private def _aggregate_delegated_path(
    values: Map[String, JsValue],
    key: String,
    index: Int
  ): Path = {
    val path = values.get(key).flatMap(_.asOpt[String]).map(_.trim).filter(_.nonEmpty).
      getOrElse(_invalid_delegated_inputs(s"element $index has no non-empty $key string"))
    try Paths.get(path).toAbsolutePath.normalize()
    catch {
      case _: Throwable =>
        _invalid_delegated_inputs(s"element $index has an invalid $key path")
    }
  }

  private def _invalid_delegated_inputs(detail: String): Nothing =
    RAISE.invalidArgumentFault(
      s"Invalid --delegated-inputs-json: $detail. Expected a non-empty JSON array of exact {delegatedProvenance, delegatedOutputRoot} objects."
    )

  private def _prepare_development_runtime_evidence(args: Vector[String]): Unit =
    CozyDevelopmentRuntimeManifest.write(
      projectRoot = _required_path(args.toList, "project-dir"),
      runtimeClasspathFile = _required_path(args.toList, "runtime-classpath-file"),
      output = _required_path(args.toList, "save"),
      cmlSourceDir = _path(args.toList, "cml-source-dir")
    )

  private def _write_component_source_archive(args: Vector[String]): Unit =
    ComponentSourceArchiveProjection.write(
      projectRoot = _required_path(args.toList, "project-dir"),
      output = _required_path(args.toList, "save")
    )

  private def _write_component_release_source(args: Vector[String]): Unit = {
    val policy = ComponentReleaseSourceProjection.policy(
      _required_value(args.toList, "mode"),
      _required_value(args.toList, "license")
    )
    val projectroot = _required_path(args.toList, "project-dir")
    val output = _required_path(args.toList, "save")
    if (_option(args.toList, "verify-existing").contains("true"))
      ComponentReleaseSourceProjection.verify(output, projectroot, policy)
    else {
      val evidence = _release_source_build_evidence(args.toList)
      val mainsources = _json_paths(args.toList, "managed-main-sources")
      val mainroots = _json_paths(args.toList, "managed-main-roots")
      val testsources = _json_paths(args.toList, "managed-test-sources")
      val testroots = _json_paths(args.toList, "managed-test-roots")
      ComponentReleaseSourceProjection.stage(
        projectroot,
        output,
        policy,
        mainsources,
        mainroots,
        testsources,
        testroots,
        evidence
      )
    }
  }

  private def _release_source_build_evidence(args: List[String]): ComponentReleaseSourceProjection.BuildEvidence = {
    val json = _option(args, "build-evidence").map { value =>
      try Json.parse(value).as[JsObject]
      catch { case _: Throwable => RAISE.invalidArgumentFault("Invalid release-source build evidence JSON") }
    }.getOrElse(RAISE.invalidArgumentFault("Missing --build-evidence"))
    def _values_(key: String): Vector[String] =
      (json \ key).asOpt[Vector[String]].getOrElse(
        RAISE.invalidArgumentFault(s"Release-source build evidence is missing $key")
      )
    ComponentReleaseSourceProjection.BuildEvidence(
      _values_("compileScalacOptions"),
      _values_("testScalacOptions"),
      _values_("dependencies"),
      _values_("generators")
    )
  }

  private def _json_paths(args: List[String], key: String): Vector[Path] =
    _option(args, key).map { value =>
      try Json.parse(value).as[Vector[String]].map(path => Paths.get(path).toAbsolutePath.normalize())
      catch { case _: Throwable => RAISE.invalidArgumentFault(s"Invalid release-source $key JSON") }
    }.getOrElse(Vector.empty)

  private def _generation_config(settings: Map[String, String]): CozyProjectYamlConfig.Config = {
    val projectdir = settings.get(_sbt_project_dir_setting).
      map(x => Paths.get(x).toAbsolutePath.normalize()).
      getOrElse(Paths.get(".").toAbsolutePath.normalize())
    val generationsettings = settings - _sbt_project_dir_setting
    val defaultfiles = CozyProjectYamlConfig.operationDefaultFiles(projectdir)
    val globalconfigdir = Option(System.getProperty("user.home")).
      map(path => Paths.get(path).toAbsolutePath.normalize().resolve(".cozy"))
    _generation_config(
      generationsettings,
      defaultfiles,
      globalconfigdir,
      CozyProjectYamlConfig.loadProjectMetadata(projectdir)
    )
  }

  private def _generation_config(
    generationsettings: Map[String, String],
    defaultfiles: Vector[Path],
    globalconfigdir: Option[Path]
  ): CozyProjectYamlConfig.Config =
    _generation_config(
      generationsettings,
      defaultfiles,
      globalconfigdir,
      CozyProjectYamlConfig.Config.empty
    )

  private def _generation_config(
    generationsettings: Map[String, String],
    defaultfiles: Vector[Path],
    globalconfigdir: Option[Path],
    projectmetadata: CozyProjectYamlConfig.Config
  ): CozyProjectYamlConfig.Config = {
    val projectconfig = defaultfiles.
      filterNot(file => globalconfigdir.contains(file.getParent)).
      foldLeft(projectmetadata) { (config, file) =>
        config.merge(CozyProjectYamlConfig.load(file))
      }
    val bridgeconfig = CozyProjectYamlConfig.Config(generationsettings, Map.empty)
    _require_generation_config_agreement(projectconfig, bridgeconfig)
    projectconfig.merge(bridgeconfig)
  }

  private def _require_generation_config_agreement(
    projectconfig: CozyProjectYamlConfig.Config,
    bridgeconfig: CozyProjectYamlConfig.Config
  ): Unit =
    Vector(
      "generation.versions.cncf",
      "generation.versions.cozy",
      "generation.target",
      "runtime.cncf.descriptor"
    ).foreach { key =>
      CncfRuntimeDescriptorContract.requireConsistentSourceValues(
        "sbt-bridge",
        key,
        Vector(
          projectconfig.value(key).map("project" -> _),
          bridgeconfig.value(key).map("owning-build-bridge" -> _)
        ).flatten
      )
    }

  private def _version_args(config: CozyProjectYamlConfig.Config): List[String] = {
    val versions = Cozy.CarDependencyVersions.create(Nil, config)
    val base = List(
      "--cncf-version", versions.cncfVersion,
      "--cozy-generator-version",
      config.value("generation.versions.cozy").
        getOrElse(org.simplemodeling.cozy.BuildInfo.version),
      "--simplemodeling-model-version", versions.simpleModelingModelVersion,
      "--cncf-collaborator-api-version", versions.cncfCollaboratorApiVersion
    )
    config.value("runtime.cncf.descriptor").map { path =>
      base ++ List("--cncf-runtime-descriptor", path)
    }.getOrElse(base)
  }

  private def _component_api_args(settings: Map[String, String]): List[String] =
    Vector(
      "component.namespace" -> "--component-namespace",
      "component.id" -> "--component-id",
      "component.display-name" -> "--component-display-name",
      "component.version" -> "--component-version"
    ).flatMap { case (key, option) =>
      settings.get(key).map(value => Vector(option, value)).getOrElse(Vector.empty)
    }.toList

  private def _modeler_args(settings: Map[String, String]): List[String] =
    _component_api_args(settings) ++ _version_args(_generation_config(settings))

  private def _library_modeler_args(settings: Map[String, String]): List[String] = {
    val config = _generation_config(settings)
    _require_library_target(config)
    val cozyversion = config.value("generation.versions.cozy").
      map(_.trim).
      filter(_.nonEmpty).
      getOrElse(RAISE.invalidArgumentFault(
        "LIBRARY_GENERATION_COZY_VERSION_REQUIRED: sbt-bridge requires generation.versions.cozy for library generation."
      ))
    if (cozyversion != org.simplemodeling.cozy.BuildInfo.version)
      RAISE.invalidArgumentFault(
        s"LIBRARY_GENERATION_COZY_VERSION_MISMATCH: requested=$cozyversion running=${org.simplemodeling.cozy.BuildInfo.version}."
      )
    _require_component_identity(settings)
    _component_api_args(settings) ++ List(
      "--generation-target", "library",
      "--cozy-generator-version", cozyversion
    )
  }

  private def _require_cncf_target(settings: Map[String, String]): Unit = {
    if (settings.get("generation.target").exists(_.trim.isEmpty))
      RAISE.invalidArgumentFault(
        "LIBRARY_GENERATION_INVALID_TARGET: generation.target requires cncf or library."
      )
    val config = _generation_config(settings)
    config.value("generation.target").map(_.trim).filter(_.nonEmpty) match {
      case None | Some("cncf") =>
      case Some("library") => RAISE.invalidArgumentFault(
        "LIBRARY_GENERATION_INVALID_COMMAND: generation.target=library requires modeler-scala-value."
      )
      case Some(value) => RAISE.invalidArgumentFault(
        s"LIBRARY_GENERATION_INVALID_TARGET: unsupported generation.target '$value'. Expected cncf or library."
      )
    }
  }

  private def _require_library_target(config: CozyProjectYamlConfig.Config): Unit = {
    val archiveproject = Vector("project.kind", "packaging.kind").flatMap(config.value).
      map(_.trim.toLowerCase(java.util.Locale.ROOT)).
      exists(value => value == "car" || value == "sar")
    if (archiveproject)
      RAISE.invalidArgumentFault(
        "LIBRARY_GENERATION_ARCHIVE_TARGET_REJECTED: CAR/SAR project configuration cannot use generation.target=library."
      )
    config.value("generation.target").map(_.trim).filter(_.nonEmpty) match {
      case Some("library") =>
      case None => RAISE.invalidArgumentFault(
        "LIBRARY_GENERATION_TARGET_REQUIRED: sbt-bridge library dispatch requires generation.target=library."
      )
      case Some(value) => RAISE.invalidArgumentFault(
        s"LIBRARY_GENERATION_INVALID_TARGET: library dispatch received generation.target '$value'."
      )
    }
    Vector(
      "generation.versions.cncf",
      "runtime.cncf.descriptor"
    ).find(config.values.contains).foreach { key =>
      RAISE.invalidArgumentFault(
        s"LIBRARY_GENERATION_RUNTIME_CONTRADICTION: $key is not permitted when generation.target=library."
      )
    }
  }

  private def _require_component_identity(settings: Map[String, String]): Unit =
    (settings.get("component.namespace").map(_.trim).filter(_.nonEmpty),
      settings.get("component.id").map(_.trim).filter(_.nonEmpty)) match {
      case (Some(_), Some(_)) =>
      case _ => RAISE.invalidArgumentFault(
        "LIBRARY_GENERATION_COMPONENT_IDENTITY_REQUIRED: library generation requires canonical component.namespace and component.id settings."
      )
    }

  private def _generation_source_identity_args(
    args: List[String],
    settings: Map[String, String]
  ): List[String] =
    if (_option(args, "generation-source-identity").nonEmpty)
      Nil
    else {
      val selected =
        _option(args, "cncf-runtime-descriptor").nonEmpty
      if (!selected)
        Nil
      else {
        val identity = settings.get("generation.source.identity").
          map(_.trim).
          filter(_.nonEmpty).
          getOrElse(_project_relative_source_identity(args, settings))
        List(
          "--generation-source-identity",
          GenerationProvenance.requireSourceIdentity(Some(identity), "sbt-bridge")
        )
      }
    }

  private def _project_relative_source_identity(
    args: List[String],
    settings: Map[String, String]
  ): String = {
    val projectdir = settings.get(_sbt_project_dir_setting).
      map(path => Paths.get(path).toAbsolutePath.normalize()).
      getOrElse(Paths.get(".").toAbsolutePath.normalize())
    val source = args.find(!_.startsWith("-")).
      map(path => Paths.get(path)).
      getOrElse(RAISE.invalidArgumentFault(
        "CNCF-aware generation requires a CML source before provenance can be recorded"
      ))
    val normalized =
      if (source.isAbsolute)
        source.toAbsolutePath.normalize()
      else
        projectdir.resolve(source).toAbsolutePath.normalize()
    if (!normalized.startsWith(projectdir))
      RAISE.invalidArgumentFault(
        "CNCF-aware generation outside the sbt project requires generation.source.identity"
      )
    projectdir.relativize(normalized).toString.replace(java.io.File.separatorChar, '/')
  }

  private def _option(args: List[String], name: String): Option[String] = {
    val inlineprefix = s"--$name="
    args.zipWithIndex.collectFirst {
      case (value, _) if value.startsWith(inlineprefix) =>
        value.drop(inlineprefix.length).trim
      case (value, index) if value == s"--$name" && index + 1 < args.length =>
        args(index + 1).trim
    }.filter(_.nonEmpty)
  }

  private[cozy] def _component_api_args_for_test(settings: Map[String, String]): List[String] =
    _component_api_args(settings)

  private[cozy] def _modeler_args_for_settings_for_test(settings: Map[String, String]): List[String] =
    _modeler_args(settings)

  private[cozy] def _library_modeler_args_for_settings_for_test(settings: Map[String, String]): List[String] =
    _library_modeler_args(settings)

  private[cozy] def _generation_source_identity_args_for_test(
    args: List[String],
    settings: Map[String, String]
  ): List[String] =
    _generation_source_identity_args(args, settings)

  private[cozy] def _version_args_for_test(settings: Map[String, String], projectdir: Path): List[String] =
    _version_args(_generation_config(settings + (_sbt_project_dir_setting -> projectdir.toString)))

  private[cozy] def _version_args_for_settings_for_test(settings: Map[String, String]): List[String] =
    _version_args(_generation_config(settings))

  private[cozy] def _version_args_for_default_files_for_test(
    settings: Map[String, String],
    defaultfiles: Vector[Path],
    globalconfigdirectory: Path
  ): List[String] =
    _version_args(_generation_config(
      settings,
      defaultfiles,
      Some(globalconfigdirectory.toAbsolutePath.normalize())
    ))

  private def _load_request(path: Path): BridgeRequest = {
    val text = Files.readString(path, StandardCharsets.UTF_8)
    _parse_request_json(text, Some(path))
  }

  private def _parse_request_json(text: String, path: Option[Path]): BridgeRequest =
    Json.parse(text).validate[BridgeRequest] match {
      case JsSuccess(request, _) =>
        if (request.version != "v1")
          RAISE.invalidArgumentFault(s"Unsupported sbt-bridge request version: ${request.version}")
        request
      case JsError(errors) =>
        val detail = errors.map { case (p, xs) => s"${p.toJsonString}: ${xs.map(_.message).mkString(", ")}" }.mkString("; ")
        val location = path.map(p => s"${p.toAbsolutePath.normalize()} ").getOrElse("")
        RAISE.invalidArgumentFault(s"Invalid sbt-bridge request file: ${location}(${detail})")
    }

  private def _required_path(args: List[String], key: String): Path =
    _path(args, key).getOrElse(RAISE.invalidArgumentFault(s"Missing --${key}"))

  private def _path(args: List[String], key: String): Option[Path] =
    CozyCliArgs.parse(spec.Parameter.propertyFileOption(key))(_normalize_property(args, key)).
      pathProperty(key)

  private def _required_value(args: List[String], key: String): String =
    _option(args, key).getOrElse(RAISE.invalidArgumentFault(s"Missing --${key}"))

  private def _normalize_property(args: List[String], key: String): List[String] = {
    val prefix = s"--$key="
    args.flatMap {
      case x if x.startsWith(prefix) =>
        List(s"--$key", x.drop(prefix.length))
      case x =>
        List(x)
    }
  }

  private[cozy] final case class BridgeRequestView(
    version: String,
    action: String,
    arguments: Vector[String],
    settings: Map[String, String]
  )

  private[cozy] def _load_request_for_test(path: Path): BridgeRequestView = {
    val req = _load_request(path)
    BridgeRequestView(req.version, req.action, req.arguments, req.settings)
  }

  private case class BridgeResponseEnvelope(
    version: String,
    status: String,
    mode: String,
    action: String,
    exitCode: Int,
    message: String
  )

  private[cozy] def _render_success_envelope_for_test(action: String): String =
    Json.prettyPrint(Json.toJson(BridgeResponseEnvelope("v1", "success", "process-exit", action, 0, "Bridge command completed successfully.")))

  private[cozy] def _render_error_envelope_for_test(action: String, message: String): String =
    Json.prettyPrint(Json.toJson(BridgeResponseEnvelope("v1", "error", "process-exit", action, 1, message)))

  private implicit val _bridge_response_envelope_format: Format[BridgeResponseEnvelope] = Json.format[BridgeResponseEnvelope]

  private case class BridgeRequest(
    version: String,
    action: String,
    arguments: Vector[String],
    settings: Map[String, String] = Map.empty
  )
  private implicit val _bridge_request_format: Format[BridgeRequest] = new Format[BridgeRequest] {
    def reads(json: JsValue): JsResult[BridgeRequest] =
      for {
        version <- (json \ "version").validate[String]
        action <- (json \ "action").validate[String]
        arguments <- (json \ "arguments").validate[Vector[String]]
        settings <- (json \ "settings").validateOpt[Map[String, String]]
      } yield BridgeRequest(version, action, arguments, settings.getOrElse(Map.empty))

    def writes(p: BridgeRequest): JsValue = Json.obj(
      "version" -> p.version,
      "action" -> p.action,
      "arguments" -> p.arguments,
      "settings" -> p.settings
    )
  }
}

import io.circe.Json
import java.nio.file.{Files, Paths}
import java.security.MessageDigest
import java.time.Instant
import java.util.Locale
import org.goldenport.Consequence
import org.goldenport.observation.Descriptor
import org.goldenport.cncf.component.{ComponentId, ComponentLocalFirstClassLoader}
import org.goldenport.cncf.config.RuntimeConfig
import org.goldenport.cncf.context.{Capability, ExecutionContext, Principal, PrincipalId, ScopeContext, SecurityContext, SessionContext, SubjectKind}
import org.goldenport.cncf.display.{DisplayV2Provider, PresentationContext, PresentationContextCodec, PresentationContextResolver, PresentationContextRuntime}
import org.goldenport.cncf.observability.ConclusionDiagnostics
import org.goldenport.cncf.subsystem.{GenericSubsystemComponentBinding, GenericSubsystemDescriptor, GenericSubsystemFactory}
import org.goldenport.cncf.testutil.RuntimeBindingAdmissionFixture
import org.goldenport.configuration.{Configuration, ConfigurationTrace, ConfigurationValue, ResolvedConfiguration}
import org.goldenport.protocol.{Property, Request}
import org.goldenport.protocol.operation.OperationResponse
import org.scalatest.GivenWhenThen
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.simplemodeling.model.datatype.EntityId
import salesorder.value.SalesOrderItem

final class SalesOrderDisplayV2CarSpec extends AnyWordSpec with Matchers with GivenWhenThen {
  "The generated SalesOrder Display v2 CAR" should {
    "read the persisted order, observe one command and refuse unauthorized access" in {
      Given("the generated CAR and the CNCF artifact selected for the fixture")
      val jar = Paths.get(classOf[DisplayV2Provider].getProtectionDomain.getCodeSource.getLocation.toURI)
      val dependencies = sys.props("salesorder.v2.dependencies").split(java.util.regex.Pattern.quote(java.io.File.pathSeparator)).toVector
        .filter(_.nonEmpty).map(Paths.get(_))
      val cncfjars = dependencies.filter(path => Files.isRegularFile(path) &&
        path.getFileName.toString.matches("goldenport-cncf_3(?:-[^/]+)?\\.jar"))
      withClue(s"Expected one CNCF runtime JAR in fixture dependencies: $cncfjars") {
        cncfjars.size shouldBe 1
      }
      val digest = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(jar)).map(x => f"${x & 0xff}%02x").mkString
      info(s"DisplayV2Provider code source: $jar; SHA-256: $digest; selected CNCF artifact: ${cncfjars.head}")
      Files.isSameFile(jar, cncfjars.head) shouldBe true
      val car = Paths.get(sys.props("salesorder.v2.car"))
      val directory = Files.createTempDirectory(Files.createDirectories(Paths.get("target", "sales-order-v2")), "car-").toAbsolutePath
      val database = directory.resolve("orders.sqlite3")
      val componentid = ComponentId("org.example.fixture.SalesOrderCqrs")
      val descriptor = GenericSubsystemDescriptor(path = car, subsystemName = "sales-order-v2",
        componentBindings = Vector(GenericSubsystemComponentBinding(componentid.name, version = Some("0.1.0-SNAPSHOT"), componentId = Some(componentid))))
      val settings = Map(RuntimeConfig.componentFileKey -> car.toString,
        "textus.component.datastores.application.policy" -> "external-required",
        "textus.datastore.kind" -> "sqlite", "textus.datastore.sqlite.path" -> database.toString)
      val configuration = ResolvedConfiguration(Configuration(settings.map { case (key, value) =>
        key -> ConfigurationValue.StringValue(value)
      }), ConfigurationTrace.empty)
      val created = GenericSubsystemFactory.default(descriptor, configuration = configuration)
      try {
        val subsystem = RuntimeBindingAdmissionFixture.admit(created)
        val component = subsystem.components.find(_.componentId == componentid).get
        component.getClass.getClassLoader shouldBe a[ComponentLocalFirstClassLoader]
        component.artifactMetadata.map(_.sourceType) shouldBe Some("car")
        val caller = _caller("alice", componentid, granted = true)
        val id = EntityId.restore("major", "minor", salesorder.entity.SalesOrder.collectionId, Instant.EPOCH, "one").TAKE
        val lines = Vector(SalesOrderItem(2, "SKU-2", 500L, 1, 500L), SalesOrderItem(1, "SKU-1", 1200L, 2, 2400L))
        val create = Request.of(component = componentid.name, service = "entity", operation = "createSalesOrder",
          properties = List(Property("id", id, None), Property("orderNumber", "SO-001", None),
            Property("lines", lines.map(_.toRecord()), None), Property("total", 2900L, None),
            Property("textus.runtime.command.execution-mode", "sync-direct-no-job", None)))
        subsystem.executeOperationResponseInContext(create, caller).TAKE
        Files.isRegularFile(database) shouldBe true

        def _request_(operation: String, screen: String, resource: Option[String]): Request =
          Request.of(component = componentid.name, service = "display-v2", operation = operation,
            properties = List(Property("resourceType", "SalesOrder", None), Property("screenId", screen, None)) ++
              resource.map(value => Property("resourceId", value, None)))
        val listrequest = _request_("query", "sales-order-v2-list", None)
        val detailrequest = _request_("read", "sales-order-v2-detail", Some(id.value))
        def _json_(request: Request): Json = subsystem.executeOperationResponseInContext(request, caller).TAKE match {
          case OperationResponse.Json(payload) => payload
          case other => fail(s"expected Display JSON, got ${other.show}")
        }
        val resolver = new PresentationContextResolver {
          def resolve(request: PresentationContextResolver.Request)(using ctx: ExecutionContext): Consequence[PresentationContextResolver.Result] =
            PresentationContextRuntime.Resolution.createC(request.binding).map(PresentationContextResolver.Result.Supported(_))
        }
        val wire = PresentationContextCodec.encodeC(PresentationContext.createC().TAKE).TAKE
        val localizedrequest = detailrequest.copy(properties = detailrequest.properties :+ Property("cncf.presentationContext", wire, None))
        def _localized_(locale: Locale): Json = {
          val context = ExecutionContext.withLocale(caller.withScope(ScopeContext.withPresentationContextResolver(caller.scope, resolver)), locale)
          subsystem.executeOperationResponseInContext(localizedrequest, context).TAKE match {
            case OperationResponse.Json(payload) => payload
            case other => fail(s"expected localized Display JSON, got ${other.show}")
          }
        }
        val english = _localized_(Locale.US)
        val japanese = _localized_(Locale.JAPAN)
        english.hcursor.get[String]("title").toOption shouldBe Some("Sales order")
        japanese.hcursor.get[String]("title").toOption shouldBe Some("受注詳細")
        english.hcursor.downField("group").get[String]("title").toOption shouldBe Some("Lines")
        japanese.hcursor.downField("group").get[String]("title").toOption shouldBe Some("明細")
        val englishrows = english.hcursor.downField("group").get[Vector[Json]]("rows").toOption.get
        val japaneserows = japanese.hcursor.downField("group").get[Vector[Json]]("rows").toOption.get
        englishrows.map(_.hcursor.downField("key").focus) shouldBe japaneserows.map(_.hcursor.downField("key").focus)
        englishrows.zip(japaneserows).foreach { case (en, ja) =>
          val enfield = en.hcursor.get[Vector[Json]]("fields").toOption.get.head.hcursor
          val jafield = ja.hcursor.get[Vector[Json]]("fields").toOption.get.head.hcursor
          enfield.get[String]("label").toOption shouldBe Some("Quantity")
          jafield.get[String]("label").toOption shouldBe Some("数量")
          enfield.downField("value").focus shouldBe jafield.downField("value").focus
          en.hcursor.downField("action").get[String]("label").toOption shouldBe Some("Change quantity")
          ja.hcursor.downField("action").get[String]("label").toOption shouldBe Some("数量変更")
        }
        def _observe_(expected: String, quantity: String): Long = {
          val list = _json_(listrequest).hcursor.get[Vector[Json]]("items").toOption.get
          list.size shouldBe 1
          val detail = _json_(detailrequest)
          val resource = list.head.hcursor.downField("resource").focus.get
          resource shouldBe detail.hcursor.downField("resource").focus.get
          resource.hcursor.get[String]("entityId").toOption shouldBe Some(id.value)
          Vector(list.head, detail).foreach { value =>
            val fields = value.hcursor.get[Vector[Json]]("fields").toOption.get
            val total = fields.find(_.hcursor.get[String]("id").toOption.contains("total")).get.hcursor.downField("value")
            total.get[String]("type").toOption shouldBe Some("money")
            total.get[String]("amount").toOption shouldBe Some(expected)
            total.get[String]("currency").toOption shouldBe Some("JPY")
          }
          val rows = detail.hcursor.downField("group").get[Vector[Json]]("rows").toOption.get
          rows.map(_.hcursor.downField("key").get[Int]("lineNumber").toOption.get) shouldBe Vector(2, 1)
          rows.foreach { row =>
            row.hcursor.downField("key").get[String]("entityId").toOption shouldBe Some(id.value)
            val action = row.hcursor.downField("action")
            action.get[String]("id").toOption shouldBe Some("changeLineQuantity")
            action.downField("operation").get[String]("componentId").toOption shouldBe Some(componentid.name)
            action.downField("operation").get[String]("service").toOption shouldBe Some("SalesOrderService")
            action.downField("operation").get[String]("operation").toOption shouldBe Some("changeLineQuantity")
            action.downField("input").get[String]("type").toOption shouldBe Some("quantity")
            action.downField("input").get[String]("unit").toOption shouldBe Some("EA")
            action.downField("input").get[Int]("minimum").toOption shouldBe Some(1)
            action.downField("input").get[Int]("maximum").toOption shouldBe Some(99)
            val value = row.hcursor.get[Vector[Json]]("fields").toOption.get.head.hcursor.downField("value")
            value.get[String]("type").toOption shouldBe Some("quantity")
            value.get[String]("unit").toOption shouldBe Some("EA")
            val number = row.hcursor.downField("key").get[Int]("lineNumber").toOption.get
            value.get[String]("amount").toOption shouldBe Some(if (number == 1) quantity else "1")
          }
          resource.hcursor.get[String]("revision").toOption.get.toLong
        }

        When("the authorized user changes the first line once")
        val before = _observe_("2900", "2")
        val change = Request.of(component = componentid.name, service = "SalesOrderService", operation = "changeLineQuantity",
          properties = List(Property("orderId", id, None), Property("lineNo", 1, None), Property("quantity", 3, None),
            Property("observedRevision", before, None), Property("textus.runtime.command.execution-mode", "sync-direct-no-job", None)))
        subsystem.executeOperationResponseInContext(change, caller).TAKE
        Then("fresh list and detail reads agree on the new total and revision")
        val after = _observe_("4100", "3")
        after should be > before
        _observe_("4100", "3") shouldBe after
        And("a different change using the old revision is rejected without changing either read")
        val stale = Request.of(component = componentid.name, service = "SalesOrderService", operation = "changeLineQuantity",
          properties = List(Property("orderId", id, None), Property("lineNo", 1, None), Property("quantity", 4, None),
            Property("observedRevision", before, None), Property("textus.runtime.command.execution-mode", "sync-direct-no-job", None)))
        subsystem.executeOperationResponseInContext(stale, caller) match {
          case Consequence.Failure(conclusion) =>
            @annotation.tailrec
            def _chain_(current: Option[org.goldenport.Conclusion], accumulated: Vector[org.goldenport.Conclusion]): Vector[org.goldenport.Conclusion] =
              current match {
                case Some(value) => _chain_(value.previous, accumulated :+ value)
                case None => accumulated
              }
            val chain = _chain_(Some(conclusion), Vector.empty)
            val diagnostics = chain.map(ConclusionDiagnostics.classify)
            withClue(s"Expected stale revision $before against current revision $after; " +
              s"conclusion display: ${conclusion.display}; structured chain: $diagnostics. ") {
              diagnostics.flatMap(_.reason) should contain("stale-entity-revision")
              val staleconclusion = chain.find(c => c.observation.cause.descriptor.facets
                .contains(Descriptor.Facet.Reason("stale-entity-revision"))).get
              staleconclusion.observation.cause.descriptor.facets should contain(Descriptor.Facet.Expected(before))
              staleconclusion.observation.cause.descriptor.facets should contain(Descriptor.Facet.Actual(after))
            }
          case other => fail(s"expected stale revision failure: $other")
        }
        _observe_("4100", "3") shouldBe after
        And("callers without authority receive no protected result")
        Vector(ExecutionContext.create(), _caller("bob", componentid, granted = false)).foreach { denied =>
          Vector(listrequest, detailrequest).foreach { request =>
            subsystem.executeOperationResponseInContext(request, denied) match {
              case Consequence.Failure(conclusion) =>
                conclusion.display should not include "SO-001"
                conclusion.display should not include id.value
              case _ => fail("unauthorized Display read returned a result")
            }
          }
        }
      } finally created.shutdown()
    }
  }

  private def _caller(subject: String, component: ComponentId, granted: Boolean): ExecutionContext = {
    val base = ExecutionContext.create(SecurityContext.Privilege.User)
    val security = base.security.copy(principal = new Principal {
      val id = PrincipalId(subject)
      val attributes = Map("authenticated" -> "true", "roles" -> "content_manager")
    }, capabilities = Option.when(granted)(Capability(s"service-grant:consumer:${component.name}")).toSet,
      subjectKind = SubjectKind.User, session = Some(SessionContext(sessionId = Some("fixture-session"))))
    ExecutionContext.withSecurityContext(base, security)
  }
}

import io.circe.Json
import java.nio.file.{Files, Paths}
import java.security.MessageDigest
import java.sql.DriverManager
import java.time.Instant
import java.util.Locale
import scala.util.Using
import org.goldenport.Consequence
import org.goldenport.observation.Descriptor
import org.goldenport.cncf.component.{ComponentId, ComponentLocalFirstClassLoader}
import org.goldenport.cncf.config.RuntimeConfig
import org.goldenport.cncf.context.{Capability, ExecutionContext, Principal, PrincipalId, ScopeContext, SecurityContext, SessionContext, SubjectKind}
import org.goldenport.cncf.display.{DisplayV2Provider, PresentationContext, PresentationContextCodec, PresentationContextResolver, PresentationContextRuntime}
import org.goldenport.cncf.observability.ConclusionDiagnostics
import org.goldenport.cncf.subsystem.{GenericSubsystemComponentBinding, GenericSubsystemDescriptor, GenericSubsystemFactory}
import org.goldenport.cncf.testutil.{RuntimeBindingAdmissionFixture, SalesOrderEventFixture}
import org.goldenport.configuration.{Configuration, ConfigurationTrace, ConfigurationValue, ResolvedConfiguration}
import org.goldenport.protocol.{Property, Request}
import org.goldenport.protocol.operation.OperationResponse
import org.scalatest.GivenWhenThen
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.simplemodeling.model.datatype.EntityId
import salesorder.value.{SalesOrderDetail, SalesOrderDetailLine, SalesOrderItem, SalesOrderSummary}

final class SalesOrderDisplayV2CarSpec extends AnyWordSpec with Matchers with GivenWhenThen {
  "The generated SalesOrder Display v2 CAR" should {
    "reject multiplication and addition overflow in isolated persisted orders" in {
      Given("a fresh SQLite runtime for each representable boundary order")
      val cases = Vector(
        ("multiply", Vector(SalesOrderItem(1, "MAX", Long.MaxValue, 1, Long.MaxValue)), 1),
        ("addition", Vector(SalesOrderItem(1, "BASE", Long.MaxValue - 1L, 1, Long.MaxValue - 1L),
          SalesOrderItem(2, "ONE", 1L, 1, 1L)), 2))
      cases.foreach { case (label, lines, targetline) =>
        val directory = Files.createTempDirectory(Files.createDirectories(Paths.get("target", "sales-order-v2")), "overflow-").toAbsolutePath
        val database = directory.resolve("orders.sqlite3")
        val car = Paths.get(sys.props("salesorder.v2.car"))
        val componentid = ComponentId("org.example.fixture.SalesOrderCqrs")
        val descriptor = GenericSubsystemDescriptor(path = car, subsystemName = "sales-order-overflow-" + label,
          componentBindings = Vector(GenericSubsystemComponentBinding(componentid.name, version = Some("0.1.0-SNAPSHOT"), componentId = Some(componentid))))
        val settings = Map(RuntimeConfig.componentFileKey -> car.toString,
          "textus.component.datastores.application.policy" -> "external-required",
          "textus.datastore.kind" -> "sqlite", "textus.datastore.sqlite.path" -> database.toString)
        val configuration = ResolvedConfiguration(Configuration(settings.map { case (key, value) =>
          key -> ConfigurationValue.StringValue(value)
        }), ConfigurationTrace.empty)
        val domain = SalesOrderEventFixture.domain(componentid, salesorder.entity.SalesOrder.collectionId)
        val created = SalesOrderEventFixture.construct(domain) {
          GenericSubsystemFactory.default(descriptor, configuration = configuration)
        }
        try {
          val subsystem = RuntimeBindingAdmissionFixture.admit(created)
          val caller = _caller("alice", componentid, granted = true)
          val component = subsystem.components.find(_.componentId == componentid).get
          SalesOrderEventFixture.initialize(subsystem, domain, caller).TAKE
          val id = EntityId.restore("major", "minor", salesorder.entity.SalesOrder.collectionId, Instant.EPOCH, label).TAKE
          val create = Request.of(component = componentid.name, service = "entity", operation = "createSalesOrder",
            properties = List(Property("id", id, None), Property("orderNumber", "SO-OVERFLOW", None),
              Property("lines", lines.map(_.toRecord()), None), Property("total", Long.MaxValue, None),
              Property("textus.runtime.command.execution-mode", "sync-direct-no-job", None)))
          subsystem.executeOperationResponseInContext(create, caller).TAKE
          val detail = Request.of(component = componentid.name, service = "SalesOrderService", operation = "readDetail",
            properties = List(Property("orderId", id, None)))
          def _detail_() = subsystem.executeOperationResponseInContext(detail, caller).TAKE match {
            case OperationResponse.RecordResponse(value) => value
            case other => fail(s"expected detail record: ${other.show}")
          }
          val display = Request.of(component = componentid.name, service = "display-v2", operation = "read",
            properties = List(Property("resourceType", "SalesOrder", None), Property("screenId", "sales-order-v2-detail", None),
              Property("resourceId", id.value, None)))
          val revision = subsystem.executeOperationResponseInContext(display, caller).TAKE match {
            case OperationResponse.Json(value) => value.hcursor.downField("resource").get[String]("revision").toOption.get.toLong
            case other => fail(s"expected display record: ${other.show}")
          }
          val initial = _detail_()
          val stored = _stored(database, id)
          def _events_() = SalesOrderEventFixture.history(subsystem, component, domain, id, caller).TAKE.events
          val events = _events_()
          val durableevents = _durable_events(database)
          When(s"the $label overflow is requested once")
          val change = Request.of(component = componentid.name, service = "SalesOrderService", operation = "changeLineQuantity",
            properties = List(Property("orderId", id, None), Property("lineNo", targetline, None), Property("quantity", 2, None),
              Property("observedRevision", revision, None), Property("requestKey", "overflow-" + label, None),
              Property("textus.runtime.command.execution-mode", "sync-direct-no-job", None)))
          subsystem.executeOperationResponseInContext(change, caller) match {
            case Consequence.Failure(conclusion) => conclusion.display should include("order amount overflow")
            case other => fail(s"expected $label overflow: $other")
          }
          Then("the persisted projection and event history remain unchanged")
          _detail_() shouldBe initial
          _stored(database, id) shouldBe stored
          _events_() shouldBe events
          _durable_events(database) shouldBe durableevents
        } finally created.shutdown()
      }
    }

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
      sys.props.get("salesorder.v2.cncf.sha256").foreach(expected => digest shouldBe expected)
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
      val domain = SalesOrderEventFixture.domain(componentid, salesorder.entity.SalesOrder.collectionId)
      val created = SalesOrderEventFixture.construct(domain) {
        GenericSubsystemFactory.default(descriptor, configuration = configuration)
      }
      try {
        val subsystem = RuntimeBindingAdmissionFixture.admit(created)
        val component = subsystem.components.find(_.componentId == componentid).get
        component.getClass.getClassLoader shouldBe a[ComponentLocalFirstClassLoader]
        component.artifactMetadata.map(_.sourceType) shouldBe Some("car")
        val caller = _caller("alice", componentid, granted = true)
        SalesOrderEventFixture.initialize(subsystem, domain, caller).TAKE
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

        def _view_(operation: String) = {
          val request = Request.of(component = componentid.name, service = "SalesOrderService", operation = operation,
            properties = List(Property("orderId", id, None)))
          subsystem.executeOperationResponseInContext(request, caller).TAKE match {
            case OperationResponse.RecordResponse(value) => value
            case other => fail(s"expected $operation record: ${other.show}")
          }
        }
        def _views_(total: Long, revision: Long, quantity: Int, subtotal: Long): Unit = {
          _view_("readSummary") shouldBe SalesOrderSummary(id, "SO-001", 2, total).toRecord()
          _view_("readDetail") shouldBe SalesOrderDetail(id, "SO-001", total, revision, Vector(
            SalesOrderDetailLine(2, "SKU-2", 500L, 1, 500L),
            SalesOrderDetailLine(1, "SKU-1", 1200L, quantity, subtotal))).toRecord()
        }
        def _events_() = SalesOrderEventFixture.history(subsystem, component, domain, id, caller).TAKE.events
        val eventbaseline = _events_()
        val durablebaseline = _durable_events(database)
        durablebaseline shouldBe empty
        info(s"Event baseline after creation: $eventbaseline")
        eventbaseline shouldBe empty

        When("the authorized user changes the first line once")
        val before = _observe_("2900", "2")
        before shouldBe 1L
        val storedbefore = _stored(database, id)
        storedbefore._1 shouldBe 2900L
        storedbefore._2 shouldBe 1L
        _views_(2900L, before, 2, 2400L)
        val change = Request.of(component = componentid.name, service = "SalesOrderService", operation = "changeLineQuantity",
          properties = List(Property("orderId", id, None), Property("lineNo", 1, None), Property("quantity", 3, None),
            Property("observedRevision", before, None), Property("requestKey", "change-original", None),
            Property("textus.runtime.command.execution-mode", "sync-direct-no-job", None)))
        subsystem.executeOperationResponseInContext(change, caller).TAKE
        Then("fresh list and detail reads agree on the new total and revision")
        val after = _observe_("4100", "3")
        after shouldBe 2L
        val storedafter = _stored(database, id)
        storedafter._1 shouldBe 4100L
        storedafter._2 shouldBe 2L
        storedafter._3 should not be storedbefore._3
        _views_(4100L, after, 3, 3600L)
        val eventafter = _events_()
        val durableafter = _durable_events(database)
        durableafter.size shouldBe durablebaseline.size + 1
        durableafter.head._2 shouldBe "salesOrderLineQuantityChanged"
        info(s"Events after one command: $eventafter; new records: ${eventafter.drop(eventbaseline.size)}")
        eventafter.size shouldBe 1
        eventafter.head.attributes.get("component.root.id") shouldBe Some(id.value)
        eventafter.head.attributes.get("component.root.revision") shouldBe Some("2")
        SalesOrderEventFixture.history(subsystem, component, domain, id, ExecutionContext.create()).toOption shouldBe None
        And("an explicit identical replay does not commit again")
        subsystem.executeOperationResponseInContext(change, caller).TAKE
        _observe_("4100", "3") shouldBe after
        _events_() shouldBe eventafter
        _durable_events(database) shouldBe durableafter
        _stored(database, id) shouldBe storedafter
        val conflicting = Request.of(component = componentid.name, service = "SalesOrderService", operation = "changeLineQuantity",
          properties = List(Property("orderId", id, None), Property("lineNo", 1, None), Property("quantity", 4, None),
            Property("observedRevision", before, None), Property("requestKey", "change-original", None),
            Property("textus.runtime.command.execution-mode", "sync-direct-no-job", None)))
        subsystem.executeOperationResponseInContext(conflicting, caller).toOption shouldBe None
        _stored(database, id) shouldBe storedafter
        _events_() shouldBe eventafter
        _durable_events(database) shouldBe durableafter
        _observe_("4100", "3") shouldBe after
        _stored(database, id) shouldBe storedafter
        _events_() shouldBe eventafter
        _durable_events(database) shouldBe durableafter
        And("a different change using the old revision is rejected without changing either read")
        val stale = Request.of(component = componentid.name, service = "SalesOrderService", operation = "changeLineQuantity",
          properties = List(Property("orderId", id, None), Property("lineNo", 1, None), Property("quantity", 4, None),
            Property("observedRevision", before, None), Property("requestKey", "change-stale", None),
            Property("textus.runtime.command.execution-mode", "sync-direct-no-job", None)))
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
        _stored(database, id) shouldBe storedafter
        _events_() shouldBe eventafter
        _durable_events(database) shouldBe durableafter
        And("invalid quantities, a missing line and a missing root leave the observed state unchanged")
        val missingid = EntityId.restore("major", "minor", salesorder.entity.SalesOrder.collectionId, Instant.EPOCH, "missing").TAKE
        def _missing_rows_(): Long =
          Using.resource(DriverManager.getConnection(s"jdbc:sqlite:file:$database?mode=ro")) { connection =>
            Using.resource(connection.prepareStatement("SELECT count(*) FROM sales_order WHERE id = ?")) { statement =>
              statement.setString(1, missingid.value)
              Using.resource(statement.executeQuery()) { rows =>
                rows.next() shouldBe true
                rows.getLong(1)
              }
            }
          }
        _missing_rows_() shouldBe 0L
        SalesOrderEventFixture.history(subsystem, component, domain, missingid, caller).TAKE.events shouldBe empty
        Vector((id, 1, 0), (id, 1, 100), (id, 999, 3), (missingid, 1, 3)).foreach {
          case (target, line, quantity) =>
            val refused = Request.of(component = componentid.name, service = "SalesOrderService", operation = "changeLineQuantity",
              properties = List(Property("orderId", target, None), Property("lineNo", line, None), Property("quantity", quantity, None),
                Property("observedRevision", after, None), Property("requestKey", s"refused-$line-$quantity", None),
                Property("textus.runtime.command.execution-mode", "sync-direct-no-job", None)))
            subsystem.executeOperationResponseInContext(refused, caller) match {
              case Consequence.Failure(conclusion) =>
                info(s"Refusal for $target line $line quantity $quantity: ${conclusion.display}")
                if (target == id && (quantity == 0 || quantity == 100))
                  conclusion.display should include("quantity must be between 1 and 99")
                if (target == id && line == 999)
                  conclusion.display should include("lineNo must identify exactly one line in this order")
                if (target == missingid) {
                  val expected = Consequence.DataStoreNotFound("expected missing root") match {
                    case Consequence.Failure(value) => value.observation.taxonomy
                    case other => fail(s"expected datastore-not-found taxonomy: $other")
                  }
                  conclusion.observation.taxonomy shouldBe expected
                  conclusion.display should include(missingid.value)
                }
              case other => fail(s"expected refusal for $target line $line quantity $quantity: $other")
            }
            _observe_("4100", "3") shouldBe after
            _stored(database, id) shouldBe storedafter
            _events_() shouldBe eventafter
            _durable_events(database) shouldBe durableafter
            _missing_rows_() shouldBe 0L
            SalesOrderEventFixture.history(subsystem, component, domain, missingid, caller).TAKE.events shouldBe empty
        }
        And("a caller without command authority cannot change the order")
        val deniedchange = Request.of(component = componentid.name, service = "SalesOrderService", operation = "changeLineQuantity",
          properties = List(Property("orderId", id, None), Property("lineNo", 1, None), Property("quantity", 4, None),
            Property("observedRevision", after, None), Property("requestKey", "change-denied", None),
            Property("textus.runtime.command.execution-mode", "sync-direct-no-job", None)))
        subsystem.executeOperationResponseInContext(deniedchange, ExecutionContext.create()) match {
          case Consequence.Failure(conclusion) =>
            conclusion.observation.taxonomy shouldBe org.goldenport.Conclusion.securityPermissionDenied("expected denial").observation.taxonomy
          case other => fail(s"expected command permission denial: $other")
        }
        _observe_("4100", "3") shouldBe after
        _stored(database, id) shouldBe storedafter
        _events_() shouldBe eventafter
        _durable_events(database) shouldBe durableafter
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
        _durable_events(database) shouldBe durableafter
        And("the event store contains one new named domain event")
        val finalevents = _events_()
        val eventname = "salesOrderLineQuantityChanged"
        val baselineids = eventbaseline.map(_.id).toSet
        val newevents = finalevents.filterNot(event => baselineids.contains(event.id))
        val namedbaseline = eventbaseline.filter(_.name == eventname)
        val namedfinal = finalevents.filter(_.name == eventname)
        val namednew = newevents.filter(_.name == eventname)
        info(s"Named event count before=${namedbaseline.size}, after=${namedfinal.size}; new named records=$namednew")
        namedfinal.size shouldBe namedbaseline.size + 1
        namednew.size shouldBe 1
      } finally created.shutdown()
    }
  }

  private def _durable_events(database: java.nio.file.Path): Vector[(String, String, String, String, String, Long)] =
    Using.resource(DriverManager.getConnection(s"jdbc:sqlite:file:$database?mode=ro")) { connection =>
      Using.resource(connection.prepareStatement(
        "SELECT id, event_history_name, event_history_namespace, event_history_key, event_json, event_history_sequence FROM events ORDER BY id")) { statement =>
        Using.resource(statement.executeQuery()) { rows =>
          val result = Vector.newBuilder[(String, String, String, String, String, Long)]
          while (rows.next())
            result += ((rows.getString(1), rows.getString(2), rows.getString(3), rows.getString(4), rows.getString(5), rows.getLong(6)))
          result.result()
        }
      }
    }

  private def _stored(database: java.nio.file.Path, id: EntityId): (Long, Long, String) =
    Using.resource(DriverManager.getConnection(s"jdbc:sqlite:file:$database?mode=ro")) { connection =>
      Using.resource(connection.prepareStatement("SELECT total, revision, lines FROM sales_order WHERE id = ?")) { statement =>
        statement.setString(1, id.value)
        Using.resource(statement.executeQuery()) { rows =>
          rows.next() shouldBe true
          val result = (rows.getLong(1), rows.getLong(2), rows.getString(3))
          rows.next() shouldBe false
          result
        }
      }
    }

  private def _caller(subject: String, component: ComponentId, granted: Boolean): ExecutionContext = {
    val base = ExecutionContext.create(SecurityContext.Privilege.User)
    val security = base.security.copy(principal = new Principal {
      val id = PrincipalId(subject)
      val attributes = Map("authenticated" -> "true", "roles" -> "content_manager")
    }, capabilities = if (granted) Set(Capability(s"service-grant:consumer:${component.name}"), Capability("event_view")) else Set.empty,
      subjectKind = SubjectKind.User, session = Some(SessionContext(sessionId = Some("fixture-session"))))
    ExecutionContext.withSecurityContext(base, security)
  }
}

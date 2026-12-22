import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Paths
import java.time.{Clock, Instant}
import org.goldenport.{Conclusion, Consequence}
import org.goldenport.cncf.backend.collaborator.CollaboratorFactory
import org.goldenport.cncf.bootstrap.{BootstrapConfig, CncfBootstrap}
import org.goldenport.cncf.component.{ComponentCreate, ComponentDescriptor, ComponentFactory, ComponentOrigin}
import org.goldenport.cncf.component.repository.ComponentRepositorySpace
import org.goldenport.cncf.entity.{EntityConcurrencyPolicy, EntityRevisionRepresentation}
import org.goldenport.cncf.entity.runtime.{EntityMemoryPolicy, EntityRuntimeDescriptor, PartitionStrategy}
import org.goldenport.cncf.observability.ConclusionDiagnostics
import org.goldenport.cncf.subsystem.Subsystem
import org.goldenport.protocol.{Property, Request}
import org.goldenport.protocol.operation.OperationResponse
import org.goldenport.record.Record
import org.scalatest.GivenWhenThen
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.simplemodeling.model.datatype.{EntityId, EntityRevision}
import salesorder.SalesOrderCqrsComponent
import salesorder.impl.{ComponentFactory as SalesOrderFactory}
import salesorder.value.{ChangeLineQuantityResult, SalesOrderDetail, SalesOrderDetailLine, SalesOrderItem, SalesOrderSummary}

final class SalesOrderCommandRuntimeSpec extends AnyWordSpec with Matchers with GivenWhenThen {
  "The generated SalesOrder command" should {
    "invoke the supplied implementation through CNCF with an observed revision" in {
      Given("an isolated runtime with a detached, optimistic SalesOrder collection")
      val directory = Files.createTempDirectory(Files.createDirectories(Paths.get("target", "sales-order-runtime")), "command-").toAbsolutePath
      val database = directory.resolve("command.sqlite3")
      val logfile = directory.resolve("trace.log")
      val testdescriptor = directory.resolve("runtime-test-descriptor.json")
      Files.writeString(testdescriptor,
        """{"kind":"test-descriptor","execution":{"profile":"controlled","key":"sales-order-command-runtime","time":{"mode":"manual","start-at":"2026-01-01T00:00:00Z"},"random":{"mode":"seeded","seed":"sales-order-command-runtime"}}}""",
        StandardCharsets.UTF_8)
      def _take_[A](stage: String, result: Consequence[A]): A = result match {
        case Consequence.Success(value) => value
        case Consequence.Failure(conclusion) => fail(s"$stage: ${conclusion.show}")
      }
      val descriptor = ComponentDescriptor(componentName = Some(SalesOrderCqrsComponent.name), entityRuntimeDescriptors = Vector(
        EntityRuntimeDescriptor(entityName = "SalesOrder", collectionId = salesorder.entity.SalesOrder.collectionId,
          memoryPolicy = EntityMemoryPolicy.LoadToMemory, partitionStrategy = PartitionStrategy.byOrganizationMonthUTC,
          maxPartitions = 64, maxEntitiesPerPartition = 10000,
          revisionRepresentation = Some(EntityRevisionRepresentation.Detached),
          concurrencyPolicy = Some(EntityConcurrencyPolicy.Optimistic))
      ))
      def _extra_(subsystem: Subsystem): Seq[org.goldenport.cncf.component.Component] = {
        val params = ComponentCreate(subsystem, ComponentOrigin.Main).withComponentDescriptors(Vector(descriptor))
        val component = new SalesOrderFactory().createPrimary(params)
        val factory = new ComponentFactory(ComponentRepositorySpace(), CollaboratorFactory.empty,
          Vector.empty, None, Clock.systemUTC(), Vector(descriptor))
        Vector(_take_("bootstrap component", factory.bootstrapC(component)))
      }
      val handle = _take_("initialize runtime", CncfBootstrap.initialize(BootstrapConfig(cwd = directory,
        args = Array(s"--textus.test.descriptor=$testdescriptor", "--textus.datastore.kind=sqlite",
          s"--textus.datastore.path=$database", "--textus.logging.backend=file",
          s"--textus.logging.file.path=$logfile"), extraComponents = _extra_)))
      val id = _take_("restore entity id", EntityId.restore("major", "minor", salesorder.entity.SalesOrder.collectionId, Instant.EPOCH, "one"))
      val execution = List(Property("cncf.security.privilege", "content_manager", None),
        Property("textus.runtime.command.execution-mode", "sync-direct-no-job", None))
      val first = SalesOrderItem(1, "SKU-1", 1200L, 2, 2400L)
      val second = SalesOrderItem(2, "SKU-2", 500L, 1, 500L)
      def _request_(service: String, operation: String, fields: List[Property]): Request =
        Request.of(component = SalesOrderCqrsComponent.name, service = service, operation = operation, properties = fields ++ execution)
      try {
        val create = _request_("entity", "saveSalesOrder", List(
          Property("id", id, None), Property("orderNumber", "SO-001", None),
          Property("lines", Vector(second.toRecord(), first.toRecord()), None), Property("total", 2900L, None)))
        val saveaction = _take_("create save action", SalesOrderCqrsComponent.EntityService.SaveSalesOrderCommand.create(create))
        _take_("execute save action", handle.executeAction(saveaction))
        Files.isRegularFile(database) shouldBe true

        def _read_summary_(orderid: EntityId): Record = {
          val request = _request_("SalesOrderService", "readSummary", List(Property("orderId", orderid, None)))
          val action = _take_("create summary action", SalesOrderCqrsComponent.SalesOrderServiceService.ReadSalesOrderSummary.create(request))
          _take_("execute summary", handle.executeAction(action)) match {
            case OperationResponse.RecordResponse(value) => value
            case other => fail(s"unexpected summary response: ${other.show}")
          }
        }
        def _read_detail_(orderid: EntityId): Record = {
          val request = _request_("SalesOrderService", "readDetail", List(Property("orderId", orderid, None)))
          val action = _take_("create detail action", SalesOrderCqrsComponent.SalesOrderServiceService.ReadSalesOrderDetail.create(request))
          _take_("execute detail", handle.executeAction(action)) match {
            case OperationResponse.RecordResponse(value) => value
            case other => fail(s"unexpected detail response: ${other.show}")
          }
        }
        def _line_(item: SalesOrderItem): SalesOrderDetailLine =
          SalesOrderDetailLine(item.lineNo, item.sku, item.unitPrice, item.quantity, item.subtotal)
        _read_summary_(id) shouldBe SalesOrderSummary(id, "SO-001", 2, 2900L).toRecord()
        _read_detail_(id) shouldBe SalesOrderDetail(id, "SO-001", 2900L, EntityRevision.INITIAL.value,
          Vector(_line_(second), _line_(first))).toRecord()

        And("a caller without content-manager rights cannot read either projection of the existing order")
        val anonymoussummary = Request.of(component = SalesOrderCqrsComponent.name, service = "SalesOrderService",
          operation = "readSummary", properties = List(Property("orderId", id, None)))
        val anonymousdetail = Request.of(component = SalesOrderCqrsComponent.name, service = "SalesOrderService",
          operation = "readDetail", properties = List(Property("orderId", id, None)))
        val deniedsummary = _take_("create unauthorized summary action", SalesOrderCqrsComponent.SalesOrderServiceService.ReadSalesOrderSummary.create(anonymoussummary))
        val denieddetail = _take_("create unauthorized detail action", SalesOrderCqrsComponent.SalesOrderServiceService.ReadSalesOrderDetail.create(anonymousdetail))
        Vector(deniedsummary, denieddetail).foreach { action =>
          handle.executeAction(action) match {
            case Consequence.Failure(conclusion) =>
              conclusion.observation.taxonomy shouldBe Conclusion.securityPermissionDenied("expected denial").observation.taxonomy
            case other => fail(s"expected permission denial, got $other")
          }
        }
        _read_detail_(id) shouldBe SalesOrderDetail(id, "SO-001", 2900L, EntityRevision.INITIAL.value,
          Vector(_line_(second), _line_(first))).toRecord()

        And("independent queries preserve empty and single-line orders and never change their revision")
        val emptyid = _take_("restore empty order id", EntityId.restore("major", "minor", salesorder.entity.SalesOrder.collectionId, Instant.EPOCH, "empty"))
        val singleid = _take_("restore single order id", EntityId.restore("major", "minor", salesorder.entity.SalesOrder.collectionId, Instant.EPOCH, "single"))
        def _save_(orderid: EntityId, number: String, lines: Vector[SalesOrderItem], total: Long): Unit = {
          val request = _request_("entity", "saveSalesOrder", List(
            Property("id", orderid, None), Property("orderNumber", number, None),
            Property("lines", lines.map(_.toRecord()), None), Property("total", total, None)))
          val action = _take_("create save action", SalesOrderCqrsComponent.EntityService.SaveSalesOrderCommand.create(request))
          _take_("execute save action", handle.executeAction(action))
          ()
        }
        _save_(emptyid, "SO-EMPTY", Vector.empty, 0L)
        _save_(singleid, "SO-SINGLE", Vector(second), 500L)
        val emptydetail = SalesOrderDetail(emptyid, "SO-EMPTY", 0L, EntityRevision.INITIAL.value, Vector.empty).toRecord()
        val singledetail = SalesOrderDetail(singleid, "SO-SINGLE", 500L, EntityRevision.INITIAL.value, Vector(_line_(second))).toRecord()
        _read_detail_(emptyid) shouldBe emptydetail
        _read_summary_(emptyid) shouldBe SalesOrderSummary(emptyid, "SO-EMPTY", 0, 0L).toRecord()
        _read_detail_(emptyid) shouldBe emptydetail
        _read_summary_(singleid) shouldBe SalesOrderSummary(singleid, "SO-SINGLE", 1, 500L).toRecord()
        _read_detail_(singleid) shouldBe singledetail
        _read_detail_(singleid) shouldBe singledetail

        And("a missing root fails instead of yielding a projection")
        val missingid = _take_("restore missing order id", EntityId.restore("major", "minor", salesorder.entity.SalesOrder.collectionId, Instant.EPOCH, "missing"))
        val missingrequest = _request_("SalesOrderService", "readDetail", List(Property("orderId", missingid, None)))
        val missingaction = _take_("create missing detail action", SalesOrderCqrsComponent.SalesOrderServiceService.ReadSalesOrderDetail.create(missingrequest))
        handle.executeAction(missingaction) match {
          case Consequence.Failure(_) => succeed
          case other => fail(s"expected missing order failure: $other")
        }

        When("the named generated action changes the first line")
        val request = _request_("SalesOrderService", "changeLineQuantity", List(
          Property("orderId", id, None), Property("lineNo", 1, None), Property("quantity", 3, None),
          Property("observedRevision", EntityRevision.INITIAL.value, None)))
        val action = _take_("create change action", SalesOrderCqrsComponent.SalesOrderServiceService.ChangeLineQuantity.create(request))
        val changed = _take_("execute change action", handle.executeAction(action))
        changed match {
          case OperationResponse.RecordResponse(value) => value shouldBe ChangeLineQuantityResult(id).toRecord()
          case other => fail(s"unexpected change response: ${other.show}")
        }

        _read_summary_(id) shouldBe SalesOrderSummary(id, "SO-001", 2, 4100L).toRecord()
        _read_detail_(id) shouldBe SalesOrderDetail(id, "SO-001", 4100L, EntityRevision.INITIAL.value + 1L,
          Vector(_line_(second), _line_(first.copy(quantity = 3, subtotal = 3600L)))).toRecord()
        _read_detail_(id) shouldBe SalesOrderDetail(id, "SO-001", 4100L, EntityRevision.INITIAL.value + 1L,
          Vector(_line_(second), _line_(first.copy(quantity = 3, subtotal = 3600L)))).toRecord()

        Then("a fresh generated read observes the updated subtotal, total, and unchanged sibling")
        val read = _request_("entity", "loadSalesOrder", List(Property("id", id, None)))
        val readaction = _take_("create read action", SalesOrderCqrsComponent.EntityService.LoadSalesOrderQuery.create(read))
        val response = _take_("execute read action", handle.executeAction(readaction))
        val record = response match {
          case OperationResponse.RecordResponse(value) => value
          case other => fail(s"unexpected response: ${other.show}")
        }
        _take_("decode lines", record.getAsC[Vector[SalesOrderItem]]("lines")(
          using org.goldenport.convert.ValueReader.vector(summon[org.goldenport.convert.ValueReader[SalesOrderItem]], allowSingle = true)
        )) shouldBe
          Some(Vector(second, first.copy(quantity = 3, subtotal = 3600L)))
        _take_("decode total", record.getAsC[Long]("total")) shouldBe Some(4100L)
        And("a different change with the stale revision is refused without changing the order")
        val stalerequest = _request_("SalesOrderService", "changeLineQuantity", List(
          Property("orderId", id, None), Property("lineNo", 1, None), Property("quantity", 4, None),
          Property("observedRevision", EntityRevision.INITIAL.value, None)))
        val staleaction = _take_("create stale action", SalesOrderCqrsComponent.SalesOrderServiceService.ChangeLineQuantity.create(stalerequest))
        handle.executeAction(staleaction) match {
          case Consequence.Failure(conclusion) =>
            ConclusionDiagnostics.classify(conclusion).reason shouldBe Some("stale-entity-revision")
          case other => fail(s"expected stale revision failure: $other")
        }
        val afterstale = _take_("read after stale action", handle.executeAction(readaction)) match {
          case OperationResponse.RecordResponse(value) => value
          case other => fail(s"unexpected response after stale action: ${other.show}")
        }
        _take_("decode lines after stale action", afterstale.getAsC[Vector[SalesOrderItem]]("lines")(
          using org.goldenport.convert.ValueReader.vector(summon[org.goldenport.convert.ValueReader[SalesOrderItem]], allowSingle = true)
        )) shouldBe Some(Vector(second, first.copy(quantity = 3, subtotal = 3600L)))
        _take_("decode total after stale action", afterstale.getAsC[Long]("total")) shouldBe Some(4100L)
      } finally handle.close()
    }
  }
}

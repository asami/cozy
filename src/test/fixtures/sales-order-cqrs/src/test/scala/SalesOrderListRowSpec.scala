import java.time.Instant
import org.scalatest.GivenWhenThen
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.simplemodeling.model.datatype.{EntityId, EntityRevision}
import salesorder.application.SalesOrderReads
import salesorder.entity.SalesOrder
import salesorder.value.{SalesOrderItem, SalesOrderListRow, SalesOrderSummary}

final class SalesOrderListRowSpec extends AnyWordSpec with Matchers with GivenWhenThen {
  "The list row projection" should {
    "carry the supplied snapshot revision without changing the single-ID summary" in {
      Given("an order and the revision supplied with that observation")
      val id = EntityId.restore("major", "minor", SalesOrder.collectionId, Instant.EPOCH, "one").TAKE
      val order = SalesOrder(id, "SO-001", None, Vector(
        SalesOrderItem(1, "SKU-1", 1200L, 2, 2400L),
        SalesOrderItem(2, "SKU-2", 500L, 1, 500L)), 2900L)
      val revision = EntityRevision.INITIAL

      When("the two declared shapes are projected")
      val row = SalesOrderReads.listRow(order, revision).TAKE
      val summary = SalesOrderReads.readSummary(order, revision).TAKE
      val nextrevision = EntityRevision.createC(revision.value + 1L).TAKE
      val updated = order.copy(lines = Vector(
        SalesOrderItem(1, "SKU-1", 1200L, 3, 3600L),
        SalesOrderItem(2, "SKU-2", 500L, 1, 500L)), total = 4100L)
      val nextrow = SalesOrderReads.listRow(updated, nextrevision).TAKE

      Then("the row carries the supplied revision and the original summary retains its shape")
      row shouldBe SalesOrderListRow(id.value, "SO-001", 2, 2900L, revision.value)
      EntityId.parse(row.id).toOption shouldBe Some(id)
      row.revision should be > 0L
      summary shouldBe SalesOrderSummary(id, "SO-001", 2, 2900L)
      nextrow shouldBe SalesOrderListRow(id.value, "SO-001", 2, 4100L, nextrevision.value)
      nextrow.revision should be > row.revision
    }
  }
}

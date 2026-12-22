import java.time.Instant
import org.goldenport.Consequence
import org.scalatest.GivenWhenThen
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.simplemodeling.model.datatype.EntityId
import salesorder.application.SalesOrderCommands
import salesorder.entity.aggregate.SalesOrder
import salesorder.value.SalesOrderItem

final class SalesOrderCommandsSpec extends AnyWordSpec with Matchers with GivenWhenThen {
  "The supplied SalesOrder command" should {
    "replace the selected local line and calculate amounts at both accepted boundaries" in {
      Given("a reordered order with two independently priced lines")
      val id = EntityId.restore("major", "minor", SalesOrder.collectionId, Instant.EPOCH, "one").TAKE
      val sibling = SalesOrderItem(2, "SKU-2", 500L, 1, 500L)
      val selected = SalesOrderItem(1, "SKU-1", 1200L, 2, 2400L)
      val order = SalesOrder(id, "SO-001", None, Vector(sibling, selected), 2900L)

      When("the first line's quantity changes to the permitted endpoints")
      val results = Vector(1, 99).map(quantity => SalesOrderCommands.changeLineQuantity(order, 1, quantity).TAKE)

      Then("only that line is replaced and the aggregate total uses checked yen amounts")
      results.map(_.lines.head) shouldBe Vector(sibling, sibling)
      results.map(_.lines.last) shouldBe Vector(
        selected.copy(quantity = 1, subtotal = 1200L), selected.copy(quantity = 99, subtotal = 118800L)
      )
      results.map(_.total) shouldBe Vector(1700L, 119300L)
      results.map(_.id) shouldBe Vector(id, id)
    }

    "reject invalid quantities, missing membership, and arithmetic overflow" in {
      Given("an order and a separate overflowing price")
      val id = EntityId.restore("major", "minor", SalesOrder.collectionId, Instant.EPOCH, "one").TAKE
      val line = SalesOrderItem(1, "SKU-1", 1200L, 2, 2400L)
      val order = SalesOrder(id, "SO-001", None, Vector(line), 2400L)
      val overflow = order.copy(lines = Vector(line.copy(unitPrice = Long.MaxValue)))
      val totaloverflow = order.copy(lines = Vector(line.copy(unitPrice = Long.MaxValue, quantity = 1), line.copy(lineNo = 2, unitPrice = 1L, quantity = 1)))

      When("a caller supplies an invalid quantity or an absent line, or the amount exceeds Long")
      val results = Vector(
        SalesOrderCommands.changeLineQuantity(order, 1, 0),
        SalesOrderCommands.changeLineQuantity(order, 1, 100),
        SalesOrderCommands.changeLineQuantity(order, 2, 1),
        SalesOrderCommands.changeLineQuantity(overflow, 1, 2),
        SalesOrderCommands.changeLineQuantity(totaloverflow, 2, 1)
      )

      Then("each operation fails without altering the original order")
      results.foreach(_ shouldBe a[Consequence.Failure[?]])
      order.lines shouldBe Vector(line)
      order.total shouldBe 2400L
    }
  }
}

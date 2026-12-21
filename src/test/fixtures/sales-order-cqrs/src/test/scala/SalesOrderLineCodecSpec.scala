import io.circe.parser.decode
import io.circe.syntax.*
import org.scalatest.GivenWhenThen
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.goldenport.cncf.entity.EntityPersistent
import org.simplemodeling.model.datatype.EntityId
import java.time.Instant
import salesorder.entity.SalesOrder
import salesorder.value.SalesOrderItem

final class SalesOrderLineCodecSpec extends AnyWordSpec with Matchers with GivenWhenThen {
  "Generated SalesOrderItem codecs" should {
    "preserve the exact values and sequence of owned lines" in {
      Given("two ordered lines and another order's independently numbered first line")
      val first = SalesOrderItem(1, "SKU-1", 1200L, 2, 2400L)
      val second = SalesOrderItem(2, "SKU-2", 500L, 1, 500L)
      val other = SalesOrderItem(1, "OTHER-1", 300L, 4, 1200L)
      val orders = Vector(Vector(first, second), Vector(second, first), Vector(other))

      When("the generated line codecs encode and decode each ordered collection")
      val results = orders.map(lines => decode[Vector[SalesOrderItem]](lines.asJson.noSpaces))

      Then("each collection retains its exact line numbers, SKUs, amounts and order")
      results shouldBe orders.map(Right(_))
    }

    "preserve complete roots through the generated persistence mapping" in {
      Given("two roots with a local line number reused across orders")
      val first = SalesOrderItem(1, "SKU-1", 1200L, 2, 2400L)
      val second = SalesOrderItem(2, "SKU-2", 500L, 1, 500L)
      val other = SalesOrderItem(1, "OTHER-1", 300L, 4, 1200L)
      val firstid = EntityId.restore("major", "minor", SalesOrder.collectionId, Instant.EPOCH, "one").TAKE
      val secondid = EntityId.restore("major", "minor", SalesOrder.collectionId, Instant.EPOCH, "two").TAKE
      val one = SalesOrder.Builder().withId(firstid).withOrderNumber("SO-001")
        .withLines(Vector(first, second)).withTotal(2900L).build()
      val two = SalesOrder.Builder().withId(secondid).withOrderNumber("SO-002")
        .withLines(Vector(other)).withTotal(1200L).build()
      val roots = Vector(one, one.copy(lines = one.lines.reverse), two)
      val persistent = summon[EntityPersistent[SalesOrder]]

      When("the generated row mapping encodes and decodes each complete root")
      val actual = roots.map { root =>
        persistent.toStoreRecordC(SalesOrder.collectionId, root)
          .flatMap(record => persistent.fromStoreRecordC(SalesOrder.collectionId, record)).TAKE
      }

      Then("the identities and every line field survive in the same order")
      actual shouldBe roots
      actual.map(_.lines.map(line => (line.lineNo, line.sku, line.unitPrice, line.quantity, line.subtotal))) shouldBe
        roots.map(_.lines.map(line => (line.lineNo, line.sku, line.unitPrice, line.quantity, line.subtotal)))
    }
  }
}

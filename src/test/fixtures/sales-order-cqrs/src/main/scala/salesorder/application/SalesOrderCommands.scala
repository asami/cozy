package salesorder.application

import org.goldenport.Consequence
import salesorder.entity.aggregate.SalesOrder

/** Application-owned business behavior; persistence and concurrency belong to CNCF. */
object SalesOrderCommands {
  def changeLineQuantity(order: SalesOrder, lineNo: Int, quantity: Int): Consequence[SalesOrder] = {
    val matches = order.lines.zipWithIndex.filter(_._1.lineNo == lineNo)
    if (quantity < 1 || quantity > 99)
      Consequence.argumentInvalid("quantity must be between 1 and 99")
    else if (matches.size != 1)
      Consequence.argumentInvalid("lineNo must identify exactly one line in this order")
    else {
      try {
        val (line, index) = matches.head
        val subtotal = Math.multiplyExact(line.unitPrice, quantity.toLong)
        val lines = order.lines.updated(index, line.copy(quantity = quantity, subtotal = subtotal))
        val total = lines.foldLeft(0L) { (sum, item) =>
          Math.addExact(sum, Math.multiplyExact(item.unitPrice, item.quantity.toLong))
        }
        Consequence.success(order.copy(lines = lines, total = total))
      } catch {
        case _: ArithmeticException => Consequence.argumentInvalid("order amount overflow")
      }
    }
  }
}

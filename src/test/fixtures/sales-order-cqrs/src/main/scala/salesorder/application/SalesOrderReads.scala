package salesorder.application

import org.goldenport.Consequence
import org.simplemodeling.model.datatype.EntityRevision
import salesorder.entity.SalesOrder
import salesorder.value.{SalesOrderDetail, SalesOrderDetailLine, SalesOrderListRow, SalesOrderSummary}

object SalesOrderReads {
  def readSummary(order: SalesOrder, revision: EntityRevision): Consequence[SalesOrderSummary] =
    Consequence.success(SalesOrderSummary(order.id, order.orderNumber, order.lines.size, order.total))

  def listRow(order: SalesOrder, revision: EntityRevision): Consequence[SalesOrderListRow] =
    Consequence.success(SalesOrderListRow(order.id.value, order.orderNumber, order.lines.size, order.total, revision.value))

  def readDetail(order: SalesOrder, revision: EntityRevision): Consequence[SalesOrderDetail] =
    Consequence.success(SalesOrderDetail(order.id, order.orderNumber, order.total, revision.value,
      order.lines.map(line => SalesOrderDetailLine(line.lineNo, line.sku, line.unitPrice, line.quantity, line.subtotal))))
}

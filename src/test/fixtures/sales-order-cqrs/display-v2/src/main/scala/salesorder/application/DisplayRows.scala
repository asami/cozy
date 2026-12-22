package salesorder.application

import org.goldenport.Consequence
import org.simplemodeling.model.datatype.EntityRevision
import salesorder.entity.SalesOrder
import salesorder.value.{SalesOrderV2Detail, SalesOrderV2Line, SalesOrderV2Summary}

object DisplayRows {
  def summary(order: SalesOrder, revision: EntityRevision): Consequence[SalesOrderV2Summary] =
    Consequence.success(SalesOrderV2Summary(order.id.value, BigInt(revision.value), order.orderNumber, BigInt(order.total)))

  def detail(order: SalesOrder, revision: EntityRevision): Consequence[SalesOrderV2Detail] =
    Consequence.success(SalesOrderV2Detail(order.id.value, BigInt(revision.value), order.orderNumber, BigInt(order.total),
      order.lines.map(line => SalesOrderV2Line(BigInt(line.lineNo), BigInt(line.quantity)))))
}

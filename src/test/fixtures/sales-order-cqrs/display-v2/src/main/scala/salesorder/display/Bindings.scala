package salesorder.display

import io.circe.Json
import java.util.Currency
import java.util.concurrent.ForkJoinPool
import org.goldenport.Consequence
import org.goldenport.cncf.component.Component
import org.goldenport.cncf.dataintegration.ExchangeDescriptor.*
import org.goldenport.cncf.display.{DisplayBusinessOperation, DisplayModel, DisplayProjectionV2, DisplayV2Provider}
import org.goldenport.schema.{Column, DataType, Multiplicity, Schema, ValueDomain, XString}
import org.goldenport.value.BaseContent
import org.simplemodeling.model.datatype.{EntityId, EntityRevision}

/** Fixture policy and typed mappings; generated code binds them to the CML contract. */
object Bindings {
  import DisplayProjectionV2.*
  final case class Summary(resource: DisplayModel.Resource, number: String, total: BigDecimal)
  final case class Line(number: Int, quantity: BigDecimal)
  final case class Detail(summary: Summary, lines: Vector[Line])

  def create(component: Component) = {
    val integer = DataType.Named("Integer")
    val summarycolumns = Vector(_column("id", XString), _column("revision", integer),
      _column("orderNumber", XString), _column("total", integer))
    val detailcolumns = summarycolumns :+ _column("lines", DataType.Named("SalesOrderV2Line"), Multiplicity.ZeroMore)
    val linecolumns = Vector(_column("lineNo", integer), _column("quantity", integer))
    def _shape_(name: String, columns: Vector[Column], key: String): ShapeDeclaration =
      ShapeDeclaration(name, Schema(columns), columns.map(column => FieldSelection(column.name.value, column.name.value)), key = Vector(key))
    val shapes = Vector(_shape_("SalesOrderV2Summary", summarycolumns, "id"),
      _shape_("SalesOrderV2Detail", detailcolumns, "id"), _shape_("SalesOrderV2Line", linecolumns, "lineNo"))
    val operations = Vector(
      OperationBinding("summary", Role.DataProduct, Direction.Output, "SalesOrderService", "listDisplay", "SalesOrderV2Summary"),
      OperationBinding("detail", Role.Document, Direction.Output, "SalesOrderService", "readDisplay", "SalesOrderV2Detail"))
    val declaration = Declaration(component.componentId, "sales-order-display", 2, "SalesOrder", "fixture",
      SourceSchema("sales-order", "sales-order-cqrs-v2-embedded", shapes), operations)
    val source = DisplayV2Provider.QuerySource(declaration, "consumer", _ => Some("fixture"), () => "1",
      (_, _) => true, (_, _, _) => true, (_, _) => true, (_, _) => true,
      ForkJoinPool.commonPool(), 64, 5000000000L, detailIdProperty = "orderId", entityIdField = "id")
    val summaryfields = Set("id", "revision", "orderNumber", "total").map("SalesOrderV2Summary" -> _)
    val detailfields = Set("id", "revision", "orderNumber", "total", "lines").map("SalesOrderV2Detail" -> _) ++
      Set("lineNo", "quantity").map("SalesOrderV2Line" -> _)
    val summary = DisplayV2Provider.Query("summary", "SalesOrderV2Summary", summaryfields, _summary)
    val detail = DisplayV2Provider.Query("detail", "SalesOrderV2Detail", detailfields, _detail)
    val number = FieldBinding[Summary]("order-number", _label("number", "Order number"), ValueKind.Text,
      value => Value.Text(value.number))
    val total = FieldBinding[Summary]("total", _label("total", "Total"), ValueKind.Money,
      value => Value.Money(value.total, Currency.getInstance("JPY")))
    val list = ListDefinition("sales-order-v2-list", _label("list", "Sales orders"), "sales-order-v2-detail",
      RowBinding[Summary](_.resource, Vector(number, total)))
    val detailrow = RowBinding[Detail](_.summary.resource, Vector(number, total).map { field =>
      FieldBinding[Detail](field.id, field.label, field.kind, value => field.read(value.summary))
    })
    val quantity = FieldBinding[Line]("quantity", _label("quantity", "Quantity"), ValueKind.Quantity,
      value => Value.Quantity(value.quantity, "EA"))
    val action = ActionBinding[Line]("changeLineQuantity", _label("change", "Change quantity"),
      DisplayBusinessOperation.OperationReference(component.componentId, "SalesOrderService", "changeLineQuantity"),
      QuantityInput("EA", 1, 99), _ => DisplayModel.ActionAvailability.Enabled)
    val group = GroupBinding[Detail, Line]("lines", _label("lines", "Lines"), _.lines, _.number, Vector(quantity), Some(action))
    val detailview = DetailDefinition("sales-order-v2-detail", _label("detail", "Sales order"), detailrow, group)
    (source, summary, detail, list, detailview)
  }

  private def _column(name: String, datatype: DataType, multiplicity: Multiplicity = Multiplicity.One): Column =
    Column(BaseContent.simple(name), ValueDomain(datatype, multiplicity))

  private def _label(key: String, value: String): Label = Label(key, value, Map("ja-JP" -> (key match {
    case "number" => "注文番号"
    case "total" => "合計"
    case "list" => "受注一覧"
    case "quantity" => "数量"
    case "lines" => "明細"
    case "detail" => "受注詳細"
    case "change" => "数量変更"
  })))

  private def _summary(row: Json): Consequence[Summary] = Consequence {
    val cursor = row.hcursor
    val identity = EntityId.parse(cursor.get[String]("id").toOption.get).toOption.get
    val revision = EntityRevision.createC(cursor.get[Long]("revision").toOption.get).TAKE
    Summary(DisplayModel.Resource(identity, revision), cursor.get[String]("orderNumber").toOption.get,
      BigDecimal(cursor.get[Long]("total").toOption.get))
  }

  private def _detail(row: Json): Consequence[Detail] = _summary(row).flatMap { summary => Consequence {
    val lines = row.hcursor.get[Vector[Json]]("lines").toOption.get.map { item =>
      val cursor = item.hcursor
      Line(cursor.get[Int]("lineNo").toOption.get, BigDecimal(cursor.get[Long]("quantity").toOption.get))
    }
    Detail(summary, lines)
  } }
}

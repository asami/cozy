package cozy.modeler

import org.goldenport.record.v2.MOne
import CqrsModelSource._

/** Explicit list admission; execution is enabled only when its snapshot backend is available. */
private[modeler] object CqrsListQuery {
  final case class Declaration(limitField: String, maxRows: Int, identityField: String)

  def resolve(source: CqrsModelSource.Declaration, input: Vector[Field], output: Vector[Field]): Option[Declaration] = {
    val mode = source.properties.collect { case ("read mode", value) => value }
    val listkeys = Set("limit field", "max rows", "identity field")
    if (mode.isEmpty && !source.properties.exists(x => listkeys(x._1))) None
    else {
      if (source.requireProperty("read mode") != "list")
        invalid("unsupported declaration", source.source, "READ MODE must be 'list'")
      if (source.properties.exists(_._1 == "target id"))
        invalid("incompatible binding", source.source, "list cannot declare TARGET ID")
      val limit = source.requireProperty("limit field")
      val identity = source.requireProperty("identity field")
      if (limit != "limit")
        invalid("unsupported declaration", source.source, "LIMIT FIELD must be 'limit'")
      val maximum = source.requireProperty("max rows")
      val rows = scala.util.Try(maximum.toInt).toOption.filter(_ > 0).getOrElse(
        invalid("unsupported declaration", source.source, "MAX ROWS must be a positive Int")
      )
      if (input.size != 1 || input.head.name != limit ||
          !input.head.typeName.equalsIgnoreCase("int") || input.head.multiplicity != MOne)
        invalid("incompatible binding", source.source, "list requires exactly one required Int LIMIT FIELD")
      def _required_(name: String, types: Set[String]): Unit = {
        val fields = output.filter(_.name == name)
        if (fields.size != 1 || !types(fields.head.typeName.toLowerCase(java.util.Locale.ROOT)) || fields.head.multiplicity != MOne)
          invalid("incompatible binding", source.source, s"list output requires one required $name with a compatible type")
      }
      _required_(identity, Set("string"))
      _required_("revision", Set("integer"))
      Some(Declaration(limit, rows, identity))
    }
  }
}

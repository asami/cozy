package cozy.modeler

import java.util.Locale
import org.goldenport.RAISE
import org.goldenport.kaleidox.{CmlSectionFormat, Model => KaleidoxModel}
import org.goldenport.kaleidox.model.SimpleModelerUtils
import org.goldenport.parser.LogicalSection
import org.goldenport.record.v2.{MOne, Multiplicity}
import org.smartdox.parser.Dox2Parser

private[modeler] object CqrsModelSource {
  final case class Location(sectionPath: Vector[String], line: Option[Int]) {
    override def toString: String =
      sectionPath.mkString("/") + line.fold("")(number => s" (line $number)")
  }

  final case class Field(name: String, typeName: String, multiplicity: Multiplicity, source: Location)

  final case class Declaration(section: LogicalSection, source: Location) {
    def name: String = section.nameForModel

    def children: Vector[Declaration] = section.sections.toVector.map { child =>
      Declaration(child, Location(source.sectionPath :+ child.nameForModel, child.location.flatMap(_.line)))
    }

    def childrenNamed(name: String): Vector[Declaration] =
      children.filter { child =>
        def _key_(value: String): String = value.toLowerCase(Locale.ROOT).filter(_.isLetterOrDigit)
        _key_(child.section.keyForModel) == _key_(name)
      }

    def childText(name: String): String = {
      val child = requireOne(this, name, childrenNamed(name))
      val text = child.section.blocks.text.trim
      if (text.nonEmpty) text else invalid("unsupported declaration", child.source, "expected a value")
    }

    def properties: Vector[(String, String)] = CmlSectionFormat.directKeyValues(section)

    def requireProperty(name: String): String = {
      val values = properties.collect { case (key, value) if key == name => value }
      values match {
        case Vector(value) => value
        case Vector() => invalid("missing declaration", source, s"requires '$name'")
        case _ => invalid("ambiguous declaration", source, s"repeated '$name': ${values.mkString(", ")}")
      }
    }

    def fields: Vector[Field] = {
      val containers = this +: childrenNamed("attribute")
      val fields = containers.flatMap { container =>
        val tables = Dox2Parser.parseSection(Dox2Parser.Config.default, container.section).tableList
        tables.toVector.flatMap(SimpleModelerUtils.toRecords).flatMap { row =>
          row.getStringCaseInsensitive(Vector("name")).map { name =>
            val location = container.source.copy(sectionPath = container.source.sectionPath :+ name)
            val datatype = row.getStringCaseInsensitive(Vector("type", "datatype")).getOrElse(
              invalid("unsupported declaration", location, "field requires a type")
            )
            val multiplicity = row.getStringCaseInsensitive(Vector("multiplicity")).fold[Multiplicity](MOne) { value =>
              Multiplicity.get(value).getOrElse(invalid("unsupported declaration", location, s"invalid multiplicity '$value'"))
            }
            Field(name, datatype, multiplicity, location)
          }
        }
      }
      val names = fields.map(_.name)
      names.diff(names.distinct).headOption.foreach { name =>
        invalid("ambiguous declaration", source, s"duplicate field '$name'")
      }
      fields
    }
  }

  def declarations(model: KaleidoxModel, kind: String): Vector[Declaration] = {
    // Kaleidox promotes SERVICE sections nested in COMPONENT to divisions. A
    // component's bare service names are ownership references, not definitions.
    val references = if (kind == "service") model.divisions.toVector.collect {
      case division: KaleidoxModel.ComponentDivision => division.section
    }.flatMap { section =>
      val root = Declaration(section, Location(Vector("COMPONENT"), None))
      root.children.flatMap(_.childrenNamed("service")).filter { service =>
        service.children.nonEmpty && service.children.forall { child =>
          child.children.isEmpty && child.section.blocks.text.trim.isEmpty
        }
      }.map(_.section)
    } else Vector.empty
    model.divisions.toVector.flatMap {
      case division: Product =>
        division.productIterator.collectFirst { case section: LogicalSection
            if section.keyForModel.toLowerCase(Locale.ROOT) == kind && !references.exists(_ eq section) =>
          Declaration(section, Location(Vector(kind.toUpperCase(Locale.ROOT)), section.location.flatMap(_.line)))
        }.toVector.flatMap(_.children)
      case _ => Vector.empty
    }
  }

  def requireOne(referrer: Declaration, name: String, candidates: Vector[Declaration]): Declaration =
    candidates match {
      case Vector(declaration) => declaration
      case Vector() => invalid("missing declaration", referrer.source, s"'$name' is not declared")
      case _ =>
        val paths = candidates.map(_.source).mkString(", ")
        invalid("ambiguous declaration", referrer.source, s"'$name' is declared at $paths")
    }

  def invalid(kind: String, source: Location, message: String): Nothing =
    RAISE.syntaxErrorFault(s"CQRS $kind at $source. $message.")
}

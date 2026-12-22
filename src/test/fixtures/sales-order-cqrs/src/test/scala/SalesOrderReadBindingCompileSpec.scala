import scala.compiletime.testing.typeCheckErrors
import org.scalatest.GivenWhenThen
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

final class SalesOrderReadBindingCompileSpec extends AnyWordSpec with Matchers with GivenWhenThen {
  "A typed read mapper binding" should {
    "reject a missing mapper and an incompatible result at Scala compilation" in {
      Given("the actual generated order and output types and authored mappers")
      When("the generated binding names a missing mapper")
      val missing = typeCheckErrors("""
        def binding(order: salesorder.entity.SalesOrder, revision: org.simplemodeling.model.datatype.EntityRevision): org.goldenport.Consequence[salesorder.value.SalesOrderSummary] =
          salesorder.application.SalesOrderReads.missing(order, revision)
      """)
      Then("the compiler rejects the unresolved symbol")
      missing should not be empty
      missing.exists(_.message.contains("missing")) shouldBe true

      When("the detail mapper is bound to the summary result")
      val incompatible = typeCheckErrors("""
        def binding(order: salesorder.entity.SalesOrder, revision: org.simplemodeling.model.datatype.EntityRevision): org.goldenport.Consequence[salesorder.value.SalesOrderSummary] =
          salesorder.application.SalesOrderReads.readDetail(order, revision)
      """)
      Then("the compiler rejects the incompatible result")
      incompatible should not be empty
      incompatible.exists(_.message.contains("SalesOrderDetail")) shouldBe true
    }
  }
}

package cozy.testing

import java.nio.charset.StandardCharsets.UTF_8
import java.util.Base64
import org.scalatest.Reporter
import org.scalatest.events.{Event, TestSucceeded}

/** Emits the exact test identity from ScalaTest's success event. */
final class AdmissionSuccessReporter extends Reporter {
  private val _encoder = Base64.getUrlEncoder.withoutPadding()

  override def apply(event: Event): Unit = event match {
    case success: TestSucceeded =>
      success.suiteClassName.foreach { suite =>
        val identity = Seq(suite, success.testName).map(value => _encoder.encodeToString(value.getBytes(UTF_8)))
        Console.println("CNCF-ADMISSION-V1 succeeded " + identity.mkString(":"))
      }
    case _ => ()
  }
}

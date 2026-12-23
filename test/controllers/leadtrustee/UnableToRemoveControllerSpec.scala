/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package controllers.leadtrustee

import java.time.LocalDate
import base.SpecBase
import models.BpMatchStatus.FullyMatched
import models.{CombinedPassportOrIdCard, LeadTrusteeIndividual, Name, UkAddress}
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito
import org.mockito.Mockito.when
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import services.TrustService
import views.html.leadtrustee.UnableToRemoveView

import scala.concurrent.Future

class UnableToRemoveControllerSpec extends SpecBase {

  "UnableToRemoveController" must {

    val name = "Test Name"

    "return OK and the correct view for a GET" in {

      val mockTrustService = Mockito.mock(classOf[TrustService])

      val lt = LeadTrusteeIndividual(
        bpMatchStatus = Some(FullyMatched),
        name = Name("Test", None, "Name"),
        dateOfBirth = LocalDate.parse("1983-09-24"),
        phoneNumber = "1234567890",
        None,
        identification = CombinedPassportOrIdCard("Great Briton", "12345678654", LocalDate.parse("1970-09-24")),
        address = UkAddress("Test Line 1", "Test Line 2", None, None, "AB1 1BA")
      )

      when(mockTrustService.getLeadTrustee(any())(using any(), any())).thenReturn(Future.successful(Some(lt)))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[TrustService].toInstance(mockTrustService))
        .build()

      val request = FakeRequest(GET, routes.UnableToRemoveController.onPageLoad().url)

      val result = route(application, request).value

      val view = application.injector.instanceOf[UnableToRemoveView]

      status(result) mustEqual OK

      contentAsString(result) mustEqual
        view(name)(using request, messages).toString

      application.stop()
    }

    "redirect to AddToPage when no name is found for lead trustee" in {

      val mockTrustService = Mockito.mock(classOf[TrustService])

      when(mockTrustService.getLeadTrustee(any())(using any(), any())).thenReturn(Future.successful(None))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(
          bind[TrustService].toInstance(mockTrustService)
        )
        .build()

      val request = FakeRequest(GET, routes.UnableToRemoveController.onPageLoad().url)

      val result = route(application, request).value

      status(result) mustEqual SEE_OTHER

      redirectLocation(result).value mustEqual controllers.routes.AddATrusteeController.onPageLoad().url

      application.stop()
    }
  }

}

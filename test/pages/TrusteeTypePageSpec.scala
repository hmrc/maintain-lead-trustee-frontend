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

package pages

import models.TrusteeType
import models.TrusteeType.{LeadTrustee, Trustee}
import pages.behaviours.PageBehaviours
import play.api.libs.json.{JsPath, Json}

class TrusteeTypePageSpec extends PageBehaviours {

  private val leadTrusteeData = Json.obj("individual" -> Json.obj("name" -> "Lead"))
  private val trusteeData     = Json.obj("organisation" -> Json.obj("name" -> "Trustee"))

  private val initialData     = Json.obj(
    "trusteeType" -> "leadTrustee",
    "leadtrustee" -> leadTrusteeData,
    "trustee"     -> trusteeData,
    "other"       -> "unchanged"
  )

  "TrusteeTypePage" must {
    "use the trustee type path" in {
      TrusteeTypePage.path     mustBe (JsPath \ "trusteeType")
      TrusteeTypePage.toString mustBe "trusteeType"
    }

    "remove trustee answers when the lead trustee is selected" in {
      val answers = emptyUserAnswers.copy(data = initialData)
      val result  = answers.set(TrusteeTypePage, LeadTrustee).success.value

      result.get(TrusteeTypePage) mustBe Some(LeadTrustee)
      result.data                 mustBe Json.obj(
        "trusteeType" -> "leadTrustee",
        "leadtrustee" -> leadTrusteeData,
        "other"       -> "unchanged"
      )
    }

    "remove lead trustee answers when a trustee is selected" in {
      val answers = emptyUserAnswers.copy(data = initialData)
      val result  = answers.set(TrusteeTypePage, Trustee).success.value

      result.get(TrusteeTypePage) mustBe Some(Trustee)
      result.data                 mustBe Json.obj(
        "trusteeType" -> "trustee",
        "trustee"     -> trusteeData,
        "other"       -> "unchanged"
      )
    }

    "leave answers unchanged when no trustee type is supplied" in {
      val answers = emptyUserAnswers.copy(data = initialData)

      answers.set(TrusteeTypePage, Option.empty[TrusteeType]).success.value mustBe answers
    }

    "preserve both trustee branches when the trustee type is removed" in {
      val answers = emptyUserAnswers.copy(data = initialData)
      val result  = answers.remove(TrusteeTypePage).success.value

      result.get(TrusteeTypePage) mustBe None
      result.data                 mustBe Json.obj(
        "leadtrustee" -> leadTrusteeData,
        "trustee"     -> trusteeData,
        "other"       -> "unchanged"
      )
    }
  }

}

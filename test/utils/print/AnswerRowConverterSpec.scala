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

package utils.print

import base.SpecBase
import models.IndividualOrBusiness
import pages.leadtrustee.IndividualOrBusinessPage

class AnswerRowConverterSpec extends SpecBase {

  "enumQuestion" must {
    "respect whether the answer can be edited" in {
      val answers = emptyUserAnswers.set(IndividualOrBusinessPage, IndividualOrBusiness.Individual).success.value
      val bound   = injector.instanceOf[AnswerRowConverter].bind(answers, "Trustee")

      val editable    = bound
        .enumQuestion(
          IndividualOrBusinessPage,
          "leadtrustee.individualOrBusiness",
          "/change",
          "individualOrBusiness"
        )
        .value
      val nonEditable = bound
        .enumQuestion(
          IndividualOrBusinessPage,
          "leadtrustee.individualOrBusiness",
          "/change",
          "individualOrBusiness",
          canEdit = false
        )
        .value

      editable.canEdit                 mustBe true
      nonEditable.canEdit              mustBe false
      nonEditable.copy(canEdit = true) mustBe editable
    }
  }

}

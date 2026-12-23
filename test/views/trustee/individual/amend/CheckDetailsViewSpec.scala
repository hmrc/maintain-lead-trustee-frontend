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

package views.trustee.individual.amend

import play.twirl.api.{Html, HtmlFormat}
import viewmodels.{AnswerRow, AnswerSection}
import views.behaviours.ViewBehaviours
import views.html.trustee.individual.amend.CheckDetailsView

class CheckDetailsViewSpec extends ViewBehaviours {

  val messageKeyPrefix = "trustee.checkDetails"
  val index            = 0

  "CheckDetails view" must {

    val view = viewFor[CheckDetailsView](Some(emptyUserAnswers))

    def applyView(): HtmlFormat.Appendable =
      view.apply(AnswerSection(None, Seq()), index)(using fakeRequest, messages)

    behave like normalPage(applyView(), messageKeyPrefix)

    behave like pageWithBackLink(applyView())

    behave like pageWithASubmitButton(applyView())

    "render the supplied answers and index through the generated template methods" in {
      val answers         = AnswerSection(None, Seq(AnswerRow("Trustee name", Html("Jane Smith"), Some("/change"))))
      val request         = fakeRequest
      val requestMessages = messages
      val trusteeIndex    = 3
      val rendered        = Seq(
        view.apply(answers, trusteeIndex)(using request, requestMessages),
        view.render(answers, trusteeIndex, request, requestMessages),
        view.f(answers, trusteeIndex)(request, requestMessages)
      )

      rendered.foreach { html =>
        val doc = asDocument(html)
        doc.select(".govuk-summary-list__key").text()             mustBe "Trustee name"
        doc.select(".govuk-summary-list__value").text()           mustBe "Jane Smith"
        doc.select(".govuk-summary-list__actions a").attr("href") mustBe "/change"
        doc.select("form").attr("action")                         mustBe
          controllers.trustee.individual.amend.routes.CheckDetailsController.onSubmit(trusteeIndex).url
      }
    }

    "return the same view from its generated reference" in {
      view.ref must be theSameInstanceAs view
    }
  }

}

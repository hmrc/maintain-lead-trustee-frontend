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

package views

import play.twirl.api.Html
import viewmodels.{AnswerRow, AnswerSection}
import views.behaviours.ViewBehaviours
import views.html.CheckYourAnswersView

class CheckYourAnswersViewSpec extends ViewBehaviours {

  private val view         = viewFor[CheckYourAnswersView](Some(emptyUserAnswers))
  private val emptyAnswers = AnswerSection(None, Nil)

  "CheckYourAnswersView" must {

    behave like normalPage(view(emptyAnswers)(using fakeRequest, messages), "checkYourAnswers")

    behave like pageWithoutBackLink(view(emptyAnswers)(using fakeRequest, messages))

    "render an empty answer section" in {
      val doc = asDocument(view(emptyAnswers)(using fakeRequest, messages))

      doc.select("dl.govuk-summary-list").size()     mustBe 1
      doc.select(".govuk-summary-list__row").isEmpty mustBe true
    }

    "render answers and their actions through the generated template methods" in {
      val answers  = AnswerSection(
        None,
        Seq(
          AnswerRow("Name", Html("<strong>Jane Doe</strong>"), Some("/name")),
          AnswerRow("Date of birth", Html("1 January 2000"), None, canEdit = false)
        )
      )
      val rendered = Seq(
        view.apply(answers)(using fakeRequest, messages),
        view.render(answers, fakeRequest, messages),
        view.f(answers)(fakeRequest, messages)
      )

      rendered.foreach { html =>
        val doc  = asDocument(html)
        val rows = doc.select("dl.govuk-summary-list > .govuk-summary-list__row")

        assertPageTitleEqualsMessage(doc, "checkYourAnswers.heading")
        rows.size()                                                            mustBe 2
        rows.get(0).selectFirst("dt").text()                                   mustBe "Name"
        rows.get(0).selectFirst("dd.govuk-summary-list__value strong").text()  mustBe "Jane Doe"
        rows.get(0).selectFirst(".govuk-summary-list__actions a").attr("href") mustBe "/name"
        rows.get(1).selectFirst("dt").text()                                   mustBe "Date of birth"
        rows.get(1).selectFirst("dd.govuk-summary-list__value").text()         mustBe "1 January 2000"
        rows.get(1).selectFirst(".govuk-tag--grey").ownText()                  mustBe messages("site.cannot.change")
        rows.get(1).select(".govuk-summary-list__actions a").isEmpty           mustBe true
      }
    }

    "return the same view from its generated reference" in {
      view.ref must be theSameInstanceAs view
    }
  }

}

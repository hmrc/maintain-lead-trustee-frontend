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

package views.trustee.individual.add

import forms.DateAddedToTrustFormProvider
import models.Name
import play.api.data.Form
import play.twirl.api.HtmlFormat
import views.behaviours.QuestionViewBehaviours
import views.html.trustee.individual.add.WhenAddedView

import java.time.LocalDate

class WhenAddedViewSpec extends QuestionViewBehaviours[LocalDate] {

  val messageKeyPrefix = "trustee.whenAdded"
  val name: Name       = Name("First", Some("Middle"), "Last")

  override val form: Form[LocalDate] =
    new DateAddedToTrustFormProvider().withPrefixAndTrustStartDate(messageKeyPrefix, LocalDate.now())

  "WhenAdded view" must {

    val view = viewFor[WhenAddedView](Some(emptyUserAnswers))

    def applyView(form: Form[?]): HtmlFormat.Appendable =
      view.apply(form, name.displayName)(using fakeRequest, messages)

    behave like dynamicTitlePage(applyView(form), messageKeyPrefix, name.displayName)

    behave like pageWithBackLink(applyView(form))

    behave like pageWithHint(form, applyView, messageKeyPrefix + ".hint")

    "fields" must {

      behave like pageWithDateFields(
        form,
        applyView,
        messageKeyPrefix,
        "value",
        name.displayName
      )
    }

    behave like pageWithASubmitButton(applyView(form))

    "render the supplied form and trustee name through the generated template methods" in {
      val request         = fakeRequest
      val requestMessages = messages
      val filledForm      = form.fill(LocalDate.of(2020, 3, 5))
      val rendered        = Seq(
        view.apply(filledForm, name.displayName)(using request, requestMessages),
        view.render(filledForm, name.displayName, request, requestMessages),
        view.f(filledForm, name.displayName)(request, requestMessages)
      )

      rendered.foreach { html =>
        val doc = asDocument(html)
        doc.select("h1").text()                         mustBe requestMessages("trustee.whenAdded.heading", name.displayName)
        doc.getElementById("value.day").attr("value")   mustBe "5"
        doc.getElementById("value.month").attr("value") mustBe "3"
        doc.getElementById("value.year").attr("value")  mustBe "2020"
        doc.select("form").attr("action")               mustBe
          controllers.trustee.individual.add.routes.WhenAddedController.onSubmit().url
      }
    }

    "return the same view from its generated reference" in {
      view.ref must be theSameInstanceAs view
    }
  }

}

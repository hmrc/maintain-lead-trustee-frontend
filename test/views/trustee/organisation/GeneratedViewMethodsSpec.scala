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

package views.trustee.organisation

import controllers.trustee.organisation.routes
import models.CheckMode
import play.api.data.Form
import play.api.data.Forms.{single, text}
import play.twirl.api.Html
import utils.InputOption
import viewmodels.{AnswerRow, AnswerSection}
import views.behaviours.ViewBehaviours
import views.html.trustee.organisation.*
import views.html.trustee.organisation.amend.CheckDetailsView as AmendCheckDetailsView

class GeneratedViewMethodsSpec extends ViewBehaviours {

  private val trusteeName     = "Example trustee"
  private val request         = fakeRequest
  private val requestMessages = messages
  private val options         = Seq(InputOption("FR", "France"))
  private val yesForm         = Form(single("value" -> text)).fill("true")
  private val textForm        = Form(single("value" -> text)).fill("1234567890")
  private val countryForm     = Form(single("value" -> text)).fill("FR")
  private val addressForm     = Form(single("line1" -> text)).fill("Example street")

  private def check(
    view: AnyRef,
    reference: AnyRef,
    rendered: Seq[Html],
    heading: String,
    action: String,
    selector: String,
    attribute: String,
    value: String
  ): Unit = {
    reference must be theSameInstanceAs view
    rendered.foreach { html =>
      val doc = asDocument(html)
      doc.select("h1").text()           mustBe heading
      doc.select("form").attr("action") mustBe action
      val element = doc.select(selector)
      element.size()          mustBe 1
      element.attr(attribute) mustBe value
    }
  }

  "Organisation views" must {
    "render the address yes/no view through its generated methods" in {
      val view = viewFor[AddressYesNoView](Some(emptyUserAnswers))
      check(
        view,
        view.ref,
        Seq(
          view.apply(yesForm, CheckMode, trusteeName)(using request, requestMessages),
          view.render(yesForm, CheckMode, trusteeName, request, requestMessages),
          view.f(yesForm, CheckMode, trusteeName)(request, requestMessages)
        ),
        requestMessages("trustee.organisation.addressYesNo.heading", trusteeName),
        routes.AddressYesNoController.onSubmit(CheckMode).url,
        "#value-yes[checked]",
        "value",
        "true"
      )
    }

    "render the UK address yes/no view through its generated methods" in {
      val view = viewFor[AddressInTheUkYesNoView](Some(emptyUserAnswers))
      check(
        view,
        view.ref,
        Seq(
          view.apply(yesForm, CheckMode, trusteeName)(using request, requestMessages),
          view.render(yesForm, CheckMode, trusteeName, request, requestMessages),
          view.f(yesForm, CheckMode, trusteeName)(request, requestMessages)
        ),
        requestMessages("trustee.organisation.addressInTheUkYesNo.heading", trusteeName),
        routes.AddressInTheUkYesNoController.onSubmit(CheckMode).url,
        "#value-yes[checked]",
        "value",
        "true"
      )
    }

    "render the country of residence yes/no view through its generated methods" in {
      val view = viewFor[CountryOfResidenceYesNoView](Some(emptyUserAnswers))
      check(
        view,
        view.ref,
        Seq(
          view.apply(yesForm, CheckMode, trusteeName)(using request, requestMessages),
          view.render(yesForm, CheckMode, trusteeName, request, requestMessages),
          view.f(yesForm, CheckMode, trusteeName)(request, requestMessages)
        ),
        requestMessages("trustee.organisation.countryOfResidenceYesNo.heading", trusteeName),
        routes.CountryOfResidenceYesNoController.onSubmit(CheckMode).url,
        "#value-yes[checked]",
        "value",
        "true"
      )
    }

    "render the UK country of residence yes/no view through its generated methods" in {
      val view = viewFor[CountryOfResidenceInTheUkYesNoView](Some(emptyUserAnswers))
      check(
        view,
        view.ref,
        Seq(
          view.apply(yesForm, CheckMode, trusteeName)(using request, requestMessages),
          view.render(yesForm, CheckMode, trusteeName, request, requestMessages),
          view.f(yesForm, CheckMode, trusteeName)(request, requestMessages)
        ),
        requestMessages("trustee.organisation.countryOfResidenceInTheUkYesNo.heading", trusteeName),
        routes.CountryOfResidenceInTheUkYesNoController.onSubmit(CheckMode).url,
        "#value-yes[checked]",
        "value",
        "true"
      )
    }

    "render the UTR yes/no view through its generated methods" in {
      val view = viewFor[UtrYesNoView](Some(emptyUserAnswers))
      check(
        view,
        view.ref,
        Seq(
          view.apply(yesForm, CheckMode, trusteeName)(using request, requestMessages),
          view.render(yesForm, CheckMode, trusteeName, request, requestMessages),
          view.f(yesForm, CheckMode, trusteeName)(request, requestMessages)
        ),
        requestMessages("trustee.organisation.utrYesNo.heading", trusteeName),
        routes.UtrYesNoController.onSubmit(CheckMode).url,
        "#value-yes[checked]",
        "value",
        "true"
      )
    }

    "render the UTR view through its generated methods" in {
      val view = viewFor[UtrView](Some(emptyUserAnswers))
      check(
        view,
        view.ref,
        Seq(
          view.apply(textForm, CheckMode, trusteeName)(using request, requestMessages),
          view.render(textForm, CheckMode, trusteeName, request, requestMessages),
          view.f(textForm, CheckMode, trusteeName)(request, requestMessages)
        ),
        requestMessages("trustee.organisation.utr.heading", trusteeName),
        routes.UtrController.onSubmit(CheckMode).url,
        "#value",
        "value",
        "1234567890"
      )
    }

    "render the name view through its generated methods" in {
      val view = viewFor[NameView](Some(emptyUserAnswers))
      check(
        view,
        view.ref,
        Seq(
          view.apply(textForm, CheckMode)(using request, requestMessages),
          view.render(textForm, CheckMode, request, requestMessages),
          view.f(textForm, CheckMode)(request, requestMessages)
        ),
        requestMessages("trustee.organisation.name.heading"),
        routes.NameController.onSubmit(CheckMode).url,
        "#value",
        "value",
        "1234567890"
      )
    }

    "render the UK address view through its generated methods" in {
      val view = viewFor[UkAddressView](Some(emptyUserAnswers))
      check(
        view,
        view.ref,
        Seq(
          view.apply(addressForm, CheckMode, trusteeName)(using request, requestMessages),
          view.render(addressForm, CheckMode, trusteeName, request, requestMessages),
          view.f(addressForm, CheckMode, trusteeName)(request, requestMessages)
        ),
        requestMessages("trustee.organisation.ukAddress.heading", trusteeName),
        routes.UkAddressController.onSubmit(CheckMode).url,
        "#line1",
        "value",
        "Example street"
      )
    }

    "render the non-UK address view through its generated methods" in {
      val view     = viewFor[NonUkAddressView](Some(emptyUserAnswers))
      val rendered = Seq(
        view.apply(addressForm, CheckMode, options, trusteeName)(using request, requestMessages),
        view.render(addressForm, CheckMode, options, trusteeName, request, requestMessages),
        view.f(addressForm, CheckMode, options, trusteeName)(request, requestMessages)
      )
      check(
        view,
        view.ref,
        rendered,
        requestMessages("trustee.organisation.nonUkAddress.heading", trusteeName),
        routes.NonUkAddressController.onSubmit(CheckMode).url,
        "#line1",
        "value",
        "Example street"
      )
      rendered.foreach(html => asDocument(html).select("select[name=country] option[value=FR]").text() mustBe "France")
    }

    "render the country of residence view through its generated methods" in {
      val view     = viewFor[CountryOfResidenceView](Some(emptyUserAnswers))
      val rendered = Seq(
        view.apply(countryForm, CheckMode, options, trusteeName)(using request, requestMessages),
        view.render(countryForm, CheckMode, options, trusteeName, request, requestMessages),
        view.f(countryForm, CheckMode, options, trusteeName)(request, requestMessages)
      )
      check(
        view,
        view.ref,
        rendered,
        requestMessages("trustee.organisation.countryOfResidence.heading", trusteeName),
        routes.CountryOfResidenceController.onSubmit(CheckMode).url,
        "select[name=value] option[value=FR][selected]",
        "value",
        "FR"
      )
    }

    "render the amend check details view through its generated methods" in {
      val view     = viewFor[AmendCheckDetailsView](Some(emptyUserAnswers))
      val answers  = AnswerSection(None, Seq(AnswerRow("Organisation name", Html("Example Ltd"), Some("/change"))))
      val index    = 3
      val rendered = Seq(
        view.apply(answers, index)(using request, requestMessages),
        view.render(answers, index, request, requestMessages),
        view.f(answers, index)(request, requestMessages)
      )
      check(
        view,
        view.ref,
        rendered,
        requestMessages("trustee.checkDetails.heading"),
        controllers.trustee.organisation.amend.routes.CheckDetailsController.onSubmit(index).url,
        ".govuk-summary-list__actions a",
        "href",
        "/change"
      )
      rendered.foreach { html =>
        val doc = asDocument(html)
        doc.select(".govuk-summary-list__key").text()   mustBe "Organisation name"
        doc.select(".govuk-summary-list__value").text() mustBe "Example Ltd"
      }
    }
  }

}

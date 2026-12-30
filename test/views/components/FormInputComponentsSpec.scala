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

package views.components

import play.api.data.{Field, Form, FormError}
import play.api.data.Forms.{single, text}
import uk.gov.hmrc.govukfrontend.views.html.components.{CheckboxItem, Text}
import utils.InputOption
import views.ViewSpecBase
import views.html.components.{InputCheckboxes, InputEmail, InputHidden, InputSelect, InputText, InputTextArea}

class FormInputComponentsSpec extends ViewSpecBase {

  private val form           = Form(single("value" -> text))
  private val emptyField     = form("value")
  private val populatedField = form.bind(Map("value" -> "saved"))("value")

  private val errorField: Field =
    form
      .bind(Map("value" -> "saved"))
      .copy(errors = Seq(FormError("value", "site.hidden-delete", Seq("record"))))("value")

  private lazy val checkboxes = viewFor[InputCheckboxes]()
  private lazy val textArea   = viewFor[InputTextArea]()
  private lazy val inputText  = viewFor[InputText]()
  private lazy val email      = viewFor[InputEmail]()
  private lazy val hidden     = viewFor[InputHidden]()
  private lazy val select     = viewFor[InputSelect]()

  private val items = Seq(
    CheckboxItem(content = Text("First choice"), value = "first", checked = true),
    CheckboxItem(content = Text("Second choice"), value = "second")
  )

  private val options = Seq(InputOption("first", "First choice"), InputOption("saved", "Saved choice"))

  "InputCheckboxes" must {
    "render a default legend and supplied checkbox states without hint or error" in {
      val doc = asDocument(checkboxes(emptyField, "Choose", inputs = items)(using messages))

      doc.selectFirst("legend").text()                                mustBe "Choose"
      doc.selectFirst("legend").hasClass("govuk-fieldset__legend--l") mustBe true
      doc.select("legend h1").size()                                  mustBe 0
      doc.select("input[type=checkbox][name=value]").size()           mustBe 2
      doc.selectFirst("input[value=first]").hasAttr("checked")        mustBe true
      doc.selectFirst("input[value=second]").hasAttr("checked")       mustBe false
      doc.select(".govuk-hint, .govuk-error-message").size()          mustBe 0
    }

    "render the heading legend, hint and translated field error" in {
      val doc = asDocument(
        checkboxes(
          errorField,
          "Choose",
          legendClass = Some("custom-legend"),
          hint = Some("Choose all"),
          trackGa = true,
          legendAsHeading = true,
          inputs = items
        )(using messages)
      )

      doc.selectFirst("legend").hasClass("custom-legend")                      mustBe true
      doc.selectFirst("legend h1").text()                                      mustBe "Choose"
      doc.selectFirst(".govuk-hint").text()                                    mustBe "Choose all"
      doc.selectFirst(".govuk-error-message").text()                             must include(messages("site.hidden-delete", "record"))
      doc.selectFirst(".govuk-form-group").hasClass("govuk-form-group--error") mustBe true
    }
  }

  "InputTextArea" must {
    "render the default rows and label with no optional content" in {
      val doc   = asDocument(textArea(emptyField, "Details")(using messages))
      val input = doc.selectFirst("textarea#value")

      input.attr("name")                                             mustBe "value"
      input.attr("rows")                                             mustBe "5"
      input.text()                                                   mustBe ""
      doc.selectFirst("label[for=value]").hasClass("govuk-label--l") mustBe true
      doc.select(".govuk-hint, .govuk-error-message, h1").size()     mustBe 0
    }

    "render custom content, a retained value and a translated error" in {
      val doc   = asDocument(
        textArea(
          errorField,
          "Details",
          labelAsHeading = true,
          inputClass = Some("custom-input"),
          labelClass = Some("custom-label"),
          hint = Some("Provide details"),
          rows = 8
        )(using messages)
      )
      val input = doc.selectFirst("textarea#value")

      doc.selectFirst("h1 label").text()                mustBe "Details"
      doc.selectFirst("label").hasClass("custom-label") mustBe true
      doc.selectFirst(".govuk-hint").text()             mustBe "Provide details"
      input.hasClass("custom-input")                    mustBe true
      input.hasClass("govuk-textarea--error")           mustBe true
      input.attr("rows")                                mustBe "8"
      input.text()                                      mustBe "saved"
      doc.selectFirst(".govuk-error-message").text()      must include(messages("site.hidden-delete", "record"))
    }
  }

  "InputText" must {
    "render defaults without optional content or readonly" in {
      val doc   = asDocument(inputText(emptyField, "Name")(using messages))
      val input = doc.selectFirst("input#value")

      input.attr("type")                                                                                     mustBe "text"
      input.attr("name")                                                                                     mustBe "value"
      input.attr("spellcheck")                                                                               mustBe "false"
      input.hasAttr("readonly")                                                                              mustBe false
      input.hasAttr("autocomplete")                                                                          mustBe false
      doc.select(".govuk-hint, .govuk-error-message, .govuk-input__prefix, .govuk-input__suffix, h1").size() mustBe 0
    }

    "render optional attributes and content with the value and error" in {
      val doc   = asDocument(
        inputText(
          errorField,
          "Amount",
          labelAsHeading = true,
          labelClass = Some("custom-label"),
          inputClass = Some("custom-input"),
          hint = Some("Enter an amount"),
          prefix = Some("GBP"),
          suffix = Some("per year"),
          autocomplete = Some("off"),
          inputMode = Some("decimal"),
          pattern = Some("[0-9.]*"),
          readOnly = true
        )(using messages)
      )
      val input = doc.selectFirst("input#value")

      doc.selectFirst("h1 label").text()                mustBe "Amount"
      doc.selectFirst("label").hasClass("custom-label") mustBe true
      doc.selectFirst(".govuk-hint").text()             mustBe "Enter an amount"
      doc.selectFirst(".govuk-input__prefix").text()    mustBe "GBP"
      doc.selectFirst(".govuk-input__suffix").text()    mustBe "per year"
      input.attr("value")                               mustBe "saved"
      input.attr("autocomplete")                        mustBe "off"
      input.attr("inputmode")                           mustBe "decimal"
      input.attr("pattern")                             mustBe "[0-9.]*"
      input.hasAttr("readonly")                         mustBe true
      input.hasClass("custom-input")                    mustBe true
      input.hasClass("govuk-input--error")              mustBe true
      doc.selectFirst(".govuk-error-message").text()      must include(messages("site.hidden-delete", "record"))
    }
  }

  "InputEmail" must {
    "render the email defaults without optional content" in {
      val doc   = asDocument(email(emptyField, "Email")(using messages))
      val input = doc.selectFirst("input#value")

      input.attr("type")                                                                                     mustBe "email"
      input.attr("name")                                                                                     mustBe "value"
      input.attr("autocomplete")                                                                             mustBe "email"
      input.attr("spellcheck")                                                                               mustBe "false"
      doc.selectFirst("label[for=value]").text()                                                             mustBe "Email"
      doc.select(".govuk-hint, .govuk-error-message, .govuk-input__prefix, .govuk-input__suffix, h1").size() mustBe 0
    }

    "render custom content and a translated error for the retained email" in {
      val doc   = asDocument(
        email(
          errorField,
          "Email",
          labelAsHeading = true,
          labelClass = Some("custom-label"),
          inputClass = Some("custom-input"),
          hint = Some("Use your email"),
          prefix = Some("From"),
          suffix = Some("contact"),
          inputMode = Some("email")
        )(using messages)
      )
      val input = doc.selectFirst("input#value")

      doc.selectFirst("h1 label").text()                mustBe "Email"
      doc.selectFirst("label").hasClass("custom-label") mustBe true
      doc.selectFirst(".govuk-hint").text()             mustBe "Use your email"
      doc.selectFirst(".govuk-input__prefix").text()    mustBe "From"
      doc.selectFirst(".govuk-input__suffix").text()    mustBe "contact"
      input.attr("value")                               mustBe "saved"
      input.attr("inputmode")                           mustBe "email"
      input.hasClass("custom-input")                    mustBe true
      input.hasClass("govuk-input--error")              mustBe true
      doc.selectFirst(".govuk-error-message").text()      must include(messages("site.hidden-delete", "record"))
    }
  }

  "InputHidden" must {
    "use a default only when the field has no value" in {
      val empty     = asDocument(hidden(emptyField)(using messages)).selectFirst("input#value")
      val default   = asDocument(hidden(emptyField, Some("fallback"))(using messages)).selectFirst("input#value")
      val populated = asDocument(hidden(populatedField, Some("fallback"))(using messages)).selectFirst("input#value")

      empty.attr("type")      mustBe "hidden"
      empty.attr("name")      mustBe "value"
      empty.hasAttr("value")  mustBe false
      default.attr("value")   mustBe "fallback"
      populated.attr("value") mustBe "saved"
    }
  }

  "InputSelect" must {
    "render the empty placeholder and options without a selected field value" in {
      val doc   = asDocument(select(emptyField, "Country", options = options)(using messages))
      val input = doc.selectFirst("select#value")

      input.attr("name")                                     mustBe "value"
      doc.selectFirst("label").hasClass("govuk-label--l")    mustBe true
      doc.select("option").size()                            mustBe 3
      doc.select("option").get(0).attr("value")              mustBe ""
      doc.select("option").get(0).text()                     mustBe ""
      doc.select("option[selected]").size()                  mustBe 0
      doc.select(".govuk-hint, .govuk-error-message").size() mustBe 0
    }

    "render the selected option, custom content, attributes and translated error" in {
      val doc   = asDocument(
        select(
          errorField,
          "Country",
          labelAsHeading = true,
          hint = Some("Choose a country"),
          placeholder = Some("Select one"),
          options = options,
          formGroupClasses = Set("custom-select"),
          labelClasses = Set("custom-label"),
          selectAttribute = Map("data-example" -> "example")
        )(using messages)
      )
      val input = doc.selectFirst("select#value")

      doc.selectFirst("h1 label").text()                mustBe "Country"
      doc.selectFirst("label").hasClass("custom-label") mustBe true
      doc.selectFirst(".govuk-hint").text()             mustBe "Choose a country"
      doc.select("option").get(0).text()                mustBe "Select one"
      doc.select("option[selected]").size()             mustBe 1
      doc.selectFirst("option[selected]").attr("value") mustBe "saved"
      doc.selectFirst("option[selected]").text()        mustBe "Saved choice"
      input.hasClass("custom-select")                   mustBe true
      input.attr("data-example")                        mustBe "example"
      doc.selectFirst(".govuk-error-message").text()      must include(messages("site.hidden-delete", "record"))
    }
  }

}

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

import forms.{NonUkAddressFormProvider, UkAddressFormProvider}
import org.jsoup.nodes.Document
import play.api.data.{Form, FormError}
import play.api.data.Forms.{single, text}
import uk.gov.hmrc.govukfrontend.views.viewmodels.content.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.radios.RadioItem
import utils.InputOption
import views.ViewSpecBase
import views.html.components.{InputDate, InputRadio, InputYesNo, InputYesNoDontKnow, InternationalAddress, UkAddress}

import scala.jdk.CollectionConverters.*

class SelectionComponentsSpec extends ViewSpecBase {

  private lazy val radio         = viewFor[InputRadio]()
  private lazy val yesNo         = viewFor[InputYesNo]()
  private lazy val yesNoDontKnow = viewFor[InputYesNoDontKnow]()
  private lazy val date          = viewFor[InputDate]()
  private lazy val ukAddress     = viewFor[UkAddress]()
  private lazy val international = viewFor[InternationalAddress]()

  private val emptyForm = Form(single("value" -> text))

  private def field(value: Option[String] = None) =
    value.fold(emptyForm)(emptyForm.fill)("value")

  private def errorText(doc: Document): String = doc.select(".govuk-error-message").text()

  "InputRadio" must {
    val items = Seq(
      RadioItem(value = Some("one"), content = Text("First")),
      RadioItem(value = Some("two"), content = Text("Second"), checked = true)
    )

    "render supplied choices, a custom heading, hint and translated error without inline layout" in {
      val invalid =
        emptyForm.withError(FormError("value", "leadtrustee.individual.dateOfBirth.error.required", Seq("day")))
      val doc     = asDocument(
        radio(
          invalid("value"),
          "Choose one",
          legendClass = Some("custom-legend"),
          hint = Some("Choose carefully"),
          legendAsHeading = true,
          inputs = items,
          inline = false
        )(using messages)
      )

      doc.select("legend.custom-legend h1").text()                mustBe "Choose one"
      doc.select(".govuk-hint").text()                            mustBe "Choose carefully"
      doc.select(".govuk-radios--inline").isEmpty                 mustBe true
      doc.select("input[name=value]").size()                      mustBe 2
      doc.select("input[value=two]").hasAttr("checked")           mustBe true
      doc.select(".govuk-radios__label").eachText().asScala.toSeq mustBe Seq("First", "Second")
      errorText(doc)                                                must include(messages("leadtrustee.individual.dateOfBirth.error.required", "day"))
    }

    "use the default inline layout and an ordinary legend without hint or error" in {
      val doc = asDocument(radio(field(), "Choose", inputs = items)(using messages))
      doc.select(".govuk-radios--inline").size()                         mustBe 1
      doc.select("legend.govuk-fieldset__legend--l").text()              mustBe "Choose"
      doc.select("legend h1, .govuk-hint, .govuk-error-message").isEmpty mustBe true
    }
  }

  "InputYesNo" must {
    "retain the selected answer and disable only alternatives in read-only mode" in {
      for {
        selected <- Seq("true", "false")
        readOnly <- Seq(false, true)
      } {
        val doc = asDocument(
          yesNo(
            field(Some(selected)),
            label = "Are you sure?",
            hint = Some("Choose yes or no"),
            legendClass = Some("custom-legend"),
            legendAsHeading = false,
            readOnly = readOnly
          )(using messages)
        )
        doc.select("legend.custom-legend").text() mustBe "Are you sure?"
        doc.select("legend h1").isEmpty           mustBe true
        doc.select(".govuk-hint").text()          mustBe "Choose yes or no"
        for ((id, value) <- Seq("yes" -> "true", "no" -> "false")) {
          val input = doc.getElementById(s"value-$id")
          input.attr("name")                         mustBe "value"
          input.attr("value")                        mustBe value
          input.hasAttr("checked")                   mustBe (selected == value)
          input.hasAttr("disabled")                  mustBe (readOnly && selected != value)
          doc.select(s"label[for=value-$id]").text() mustBe messages(s"site.$id")
        }
      }
    }

    "show a translated error and disable both choices when read-only with no answer" in {
      val invalid = emptyForm.withError("value", "trustee.individual.dateOfBirthYesNo.error.required")
      val doc     = asDocument(yesNo(invalid("value"), readOnly = true)(using messages))
      doc.select("legend h1").isEmpty      mustBe true
      doc.select("input[disabled]").size() mustBe 2
      doc.select("input[checked]").isEmpty mustBe true
      errorText(doc)                         must include(messages("trustee.individual.dateOfBirthYesNo.error.required"))

      val labelled = asDocument(yesNo(field(), label = "Are you sure?")(using messages))
      labelled.select("legend.govuk-fieldset__legend--l h1").text() mustBe "Are you sure?"
      labelled.select(".govuk-hint, .govuk-error-message").isEmpty  mustBe true
    }
  }

  "InputYesNoDontKnow" must {
    "render every selected state and keep only the selected choice enabled when disabled" in {
      val choices = Seq("yes" -> "yes", "no" -> "no", "dontKnow" -> "dontKnow")
      for {
        selected <- choices.map(_._2)
        disabled <- Seq(false, true)
      } {
        val doc = asDocument(
          yesNoDontKnow(
            field(Some(selected)),
            "Do you know?",
            hint = Some("Select one"),
            legendClass = Some("custom-legend"),
            legendAsHeading = false,
            disabled = disabled
          )(using messages)
        )
        doc.select("legend.custom-legend").text()   mustBe "Do you know?"
        doc.select("legend h1").isEmpty             mustBe true
        doc.select(".govuk-hint").text()            mustBe "Select one"
        doc.select(".govuk-radios__divider").text() mustBe messages("site.or")
        for ((id, value) <- choices) {
          val input = doc.getElementById(s"value-$id")
          input.attr("name")        mustBe "value"
          input.attr("value")       mustBe value
          input.hasAttr("checked")  mustBe (selected == value)
          input.hasAttr("disabled") mustBe (disabled && selected != value)
          val key = if (id == "dontKnow") "site.iDontKnow" else s"site.$id"
          doc.select(s"label[for=value-$id]").text() mustBe messages(key)
        }
      }
    }

    "show the default heading and validation error with all choices disabled if no answer exists" in {
      val invalid = emptyForm.withError("value", "trustee.individual.dateOfBirthYesNo.error.required")
      val doc     = asDocument(yesNoDontKnow(invalid("value"), "Do you know?", disabled = true)(using messages))
      doc.select("legend.govuk-fieldset__legend--l h1").text() mustBe "Do you know?"
      doc.select(".govuk-hint").isEmpty                        mustBe true
      doc.select("input[disabled]").size()                     mustBe 3
      doc.select("input[checked]").isEmpty                     mustBe true
      errorText(doc)                                             must include(messages("trustee.individual.dateOfBirthYesNo.error.required"))
    }
  }

  "InputDate" must {
    "render the entered date as editable fields with the default non-heading legend" in {
      val form = emptyForm.copy(data = Map("value.day" -> "2", "value.month" -> "3", "value.year" -> "2001"))
      val doc  = asDocument(date(form("value"), "date.day")(using messages))
      doc.select("legend.govuk-fieldset__legend--l").text()              mustBe messages("date.day")
      doc.select("legend h1, .govuk-hint, .govuk-error-message").isEmpty mustBe true
      for ((part, value) <- Seq("day" -> "2", "month" -> "3", "year" -> "2001")) {
        val input = doc.getElementById(s"value.$part")
        input.attr("name")                                 mustBe s"value.$part"
        input.attr("value")                                mustBe value
        input.hasAttr("readonly")                          mustBe false
        input.hasClass("govuk-input--error")               mustBe false
        doc.select(s"""label[for="value.$part"]""").text() mustBe messages(s"date.$part")
      }
    }

    "translate date error arguments, mark only affected fields and honour read-only and heading options" in {
      val invalid = emptyForm.withError(
        FormError(
          "value",
          "leadtrustee.individual.dateOfBirth.error.required.two",
          Seq("day", "year")
        )
      )
      val doc     = asDocument(
        date(
          invalid("value"),
          "date.month",
          legendClass = "custom-legend",
          hint = Some("site.address.uk.postcode.hint"),
          legendAsHeading = true,
          readOnly = true
        )(using messages)
      )
      doc.select("legend.custom-legend h1").text() mustBe messages("date.month")
      doc.select(".govuk-hint").text()             mustBe messages("site.address.uk.postcode.hint")
      errorText(doc)                                 must include(messages("leadtrustee.individual.dateOfBirth.error.required.two", "day", "year"))
      for (part <- Seq("day", "month", "year")) {
        val input = doc.getElementById(s"value.$part")
        input.hasAttr("readonly")            mustBe true
        input.hasClass("govuk-input--error") mustBe (part != "month")
      }
    }

    "mark all date fields when an error has no specific parts" in {
      val invalid = emptyForm.withError("value", "leadtrustee.individual.dateOfBirth.error.invalid")
      val doc     = asDocument(date(invalid("value"), "date.year")(using messages))
      Seq("day", "month", "year").foreach { part =>
        doc.getElementById(s"value.$part").hasClass("govuk-input--error") mustBe true
      }
      errorText(doc) must include(messages("leadtrustee.individual.dateOfBirth.error.invalid"))
    }
  }

  "UkAddress" must {
    "render labelled populated fields, autocomplete, postcode hint and field error under a heading" in {
      val form = new UkAddressFormProvider()()
        .bind(
          Map(
            "line1"    -> "1 High Street",
            "line2"    -> "District",
            "line3"    -> "Town",
            "line4"    -> "County",
            "postcode" -> "invalid"
          )
        )
        .withError("postcode", "ukAddress.error.postcode.invalidCharacters")
      val doc  = asDocument(ukAddress(form, "UK address")(using messages))
      doc.select("legend h1").text() mustBe "UK address"
      val fields = Seq(
        ("line1", "1 High Street", "address-line1"),
        ("line2", "District", "address-line2"),
        ("line3", "Town", "address-line3"),
        ("line4", "County", "address-level2"),
        ("postcode", "invalid", "postal-code")
      )
      fields.foreach { (name, value, autocomplete) =>
        val input = doc.getElementById(name)
        input.attr("value")                    mustBe value
        input.attr("autocomplete")             mustBe autocomplete
        doc.select(s"label[for=$name]").text() mustBe messages(s"site.address.uk.$name")
      }
      doc.getElementById("postcode").hasClass("govuk-input--error") mustBe true
      doc.select(".govuk-hint").text()                                 mustBe messages("site.address.uk.postcode.hint")
      errorText(doc)                                                     must include(messages("ukAddress.error.postcode.invalidCharacters"))
      doc.getElementById("line3").hasClass("govuk-!-width-two-thirds") mustBe true
      doc.getElementById("postcode").hasClass("govuk-input--width-10") mustBe true
    }

    "render a non-heading legend when requested" in {
      val doc = asDocument(ukAddress(new UkAddressFormProvider()(), "UK address", false)(using messages))
      doc.select("legend").text()                           mustBe "UK address"
      doc.select("legend h1, .govuk-error-message").isEmpty mustBe true
    }
  }

  "InternationalAddress" must {
    val countries = Seq(InputOption("FR", "France"), InputOption("IE", "Ireland"))

    "preserve address values and country selection with the accessible autocomplete attributes" in {
      val form = new NonUkAddressFormProvider()().bind(
        Map(
          "line1"   -> "10 Rue Example",
          "line2"   -> "District",
          "line3"   -> "Paris",
          "country" -> "FR"
        )
      )
      val doc  = asDocument(international(form, "Overseas address", countryOptions = countries)(using messages))
      doc.select("legend h1").text()                                    mustBe "Overseas address"
      for (
        (name, value, autocomplete) <- Seq(
                                         ("line1", "10 Rue Example", "address-line1"),
                                         ("line2", "District", "address-line2"),
                                         ("line3", "Paris", "address-level2")
                                       )
      ) {
        val input = doc.getElementById(name)
        input.attr("value")                    mustBe value
        input.attr("autocomplete")             mustBe autocomplete
        doc.select(s"label[for=$name]").text() mustBe messages(s"site.address.nonUk.$name")
      }
      val select = doc.getElementById("country")
      select.hasAttr("data-non-uk-countries")                           mustBe true
      doc.select("label[for=country]").text()                           mustBe messages("site.address.nonUk.country")
      doc.select("select#country option[value='']").text()              mustBe messages("site.address.country.select")
      doc.select("select#country option[value=FR][selected]").text()    mustBe "France"
      doc.select("select#country option[value=IE]").text()              mustBe "Ireland"
      doc.select("select#country option[value=IE]").hasAttr("selected") mustBe false
    }

    "show country errors and a non-heading legend without selecting a supplied country" in {
      val invalid = new NonUkAddressFormProvider()().withError("country", "nonUkAddress.error.country.required")
      val doc     = asDocument(international(invalid, "Overseas address", false, countries)(using messages))
      doc.select("legend").text()                                                  mustBe "Overseas address"
      doc.select("legend h1").isEmpty                                              mustBe true
      doc.select("option[value=FR][selected], option[value=IE][selected]").isEmpty mustBe true
      doc.getElementById("country").hasClass("govuk-select--error")                mustBe true
      errorText(doc)                                                                 must include(messages("nonUkAddress.error.country.required"))
    }
  }

}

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

import play.api.data.FormError
import play.api.i18n.{DefaultMessagesApi, Lang, MessagesImpl}
import play.twirl.api.Html
import viewmodels.{AnswerRow, AnswerSection, RadioOption}
import viewmodels.addAnother.AddRow
import views.ViewSpecBase
import views.html.components.*

import scala.jdk.CollectionConverters.*

class DisplayComponentsSpec extends ViewSpecBase {

  private def component[A: scala.reflect.ClassTag]: A = injector.instanceOf[A]

  private val testMessages = MessagesImpl(
    Lang("en"),
    new DefaultMessagesApi(
      Map(
        "en" -> Map(
          "site.warning"           -> "Warning",
          "example.warning"        -> "Take care",
          "example.caption"        -> "Trust for {0}",
          "example.caption.hidden" -> "Section:",
          "example.heading"        -> "Details for {0}"
        )
      )
    )
  )

  private val person = AddRow("Jane Doe", "Individual", "Change", "/change", Some("Remove"), Some("/remove"))

  "Warning" must {
    "render the translated warning and accessible icon fallback" in {
      val doc = asDocument(component[Warning]("example")(using testMessages))
      doc.selectFirst(".govuk-warning-text__text").text()                          must include("Take care")
      doc.selectFirst(".govuk-warning-text__text .govuk-visually-hidden").text() mustBe "Warning"
      doc.selectFirst(".govuk-warning-text__icon").attr("aria-hidden")           mustBe "true"
    }
  }

  "Button and SubmitButton" must {
    "render standard and start buttons with the requested labels" in {
      val normal = asDocument(component[Button]()(using messages)).selectFirst("button")
      normal.text()                mustBe messages("site.continue")
      normal.select("svg").isEmpty mustBe true

      val start = asDocument(component[Button]("site.save.continue", true)(using messages)).selectFirst("button")
      start.text()                          mustBe messages("site.save.continue")
      start.hasClass("govuk-button--start") mustBe true
      start.select("svg").size()            mustBe 1
    }

    "apply submit overrides without changing the submit id or default label" in {
      val default = asDocument(component[SubmitButton]()(using messages)).selectFirst("#submit")
      default.text()       mustBe messages("site.continue")
      default.attr("type") mustBe "submit"
      val custom = asDocument(component[SubmitButton](Some("site.save.continue"), Some("extra-class"))(using messages))
        .selectFirst("#submit")
      custom.text()                  mustBe messages("site.save.continue")
      custom.hasClass("extra-class") mustBe true
      custom.hasClass("button")      mustBe true
    }
  }

  "InsetText" must {
    "render the translated text at the prefixed id" in {
      val inset = asDocument(component[InsetText]("unableToRemove.paragraph.3", "trustee")(using messages))
        .selectFirst("#inset-text--trustee")
      inset.hasClass("govuk-inset-text") mustBe true
      inset.text()                       mustBe messages("unableToRemove.paragraph.3")
    }
  }

  "SubHeading and HeadingWithCaption" must {
    "include the accessible caption prefix only when requested" in {
      val sub     = component[SubHeading]
      val visible = asDocument(sub("example.caption", "Jane")(using testMessages))
      visible.selectFirst(".govuk-visually-hidden").text() mustBe "Section:"
      visible.selectFirst(".govuk-caption-l").text()       mustBe "Section: Trust for Jane"
      val hidden = asDocument(sub("example.caption", "Jane", false)(using testMessages))
      hidden.select(".govuk-visually-hidden").isEmpty mustBe true
      hidden.selectFirst(".govuk-caption-l").text()   mustBe "Trust for Jane"
    }

    "pass separate caption and heading parameters and the hidden-text flag through" in {
      val heading = component[HeadingWithCaption]
      val doc     = asDocument(heading("example", Some("Alex"), Some("Jane"), false)(using testMessages))
      doc.selectFirst("h1.govuk-heading-l .govuk-caption-l").text() mustBe "Trust for Jane"
      doc.selectFirst("h1").text()                                  mustBe "Trust for Jane Details for Alex"
      doc.select(".govuk-visually-hidden").isEmpty                  mustBe true

      val defaults = asDocument(heading("example")(using testMessages))
      defaults.selectFirst(".govuk-visually-hidden").text() mustBe "Section:"
      defaults.selectFirst("h1").text()                     mustBe "Section: Trust for Details for"
    }
  }

  "Link" must {
    "add secure new-window attributes only when requested" in {
      val link       = component[Link]
      val sameWindow = asDocument(link("/details", "details-link", "site.edit")(using messages)).selectFirst("a")
      sameWindow.attr("href")      mustBe "/details"
      sameWindow.id()              mustBe "details-link"
      sameWindow.text()            mustBe messages("site.edit")
      sameWindow.hasAttr("target") mustBe false
      sameWindow.hasAttr("rel")    mustBe false

      val newWindow = asDocument(link("/help", "help-link", "site.back", true)(using messages)).selectFirst("a")
      newWindow.attr("target")               mustBe "_blank"
      newWindow.attr("rel").split(" ").toSet mustBe Set("noopener", "noreferrer")
      newWindow.attr("href")                 mustBe "/help"
    }
  }

  "CheckDetailsRow and CheckDetailsList" must {
    "render an editable row with its HTML answer and accessible change link" in {
      val row = AnswerRow("Address", Html("<strong>1 High Street</strong>"), Some("/address"))
      val doc = asDocument(component[CheckDetailsRow](row)(using messages))
      doc.selectFirst("dt").text()                                  mustBe "Address"
      doc.selectFirst("dd.govuk-summary-list__value strong").text() mustBe "1 High Street"
      val link = doc.selectFirst(".govuk-summary-list__actions a")
      link.attr("href")                                 mustBe "/address"
      link.selectFirst("[aria-hidden=true]").text()     mustBe messages("site.edit")
      link.selectFirst(".govuk-visually-hidden").text() mustBe messages("site.hidden-edit", "Address")
      doc.select(".govuk-tag").isEmpty                  mustBe true
    }

    "distinguish verified and cannot-change rows, including when selected by the list" in {
      val row      = AnswerRow("Name", Html("Jane"), Some("/name"), canEdit = false)
      val verified = asDocument(component[CheckDetailsRow](row)(using messages))
      verified.selectFirst(".govuk-tag.verified").text()        mustBe messages("site.verified")
      verified.select(".govuk-summary-list__actions a").isEmpty mustBe true

      val locked = row.copy(label = "Date of birth", changeUrl = None)
      val list   = asDocument(component[CheckDetailsList](AnswerSection(None, Seq(row, locked)))(using messages))
      val rows   = list.select("dl.govuk-summary-list > .govuk-summary-list__row")
      rows.size()                                           mustBe 2
      rows.get(0).selectFirst(".govuk-tag.verified").text() mustBe messages("site.verified")
      val tag = rows.get(1).selectFirst(".govuk-tag--grey")
      tag.ownText()                                    mustBe messages("site.cannot.change")
      tag.selectFirst(".govuk-visually-hidden").text() mustBe ".Date of birth"
      rows.get(1).select("a").isEmpty                  mustBe true
      asDocument(component[CheckDetailsList](AnswerSection(None, Nil))(using messages))
        .select(".govuk-summary-list__row")
        .isEmpty                                       mustBe true
    }

    "render both non-editable tag types through the generated template methods" in {
      val template = component[CheckDetailsRow]
      val row      = AnswerRow("Name", Html("<strong>Jane</strong>"), None, canEdit = false)

      for (
        (tagType, tagClass, label) <- Seq(
                                        (None, "verified", messages("site.verified")),
                                        (Some("locked"), "govuk-tag--grey", messages("site.cannot.change"))
                                      )
      ) {
        val rendered = Seq(
          template.apply(row, tagType)(using messages),
          template.render(row, tagType, messages),
          template.f(row, tagType)(messages)
        )

        rendered.foreach { html =>
          val doc = asDocument(html)
          doc.selectFirst("dt").text()                                  mustBe "Name"
          doc.selectFirst("dd.govuk-summary-list__value strong").text() mustBe "Jane"
          doc.selectFirst(s".govuk-tag.$tagClass").ownText()            mustBe label
          doc.select(".govuk-summary-list__actions a").isEmpty          mustBe true
        }
      }

      template.ref must be theSameInstanceAs template
    }
  }

  "AddToRow and AddToList" must {
    "render change and remove actions with accessible names, or explain why removal is unavailable" in {
      val template = component[AddToRow]
      val doc      = asDocument(template(person)(using messages))
      doc.selectFirst("dt").text()                                                 mustBe "Jane Doe"
      doc.selectFirst(".hmrc-add-to-a-list__identifier__second").text()            mustBe "Individual"
      doc.selectFirst(".hmrc-add-to-a-list__change a").attr("href")                mustBe "/change"
      doc.selectFirst(".hmrc-add-to-a-list__change .govuk-visually-hidden").text() mustBe
        messages("site.hidden-edit", "Jane Doe")
      doc.selectFirst(".hmrc-add-to-a-list__remove a").attr("href")                mustBe "/remove"
      doc.selectFirst(".hmrc-add-to-a-list__remove .govuk-visually-hidden").text() mustBe
        messages("site.hidden-delete", "Jane Doe")

      val noRemove = asDocument(template(person.copy(removeUrl = None))(using messages))
      noRemove.select(".hmrc-add-to-a-list__remove a").isEmpty                          mustBe true
      noRemove.selectFirst(".hmrc-add-to-a-list__remove [aria-hidden=true]").text()     mustBe messages("site.cannotRemove")
      noRemove.selectFirst(".hmrc-add-to-a-list__remove .govuk-visually-hidden").text() mustBe
        messages("site.cannotRemove-hidden", "Jane Doe")
    }

    "omit empty lists and control headings independently of populated rows" in {
      val template = component[AddToList]
      val empty    = asDocument(template(Nil, "otherTrustees", "trustee")(using messages))
      empty.select("h2, dl").isEmpty mustBe true
      val rows   = Seq(person, person.copy(name = "Alex Smith", removeUrl = None))
      val headed = asDocument(template(rows, "otherTrustees", "trustee")(using messages))
      headed.selectFirst("#data-list-heading--otherTrustees").text()            mustBe messages("site.otherTrustees")
      headed.select("#data-list--otherTrustees dt").asScala.map(_.text()).toSeq mustBe Seq("Jane Doe", "Alex Smith")
      val unheaded = asDocument(template(rows, "otherTrustees", "trustee", false)(using messages))
      unheaded.select("h2").isEmpty                          mustBe true
      unheaded.select("#data-list--otherTrustees dt").size() mustBe 2
    }
  }

  "BulletList and Heading" must {
    "render translated bullet items in order and allow an empty list" in {
      val list = component[BulletList]
      val doc  = asDocument(list("unableToRemove.subheading", Seq("2", "1"))(using messages))
      doc.select("ul.govuk-list--bullet > li").asScala.map(_.text()).toSeq                    mustBe
        Seq(messages("unableToRemove.subheading.2"), messages("unableToRemove.subheading.1"))
      asDocument(list("unableToRemove.subheading", Nil)(using messages)).select("li").isEmpty mustBe true
    }

    "interpolate heading arguments and respect the selected size" in {
      val heading = component[Heading]
      val custom  = asDocument(heading("site.address.uk.heading", Some("Jane"), "govuk-heading-m")(using messages))
        .selectFirst("h1")
      custom.text()                      mustBe messages("site.address.uk.heading", "Jane")
      custom.hasClass("govuk-heading-m") mustBe true
      val default = asDocument(heading("addATrustee.heading")(using messages)).selectFirst("h1")
      default.text()                      mustBe messages("addATrustee.heading")
      default.hasClass("govuk-heading-l") mustBe true
    }
  }

  "ErrorSummary" must {
    "omit the summary for no errors and link translated date errors to the relevant field" in {
      val summary = component[ErrorSummary]
      asDocument(summary(Nil)(using messages)).select(".govuk-error-summary").isEmpty mustBe true
      val errors = Seq(
        FormError("dateOfBirth", "leadtrustee.individual.dateOfBirth.error.required", Seq("month")),
        FormError("name", "leadtrustee.individual.countryOfNationality.error.required")
      )
      val doc    = asDocument(summary(errors)(using messages))
      doc.selectFirst(".govuk-error-summary__title").text() mustBe messages("error.summary.title")
      val links = doc.select(".govuk-error-summary__list a")
      links.size()              mustBe 2
      links.get(0).attr("href") mustBe "#dateOfBirth.month"
      links.get(0).text()       mustBe messages("leadtrustee.individual.dateOfBirth.error.required", "month")
      links.get(1).attr("href") mustBe "#name"
      links.get(1).text()       mustBe messages("leadtrustee.individual.countryOfNationality.error.required")
    }

    "link radio errors to the first radio option" in {
      val options = Seq(
        RadioOption("choice-first", "first", "site.yes"),
        RadioOption("choice-second", "second", "site.no")
      )
      val doc     = asDocument(
        component[ErrorSummary](
          Seq(FormError("choice", "replacingLeadTrustee.error.required")),
          options
        )(using messages)
      )
      val link    = doc.selectFirst(".govuk-error-summary__list a")
      link.attr("href") mustBe "#choice-first"
      link.text()       mustBe messages("replacingLeadTrustee.error.required")
    }
  }

}

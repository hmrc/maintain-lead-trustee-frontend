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

import config.FrontendAppConfig
import forms.YesNoFormProvider
import views.html.{ErrorTemplate, PageNotFoundView, RemoveIndexView, UnauthorisedView}

class GeneratedViewMethodsSpec extends ViewSpecBase {

  private val request         = fakeRequest
  private val requestMessages = messages

  "UnauthorisedView" must {
    "render its title and heading through each generated method" in {
      val view     = injector.instanceOf[UnauthorisedView]
      val rendered = Seq(
        view.apply()(using request, requestMessages),
        view.render(request, requestMessages),
        view.f()(request, requestMessages)
      )

      rendered.foreach { html =>
        val doc = asDocument(html)
        assertEqualsMessage(doc, "title", "unauthorised.title")
        assertPageTitleEqualsMessage(doc, "unauthorised.heading")
        assertNotRenderedById(doc, "back-link")
      }
      view.ref must be theSameInstanceAs view
    }
  }

  "ErrorTemplate" must {
    "render the supplied title and message through each generated method" in {
      val view     = injector.instanceOf[ErrorTemplate]
      val title    = "Problem with the service"
      val heading  = "Service unavailable"
      val message  = "Please retry & contact support"
      val rendered = Seq(
        view.apply(title, heading, message)(using request, requestMessages),
        view.render(title, heading, message, request, requestMessages),
        view.f(title, heading, message)(request, requestMessages)
      )

      rendered.foreach { html =>
        val doc = asDocument(html)
        doc.title()                     must include(title)
        doc.select("main p").eachText() must contain(message)
      }
      view.ref must be theSameInstanceAs view
    }
  }

  "RemoveIndexView" must {
    "render the selected response, validation error and submit route through each generated method" in {
      val view     = injector.instanceOf[RemoveIndexView]
      val prefix   = "removeATrusteeYesNo"
      val index    = 2
      val name     = "Jane Doe"
      val route    = controllers.trustee.routes.RemoveTrusteeController.onSubmit(index)
      val form     = new YesNoFormProvider()
        .withPrefix(prefix)
        .fill(true)
        .withError("value", s"$prefix.error.required")
      val rendered = Seq(
        view.apply(prefix, form, index, name, route)(using request, requestMessages),
        view.render(prefix, form, index, name, route, request, requestMessages),
        view.f(prefix, form, index, name, route)(request, requestMessages)
      )

      rendered.foreach { html =>
        val doc = asDocument(html)
        assertPageTitleEqualsMessage(doc, s"$prefix.heading", name)
        assertRenderedById(doc, "back-link")
        doc.selectFirst("form").attr("action")                              mustBe route.url
        doc.selectFirst("input[name=value][value=true]").hasAttr("checked") mustBe true
        doc.select(".govuk-error-summary").text()                             must include(requestMessages(s"$prefix.error.required"))
        doc.selectFirst("#submit").attr("type")                             mustBe "submit"
      }
      view.ref must be theSameInstanceAs view
    }
  }

  "PageNotFoundView" must {
    "render its guidance and helpline link through each generated method" in {
      val view        = injector.instanceOf[PageNotFoundView]
      val helplineUrl = injector.instanceOf[FrontendAppConfig].helplineUrl
      val rendered    = Seq(
        view.apply()(using request, requestMessages),
        view.render(request, requestMessages),
        view.f()(request, requestMessages)
      )

      rendered.foreach { html =>
        val doc  = asDocument(html)
        assertEqualsMessage(doc, "title", "pageNotFound.title")
        assertPageTitleEqualsMessage(doc, "pageNotFound.heading")
        assertContainsText(doc, requestMessages("pageNotFound.p1"))
        assertContainsText(doc, requestMessages("pageNotFound.p2"))
        assertRenderedById(doc, "back-link")
        val link = doc.selectFirst(s"""a[href="$helplineUrl"]""")
        link.text()                       mustBe requestMessages("pageNotFound.link")
        link.attr("target")               mustBe "_blank"
        link.attr("rel").split(" ").toSet mustBe Set("noopener", "noreferrer")
      }
      view.ref must be theSameInstanceAs view
    }
  }

}

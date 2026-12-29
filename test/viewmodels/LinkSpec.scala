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

package viewmodels

import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec

class LinkSpec extends AnyWordSpec with Matchers {

  "Link.cssText" must {
    "lowercase link text and replace spaces with hyphens" in {
      Link("Return to Trust Overview", "/overview").cssText mustBe "return-to-trust-overview"
    }

    "replace each space without trimming and preserve other characters" in {
      Link("  A  B-C! ", "/").cssText mustBe "--a--b-c!-"
    }

    "return an empty string for empty link text" in {
      Link("", "/").cssText mustBe ""
    }

    "depend on the text rather than the URL" in {
      Link("View details", "/first").cssText mustBe Link("View details", "/second").cssText
    }
  }

}

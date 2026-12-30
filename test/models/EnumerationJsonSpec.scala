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

package models

import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.libs.json.{JsString, JsSuccess, Json}

class EnumerationJsonSpec extends AnyWordSpec with Matchers {

  "Enumerable JSON instances" must {
    "resolve from the model companion and round-trip each value" in
      IndividualOrBusiness.values.foreach { value =>
        val json = Json.toJson(value)
        json mustEqual JsString(value.toString)
        Json.fromJson[IndividualOrBusiness](json) mustEqual JsSuccess(value)
      }
  }

  "DetailsType JSON format" must {
    "round-trip each enumeration name" in
      DetailsType.values.foreach { value =>
        val json = JsString(value.toString)
        DetailsType.formats.writes(value) mustEqual json
        DetailsType.formats.reads(json) mustEqual JsSuccess(value)
      }
  }

  "TaskStatus JSON writer" must {
    "write each enumeration name" in {
      TaskStatus.writes.writes(TaskStatus.Completed) mustEqual JsString("completed")
      TaskStatus.writes.writes(TaskStatus.InProgress) mustEqual JsString("in-progress")
    }
  }

}

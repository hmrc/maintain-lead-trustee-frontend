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

package mapping.mappers

import models.UserAnswers
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.libs.json.{JsPath, Json, Reads}

import java.time.LocalDate

class MapperSpec extends AnyWordSpec with Matchers {

  private val mapper = new Mapper[String] {
    override val reads: Reads[String] = (JsPath \ "name").read[String]
  }

  private val answers = UserAnswers("internalId", "identifier", "sessionId", "newId", LocalDate.of(2022, 1, 1))

  "Mapper" must {
    "return the value read from valid user answers" in {
      mapper.map(answers.copy(data = Json.obj("name" -> "Alice"))) mustBe Some("Alice")
    }

    "return None when a required value is missing" in {
      mapper.map(answers.copy(data = Json.obj())) mustBe None
    }

    "return None when a value has the wrong type" in {
      mapper.map(answers.copy(data = Json.obj("name" -> 123))) mustBe None
    }
  }

}

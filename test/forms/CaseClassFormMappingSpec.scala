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

package forms

import models.{CombinedPassportOrIdCard, DetailsType, IdCard, Name, NonUkAddress, Passport, UkAddress}
import play.api.data.Form

import java.time.LocalDate

class CaseClassFormMappingSpec extends FormSpec {

  private def checkRoundTrip[A](form: Form[A], value: A): Unit =
    form.bind(form.fill(value).data).value.value mustEqual value

  "Case-class form mappings" must {
    val expiryDate = LocalDate.of(2030, 1, 2)

    "round-trip a combined passport or ID card" in {
      val form = new CombinedPassportOrIdCardDetailsFormProvider(frontendAppConfig).withPrefix("test")
      checkRoundTrip(form, CombinedPassportOrIdCard("GB", "AB123", expiryDate, DetailsType.Combined))
    }

    "round-trip an ID card" in {
      val form = new IdCardDetailsFormProvider(frontendAppConfig).withPrefix("test")
      checkRoundTrip(form, IdCard("GB", "AB123", expiryDate))
    }

    "round-trip a name" in {
      val form = new IndividualNameFormProvider().withPrefix("test")
      checkRoundTrip(form, Name("Alice", Some("Mary"), "Smith"))
    }

    "round-trip a non-UK address" in {
      val form = new NonUkAddressFormProvider()()
      checkRoundTrip(form, NonUkAddress("First line", "Second line", Some("Third line"), "France"))
    }

    "round-trip a passport" in {
      val form = new PassportDetailsFormProvider(frontendAppConfig).withPrefix("test")
      checkRoundTrip(form, Passport("GB", "AB123", expiryDate))
    }

    "round-trip a UK address" in {
      val form = new UkAddressFormProvider()()
      checkRoundTrip(form, UkAddress("First line", "Second line", Some("Third line"), Some("Fourth line"), "AB1 2CD"))
    }
  }

}

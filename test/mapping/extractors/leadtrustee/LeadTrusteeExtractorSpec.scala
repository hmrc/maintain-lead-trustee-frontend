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

package mapping.extractors.leadtrustee

import models.*
import pages.EmptyPage
import pages.behaviours.PageBehaviours
import pages.leadtrustee.individual.{NationalInsuranceNumberPage, PassportOrIdCardDetailsPage, UkCitizenPage}

import java.time.LocalDate

class LeadTrusteeExtractorSpec extends PageBehaviours {

  private val extractor = new LeadTrusteeIndividualExtractor
  private val date      = LocalDate.of(2030, 1, 2)

  "LeadTrusteeExtractor" must {
    "provide empty identification pages by default" in {
      val defaultExtractor = new LeadTrusteeOrganisationExtractor

      defaultExtractor.ninoYesNoPage               mustBe a[EmptyPage[?]]
      defaultExtractor.ninoPage                    mustBe a[EmptyPage[?]]
      defaultExtractor.passportOrIdCardDetailsPage mustBe a[EmptyPage[?]]
    }

    "extract a national insurance number and remove passport details" in {
      val answers = emptyUserAnswers
        .set(PassportOrIdCardDetailsPage, CombinedPassportOrIdCard("FR", "old", date))
        .success
        .value
      val result  = extractor.extractIndIdentification(Some(NationalInsuranceNumber("AB123456C")), answers).success.value

      result.get(UkCitizenPage)               mustBe Some(true)
      result.get(NationalInsuranceNumberPage) mustBe Some("AB123456C")
      result.get(PassportOrIdCardDetailsPage) mustBe None
    }

    "convert a passport to combined details and remove a previous national insurance number" in {
      val answers = emptyUserAnswers.set(NationalInsuranceNumberPage, "AB123456C").success.value
      val result  =
        extractor.extractIndIdentification(Some(Passport("FR", "passport-number", date)), answers).success.value

      result.get(UkCitizenPage)               mustBe Some(false)
      result.get(NationalInsuranceNumberPage) mustBe None
      result.get(PassportOrIdCardDetailsPage) mustBe
        Some(CombinedPassportOrIdCard("FR", "passport-number", date, DetailsType.Passport))
    }

    "convert an ID card to combined details and remove a previous national insurance number" in {
      val answers = emptyUserAnswers.set(NationalInsuranceNumberPage, "AB123456C").success.value
      val result  = extractor.extractIndIdentification(Some(IdCard("DE", "card-number", date)), answers).success.value

      result.get(UkCitizenPage)               mustBe Some(false)
      result.get(NationalInsuranceNumberPage) mustBe None
      result.get(PassportOrIdCardDetailsPage) mustBe
        Some(CombinedPassportOrIdCard("DE", "card-number", date, DetailsType.IdCard))
    }

    "preserve combined passport or ID card details" in {
      val details = CombinedPassportOrIdCard("FR", "combined-number", date)
      val result  = extractor.extractIndIdentification(Some(details), emptyUserAnswers).success.value

      result.get(UkCitizenPage)               mustBe Some(false)
      result.get(PassportOrIdCardDetailsPage) mustBe Some(details)
    }

    "record the absence of identification" in {
      val answers = emptyUserAnswers.set(NationalInsuranceNumberPage, "AB123456C").success.value
      val result  = extractor.extractIndIdentification(None, answers).success.value

      result.get(UkCitizenPage)               mustBe Some(false)
      result.get(NationalInsuranceNumberPage) mustBe None
      result.get(PassportOrIdCardDetailsPage) mustBe None
    }
  }

}

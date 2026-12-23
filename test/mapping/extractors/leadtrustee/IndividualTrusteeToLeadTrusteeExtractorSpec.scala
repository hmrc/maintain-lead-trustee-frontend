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

import base.SpecBase
import models.Constants.GB
import models.IndividualOrBusiness.Individual
import models.*
import pages.leadtrustee.IndividualOrBusinessPage
import pages.leadtrustee.individual.*

import java.time.LocalDate

class IndividualTrusteeToLeadTrusteeExtractorSpec extends SpecBase {

  private val index: Int = 0

  private val name: Name                 = Name("First", None, "Last")
  private val date: LocalDate            = LocalDate.parse("1996-02-03")
  private val ukAddress: UkAddress       = UkAddress("Line 1", "Line 2", None, None, "postcode")
  private val country: String            = "FR"
  private val nonUkAddress: NonUkAddress = NonUkAddress("Line 1", "Line 2", None, country)

  private val extractor: IndividualTrusteeToLeadTrusteeExtractor = new IndividualTrusteeToLeadTrusteeExtractor()

  "IndividualTrusteeToLeadTrusteeExtractor" must {

    "use the lead trustee UK address question" in {
      extractor.ukAddressYesNoPage mustBe LiveInTheUkYesNoPage
    }

    "populate user answers" when {

      "trustee has minimum data" in {

        val trustee = TrusteeIndividual(
          name = name,
          dateOfBirth = None,
          phoneNumber = None,
          identification = None,
          address = None,
          countryOfResidence = None,
          nationality = None,
          entityStart = date,
          provisional = true
        )

        val result = extractor.extract(emptyUserAnswers, trustee, index).get

        result.get(IndividualOrBusinessPage).get         mustBe Individual
        result.get(NamePage).get                         mustBe name
        result.get(DateOfBirthPage)                      mustBe None
        result.get(CountryOfNationalityInTheUkYesNoPage) mustBe None
        result.get(CountryOfNationalityPage)             mustBe None
        result.get(UkCitizenPage).get                    mustBe false
        result.get(NationalInsuranceNumberPage)          mustBe None
        result.get(PassportOrIdCardDetailsPage)          mustBe None
        result.get(CountryOfResidenceInTheUkYesNoPage)   mustBe None
        result.get(CountryOfResidencePage)               mustBe None
        result.get(LiveInTheUkYesNoPage)                 mustBe None
        result.get(UkAddressPage)                        mustBe None
        result.get(NonUkAddressPage)                     mustBe None
        result.get(EmailAddressYesNoPage)                mustBe None
        result.get(EmailAddressPage)                     mustBe None
        result.get(TelephoneNumberPage)                  mustBe None

      }

      "trustee has a national insurance number and optional personal details" in {
        val trustee = TrusteeIndividual(
          name = name,
          dateOfBirth = Some(date),
          phoneNumber = Some("0123456789"),
          identification = Some(NationalInsuranceNumber("AB123456C")),
          address = Some(ukAddress),
          entityStart = date,
          provisional = true
        )

        val result = extractor.extract(emptyUserAnswers, trustee, 3).success.value

        result.get(IndividualOrBusinessPage)    mustBe Some(Individual)
        result.get(IndexPage)                   mustBe Some(3)
        result.get(NamePage)                    mustBe Some(name)
        result.get(DateOfBirthPage)             mustBe Some(date)
        result.get(TelephoneNumberPage)         mustBe Some("0123456789")
        result.get(UkCitizenPage)               mustBe Some(true)
        result.get(NationalInsuranceNumberPage) mustBe Some("AB123456C")
        result.get(PassportOrIdCardDetailsPage) mustBe None
        result.get(UkAddressPage)               mustBe Some(ukAddress)
      }

      "trustee has passport identification" in {
        val trustee = TrusteeIndividual(
          name = name,
          dateOfBirth = None,
          phoneNumber = None,
          identification = Some(Passport(country, "passport-number", date)),
          address = None,
          entityStart = date,
          provisional = true
        )

        val result = extractor.extract(emptyUserAnswers, trustee, index).success.value

        result.get(UkCitizenPage)               mustBe Some(false)
        result.get(NationalInsuranceNumberPage) mustBe None
        result.get(PassportOrIdCardDetailsPage) mustBe
          Some(CombinedPassportOrIdCard(country, "passport-number", date, DetailsType.Passport))
      }

      "trustee has UK nationality and residency" in {

        val trustee = TrusteeIndividual(
          name = name,
          dateOfBirth = None,
          phoneNumber = None,
          identification = None,
          address = Some(ukAddress),
          countryOfResidence = Some(GB),
          nationality = Some(GB),
          entityStart = date,
          provisional = true
        )

        val result = extractor.extract(emptyUserAnswers, trustee, index).get

        result.get(IndividualOrBusinessPage).get             mustBe Individual
        result.get(NamePage).get                             mustBe name
        result.get(DateOfBirthPage)                          mustBe None
        result.get(CountryOfNationalityInTheUkYesNoPage).get mustBe true
        result.get(CountryOfNationalityPage).get             mustBe GB
        result.get(UkCitizenPage).get                        mustBe false
        result.get(NationalInsuranceNumberPage)              mustBe None
        result.get(PassportOrIdCardDetailsPage)              mustBe None
        result.get(CountryOfResidenceInTheUkYesNoPage).get   mustBe true
        result.get(CountryOfResidencePage).get               mustBe GB
        result.get(LiveInTheUkYesNoPage)                     mustBe None
        result.get(UkAddressPage).get                        mustBe ukAddress
        result.get(NonUkAddressPage)                         mustBe None
        result.get(EmailAddressYesNoPage)                    mustBe None
        result.get(EmailAddressPage)                         mustBe None
        result.get(TelephoneNumberPage)                      mustBe None

      }

      "trustee has non-UK nationality and residency" in {

        val trustee = TrusteeIndividual(
          name = name,
          dateOfBirth = None,
          phoneNumber = None,
          identification = None,
          address = Some(nonUkAddress),
          countryOfResidence = Some(country),
          nationality = Some(country),
          entityStart = date,
          provisional = true
        )

        val result = extractor.extract(emptyUserAnswers, trustee, index).get

        result.get(IndividualOrBusinessPage).get             mustBe Individual
        result.get(NamePage).get                             mustBe name
        result.get(DateOfBirthPage)                          mustBe None
        result.get(CountryOfNationalityInTheUkYesNoPage).get mustBe false
        result.get(CountryOfNationalityPage).get             mustBe country
        result.get(UkCitizenPage).get                        mustBe false
        result.get(NationalInsuranceNumberPage)              mustBe None
        result.get(PassportOrIdCardDetailsPage)              mustBe None
        result.get(CountryOfResidenceInTheUkYesNoPage).get   mustBe false
        result.get(CountryOfResidencePage).get               mustBe country
        result.get(LiveInTheUkYesNoPage)                     mustBe None
        result.get(UkAddressPage)                            mustBe None
        result.get(NonUkAddressPage).get                     mustBe nonUkAddress
        result.get(EmailAddressYesNoPage)                    mustBe None
        result.get(EmailAddressPage)                         mustBe None
        result.get(TelephoneNumberPage)                      mustBe None
      }
    }
  }

}

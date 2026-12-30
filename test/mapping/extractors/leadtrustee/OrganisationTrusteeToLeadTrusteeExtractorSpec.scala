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
import models.IndividualOrBusiness.Business
import models.{NonUkAddress, TrustIdentificationOrgType, TrusteeOrganisation, UkAddress}
import pages.leadtrustee.IndividualOrBusinessPage
import pages.leadtrustee.organisation.*

import java.time.LocalDate

class OrganisationTrusteeToLeadTrusteeExtractorSpec extends SpecBase {

  private val index = 0

  private val name: String               = "Name"
  private val date: LocalDate            = LocalDate.parse("1996-02-03")
  private val ukAddress: UkAddress       = UkAddress("Line 1", "Line 2", None, None, "postcode")
  private val country: String            = "FR"
  private val nonUkAddress: NonUkAddress = NonUkAddress("Line 1", "Line 2", None, country)

  private val extractor: OrganisationTrusteeToLeadTrusteeExtractor = new OrganisationTrusteeToLeadTrusteeExtractor()

  "OrganisationTrusteeToLeadTrusteeExtractor" must {

    "populate user answers" when {

      "trustee has minimum data" in {

        val trustee = TrusteeOrganisation(
          name = name,
          phoneNumber = None,
          email = None,
          identification = None,
          countryOfResidence = None,
          entityStart = date,
          provisional = true
        )

        val result = extractor.extract(emptyUserAnswers, trustee, index).get

        result.get(IndividualOrBusinessPage).get       mustBe Business
        result.get(RegisteredInUkYesNoPage)            mustBe None
        result.get(NamePage).get                       mustBe name
        result.get(UtrPage)                            mustBe None
        result.get(CountryOfResidenceInTheUkYesNoPage) mustBe None
        result.get(CountryOfResidencePage)             mustBe None
        result.get(AddressInTheUkYesNoPage)            mustBe None
        result.get(UkAddressPage)                      mustBe None
        result.get(NonUkAddressPage)                   mustBe None
        result.get(EmailAddressYesNoPage)              mustBe None
        result.get(EmailAddressPage)                   mustBe None
        result.get(TelephoneNumberPage)                mustBe None
      }

      "trustee has a UTR but no address" in {
        val trustee = TrusteeOrganisation(
          name = name,
          identification = Some(TrustIdentificationOrgType(Some("safeId"), Some("1234567890"), None)),
          entityStart = date,
          provisional = true
        )

        val result = extractor.extract(emptyUserAnswers, trustee, 3).success.value

        result.get(IndividualOrBusinessPage) mustBe Some(Business)
        result.get(IndexPage)                mustBe Some(3)
        result.get(NamePage)                 mustBe Some(name)
        result.get(RegisteredInUkYesNoPage)  mustBe Some(true)
        result.get(UtrPage)                  mustBe Some("1234567890")
        result.get(UkAddressPage)            mustBe None
        result.get(NonUkAddressPage)         mustBe None
      }

      "trustee has an email address and telephone number" in {
        val trustee = TrusteeOrganisation(
          name = name,
          phoneNumber = Some("0123456789"),
          email = Some("trustee@example.com"),
          identification = None,
          entityStart = date,
          provisional = true
        )

        val result = extractor.extract(emptyUserAnswers, trustee, index).success.value

        result.get(IndividualOrBusinessPage) mustBe Some(Business)
        result.get(EmailAddressYesNoPage)    mustBe Some(true)
        result.get(EmailAddressPage)         mustBe Some("trustee@example.com")
        result.get(TelephoneNumberPage)      mustBe Some("0123456789")
      }

      "trustee has UK residency" in {

        val trustee = TrusteeOrganisation(
          name = name,
          phoneNumber = None,
          email = None,
          identification = Some(TrustIdentificationOrgType(None, None, Some(ukAddress))),
          countryOfResidence = Some(GB),
          entityStart = date,
          provisional = true
        )

        val result = extractor.extract(emptyUserAnswers, trustee, index).get

        result.get(IndividualOrBusinessPage).get           mustBe Business
        result.get(RegisteredInUkYesNoPage).get            mustBe false
        result.get(NamePage).get                           mustBe name
        result.get(UtrPage)                                mustBe None
        result.get(CountryOfResidenceInTheUkYesNoPage).get mustBe true
        result.get(CountryOfResidencePage).get             mustBe GB
        result.get(AddressInTheUkYesNoPage)                mustBe None
        result.get(UkAddressPage).get                      mustBe ukAddress
        result.get(NonUkAddressPage)                       mustBe None
        result.get(EmailAddressYesNoPage)                  mustBe None
        result.get(EmailAddressPage)                       mustBe None
        result.get(TelephoneNumberPage)                    mustBe None
      }

      "trustee has non-UK residency" in {

        val trustee = TrusteeOrganisation(
          name = name,
          phoneNumber = None,
          email = None,
          identification = Some(TrustIdentificationOrgType(None, None, Some(nonUkAddress))),
          countryOfResidence = Some(country),
          entityStart = date,
          provisional = true
        )

        val result = extractor.extract(emptyUserAnswers, trustee, index).get

        result.get(IndividualOrBusinessPage).get           mustBe Business
        result.get(RegisteredInUkYesNoPage).get            mustBe false
        result.get(NamePage).get                           mustBe name
        result.get(UtrPage)                                mustBe None
        result.get(CountryOfResidenceInTheUkYesNoPage).get mustBe false
        result.get(CountryOfResidencePage).get             mustBe country
        result.get(AddressInTheUkYesNoPage)                mustBe None
        result.get(UkAddressPage)                          mustBe None
        result.get(NonUkAddressPage).get                   mustBe nonUkAddress
        result.get(EmailAddressYesNoPage)                  mustBe None
        result.get(EmailAddressPage)                       mustBe None
        result.get(TelephoneNumberPage)                    mustBe None
      }
    }
  }

}

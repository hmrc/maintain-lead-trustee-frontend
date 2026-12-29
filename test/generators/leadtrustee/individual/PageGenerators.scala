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

package generators.leadtrustee.individual

import org.scalacheck.Arbitrary
import pages.leadtrustee.individual.*

trait PageGenerators {

  given arbitraryTelephoneNumberPage: Arbitrary[TelephoneNumberPage.type] =
    Arbitrary(TelephoneNumberPage)

  given arbitraryEmailAddressYesNoPage: Arbitrary[EmailAddressYesNoPage.type] =
    Arbitrary(EmailAddressYesNoPage)

  given arbitraryEmailAddressPage: Arbitrary[EmailAddressPage.type] =
    Arbitrary(EmailAddressPage)

  given arbitraryUkCitizenPage: Arbitrary[UkCitizenPage.type] =
    Arbitrary(UkCitizenPage)

  given arbitraryUkAddressPage: Arbitrary[UkAddressPage.type] =
    Arbitrary(UkAddressPage)

  given arbitraryPassportDetailsPage: Arbitrary[PassportOrIdCardDetailsPage.type] =
    Arbitrary(PassportOrIdCardDetailsPage)

  given arbitraryNonUkAddressPage: Arbitrary[NonUkAddressPage.type] =
    Arbitrary(NonUkAddressPage)

  given arbitraryNationalInsuranceNumberPage: Arbitrary[NationalInsuranceNumberPage.type] =
    Arbitrary(NationalInsuranceNumberPage)

  given arbitraryNamePage: Arbitrary[NamePage.type] =
    Arbitrary(NamePage)

  given arbitraryLiveInTheUkYesNoPagePage: Arbitrary[LiveInTheUkYesNoPage.type] =
    Arbitrary(LiveInTheUkYesNoPage)

  given arbitraryDateOfBirthPage: Arbitrary[DateOfBirthPage.type] =
    Arbitrary(DateOfBirthPage)

}

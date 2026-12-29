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

import mapping.mappers.leadtrustee.{LeadTrusteeIndividualMapper, LeadTrusteeOrganisationMapper}
import mapping.mappers.trustee.{TrusteeIndividualMapper, TrusteeOrganisationMapper}
import models.*
import org.mockito.Mockito.{mock, times, verify, when}
import org.scalatest.matchers.must.Matchers
import org.scalatest.wordspec.AnyWordSpec

import java.time.LocalDate

class TrusteeMappersSpec extends AnyWordSpec with Matchers {

  private val date    = LocalDate.of(2022, 1, 1)
  private val answers = UserAnswers("internalId", "identifier", "sessionId", "newId", date)
  private val name    = Name("Alice", None, "Smith")
  private val address = UkAddress("Line 1", "Line 2", None, None, "postcode")

  private class Fixture {
    val individualMapper       = mock(classOf[TrusteeIndividualMapper])
    val organisationMapper     = mock(classOf[TrusteeOrganisationMapper])
    val leadIndividualMapper   = mock(classOf[LeadTrusteeIndividualMapper])
    val leadOrganisationMapper = mock(classOf[LeadTrusteeOrganisationMapper])

    val mappers                =
      new TrusteeMappers(individualMapper, organisationMapper, leadIndividualMapper, leadOrganisationMapper)

  }

  "TrusteeMappers" must {
    "delegate individual trustee mapping and return its result" in {
      val fixture = new Fixture
      val trustee = TrusteeIndividual(name, None, None, None, None, entityStart = date, provisional = true)
      when(fixture.individualMapper.map(answers)).thenReturn(Some(trustee)).thenReturn(None)

      fixture.mappers.mapToTrusteeIndividual(answers) mustBe Some(trustee)
      fixture.mappers.mapToTrusteeIndividual(answers) mustBe None
      verify(fixture.individualMapper, times(2)).map(answers)
    }

    "delegate organisation trustee mapping and return its result" in {
      val fixture = new Fixture
      val trustee =
        TrusteeOrganisation("Trustee organisation", identification = None, entityStart = date, provisional = true)
      when(fixture.organisationMapper.map(answers)).thenReturn(Some(trustee)).thenReturn(None)

      fixture.mappers.mapToTrusteeOrganisation(answers) mustBe Some(trustee)
      fixture.mappers.mapToTrusteeOrganisation(answers) mustBe None
      verify(fixture.organisationMapper, times(2)).map(answers)
    }

    "delegate lead trustee individual mapping and return its result" in {
      val fixture = new Fixture
      val trustee = LeadTrusteeIndividual(
        None,
        name,
        date,
        "123456",
        identification = NationalInsuranceNumber("AB123456C"),
        address = address
      )
      when(fixture.leadIndividualMapper.map(answers)).thenReturn(Some(trustee)).thenReturn(None)

      fixture.mappers.mapToLeadTrusteeIndividual(answers) mustBe Some(trustee)
      fixture.mappers.mapToLeadTrusteeIndividual(answers) mustBe None
      verify(fixture.leadIndividualMapper, times(2)).map(answers)
    }

    "delegate lead trustee organisation mapping and return its result" in {
      val fixture = new Fixture
      val trustee = LeadTrusteeOrganisation("Lead organisation", "123456", utr = None, address = address)
      when(fixture.leadOrganisationMapper.map(answers)).thenReturn(Some(trustee)).thenReturn(None)

      fixture.mappers.mapToLeadTrusteeOrganisation(answers) mustBe Some(trustee)
      fixture.mappers.mapToLeadTrusteeOrganisation(answers) mustBe None
      verify(fixture.leadOrganisationMapper, times(2)).map(answers)
    }
  }

}

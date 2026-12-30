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

package controllers.leadtrustee.organisation

import controllers.actions.StandardActionSets
import controllers.leadtrustee.actions.NameRequiredAction
import forms.YesNoFormProvider
import navigation.Navigator
import pages.leadtrustee.organisation.CountryOfResidenceInTheUkYesNoPage
import play.api.data.Form
import play.api.i18n.*
import play.api.mvc.*
import repositories.PlaybackRepository
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import views.html.leadtrustee.organisation.CountryOfResidenceInTheUkYesNoView

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class CountryOfResidenceInTheUkYesNoController @Inject() (
  val controllerComponents: MessagesControllerComponents,
  navigator: Navigator,
  standardActionSets: StandardActionSets,
  formProvider: YesNoFormProvider,
  view: CountryOfResidenceInTheUkYesNoView,
  sessionRepository: PlaybackRepository,
  nameAction: NameRequiredAction
)(using ec: ExecutionContext)
    extends FrontendBaseController with I18nSupport {

  private val form: Form[Boolean] = formProvider.withPrefix("leadtrustee.organisation.countryOfResidenceInTheUkYesNo")

  def onPageLoad(): Action[AnyContent] = standardActionSets.verifiedForUtr.andThen(nameAction) { request =>
    given currentRequest: request.type = request
    val preparedForm                   = request.userAnswers.get(CountryOfResidenceInTheUkYesNoPage) match {
      case None        => form
      case Some(value) => form.fill(value)
    }

    Ok(view(preparedForm, request.leadTrusteeName))
  }

  def onSubmit(): Action[AnyContent] = standardActionSets.verifiedForUtr.andThen(nameAction).async { request =>
    given currentRequest: request.type = request
    form
      .bindFromRequest()
      .fold(
        formWithErrors => Future.successful(BadRequest(view(formWithErrors, request.leadTrusteeName))),
        value =>
          for {
            updatedAnswers <- Future.fromTry(request.userAnswers.set(CountryOfResidenceInTheUkYesNoPage, value))
            _              <- sessionRepository.set(updatedAnswers)
          } yield Redirect(navigator.nextPage(CountryOfResidenceInTheUkYesNoPage, updatedAnswers))
      )
  }

}

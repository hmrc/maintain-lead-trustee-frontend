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

package controllers

import config.FrontendAppConfig
import connectors.TrustsStoreConnector
import controllers.actions.StandardActionSets
import forms.YesNoFormProvider
import forms.trustee.AddATrusteeFormProvider
import handlers.ErrorHandler
import models.TaskStatus.Completed
import models.{AddATrustee, AllTrustees}
import play.api.Logging
import play.api.data.Form
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import repositories.PlaybackRepository
import services.TrustService
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import utils.AddATrusteeViewHelper
import views.html.trustee.{AddATrusteeView, AddATrusteeYesNoView, MaxedOutTrusteesView}

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class AddATrusteeController @Inject() (
  override val messagesApi: MessagesApi,
  repository: PlaybackRepository,
  trust: TrustService,
  standardActionSets: StandardActionSets,
  addAnotherFormProvider: AddATrusteeFormProvider,
  yesNoFormProvider: YesNoFormProvider,
  val controllerComponents: MessagesControllerComponents,
  addAnotherView: AddATrusteeView,
  yesNoView: AddATrusteeYesNoView,
  completeView: MaxedOutTrusteesView,
  val appConfig: FrontendAppConfig,
  trustStoreConnector: TrustsStoreConnector,
  errorHandler: ErrorHandler
)(using ec: ExecutionContext)
    extends FrontendBaseController with I18nSupport with Logging {

  private val addAnotherForm: Form[AddATrustee] = addAnotherFormProvider()

  private val yesNoForm: Form[Boolean] = yesNoFormProvider.withPrefix("addATrusteeYesNo")

  def onPageLoad(): Action[AnyContent] = standardActionSets.verifiedForUtr.async { request =>
    given currentRequest: request.type = request
    trust
      .getAllTrustees(request.userAnswers.identifier)
      .map {
        case AllTrustees(None, Nil) =>
          Ok(yesNoView(yesNoForm))
        case all: AllTrustees       =>
          val trusteeRows = new AddATrusteeViewHelper(all).groupedRows

          if (all.size < 26) {
            Ok(addAnotherView(form = addAnotherForm, rows = trusteeRows, heading = all.addToHeading))
          } else {
            Ok(completeView(rows = trusteeRows, heading = all.addToHeading))
          }
      }
      .recoverWith { case e =>
        logger.error(
          s"[Session ID: ${utils.Session.id(hc)}][UTR: ${request.userAnswers.identifier}]" +
            s" user cannot maintain trustees due to there being a problem getting trustees from trusts" +
            s"with error message ${e.getMessage}",
          e
        )

        errorHandler.internalServerErrorTemplate.map(html => InternalServerError(html))
      }
  }

  def submitOne(): Action[AnyContent] = standardActionSets.identifiedUserWithData { request =>
    given currentRequest: request.type = request
    yesNoForm
      .bindFromRequest()
      .fold(
        (formWithErrors: Form[?]) => BadRequest(yesNoView(formWithErrors)),
        addNow =>
          if (addNow) {
            Redirect(controllers.routes.LeadTrusteeOrTrusteeController.onPageLoad())
          } else {
            Redirect(appConfig.maintainATrustOverview)
          }
      )
  }

  def submitAnother(): Action[AnyContent] = standardActionSets.identifiedUserWithData.async { request =>
    given currentRequest: request.type = request
    trust.getAllTrustees(request.userAnswers.identifier).flatMap { trustees =>
      addAnotherForm
        .bindFromRequest()
        .fold(
          (formWithErrors: Form[?]) => {

            val trusteeRows = new AddATrusteeViewHelper(trustees).groupedRows

            Future.successful(
              BadRequest(
                addAnotherView(formWithErrors, trusteeRows, trustees.addToHeading)
              )
            )
          },
          {
            case AddATrustee.YesNow     =>
              for {
                updatedAnswers <- Future.fromTry(request.userAnswers.deleteAtPath(pages.trustee.basePath))
                _              <- repository.set(updatedAnswers)
              } yield Redirect(controllers.trustee.routes.IndividualOrBusinessController.onPageLoad())
            case AddATrustee.NoComplete =>
              submitComplete()(request)
          }
        )
    } recoverWith { case _ =>
      logger.error(
        s"[Session ID: ${utils.Session.id(hc)}][UTR: ${request.userAnswers.identifier}]" +
          s" user cannot maintain trustees due to there being a problem getting trustees from trusts"
      )

      errorHandler.internalServerErrorTemplate.map(html => InternalServerError(html))
    }
  }

  def submitComplete(): Action[AnyContent] = standardActionSets.identifiedUserWithData.async { request =>
    given currentRequest: request.type = request
    for {
      _ <- trustStoreConnector.updateTaskStatus(request.userAnswers.identifier, Completed)
    } yield Redirect(appConfig.maintainATrustOverview)
  }

}

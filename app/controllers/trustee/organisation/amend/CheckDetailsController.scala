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

package controllers.trustee.organisation.amend

import config.FrontendAppConfig
import connectors.TrustConnector
import controllers.actions.*
import controllers.trustee.actions.NameRequiredAction
import handlers.ErrorHandler
import mapping.extractors.TrusteeExtractors
import mapping.mappers.TrusteeMappers
import models.requests.DataRequest
import models.{Trustee, TrusteeOrganisation, UserAnswers}
import play.api.Logging
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents, Result}
import repositories.PlaybackRepository
import services.TrustService
import uk.gov.hmrc.http.HeaderCarrier
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import utils.print.checkYourAnswers.TrusteePrintHelpers
import views.html.trustee.organisation.amend.CheckDetailsView

import javax.inject.Inject
import viewmodels.AnswerSection
import views.html.OutOfBoundsPageNotFoundView

import scala.concurrent.{ExecutionContext, Future}

class CheckDetailsController @Inject() (
  override val messagesApi: MessagesApi,
  sessionRepository: PlaybackRepository,
  trustService: TrustService,
  standardActionSets: StandardActionSets,
  val controllerComponents: MessagesControllerComponents,
  view: CheckDetailsView,
  val outOfBoundsView: OutOfBoundsPageNotFoundView,
  printHelper: TrusteePrintHelpers,
  mapper: TrusteeMappers,
  extractor: TrusteeExtractors,
  trustConnector: TrustConnector,
  nameAction: NameRequiredAction,
  val appConfig: FrontendAppConfig,
  val errorHandler: ErrorHandler
)(using ec: ExecutionContext)
    extends FrontendBaseController with I18nSupport with Logging with IndexAndGenericExceptionRecovery {

  private def logInfo(using request: DataRequest[AnyContent]): String =
    s"[Session ID: ${utils.Session.id(hc)}][UTR/URN: ${request.userAnswers.identifier}]"

  def onPageLoad(index: Int): Action[AnyContent] = standardActionSets.verifiedForUtr.async { request =>
    given currentRequest: request.type = request
    trustService
      .getTrustee(request.userAnswers.identifier, index)
      .flatMap {
        case org: TrusteeOrganisation =>
          val answers = extractor.extractTrusteeOrganisation(request.userAnswers, org, index)
          for {
            updatedAnswers <- Future.fromTry(answers)
            _              <- sessionRepository.set(updatedAnswers)
          } yield renderTrustee(updatedAnswers, index, org.name)
        case _                        =>
          logger.error(s"$logInfo Expected trustee to be of type TrusteeOrganisation")
          errorHandler.internalServerErrorTemplate.map(html => InternalServerError(html))
      }
      .recoverWith {
        recoverIndexAndGenericException("TrusteeOrganisation", index, request.userAnswers.identifier, "onPageLoad")
      }
  }

  def onPageLoadUpdated(index: Int): Action[AnyContent] = standardActionSets.verifiedForUtr.andThen(nameAction) {
    request =>
      renderTrustee(request.userAnswers, index, request.trusteeName)(using request.request)
  }

  private def renderTrustee(userAnswers: UserAnswers, index: Int, name: String)(using
    request: DataRequest[AnyContent]
  ): Result = {
    val section: AnswerSection = printHelper.printOrganisationTrustee(
      userAnswers = userAnswers,
      adding = false,
      name = name
    )

    Ok(view(section, index))
  }

  def onSubmit(index: Int): Action[AnyContent] = standardActionSets.verifiedForUtr.async { request =>
    given currentRequest: request.type = request
    mapper.mapToTrusteeOrganisation(request.userAnswers) match {
      case Some(t) =>
        amendTrustee(request.userAnswers, t, index)
      case _       =>
        logger.error(s"$logInfo Unable to amend trustee")
        errorHandler.internalServerErrorTemplate.map(html => InternalServerError(html))
    }
  }

  private def amendTrustee(userAnswers: UserAnswers, t: Trustee, index: Int)(using
    hc: HeaderCarrier
  ): Future[Result] =
    for {
      _                  <- trustConnector.amendTrustee(userAnswers.identifier, index, t)
      updatedUserAnswers <- Future.fromTry(userAnswers.deleteAtPath(pages.trustee.basePath))
      _                  <- sessionRepository.set(updatedUserAnswers)
    } yield Redirect(controllers.routes.AddATrusteeController.onPageLoad())

}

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

import controllers.actions.StandardActionSets
import controllers.leadtrustee.individual.routes as ltiRts
import controllers.leadtrustee.organisation.routes as ltoRts
import forms.ReplaceLeadTrusteeFormProvider
import handlers.ErrorHandler
import mapping.extractors.leadtrustee.*
import models.*
import models.requests.DataRequest
import pages.leadtrustee.IsReplacingLeadTrusteePage
import play.api.Logging
import play.api.data.Form
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.*
import repositories.PlaybackRepository
import services.TrustService
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import viewmodels.RadioOption
import views.html.ReplacingLeadTrusteeView

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}
import scala.util.Try

class ReplacingLeadTrusteeController @Inject() (
  override val messagesApi: MessagesApi,
  playbackRepository: PlaybackRepository,
  trust: TrustService,
  standardActionSets: StandardActionSets,
  formProvider: ReplaceLeadTrusteeFormProvider,
  val controllerComponents: MessagesControllerComponents,
  view: ReplacingLeadTrusteeView,
  errorHandler: ErrorHandler,
  individualTrusteeToLeadTrusteeExtractor: IndividualTrusteeToLeadTrusteeExtractor,
  organisationTrusteeToLeadTrusteeExtractor: OrganisationTrusteeToLeadTrusteeExtractor
)(using ec: ExecutionContext)
    extends FrontendBaseController with I18nSupport with Logging {

  private val messageKeyPrefix: String = "replacingLeadTrustee"

  private val form: Form[String] = formProvider.withPrefix(messageKeyPrefix)

  def onPageLoad(): Action[AnyContent] = standardActionSets.verifiedForUtr.async { request =>
    given currentRequest: request.type = request
    trust
      .getAllTrustees(request.userAnswers.identifier)
      .map { case AllTrustees(leadTrustee, trustees) =>
        val existingOptions                  = generateRadioOptions(trustees)
        val hasTrusteesLackingMentalCapacity = trustees.exists(_.lacksMentalCapacity)

        Ok(view(form, getLeadTrusteeName(leadTrustee), existingOptions, hasTrusteesLackingMentalCapacity))
      }
      .recoverWith(recovery)
  }

  def onSubmit(): Action[AnyContent] = standardActionSets.verifiedForUtr.async { request =>
    given currentRequest: request.type = request
    trust
      .getAllTrustees(request.userAnswers.identifier)
      .flatMap { case AllTrustees(leadTrustee, trustees) =>
        form
          .bindFromRequest()
          .fold(
            formWithErrors => {
              val existingOptions                  = generateRadioOptions(trustees)
              val hasTrusteesLackingMentalCapacity = trustees.exists(_.lacksMentalCapacity)

              Future.successful(
                BadRequest(
                  view(
                    formWithErrors,
                    getLeadTrusteeName(leadTrustee),
                    existingOptions,
                    hasTrusteesLackingMentalCapacity
                  )
                )
              )
            },
            {
              case "addNew"    =>
                val updatedAnswers = request.userAnswers.set(IsReplacingLeadTrusteePage, true)
                for {
                  ua <- Future.fromTry(updatedAnswers)
                  _  <- playbackRepository.set(ua)
                } yield Redirect(controllers.leadtrustee.routes.IndividualOrBusinessController.onPageLoad())
              case indexString =>
                val index = indexString.toInt
                trustees(index) match {
                  case trustee: TrusteeIndividual   =>
                    val extractedAnswers =
                      individualTrusteeToLeadTrusteeExtractor.extract(request.userAnswers, trustee, index)

                    populateUserAnswersAndRedirect(
                      extractedAnswers,
                      ltiRts.NeedToAnswerQuestionsController.onPageLoad()
                    )
                  case trustee: TrusteeOrganisation =>
                    val extractedAnswers =
                      organisationTrusteeToLeadTrusteeExtractor.extract(request.userAnswers, trustee, index)

                    populateUserAnswersAndRedirect(
                      extractedAnswers,
                      ltoRts.NeedToAnswerQuestionsController.onPageLoad()
                    )
                }
            }
          )
      }
      .recoverWith(recovery)
  }

  // index trustees before filtering, as filtering first would renumber the options,
  // meaning onSubmit would promote the wrong trustee
  private def generateRadioOptions(trustees: List[Trustee]): List[RadioOption] =
    trustees.zipWithIndex
      .filter { case (trustee, _) => trustee.isEligibleToBeLeadTrustee }
      .map { case (trustee, index) =>
        val name = trustee match {
          case ti: TrusteeIndividual   => ti.name.displayName
          case to: TrusteeOrganisation => to.name
        }

        RadioOption(s"$messageKeyPrefix.$index", s"$index", name)
      }

  private def getLeadTrusteeName(leadTrustee: Option[LeadTrustee])(using request: DataRequest[AnyContent]): String =
    leadTrustee match {
      case Some(individual: LeadTrusteeIndividual)     => individual.name.displayName
      case Some(organisation: LeadTrusteeOrganisation) => organisation.name
      case None                                        => request.messages(using messagesApi)("leadTrusteeName.defaultText")
    }

  private def populateUserAnswersAndRedirect(extractedAnswers: Try[UserAnswers], redirectUrl: Call): Future[Result] =
    for {
      updatedAnswers <- Future.fromTry(extractedAnswers)
      _              <- playbackRepository.set(updatedAnswers)
    } yield Redirect(redirectUrl)

  private def recovery(using request: DataRequest[AnyContent]): PartialFunction[Throwable, Future[Result]] = { case e =>
    logger.error(
      s"[Session ID: ${utils.Session.id(hc)}][UTR/URN: ${request.userAnswers.identifier}]" +
        s" Problem getting trustees: ${e.getMessage}"
    )

    errorHandler.internalServerErrorTemplate.map(html => InternalServerError(html))
  }

}

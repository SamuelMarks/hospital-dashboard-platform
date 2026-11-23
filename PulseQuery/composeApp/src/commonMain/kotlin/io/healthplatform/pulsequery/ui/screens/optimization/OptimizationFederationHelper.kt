/**
 * Single-responsibility helper executing reproducible Model Compendium benchmark,
 * privacy-preserving Federated Learning (`FedAvg` + Differential Privacy), and UX survey
 * requests for [OptimizationViewModel] using `kotlin.Result` without exceptions.
 */
package io.healthplatform.pulsequery.ui.screens.optimization

import io.healthplatform.pulsequery.api.apis.OptimizationApi
import io.healthplatform.pulsequery.api.models.FederatedAggregationRequest
import io.healthplatform.pulsequery.api.models.FederatedAggregationResponse
import io.healthplatform.pulsequery.api.models.ModelComparisonReportResponse
import io.healthplatform.pulsequery.api.models.OptimizationSurveyCreate
import io.healthplatform.pulsequery.api.models.OptimizationUseCase
import io.healthplatform.pulsequery.core.model.OptimizationUseCaseType
import io.healthplatform.pulsequery.core.model.SurveyScore
import io.healthplatform.pulsequery.core.result.andThenSus
import io.healthplatform.pulsequery.core.result.runResultPulseAsync

/**
 * Fetches reproducible LLM compendium benchmarks, executes Federated DP rounds, and submits UX surveys.
 */
internal object OptimizationFederationHelper {
    /**
     * Fetches both [ModelComparisonReportResponse] and [FederatedAggregationResponse].
     *
     * @param api Active [OptimizationApi] instance.
     * @return [Result] wrapping `(comparison, federated)` pair on success.
     */
    suspend fun fetchCompendiumAndFederation(
        api: OptimizationApi
    ): Result<Pair<ModelComparisonReportResponse, FederatedAggregationResponse>> =
        runResultPulseAsync {
            api.getOptimizationModelComparisonApiV1OptimizationBenchmarksComparisonGet().andThenSus { comp ->
                api.getFederatedLearningStatusApiV1OptimizationFederatedStatusGet().map { fed ->
                    Pair(comp, fed)
                }
            }
        }

    /**
     * Executes a parameterized Differential Privacy Federated Averaging round.
     *
     * @param api Active [OptimizationApi] instance.
     * @param dpEpsilon Differential Privacy epsilon budget (`> 0`).
     * @return [Result] wrapping [FederatedAggregationResponse] on success.
     */
    suspend fun executeFederatedRound(
        api: OptimizationApi,
        dpEpsilon: Double
    ): Result<FederatedAggregationResponse> =
        runResultPulseAsync {
            api.runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost(
                FederatedAggregationRequest(dpEpsilon = dpEpsilon)
            )
        }

    /**
     * Submits a structured clinical decision-maker UX evaluation survey.
     *
     * @param api Active [OptimizationApi] instance.
     * @param state Active [OptimizationUiState] providing use case and session ID.
     * @param scores Triple of `(manual, tech, interpretability)` 1-5 ratings.
     * @param feedback Free-text qualitative comments.
     * @return [Result] wrapping `Unit` on success.
     */
    suspend fun sendUserSurvey(
        api: OptimizationApi,
        state: OptimizationUiState,
        scores: Triple<SurveyScore, SurveyScore, SurveyScore>,
        feedback: String
    ): Result<Unit> {
        val surveyUseCase = when (state.selectedUseCase) {
            OptimizationUseCaseType.SERVICE_UNIT -> OptimizationUseCase.service_unit
            OptimizationUseCaseType.SURGICAL_SCHEDULING -> OptimizationUseCase.surgical_scheduling
            OptimizationUseCaseType.STAFFING_OPTIMIZATION -> OptimizationUseCase.staffing_optimization
        }
        return runResultPulseAsync {
            api.submitOptimizationSurveyApiV1OptimizationSurveysPost(
                OptimizationSurveyCreate(
                    scoreVsManualProcess = scores.first.value,
                    scoreVsOtherWorkflowTech = scores.second.value,
                    interpretabilityScore = scores.third.value,
                    sessionId = state.activeSession?.id,
                    useCase = surveyUseCase,
                    roleCategory = "Physician",
                    qualitativeFeedback = feedback
                )
            ).map { }
        }
    }
}

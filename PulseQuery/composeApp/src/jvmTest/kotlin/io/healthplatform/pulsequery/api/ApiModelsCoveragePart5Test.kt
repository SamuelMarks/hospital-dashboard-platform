/**
 * Unit tests verifying kotlinx.serialization round-trips, default values, and getters
 * for OpenAPI model batch 5.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.DesEvaluationSummary
import io.healthplatform.pulsequery.api.models.ExpertBaselineMetricItem
import io.healthplatform.pulsequery.api.models.ModelCandidateResponse
import io.healthplatform.pulsequery.api.models.ModelCompendiumEntrySchema
import io.healthplatform.pulsequery.api.models.ModelInfo
import io.healthplatform.pulsequery.api.models.OptimizationEvaluationSummaryResponse
import io.healthplatform.pulsequery.api.models.OptimizationIterationRequest
import io.healthplatform.pulsequery.api.models.OptimizationIterationResponse
import io.healthplatform.pulsequery.api.models.OptimizationSessionCreate
import io.healthplatform.pulsequery.api.models.OptimizationSessionResponse
import io.healthplatform.pulsequery.api.models.OptimizationSolutionPayload
import io.healthplatform.pulsequery.api.models.OptimizationSurveyResponse
import io.healthplatform.pulsequery.api.models.ServiceUnitConstraint
import io.healthplatform.pulsequery.api.models.StaffingConstraint
import io.healthplatform.pulsequery.api.models.SurgicalScheduleConstraint
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * Serialization and property verification suite for OpenAPI model batch 5.
 */
class ApiModelsCoveragePart5Test {
    /** JSON format encoding explicit defaults for `shouldEncodeElementDefault` branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies JSON round-trips, defaults, and missing-field guards for ModelCandidateResponseAndModelCompendiumEntrySchema. */
    @Test
    fun testModelCandidateResponseAndModelCompendiumEntrySchema() {
        val minModelCandidateResponse = ModelCandidateResponse(modelTag = "v1", generatedSql = "v1", id = "v1", experimentId = "v1", isSelected = true)
        val fullModelCandidateResponse = ModelCandidateResponse(modelTag = "v1", generatedSql = "v1", id = "v1", experimentId = "v1", isSelected = true, sqlHash = "v1", latencyMs = 42)
        val encMinModelCandidateResponse = ApiClient.JSON_DEFAULT.encodeToString(ModelCandidateResponse.serializer(), minModelCandidateResponse)
        val encDefModelCandidateResponse = jsonEncodeDefaults.encodeToString(ModelCandidateResponse.serializer(), minModelCandidateResponse)
        val encFullModelCandidateResponse = ApiClient.JSON_DEFAULT.encodeToString(ModelCandidateResponse.serializer(), fullModelCandidateResponse)
        assertEquals(minModelCandidateResponse, ApiClient.JSON_DEFAULT.decodeFromString(ModelCandidateResponse.serializer(), encMinModelCandidateResponse))
        assertTrue(encDefModelCandidateResponse.startsWith("{"))
        val decModelCandidateResponse = ApiClient.JSON_DEFAULT.decodeFromString(ModelCandidateResponse.serializer(), encFullModelCandidateResponse)
        assertEquals(fullModelCandidateResponse.modelTag, decModelCandidateResponse.modelTag)
        assertEquals(fullModelCandidateResponse.generatedSql, decModelCandidateResponse.generatedSql)
        assertEquals(fullModelCandidateResponse.id, decModelCandidateResponse.id)
        assertEquals(fullModelCandidateResponse.experimentId, decModelCandidateResponse.experimentId)
        assertEquals(fullModelCandidateResponse.isSelected, decModelCandidateResponse.isSelected)
        assertEquals(fullModelCandidateResponse.sqlHash, decModelCandidateResponse.sqlHash)
        assertEquals(fullModelCandidateResponse.latencyMs, decModelCandidateResponse.latencyMs)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ModelCandidateResponse.serializer(), "{}") }.isFailure)
        val minModelCompendiumEntrySchema = ModelCompendiumEntrySchema(modelId = "v1", displayName = "v1", family = ModelCompendiumEntrySchema.Family.litert_odml, deploymentTarget = ModelCompendiumEntrySchema.DeploymentTarget.litert_on_device)
        val fullModelCompendiumEntrySchema = ModelCompendiumEntrySchema(modelId = "v1", displayName = "v1", family = ModelCompendiumEntrySchema.Family.litert_odml, deploymentTarget = ModelCompendiumEntrySchema.DeploymentTarget.litert_on_device, isFineTuned = true, supportsDifferentialPrivacy = true, supportsHotLoading = true)
        val encMinModelCompendiumEntrySchema = ApiClient.JSON_DEFAULT.encodeToString(ModelCompendiumEntrySchema.serializer(), minModelCompendiumEntrySchema)
        val encDefModelCompendiumEntrySchema = jsonEncodeDefaults.encodeToString(ModelCompendiumEntrySchema.serializer(), minModelCompendiumEntrySchema)
        val encFullModelCompendiumEntrySchema = ApiClient.JSON_DEFAULT.encodeToString(ModelCompendiumEntrySchema.serializer(), fullModelCompendiumEntrySchema)
        assertEquals(minModelCompendiumEntrySchema, ApiClient.JSON_DEFAULT.decodeFromString(ModelCompendiumEntrySchema.serializer(), encMinModelCompendiumEntrySchema))
        assertTrue(encDefModelCompendiumEntrySchema.startsWith("{"))
        val decModelCompendiumEntrySchema = ApiClient.JSON_DEFAULT.decodeFromString(ModelCompendiumEntrySchema.serializer(), encFullModelCompendiumEntrySchema)
        assertEquals(fullModelCompendiumEntrySchema.modelId, decModelCompendiumEntrySchema.modelId)
        assertEquals(fullModelCompendiumEntrySchema.displayName, decModelCompendiumEntrySchema.displayName)
        assertEquals(fullModelCompendiumEntrySchema.family, decModelCompendiumEntrySchema.family)
        assertEquals(fullModelCompendiumEntrySchema.deploymentTarget, decModelCompendiumEntrySchema.deploymentTarget)
        assertEquals(fullModelCompendiumEntrySchema.isFineTuned, decModelCompendiumEntrySchema.isFineTuned)
        assertEquals(fullModelCompendiumEntrySchema.supportsDifferentialPrivacy, decModelCompendiumEntrySchema.supportsDifferentialPrivacy)
        assertEquals(fullModelCompendiumEntrySchema.supportsHotLoading, decModelCompendiumEntrySchema.supportsHotLoading)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ModelCompendiumEntrySchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for ModelInfoAndOptimizationEvaluationSummaryResponse. */
    @Test
    fun testModelInfoAndOptimizationEvaluationSummaryResponse() {
        val minModelInfo = ModelInfo(id = "v1", name = "v1", provider = "v1", isLocal = true)
        val fullModelInfo = ModelInfo(id = "v1", name = "v1", provider = "v1", isLocal = true, processorType = "v1", status = "v1", latencyMs = 42.5, errorMessage = "v1", remediation = "v1", supportsSqlGeneration = false, supportsStreaming = false, backendEngine = "v1")
        val encMinModelInfo = ApiClient.JSON_DEFAULT.encodeToString(ModelInfo.serializer(), minModelInfo)
        val encDefModelInfo = jsonEncodeDefaults.encodeToString(ModelInfo.serializer(), minModelInfo)
        val encFullModelInfo = ApiClient.JSON_DEFAULT.encodeToString(ModelInfo.serializer(), fullModelInfo)
        assertEquals(minModelInfo, ApiClient.JSON_DEFAULT.decodeFromString(ModelInfo.serializer(), encMinModelInfo))
        assertTrue(encDefModelInfo.startsWith("{"))
        val decModelInfo = ApiClient.JSON_DEFAULT.decodeFromString(ModelInfo.serializer(), encFullModelInfo)
        assertEquals(fullModelInfo.id, decModelInfo.id)
        assertEquals(fullModelInfo.name, decModelInfo.name)
        assertEquals(fullModelInfo.provider, decModelInfo.provider)
        assertEquals(fullModelInfo.isLocal, decModelInfo.isLocal)
        assertEquals(fullModelInfo.processorType, decModelInfo.processorType)
        assertEquals(fullModelInfo.status, decModelInfo.status)
        assertEquals(fullModelInfo.latencyMs, decModelInfo.latencyMs)
        assertEquals(fullModelInfo.errorMessage, decModelInfo.errorMessage)
        assertEquals(fullModelInfo.remediation, decModelInfo.remediation)
        assertEquals(fullModelInfo.supportsSqlGeneration, decModelInfo.supportsSqlGeneration)
        assertEquals(fullModelInfo.supportsStreaming, decModelInfo.supportsStreaming)
        assertEquals(fullModelInfo.backendEngine, decModelInfo.backendEngine)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ModelInfo.serializer(), "{}") }.isFailure)
        val minOptimizationEvaluationSummaryResponse = OptimizationEvaluationSummaryResponse(totalSessions = 42, totalIterations = 42, meanExpertBaselineGapPct = 42.5, surveyCount = 42, meanScoreVsManualProcess = 42.5, meanScoreVsOtherWorkflowTech = 42.5, meanInterpretabilityScore = 42.5)
        val fullOptimizationEvaluationSummaryResponse = OptimizationEvaluationSummaryResponse(totalSessions = 42, totalIterations = 42, meanExpertBaselineGapPct = 42.5, surveyCount = 42, meanScoreVsManualProcess = 42.5, meanScoreVsOtherWorkflowTech = 42.5, meanInterpretabilityScore = 42.5, recentSurveys = listOf(OptimizationSurveyResponse(id = "v1", userId = "v1", useCase = OptimizationSurveyResponse.UseCase.staffing_optimization, roleCategory = "v1", scoreVsManualProcess = 42, scoreVsOtherWorkflowTech = 42, interpretabilityScore = 42, qualitativeFeedback = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"))))
        val encMinOptimizationEvaluationSummaryResponse = ApiClient.JSON_DEFAULT.encodeToString(OptimizationEvaluationSummaryResponse.serializer(), minOptimizationEvaluationSummaryResponse)
        val encDefOptimizationEvaluationSummaryResponse = jsonEncodeDefaults.encodeToString(OptimizationEvaluationSummaryResponse.serializer(), minOptimizationEvaluationSummaryResponse)
        val encFullOptimizationEvaluationSummaryResponse = ApiClient.JSON_DEFAULT.encodeToString(OptimizationEvaluationSummaryResponse.serializer(), fullOptimizationEvaluationSummaryResponse)
        assertEquals(minOptimizationEvaluationSummaryResponse, ApiClient.JSON_DEFAULT.decodeFromString(OptimizationEvaluationSummaryResponse.serializer(), encMinOptimizationEvaluationSummaryResponse))
        assertTrue(encDefOptimizationEvaluationSummaryResponse.startsWith("{"))
        val decOptimizationEvaluationSummaryResponse = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationEvaluationSummaryResponse.serializer(), encFullOptimizationEvaluationSummaryResponse)
        assertEquals(fullOptimizationEvaluationSummaryResponse.totalSessions, decOptimizationEvaluationSummaryResponse.totalSessions)
        assertEquals(fullOptimizationEvaluationSummaryResponse.totalIterations, decOptimizationEvaluationSummaryResponse.totalIterations)
        assertEquals(fullOptimizationEvaluationSummaryResponse.meanExpertBaselineGapPct, decOptimizationEvaluationSummaryResponse.meanExpertBaselineGapPct)
        assertEquals(fullOptimizationEvaluationSummaryResponse.surveyCount, decOptimizationEvaluationSummaryResponse.surveyCount)
        assertEquals(fullOptimizationEvaluationSummaryResponse.meanScoreVsManualProcess, decOptimizationEvaluationSummaryResponse.meanScoreVsManualProcess)
        assertEquals(fullOptimizationEvaluationSummaryResponse.meanScoreVsOtherWorkflowTech, decOptimizationEvaluationSummaryResponse.meanScoreVsOtherWorkflowTech)
        assertEquals(fullOptimizationEvaluationSummaryResponse.meanInterpretabilityScore, decOptimizationEvaluationSummaryResponse.meanInterpretabilityScore)
        assertEquals(fullOptimizationEvaluationSummaryResponse.recentSurveys, decOptimizationEvaluationSummaryResponse.recentSurveys)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(OptimizationEvaluationSummaryResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for OptimizationIterationRequestAndOptimizationIterationResponse. */
    @Test
    fun testOptimizationIterationRequestAndOptimizationIterationResponse() {
        val minOptimizationIterationRequest = OptimizationIterationRequest(prompt = "v1")
        val fullOptimizationIterationRequest = OptimizationIterationRequest(prompt = "v1", quickActionId = OptimizationIterationRequest.QuickActionId.optimize_nurse_staffing, modelId = "v1", serviceConstraints = listOf(ServiceUnitConstraint(constraintType = ServiceUnitConstraint.ConstraintType.max_service_beds)), surgicalConstraints = listOf(SurgicalScheduleConstraint(constraintType = SurgicalScheduleConstraint.ConstraintType.surgeon_block_cap)), staffingConstraints = listOf(StaffingConstraint(constraintType = StaffingConstraint.ConstraintType.seasonality_surge_multiplier)), resetConstraints = true)
        val encMinOptimizationIterationRequest = ApiClient.JSON_DEFAULT.encodeToString(OptimizationIterationRequest.serializer(), minOptimizationIterationRequest)
        val encDefOptimizationIterationRequest = jsonEncodeDefaults.encodeToString(OptimizationIterationRequest.serializer(), minOptimizationIterationRequest)
        val encFullOptimizationIterationRequest = ApiClient.JSON_DEFAULT.encodeToString(OptimizationIterationRequest.serializer(), fullOptimizationIterationRequest)
        assertEquals(minOptimizationIterationRequest, ApiClient.JSON_DEFAULT.decodeFromString(OptimizationIterationRequest.serializer(), encMinOptimizationIterationRequest))
        assertTrue(encDefOptimizationIterationRequest.startsWith("{"))
        val decOptimizationIterationRequest = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationIterationRequest.serializer(), encFullOptimizationIterationRequest)
        assertEquals(fullOptimizationIterationRequest.prompt, decOptimizationIterationRequest.prompt)
        assertEquals(fullOptimizationIterationRequest.quickActionId, decOptimizationIterationRequest.quickActionId)
        assertEquals(fullOptimizationIterationRequest.modelId, decOptimizationIterationRequest.modelId)
        assertEquals(fullOptimizationIterationRequest.serviceConstraints, decOptimizationIterationRequest.serviceConstraints)
        assertEquals(fullOptimizationIterationRequest.surgicalConstraints, decOptimizationIterationRequest.surgicalConstraints)
        assertEquals(fullOptimizationIterationRequest.staffingConstraints, decOptimizationIterationRequest.staffingConstraints)
        assertEquals(fullOptimizationIterationRequest.resetConstraints, decOptimizationIterationRequest.resetConstraints)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(OptimizationIterationRequest.serializer(), "{}") }.isFailure)
        val minOptimizationIterationResponse = OptimizationIterationResponse(id = "v1", sessionId = "v1", turnIndex = 42, userPrompt = "v1", modelId = "v1", assistantExplanation = "v1", solution = OptimizationSolutionPayload(useCase = OptimizationSolutionPayload.UseCase.staffing_optimization, objectiveValue = 42.5, solveTimeMs = 42.5, desEvaluation = DesEvaluationSummary(useCase = DesEvaluationSummary.UseCase.staffing_optimization, overallExpertGapPct = 42.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "v1", label = "v1", unitLabel = "v1", manualHistoricalValue = 42.5, expertBaselineValue = 42.5, llmMpaxValue = 42.5, improvementVsManualPct = 42.5, expertAttainmentPct = 42.5)))), latencyMs = 42, createdAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullOptimizationIterationResponse = OptimizationIterationResponse(id = "v1", sessionId = "v1", turnIndex = 42, userPrompt = "v1", modelId = "v1", assistantExplanation = "v1", solution = OptimizationSolutionPayload(useCase = OptimizationSolutionPayload.UseCase.staffing_optimization, objectiveValue = 42.5, solveTimeMs = 42.5, desEvaluation = DesEvaluationSummary(useCase = DesEvaluationSummary.UseCase.staffing_optimization, overallExpertGapPct = 42.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "v1", label = "v1", unitLabel = "v1", manualHistoricalValue = 42.5, expertBaselineValue = 42.5, llmMpaxValue = 42.5, improvementVsManualPct = 42.5, expertAttainmentPct = 42.5)))), latencyMs = 42, createdAt = Instant.parse("2026-11-14T12:00:00Z"), quickActionId = "v1", followUpSuggestions = listOf("v1"), clarifyingQuestions = listOf("q1"))
        val encMinOptimizationIterationResponse = ApiClient.JSON_DEFAULT.encodeToString(OptimizationIterationResponse.serializer(), minOptimizationIterationResponse)
        val encDefOptimizationIterationResponse = jsonEncodeDefaults.encodeToString(OptimizationIterationResponse.serializer(), minOptimizationIterationResponse)
        val encFullOptimizationIterationResponse = ApiClient.JSON_DEFAULT.encodeToString(OptimizationIterationResponse.serializer(), fullOptimizationIterationResponse)
        assertEquals(minOptimizationIterationResponse, ApiClient.JSON_DEFAULT.decodeFromString(OptimizationIterationResponse.serializer(), encMinOptimizationIterationResponse))
        assertTrue(encDefOptimizationIterationResponse.startsWith("{"))
        val decOptimizationIterationResponse = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationIterationResponse.serializer(), encFullOptimizationIterationResponse)
        assertEquals(fullOptimizationIterationResponse.id, decOptimizationIterationResponse.id)
        assertEquals(fullOptimizationIterationResponse.sessionId, decOptimizationIterationResponse.sessionId)
        assertEquals(fullOptimizationIterationResponse.turnIndex, decOptimizationIterationResponse.turnIndex)
        assertEquals(fullOptimizationIterationResponse.userPrompt, decOptimizationIterationResponse.userPrompt)
        assertEquals(fullOptimizationIterationResponse.modelId, decOptimizationIterationResponse.modelId)
        assertEquals(fullOptimizationIterationResponse.assistantExplanation, decOptimizationIterationResponse.assistantExplanation)
        assertEquals(fullOptimizationIterationResponse.solution, decOptimizationIterationResponse.solution)
        assertEquals(fullOptimizationIterationResponse.latencyMs, decOptimizationIterationResponse.latencyMs)
        assertEquals(fullOptimizationIterationResponse.createdAt, decOptimizationIterationResponse.createdAt)
        assertEquals(fullOptimizationIterationResponse.quickActionId, decOptimizationIterationResponse.quickActionId)
        assertEquals(fullOptimizationIterationResponse.followUpSuggestions, decOptimizationIterationResponse.followUpSuggestions)
        assertEquals(fullOptimizationIterationResponse.clarifyingQuestions, decOptimizationIterationResponse.clarifyingQuestions)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(OptimizationIterationResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for OptimizationSessionCreateAndOptimizationSessionResponse. */
    @Test
    fun testOptimizationSessionCreateAndOptimizationSessionResponse() {
        val minOptimizationSessionCreate = OptimizationSessionCreate()
        val fullOptimizationSessionCreate = OptimizationSessionCreate(useCase = OptimizationSessionCreate.UseCase.staffing_optimization, institutionId = "v1", title = "v1", initialPrompt = "v1", modelId = "v1")
        val encMinOptimizationSessionCreate = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSessionCreate.serializer(), minOptimizationSessionCreate)
        val encDefOptimizationSessionCreate = jsonEncodeDefaults.encodeToString(OptimizationSessionCreate.serializer(), minOptimizationSessionCreate)
        val encFullOptimizationSessionCreate = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSessionCreate.serializer(), fullOptimizationSessionCreate)
        assertEquals(minOptimizationSessionCreate, ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSessionCreate.serializer(), encMinOptimizationSessionCreate))
        assertTrue(encDefOptimizationSessionCreate.startsWith("{"))
        val decOptimizationSessionCreate = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSessionCreate.serializer(), encFullOptimizationSessionCreate)
        assertEquals(fullOptimizationSessionCreate.useCase, decOptimizationSessionCreate.useCase)
        assertEquals(fullOptimizationSessionCreate.institutionId, decOptimizationSessionCreate.institutionId)
        assertEquals(fullOptimizationSessionCreate.title, decOptimizationSessionCreate.title)
        assertEquals(fullOptimizationSessionCreate.initialPrompt, decOptimizationSessionCreate.initialPrompt)
        assertEquals(fullOptimizationSessionCreate.modelId, decOptimizationSessionCreate.modelId)
        val minOptimizationSessionResponse = OptimizationSessionResponse(id = "v1", userId = "v1", useCase = OptimizationSessionResponse.UseCase.staffing_optimization, institutionId = "v1", title = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"), updatedAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullOptimizationSessionResponse = OptimizationSessionResponse(id = "v1", userId = "v1", useCase = OptimizationSessionResponse.UseCase.staffing_optimization, institutionId = "v1", title = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"), updatedAt = Instant.parse("2026-11-14T12:00:00Z"), latestSolution = OptimizationSolutionPayload(useCase = OptimizationSolutionPayload.UseCase.staffing_optimization, objectiveValue = 42.5, solveTimeMs = 42.5, desEvaluation = DesEvaluationSummary(useCase = DesEvaluationSummary.UseCase.staffing_optimization, overallExpertGapPct = 42.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "v1", label = "v1", unitLabel = "v1", manualHistoricalValue = 42.5, expertBaselineValue = 42.5, llmMpaxValue = 42.5, improvementVsManualPct = 42.5, expertAttainmentPct = 42.5)))), iterations = listOf(OptimizationIterationResponse(id = "v1", sessionId = "v1", turnIndex = 42, userPrompt = "v1", modelId = "v1", assistantExplanation = "v1", solution = OptimizationSolutionPayload(useCase = OptimizationSolutionPayload.UseCase.staffing_optimization, objectiveValue = 42.5, solveTimeMs = 42.5, desEvaluation = DesEvaluationSummary(useCase = DesEvaluationSummary.UseCase.staffing_optimization, overallExpertGapPct = 42.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "v1", label = "v1", unitLabel = "v1", manualHistoricalValue = 42.5, expertBaselineValue = 42.5, llmMpaxValue = 42.5, improvementVsManualPct = 42.5, expertAttainmentPct = 42.5)))), latencyMs = 42, createdAt = Instant.parse("2026-11-14T12:00:00Z"))))
        val encMinOptimizationSessionResponse = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSessionResponse.serializer(), minOptimizationSessionResponse)
        val encDefOptimizationSessionResponse = jsonEncodeDefaults.encodeToString(OptimizationSessionResponse.serializer(), minOptimizationSessionResponse)
        val encFullOptimizationSessionResponse = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSessionResponse.serializer(), fullOptimizationSessionResponse)
        assertEquals(minOptimizationSessionResponse, ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSessionResponse.serializer(), encMinOptimizationSessionResponse))
        assertTrue(encDefOptimizationSessionResponse.startsWith("{"))
        val decOptimizationSessionResponse = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSessionResponse.serializer(), encFullOptimizationSessionResponse)
        assertEquals(fullOptimizationSessionResponse.id, decOptimizationSessionResponse.id)
        assertEquals(fullOptimizationSessionResponse.userId, decOptimizationSessionResponse.userId)
        assertEquals(fullOptimizationSessionResponse.useCase, decOptimizationSessionResponse.useCase)
        assertEquals(fullOptimizationSessionResponse.institutionId, decOptimizationSessionResponse.institutionId)
        assertEquals(fullOptimizationSessionResponse.title, decOptimizationSessionResponse.title)
        assertEquals(fullOptimizationSessionResponse.createdAt, decOptimizationSessionResponse.createdAt)
        assertEquals(fullOptimizationSessionResponse.updatedAt, decOptimizationSessionResponse.updatedAt)
        assertEquals(fullOptimizationSessionResponse.latestSolution, decOptimizationSessionResponse.latestSolution)
        assertEquals(fullOptimizationSessionResponse.iterations, decOptimizationSessionResponse.iterations)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSessionResponse.serializer(), "{}") }.isFailure)
    }
}

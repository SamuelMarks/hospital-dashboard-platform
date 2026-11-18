/**
 * Unit tests verifying kotlinx.serialization round-trips, default values, and getters
 * for OpenAPI model batch 6.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.DesEvaluationSummary
import io.healthplatform.pulsequery.api.models.ExpertBaselineMetricItem
import io.healthplatform.pulsequery.api.models.OptimizationSolutionPayload
import io.healthplatform.pulsequery.api.models.OptimizationSolveRequest
import io.healthplatform.pulsequery.api.models.OptimizationSurveyCreate
import io.healthplatform.pulsequery.api.models.OptimizationSurveyResponse
import io.healthplatform.pulsequery.api.models.PasswordResetResponse
import io.healthplatform.pulsequery.api.models.PostgresHealthSchema
import io.healthplatform.pulsequery.api.models.PropensityLosImpactSchema
import io.healthplatform.pulsequery.api.models.QuickActionDefinitionSchema
import io.healthplatform.pulsequery.api.models.ServiceUnitAssignmentRow
import io.healthplatform.pulsequery.api.models.ServiceUnitConstraint
import io.healthplatform.pulsequery.api.models.StaffingConstraint
import io.healthplatform.pulsequery.api.models.StaffingShiftAssignmentRow
import io.healthplatform.pulsequery.api.models.SurgicalBlockAssignmentRow
import io.healthplatform.pulsequery.api.models.SurgicalScheduleConstraint
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * Serialization and property verification suite for OpenAPI model batch 6.
 */
class ApiModelsCoveragePart6Test {
    /** JSON format encoding explicit defaults for `shouldEncodeElementDefault` branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies JSON round-trips, defaults, and missing-field guards for OptimizationSolutionPayloadAndOptimizationSolveRequest. */
    @Test
    fun testOptimizationSolutionPayloadAndOptimizationSolveRequest() {
        val minOptimizationSolutionPayload = OptimizationSolutionPayload(useCase = OptimizationSolutionPayload.UseCase.staffing_optimization, objectiveValue = 42.5, solveTimeMs = 42.5, desEvaluation = DesEvaluationSummary(useCase = DesEvaluationSummary.UseCase.staffing_optimization, overallExpertGapPct = 42.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "v1", label = "v1", unitLabel = "v1", manualHistoricalValue = 42.5, expertBaselineValue = 42.5, llmMpaxValue = 42.5, improvementVsManualPct = 42.5, expertAttainmentPct = 42.5))))
        val fullOptimizationSolutionPayload = OptimizationSolutionPayload(useCase = OptimizationSolutionPayload.UseCase.staffing_optimization, objectiveValue = 42.5, solveTimeMs = 42.5, desEvaluation = DesEvaluationSummary(useCase = DesEvaluationSummary.UseCase.staffing_optimization, overallExpertGapPct = 42.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "v1", label = "v1", unitLabel = "v1", manualHistoricalValue = 42.5, expertBaselineValue = 42.5, llmMpaxValue = 42.5, improvementVsManualPct = 42.5, expertAttainmentPct = 42.5))), institutionId = "v1", solverStatus = OptimizationSolutionPayload.SolverStatus.INFEASIBLE, serviceUnitAssignments = listOf(ServiceUnitAssignmentRow(service = "v1", unit = "v1", isHomeUnit = true, baselinePatientDays = 42.5, expertBaselinePatientDays = 42.5, optimizedPatientDays = 42.5, allocatedBeds = 42, deltaPatientDays = 42.5)), surgicalScheduleAssignments = listOf(SurgicalBlockAssignmentRow(program = SurgicalBlockAssignmentRow.Program.POINTS, procedureGroup = "v1", recoveryUnit = "v1", dayOfWeek = SurgicalBlockAssignmentRow.DayOfWeek.Fri, baselineCases = 42.5, optimizedCases = 42.5, expectedPostopLosDays = 42.5, expectedUnitOccupancy = 42.5, unitCapacity = 42)), staffingAssignments = listOf(StaffingShiftAssignmentRow(unit = "v1", seasonWindow = "v1", scheduledCoreRns = 42.5, scheduledFloatRns = 42.5, scheduledPhysicians = 42.5, unexpectedOvertimeShifts = 42.5, administrativeADays = 42.5, staffingCostPerPatientDay = 42.5, netMarginContribution = 42.5)), appliedServiceConstraints = listOf(ServiceUnitConstraint(constraintType = ServiceUnitConstraint.ConstraintType.max_service_beds)), appliedSurgicalConstraints = listOf(SurgicalScheduleConstraint(constraintType = SurgicalScheduleConstraint.ConstraintType.surgeon_block_cap)), appliedStaffingConstraints = listOf(StaffingConstraint(constraintType = StaffingConstraint.ConstraintType.seasonality_surge_multiplier)), clarifyingQuestions = listOf("q1"))
        val encMinOptimizationSolutionPayload = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSolutionPayload.serializer(), minOptimizationSolutionPayload)
        val encDefOptimizationSolutionPayload = jsonEncodeDefaults.encodeToString(OptimizationSolutionPayload.serializer(), minOptimizationSolutionPayload)
        val encFullOptimizationSolutionPayload = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSolutionPayload.serializer(), fullOptimizationSolutionPayload)
        assertEquals(minOptimizationSolutionPayload, ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSolutionPayload.serializer(), encMinOptimizationSolutionPayload))
        assertTrue(encDefOptimizationSolutionPayload.startsWith("{"))
        val decOptimizationSolutionPayload = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSolutionPayload.serializer(), encFullOptimizationSolutionPayload)
        assertEquals(fullOptimizationSolutionPayload.useCase, decOptimizationSolutionPayload.useCase)
        assertEquals(fullOptimizationSolutionPayload.objectiveValue, decOptimizationSolutionPayload.objectiveValue)
        assertEquals(fullOptimizationSolutionPayload.solveTimeMs, decOptimizationSolutionPayload.solveTimeMs)
        assertEquals(fullOptimizationSolutionPayload.desEvaluation, decOptimizationSolutionPayload.desEvaluation)
        assertEquals(fullOptimizationSolutionPayload.institutionId, decOptimizationSolutionPayload.institutionId)
        assertEquals(fullOptimizationSolutionPayload.solverStatus, decOptimizationSolutionPayload.solverStatus)
        assertEquals(fullOptimizationSolutionPayload.serviceUnitAssignments, decOptimizationSolutionPayload.serviceUnitAssignments)
        assertEquals(fullOptimizationSolutionPayload.surgicalScheduleAssignments, decOptimizationSolutionPayload.surgicalScheduleAssignments)
        assertEquals(fullOptimizationSolutionPayload.staffingAssignments, decOptimizationSolutionPayload.staffingAssignments)
        assertEquals(fullOptimizationSolutionPayload.appliedServiceConstraints, decOptimizationSolutionPayload.appliedServiceConstraints)
        assertEquals(fullOptimizationSolutionPayload.appliedSurgicalConstraints, decOptimizationSolutionPayload.appliedSurgicalConstraints)
        assertEquals(fullOptimizationSolutionPayload.appliedStaffingConstraints, decOptimizationSolutionPayload.appliedStaffingConstraints)
        assertEquals(fullOptimizationSolutionPayload.clarifyingQuestions, decOptimizationSolutionPayload.clarifyingQuestions)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSolutionPayload.serializer(), "{}") }.isFailure)
        val minOptimizationSolveRequest = OptimizationSolveRequest()
        val fullOptimizationSolveRequest = OptimizationSolveRequest(useCase = OptimizationSolveRequest.UseCase.staffing_optimization, institutionId = "v1", prompt = "v1", modelId = "v1", serviceConstraints = listOf(ServiceUnitConstraint(constraintType = ServiceUnitConstraint.ConstraintType.max_service_beds)), surgicalConstraints = listOf(SurgicalScheduleConstraint(constraintType = SurgicalScheduleConstraint.ConstraintType.surgeon_block_cap)), staffingConstraints = listOf(StaffingConstraint(constraintType = StaffingConstraint.ConstraintType.seasonality_surge_multiplier)))
        val encMinOptimizationSolveRequest = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSolveRequest.serializer(), minOptimizationSolveRequest)
        val encDefOptimizationSolveRequest = jsonEncodeDefaults.encodeToString(OptimizationSolveRequest.serializer(), minOptimizationSolveRequest)
        val encFullOptimizationSolveRequest = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSolveRequest.serializer(), fullOptimizationSolveRequest)
        assertEquals(minOptimizationSolveRequest, ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSolveRequest.serializer(), encMinOptimizationSolveRequest))
        assertTrue(encDefOptimizationSolveRequest.startsWith("{"))
        val decOptimizationSolveRequest = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSolveRequest.serializer(), encFullOptimizationSolveRequest)
        assertEquals(fullOptimizationSolveRequest.useCase, decOptimizationSolveRequest.useCase)
        assertEquals(fullOptimizationSolveRequest.institutionId, decOptimizationSolveRequest.institutionId)
        assertEquals(fullOptimizationSolveRequest.prompt, decOptimizationSolveRequest.prompt)
        assertEquals(fullOptimizationSolveRequest.modelId, decOptimizationSolveRequest.modelId)
        assertEquals(fullOptimizationSolveRequest.serviceConstraints, decOptimizationSolveRequest.serviceConstraints)
        assertEquals(fullOptimizationSolveRequest.surgicalConstraints, decOptimizationSolveRequest.surgicalConstraints)
        assertEquals(fullOptimizationSolveRequest.staffingConstraints, decOptimizationSolveRequest.staffingConstraints)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for OptimizationSurveyCreateAndOptimizationSurveyResponse. */
    @Test
    fun testOptimizationSurveyCreateAndOptimizationSurveyResponse() {
        val minOptimizationSurveyCreate = OptimizationSurveyCreate(scoreVsManualProcess = 42, scoreVsOtherWorkflowTech = 42, interpretabilityScore = 42)
        val fullOptimizationSurveyCreate = OptimizationSurveyCreate(scoreVsManualProcess = 42, scoreVsOtherWorkflowTech = 42, interpretabilityScore = 42, sessionId = "v1", useCase = OptimizationSurveyCreate.UseCase.staffing_optimization, roleCategory = "v1", qualitativeFeedback = "v1")
        val encMinOptimizationSurveyCreate = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSurveyCreate.serializer(), minOptimizationSurveyCreate)
        val encDefOptimizationSurveyCreate = jsonEncodeDefaults.encodeToString(OptimizationSurveyCreate.serializer(), minOptimizationSurveyCreate)
        val encFullOptimizationSurveyCreate = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSurveyCreate.serializer(), fullOptimizationSurveyCreate)
        assertEquals(minOptimizationSurveyCreate, ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSurveyCreate.serializer(), encMinOptimizationSurveyCreate))
        assertTrue(encDefOptimizationSurveyCreate.startsWith("{"))
        val decOptimizationSurveyCreate = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSurveyCreate.serializer(), encFullOptimizationSurveyCreate)
        assertEquals(fullOptimizationSurveyCreate.scoreVsManualProcess, decOptimizationSurveyCreate.scoreVsManualProcess)
        assertEquals(fullOptimizationSurveyCreate.scoreVsOtherWorkflowTech, decOptimizationSurveyCreate.scoreVsOtherWorkflowTech)
        assertEquals(fullOptimizationSurveyCreate.interpretabilityScore, decOptimizationSurveyCreate.interpretabilityScore)
        assertEquals(fullOptimizationSurveyCreate.sessionId, decOptimizationSurveyCreate.sessionId)
        assertEquals(fullOptimizationSurveyCreate.useCase, decOptimizationSurveyCreate.useCase)
        assertEquals(fullOptimizationSurveyCreate.roleCategory, decOptimizationSurveyCreate.roleCategory)
        assertEquals(fullOptimizationSurveyCreate.qualitativeFeedback, decOptimizationSurveyCreate.qualitativeFeedback)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSurveyCreate.serializer(), "{}") }.isFailure)
        val minOptimizationSurveyResponse = OptimizationSurveyResponse(id = "v1", userId = "v1", useCase = OptimizationSurveyResponse.UseCase.staffing_optimization, roleCategory = "v1", scoreVsManualProcess = 42, scoreVsOtherWorkflowTech = 42, interpretabilityScore = 42, qualitativeFeedback = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullOptimizationSurveyResponse = OptimizationSurveyResponse(id = "v1", userId = "v1", useCase = OptimizationSurveyResponse.UseCase.staffing_optimization, roleCategory = "v1", scoreVsManualProcess = 42, scoreVsOtherWorkflowTech = 42, interpretabilityScore = 42, qualitativeFeedback = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"), sessionId = "v1")
        val encMinOptimizationSurveyResponse = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSurveyResponse.serializer(), minOptimizationSurveyResponse)
        val encDefOptimizationSurveyResponse = jsonEncodeDefaults.encodeToString(OptimizationSurveyResponse.serializer(), minOptimizationSurveyResponse)
        val encFullOptimizationSurveyResponse = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSurveyResponse.serializer(), fullOptimizationSurveyResponse)
        assertEquals(minOptimizationSurveyResponse, ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSurveyResponse.serializer(), encMinOptimizationSurveyResponse))
        assertTrue(encDefOptimizationSurveyResponse.startsWith("{"))
        val decOptimizationSurveyResponse = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSurveyResponse.serializer(), encFullOptimizationSurveyResponse)
        assertEquals(fullOptimizationSurveyResponse.id, decOptimizationSurveyResponse.id)
        assertEquals(fullOptimizationSurveyResponse.userId, decOptimizationSurveyResponse.userId)
        assertEquals(fullOptimizationSurveyResponse.useCase, decOptimizationSurveyResponse.useCase)
        assertEquals(fullOptimizationSurveyResponse.roleCategory, decOptimizationSurveyResponse.roleCategory)
        assertEquals(fullOptimizationSurveyResponse.scoreVsManualProcess, decOptimizationSurveyResponse.scoreVsManualProcess)
        assertEquals(fullOptimizationSurveyResponse.scoreVsOtherWorkflowTech, decOptimizationSurveyResponse.scoreVsOtherWorkflowTech)
        assertEquals(fullOptimizationSurveyResponse.interpretabilityScore, decOptimizationSurveyResponse.interpretabilityScore)
        assertEquals(fullOptimizationSurveyResponse.qualitativeFeedback, decOptimizationSurveyResponse.qualitativeFeedback)
        assertEquals(fullOptimizationSurveyResponse.createdAt, decOptimizationSurveyResponse.createdAt)
        assertEquals(fullOptimizationSurveyResponse.sessionId, decOptimizationSurveyResponse.sessionId)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSurveyResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for PasswordResetResponseAndPostgresHealthSchema. */
    @Test
    fun testPasswordResetResponseAndPostgresHealthSchema() {
        val minPasswordResetResponse = PasswordResetResponse(message = "v1")
        val fullPasswordResetResponse = PasswordResetResponse(message = "v1", resetToken = "v1")
        val encMinPasswordResetResponse = ApiClient.JSON_DEFAULT.encodeToString(PasswordResetResponse.serializer(), minPasswordResetResponse)
        val encDefPasswordResetResponse = jsonEncodeDefaults.encodeToString(PasswordResetResponse.serializer(), minPasswordResetResponse)
        val encFullPasswordResetResponse = ApiClient.JSON_DEFAULT.encodeToString(PasswordResetResponse.serializer(), fullPasswordResetResponse)
        assertEquals(minPasswordResetResponse, ApiClient.JSON_DEFAULT.decodeFromString(PasswordResetResponse.serializer(), encMinPasswordResetResponse))
        assertTrue(encDefPasswordResetResponse.startsWith("{"))
        val decPasswordResetResponse = ApiClient.JSON_DEFAULT.decodeFromString(PasswordResetResponse.serializer(), encFullPasswordResetResponse)
        assertEquals(fullPasswordResetResponse.message, decPasswordResetResponse.message)
        assertEquals(fullPasswordResetResponse.resetToken, decPasswordResetResponse.resetToken)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(PasswordResetResponse.serializer(), "{}") }.isFailure)
        val minPostgresHealthSchema = PostgresHealthSchema(status = "v1")
        val fullPostgresHealthSchema = PostgresHealthSchema(status = "v1", latencyMs = 42.5, details = "v1", error = "v1")
        val encMinPostgresHealthSchema = ApiClient.JSON_DEFAULT.encodeToString(PostgresHealthSchema.serializer(), minPostgresHealthSchema)
        val encDefPostgresHealthSchema = jsonEncodeDefaults.encodeToString(PostgresHealthSchema.serializer(), minPostgresHealthSchema)
        val encFullPostgresHealthSchema = ApiClient.JSON_DEFAULT.encodeToString(PostgresHealthSchema.serializer(), fullPostgresHealthSchema)
        assertEquals(minPostgresHealthSchema, ApiClient.JSON_DEFAULT.decodeFromString(PostgresHealthSchema.serializer(), encMinPostgresHealthSchema))
        assertTrue(encDefPostgresHealthSchema.startsWith("{"))
        val decPostgresHealthSchema = ApiClient.JSON_DEFAULT.decodeFromString(PostgresHealthSchema.serializer(), encFullPostgresHealthSchema)
        assertEquals(fullPostgresHealthSchema.status, decPostgresHealthSchema.status)
        assertEquals(fullPostgresHealthSchema.latencyMs, decPostgresHealthSchema.latencyMs)
        assertEquals(fullPostgresHealthSchema.details, decPostgresHealthSchema.details)
        assertEquals(fullPostgresHealthSchema.error, decPostgresHealthSchema.error)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(PostgresHealthSchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for PropensityLosImpactSchemaAndQuickActionDefinitionSchema. */
    @Test
    fun testPropensityLosImpactSchemaAndQuickActionDefinitionSchema() {
        val minPropensityLosImpactSchema = PropensityLosImpactSchema(baselineMeanLosDays = 42.5, optimizedMeanLosDays = 42.5, estimatedPatientDaysSaved = 42.5, offServiceLosPenaltyDays = 42.5)
        val fullPropensityLosImpactSchema = PropensityLosImpactSchema(baselineMeanLosDays = 42.5, optimizedMeanLosDays = 42.5, estimatedPatientDaysSaved = 42.5, offServiceLosPenaltyDays = 42.5)
        val encMinPropensityLosImpactSchema = ApiClient.JSON_DEFAULT.encodeToString(PropensityLosImpactSchema.serializer(), minPropensityLosImpactSchema)
        val encDefPropensityLosImpactSchema = jsonEncodeDefaults.encodeToString(PropensityLosImpactSchema.serializer(), minPropensityLosImpactSchema)
        val encFullPropensityLosImpactSchema = ApiClient.JSON_DEFAULT.encodeToString(PropensityLosImpactSchema.serializer(), fullPropensityLosImpactSchema)
        assertEquals(minPropensityLosImpactSchema, ApiClient.JSON_DEFAULT.decodeFromString(PropensityLosImpactSchema.serializer(), encMinPropensityLosImpactSchema))
        assertTrue(encDefPropensityLosImpactSchema.startsWith("{"))
        val decPropensityLosImpactSchema = ApiClient.JSON_DEFAULT.decodeFromString(PropensityLosImpactSchema.serializer(), encFullPropensityLosImpactSchema)
        assertEquals(fullPropensityLosImpactSchema.baselineMeanLosDays, decPropensityLosImpactSchema.baselineMeanLosDays)
        assertEquals(fullPropensityLosImpactSchema.optimizedMeanLosDays, decPropensityLosImpactSchema.optimizedMeanLosDays)
        assertEquals(fullPropensityLosImpactSchema.estimatedPatientDaysSaved, decPropensityLosImpactSchema.estimatedPatientDaysSaved)
        assertEquals(fullPropensityLosImpactSchema.offServiceLosPenaltyDays, decPropensityLosImpactSchema.offServiceLosPenaltyDays)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(PropensityLosImpactSchema.serializer(), "{}") }.isFailure)
        val minQuickActionDefinitionSchema = QuickActionDefinitionSchema(actionId = QuickActionDefinitionSchema.ActionId.optimize_nurse_staffing, label = "v1", icon = "v1", description = "v1", useCase = QuickActionDefinitionSchema.UseCase.staffing_optimization, defaultPrompt = "v1")
        val fullQuickActionDefinitionSchema = QuickActionDefinitionSchema(actionId = QuickActionDefinitionSchema.ActionId.optimize_nurse_staffing, label = "v1", icon = "v1", description = "v1", useCase = QuickActionDefinitionSchema.UseCase.staffing_optimization, defaultPrompt = "v1")
        val encMinQuickActionDefinitionSchema = ApiClient.JSON_DEFAULT.encodeToString(QuickActionDefinitionSchema.serializer(), minQuickActionDefinitionSchema)
        val encDefQuickActionDefinitionSchema = jsonEncodeDefaults.encodeToString(QuickActionDefinitionSchema.serializer(), minQuickActionDefinitionSchema)
        val encFullQuickActionDefinitionSchema = ApiClient.JSON_DEFAULT.encodeToString(QuickActionDefinitionSchema.serializer(), fullQuickActionDefinitionSchema)
        assertEquals(minQuickActionDefinitionSchema, ApiClient.JSON_DEFAULT.decodeFromString(QuickActionDefinitionSchema.serializer(), encMinQuickActionDefinitionSchema))
        assertTrue(encDefQuickActionDefinitionSchema.startsWith("{"))
        val decQuickActionDefinitionSchema = ApiClient.JSON_DEFAULT.decodeFromString(QuickActionDefinitionSchema.serializer(), encFullQuickActionDefinitionSchema)
        assertEquals(fullQuickActionDefinitionSchema.actionId, decQuickActionDefinitionSchema.actionId)
        assertEquals(fullQuickActionDefinitionSchema.label, decQuickActionDefinitionSchema.label)
        assertEquals(fullQuickActionDefinitionSchema.icon, decQuickActionDefinitionSchema.icon)
        assertEquals(fullQuickActionDefinitionSchema.description, decQuickActionDefinitionSchema.description)
        assertEquals(fullQuickActionDefinitionSchema.useCase, decQuickActionDefinitionSchema.useCase)
        assertEquals(fullQuickActionDefinitionSchema.defaultPrompt, decQuickActionDefinitionSchema.defaultPrompt)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(QuickActionDefinitionSchema.serializer(), "{}") }.isFailure)
    }
}

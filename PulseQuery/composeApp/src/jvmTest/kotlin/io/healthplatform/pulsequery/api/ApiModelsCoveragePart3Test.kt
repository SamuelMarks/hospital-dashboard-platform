/**
 * Unit tests verifying kotlinx.serialization round-trips, default values, and getters
 * for OpenAPI model batch 3.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.DataHealthSchema
import io.healthplatform.pulsequery.api.models.DesEvaluationSummary
import io.healthplatform.pulsequery.api.models.DiagnosticWarningSchema
import io.healthplatform.pulsequery.api.models.DuckDbHealthSchema
import io.healthplatform.pulsequery.api.models.ExperimentResponse
import io.healthplatform.pulsequery.api.models.ExpertBaselineMetricItem
import io.healthplatform.pulsequery.api.models.ForgotPasswordRequest
import io.healthplatform.pulsequery.api.models.HTTPValidationError
import io.healthplatform.pulsequery.api.models.ModelCandidateResponse
import io.healthplatform.pulsequery.api.models.PropensityLosImpactSchema
import io.healthplatform.pulsequery.api.models.ValidationError
import io.healthplatform.pulsequery.api.models.ValidationErrorLocInner
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * Serialization and property verification suite for OpenAPI model batch 3.
 */
class ApiModelsCoveragePart3Test {
    /** JSON format encoding explicit defaults for `shouldEncodeElementDefault` branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies JSON round-trips, defaults, and missing-field guards for DataHealthSchemaAndDesEvaluationSummary. */
    @Test
    fun testDataHealthSchemaAndDesEvaluationSummary() {
        val minDataHealthSchema = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true)
        val fullDataHealthSchema = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true, missingFiles = listOf("v1"), rowCounts = mapOf("k" to 42))
        val encMinDataHealthSchema = ApiClient.JSON_DEFAULT.encodeToString(DataHealthSchema.serializer(), minDataHealthSchema)
        val encDefDataHealthSchema = jsonEncodeDefaults.encodeToString(DataHealthSchema.serializer(), minDataHealthSchema)
        val encFullDataHealthSchema = ApiClient.JSON_DEFAULT.encodeToString(DataHealthSchema.serializer(), fullDataHealthSchema)
        assertEquals(minDataHealthSchema, ApiClient.JSON_DEFAULT.decodeFromString(DataHealthSchema.serializer(), encMinDataHealthSchema))
        assertTrue(encDefDataHealthSchema.startsWith("{"))
        val decDataHealthSchema = ApiClient.JSON_DEFAULT.decodeFromString(DataHealthSchema.serializer(), encFullDataHealthSchema)
        assertEquals(fullDataHealthSchema.hasDefaultData, decDataHealthSchema.hasDefaultData)
        assertEquals(fullDataHealthSchema.fallbackGenerated, decDataHealthSchema.fallbackGenerated)
        assertEquals(fullDataHealthSchema.missingFiles, decDataHealthSchema.missingFiles)
        assertEquals(fullDataHealthSchema.rowCounts, decDataHealthSchema.rowCounts)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DataHealthSchema.serializer(), "{}") }.isFailure)
        val minDesEvaluationSummary = DesEvaluationSummary(useCase = DesEvaluationSummary.UseCase.staffing_optimization, overallExpertGapPct = 42.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "v1", label = "v1", unitLabel = "v1", manualHistoricalValue = 42.5, expertBaselineValue = 42.5, llmMpaxValue = 42.5, improvementVsManualPct = 42.5, expertAttainmentPct = 42.5)))
        val fullDesEvaluationSummary = DesEvaluationSummary(useCase = DesEvaluationSummary.UseCase.staffing_optimization, overallExpertGapPct = 42.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "v1", label = "v1", unitLabel = "v1", manualHistoricalValue = 42.5, expertBaselineValue = 42.5, llmMpaxValue = 42.5, improvementVsManualPct = 42.5, expertAttainmentPct = 42.5)), replications = 42, horizonDays = 42, propensityLosImpact = PropensityLosImpactSchema(baselineMeanLosDays = 42.5, optimizedMeanLosDays = 42.5, estimatedPatientDaysSaved = 42.5, offServiceLosPenaltyDays = 42.5), postopMeanToMedianRatio = 42.5)
        val encMinDesEvaluationSummary = ApiClient.JSON_DEFAULT.encodeToString(DesEvaluationSummary.serializer(), minDesEvaluationSummary)
        val encDefDesEvaluationSummary = jsonEncodeDefaults.encodeToString(DesEvaluationSummary.serializer(), minDesEvaluationSummary)
        val encFullDesEvaluationSummary = ApiClient.JSON_DEFAULT.encodeToString(DesEvaluationSummary.serializer(), fullDesEvaluationSummary)
        assertEquals(minDesEvaluationSummary, ApiClient.JSON_DEFAULT.decodeFromString(DesEvaluationSummary.serializer(), encMinDesEvaluationSummary))
        assertTrue(encDefDesEvaluationSummary.startsWith("{"))
        val decDesEvaluationSummary = ApiClient.JSON_DEFAULT.decodeFromString(DesEvaluationSummary.serializer(), encFullDesEvaluationSummary)
        assertEquals(fullDesEvaluationSummary.useCase, decDesEvaluationSummary.useCase)
        assertEquals(fullDesEvaluationSummary.overallExpertGapPct, decDesEvaluationSummary.overallExpertGapPct)
        assertEquals(fullDesEvaluationSummary.metrics, decDesEvaluationSummary.metrics)
        assertEquals(fullDesEvaluationSummary.replications, decDesEvaluationSummary.replications)
        assertEquals(fullDesEvaluationSummary.horizonDays, decDesEvaluationSummary.horizonDays)
        assertEquals(fullDesEvaluationSummary.propensityLosImpact, decDesEvaluationSummary.propensityLosImpact)
        assertEquals(fullDesEvaluationSummary.postopMeanToMedianRatio, decDesEvaluationSummary.postopMeanToMedianRatio)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DesEvaluationSummary.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for DiagnosticWarningSchemaAndDuckDbHealthSchema. */
    @Test
    fun testDiagnosticWarningSchemaAndDuckDbHealthSchema() {
        val minDiagnosticWarningSchema = DiagnosticWarningSchema(code = "v1", message = "v1", severity = "v1", remediation = "v1", timestamp = "v1")
        val fullDiagnosticWarningSchema = DiagnosticWarningSchema(code = "v1", message = "v1", severity = "v1", remediation = "v1", timestamp = "v1")
        val encMinDiagnosticWarningSchema = ApiClient.JSON_DEFAULT.encodeToString(DiagnosticWarningSchema.serializer(), minDiagnosticWarningSchema)
        val encDefDiagnosticWarningSchema = jsonEncodeDefaults.encodeToString(DiagnosticWarningSchema.serializer(), minDiagnosticWarningSchema)
        val encFullDiagnosticWarningSchema = ApiClient.JSON_DEFAULT.encodeToString(DiagnosticWarningSchema.serializer(), fullDiagnosticWarningSchema)
        assertEquals(minDiagnosticWarningSchema, ApiClient.JSON_DEFAULT.decodeFromString(DiagnosticWarningSchema.serializer(), encMinDiagnosticWarningSchema))
        assertTrue(encDefDiagnosticWarningSchema.startsWith("{"))
        val decDiagnosticWarningSchema = ApiClient.JSON_DEFAULT.decodeFromString(DiagnosticWarningSchema.serializer(), encFullDiagnosticWarningSchema)
        assertEquals(fullDiagnosticWarningSchema.code, decDiagnosticWarningSchema.code)
        assertEquals(fullDiagnosticWarningSchema.message, decDiagnosticWarningSchema.message)
        assertEquals(fullDiagnosticWarningSchema.severity, decDiagnosticWarningSchema.severity)
        assertEquals(fullDiagnosticWarningSchema.remediation, decDiagnosticWarningSchema.remediation)
        assertEquals(fullDiagnosticWarningSchema.timestamp, decDiagnosticWarningSchema.timestamp)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DiagnosticWarningSchema.serializer(), "{}") }.isFailure)
        val minDuckDbHealthSchema = DuckDbHealthSchema(status = "v1")
        val fullDuckDbHealthSchema = DuckDbHealthSchema(status = "v1", path = "v1", tables = mapOf("k" to 42), totalTables = 42, error = "v1")
        val encMinDuckDbHealthSchema = ApiClient.JSON_DEFAULT.encodeToString(DuckDbHealthSchema.serializer(), minDuckDbHealthSchema)
        val encDefDuckDbHealthSchema = jsonEncodeDefaults.encodeToString(DuckDbHealthSchema.serializer(), minDuckDbHealthSchema)
        val encFullDuckDbHealthSchema = ApiClient.JSON_DEFAULT.encodeToString(DuckDbHealthSchema.serializer(), fullDuckDbHealthSchema)
        assertEquals(minDuckDbHealthSchema, ApiClient.JSON_DEFAULT.decodeFromString(DuckDbHealthSchema.serializer(), encMinDuckDbHealthSchema))
        assertTrue(encDefDuckDbHealthSchema.startsWith("{"))
        val decDuckDbHealthSchema = ApiClient.JSON_DEFAULT.decodeFromString(DuckDbHealthSchema.serializer(), encFullDuckDbHealthSchema)
        assertEquals(fullDuckDbHealthSchema.status, decDuckDbHealthSchema.status)
        assertEquals(fullDuckDbHealthSchema.path, decDuckDbHealthSchema.path)
        assertEquals(fullDuckDbHealthSchema.tables, decDuckDbHealthSchema.tables)
        assertEquals(fullDuckDbHealthSchema.totalTables, decDuckDbHealthSchema.totalTables)
        assertEquals(fullDuckDbHealthSchema.error, decDuckDbHealthSchema.error)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DuckDbHealthSchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for ExperimentResponseAndExpertBaselineMetricItem. */
    @Test
    fun testExperimentResponseAndExpertBaselineMetricItem() {
        val minExperimentResponse = ExperimentResponse(promptText = "v1", id = "v1", userId = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullExperimentResponse = ExperimentResponse(promptText = "v1", id = "v1", userId = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"), promptStrategy = "v1", candidates = listOf(ModelCandidateResponse(modelTag = "v1", generatedSql = "v1", id = "v1", experimentId = "v1", isSelected = true)))
        val encMinExperimentResponse = ApiClient.JSON_DEFAULT.encodeToString(ExperimentResponse.serializer(), minExperimentResponse)
        val encDefExperimentResponse = jsonEncodeDefaults.encodeToString(ExperimentResponse.serializer(), minExperimentResponse)
        val encFullExperimentResponse = ApiClient.JSON_DEFAULT.encodeToString(ExperimentResponse.serializer(), fullExperimentResponse)
        assertEquals(minExperimentResponse, ApiClient.JSON_DEFAULT.decodeFromString(ExperimentResponse.serializer(), encMinExperimentResponse))
        assertTrue(encDefExperimentResponse.startsWith("{"))
        val decExperimentResponse = ApiClient.JSON_DEFAULT.decodeFromString(ExperimentResponse.serializer(), encFullExperimentResponse)
        assertEquals(fullExperimentResponse.promptText, decExperimentResponse.promptText)
        assertEquals(fullExperimentResponse.id, decExperimentResponse.id)
        assertEquals(fullExperimentResponse.userId, decExperimentResponse.userId)
        assertEquals(fullExperimentResponse.createdAt, decExperimentResponse.createdAt)
        assertEquals(fullExperimentResponse.promptStrategy, decExperimentResponse.promptStrategy)
        assertEquals(fullExperimentResponse.candidates, decExperimentResponse.candidates)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ExperimentResponse.serializer(), "{}") }.isFailure)
        val minExpertBaselineMetricItem = ExpertBaselineMetricItem(metricKey = "v1", label = "v1", unitLabel = "v1", manualHistoricalValue = 42.5, expertBaselineValue = 42.5, llmMpaxValue = 42.5, improvementVsManualPct = 42.5, expertAttainmentPct = 42.5)
        val fullExpertBaselineMetricItem = ExpertBaselineMetricItem(metricKey = "v1", label = "v1", unitLabel = "v1", manualHistoricalValue = 42.5, expertBaselineValue = 42.5, llmMpaxValue = 42.5, improvementVsManualPct = 42.5, expertAttainmentPct = 42.5, lowerIsBetter = false)
        val encMinExpertBaselineMetricItem = ApiClient.JSON_DEFAULT.encodeToString(ExpertBaselineMetricItem.serializer(), minExpertBaselineMetricItem)
        val encDefExpertBaselineMetricItem = jsonEncodeDefaults.encodeToString(ExpertBaselineMetricItem.serializer(), minExpertBaselineMetricItem)
        val encFullExpertBaselineMetricItem = ApiClient.JSON_DEFAULT.encodeToString(ExpertBaselineMetricItem.serializer(), fullExpertBaselineMetricItem)
        assertEquals(minExpertBaselineMetricItem, ApiClient.JSON_DEFAULT.decodeFromString(ExpertBaselineMetricItem.serializer(), encMinExpertBaselineMetricItem))
        assertTrue(encDefExpertBaselineMetricItem.startsWith("{"))
        val decExpertBaselineMetricItem = ApiClient.JSON_DEFAULT.decodeFromString(ExpertBaselineMetricItem.serializer(), encFullExpertBaselineMetricItem)
        assertEquals(fullExpertBaselineMetricItem.metricKey, decExpertBaselineMetricItem.metricKey)
        assertEquals(fullExpertBaselineMetricItem.label, decExpertBaselineMetricItem.label)
        assertEquals(fullExpertBaselineMetricItem.unitLabel, decExpertBaselineMetricItem.unitLabel)
        assertEquals(fullExpertBaselineMetricItem.manualHistoricalValue, decExpertBaselineMetricItem.manualHistoricalValue)
        assertEquals(fullExpertBaselineMetricItem.expertBaselineValue, decExpertBaselineMetricItem.expertBaselineValue)
        assertEquals(fullExpertBaselineMetricItem.llmMpaxValue, decExpertBaselineMetricItem.llmMpaxValue)
        assertEquals(fullExpertBaselineMetricItem.improvementVsManualPct, decExpertBaselineMetricItem.improvementVsManualPct)
        assertEquals(fullExpertBaselineMetricItem.expertAttainmentPct, decExpertBaselineMetricItem.expertAttainmentPct)
        assertEquals(fullExpertBaselineMetricItem.lowerIsBetter, decExpertBaselineMetricItem.lowerIsBetter)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ExpertBaselineMetricItem.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for ForgotPasswordRequestAndHTTPValidationError. */
    @Test
    fun testForgotPasswordRequestAndHTTPValidationError() {
        val minForgotPasswordRequest = ForgotPasswordRequest(email = "v1")
        val fullForgotPasswordRequest = ForgotPasswordRequest(email = "v1")
        val encMinForgotPasswordRequest = ApiClient.JSON_DEFAULT.encodeToString(ForgotPasswordRequest.serializer(), minForgotPasswordRequest)
        val encDefForgotPasswordRequest = jsonEncodeDefaults.encodeToString(ForgotPasswordRequest.serializer(), minForgotPasswordRequest)
        val encFullForgotPasswordRequest = ApiClient.JSON_DEFAULT.encodeToString(ForgotPasswordRequest.serializer(), fullForgotPasswordRequest)
        assertEquals(minForgotPasswordRequest, ApiClient.JSON_DEFAULT.decodeFromString(ForgotPasswordRequest.serializer(), encMinForgotPasswordRequest))
        assertTrue(encDefForgotPasswordRequest.startsWith("{"))
        val decForgotPasswordRequest = ApiClient.JSON_DEFAULT.decodeFromString(ForgotPasswordRequest.serializer(), encFullForgotPasswordRequest)
        assertEquals(fullForgotPasswordRequest.email, decForgotPasswordRequest.email)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ForgotPasswordRequest.serializer(), "{}") }.isFailure)
        val minHTTPValidationError = HTTPValidationError()
        val fullHTTPValidationError = HTTPValidationError(detail = listOf(ValidationError(loc = listOf(ValidationErrorLocInner()), msg = "v1", type = "v1")))
        val encMinHTTPValidationError = ApiClient.JSON_DEFAULT.encodeToString(HTTPValidationError.serializer(), minHTTPValidationError)
        val encDefHTTPValidationError = jsonEncodeDefaults.encodeToString(HTTPValidationError.serializer(), minHTTPValidationError)
        val encFullHTTPValidationError = ApiClient.JSON_DEFAULT.encodeToString(HTTPValidationError.serializer(), fullHTTPValidationError)
        assertEquals(minHTTPValidationError, ApiClient.JSON_DEFAULT.decodeFromString(HTTPValidationError.serializer(), encMinHTTPValidationError))
        assertTrue(encDefHTTPValidationError.startsWith("{"))
        val decHTTPValidationError = ApiClient.JSON_DEFAULT.decodeFromString(HTTPValidationError.serializer(), encFullHTTPValidationError)
        assertEquals(fullHTTPValidationError.detail?.size, decHTTPValidationError.detail?.size)
    }
}

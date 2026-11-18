/**
 * Unit tests verifying kotlinx.serialization round-trips, default values, and getters
 * for OpenAPI model batch 7.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.DesEvaluationSummary
import io.healthplatform.pulsequery.api.models.ExpertBaselineMetricItem
import io.healthplatform.pulsequery.api.models.OptimizationSolutionPayload
import io.healthplatform.pulsequery.api.models.QuickActionExecutionRequest
import io.healthplatform.pulsequery.api.models.QuickActionExecutionResponse
import io.healthplatform.pulsequery.api.models.RefreshTokenRequest
import io.healthplatform.pulsequery.api.models.ReingestResponse
import io.healthplatform.pulsequery.api.models.ResetPasswordRequest
import io.healthplatform.pulsequery.api.models.SQLExecutionRequest
import io.healthplatform.pulsequery.api.models.SQLExecutionResponse
import io.healthplatform.pulsequery.api.models.SQLGenerationRequest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Serialization and property verification suite for OpenAPI model batch 7.
 */
class ApiModelsCoveragePart7Test {
    /** JSON format encoding explicit defaults for `shouldEncodeElementDefault` branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies JSON round-trips, defaults, and missing-field guards for QuickActionExecutionRequestAndQuickActionExecutionResponse. */
    @Test
    fun testQuickActionExecutionRequestAndQuickActionExecutionResponse() {
        val minQuickActionExecutionRequest = QuickActionExecutionRequest()
        val fullQuickActionExecutionRequest = QuickActionExecutionRequest(institutionId = "v1", useCase = QuickActionExecutionRequest.UseCase.staffing_optimization, unitFilter = "u1", serviceFilter = "s1")
        val encMinQuickActionExecutionRequest = ApiClient.JSON_DEFAULT.encodeToString(QuickActionExecutionRequest.serializer(), minQuickActionExecutionRequest)
        val encDefQuickActionExecutionRequest = jsonEncodeDefaults.encodeToString(QuickActionExecutionRequest.serializer(), minQuickActionExecutionRequest)
        val encFullQuickActionExecutionRequest = ApiClient.JSON_DEFAULT.encodeToString(QuickActionExecutionRequest.serializer(), fullQuickActionExecutionRequest)
        assertEquals(minQuickActionExecutionRequest, ApiClient.JSON_DEFAULT.decodeFromString(QuickActionExecutionRequest.serializer(), encMinQuickActionExecutionRequest))
        assertTrue(encDefQuickActionExecutionRequest.startsWith("{"))
        val decQuickActionExecutionRequest = ApiClient.JSON_DEFAULT.decodeFromString(QuickActionExecutionRequest.serializer(), encFullQuickActionExecutionRequest)
        assertEquals(fullQuickActionExecutionRequest.institutionId, decQuickActionExecutionRequest.institutionId)
        assertEquals(fullQuickActionExecutionRequest.useCase, decQuickActionExecutionRequest.useCase)
        assertEquals(fullQuickActionExecutionRequest.unitFilter, decQuickActionExecutionRequest.unitFilter)
        assertEquals(fullQuickActionExecutionRequest.serviceFilter, decQuickActionExecutionRequest.serviceFilter)
        val minQuickActionExecutionResponse = QuickActionExecutionResponse(actionId = QuickActionExecutionResponse.ActionId.optimize_nurse_staffing, title = "v1", summaryMarkdown = "v1", columns = listOf("v1"), rows = listOf(mapOf("k" to JsonPrimitive("scalar"))))
        val fullQuickActionExecutionResponse = QuickActionExecutionResponse(actionId = QuickActionExecutionResponse.ActionId.optimize_nurse_staffing, title = "v1", summaryMarkdown = "v1", columns = listOf("v1"), rows = listOf(mapOf("k" to JsonPrimitive("scalar"))), optimizationSolution = OptimizationSolutionPayload(useCase = OptimizationSolutionPayload.UseCase.staffing_optimization, objectiveValue = 42.5, solveTimeMs = 42.5, desEvaluation = DesEvaluationSummary(useCase = DesEvaluationSummary.UseCase.staffing_optimization, overallExpertGapPct = 42.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "v1", label = "v1", unitLabel = "v1", manualHistoricalValue = 42.5, expertBaselineValue = 42.5, llmMpaxValue = 42.5, improvementVsManualPct = 42.5, expertAttainmentPct = 42.5)))))
        val encMinQuickActionExecutionResponse = ApiClient.JSON_DEFAULT.encodeToString(QuickActionExecutionResponse.serializer(), minQuickActionExecutionResponse)
        val encDefQuickActionExecutionResponse = jsonEncodeDefaults.encodeToString(QuickActionExecutionResponse.serializer(), minQuickActionExecutionResponse)
        val encFullQuickActionExecutionResponse = ApiClient.JSON_DEFAULT.encodeToString(QuickActionExecutionResponse.serializer(), fullQuickActionExecutionResponse)
        assertEquals(minQuickActionExecutionResponse, ApiClient.JSON_DEFAULT.decodeFromString(QuickActionExecutionResponse.serializer(), encMinQuickActionExecutionResponse))
        assertTrue(encDefQuickActionExecutionResponse.startsWith("{"))
        val decQuickActionExecutionResponse = ApiClient.JSON_DEFAULT.decodeFromString(QuickActionExecutionResponse.serializer(), encFullQuickActionExecutionResponse)
        assertEquals(fullQuickActionExecutionResponse.actionId, decQuickActionExecutionResponse.actionId)
        assertEquals(fullQuickActionExecutionResponse.title, decQuickActionExecutionResponse.title)
        assertEquals(fullQuickActionExecutionResponse.summaryMarkdown, decQuickActionExecutionResponse.summaryMarkdown)
        assertEquals(fullQuickActionExecutionResponse.columns, decQuickActionExecutionResponse.columns)
        assertEquals(fullQuickActionExecutionResponse.rows, decQuickActionExecutionResponse.rows)
        assertEquals(fullQuickActionExecutionResponse.optimizationSolution, decQuickActionExecutionResponse.optimizationSolution)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(QuickActionExecutionResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for RefreshTokenRequestAndReingestResponse. */
    @Test
    fun testRefreshTokenRequestAndReingestResponse() {
        val minRefreshTokenRequest = RefreshTokenRequest(refreshToken = "v1")
        val fullRefreshTokenRequest = RefreshTokenRequest(refreshToken = "v1")
        val encMinRefreshTokenRequest = ApiClient.JSON_DEFAULT.encodeToString(RefreshTokenRequest.serializer(), minRefreshTokenRequest)
        val encDefRefreshTokenRequest = jsonEncodeDefaults.encodeToString(RefreshTokenRequest.serializer(), minRefreshTokenRequest)
        val encFullRefreshTokenRequest = ApiClient.JSON_DEFAULT.encodeToString(RefreshTokenRequest.serializer(), fullRefreshTokenRequest)
        assertEquals(minRefreshTokenRequest, ApiClient.JSON_DEFAULT.decodeFromString(RefreshTokenRequest.serializer(), encMinRefreshTokenRequest))
        assertTrue(encDefRefreshTokenRequest.startsWith("{"))
        val decRefreshTokenRequest = ApiClient.JSON_DEFAULT.decodeFromString(RefreshTokenRequest.serializer(), encFullRefreshTokenRequest)
        assertEquals(fullRefreshTokenRequest.refreshToken, decRefreshTokenRequest.refreshToken)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(RefreshTokenRequest.serializer(), "{}") }.isFailure)
        val minReingestResponse = ReingestResponse(success = true, message = "v1")
        val fullReingestResponse = ReingestResponse(success = true, message = "v1", tables = mapOf("k" to 42))
        val encMinReingestResponse = ApiClient.JSON_DEFAULT.encodeToString(ReingestResponse.serializer(), minReingestResponse)
        val encDefReingestResponse = jsonEncodeDefaults.encodeToString(ReingestResponse.serializer(), minReingestResponse)
        val encFullReingestResponse = ApiClient.JSON_DEFAULT.encodeToString(ReingestResponse.serializer(), fullReingestResponse)
        assertEquals(minReingestResponse, ApiClient.JSON_DEFAULT.decodeFromString(ReingestResponse.serializer(), encMinReingestResponse))
        assertTrue(encDefReingestResponse.startsWith("{"))
        val decReingestResponse = ApiClient.JSON_DEFAULT.decodeFromString(ReingestResponse.serializer(), encFullReingestResponse)
        assertEquals(fullReingestResponse.success, decReingestResponse.success)
        assertEquals(fullReingestResponse.message, decReingestResponse.message)
        assertEquals(fullReingestResponse.tables, decReingestResponse.tables)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ReingestResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for ResetPasswordRequestAndSQLExecutionRequest. */
    @Test
    fun testResetPasswordRequestAndSQLExecutionRequest() {
        val minResetPasswordRequest = ResetPasswordRequest(token = "v1", newPassword = "v1")
        val fullResetPasswordRequest = ResetPasswordRequest(token = "v1", newPassword = "v1")
        val encMinResetPasswordRequest = ApiClient.JSON_DEFAULT.encodeToString(ResetPasswordRequest.serializer(), minResetPasswordRequest)
        val encDefResetPasswordRequest = jsonEncodeDefaults.encodeToString(ResetPasswordRequest.serializer(), minResetPasswordRequest)
        val encFullResetPasswordRequest = ApiClient.JSON_DEFAULT.encodeToString(ResetPasswordRequest.serializer(), fullResetPasswordRequest)
        assertEquals(minResetPasswordRequest, ApiClient.JSON_DEFAULT.decodeFromString(ResetPasswordRequest.serializer(), encMinResetPasswordRequest))
        assertTrue(encDefResetPasswordRequest.startsWith("{"))
        val decResetPasswordRequest = ApiClient.JSON_DEFAULT.decodeFromString(ResetPasswordRequest.serializer(), encFullResetPasswordRequest)
        assertEquals(fullResetPasswordRequest.token, decResetPasswordRequest.token)
        assertEquals(fullResetPasswordRequest.newPassword, decResetPasswordRequest.newPassword)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ResetPasswordRequest.serializer(), "{}") }.isFailure)
        val minSQLExecutionRequest = SQLExecutionRequest(sql = "v1")
        val fullSQLExecutionRequest = SQLExecutionRequest(sql = "v1", maxRows = 42, globalParams = buildJsonObject { put("k", "v") })
        val encMinSQLExecutionRequest = ApiClient.JSON_DEFAULT.encodeToString(SQLExecutionRequest.serializer(), minSQLExecutionRequest)
        val encDefSQLExecutionRequest = jsonEncodeDefaults.encodeToString(SQLExecutionRequest.serializer(), minSQLExecutionRequest)
        val encFullSQLExecutionRequest = ApiClient.JSON_DEFAULT.encodeToString(SQLExecutionRequest.serializer(), fullSQLExecutionRequest)
        assertEquals(minSQLExecutionRequest, ApiClient.JSON_DEFAULT.decodeFromString(SQLExecutionRequest.serializer(), encMinSQLExecutionRequest))
        assertTrue(encDefSQLExecutionRequest.startsWith("{"))
        val decSQLExecutionRequest = ApiClient.JSON_DEFAULT.decodeFromString(SQLExecutionRequest.serializer(), encFullSQLExecutionRequest)
        assertEquals(fullSQLExecutionRequest.sql, decSQLExecutionRequest.sql)
        assertEquals(fullSQLExecutionRequest.maxRows, decSQLExecutionRequest.maxRows)
        assertEquals(fullSQLExecutionRequest.globalParams, decSQLExecutionRequest.globalParams)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SQLExecutionRequest.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for SQLExecutionResponseAndSQLGenerationRequest. */
    @Test
    fun testSQLExecutionResponseAndSQLGenerationRequest() {
        val minSQLExecutionResponse = SQLExecutionResponse(data = listOf(buildJsonObject { put("k", "v") }), columns = listOf("v1"))
        val fullSQLExecutionResponse = SQLExecutionResponse(data = listOf(buildJsonObject { put("k", "v") }), columns = listOf("v1"), error = "v1")
        val encMinSQLExecutionResponse = ApiClient.JSON_DEFAULT.encodeToString(SQLExecutionResponse.serializer(), minSQLExecutionResponse)
        val encDefSQLExecutionResponse = jsonEncodeDefaults.encodeToString(SQLExecutionResponse.serializer(), minSQLExecutionResponse)
        val encFullSQLExecutionResponse = ApiClient.JSON_DEFAULT.encodeToString(SQLExecutionResponse.serializer(), fullSQLExecutionResponse)
        assertEquals(minSQLExecutionResponse, ApiClient.JSON_DEFAULT.decodeFromString(SQLExecutionResponse.serializer(), encMinSQLExecutionResponse))
        assertTrue(encDefSQLExecutionResponse.startsWith("{"))
        val decSQLExecutionResponse = ApiClient.JSON_DEFAULT.decodeFromString(SQLExecutionResponse.serializer(), encFullSQLExecutionResponse)
        assertEquals(fullSQLExecutionResponse.data, decSQLExecutionResponse.data)
        assertEquals(fullSQLExecutionResponse.columns, decSQLExecutionResponse.columns)
        assertEquals(fullSQLExecutionResponse.error, decSQLExecutionResponse.error)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SQLExecutionResponse.serializer(), "{}") }.isFailure)
        val minSQLGenerationRequest = SQLGenerationRequest(prompt = "v1")
        val fullSQLGenerationRequest = SQLGenerationRequest(prompt = "v1")
        val encMinSQLGenerationRequest = ApiClient.JSON_DEFAULT.encodeToString(SQLGenerationRequest.serializer(), minSQLGenerationRequest)
        val encDefSQLGenerationRequest = jsonEncodeDefaults.encodeToString(SQLGenerationRequest.serializer(), minSQLGenerationRequest)
        val encFullSQLGenerationRequest = ApiClient.JSON_DEFAULT.encodeToString(SQLGenerationRequest.serializer(), fullSQLGenerationRequest)
        assertEquals(minSQLGenerationRequest, ApiClient.JSON_DEFAULT.decodeFromString(SQLGenerationRequest.serializer(), encMinSQLGenerationRequest))
        assertTrue(encDefSQLGenerationRequest.startsWith("{"))
        val decSQLGenerationRequest = ApiClient.JSON_DEFAULT.decodeFromString(SQLGenerationRequest.serializer(), encFullSQLGenerationRequest)
        assertEquals(fullSQLGenerationRequest.prompt, decSQLGenerationRequest.prompt)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SQLGenerationRequest.serializer(), "{}") }.isFailure)
    }
}

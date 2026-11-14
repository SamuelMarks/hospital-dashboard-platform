/**
 * Unit tests verifying kotlinx.serialization round-trips, default values, and getters
 * for OpenAPI model batch 1.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.AdminSettingsResponse
import io.healthplatform.pulsequery.api.models.AdminSettingsUpdateRequest
import io.healthplatform.pulsequery.api.models.AlertRuleCreate
import io.healthplatform.pulsequery.api.models.AlertRuleResponse
import io.healthplatform.pulsequery.api.models.AlertRuleUpdate
import io.healthplatform.pulsequery.api.models.AlertSeverity
import io.healthplatform.pulsequery.api.models.BedCapacityAlert
import io.healthplatform.pulsequery.api.models.BenchmarkScenarioSchema
import io.healthplatform.pulsequery.api.models.ColumnInfo
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * Serialization and property verification suite for OpenAPI model batch 1.
 */
class ApiModelsCoveragePart1Test {
    /** JSON format encoding explicit defaults for `shouldEncodeElementDefault` branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies JSON round-trips, defaults, and missing-field guards for AdminSettingsResponseAndAdminSettingsUpdateRequest. */
    @Test
    fun testAdminSettingsResponseAndAdminSettingsUpdateRequest() {
        val minAdminSettingsResponse = AdminSettingsResponse(apiKeys = mapOf("k" to "v1"), visibleModels = listOf("v1"))
        val fullAdminSettingsResponse = AdminSettingsResponse(apiKeys = mapOf("k" to "v1"), visibleModels = listOf("v1"), configuredModels = listOf("v1"), ollamaApiBase = "v1", gemma4SqlEnabled = false, gemma4SqlBackend = "v1", gemma4SqlModelName = "v1", gemma4SqlApiBase = "v1")
        val encMinAdminSettingsResponse = ApiClient.JSON_DEFAULT.encodeToString(AdminSettingsResponse.serializer(), minAdminSettingsResponse)
        val encDefAdminSettingsResponse = jsonEncodeDefaults.encodeToString(AdminSettingsResponse.serializer(), minAdminSettingsResponse)
        val encFullAdminSettingsResponse = ApiClient.JSON_DEFAULT.encodeToString(AdminSettingsResponse.serializer(), fullAdminSettingsResponse)
        assertEquals(minAdminSettingsResponse, ApiClient.JSON_DEFAULT.decodeFromString(AdminSettingsResponse.serializer(), encMinAdminSettingsResponse))
        assertTrue(encDefAdminSettingsResponse.startsWith("{"))
        val decAdminSettingsResponse = ApiClient.JSON_DEFAULT.decodeFromString(AdminSettingsResponse.serializer(), encFullAdminSettingsResponse)
        assertEquals(fullAdminSettingsResponse.apiKeys, decAdminSettingsResponse.apiKeys)
        assertEquals(fullAdminSettingsResponse.visibleModels, decAdminSettingsResponse.visibleModels)
        assertEquals(fullAdminSettingsResponse.configuredModels, decAdminSettingsResponse.configuredModels)
        assertEquals(fullAdminSettingsResponse.ollamaApiBase, decAdminSettingsResponse.ollamaApiBase)
        assertEquals(fullAdminSettingsResponse.gemma4SqlEnabled, decAdminSettingsResponse.gemma4SqlEnabled)
        assertEquals(fullAdminSettingsResponse.gemma4SqlBackend, decAdminSettingsResponse.gemma4SqlBackend)
        assertEquals(fullAdminSettingsResponse.gemma4SqlModelName, decAdminSettingsResponse.gemma4SqlModelName)
        assertEquals(fullAdminSettingsResponse.gemma4SqlApiBase, decAdminSettingsResponse.gemma4SqlApiBase)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(AdminSettingsResponse.serializer(), "{}") }.isFailure)
        val minAdminSettingsUpdateRequest = AdminSettingsUpdateRequest(apiKeys = mapOf("k" to "v1"), visibleModels = listOf("v1"))
        val fullAdminSettingsUpdateRequest = AdminSettingsUpdateRequest(apiKeys = mapOf("k" to "v1"), visibleModels = listOf("v1"), configuredModels = listOf("v1"), ollamaApiBase = "v1", gemma4SqlEnabled = true, gemma4SqlBackend = "v1", gemma4SqlModelName = "v1", gemma4SqlApiBase = "v1")
        val encMinAdminSettingsUpdateRequest = ApiClient.JSON_DEFAULT.encodeToString(AdminSettingsUpdateRequest.serializer(), minAdminSettingsUpdateRequest)
        val encDefAdminSettingsUpdateRequest = jsonEncodeDefaults.encodeToString(AdminSettingsUpdateRequest.serializer(), minAdminSettingsUpdateRequest)
        val encFullAdminSettingsUpdateRequest = ApiClient.JSON_DEFAULT.encodeToString(AdminSettingsUpdateRequest.serializer(), fullAdminSettingsUpdateRequest)
        assertEquals(minAdminSettingsUpdateRequest, ApiClient.JSON_DEFAULT.decodeFromString(AdminSettingsUpdateRequest.serializer(), encMinAdminSettingsUpdateRequest))
        assertTrue(encDefAdminSettingsUpdateRequest.startsWith("{"))
        val decAdminSettingsUpdateRequest = ApiClient.JSON_DEFAULT.decodeFromString(AdminSettingsUpdateRequest.serializer(), encFullAdminSettingsUpdateRequest)
        assertEquals(fullAdminSettingsUpdateRequest.apiKeys, decAdminSettingsUpdateRequest.apiKeys)
        assertEquals(fullAdminSettingsUpdateRequest.visibleModels, decAdminSettingsUpdateRequest.visibleModels)
        assertEquals(fullAdminSettingsUpdateRequest.configuredModels, decAdminSettingsUpdateRequest.configuredModels)
        assertEquals(fullAdminSettingsUpdateRequest.ollamaApiBase, decAdminSettingsUpdateRequest.ollamaApiBase)
        assertEquals(fullAdminSettingsUpdateRequest.gemma4SqlEnabled, decAdminSettingsUpdateRequest.gemma4SqlEnabled)
        assertEquals(fullAdminSettingsUpdateRequest.gemma4SqlBackend, decAdminSettingsUpdateRequest.gemma4SqlBackend)
        assertEquals(fullAdminSettingsUpdateRequest.gemma4SqlModelName, decAdminSettingsUpdateRequest.gemma4SqlModelName)
        assertEquals(fullAdminSettingsUpdateRequest.gemma4SqlApiBase, decAdminSettingsUpdateRequest.gemma4SqlApiBase)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(AdminSettingsUpdateRequest.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for AlertRuleCreateAndAlertRuleResponse. */
    @Test
    fun testAlertRuleCreateAndAlertRuleResponse() {
        val minAlertRuleCreate = AlertRuleCreate(unitCategory = "v1", thresholdPercentage = 42.5)
        val fullAlertRuleCreate = AlertRuleCreate(unitCategory = "v1", thresholdPercentage = 42.5, severity = AlertSeverity.CRITICAL, isActive = false)
        val encMinAlertRuleCreate = ApiClient.JSON_DEFAULT.encodeToString(AlertRuleCreate.serializer(), minAlertRuleCreate)
        val encDefAlertRuleCreate = jsonEncodeDefaults.encodeToString(AlertRuleCreate.serializer(), minAlertRuleCreate)
        val encFullAlertRuleCreate = ApiClient.JSON_DEFAULT.encodeToString(AlertRuleCreate.serializer(), fullAlertRuleCreate)
        assertEquals(minAlertRuleCreate, ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleCreate.serializer(), encMinAlertRuleCreate))
        assertTrue(encDefAlertRuleCreate.startsWith("{"))
        val decAlertRuleCreate = ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleCreate.serializer(), encFullAlertRuleCreate)
        assertEquals(fullAlertRuleCreate.unitCategory, decAlertRuleCreate.unitCategory)
        assertEquals(fullAlertRuleCreate.thresholdPercentage, decAlertRuleCreate.thresholdPercentage)
        assertEquals(fullAlertRuleCreate.severity, decAlertRuleCreate.severity)
        assertEquals(fullAlertRuleCreate.isActive, decAlertRuleCreate.isActive)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleCreate.serializer(), "{}") }.isFailure)
        val minAlertRuleResponse = AlertRuleResponse(unitCategory = "v1", thresholdPercentage = 42.5, id = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullAlertRuleResponse = AlertRuleResponse(unitCategory = "v1", thresholdPercentage = 42.5, id = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"), severity = AlertSeverity.CRITICAL, isActive = false)
        val encMinAlertRuleResponse = ApiClient.JSON_DEFAULT.encodeToString(AlertRuleResponse.serializer(), minAlertRuleResponse)
        val encDefAlertRuleResponse = jsonEncodeDefaults.encodeToString(AlertRuleResponse.serializer(), minAlertRuleResponse)
        val encFullAlertRuleResponse = ApiClient.JSON_DEFAULT.encodeToString(AlertRuleResponse.serializer(), fullAlertRuleResponse)
        assertEquals(minAlertRuleResponse, ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleResponse.serializer(), encMinAlertRuleResponse))
        assertTrue(encDefAlertRuleResponse.startsWith("{"))
        val decAlertRuleResponse = ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleResponse.serializer(), encFullAlertRuleResponse)
        assertEquals(fullAlertRuleResponse.unitCategory, decAlertRuleResponse.unitCategory)
        assertEquals(fullAlertRuleResponse.thresholdPercentage, decAlertRuleResponse.thresholdPercentage)
        assertEquals(fullAlertRuleResponse.id, decAlertRuleResponse.id)
        assertEquals(fullAlertRuleResponse.createdAt, decAlertRuleResponse.createdAt)
        assertEquals(fullAlertRuleResponse.severity, decAlertRuleResponse.severity)
        assertEquals(fullAlertRuleResponse.isActive, decAlertRuleResponse.isActive)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for AlertRuleUpdateAndBedCapacityAlert. */
    @Test
    fun testAlertRuleUpdateAndBedCapacityAlert() {
        val minAlertRuleUpdate = AlertRuleUpdate()
        val fullAlertRuleUpdate = AlertRuleUpdate(unitCategory = "v1", thresholdPercentage = 42.5, severity = AlertSeverity.CRITICAL, isActive = true)
        val encMinAlertRuleUpdate = ApiClient.JSON_DEFAULT.encodeToString(AlertRuleUpdate.serializer(), minAlertRuleUpdate)
        val encDefAlertRuleUpdate = jsonEncodeDefaults.encodeToString(AlertRuleUpdate.serializer(), minAlertRuleUpdate)
        val encFullAlertRuleUpdate = ApiClient.JSON_DEFAULT.encodeToString(AlertRuleUpdate.serializer(), fullAlertRuleUpdate)
        assertEquals(minAlertRuleUpdate, ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleUpdate.serializer(), encMinAlertRuleUpdate))
        assertTrue(encDefAlertRuleUpdate.startsWith("{"))
        val decAlertRuleUpdate = ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleUpdate.serializer(), encFullAlertRuleUpdate)
        assertEquals(fullAlertRuleUpdate.unitCategory, decAlertRuleUpdate.unitCategory)
        assertEquals(fullAlertRuleUpdate.thresholdPercentage, decAlertRuleUpdate.thresholdPercentage)
        assertEquals(fullAlertRuleUpdate.severity, decAlertRuleUpdate.severity)
        assertEquals(fullAlertRuleUpdate.isActive, decAlertRuleUpdate.isActive)
        val minBedCapacityAlert = BedCapacityAlert(unitCategory = "v1", currentCensus = 42, maxCapacity = 42, occupancyPercentage = 42.5, thresholdPercentage = 42.5, severity = BedCapacityAlert.Severity.CRITICAL, message = "v1", timestamp = Instant.parse("2026-11-14T12:00:00Z"))
        val fullBedCapacityAlert = BedCapacityAlert(unitCategory = "v1", currentCensus = 42, maxCapacity = 42, occupancyPercentage = 42.5, thresholdPercentage = 42.5, severity = BedCapacityAlert.Severity.CRITICAL, message = "v1", timestamp = Instant.parse("2026-11-14T12:00:00Z"))
        val encMinBedCapacityAlert = ApiClient.JSON_DEFAULT.encodeToString(BedCapacityAlert.serializer(), minBedCapacityAlert)
        val encDefBedCapacityAlert = jsonEncodeDefaults.encodeToString(BedCapacityAlert.serializer(), minBedCapacityAlert)
        val encFullBedCapacityAlert = ApiClient.JSON_DEFAULT.encodeToString(BedCapacityAlert.serializer(), fullBedCapacityAlert)
        assertEquals(minBedCapacityAlert, ApiClient.JSON_DEFAULT.decodeFromString(BedCapacityAlert.serializer(), encMinBedCapacityAlert))
        assertTrue(encDefBedCapacityAlert.startsWith("{"))
        val decBedCapacityAlert = ApiClient.JSON_DEFAULT.decodeFromString(BedCapacityAlert.serializer(), encFullBedCapacityAlert)
        assertEquals(fullBedCapacityAlert.unitCategory, decBedCapacityAlert.unitCategory)
        assertEquals(fullBedCapacityAlert.currentCensus, decBedCapacityAlert.currentCensus)
        assertEquals(fullBedCapacityAlert.maxCapacity, decBedCapacityAlert.maxCapacity)
        assertEquals(fullBedCapacityAlert.occupancyPercentage, decBedCapacityAlert.occupancyPercentage)
        assertEquals(fullBedCapacityAlert.thresholdPercentage, decBedCapacityAlert.thresholdPercentage)
        assertEquals(fullBedCapacityAlert.severity, decBedCapacityAlert.severity)
        assertEquals(fullBedCapacityAlert.message, decBedCapacityAlert.message)
        assertEquals(fullBedCapacityAlert.timestamp, decBedCapacityAlert.timestamp)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(BedCapacityAlert.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for BenchmarkScenarioSchemaAndColumnInfo. */
    @Test
    fun testBenchmarkScenarioSchemaAndColumnInfo() {
        val minBenchmarkScenarioSchema = BenchmarkScenarioSchema()
        val fullBenchmarkScenarioSchema = BenchmarkScenarioSchema(id = "v1", theme = "v1", question = "v1", goldSql = "v1", complexity = "v1", prompt = "v1", scenario = "v1", demandData = listOf(mapOf("k" to JsonPrimitive("scalar"))), baseCapacity = mapOf("k" to 42.5), expectedMetrics = mapOf("k" to 42.5))
        val encMinBenchmarkScenarioSchema = ApiClient.JSON_DEFAULT.encodeToString(BenchmarkScenarioSchema.serializer(), minBenchmarkScenarioSchema)
        val encDefBenchmarkScenarioSchema = jsonEncodeDefaults.encodeToString(BenchmarkScenarioSchema.serializer(), minBenchmarkScenarioSchema)
        val encFullBenchmarkScenarioSchema = ApiClient.JSON_DEFAULT.encodeToString(BenchmarkScenarioSchema.serializer(), fullBenchmarkScenarioSchema)
        assertEquals(minBenchmarkScenarioSchema, ApiClient.JSON_DEFAULT.decodeFromString(BenchmarkScenarioSchema.serializer(), encMinBenchmarkScenarioSchema))
        assertTrue(encDefBenchmarkScenarioSchema.startsWith("{"))
        val decBenchmarkScenarioSchema = ApiClient.JSON_DEFAULT.decodeFromString(BenchmarkScenarioSchema.serializer(), encFullBenchmarkScenarioSchema)
        assertEquals(fullBenchmarkScenarioSchema.id, decBenchmarkScenarioSchema.id)
        assertEquals(fullBenchmarkScenarioSchema.theme, decBenchmarkScenarioSchema.theme)
        assertEquals(fullBenchmarkScenarioSchema.question, decBenchmarkScenarioSchema.question)
        assertEquals(fullBenchmarkScenarioSchema.goldSql, decBenchmarkScenarioSchema.goldSql)
        assertEquals(fullBenchmarkScenarioSchema.complexity, decBenchmarkScenarioSchema.complexity)
        assertEquals(fullBenchmarkScenarioSchema.prompt, decBenchmarkScenarioSchema.prompt)
        assertEquals(fullBenchmarkScenarioSchema.scenario, decBenchmarkScenarioSchema.scenario)
        assertEquals(fullBenchmarkScenarioSchema.demandData, decBenchmarkScenarioSchema.demandData)
        assertEquals(fullBenchmarkScenarioSchema.baseCapacity, decBenchmarkScenarioSchema.baseCapacity)
        assertEquals(fullBenchmarkScenarioSchema.expectedMetrics, decBenchmarkScenarioSchema.expectedMetrics)
        val minColumnInfo = ColumnInfo(name = "v1", type = "v1")
        val fullColumnInfo = ColumnInfo(name = "v1", type = "v1")
        val encMinColumnInfo = ApiClient.JSON_DEFAULT.encodeToString(ColumnInfo.serializer(), minColumnInfo)
        val encDefColumnInfo = jsonEncodeDefaults.encodeToString(ColumnInfo.serializer(), minColumnInfo)
        val encFullColumnInfo = ApiClient.JSON_DEFAULT.encodeToString(ColumnInfo.serializer(), fullColumnInfo)
        assertEquals(minColumnInfo, ApiClient.JSON_DEFAULT.decodeFromString(ColumnInfo.serializer(), encMinColumnInfo))
        assertTrue(encDefColumnInfo.startsWith("{"))
        val decColumnInfo = ApiClient.JSON_DEFAULT.decodeFromString(ColumnInfo.serializer(), encFullColumnInfo)
        assertEquals(fullColumnInfo.name, decColumnInfo.name)
        assertEquals(fullColumnInfo.type, decColumnInfo.type)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ColumnInfo.serializer(), "{}") }.isFailure)
    }
}

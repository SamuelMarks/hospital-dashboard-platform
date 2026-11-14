/**
 * Unit tests verifying kotlinx.serialization round-trips, default values, and getters
 * for OpenAPI model batch 9.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.ColumnInfo
import io.healthplatform.pulsequery.api.models.DataHealthSchema
import io.healthplatform.pulsequery.api.models.DiagnosticWarningSchema
import io.healthplatform.pulsequery.api.models.DuckDbHealthSchema
import io.healthplatform.pulsequery.api.models.LlmHealthSchema
import io.healthplatform.pulsequery.api.models.PostgresHealthSchema
import io.healthplatform.pulsequery.api.models.SystemDiagnosticsResponse
import io.healthplatform.pulsequery.api.models.SystemHealthResponse
import io.healthplatform.pulsequery.api.models.TableInfo
import io.healthplatform.pulsequery.api.models.TemplateCreate
import io.healthplatform.pulsequery.api.models.TemplateHealthSchema
import io.healthplatform.pulsequery.api.models.TemplateResponse
import io.healthplatform.pulsequery.api.models.TemplateUpdate
import io.healthplatform.pulsequery.api.models.TextConfig
import io.healthplatform.pulsequery.api.models.TroubleshootingStep
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Serialization and property verification suite for OpenAPI model batch 9.
 */
class ApiModelsCoveragePart9Test {
    /** JSON format encoding explicit defaults for `shouldEncodeElementDefault` branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies JSON round-trips, defaults, and missing-field guards for SystemDiagnosticsResponseAndSystemHealthResponse. */
    @Test
    fun testSystemDiagnosticsResponseAndSystemHealthResponse() {
        val minSystemDiagnosticsResponse = SystemDiagnosticsResponse(health = SystemHealthResponse(overallStatus = "v1", timestamp = "v1", postgres = PostgresHealthSchema(status = "v1"), duckdb = DuckDbHealthSchema(status = "v1"), data = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true), templates = TemplateHealthSchema(templatesLoaded = 42, hasTemplates = true, missingFile = true), llm = LlmHealthSchema(providersCount = 42, mockMode = true)), environmentChecks = mapOf("k" to JsonPrimitive("scalar")))
        val fullSystemDiagnosticsResponse = SystemDiagnosticsResponse(health = SystemHealthResponse(overallStatus = "v1", timestamp = "v1", postgres = PostgresHealthSchema(status = "v1"), duckdb = DuckDbHealthSchema(status = "v1"), data = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true), templates = TemplateHealthSchema(templatesLoaded = 42, hasTemplates = true, missingFile = true), llm = LlmHealthSchema(providersCount = 42, mockMode = true)), environmentChecks = mapOf("k" to JsonPrimitive("scalar")), troubleshootingGuides = listOf(TroubleshootingStep(title = "v1", description = "v1")))
        val encMinSystemDiagnosticsResponse = ApiClient.JSON_DEFAULT.encodeToString(SystemDiagnosticsResponse.serializer(), minSystemDiagnosticsResponse)
        val encDefSystemDiagnosticsResponse = jsonEncodeDefaults.encodeToString(SystemDiagnosticsResponse.serializer(), minSystemDiagnosticsResponse)
        val encFullSystemDiagnosticsResponse = ApiClient.JSON_DEFAULT.encodeToString(SystemDiagnosticsResponse.serializer(), fullSystemDiagnosticsResponse)
        assertEquals(minSystemDiagnosticsResponse, ApiClient.JSON_DEFAULT.decodeFromString(SystemDiagnosticsResponse.serializer(), encMinSystemDiagnosticsResponse))
        assertTrue(encDefSystemDiagnosticsResponse.startsWith("{"))
        val decSystemDiagnosticsResponse = ApiClient.JSON_DEFAULT.decodeFromString(SystemDiagnosticsResponse.serializer(), encFullSystemDiagnosticsResponse)
        assertEquals(fullSystemDiagnosticsResponse.health, decSystemDiagnosticsResponse.health)
        assertEquals(fullSystemDiagnosticsResponse.environmentChecks, decSystemDiagnosticsResponse.environmentChecks)
        assertEquals(fullSystemDiagnosticsResponse.troubleshootingGuides, decSystemDiagnosticsResponse.troubleshootingGuides)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SystemDiagnosticsResponse.serializer(), "{}") }.isFailure)
        val minSystemHealthResponse = SystemHealthResponse(overallStatus = "v1", timestamp = "v1", postgres = PostgresHealthSchema(status = "v1"), duckdb = DuckDbHealthSchema(status = "v1"), data = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true), templates = TemplateHealthSchema(templatesLoaded = 42, hasTemplates = true, missingFile = true), llm = LlmHealthSchema(providersCount = 42, mockMode = true))
        val fullSystemHealthResponse = SystemHealthResponse(overallStatus = "v1", timestamp = "v1", postgres = PostgresHealthSchema(status = "v1"), duckdb = DuckDbHealthSchema(status = "v1"), data = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true), templates = TemplateHealthSchema(templatesLoaded = 42, hasTemplates = true, missingFile = true), llm = LlmHealthSchema(providersCount = 42, mockMode = true), warnings = listOf(DiagnosticWarningSchema(code = "v1", message = "v1", severity = "v1", remediation = "v1", timestamp = "v1")))
        val encMinSystemHealthResponse = ApiClient.JSON_DEFAULT.encodeToString(SystemHealthResponse.serializer(), minSystemHealthResponse)
        val encDefSystemHealthResponse = jsonEncodeDefaults.encodeToString(SystemHealthResponse.serializer(), minSystemHealthResponse)
        val encFullSystemHealthResponse = ApiClient.JSON_DEFAULT.encodeToString(SystemHealthResponse.serializer(), fullSystemHealthResponse)
        assertEquals(minSystemHealthResponse, ApiClient.JSON_DEFAULT.decodeFromString(SystemHealthResponse.serializer(), encMinSystemHealthResponse))
        assertTrue(encDefSystemHealthResponse.startsWith("{"))
        val decSystemHealthResponse = ApiClient.JSON_DEFAULT.decodeFromString(SystemHealthResponse.serializer(), encFullSystemHealthResponse)
        assertEquals(fullSystemHealthResponse.overallStatus, decSystemHealthResponse.overallStatus)
        assertEquals(fullSystemHealthResponse.timestamp, decSystemHealthResponse.timestamp)
        assertEquals(fullSystemHealthResponse.postgres, decSystemHealthResponse.postgres)
        assertEquals(fullSystemHealthResponse.duckdb, decSystemHealthResponse.duckdb)
        assertEquals(fullSystemHealthResponse.data, decSystemHealthResponse.data)
        assertEquals(fullSystemHealthResponse.templates, decSystemHealthResponse.templates)
        assertEquals(fullSystemHealthResponse.llm, decSystemHealthResponse.llm)
        assertEquals(fullSystemHealthResponse.warnings, decSystemHealthResponse.warnings)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SystemHealthResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for TableInfoAndTemplateCreate. */
    @Test
    fun testTableInfoAndTemplateCreate() {
        val minTableInfo = TableInfo(tableName = "v1", columns = listOf(ColumnInfo(name = "v1", type = "v1")))
        val fullTableInfo = TableInfo(tableName = "v1", columns = listOf(ColumnInfo(name = "v1", type = "v1")))
        val encMinTableInfo = ApiClient.JSON_DEFAULT.encodeToString(TableInfo.serializer(), minTableInfo)
        val encDefTableInfo = jsonEncodeDefaults.encodeToString(TableInfo.serializer(), minTableInfo)
        val encFullTableInfo = ApiClient.JSON_DEFAULT.encodeToString(TableInfo.serializer(), fullTableInfo)
        assertEquals(minTableInfo, ApiClient.JSON_DEFAULT.decodeFromString(TableInfo.serializer(), encMinTableInfo))
        assertTrue(encDefTableInfo.startsWith("{"))
        val decTableInfo = ApiClient.JSON_DEFAULT.decodeFromString(TableInfo.serializer(), encFullTableInfo)
        assertEquals(fullTableInfo.tableName, decTableInfo.tableName)
        assertEquals(fullTableInfo.columns, decTableInfo.columns)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TableInfo.serializer(), "{}") }.isFailure)
        val minTemplateCreate = TemplateCreate(title = "v1", sqlTemplate = "v1", category = "v1")
        val fullTemplateCreate = TemplateCreate(title = "v1", sqlTemplate = "v1", category = "v1", description = "v1", parametersSchema = buildJsonObject { put("k", "v") })
        val encMinTemplateCreate = ApiClient.JSON_DEFAULT.encodeToString(TemplateCreate.serializer(), minTemplateCreate)
        val encDefTemplateCreate = jsonEncodeDefaults.encodeToString(TemplateCreate.serializer(), minTemplateCreate)
        val encFullTemplateCreate = ApiClient.JSON_DEFAULT.encodeToString(TemplateCreate.serializer(), fullTemplateCreate)
        assertEquals(minTemplateCreate, ApiClient.JSON_DEFAULT.decodeFromString(TemplateCreate.serializer(), encMinTemplateCreate))
        assertTrue(encDefTemplateCreate.startsWith("{"))
        val decTemplateCreate = ApiClient.JSON_DEFAULT.decodeFromString(TemplateCreate.serializer(), encFullTemplateCreate)
        assertEquals(fullTemplateCreate.title, decTemplateCreate.title)
        assertEquals(fullTemplateCreate.sqlTemplate, decTemplateCreate.sqlTemplate)
        assertEquals(fullTemplateCreate.category, decTemplateCreate.category)
        assertEquals(fullTemplateCreate.description, decTemplateCreate.description)
        assertEquals(fullTemplateCreate.parametersSchema, decTemplateCreate.parametersSchema)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TemplateCreate.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for TemplateHealthSchemaAndTemplateResponse. */
    @Test
    fun testTemplateHealthSchemaAndTemplateResponse() {
        val minTemplateHealthSchema = TemplateHealthSchema(templatesLoaded = 42, hasTemplates = true, missingFile = true)
        val fullTemplateHealthSchema = TemplateHealthSchema(templatesLoaded = 42, hasTemplates = true, missingFile = true)
        val encMinTemplateHealthSchema = ApiClient.JSON_DEFAULT.encodeToString(TemplateHealthSchema.serializer(), minTemplateHealthSchema)
        val encDefTemplateHealthSchema = jsonEncodeDefaults.encodeToString(TemplateHealthSchema.serializer(), minTemplateHealthSchema)
        val encFullTemplateHealthSchema = ApiClient.JSON_DEFAULT.encodeToString(TemplateHealthSchema.serializer(), fullTemplateHealthSchema)
        assertEquals(minTemplateHealthSchema, ApiClient.JSON_DEFAULT.decodeFromString(TemplateHealthSchema.serializer(), encMinTemplateHealthSchema))
        assertTrue(encDefTemplateHealthSchema.startsWith("{"))
        val decTemplateHealthSchema = ApiClient.JSON_DEFAULT.decodeFromString(TemplateHealthSchema.serializer(), encFullTemplateHealthSchema)
        assertEquals(fullTemplateHealthSchema.templatesLoaded, decTemplateHealthSchema.templatesLoaded)
        assertEquals(fullTemplateHealthSchema.hasTemplates, decTemplateHealthSchema.hasTemplates)
        assertEquals(fullTemplateHealthSchema.missingFile, decTemplateHealthSchema.missingFile)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TemplateHealthSchema.serializer(), "{}") }.isFailure)
        val minTemplateResponse = TemplateResponse(title = "v1", sqlTemplate = "v1", category = "v1", id = "v1")
        val fullTemplateResponse = TemplateResponse(title = "v1", sqlTemplate = "v1", category = "v1", id = "v1", description = "v1", parametersSchema = buildJsonObject { put("k", "v") })
        val encMinTemplateResponse = ApiClient.JSON_DEFAULT.encodeToString(TemplateResponse.serializer(), minTemplateResponse)
        val encDefTemplateResponse = jsonEncodeDefaults.encodeToString(TemplateResponse.serializer(), minTemplateResponse)
        val encFullTemplateResponse = ApiClient.JSON_DEFAULT.encodeToString(TemplateResponse.serializer(), fullTemplateResponse)
        assertEquals(minTemplateResponse, ApiClient.JSON_DEFAULT.decodeFromString(TemplateResponse.serializer(), encMinTemplateResponse))
        assertTrue(encDefTemplateResponse.startsWith("{"))
        val decTemplateResponse = ApiClient.JSON_DEFAULT.decodeFromString(TemplateResponse.serializer(), encFullTemplateResponse)
        assertEquals(fullTemplateResponse.title, decTemplateResponse.title)
        assertEquals(fullTemplateResponse.sqlTemplate, decTemplateResponse.sqlTemplate)
        assertEquals(fullTemplateResponse.category, decTemplateResponse.category)
        assertEquals(fullTemplateResponse.id, decTemplateResponse.id)
        assertEquals(fullTemplateResponse.description, decTemplateResponse.description)
        assertEquals(fullTemplateResponse.parametersSchema, decTemplateResponse.parametersSchema)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TemplateResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for TemplateUpdateAndTextConfig. */
    @Test
    fun testTemplateUpdateAndTextConfig() {
        val minTemplateUpdate = TemplateUpdate()
        val fullTemplateUpdate = TemplateUpdate(title = "v1", description = "v1", sqlTemplate = "v1", category = "v1", parametersSchema = buildJsonObject { put("k", "v") })
        val encMinTemplateUpdate = ApiClient.JSON_DEFAULT.encodeToString(TemplateUpdate.serializer(), minTemplateUpdate)
        val encDefTemplateUpdate = jsonEncodeDefaults.encodeToString(TemplateUpdate.serializer(), minTemplateUpdate)
        val encFullTemplateUpdate = ApiClient.JSON_DEFAULT.encodeToString(TemplateUpdate.serializer(), fullTemplateUpdate)
        assertEquals(minTemplateUpdate, ApiClient.JSON_DEFAULT.decodeFromString(TemplateUpdate.serializer(), encMinTemplateUpdate))
        assertTrue(encDefTemplateUpdate.startsWith("{"))
        val decTemplateUpdate = ApiClient.JSON_DEFAULT.decodeFromString(TemplateUpdate.serializer(), encFullTemplateUpdate)
        assertEquals(fullTemplateUpdate.title, decTemplateUpdate.title)
        assertEquals(fullTemplateUpdate.description, decTemplateUpdate.description)
        assertEquals(fullTemplateUpdate.sqlTemplate, decTemplateUpdate.sqlTemplate)
        assertEquals(fullTemplateUpdate.category, decTemplateUpdate.category)
        assertEquals(fullTemplateUpdate.parametersSchema, decTemplateUpdate.parametersSchema)
        val minTextConfig = TextConfig(content = "v1")
        val fullTextConfig = TextConfig(content = "v1", x = 42, y = 42, w = 42, h = 42, subtitle = "v1", description = "v1")
        val encMinTextConfig = ApiClient.JSON_DEFAULT.encodeToString(TextConfig.serializer(), minTextConfig)
        val encDefTextConfig = jsonEncodeDefaults.encodeToString(TextConfig.serializer(), minTextConfig)
        val encFullTextConfig = ApiClient.JSON_DEFAULT.encodeToString(TextConfig.serializer(), fullTextConfig)
        assertEquals(minTextConfig, ApiClient.JSON_DEFAULT.decodeFromString(TextConfig.serializer(), encMinTextConfig))
        assertTrue(encDefTextConfig.startsWith("{"))
        val decTextConfig = ApiClient.JSON_DEFAULT.decodeFromString(TextConfig.serializer(), encFullTextConfig)
        assertEquals(fullTextConfig.content, decTextConfig.content)
        assertEquals(fullTextConfig.x, decTextConfig.x)
        assertEquals(fullTextConfig.y, decTextConfig.y)
        assertEquals(fullTextConfig.w, decTextConfig.w)
        assertEquals(fullTextConfig.h, decTextConfig.h)
        assertEquals(fullTextConfig.subtitle, decTextConfig.subtitle)
        assertEquals(fullTextConfig.description, decTextConfig.description)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TextConfig.serializer(), "{}") }.isFailure)
    }
}

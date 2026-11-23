/**
 * Domain-grouped OpenAPI JSON contract tests for system health diagnostics, schema metadata, templates, and validation errors.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.ColumnInfo
import io.healthplatform.pulsequery.api.models.DataHealthSchema
import io.healthplatform.pulsequery.api.models.DatabaseSummarySchema
import io.healthplatform.pulsequery.api.models.DiagnosticWarningSchema
import io.healthplatform.pulsequery.api.models.DuckDbHealthSchema
import io.healthplatform.pulsequery.api.models.EnvironmentChecksSchema
import io.healthplatform.pulsequery.api.models.ExperimentJobResponse
import io.healthplatform.pulsequery.api.models.ExperimentResponse
import io.healthplatform.pulsequery.api.models.HTTPValidationError
import io.healthplatform.pulsequery.api.models.JsonSchemaDefinitionInput
import io.healthplatform.pulsequery.api.models.JsonSchemaDefinitionOutput
import io.healthplatform.pulsequery.api.models.JsonSchemaProperty
import io.healthplatform.pulsequery.api.models.LlmConnectionStatus
import io.healthplatform.pulsequery.api.models.LlmHealthSchema
import io.healthplatform.pulsequery.api.models.LlmHealthSummaryResponse
import io.healthplatform.pulsequery.api.models.LlmProviderHealthResponse
import io.healthplatform.pulsequery.api.models.ModelBenchmarkSummaryItem
import io.healthplatform.pulsequery.api.models.ModelCandidateResponse
import io.healthplatform.pulsequery.api.models.PasswordResetResponse
import io.healthplatform.pulsequery.api.models.PostgresHealthSchema
import io.healthplatform.pulsequery.api.models.ProcessorType
import io.healthplatform.pulsequery.api.models.PropensityLosImpactSchema
import io.healthplatform.pulsequery.api.models.ReingestResponse
import io.healthplatform.pulsequery.api.models.SystemDiagnosticsResponse
import io.healthplatform.pulsequery.api.models.SystemHealthResponse
import io.healthplatform.pulsequery.api.models.TableInfo
import io.healthplatform.pulsequery.api.models.TemplateCreate
import io.healthplatform.pulsequery.api.models.TemplateHealthSchema
import io.healthplatform.pulsequery.api.models.TemplateInstantiateRequest
import io.healthplatform.pulsequery.api.models.TemplateInstantiateResponse
import io.healthplatform.pulsequery.api.models.TemplateResponse
import io.healthplatform.pulsequery.api.models.TemplateUpdate
import io.healthplatform.pulsequery.api.models.TpuOperationalCostEstimate
import io.healthplatform.pulsequery.api.models.TroubleshootingStep
import io.healthplatform.pulsequery.api.models.ValidationError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject

/**
 * Verifies `@SerialName` wire keys, distinct minimal vs full payloads, and serialization round-trips for system health diagnostics, schema metadata, templates, and validation errors.
 */
class ApiSystemAndTemplateModelsContractTest {
    /** JSON instance configured with `encodeDefaults = true` to exercise default-encoding branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [DataHealthSchema]. */
    @Test
    fun testDataHealthSchemaContract() {
        val minVal = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true)
        val fullVal = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true, status = "alt-str", tableCount = 42, tables = listOf("alt-str"), missingFiles = listOf("alt-str"), rowCounts = mapOf("k1" to 42))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(DataHealthSchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(DataHealthSchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(DataHealthSchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(DataHealthSchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("has_default_data" in defObj)
        assertTrue("fallback_generated" in defObj)
        assertTrue("has_default_data" in fullObj)
        assertTrue("fallback_generated" in fullObj)
        assertTrue("status" in fullObj)
        assertTrue("table_count" in fullObj)
        assertTrue("tables" in fullObj)
        assertTrue("missing_files" in fullObj)
        assertTrue("row_counts" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(DataHealthSchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(DataHealthSchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.hasDefaultData, decFull.hasDefaultData)
        assertEquals(fullVal.fallbackGenerated, decFull.fallbackGenerated)
        assertEquals(fullVal.status, decFull.status)
        assertEquals(fullVal.tableCount, decFull.tableCount)
        assertEquals(fullVal.tables, decFull.tables)
        assertEquals(fullVal.missingFiles, decFull.missingFiles)
        assertEquals(fullVal.rowCounts, decFull.rowCounts)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DataHealthSchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [DatabaseSummarySchema]. */
    @Test
    fun testDatabaseSummarySchemaContract() {
        val minVal = DatabaseSummarySchema()
        val fullVal = DatabaseSummarySchema(postgres = false, duckdb = false)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(DatabaseSummarySchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(DatabaseSummarySchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(DatabaseSummarySchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(DatabaseSummarySchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("postgres" in fullObj)
        assertTrue("duckdb" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(DatabaseSummarySchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(DatabaseSummarySchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.postgres, decFull.postgres)
        assertEquals(fullVal.duckdb, decFull.duckdb)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(DatabaseSummarySchema.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [DiagnosticWarningSchema]. */
    @Test
    fun testDiagnosticWarningSchemaContract() {
        val minVal = DiagnosticWarningSchema(code = "req-str", message = "req-str", severity = "req-str", remediation = "req-str", timestamp = "req-str")
        val fullVal = DiagnosticWarningSchema(code = "req-str", message = "req-str", severity = "req-str", remediation = "req-str", timestamp = "req-str")
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(DiagnosticWarningSchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(DiagnosticWarningSchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(DiagnosticWarningSchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(DiagnosticWarningSchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("code" in defObj)
        assertTrue("message" in defObj)
        assertTrue("severity" in defObj)
        assertTrue("remediation" in defObj)
        assertTrue("timestamp" in defObj)
        assertTrue("code" in fullObj)
        assertTrue("message" in fullObj)
        assertTrue("severity" in fullObj)
        assertTrue("remediation" in fullObj)
        assertTrue("timestamp" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(DiagnosticWarningSchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(DiagnosticWarningSchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.code, decFull.code)
        assertEquals(fullVal.message, decFull.message)
        assertEquals(fullVal.severity, decFull.severity)
        assertEquals(fullVal.remediation, decFull.remediation)
        assertEquals(fullVal.timestamp, decFull.timestamp)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DiagnosticWarningSchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [DuckDbHealthSchema]. */
    @Test
    fun testDuckDbHealthSchemaContract() {
        val minVal = DuckDbHealthSchema(status = "req-str")
        val fullVal = DuckDbHealthSchema(status = "req-str", path = "alt-str", tables = mapOf("k1" to 42), totalTables = 42, error = "alt-str", jaebDuckdbPath = "alt-str", jaebAttached = true)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(DuckDbHealthSchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(DuckDbHealthSchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(DuckDbHealthSchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(DuckDbHealthSchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("status" in defObj)
        assertTrue("status" in fullObj)
        assertTrue("path" in fullObj)
        assertTrue("tables" in fullObj)
        assertTrue("total_tables" in fullObj)
        assertTrue("error" in fullObj)
        assertTrue("jaeb_duckdb_path" in fullObj)
        assertTrue("jaeb_attached" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(DuckDbHealthSchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(DuckDbHealthSchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.status, decFull.status)
        assertEquals(fullVal.path, decFull.path)
        assertEquals(fullVal.tables, decFull.tables)
        assertEquals(fullVal.totalTables, decFull.totalTables)
        assertEquals(fullVal.error, decFull.error)
        assertEquals(fullVal.jaebDuckdbPath, decFull.jaebDuckdbPath)
        assertEquals(fullVal.jaebAttached, decFull.jaebAttached)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DuckDbHealthSchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [EnvironmentChecksSchema]. */
    @Test
    fun testEnvironmentChecksSchemaContract() {
        val minVal = EnvironmentChecksSchema()
        val fullVal = EnvironmentChecksSchema(postgresServer = "alt-str", postgresPort = 42, postgresDatabase = "alt-str", postgresUser = "alt-str", duckdbPath = "alt-str", jaebDuckdbPath = "alt-str", jaebAttached = true, dataDirectory = "alt-str", dataDirectoryExists = true, detectedCsvFiles = listOf("alt-str"), secretKeyIsDefault = true, configuredLlmProviders = listOf("alt-str"))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(EnvironmentChecksSchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(EnvironmentChecksSchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(EnvironmentChecksSchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(EnvironmentChecksSchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("postgres_server" in fullObj)
        assertTrue("postgres_port" in fullObj)
        assertTrue("postgres_database" in fullObj)
        assertTrue("postgres_user" in fullObj)
        assertTrue("duckdb_path" in fullObj)
        assertTrue("jaeb_duckdb_path" in fullObj)
        assertTrue("jaeb_attached" in fullObj)
        assertTrue("data_directory" in fullObj)
        assertTrue("data_directory_exists" in fullObj)
        assertTrue("detected_csv_files" in fullObj)
        assertTrue("secret_key_is_default" in fullObj)
        assertTrue("configured_llm_providers" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(EnvironmentChecksSchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(EnvironmentChecksSchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.postgresServer, decFull.postgresServer)
        assertEquals(fullVal.postgresPort, decFull.postgresPort)
        assertEquals(fullVal.postgresDatabase, decFull.postgresDatabase)
        assertEquals(fullVal.postgresUser, decFull.postgresUser)
        assertEquals(fullVal.duckdbPath, decFull.duckdbPath)
        assertEquals(fullVal.jaebDuckdbPath, decFull.jaebDuckdbPath)
        assertEquals(fullVal.jaebAttached, decFull.jaebAttached)
        assertEquals(fullVal.dataDirectory, decFull.dataDirectory)
        assertEquals(fullVal.dataDirectoryExists, decFull.dataDirectoryExists)
        assertEquals(fullVal.detectedCsvFiles, decFull.detectedCsvFiles)
        assertEquals(fullVal.secretKeyIsDefault, decFull.secretKeyIsDefault)
        assertEquals(fullVal.configuredLlmProviders, decFull.configuredLlmProviders)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(EnvironmentChecksSchema.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ExperimentJobResponse]. */
    @Test
    fun testExperimentJobResponseContract() {
        val minVal = ExperimentJobResponse(jobId = "req-str")
        val fullVal = ExperimentJobResponse(jobId = "req-str", status = ExperimentJobResponse.Status.complete, experiment = ExperimentResponse(promptText = "req-str", id = "req-str", userId = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z")), error = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ExperimentJobResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ExperimentJobResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ExperimentJobResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ExperimentJobResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("job_id" in defObj)
        assertTrue("job_id" in fullObj)
        assertTrue("status" in fullObj)
        assertTrue("experiment" in fullObj)
        assertTrue("error" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ExperimentJobResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ExperimentJobResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.jobId, decFull.jobId)
        assertEquals(fullVal.status, decFull.status)
        assertEquals(fullVal.experiment, decFull.experiment)
        assertEquals(fullVal.error, decFull.error)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ExperimentJobResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ExperimentResponse]. */
    @Test
    fun testExperimentResponseContract() {
        val minVal = ExperimentResponse(promptText = "req-str", id = "req-str", userId = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullVal = ExperimentResponse(promptText = "req-str", id = "req-str", userId = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"), promptStrategy = "alt-str", candidates = listOf(ModelCandidateResponse(modelTag = "req-str", generatedSql = "req-str", id = "req-str", experimentId = "req-str", isSelected = true)))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ExperimentResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ExperimentResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ExperimentResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ExperimentResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("prompt_text" in defObj)
        assertTrue("id" in defObj)
        assertTrue("user_id" in defObj)
        assertTrue("created_at" in defObj)
        assertTrue("prompt_text" in fullObj)
        assertTrue("id" in fullObj)
        assertTrue("user_id" in fullObj)
        assertTrue("created_at" in fullObj)
        assertTrue("prompt_strategy" in fullObj)
        assertTrue("candidates" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ExperimentResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ExperimentResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.promptText, decFull.promptText)
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.userId, decFull.userId)
        assertEquals(fullVal.createdAt, decFull.createdAt)
        assertEquals(fullVal.promptStrategy, decFull.promptStrategy)
        assertEquals(fullVal.candidates, decFull.candidates)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ExperimentResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [HTTPValidationError]. */
    @Test
    fun testHTTPValidationErrorContract() {
        val minVal = HTTPValidationError()
        val fullVal = HTTPValidationError(detail = listOf(ValidationError(loc = listOf(JsonPrimitive("cell-1")), msg = "req-str", type = "req-str")))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(HTTPValidationError.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(HTTPValidationError.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(HTTPValidationError.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(HTTPValidationError.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("detail" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(HTTPValidationError.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(HTTPValidationError.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.detail, decFull.detail)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(HTTPValidationError.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [JsonSchemaDefinitionInput]. */
    @Test
    fun testJsonSchemaDefinitionInputContract() {
        val minVal = JsonSchemaDefinitionInput()
        val fullVal = JsonSchemaDefinitionInput(type = "alt-str", properties = mapOf("k1" to JsonSchemaProperty()), required = listOf("alt-str"))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(JsonSchemaDefinitionInput.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(JsonSchemaDefinitionInput.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(JsonSchemaDefinitionInput.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(JsonSchemaDefinitionInput.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("type" in fullObj)
        assertTrue("properties" in fullObj)
        assertTrue("required" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(JsonSchemaDefinitionInput.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(JsonSchemaDefinitionInput.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.type, decFull.type)
        assertEquals(fullVal.properties, decFull.properties)
        assertEquals(fullVal.required, decFull.required)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(JsonSchemaDefinitionInput.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [JsonSchemaDefinitionOutput]. */
    @Test
    fun testJsonSchemaDefinitionOutputContract() {
        val minVal = JsonSchemaDefinitionOutput()
        val fullVal = JsonSchemaDefinitionOutput(type = "alt-str", properties = mapOf("k1" to JsonSchemaProperty()), required = listOf("alt-str"))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(JsonSchemaDefinitionOutput.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(JsonSchemaDefinitionOutput.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(JsonSchemaDefinitionOutput.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(JsonSchemaDefinitionOutput.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("type" in fullObj)
        assertTrue("properties" in fullObj)
        assertTrue("required" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(JsonSchemaDefinitionOutput.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(JsonSchemaDefinitionOutput.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.type, decFull.type)
        assertEquals(fullVal.properties, decFull.properties)
        assertEquals(fullVal.required, decFull.required)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(JsonSchemaDefinitionOutput.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [JsonSchemaProperty]. */
    @Test
    fun testJsonSchemaPropertyContract() {
        val minVal = JsonSchemaProperty()
        val fullVal = JsonSchemaProperty(type = "alt-str", title = "alt-str", description = "alt-str", default = JsonPrimitive("cell-alt"), `enum` = listOf(JsonPrimitive("cell-alt")), minimum = 42.5, maximum = 42.5)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(JsonSchemaProperty.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(JsonSchemaProperty.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(JsonSchemaProperty.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(JsonSchemaProperty.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("type" in fullObj)
        assertTrue("title" in fullObj)
        assertTrue("description" in fullObj)
        assertTrue("default" in fullObj)
        assertTrue("enum" in fullObj)
        assertTrue("minimum" in fullObj)
        assertTrue("maximum" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(JsonSchemaProperty.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(JsonSchemaProperty.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.type, decFull.type)
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.description, decFull.description)
        assertEquals(fullVal.default, decFull.default)
        assertEquals(fullVal.`enum`, decFull.`enum`)
        assertEquals(fullVal.minimum, decFull.minimum)
        assertEquals(fullVal.maximum, decFull.maximum)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(JsonSchemaProperty.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [LlmHealthSchema]. */
    @Test
    fun testLlmHealthSchemaContract() {
        val minVal = LlmHealthSchema(providersCount = 7, mockMode = true)
        val fullVal = LlmHealthSchema(providersCount = 7, mockMode = true, models = listOf("alt-str"), providerStatuses = listOf(LlmProviderHealthResponse(provider = "req-str", modelId = "req-str", displayName = "req-str")))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(LlmHealthSchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(LlmHealthSchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(LlmHealthSchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(LlmHealthSchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("providers_count" in defObj)
        assertTrue("mock_mode" in defObj)
        assertTrue("providers_count" in fullObj)
        assertTrue("mock_mode" in fullObj)
        assertTrue("models" in fullObj)
        assertTrue("provider_statuses" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(LlmHealthSchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(LlmHealthSchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.providersCount, decFull.providersCount)
        assertEquals(fullVal.mockMode, decFull.mockMode)
        assertEquals(fullVal.models, decFull.models)
        assertEquals(fullVal.providerStatuses, decFull.providerStatuses)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(LlmHealthSchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [LlmHealthSummaryResponse]. */
    @Test
    fun testLlmHealthSummaryResponseContract() {
        val minVal = LlmHealthSummaryResponse()
        val fullVal = LlmHealthSummaryResponse(overallStatus = LlmConnectionStatus.connected, activeCount = 42, healthyCount = 42, unhealthyCount = 42, mockMode = true, duckdbReadonlyReady = false, providers = listOf(LlmProviderHealthResponse(provider = "req-str", modelId = "req-str", displayName = "req-str")))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(LlmHealthSummaryResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(LlmHealthSummaryResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(LlmHealthSummaryResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(LlmHealthSummaryResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("overall_status" in fullObj)
        assertTrue("active_count" in fullObj)
        assertTrue("healthy_count" in fullObj)
        assertTrue("unhealthy_count" in fullObj)
        assertTrue("mock_mode" in fullObj)
        assertTrue("duckdb_readonly_ready" in fullObj)
        assertTrue("providers" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(LlmHealthSummaryResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(LlmHealthSummaryResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.overallStatus, decFull.overallStatus)
        assertEquals(fullVal.activeCount, decFull.activeCount)
        assertEquals(fullVal.healthyCount, decFull.healthyCount)
        assertEquals(fullVal.unhealthyCount, decFull.unhealthyCount)
        assertEquals(fullVal.mockMode, decFull.mockMode)
        assertEquals(fullVal.duckdbReadonlyReady, decFull.duckdbReadonlyReady)
        assertEquals(fullVal.providers, decFull.providers)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(LlmHealthSummaryResponse.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [LlmProviderHealthResponse]. */
    @Test
    fun testLlmProviderHealthResponseContract() {
        val minVal = LlmProviderHealthResponse(provider = "req-str", modelId = "req-str", displayName = "req-str")
        val fullVal = LlmProviderHealthResponse(provider = "req-str", modelId = "req-str", displayName = "req-str", processorType = ProcessorType.SQL, isLocal = true, status = LlmConnectionStatus.connected, latencyMs = 42.5, message = "alt-str", errorCode = "alt-str", remediation = "alt-str", checkedAt = Instant.parse("2026-11-20T15:30:00Z"))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(LlmProviderHealthResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(LlmProviderHealthResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(LlmProviderHealthResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(LlmProviderHealthResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("provider" in defObj)
        assertTrue("model_id" in defObj)
        assertTrue("display_name" in defObj)
        assertTrue("provider" in fullObj)
        assertTrue("model_id" in fullObj)
        assertTrue("display_name" in fullObj)
        assertTrue("processor_type" in fullObj)
        assertTrue("is_local" in fullObj)
        assertTrue("status" in fullObj)
        assertTrue("latency_ms" in fullObj)
        assertTrue("message" in fullObj)
        assertTrue("error_code" in fullObj)
        assertTrue("remediation" in fullObj)
        assertTrue("checked_at" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(LlmProviderHealthResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(LlmProviderHealthResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.provider, decFull.provider)
        assertEquals(fullVal.modelId, decFull.modelId)
        assertEquals(fullVal.displayName, decFull.displayName)
        assertEquals(fullVal.processorType, decFull.processorType)
        assertEquals(fullVal.isLocal, decFull.isLocal)
        assertEquals(fullVal.status, decFull.status)
        assertEquals(fullVal.latencyMs, decFull.latencyMs)
        assertEquals(fullVal.message, decFull.message)
        assertEquals(fullVal.errorCode, decFull.errorCode)
        assertEquals(fullVal.remediation, decFull.remediation)
        assertEquals(fullVal.checkedAt, decFull.checkedAt)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(LlmProviderHealthResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ModelBenchmarkSummaryItem]. */
    @Test
    fun testModelBenchmarkSummaryItemContract() {
        val minVal = ModelBenchmarkSummaryItem(modelId = "req-str", displayName = "req-str", family = "req-str", isFineTuned = true, supportsDifferentialPrivacy = true, supportsHotLoading = true, meanConstraintF1Score = 12.5, meanExpertAttainmentPct = 12.5, meanExplanationFaithfulnessScore = 12.5, meanCompositeScore = 12.5, meanLatencyMs = 12.5)
        val fullVal = ModelBenchmarkSummaryItem(modelId = "req-str", displayName = "req-str", family = "req-str", isFineTuned = true, supportsDifferentialPrivacy = true, supportsHotLoading = true, meanConstraintF1Score = 12.5, meanExpertAttainmentPct = 12.5, meanExplanationFaithfulnessScore = 12.5, meanCompositeScore = 12.5, meanLatencyMs = 12.5)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ModelBenchmarkSummaryItem.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ModelBenchmarkSummaryItem.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ModelBenchmarkSummaryItem.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ModelBenchmarkSummaryItem.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("model_id" in defObj)
        assertTrue("display_name" in defObj)
        assertTrue("family" in defObj)
        assertTrue("is_fine_tuned" in defObj)
        assertTrue("supports_differential_privacy" in defObj)
        assertTrue("supports_hot_loading" in defObj)
        assertTrue("mean_constraint_f1_score" in defObj)
        assertTrue("mean_expert_attainment_pct" in defObj)
        assertTrue("mean_explanation_faithfulness_score" in defObj)
        assertTrue("mean_composite_score" in defObj)
        assertTrue("mean_latency_ms" in defObj)
        assertTrue("model_id" in fullObj)
        assertTrue("display_name" in fullObj)
        assertTrue("family" in fullObj)
        assertTrue("is_fine_tuned" in fullObj)
        assertTrue("supports_differential_privacy" in fullObj)
        assertTrue("supports_hot_loading" in fullObj)
        assertTrue("mean_constraint_f1_score" in fullObj)
        assertTrue("mean_expert_attainment_pct" in fullObj)
        assertTrue("mean_explanation_faithfulness_score" in fullObj)
        assertTrue("mean_composite_score" in fullObj)
        assertTrue("mean_latency_ms" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ModelBenchmarkSummaryItem.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ModelBenchmarkSummaryItem.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.modelId, decFull.modelId)
        assertEquals(fullVal.displayName, decFull.displayName)
        assertEquals(fullVal.family, decFull.family)
        assertEquals(fullVal.isFineTuned, decFull.isFineTuned)
        assertEquals(fullVal.supportsDifferentialPrivacy, decFull.supportsDifferentialPrivacy)
        assertEquals(fullVal.supportsHotLoading, decFull.supportsHotLoading)
        assertEquals(fullVal.meanConstraintF1Score, decFull.meanConstraintF1Score)
        assertEquals(fullVal.meanExpertAttainmentPct, decFull.meanExpertAttainmentPct)
        assertEquals(fullVal.meanExplanationFaithfulnessScore, decFull.meanExplanationFaithfulnessScore)
        assertEquals(fullVal.meanCompositeScore, decFull.meanCompositeScore)
        assertEquals(fullVal.meanLatencyMs, decFull.meanLatencyMs)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ModelBenchmarkSummaryItem.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ModelCandidateResponse]. */
    @Test
    fun testModelCandidateResponseContract() {
        val minVal = ModelCandidateResponse(modelTag = "req-str", generatedSql = "req-str", id = "req-str", experimentId = "req-str", isSelected = true)
        val fullVal = ModelCandidateResponse(modelTag = "req-str", generatedSql = "req-str", id = "req-str", experimentId = "req-str", isSelected = true, sqlHash = "alt-str", latencyMs = 42, executionSuccess = true, errorMessage = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ModelCandidateResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ModelCandidateResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ModelCandidateResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ModelCandidateResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("model_tag" in defObj)
        assertTrue("generated_sql" in defObj)
        assertTrue("id" in defObj)
        assertTrue("experiment_id" in defObj)
        assertTrue("is_selected" in defObj)
        assertTrue("model_tag" in fullObj)
        assertTrue("generated_sql" in fullObj)
        assertTrue("id" in fullObj)
        assertTrue("experiment_id" in fullObj)
        assertTrue("is_selected" in fullObj)
        assertTrue("sql_hash" in fullObj)
        assertTrue("latency_ms" in fullObj)
        assertTrue("execution_success" in fullObj)
        assertTrue("error_message" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ModelCandidateResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ModelCandidateResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.modelTag, decFull.modelTag)
        assertEquals(fullVal.generatedSql, decFull.generatedSql)
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.experimentId, decFull.experimentId)
        assertEquals(fullVal.isSelected, decFull.isSelected)
        assertEquals(fullVal.sqlHash, decFull.sqlHash)
        assertEquals(fullVal.latencyMs, decFull.latencyMs)
        assertEquals(fullVal.executionSuccess, decFull.executionSuccess)
        assertEquals(fullVal.errorMessage, decFull.errorMessage)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ModelCandidateResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [PasswordResetResponse]. */
    @Test
    fun testPasswordResetResponseContract() {
        val minVal = PasswordResetResponse(message = "req-str")
        val fullVal = PasswordResetResponse(message = "req-str", resetToken = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(PasswordResetResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(PasswordResetResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(PasswordResetResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(PasswordResetResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("message" in defObj)
        assertTrue("message" in fullObj)
        assertTrue("reset_token" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(PasswordResetResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(PasswordResetResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.message, decFull.message)
        assertEquals(fullVal.resetToken, decFull.resetToken)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(PasswordResetResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [PostgresHealthSchema]. */
    @Test
    fun testPostgresHealthSchemaContract() {
        val minVal = PostgresHealthSchema(status = "req-str")
        val fullVal = PostgresHealthSchema(status = "req-str", latencyMs = 42.5, details = "alt-str", error = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(PostgresHealthSchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(PostgresHealthSchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(PostgresHealthSchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(PostgresHealthSchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("status" in defObj)
        assertTrue("status" in fullObj)
        assertTrue("latency_ms" in fullObj)
        assertTrue("details" in fullObj)
        assertTrue("error" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(PostgresHealthSchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(PostgresHealthSchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.status, decFull.status)
        assertEquals(fullVal.latencyMs, decFull.latencyMs)
        assertEquals(fullVal.details, decFull.details)
        assertEquals(fullVal.error, decFull.error)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(PostgresHealthSchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [PropensityLosImpactSchema]. */
    @Test
    fun testPropensityLosImpactSchemaContract() {
        val minVal = PropensityLosImpactSchema(baselineMeanLosDays = 12.5, optimizedMeanLosDays = 12.5, estimatedPatientDaysSaved = 12.5, offServiceLosPenaltyDays = 12.5)
        val fullVal = PropensityLosImpactSchema(baselineMeanLosDays = 12.5, optimizedMeanLosDays = 12.5, estimatedPatientDaysSaved = 12.5, offServiceLosPenaltyDays = 12.5)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(PropensityLosImpactSchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(PropensityLosImpactSchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(PropensityLosImpactSchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(PropensityLosImpactSchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("baseline_mean_los_days" in defObj)
        assertTrue("optimized_mean_los_days" in defObj)
        assertTrue("estimated_patient_days_saved" in defObj)
        assertTrue("off_service_los_penalty_days" in defObj)
        assertTrue("baseline_mean_los_days" in fullObj)
        assertTrue("optimized_mean_los_days" in fullObj)
        assertTrue("estimated_patient_days_saved" in fullObj)
        assertTrue("off_service_los_penalty_days" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(PropensityLosImpactSchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(PropensityLosImpactSchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.baselineMeanLosDays, decFull.baselineMeanLosDays)
        assertEquals(fullVal.optimizedMeanLosDays, decFull.optimizedMeanLosDays)
        assertEquals(fullVal.estimatedPatientDaysSaved, decFull.estimatedPatientDaysSaved)
        assertEquals(fullVal.offServiceLosPenaltyDays, decFull.offServiceLosPenaltyDays)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(PropensityLosImpactSchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ReingestResponse]. */
    @Test
    fun testReingestResponseContract() {
        val minVal = ReingestResponse(success = true, message = "req-str")
        val fullVal = ReingestResponse(success = true, message = "req-str", tables = mapOf("k1" to 42))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ReingestResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ReingestResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ReingestResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ReingestResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("success" in defObj)
        assertTrue("message" in defObj)
        assertTrue("success" in fullObj)
        assertTrue("message" in fullObj)
        assertTrue("tables" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ReingestResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ReingestResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.success, decFull.success)
        assertEquals(fullVal.message, decFull.message)
        assertEquals(fullVal.tables, decFull.tables)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ReingestResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [SystemDiagnosticsResponse]. */
    @Test
    fun testSystemDiagnosticsResponseContract() {
        val minVal = SystemDiagnosticsResponse(health = SystemHealthResponse(overallStatus = "req-str", timestamp = "req-str", postgres = PostgresHealthSchema(status = "req-str"), duckdb = DuckDbHealthSchema(status = "req-str"), `data` = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true), datasets = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true), templates = TemplateHealthSchema(templatesLoaded = 7, hasTemplates = true, missingFile = true), llm = LlmHealthSchema(providersCount = 7, mockMode = true)))
        val fullVal = SystemDiagnosticsResponse(health = SystemHealthResponse(overallStatus = "req-str", timestamp = "req-str", postgres = PostgresHealthSchema(status = "req-str"), duckdb = DuckDbHealthSchema(status = "req-str"), `data` = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true), datasets = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true), templates = TemplateHealthSchema(templatesLoaded = 7, hasTemplates = true, missingFile = true), llm = LlmHealthSchema(providersCount = 7, mockMode = true)), environmentChecks = EnvironmentChecksSchema(), troubleshootingGuides = listOf(TroubleshootingStep(title = "req-str", description = "req-str")))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(SystemDiagnosticsResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(SystemDiagnosticsResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(SystemDiagnosticsResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(SystemDiagnosticsResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("health" in defObj)
        assertTrue("health" in fullObj)
        assertTrue("environment_checks" in fullObj)
        assertTrue("troubleshooting_guides" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(SystemDiagnosticsResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(SystemDiagnosticsResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.health, decFull.health)
        assertEquals(fullVal.environmentChecks, decFull.environmentChecks)
        assertEquals(fullVal.troubleshootingGuides, decFull.troubleshootingGuides)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SystemDiagnosticsResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [SystemHealthResponse]. */
    @Test
    fun testSystemHealthResponseContract() {
        val minVal = SystemHealthResponse(overallStatus = "req-str", timestamp = "req-str", postgres = PostgresHealthSchema(status = "req-str"), duckdb = DuckDbHealthSchema(status = "req-str"), `data` = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true), datasets = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true), templates = TemplateHealthSchema(templatesLoaded = 7, hasTemplates = true, missingFile = true), llm = LlmHealthSchema(providersCount = 7, mockMode = true))
        val fullVal = SystemHealthResponse(overallStatus = "req-str", timestamp = "req-str", postgres = PostgresHealthSchema(status = "req-str"), duckdb = DuckDbHealthSchema(status = "req-str"), `data` = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true), datasets = DataHealthSchema(hasDefaultData = true, fallbackGenerated = true), templates = TemplateHealthSchema(templatesLoaded = 7, hasTemplates = true, missingFile = true), llm = LlmHealthSchema(providersCount = 7, mockMode = true), status = "alt-str", database = DatabaseSummarySchema(), warnings = listOf(DiagnosticWarningSchema(code = "req-str", message = "req-str", severity = "req-str", remediation = "req-str", timestamp = "req-str")))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(SystemHealthResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(SystemHealthResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(SystemHealthResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(SystemHealthResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("overall_status" in defObj)
        assertTrue("timestamp" in defObj)
        assertTrue("postgres" in defObj)
        assertTrue("duckdb" in defObj)
        assertTrue("data" in defObj)
        assertTrue("datasets" in defObj)
        assertTrue("templates" in defObj)
        assertTrue("llm" in defObj)
        assertTrue("overall_status" in fullObj)
        assertTrue("timestamp" in fullObj)
        assertTrue("postgres" in fullObj)
        assertTrue("duckdb" in fullObj)
        assertTrue("data" in fullObj)
        assertTrue("datasets" in fullObj)
        assertTrue("templates" in fullObj)
        assertTrue("llm" in fullObj)
        assertTrue("status" in fullObj)
        assertTrue("database" in fullObj)
        assertTrue("warnings" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(SystemHealthResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(SystemHealthResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.overallStatus, decFull.overallStatus)
        assertEquals(fullVal.timestamp, decFull.timestamp)
        assertEquals(fullVal.postgres, decFull.postgres)
        assertEquals(fullVal.duckdb, decFull.duckdb)
        assertEquals(fullVal.`data`, decFull.`data`)
        assertEquals(fullVal.datasets, decFull.datasets)
        assertEquals(fullVal.templates, decFull.templates)
        assertEquals(fullVal.llm, decFull.llm)
        assertEquals(fullVal.status, decFull.status)
        assertEquals(fullVal.database, decFull.database)
        assertEquals(fullVal.warnings, decFull.warnings)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SystemHealthResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [TableInfo]. */
    @Test
    fun testTableInfoContract() {
        val minVal = TableInfo(tableName = "req-str", columns = listOf(ColumnInfo(name = "req-str", type = "req-str")))
        val fullVal = TableInfo(tableName = "req-str", columns = listOf(ColumnInfo(name = "req-str", type = "req-str")))
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(TableInfo.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(TableInfo.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(TableInfo.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(TableInfo.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("table_name" in defObj)
        assertTrue("columns" in defObj)
        assertTrue("table_name" in fullObj)
        assertTrue("columns" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(TableInfo.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(TableInfo.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.tableName, decFull.tableName)
        assertEquals(fullVal.columns, decFull.columns)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TableInfo.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [TemplateCreate]. */
    @Test
    fun testTemplateCreateContract() {
        val minVal = TemplateCreate(title = "req-str", sqlTemplate = "req-str", category = "req-str")
        val fullVal = TemplateCreate(title = "req-str", sqlTemplate = "req-str", category = "req-str", description = "alt-str", parametersSchema = JsonSchemaDefinitionInput())
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(TemplateCreate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(TemplateCreate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(TemplateCreate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(TemplateCreate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("title" in defObj)
        assertTrue("sql_template" in defObj)
        assertTrue("category" in defObj)
        assertTrue("title" in fullObj)
        assertTrue("sql_template" in fullObj)
        assertTrue("category" in fullObj)
        assertTrue("description" in fullObj)
        assertTrue("parameters_schema" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(TemplateCreate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(TemplateCreate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.sqlTemplate, decFull.sqlTemplate)
        assertEquals(fullVal.category, decFull.category)
        assertEquals(fullVal.description, decFull.description)
        assertEquals(fullVal.parametersSchema, decFull.parametersSchema)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TemplateCreate.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [TemplateHealthSchema]. */
    @Test
    fun testTemplateHealthSchemaContract() {
        val minVal = TemplateHealthSchema(templatesLoaded = 7, hasTemplates = true, missingFile = true)
        val fullVal = TemplateHealthSchema(templatesLoaded = 7, hasTemplates = true, missingFile = true, status = "alt-str", templateCount = 42)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(TemplateHealthSchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(TemplateHealthSchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(TemplateHealthSchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(TemplateHealthSchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("templates_loaded" in defObj)
        assertTrue("has_templates" in defObj)
        assertTrue("missing_file" in defObj)
        assertTrue("templates_loaded" in fullObj)
        assertTrue("has_templates" in fullObj)
        assertTrue("missing_file" in fullObj)
        assertTrue("status" in fullObj)
        assertTrue("template_count" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(TemplateHealthSchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(TemplateHealthSchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.templatesLoaded, decFull.templatesLoaded)
        assertEquals(fullVal.hasTemplates, decFull.hasTemplates)
        assertEquals(fullVal.missingFile, decFull.missingFile)
        assertEquals(fullVal.status, decFull.status)
        assertEquals(fullVal.templateCount, decFull.templateCount)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TemplateHealthSchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [TemplateInstantiateRequest]. */
    @Test
    fun testTemplateInstantiateRequestContract() {
        val minVal = TemplateInstantiateRequest()
        val fullVal = TemplateInstantiateRequest(parameters = mapOf("k1" to JsonPrimitive("elem-alt")))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(TemplateInstantiateRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(TemplateInstantiateRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(TemplateInstantiateRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(TemplateInstantiateRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("parameters" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(TemplateInstantiateRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(TemplateInstantiateRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.parameters, decFull.parameters)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(TemplateInstantiateRequest.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [TemplateInstantiateResponse]. */
    @Test
    fun testTemplateInstantiateResponseContract() {
        val minVal = TemplateInstantiateResponse(templateId = "req-str", title = "req-str", visualization = "req-str", query = "req-str")
        val fullVal = TemplateInstantiateResponse(templateId = "req-str", title = "req-str", visualization = "req-str", query = "req-str")
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(TemplateInstantiateResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(TemplateInstantiateResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(TemplateInstantiateResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(TemplateInstantiateResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("template_id" in defObj)
        assertTrue("title" in defObj)
        assertTrue("visualization" in defObj)
        assertTrue("query" in defObj)
        assertTrue("template_id" in fullObj)
        assertTrue("title" in fullObj)
        assertTrue("visualization" in fullObj)
        assertTrue("query" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(TemplateInstantiateResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(TemplateInstantiateResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.templateId, decFull.templateId)
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.visualization, decFull.visualization)
        assertEquals(fullVal.query, decFull.query)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TemplateInstantiateResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [TemplateResponse]. */
    @Test
    fun testTemplateResponseContract() {
        val minVal = TemplateResponse(title = "req-str", sqlTemplate = "req-str", category = "req-str", id = "req-str")
        val fullVal = TemplateResponse(title = "req-str", sqlTemplate = "req-str", category = "req-str", id = "req-str", description = "alt-str", parametersSchema = JsonSchemaDefinitionOutput())
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(TemplateResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(TemplateResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(TemplateResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(TemplateResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("title" in defObj)
        assertTrue("sql_template" in defObj)
        assertTrue("category" in defObj)
        assertTrue("id" in defObj)
        assertTrue("title" in fullObj)
        assertTrue("sql_template" in fullObj)
        assertTrue("category" in fullObj)
        assertTrue("id" in fullObj)
        assertTrue("description" in fullObj)
        assertTrue("parameters_schema" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(TemplateResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(TemplateResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.sqlTemplate, decFull.sqlTemplate)
        assertEquals(fullVal.category, decFull.category)
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.description, decFull.description)
        assertEquals(fullVal.parametersSchema, decFull.parametersSchema)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TemplateResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [TemplateUpdate]. */
    @Test
    fun testTemplateUpdateContract() {
        val minVal = TemplateUpdate()
        val fullVal = TemplateUpdate(title = "alt-str", description = "alt-str", sqlTemplate = "alt-str", category = "alt-str", parametersSchema = JsonSchemaDefinitionInput())
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(TemplateUpdate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(TemplateUpdate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(TemplateUpdate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(TemplateUpdate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("title" in fullObj)
        assertTrue("description" in fullObj)
        assertTrue("sql_template" in fullObj)
        assertTrue("category" in fullObj)
        assertTrue("parameters_schema" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(TemplateUpdate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(TemplateUpdate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.description, decFull.description)
        assertEquals(fullVal.sqlTemplate, decFull.sqlTemplate)
        assertEquals(fullVal.category, decFull.category)
        assertEquals(fullVal.parametersSchema, decFull.parametersSchema)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(TemplateUpdate.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [TpuOperationalCostEstimate]. */
    @Test
    fun testTpuOperationalCostEstimateContract() {
        val minVal = TpuOperationalCostEstimate(licensedBeds = 7, annualDiscreteDataPoints = 7, underThreeMillionPointsTarget = true, estimatedTfrcSpotHoursPerYear = 12.5, estimatedAnnualGcpStorageComputeUsd = 12.5)
        val fullVal = TpuOperationalCostEstimate(licensedBeds = 7, annualDiscreteDataPoints = 7, underThreeMillionPointsTarget = true, estimatedTfrcSpotHoursPerYear = 12.5, estimatedAnnualGcpStorageComputeUsd = 12.5)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(TpuOperationalCostEstimate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(TpuOperationalCostEstimate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(TpuOperationalCostEstimate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(TpuOperationalCostEstimate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("licensed_beds" in defObj)
        assertTrue("annual_discrete_data_points" in defObj)
        assertTrue("under_three_million_points_target" in defObj)
        assertTrue("estimated_tfrc_spot_hours_per_year" in defObj)
        assertTrue("estimated_annual_gcp_storage_compute_usd" in defObj)
        assertTrue("licensed_beds" in fullObj)
        assertTrue("annual_discrete_data_points" in fullObj)
        assertTrue("under_three_million_points_target" in fullObj)
        assertTrue("estimated_tfrc_spot_hours_per_year" in fullObj)
        assertTrue("estimated_annual_gcp_storage_compute_usd" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(TpuOperationalCostEstimate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(TpuOperationalCostEstimate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.licensedBeds, decFull.licensedBeds)
        assertEquals(fullVal.annualDiscreteDataPoints, decFull.annualDiscreteDataPoints)
        assertEquals(fullVal.underThreeMillionPointsTarget, decFull.underThreeMillionPointsTarget)
        assertEquals(fullVal.estimatedTfrcSpotHoursPerYear, decFull.estimatedTfrcSpotHoursPerYear)
        assertEquals(fullVal.estimatedAnnualGcpStorageComputeUsd, decFull.estimatedAnnualGcpStorageComputeUsd)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TpuOperationalCostEstimate.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [TroubleshootingStep]. */
    @Test
    fun testTroubleshootingStepContract() {
        val minVal = TroubleshootingStep(title = "req-str", description = "req-str")
        val fullVal = TroubleshootingStep(title = "req-str", description = "req-str", command = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(TroubleshootingStep.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(TroubleshootingStep.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(TroubleshootingStep.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(TroubleshootingStep.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("title" in defObj)
        assertTrue("description" in defObj)
        assertTrue("title" in fullObj)
        assertTrue("description" in fullObj)
        assertTrue("command" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(TroubleshootingStep.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(TroubleshootingStep.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.description, decFull.description)
        assertEquals(fullVal.command, decFull.command)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TroubleshootingStep.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ValidationError]. */
    @Test
    fun testValidationErrorContract() {
        val minVal = ValidationError(loc = listOf(JsonPrimitive("cell-1")), msg = "req-str", type = "req-str")
        val fullVal = ValidationError(loc = listOf(JsonPrimitive("cell-1")), msg = "req-str", type = "req-str")
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ValidationError.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ValidationError.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ValidationError.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ValidationError.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("loc" in defObj)
        assertTrue("msg" in defObj)
        assertTrue("type" in defObj)
        assertTrue("loc" in fullObj)
        assertTrue("msg" in fullObj)
        assertTrue("type" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ValidationError.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ValidationError.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.loc, decFull.loc)
        assertEquals(fullVal.msg, decFull.msg)
        assertEquals(fullVal.type, decFull.type)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ValidationError.serializer(), "{}") }.isFailure)
    }
}

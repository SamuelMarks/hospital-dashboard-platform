/**
 * Domain-grouped OpenAPI JSON contract tests for conversations, arena candidates, LLM discovery, and SQL execution.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.ColumnInfo
import io.healthplatform.pulsequery.api.models.ConversationCreate
import io.healthplatform.pulsequery.api.models.ConversationDetail
import io.healthplatform.pulsequery.api.models.ConversationResponse
import io.healthplatform.pulsequery.api.models.ConversationUpdate
import io.healthplatform.pulsequery.api.models.FeedbackUpdate
import io.healthplatform.pulsequery.api.models.GlobalFilterParams
import io.healthplatform.pulsequery.api.models.LlmConnectionStatus
import io.healthplatform.pulsequery.api.models.LlmConnectionTestRequest
import io.healthplatform.pulsequery.api.models.MessageCandidateResponse
import io.healthplatform.pulsequery.api.models.MessageCreate
import io.healthplatform.pulsequery.api.models.MessageResponse
import io.healthplatform.pulsequery.api.models.MessageVoteRequest
import io.healthplatform.pulsequery.api.models.ModelInfo
import io.healthplatform.pulsequery.api.models.ProcessorType
import io.healthplatform.pulsequery.api.models.SQLExecutionRequest
import io.healthplatform.pulsequery.api.models.SQLExecutionResponse
import io.healthplatform.pulsequery.api.models.SQLGenerationRequest
import io.healthplatform.pulsequery.api.models.SqlPreviewPayload
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * Verifies `@SerialName` wire keys, distinct minimal vs full payloads, and serialization round-trips for conversations, arena candidates, LLM discovery, and SQL execution.
 */
class ApiChatAndAiModelsContractTest {
    /** JSON instance configured with `encodeDefaults = true` to exercise default-encoding branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ColumnInfo]. */
    @Test
    fun testColumnInfoContract() {
        val minVal = ColumnInfo(name = "req-str", type = "req-str")
        val fullVal = ColumnInfo(name = "req-str", type = "req-str")
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ColumnInfo.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ColumnInfo.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ColumnInfo.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ColumnInfo.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("name" in defObj)
        assertTrue("type" in defObj)
        assertTrue("name" in fullObj)
        assertTrue("type" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ColumnInfo.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ColumnInfo.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.name, decFull.name)
        assertEquals(fullVal.type, decFull.type)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ColumnInfo.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ConversationCreate]. */
    @Test
    fun testConversationCreateContract() {
        val minVal = ConversationCreate()
        val fullVal = ConversationCreate(title = "alt-str", message = "alt-str", targetModels = listOf("alt-str"), autoExecuteSql = false, asyncPoll = true)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ConversationCreate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ConversationCreate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ConversationCreate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ConversationCreate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("title" in fullObj)
        assertTrue("message" in fullObj)
        assertTrue("target_models" in fullObj)
        assertTrue("auto_execute_sql" in fullObj)
        assertTrue("async_poll" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ConversationCreate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ConversationCreate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.message, decFull.message)
        assertEquals(fullVal.targetModels, decFull.targetModels)
        assertEquals(fullVal.autoExecuteSql, decFull.autoExecuteSql)
        assertEquals(fullVal.asyncPoll, decFull.asyncPoll)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(ConversationCreate.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ConversationDetail]. */
    @Test
    fun testConversationDetailContract() {
        val minVal = ConversationDetail(id = "req-str", userId = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"), updatedAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullVal = ConversationDetail(id = "req-str", userId = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"), updatedAt = Instant.parse("2026-11-14T12:00:00Z"), title = "alt-str", messages = listOf(MessageResponse(content = "req-str", id = "req-str", conversationId = "req-str", role = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"))))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ConversationDetail.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ConversationDetail.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ConversationDetail.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ConversationDetail.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("id" in defObj)
        assertTrue("user_id" in defObj)
        assertTrue("created_at" in defObj)
        assertTrue("updated_at" in defObj)
        assertTrue("id" in fullObj)
        assertTrue("user_id" in fullObj)
        assertTrue("created_at" in fullObj)
        assertTrue("updated_at" in fullObj)
        assertTrue("title" in fullObj)
        assertTrue("messages" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ConversationDetail.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ConversationDetail.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.userId, decFull.userId)
        assertEquals(fullVal.createdAt, decFull.createdAt)
        assertEquals(fullVal.updatedAt, decFull.updatedAt)
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.messages, decFull.messages)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ConversationDetail.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ConversationResponse]. */
    @Test
    fun testConversationResponseContract() {
        val minVal = ConversationResponse(id = "req-str", userId = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"), updatedAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullVal = ConversationResponse(id = "req-str", userId = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"), updatedAt = Instant.parse("2026-11-14T12:00:00Z"), title = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ConversationResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ConversationResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ConversationResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ConversationResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("id" in defObj)
        assertTrue("user_id" in defObj)
        assertTrue("created_at" in defObj)
        assertTrue("updated_at" in defObj)
        assertTrue("id" in fullObj)
        assertTrue("user_id" in fullObj)
        assertTrue("created_at" in fullObj)
        assertTrue("updated_at" in fullObj)
        assertTrue("title" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ConversationResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ConversationResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.userId, decFull.userId)
        assertEquals(fullVal.createdAt, decFull.createdAt)
        assertEquals(fullVal.updatedAt, decFull.updatedAt)
        assertEquals(fullVal.title, decFull.title)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ConversationResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ConversationUpdate]. */
    @Test
    fun testConversationUpdateContract() {
        val minVal = ConversationUpdate(title = "req-str")
        val fullVal = ConversationUpdate(title = "req-str")
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ConversationUpdate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ConversationUpdate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ConversationUpdate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ConversationUpdate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("title" in defObj)
        assertTrue("title" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ConversationUpdate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ConversationUpdate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.title, decFull.title)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ConversationUpdate.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [FeedbackUpdate]. */
    @Test
    fun testFeedbackUpdateContract() {
        val minVal = FeedbackUpdate()
        val fullVal = FeedbackUpdate(isSelected = false, executionSuccess = true, errorMessage = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(FeedbackUpdate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(FeedbackUpdate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(FeedbackUpdate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(FeedbackUpdate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("is_selected" in fullObj)
        assertTrue("execution_success" in fullObj)
        assertTrue("error_message" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(FeedbackUpdate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(FeedbackUpdate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.isSelected, decFull.isSelected)
        assertEquals(fullVal.executionSuccess, decFull.executionSuccess)
        assertEquals(fullVal.errorMessage, decFull.errorMessage)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(FeedbackUpdate.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [LlmConnectionTestRequest]. */
    @Test
    fun testLlmConnectionTestRequestContract() {
        val minVal = LlmConnectionTestRequest(provider = "req-str")
        val fullVal = LlmConnectionTestRequest(provider = "req-str", modelId = "alt-str", apiKey = "alt-str", apiBase = "alt-str", gemma4SqlBackend = "alt-str", runInferenceSmokeTest = true)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(LlmConnectionTestRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(LlmConnectionTestRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(LlmConnectionTestRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(LlmConnectionTestRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("provider" in defObj)
        assertTrue("provider" in fullObj)
        assertTrue("model_id" in fullObj)
        assertTrue("api_key" in fullObj)
        assertTrue("api_base" in fullObj)
        assertTrue("gemma4_sql_backend" in fullObj)
        assertTrue("run_inference_smoke_test" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(LlmConnectionTestRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(LlmConnectionTestRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.provider, decFull.provider)
        assertEquals(fullVal.modelId, decFull.modelId)
        assertEquals(fullVal.apiKey, decFull.apiKey)
        assertEquals(fullVal.apiBase, decFull.apiBase)
        assertEquals(fullVal.gemma4SqlBackend, decFull.gemma4SqlBackend)
        assertEquals(fullVal.runInferenceSmokeTest, decFull.runInferenceSmokeTest)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(LlmConnectionTestRequest.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [MessageCandidateResponse]. */
    @Test
    fun testMessageCandidateResponseContract() {
        val minVal = MessageCandidateResponse(id = "req-str", modelName = "req-str", content = "req-str", isSelected = true)
        val fullVal = MessageCandidateResponse(id = "req-str", modelName = "req-str", content = "req-str", isSelected = true, sqlSnippet = "alt-str", sqlHash = "alt-str", sqlPreview = SqlPreviewPayload())
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(MessageCandidateResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(MessageCandidateResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(MessageCandidateResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(MessageCandidateResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("id" in defObj)
        assertTrue("model_name" in defObj)
        assertTrue("content" in defObj)
        assertTrue("is_selected" in defObj)
        assertTrue("id" in fullObj)
        assertTrue("model_name" in fullObj)
        assertTrue("content" in fullObj)
        assertTrue("is_selected" in fullObj)
        assertTrue("sql_snippet" in fullObj)
        assertTrue("sql_hash" in fullObj)
        assertTrue("sql_preview" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(MessageCandidateResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(MessageCandidateResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.modelName, decFull.modelName)
        assertEquals(fullVal.content, decFull.content)
        assertEquals(fullVal.isSelected, decFull.isSelected)
        assertEquals(fullVal.sqlSnippet, decFull.sqlSnippet)
        assertEquals(fullVal.sqlHash, decFull.sqlHash)
        assertEquals(fullVal.sqlPreview, decFull.sqlPreview)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(MessageCandidateResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [MessageCreate]. */
    @Test
    fun testMessageCreateContract() {
        val minVal = MessageCreate(content = "req-str")
        val fullVal = MessageCreate(content = "req-str", targetModels = listOf("alt-str"), autoExecuteSql = false, asyncPoll = true)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(MessageCreate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(MessageCreate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(MessageCreate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(MessageCreate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("content" in defObj)
        assertTrue("content" in fullObj)
        assertTrue("target_models" in fullObj)
        assertTrue("auto_execute_sql" in fullObj)
        assertTrue("async_poll" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(MessageCreate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(MessageCreate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.content, decFull.content)
        assertEquals(fullVal.targetModels, decFull.targetModels)
        assertEquals(fullVal.autoExecuteSql, decFull.autoExecuteSql)
        assertEquals(fullVal.asyncPoll, decFull.asyncPoll)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(MessageCreate.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [MessageResponse]. */
    @Test
    fun testMessageResponseContract() {
        val minVal = MessageResponse(content = "req-str", id = "req-str", conversationId = "req-str", role = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullVal = MessageResponse(content = "req-str", id = "req-str", conversationId = "req-str", role = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"), status = MessageResponse.Status.pending, sqlSnippet = "alt-str", candidates = listOf(MessageCandidateResponse(id = "req-str", modelName = "req-str", content = "req-str", isSelected = true)), sqlPreview = SqlPreviewPayload())
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(MessageResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(MessageResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(MessageResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(MessageResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("content" in defObj)
        assertTrue("id" in defObj)
        assertTrue("conversation_id" in defObj)
        assertTrue("role" in defObj)
        assertTrue("created_at" in defObj)
        assertTrue("content" in fullObj)
        assertTrue("id" in fullObj)
        assertTrue("conversation_id" in fullObj)
        assertTrue("role" in fullObj)
        assertTrue("created_at" in fullObj)
        assertTrue("status" in fullObj)
        assertTrue("sql_snippet" in fullObj)
        assertTrue("candidates" in fullObj)
        assertTrue("sql_preview" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(MessageResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(MessageResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.content, decFull.content)
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.conversationId, decFull.conversationId)
        assertEquals(fullVal.role, decFull.role)
        assertEquals(fullVal.createdAt, decFull.createdAt)
        assertEquals(fullVal.status, decFull.status)
        assertEquals(fullVal.sqlSnippet, decFull.sqlSnippet)
        assertEquals(fullVal.candidates, decFull.candidates)
        assertEquals(fullVal.sqlPreview, decFull.sqlPreview)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(MessageResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [MessageVoteRequest]. */
    @Test
    fun testMessageVoteRequestContract() {
        val minVal = MessageVoteRequest(candidateId = "req-str")
        val fullVal = MessageVoteRequest(candidateId = "req-str")
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(MessageVoteRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(MessageVoteRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(MessageVoteRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(MessageVoteRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("candidate_id" in defObj)
        assertTrue("candidate_id" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(MessageVoteRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(MessageVoteRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.candidateId, decFull.candidateId)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(MessageVoteRequest.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ModelInfo]. */
    @Test
    fun testModelInfoContract() {
        val minVal = ModelInfo(id = "req-str", name = "req-str", provider = "req-str", isLocal = true)
        val fullVal = ModelInfo(id = "req-str", name = "req-str", provider = "req-str", isLocal = true, processorType = ProcessorType.SQL, status = LlmConnectionStatus.connected, latencyMs = 42.5, errorMessage = "alt-str", remediation = "alt-str", supportsSqlGeneration = false, supportsStreaming = false, backendEngine = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ModelInfo.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ModelInfo.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ModelInfo.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ModelInfo.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("id" in defObj)
        assertTrue("name" in defObj)
        assertTrue("provider" in defObj)
        assertTrue("is_local" in defObj)
        assertTrue("id" in fullObj)
        assertTrue("name" in fullObj)
        assertTrue("provider" in fullObj)
        assertTrue("is_local" in fullObj)
        assertTrue("processor_type" in fullObj)
        assertTrue("status" in fullObj)
        assertTrue("latency_ms" in fullObj)
        assertTrue("error_message" in fullObj)
        assertTrue("remediation" in fullObj)
        assertTrue("supports_sql_generation" in fullObj)
        assertTrue("supports_streaming" in fullObj)
        assertTrue("backend_engine" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ModelInfo.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ModelInfo.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.name, decFull.name)
        assertEquals(fullVal.provider, decFull.provider)
        assertEquals(fullVal.isLocal, decFull.isLocal)
        assertEquals(fullVal.processorType, decFull.processorType)
        assertEquals(fullVal.status, decFull.status)
        assertEquals(fullVal.latencyMs, decFull.latencyMs)
        assertEquals(fullVal.errorMessage, decFull.errorMessage)
        assertEquals(fullVal.remediation, decFull.remediation)
        assertEquals(fullVal.supportsSqlGeneration, decFull.supportsSqlGeneration)
        assertEquals(fullVal.supportsStreaming, decFull.supportsStreaming)
        assertEquals(fullVal.backendEngine, decFull.backendEngine)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ModelInfo.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [SQLExecutionRequest]. */
    @Test
    fun testSQLExecutionRequestContract() {
        val minVal = SQLExecutionRequest(sql = "req-str")
        val fullVal = SQLExecutionRequest(sql = "req-str", maxRows = 42, globalParams = GlobalFilterParams())
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(SQLExecutionRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(SQLExecutionRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(SQLExecutionRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(SQLExecutionRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("sql" in defObj)
        assertTrue("sql" in fullObj)
        assertTrue("max_rows" in fullObj)
        assertTrue("global_params" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(SQLExecutionRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(SQLExecutionRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.sql, decFull.sql)
        assertEquals(fullVal.maxRows, decFull.maxRows)
        assertEquals(fullVal.globalParams, decFull.globalParams)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SQLExecutionRequest.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [SQLExecutionResponse]. */
    @Test
    fun testSQLExecutionResponseContract() {
        val minVal = SQLExecutionResponse(`data` = listOf(mapOf("k1" to JsonPrimitive("elem-1"))), columns = listOf("req-str"))
        val fullVal = SQLExecutionResponse(`data` = listOf(mapOf("k1" to JsonPrimitive("elem-1"))), columns = listOf("req-str"), error = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(SQLExecutionResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(SQLExecutionResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(SQLExecutionResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(SQLExecutionResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("data" in defObj)
        assertTrue("columns" in defObj)
        assertTrue("data" in fullObj)
        assertTrue("columns" in fullObj)
        assertTrue("error" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(SQLExecutionResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(SQLExecutionResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.`data`, decFull.`data`)
        assertEquals(fullVal.columns, decFull.columns)
        assertEquals(fullVal.error, decFull.error)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SQLExecutionResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [SQLGenerationRequest]. */
    @Test
    fun testSQLGenerationRequestContract() {
        val minVal = SQLGenerationRequest(prompt = "req-str")
        val fullVal = SQLGenerationRequest(prompt = "req-str")
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(SQLGenerationRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(SQLGenerationRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(SQLGenerationRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(SQLGenerationRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("prompt" in defObj)
        assertTrue("prompt" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(SQLGenerationRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(SQLGenerationRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.prompt, decFull.prompt)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SQLGenerationRequest.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [SqlPreviewPayload]. */
    @Test
    fun testSqlPreviewPayloadContract() {
        val minVal = SqlPreviewPayload()
        val fullVal = SqlPreviewPayload(columns = listOf("alt-str"), `data` = listOf(mapOf("k1" to JsonPrimitive("elem-alt"))), rowCount = 42, executionTimeMs = 42.5, truncated = true, error = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(SqlPreviewPayload.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(SqlPreviewPayload.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(SqlPreviewPayload.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(SqlPreviewPayload.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("columns" in fullObj)
        assertTrue("data" in fullObj)
        assertTrue("row_count" in fullObj)
        assertTrue("execution_time_ms" in fullObj)
        assertTrue("truncated" in fullObj)
        assertTrue("error" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(SqlPreviewPayload.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(SqlPreviewPayload.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.columns, decFull.columns)
        assertEquals(fullVal.`data`, decFull.`data`)
        assertEquals(fullVal.rowCount, decFull.rowCount)
        assertEquals(fullVal.executionTimeMs, decFull.executionTimeMs)
        assertEquals(fullVal.truncated, decFull.truncated)
        assertEquals(fullVal.error, decFull.error)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(SqlPreviewPayload.serializer(), "{}"))
    }
}

/**
 * Unit tests verifying kotlinx.serialization round-trips, default values, and getters
 * for OpenAPI model batch 4.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.HttpConfig
import io.healthplatform.pulsequery.api.models.InstitutionProfileSchema
import io.healthplatform.pulsequery.api.models.LlmHealthSchema
import io.healthplatform.pulsequery.api.models.LlmOutputAnalyticsRow
import io.healthplatform.pulsequery.api.models.MessageCandidateResponse
import io.healthplatform.pulsequery.api.models.MessageCreate
import io.healthplatform.pulsequery.api.models.MessageResponse
import io.healthplatform.pulsequery.api.models.MessageVoteRequest
import io.healthplatform.pulsequery.api.models.SqlPreviewPayload
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * Serialization and property verification suite for OpenAPI model batch 4.
 */
class ApiModelsCoveragePart4Test {
    /** JSON format encoding explicit defaults for `shouldEncodeElementDefault` branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies JSON round-trips, defaults, and missing-field guards for HttpConfigAndInstitutionProfileSchema. */
    @Test
    fun testHttpConfigAndInstitutionProfileSchema() {
        val minHttpConfig = HttpConfig(url = "v1")
        val fullHttpConfig = HttpConfig(url = "v1", x = 42, y = 42, w = 42, h = 42, method = HttpConfig.Method.PATCH, headers = mapOf("k" to "v1"), params = mapOf("k" to "v1"), body = JsonPrimitive("scalar"), metaForwardAuth = true, xKey = "v1", yKey = "v1", subtitle = "v1", description = "v1")
        val encMinHttpConfig = ApiClient.JSON_DEFAULT.encodeToString(HttpConfig.serializer(), minHttpConfig)
        val encDefHttpConfig = jsonEncodeDefaults.encodeToString(HttpConfig.serializer(), minHttpConfig)
        val encFullHttpConfig = ApiClient.JSON_DEFAULT.encodeToString(HttpConfig.serializer(), fullHttpConfig)
        assertEquals(minHttpConfig, ApiClient.JSON_DEFAULT.decodeFromString(HttpConfig.serializer(), encMinHttpConfig))
        assertTrue(encDefHttpConfig.startsWith("{"))
        val decHttpConfig = ApiClient.JSON_DEFAULT.decodeFromString(HttpConfig.serializer(), encFullHttpConfig)
        assertEquals(fullHttpConfig.url, decHttpConfig.url)
        assertEquals(fullHttpConfig.x, decHttpConfig.x)
        assertEquals(fullHttpConfig.y, decHttpConfig.y)
        assertEquals(fullHttpConfig.w, decHttpConfig.w)
        assertEquals(fullHttpConfig.h, decHttpConfig.h)
        assertEquals(fullHttpConfig.method, decHttpConfig.method)
        assertEquals(fullHttpConfig.headers, decHttpConfig.headers)
        assertEquals(fullHttpConfig.params, decHttpConfig.params)
        assertEquals(fullHttpConfig.body, decHttpConfig.body)
        assertEquals(fullHttpConfig.metaForwardAuth, decHttpConfig.metaForwardAuth)
        assertEquals(fullHttpConfig.xKey, decHttpConfig.xKey)
        assertEquals(fullHttpConfig.yKey, decHttpConfig.yKey)
        assertEquals(fullHttpConfig.subtitle, decHttpConfig.subtitle)
        assertEquals(fullHttpConfig.description, decHttpConfig.description)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(HttpConfig.serializer(), "{}") }.isFailure)
        val minInstitutionProfileSchema = InstitutionProfileSchema(institutionId = "v1", name = "v1", shortName = "v1", hospitalType = InstitutionProfileSchema.HospitalType.adult, totalLicensedBeds = 42, unitCapacities = mapOf("k" to 42), clinicalServices = listOf("v1"), homeUnitMap = mapOf("k" to listOf("v1")), surgicalPrograms = listOf("v1"))
        val fullInstitutionProfileSchema = InstitutionProfileSchema(institutionId = "v1", name = "v1", shortName = "v1", hospitalType = InstitutionProfileSchema.HospitalType.adult, totalLicensedBeds = 42, unitCapacities = mapOf("k" to 42), clinicalServices = listOf("v1"), homeUnitMap = mapOf("k" to listOf("v1")), surgicalPrograms = listOf("v1"), federatedNodeEnabled = false)
        val encMinInstitutionProfileSchema = ApiClient.JSON_DEFAULT.encodeToString(InstitutionProfileSchema.serializer(), minInstitutionProfileSchema)
        val encDefInstitutionProfileSchema = jsonEncodeDefaults.encodeToString(InstitutionProfileSchema.serializer(), minInstitutionProfileSchema)
        val encFullInstitutionProfileSchema = ApiClient.JSON_DEFAULT.encodeToString(InstitutionProfileSchema.serializer(), fullInstitutionProfileSchema)
        assertEquals(minInstitutionProfileSchema, ApiClient.JSON_DEFAULT.decodeFromString(InstitutionProfileSchema.serializer(), encMinInstitutionProfileSchema))
        assertTrue(encDefInstitutionProfileSchema.startsWith("{"))
        val decInstitutionProfileSchema = ApiClient.JSON_DEFAULT.decodeFromString(InstitutionProfileSchema.serializer(), encFullInstitutionProfileSchema)
        assertEquals(fullInstitutionProfileSchema.institutionId, decInstitutionProfileSchema.institutionId)
        assertEquals(fullInstitutionProfileSchema.name, decInstitutionProfileSchema.name)
        assertEquals(fullInstitutionProfileSchema.shortName, decInstitutionProfileSchema.shortName)
        assertEquals(fullInstitutionProfileSchema.hospitalType, decInstitutionProfileSchema.hospitalType)
        assertEquals(fullInstitutionProfileSchema.totalLicensedBeds, decInstitutionProfileSchema.totalLicensedBeds)
        assertEquals(fullInstitutionProfileSchema.unitCapacities, decInstitutionProfileSchema.unitCapacities)
        assertEquals(fullInstitutionProfileSchema.clinicalServices, decInstitutionProfileSchema.clinicalServices)
        assertEquals(fullInstitutionProfileSchema.homeUnitMap, decInstitutionProfileSchema.homeUnitMap)
        assertEquals(fullInstitutionProfileSchema.surgicalPrograms, decInstitutionProfileSchema.surgicalPrograms)
        assertEquals(fullInstitutionProfileSchema.federatedNodeEnabled, decInstitutionProfileSchema.federatedNodeEnabled)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(InstitutionProfileSchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for LlmHealthSchemaAndLlmOutputAnalyticsRow. */
    @Test
    fun testLlmHealthSchemaAndLlmOutputAnalyticsRow() {
        val minLlmHealthSchema = LlmHealthSchema(providersCount = 42, mockMode = true)
        val fullLlmHealthSchema = LlmHealthSchema(providersCount = 42, mockMode = true, models = listOf("v1"))
        val encMinLlmHealthSchema = ApiClient.JSON_DEFAULT.encodeToString(LlmHealthSchema.serializer(), minLlmHealthSchema)
        val encDefLlmHealthSchema = jsonEncodeDefaults.encodeToString(LlmHealthSchema.serializer(), minLlmHealthSchema)
        val encFullLlmHealthSchema = ApiClient.JSON_DEFAULT.encodeToString(LlmHealthSchema.serializer(), fullLlmHealthSchema)
        assertEquals(minLlmHealthSchema, ApiClient.JSON_DEFAULT.decodeFromString(LlmHealthSchema.serializer(), encMinLlmHealthSchema))
        assertTrue(encDefLlmHealthSchema.startsWith("{"))
        val decLlmHealthSchema = ApiClient.JSON_DEFAULT.decodeFromString(LlmHealthSchema.serializer(), encFullLlmHealthSchema)
        assertEquals(fullLlmHealthSchema.providersCount, decLlmHealthSchema.providersCount)
        assertEquals(fullLlmHealthSchema.mockMode, decLlmHealthSchema.mockMode)
        assertEquals(fullLlmHealthSchema.models, decLlmHealthSchema.models)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(LlmHealthSchema.serializer(), "{}") }.isFailure)
        val minLlmOutputAnalyticsRow = LlmOutputAnalyticsRow(source = LlmOutputAnalyticsRow.Source.optimization, candidateId = "v1", userId = "v1", userEmail = "v1", llm = "v1", isSelected = true, createdAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullLlmOutputAnalyticsRow = LlmOutputAnalyticsRow(source = LlmOutputAnalyticsRow.Source.optimization, candidateId = "v1", userId = "v1", userEmail = "v1", llm = "v1", isSelected = true, createdAt = Instant.parse("2026-11-14T12:00:00Z"), assistantMessageId = "v1", conversationId = "v1", conversationTitle = "v1", queryText = "v1", promptStrategy = "v1", sqlSnippet = "v1", sqlHash = "v1")
        val encMinLlmOutputAnalyticsRow = ApiClient.JSON_DEFAULT.encodeToString(LlmOutputAnalyticsRow.serializer(), minLlmOutputAnalyticsRow)
        val encDefLlmOutputAnalyticsRow = jsonEncodeDefaults.encodeToString(LlmOutputAnalyticsRow.serializer(), minLlmOutputAnalyticsRow)
        val encFullLlmOutputAnalyticsRow = ApiClient.JSON_DEFAULT.encodeToString(LlmOutputAnalyticsRow.serializer(), fullLlmOutputAnalyticsRow)
        assertEquals(minLlmOutputAnalyticsRow, ApiClient.JSON_DEFAULT.decodeFromString(LlmOutputAnalyticsRow.serializer(), encMinLlmOutputAnalyticsRow))
        assertTrue(encDefLlmOutputAnalyticsRow.startsWith("{"))
        val decLlmOutputAnalyticsRow = ApiClient.JSON_DEFAULT.decodeFromString(LlmOutputAnalyticsRow.serializer(), encFullLlmOutputAnalyticsRow)
        assertEquals(fullLlmOutputAnalyticsRow.source, decLlmOutputAnalyticsRow.source)
        assertEquals(fullLlmOutputAnalyticsRow.candidateId, decLlmOutputAnalyticsRow.candidateId)
        assertEquals(fullLlmOutputAnalyticsRow.userId, decLlmOutputAnalyticsRow.userId)
        assertEquals(fullLlmOutputAnalyticsRow.userEmail, decLlmOutputAnalyticsRow.userEmail)
        assertEquals(fullLlmOutputAnalyticsRow.llm, decLlmOutputAnalyticsRow.llm)
        assertEquals(fullLlmOutputAnalyticsRow.isSelected, decLlmOutputAnalyticsRow.isSelected)
        assertEquals(fullLlmOutputAnalyticsRow.createdAt, decLlmOutputAnalyticsRow.createdAt)
        assertEquals(fullLlmOutputAnalyticsRow.assistantMessageId, decLlmOutputAnalyticsRow.assistantMessageId)
        assertEquals(fullLlmOutputAnalyticsRow.conversationId, decLlmOutputAnalyticsRow.conversationId)
        assertEquals(fullLlmOutputAnalyticsRow.conversationTitle, decLlmOutputAnalyticsRow.conversationTitle)
        assertEquals(fullLlmOutputAnalyticsRow.queryText, decLlmOutputAnalyticsRow.queryText)
        assertEquals(fullLlmOutputAnalyticsRow.promptStrategy, decLlmOutputAnalyticsRow.promptStrategy)
        assertEquals(fullLlmOutputAnalyticsRow.sqlSnippet, decLlmOutputAnalyticsRow.sqlSnippet)
        assertEquals(fullLlmOutputAnalyticsRow.sqlHash, decLlmOutputAnalyticsRow.sqlHash)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(LlmOutputAnalyticsRow.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for MessageCandidateResponseAndMessageCreate. */
    @Test
    fun testMessageCandidateResponseAndMessageCreate() {
        val minMessageCandidateResponse = MessageCandidateResponse(id = "v1", modelName = "v1", content = "v1", isSelected = true)
        val fullMessageCandidateResponse = MessageCandidateResponse(id = "v1", modelName = "v1", content = "v1", isSelected = true, sqlSnippet = "v1", sqlHash = "v1", sqlPreview = SqlPreviewPayload())
        val encMinMessageCandidateResponse = ApiClient.JSON_DEFAULT.encodeToString(MessageCandidateResponse.serializer(), minMessageCandidateResponse)
        val encDefMessageCandidateResponse = jsonEncodeDefaults.encodeToString(MessageCandidateResponse.serializer(), minMessageCandidateResponse)
        val encFullMessageCandidateResponse = ApiClient.JSON_DEFAULT.encodeToString(MessageCandidateResponse.serializer(), fullMessageCandidateResponse)
        assertEquals(minMessageCandidateResponse, ApiClient.JSON_DEFAULT.decodeFromString(MessageCandidateResponse.serializer(), encMinMessageCandidateResponse))
        assertTrue(encDefMessageCandidateResponse.startsWith("{"))
        val decMessageCandidateResponse = ApiClient.JSON_DEFAULT.decodeFromString(MessageCandidateResponse.serializer(), encFullMessageCandidateResponse)
        assertEquals(fullMessageCandidateResponse.id, decMessageCandidateResponse.id)
        assertEquals(fullMessageCandidateResponse.modelName, decMessageCandidateResponse.modelName)
        assertEquals(fullMessageCandidateResponse.content, decMessageCandidateResponse.content)
        assertEquals(fullMessageCandidateResponse.isSelected, decMessageCandidateResponse.isSelected)
        assertEquals(fullMessageCandidateResponse.sqlSnippet, decMessageCandidateResponse.sqlSnippet)
        assertEquals(fullMessageCandidateResponse.sqlHash, decMessageCandidateResponse.sqlHash)
        assertEquals(fullMessageCandidateResponse.sqlPreview, decMessageCandidateResponse.sqlPreview)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(MessageCandidateResponse.serializer(), "{}") }.isFailure)
        val minMessageCreate = MessageCreate(content = "v1")
        val fullMessageCreate = MessageCreate(content = "v1", targetModels = listOf("v1"), asyncPoll = true)
        val encMinMessageCreate = ApiClient.JSON_DEFAULT.encodeToString(MessageCreate.serializer(), minMessageCreate)
        val encDefMessageCreate = jsonEncodeDefaults.encodeToString(MessageCreate.serializer(), minMessageCreate)
        val encFullMessageCreate = ApiClient.JSON_DEFAULT.encodeToString(MessageCreate.serializer(), fullMessageCreate)
        assertEquals(minMessageCreate, ApiClient.JSON_DEFAULT.decodeFromString(MessageCreate.serializer(), encMinMessageCreate))
        assertTrue(encDefMessageCreate.startsWith("{"))
        val decMessageCreate = ApiClient.JSON_DEFAULT.decodeFromString(MessageCreate.serializer(), encFullMessageCreate)
        assertEquals(fullMessageCreate.content, decMessageCreate.content)
        assertEquals(fullMessageCreate.targetModels, decMessageCreate.targetModels)
        assertEquals(fullMessageCreate.asyncPoll, decMessageCreate.asyncPoll)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(MessageCreate.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for MessageResponseAndMessageVoteRequest. */
    @Test
    fun testMessageResponseAndMessageVoteRequest() {
        val minMessageResponse = MessageResponse(content = "v1", id = "v1", conversationId = "v1", role = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullMessageResponse = MessageResponse(content = "v1", id = "v1", conversationId = "v1", role = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"), status = "v1", sqlSnippet = "v1", sqlPreview = SqlPreviewPayload(), candidates = listOf(MessageCandidateResponse(id = "v1", modelName = "v1", content = "v1", isSelected = true)))
        val encMinMessageResponse = ApiClient.JSON_DEFAULT.encodeToString(MessageResponse.serializer(), minMessageResponse)
        val encDefMessageResponse = jsonEncodeDefaults.encodeToString(MessageResponse.serializer(), minMessageResponse)
        val encFullMessageResponse = ApiClient.JSON_DEFAULT.encodeToString(MessageResponse.serializer(), fullMessageResponse)
        assertEquals(minMessageResponse, ApiClient.JSON_DEFAULT.decodeFromString(MessageResponse.serializer(), encMinMessageResponse))
        assertTrue(encDefMessageResponse.startsWith("{"))
        val decMessageResponse = ApiClient.JSON_DEFAULT.decodeFromString(MessageResponse.serializer(), encFullMessageResponse)
        assertEquals(fullMessageResponse.content, decMessageResponse.content)
        assertEquals(fullMessageResponse.id, decMessageResponse.id)
        assertEquals(fullMessageResponse.conversationId, decMessageResponse.conversationId)
        assertEquals(fullMessageResponse.role, decMessageResponse.role)
        assertEquals(fullMessageResponse.createdAt, decMessageResponse.createdAt)
        assertEquals(fullMessageResponse.status, decMessageResponse.status)
        assertEquals(fullMessageResponse.sqlSnippet, decMessageResponse.sqlSnippet)
        assertEquals(fullMessageResponse.sqlPreview, decMessageResponse.sqlPreview)
        assertEquals(fullMessageResponse.candidates, decMessageResponse.candidates)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(MessageResponse.serializer(), "{}") }.isFailure)
        val minMessageVoteRequest = MessageVoteRequest(candidateId = "v1")
        val fullMessageVoteRequest = MessageVoteRequest(candidateId = "v1")
        val encMinMessageVoteRequest = ApiClient.JSON_DEFAULT.encodeToString(MessageVoteRequest.serializer(), minMessageVoteRequest)
        val encDefMessageVoteRequest = jsonEncodeDefaults.encodeToString(MessageVoteRequest.serializer(), minMessageVoteRequest)
        val encFullMessageVoteRequest = ApiClient.JSON_DEFAULT.encodeToString(MessageVoteRequest.serializer(), fullMessageVoteRequest)
        assertEquals(minMessageVoteRequest, ApiClient.JSON_DEFAULT.decodeFromString(MessageVoteRequest.serializer(), encMinMessageVoteRequest))
        assertTrue(encDefMessageVoteRequest.startsWith("{"))
        val decMessageVoteRequest = ApiClient.JSON_DEFAULT.decodeFromString(MessageVoteRequest.serializer(), encFullMessageVoteRequest)
        assertEquals(fullMessageVoteRequest.candidateId, decMessageVoteRequest.candidateId)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(MessageVoteRequest.serializer(), "{}") }.isFailure)
    }
}

/**
 * Unit tests verifying kotlinx.serialization round-trips, default values, and getters
 * for OpenAPI model batch 2.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.ConversationCreate
import io.healthplatform.pulsequery.api.models.ConversationDetail
import io.healthplatform.pulsequery.api.models.ConversationResponse
import io.healthplatform.pulsequery.api.models.ConversationUpdate
import io.healthplatform.pulsequery.api.models.DashboardCreate
import io.healthplatform.pulsequery.api.models.DashboardResponse
import io.healthplatform.pulsequery.api.models.DashboardShareCreate
import io.healthplatform.pulsequery.api.models.DashboardShareResponse
import io.healthplatform.pulsequery.api.models.MessageResponse
import io.healthplatform.pulsequery.api.models.WidgetResponse
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * Serialization and property verification suite for OpenAPI model batch 2.
 */
class ApiModelsCoveragePart2Test {
    /** JSON format encoding explicit defaults for `shouldEncodeElementDefault` branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies JSON round-trips, defaults, and missing-field guards for ConversationCreateAndConversationDetail. */
    @Test
    fun testConversationCreateAndConversationDetail() {
        val minConversationCreate = ConversationCreate()
        val fullConversationCreate = ConversationCreate(title = "v1", message = "v1", targetModels = listOf("v1"), asyncPoll = true)
        val encMinConversationCreate = ApiClient.JSON_DEFAULT.encodeToString(ConversationCreate.serializer(), minConversationCreate)
        val encDefConversationCreate = jsonEncodeDefaults.encodeToString(ConversationCreate.serializer(), minConversationCreate)
        val encFullConversationCreate = ApiClient.JSON_DEFAULT.encodeToString(ConversationCreate.serializer(), fullConversationCreate)
        assertEquals(minConversationCreate, ApiClient.JSON_DEFAULT.decodeFromString(ConversationCreate.serializer(), encMinConversationCreate))
        assertTrue(encDefConversationCreate.startsWith("{"))
        val decConversationCreate = ApiClient.JSON_DEFAULT.decodeFromString(ConversationCreate.serializer(), encFullConversationCreate)
        assertEquals(fullConversationCreate.title, decConversationCreate.title)
        assertEquals(fullConversationCreate.message, decConversationCreate.message)
        assertEquals(fullConversationCreate.targetModels, decConversationCreate.targetModels)
        assertEquals(fullConversationCreate.asyncPoll, decConversationCreate.asyncPoll)
        val minConversationDetail = ConversationDetail(id = "v1", userId = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"), updatedAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullConversationDetail = ConversationDetail(id = "v1", userId = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"), updatedAt = Instant.parse("2026-11-14T12:00:00Z"), title = "v1", messages = listOf(MessageResponse(content = "v1", id = "v1", conversationId = "v1", role = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"))))
        val encMinConversationDetail = ApiClient.JSON_DEFAULT.encodeToString(ConversationDetail.serializer(), minConversationDetail)
        val encDefConversationDetail = jsonEncodeDefaults.encodeToString(ConversationDetail.serializer(), minConversationDetail)
        val encFullConversationDetail = ApiClient.JSON_DEFAULT.encodeToString(ConversationDetail.serializer(), fullConversationDetail)
        assertEquals(minConversationDetail, ApiClient.JSON_DEFAULT.decodeFromString(ConversationDetail.serializer(), encMinConversationDetail))
        assertTrue(encDefConversationDetail.startsWith("{"))
        val decConversationDetail = ApiClient.JSON_DEFAULT.decodeFromString(ConversationDetail.serializer(), encFullConversationDetail)
        assertEquals(fullConversationDetail.id, decConversationDetail.id)
        assertEquals(fullConversationDetail.userId, decConversationDetail.userId)
        assertEquals(fullConversationDetail.createdAt, decConversationDetail.createdAt)
        assertEquals(fullConversationDetail.updatedAt, decConversationDetail.updatedAt)
        assertEquals(fullConversationDetail.title, decConversationDetail.title)
        assertEquals(fullConversationDetail.messages, decConversationDetail.messages)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ConversationDetail.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for ConversationResponseAndConversationUpdate. */
    @Test
    fun testConversationResponseAndConversationUpdate() {
        val minConversationResponse = ConversationResponse(id = "v1", userId = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"), updatedAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullConversationResponse = ConversationResponse(id = "v1", userId = "v1", createdAt = Instant.parse("2026-11-14T12:00:00Z"), updatedAt = Instant.parse("2026-11-14T12:00:00Z"), title = "v1")
        val encMinConversationResponse = ApiClient.JSON_DEFAULT.encodeToString(ConversationResponse.serializer(), minConversationResponse)
        val encDefConversationResponse = jsonEncodeDefaults.encodeToString(ConversationResponse.serializer(), minConversationResponse)
        val encFullConversationResponse = ApiClient.JSON_DEFAULT.encodeToString(ConversationResponse.serializer(), fullConversationResponse)
        assertEquals(minConversationResponse, ApiClient.JSON_DEFAULT.decodeFromString(ConversationResponse.serializer(), encMinConversationResponse))
        assertTrue(encDefConversationResponse.startsWith("{"))
        val decConversationResponse = ApiClient.JSON_DEFAULT.decodeFromString(ConversationResponse.serializer(), encFullConversationResponse)
        assertEquals(fullConversationResponse.id, decConversationResponse.id)
        assertEquals(fullConversationResponse.userId, decConversationResponse.userId)
        assertEquals(fullConversationResponse.createdAt, decConversationResponse.createdAt)
        assertEquals(fullConversationResponse.updatedAt, decConversationResponse.updatedAt)
        assertEquals(fullConversationResponse.title, decConversationResponse.title)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ConversationResponse.serializer(), "{}") }.isFailure)
        val minConversationUpdate = ConversationUpdate(title = "v1")
        val fullConversationUpdate = ConversationUpdate(title = "v1")
        val encMinConversationUpdate = ApiClient.JSON_DEFAULT.encodeToString(ConversationUpdate.serializer(), minConversationUpdate)
        val encDefConversationUpdate = jsonEncodeDefaults.encodeToString(ConversationUpdate.serializer(), minConversationUpdate)
        val encFullConversationUpdate = ApiClient.JSON_DEFAULT.encodeToString(ConversationUpdate.serializer(), fullConversationUpdate)
        assertEquals(minConversationUpdate, ApiClient.JSON_DEFAULT.decodeFromString(ConversationUpdate.serializer(), encMinConversationUpdate))
        assertTrue(encDefConversationUpdate.startsWith("{"))
        val decConversationUpdate = ApiClient.JSON_DEFAULT.decodeFromString(ConversationUpdate.serializer(), encFullConversationUpdate)
        assertEquals(fullConversationUpdate.title, decConversationUpdate.title)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ConversationUpdate.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for DashboardCreateAndDashboardResponse. */
    @Test
    fun testDashboardCreateAndDashboardResponse() {
        val minDashboardCreate = DashboardCreate(name = "v1")
        val fullDashboardCreate = DashboardCreate(name = "v1")
        val encMinDashboardCreate = ApiClient.JSON_DEFAULT.encodeToString(DashboardCreate.serializer(), minDashboardCreate)
        val encDefDashboardCreate = jsonEncodeDefaults.encodeToString(DashboardCreate.serializer(), minDashboardCreate)
        val encFullDashboardCreate = ApiClient.JSON_DEFAULT.encodeToString(DashboardCreate.serializer(), fullDashboardCreate)
        assertEquals(minDashboardCreate, ApiClient.JSON_DEFAULT.decodeFromString(DashboardCreate.serializer(), encMinDashboardCreate))
        assertTrue(encDefDashboardCreate.startsWith("{"))
        val decDashboardCreate = ApiClient.JSON_DEFAULT.decodeFromString(DashboardCreate.serializer(), encFullDashboardCreate)
        assertEquals(fullDashboardCreate.name, decDashboardCreate.name)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DashboardCreate.serializer(), "{}") }.isFailure)
        val minDashboardResponse = DashboardResponse(name = "v1", id = "v1", ownerId = "v1")
        val fullDashboardResponse = DashboardResponse(name = "v1", id = "v1", ownerId = "v1", permissionLevel = "v1", widgets = listOf(WidgetResponse(title = "v1", type = "v1", visualization = "v1", config = buildJsonObject { put("k", "v") }, id = "v1", dashboardId = "v1")))
        val encMinDashboardResponse = ApiClient.JSON_DEFAULT.encodeToString(DashboardResponse.serializer(), minDashboardResponse)
        val encDefDashboardResponse = jsonEncodeDefaults.encodeToString(DashboardResponse.serializer(), minDashboardResponse)
        val encFullDashboardResponse = ApiClient.JSON_DEFAULT.encodeToString(DashboardResponse.serializer(), fullDashboardResponse)
        assertEquals(minDashboardResponse, ApiClient.JSON_DEFAULT.decodeFromString(DashboardResponse.serializer(), encMinDashboardResponse))
        assertTrue(encDefDashboardResponse.startsWith("{"))
        val decDashboardResponse = ApiClient.JSON_DEFAULT.decodeFromString(DashboardResponse.serializer(), encFullDashboardResponse)
        assertEquals(fullDashboardResponse.name, decDashboardResponse.name)
        assertEquals(fullDashboardResponse.id, decDashboardResponse.id)
        assertEquals(fullDashboardResponse.ownerId, decDashboardResponse.ownerId)
        assertEquals(fullDashboardResponse.permissionLevel, decDashboardResponse.permissionLevel)
        assertEquals(fullDashboardResponse.widgets, decDashboardResponse.widgets)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DashboardResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for DashboardShareCreateAndDashboardShareResponse. */
    @Test
    fun testDashboardShareCreateAndDashboardShareResponse() {
        val minDashboardShareCreate = DashboardShareCreate(userEmail = "v1")
        val fullDashboardShareCreate = DashboardShareCreate(userEmail = "v1", permissionLevel = "v1")
        val encMinDashboardShareCreate = ApiClient.JSON_DEFAULT.encodeToString(DashboardShareCreate.serializer(), minDashboardShareCreate)
        val encDefDashboardShareCreate = jsonEncodeDefaults.encodeToString(DashboardShareCreate.serializer(), minDashboardShareCreate)
        val encFullDashboardShareCreate = ApiClient.JSON_DEFAULT.encodeToString(DashboardShareCreate.serializer(), fullDashboardShareCreate)
        assertEquals(minDashboardShareCreate, ApiClient.JSON_DEFAULT.decodeFromString(DashboardShareCreate.serializer(), encMinDashboardShareCreate))
        assertTrue(encDefDashboardShareCreate.startsWith("{"))
        val decDashboardShareCreate = ApiClient.JSON_DEFAULT.decodeFromString(DashboardShareCreate.serializer(), encFullDashboardShareCreate)
        assertEquals(fullDashboardShareCreate.userEmail, decDashboardShareCreate.userEmail)
        assertEquals(fullDashboardShareCreate.permissionLevel, decDashboardShareCreate.permissionLevel)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DashboardShareCreate.serializer(), "{}") }.isFailure)
        val minDashboardShareResponse = DashboardShareResponse(id = "v1", dashboardId = "v1", userId = "v1", userEmail = "v1", permissionLevel = "v1")
        val fullDashboardShareResponse = DashboardShareResponse(id = "v1", dashboardId = "v1", userId = "v1", userEmail = "v1", permissionLevel = "v1")
        val encMinDashboardShareResponse = ApiClient.JSON_DEFAULT.encodeToString(DashboardShareResponse.serializer(), minDashboardShareResponse)
        val encDefDashboardShareResponse = jsonEncodeDefaults.encodeToString(DashboardShareResponse.serializer(), minDashboardShareResponse)
        val encFullDashboardShareResponse = ApiClient.JSON_DEFAULT.encodeToString(DashboardShareResponse.serializer(), fullDashboardShareResponse)
        assertEquals(minDashboardShareResponse, ApiClient.JSON_DEFAULT.decodeFromString(DashboardShareResponse.serializer(), encMinDashboardShareResponse))
        assertTrue(encDefDashboardShareResponse.startsWith("{"))
        val decDashboardShareResponse = ApiClient.JSON_DEFAULT.decodeFromString(DashboardShareResponse.serializer(), encFullDashboardShareResponse)
        assertEquals(fullDashboardShareResponse.id, decDashboardShareResponse.id)
        assertEquals(fullDashboardShareResponse.dashboardId, decDashboardShareResponse.dashboardId)
        assertEquals(fullDashboardShareResponse.userId, decDashboardShareResponse.userId)
        assertEquals(fullDashboardShareResponse.userEmail, decDashboardShareResponse.userEmail)
        assertEquals(fullDashboardShareResponse.permissionLevel, decDashboardShareResponse.permissionLevel)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DashboardShareResponse.serializer(), "{}") }.isFailure)
    }
}

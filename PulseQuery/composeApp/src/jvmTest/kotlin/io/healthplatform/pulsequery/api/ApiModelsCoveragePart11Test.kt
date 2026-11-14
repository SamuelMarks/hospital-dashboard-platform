/**
 * Unit tests verifying kotlinx.serialization round-trips, default values, and getters
 * for OpenAPI model batch 11.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.SqlConfig
import io.healthplatform.pulsequery.api.models.TextConfig
import io.healthplatform.pulsequery.api.models.WidgetCreateSql
import io.healthplatform.pulsequery.api.models.WidgetCreateText
import io.healthplatform.pulsequery.api.models.WidgetRefreshRequest
import io.healthplatform.pulsequery.api.models.WidgetReorderItem
import io.healthplatform.pulsequery.api.models.WidgetReorderRequest
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.api.models.WidgetUpdate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Serialization and property verification suite for OpenAPI model batch 11.
 */
class ApiModelsCoveragePart11Test {
    /** JSON format encoding explicit defaults for `shouldEncodeElementDefault` branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies JSON round-trips, defaults, and missing-field guards for WidgetCreateSqlAndWidgetCreateText. */
    @Test
    fun testWidgetCreateSqlAndWidgetCreateText() {
        val minWidgetCreateSql = WidgetCreateSql(title = "v1", type = WidgetCreateSql.Type.SQL, visualization = "v1", config = SqlConfig())
        val fullWidgetCreateSql = WidgetCreateSql(title = "v1", type = WidgetCreateSql.Type.SQL, visualization = "v1", config = SqlConfig())
        val encMinWidgetCreateSql = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateSql.serializer(), minWidgetCreateSql)
        val encDefWidgetCreateSql = jsonEncodeDefaults.encodeToString(WidgetCreateSql.serializer(), minWidgetCreateSql)
        val encFullWidgetCreateSql = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateSql.serializer(), fullWidgetCreateSql)
        assertEquals(minWidgetCreateSql, ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateSql.serializer(), encMinWidgetCreateSql))
        assertTrue(encDefWidgetCreateSql.startsWith("{"))
        val decWidgetCreateSql = ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateSql.serializer(), encFullWidgetCreateSql)
        assertEquals(fullWidgetCreateSql.title, decWidgetCreateSql.title)
        assertEquals(fullWidgetCreateSql.type, decWidgetCreateSql.type)
        assertEquals(fullWidgetCreateSql.visualization, decWidgetCreateSql.visualization)
        assertEquals(fullWidgetCreateSql.config, decWidgetCreateSql.config)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateSql.serializer(), "{}") }.isFailure)
        val minWidgetCreateText = WidgetCreateText(title = "v1", type = WidgetCreateText.Type.TEXT, config = TextConfig(content = "v1"))
        val fullWidgetCreateText = WidgetCreateText(title = "v1", type = WidgetCreateText.Type.TEXT, config = TextConfig(content = "v1"), visualization = WidgetCreateText.Visualization.markdown)
        val encMinWidgetCreateText = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateText.serializer(), minWidgetCreateText)
        val encDefWidgetCreateText = jsonEncodeDefaults.encodeToString(WidgetCreateText.serializer(), minWidgetCreateText)
        val encFullWidgetCreateText = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateText.serializer(), fullWidgetCreateText)
        assertEquals(minWidgetCreateText, ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateText.serializer(), encMinWidgetCreateText))
        assertTrue(encDefWidgetCreateText.startsWith("{"))
        val decWidgetCreateText = ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateText.serializer(), encFullWidgetCreateText)
        assertEquals(fullWidgetCreateText.title, decWidgetCreateText.title)
        assertEquals(fullWidgetCreateText.type, decWidgetCreateText.type)
        assertEquals(fullWidgetCreateText.config, decWidgetCreateText.config)
        assertEquals(fullWidgetCreateText.visualization, decWidgetCreateText.visualization)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateText.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for WidgetRefreshRequestAndWidgetReorderItem. */
    @Test
    fun testWidgetRefreshRequestAndWidgetReorderItem() {
        val minWidgetRefreshRequest = WidgetRefreshRequest()
        val fullWidgetRefreshRequest = WidgetRefreshRequest(globalParams = mapOf("k" to JsonPrimitive("scalar")), naturalText = "v1", processor = "v1", dept = "v1", department = "v1", service = "v1", startDate = "v1", endDate = "v1", unit = "v1")
        val encMinWidgetRefreshRequest = ApiClient.JSON_DEFAULT.encodeToString(WidgetRefreshRequest.serializer(), minWidgetRefreshRequest)
        val encDefWidgetRefreshRequest = jsonEncodeDefaults.encodeToString(WidgetRefreshRequest.serializer(), minWidgetRefreshRequest)
        val encFullWidgetRefreshRequest = ApiClient.JSON_DEFAULT.encodeToString(WidgetRefreshRequest.serializer(), fullWidgetRefreshRequest)
        assertEquals(minWidgetRefreshRequest, ApiClient.JSON_DEFAULT.decodeFromString(WidgetRefreshRequest.serializer(), encMinWidgetRefreshRequest))
        assertTrue(encDefWidgetRefreshRequest.startsWith("{"))
        val decWidgetRefreshRequest = ApiClient.JSON_DEFAULT.decodeFromString(WidgetRefreshRequest.serializer(), encFullWidgetRefreshRequest)
        assertEquals(fullWidgetRefreshRequest.globalParams, decWidgetRefreshRequest.globalParams)
        assertEquals(fullWidgetRefreshRequest.naturalText, decWidgetRefreshRequest.naturalText)
        assertEquals(fullWidgetRefreshRequest.processor, decWidgetRefreshRequest.processor)
        assertEquals(fullWidgetRefreshRequest.dept, decWidgetRefreshRequest.dept)
        assertEquals(fullWidgetRefreshRequest.department, decWidgetRefreshRequest.department)
        assertEquals(fullWidgetRefreshRequest.service, decWidgetRefreshRequest.service)
        assertEquals(fullWidgetRefreshRequest.startDate, decWidgetRefreshRequest.startDate)
        assertEquals(fullWidgetRefreshRequest.endDate, decWidgetRefreshRequest.endDate)
        assertEquals(fullWidgetRefreshRequest.unit, decWidgetRefreshRequest.unit)
        val minWidgetReorderItem = WidgetReorderItem(id = "v1", order = 42)
        val fullWidgetReorderItem = WidgetReorderItem(id = "v1", order = 42, group = "v1")
        val encMinWidgetReorderItem = ApiClient.JSON_DEFAULT.encodeToString(WidgetReorderItem.serializer(), minWidgetReorderItem)
        val encDefWidgetReorderItem = jsonEncodeDefaults.encodeToString(WidgetReorderItem.serializer(), minWidgetReorderItem)
        val encFullWidgetReorderItem = ApiClient.JSON_DEFAULT.encodeToString(WidgetReorderItem.serializer(), fullWidgetReorderItem)
        assertEquals(minWidgetReorderItem, ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderItem.serializer(), encMinWidgetReorderItem))
        assertTrue(encDefWidgetReorderItem.startsWith("{"))
        val decWidgetReorderItem = ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderItem.serializer(), encFullWidgetReorderItem)
        assertEquals(fullWidgetReorderItem.id, decWidgetReorderItem.id)
        assertEquals(fullWidgetReorderItem.order, decWidgetReorderItem.order)
        assertEquals(fullWidgetReorderItem.group, decWidgetReorderItem.group)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderItem.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for WidgetReorderRequestAndWidgetResponse. */
    @Test
    fun testWidgetReorderRequestAndWidgetResponse() {
        val minWidgetReorderRequest = WidgetReorderRequest(items = listOf(WidgetReorderItem(id = "v1", order = 42)))
        val fullWidgetReorderRequest = WidgetReorderRequest(items = listOf(WidgetReorderItem(id = "v1", order = 42)))
        val encMinWidgetReorderRequest = ApiClient.JSON_DEFAULT.encodeToString(WidgetReorderRequest.serializer(), minWidgetReorderRequest)
        val encDefWidgetReorderRequest = jsonEncodeDefaults.encodeToString(WidgetReorderRequest.serializer(), minWidgetReorderRequest)
        val encFullWidgetReorderRequest = ApiClient.JSON_DEFAULT.encodeToString(WidgetReorderRequest.serializer(), fullWidgetReorderRequest)
        assertEquals(minWidgetReorderRequest, ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderRequest.serializer(), encMinWidgetReorderRequest))
        assertTrue(encDefWidgetReorderRequest.startsWith("{"))
        val decWidgetReorderRequest = ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderRequest.serializer(), encFullWidgetReorderRequest)
        assertEquals(fullWidgetReorderRequest.items, decWidgetReorderRequest.items)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderRequest.serializer(), "{}") }.isFailure)
        val minWidgetResponse = WidgetResponse(title = "v1", type = "v1", visualization = "v1", config = buildJsonObject { put("k", "v") }, id = "v1", dashboardId = "v1")
        val fullWidgetResponse = WidgetResponse(title = "v1", type = "v1", visualization = "v1", config = buildJsonObject { put("k", "v") }, id = "v1", dashboardId = "v1", subtitle = "v1")
        val encMinWidgetResponse = ApiClient.JSON_DEFAULT.encodeToString(WidgetResponse.serializer(), minWidgetResponse)
        val encDefWidgetResponse = jsonEncodeDefaults.encodeToString(WidgetResponse.serializer(), minWidgetResponse)
        val encFullWidgetResponse = ApiClient.JSON_DEFAULT.encodeToString(WidgetResponse.serializer(), fullWidgetResponse)
        assertEquals(minWidgetResponse, ApiClient.JSON_DEFAULT.decodeFromString(WidgetResponse.serializer(), encMinWidgetResponse))
        assertTrue(encDefWidgetResponse.startsWith("{"))
        val decWidgetResponse = ApiClient.JSON_DEFAULT.decodeFromString(WidgetResponse.serializer(), encFullWidgetResponse)
        assertEquals(fullWidgetResponse.title, decWidgetResponse.title)
        assertEquals(fullWidgetResponse.type, decWidgetResponse.type)
        assertEquals(fullWidgetResponse.visualization, decWidgetResponse.visualization)
        assertEquals(fullWidgetResponse.config, decWidgetResponse.config)
        assertEquals(fullWidgetResponse.id, decWidgetResponse.id)
        assertEquals(fullWidgetResponse.dashboardId, decWidgetResponse.dashboardId)
        assertEquals(fullWidgetResponse.subtitle, decWidgetResponse.subtitle)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for WidgetUpdate. */
    @Test
    fun testWidgetUpdate() {
        val minWidgetUpdate = WidgetUpdate()
        val fullWidgetUpdate = WidgetUpdate(title = "v1", subtitle = "v1", visualization = "v1", config = buildJsonObject { put("k", "v") })
        val encMinWidgetUpdate = ApiClient.JSON_DEFAULT.encodeToString(WidgetUpdate.serializer(), minWidgetUpdate)
        val encDefWidgetUpdate = jsonEncodeDefaults.encodeToString(WidgetUpdate.serializer(), minWidgetUpdate)
        val encFullWidgetUpdate = ApiClient.JSON_DEFAULT.encodeToString(WidgetUpdate.serializer(), fullWidgetUpdate)
        assertEquals(minWidgetUpdate, ApiClient.JSON_DEFAULT.decodeFromString(WidgetUpdate.serializer(), encMinWidgetUpdate))
        assertTrue(encDefWidgetUpdate.startsWith("{"))
        val decWidgetUpdate = ApiClient.JSON_DEFAULT.decodeFromString(WidgetUpdate.serializer(), encFullWidgetUpdate)
        assertEquals(fullWidgetUpdate.title, decWidgetUpdate.title)
        assertEquals(fullWidgetUpdate.subtitle, decWidgetUpdate.subtitle)
        assertEquals(fullWidgetUpdate.visualization, decWidgetUpdate.visualization)
        assertEquals(fullWidgetUpdate.config, decWidgetUpdate.config)
    }
}

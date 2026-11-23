/**
 * Domain-grouped OpenAPI JSON contract tests for dashboards, sharing ACLs, global filters, and widget configurations.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.DashboardCreate
import io.healthplatform.pulsequery.api.models.DashboardResponse
import io.healthplatform.pulsequery.api.models.DashboardShareCreate
import io.healthplatform.pulsequery.api.models.DashboardShareResponse
import io.healthplatform.pulsequery.api.models.GlobalFilterParams
import io.healthplatform.pulsequery.api.models.HttpConfig
import io.healthplatform.pulsequery.api.models.HttpWidgetConfig
import io.healthplatform.pulsequery.api.models.SqlConfig
import io.healthplatform.pulsequery.api.models.SqlWidgetConfig
import io.healthplatform.pulsequery.api.models.TextConfig
import io.healthplatform.pulsequery.api.models.TextWidgetConfig
import io.healthplatform.pulsequery.api.models.WidgetConfig
import io.healthplatform.pulsequery.api.models.WidgetCreateHttp
import io.healthplatform.pulsequery.api.models.WidgetCreateSql
import io.healthplatform.pulsequery.api.models.WidgetCreateText
import io.healthplatform.pulsequery.api.models.WidgetExecutionPayload
import io.healthplatform.pulsequery.api.models.WidgetIn
import io.healthplatform.pulsequery.api.models.WidgetRefreshRequest
import io.healthplatform.pulsequery.api.models.WidgetReorderItem
import io.healthplatform.pulsequery.api.models.WidgetReorderRequest
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.api.models.WidgetUpdate
import io.healthplatform.pulsequery.api.models.toWidgetConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Verifies `@SerialName` wire keys, distinct minimal vs full payloads, and serialization round-trips for dashboards, sharing ACLs, global filters, and widget configurations.
 */
class ApiDashboardAndWidgetModelsContractTest {
    /** JSON instance configured with `encodeDefaults = true` to exercise default-encoding branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [DashboardCreate]. */
    @Test
    fun testDashboardCreateContract() {
        val minVal = DashboardCreate(name = "req-str")
        val fullVal = DashboardCreate(name = "req-str")
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(DashboardCreate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(DashboardCreate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(DashboardCreate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(DashboardCreate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("name" in defObj)
        assertTrue("name" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(DashboardCreate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(DashboardCreate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.name, decFull.name)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DashboardCreate.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [DashboardResponse]. */
    @Test
    fun testDashboardResponseContract() {
        val minVal = DashboardResponse(name = "req-str", id = "req-str", ownerId = "req-str")
        val fullVal = DashboardResponse(name = "req-str", id = "req-str", ownerId = "req-str", permissionLevel = "alt-str", widgets = listOf(WidgetResponse(title = "req-str", type = "req-str", visualization = "req-str", config = SqlWidgetConfig(query = "SELECT 1"), id = "req-str", dashboardId = "req-str")))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(DashboardResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(DashboardResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(DashboardResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(DashboardResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("name" in defObj)
        assertTrue("id" in defObj)
        assertTrue("owner_id" in defObj)
        assertTrue("name" in fullObj)
        assertTrue("id" in fullObj)
        assertTrue("owner_id" in fullObj)
        assertTrue("permission_level" in fullObj)
        assertTrue("widgets" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(DashboardResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(DashboardResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.name, decFull.name)
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.ownerId, decFull.ownerId)
        assertEquals(fullVal.permissionLevel, decFull.permissionLevel)
        assertEquals(fullVal.widgets, decFull.widgets)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DashboardResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [DashboardShareCreate]. */
    @Test
    fun testDashboardShareCreateContract() {
        val minVal = DashboardShareCreate(userEmail = "req-str")
        val fullVal = DashboardShareCreate(userEmail = "req-str", permissionLevel = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(DashboardShareCreate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(DashboardShareCreate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(DashboardShareCreate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(DashboardShareCreate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("user_email" in defObj)
        assertTrue("user_email" in fullObj)
        assertTrue("permission_level" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(DashboardShareCreate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(DashboardShareCreate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.userEmail, decFull.userEmail)
        assertEquals(fullVal.permissionLevel, decFull.permissionLevel)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DashboardShareCreate.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [DashboardShareResponse]. */
    @Test
    fun testDashboardShareResponseContract() {
        val minVal = DashboardShareResponse(id = "req-str", dashboardId = "req-str", userId = "req-str", userEmail = "req-str", permissionLevel = "req-str")
        val fullVal = DashboardShareResponse(id = "req-str", dashboardId = "req-str", userId = "req-str", userEmail = "req-str", permissionLevel = "req-str")
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(DashboardShareResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(DashboardShareResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(DashboardShareResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(DashboardShareResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("id" in defObj)
        assertTrue("dashboard_id" in defObj)
        assertTrue("user_id" in defObj)
        assertTrue("user_email" in defObj)
        assertTrue("permission_level" in defObj)
        assertTrue("id" in fullObj)
        assertTrue("dashboard_id" in fullObj)
        assertTrue("user_id" in fullObj)
        assertTrue("user_email" in fullObj)
        assertTrue("permission_level" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(DashboardShareResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(DashboardShareResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.dashboardId, decFull.dashboardId)
        assertEquals(fullVal.userId, decFull.userId)
        assertEquals(fullVal.userEmail, decFull.userEmail)
        assertEquals(fullVal.permissionLevel, decFull.permissionLevel)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DashboardShareResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [GlobalFilterParams]. */
    @Test
    fun testGlobalFilterParamsContract() {
        val minVal = GlobalFilterParams()
        val fullVal = GlobalFilterParams(dept = "alt-str", department = "alt-str", service = "alt-str", unit = "alt-str", startDate = "alt-str", endDate = "alt-str", timeRange = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(GlobalFilterParams.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(GlobalFilterParams.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(GlobalFilterParams.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(GlobalFilterParams.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("dept" in fullObj)
        assertTrue("department" in fullObj)
        assertTrue("service" in fullObj)
        assertTrue("unit" in fullObj)
        assertTrue("start_date" in fullObj)
        assertTrue("end_date" in fullObj)
        assertTrue("time_range" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(GlobalFilterParams.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(GlobalFilterParams.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.dept, decFull.dept)
        assertEquals(fullVal.department, decFull.department)
        assertEquals(fullVal.service, decFull.service)
        assertEquals(fullVal.unit, decFull.unit)
        assertEquals(fullVal.startDate, decFull.startDate)
        assertEquals(fullVal.endDate, decFull.endDate)
        assertEquals(fullVal.timeRange, decFull.timeRange)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(GlobalFilterParams.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [HttpConfig]. */
    @Test
    fun testHttpConfigContract() {
        val minVal = HttpConfig(url = "req-str")
        val fullVal = HttpConfig(url = "req-str", x = 42, y = 42, w = 42, h = 42, subtitle = "alt-str", description = "alt-str", method = HttpConfig.Method.POST, headers = mapOf("k1" to "alt-str"), params = mapOf("k1" to "alt-str"), body = JsonPrimitive("elem-alt"), metaForwardAuth = true, xKey = "alt-str", yKey = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(HttpConfig.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(HttpConfig.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(HttpConfig.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(HttpConfig.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("url" in defObj)
        assertTrue("url" in fullObj)
        assertTrue("x" in fullObj)
        assertTrue("y" in fullObj)
        assertTrue("w" in fullObj)
        assertTrue("h" in fullObj)
        assertTrue("subtitle" in fullObj)
        assertTrue("description" in fullObj)
        assertTrue("method" in fullObj)
        assertTrue("headers" in fullObj)
        assertTrue("params" in fullObj)
        assertTrue("body" in fullObj)
        assertTrue("meta_forward_auth" in fullObj)
        assertTrue("xKey" in fullObj)
        assertTrue("yKey" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(HttpConfig.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(HttpConfig.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.url, decFull.url)
        assertEquals(fullVal.x, decFull.x)
        assertEquals(fullVal.y, decFull.y)
        assertEquals(fullVal.w, decFull.w)
        assertEquals(fullVal.h, decFull.h)
        assertEquals(fullVal.subtitle, decFull.subtitle)
        assertEquals(fullVal.description, decFull.description)
        assertEquals(fullVal.method, decFull.method)
        assertEquals(fullVal.headers, decFull.headers)
        assertEquals(fullVal.params, decFull.params)
        assertEquals(fullVal.body, decFull.body)
        assertEquals(fullVal.metaForwardAuth, decFull.metaForwardAuth)
        assertEquals(fullVal.xKey, decFull.xKey)
        assertEquals(fullVal.yKey, decFull.yKey)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(HttpConfig.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [SqlConfig]. */
    @Test
    fun testSqlConfigContract() {
        val minVal = SqlConfig()
        val fullVal = SqlConfig(x = 42, y = 42, w = 42, h = 42, subtitle = "alt-str", description = "alt-str", query = "alt-str", xKey = "alt-str", yKey = "alt-str", allowNaturalText = true, processor = "alt-str", naturalTextPrompt = "alt-str", placeholderText = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(SqlConfig.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(SqlConfig.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(SqlConfig.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(SqlConfig.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("x" in fullObj)
        assertTrue("y" in fullObj)
        assertTrue("w" in fullObj)
        assertTrue("h" in fullObj)
        assertTrue("subtitle" in fullObj)
        assertTrue("description" in fullObj)
        assertTrue("query" in fullObj)
        assertTrue("xKey" in fullObj)
        assertTrue("yKey" in fullObj)
        assertTrue("allow_natural_text" in fullObj)
        assertTrue("processor" in fullObj)
        assertTrue("natural_text_prompt" in fullObj)
        assertTrue("placeholder_text" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(SqlConfig.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(SqlConfig.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.x, decFull.x)
        assertEquals(fullVal.y, decFull.y)
        assertEquals(fullVal.w, decFull.w)
        assertEquals(fullVal.h, decFull.h)
        assertEquals(fullVal.subtitle, decFull.subtitle)
        assertEquals(fullVal.description, decFull.description)
        assertEquals(fullVal.query, decFull.query)
        assertEquals(fullVal.xKey, decFull.xKey)
        assertEquals(fullVal.yKey, decFull.yKey)
        assertEquals(fullVal.allowNaturalText, decFull.allowNaturalText)
        assertEquals(fullVal.processor, decFull.processor)
        assertEquals(fullVal.naturalTextPrompt, decFull.naturalTextPrompt)
        assertEquals(fullVal.placeholderText, decFull.placeholderText)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(SqlConfig.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [TextConfig]. */
    @Test
    fun testTextConfigContract() {
        val minVal = TextConfig(content = "req-str")
        val fullVal = TextConfig(content = "req-str", x = 42, y = 42, w = 42, h = 42, subtitle = "alt-str", description = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(TextConfig.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(TextConfig.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(TextConfig.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(TextConfig.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("content" in defObj)
        assertTrue("content" in fullObj)
        assertTrue("x" in fullObj)
        assertTrue("y" in fullObj)
        assertTrue("w" in fullObj)
        assertTrue("h" in fullObj)
        assertTrue("subtitle" in fullObj)
        assertTrue("description" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(TextConfig.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(TextConfig.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.content, decFull.content)
        assertEquals(fullVal.x, decFull.x)
        assertEquals(fullVal.y, decFull.y)
        assertEquals(fullVal.w, decFull.w)
        assertEquals(fullVal.h, decFull.h)
        assertEquals(fullVal.subtitle, decFull.subtitle)
        assertEquals(fullVal.description, decFull.description)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TextConfig.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [WidgetCreateHttp]. */
    @Test
    fun testWidgetCreateHttpContract() {
        val minVal = WidgetCreateHttp(title = "req-str", type = WidgetCreateHttp.Type.HTTP, visualization = "req-str", config = HttpConfig(url = "req-str"))
        val fullVal = WidgetCreateHttp(title = "req-str", type = WidgetCreateHttp.Type.HTTP, visualization = "req-str", config = HttpConfig(url = "req-str"), subtitle = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateHttp.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(WidgetCreateHttp.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateHttp.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(WidgetCreateHttp.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("title" in defObj)
        assertTrue("type" in defObj)
        assertTrue("visualization" in defObj)
        assertTrue("config" in defObj)
        assertTrue("title" in fullObj)
        assertTrue("type" in fullObj)
        assertTrue("visualization" in fullObj)
        assertTrue("config" in fullObj)
        assertTrue("subtitle" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateHttp.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateHttp.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.type, decFull.type)
        assertEquals(fullVal.visualization, decFull.visualization)
        assertEquals(fullVal.config, decFull.config)
        assertEquals(fullVal.subtitle, decFull.subtitle)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateHttp.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [WidgetCreateSql]. */
    @Test
    fun testWidgetCreateSqlContract() {
        val minVal = WidgetCreateSql(title = "req-str", type = WidgetCreateSql.Type.SQL, visualization = "req-str", config = SqlConfig())
        val fullVal = WidgetCreateSql(title = "req-str", type = WidgetCreateSql.Type.SQL, visualization = "req-str", config = SqlConfig(), subtitle = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateSql.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(WidgetCreateSql.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateSql.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(WidgetCreateSql.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("title" in defObj)
        assertTrue("type" in defObj)
        assertTrue("visualization" in defObj)
        assertTrue("config" in defObj)
        assertTrue("title" in fullObj)
        assertTrue("type" in fullObj)
        assertTrue("visualization" in fullObj)
        assertTrue("config" in fullObj)
        assertTrue("subtitle" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateSql.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateSql.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.type, decFull.type)
        assertEquals(fullVal.visualization, decFull.visualization)
        assertEquals(fullVal.config, decFull.config)
        assertEquals(fullVal.subtitle, decFull.subtitle)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateSql.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [WidgetCreateText]. */
    @Test
    fun testWidgetCreateTextContract() {
        val minVal = WidgetCreateText(title = "req-str", type = WidgetCreateText.Type.TEXT, config = TextConfig(content = "req-str"))
        val fullVal = WidgetCreateText(title = "req-str", type = WidgetCreateText.Type.TEXT, config = TextConfig(content = "req-str"), subtitle = "alt-str", visualization = null)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateText.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(WidgetCreateText.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateText.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(WidgetCreateText.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("title" in defObj)
        assertTrue("type" in defObj)
        assertTrue("config" in defObj)
        assertTrue("title" in fullObj)
        assertTrue("type" in fullObj)
        assertTrue("config" in fullObj)
        assertTrue("subtitle" in fullObj)
        assertTrue("visualization" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateText.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateText.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.type, decFull.type)
        assertEquals(fullVal.config, decFull.config)
        assertEquals(fullVal.subtitle, decFull.subtitle)
        assertEquals(fullVal.visualization, decFull.visualization)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateText.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [WidgetRefreshRequest]. */
    @Test
    fun testWidgetRefreshRequestContract() {
        val minVal = WidgetRefreshRequest()
        val fullVal = WidgetRefreshRequest(globalParams = GlobalFilterParams(), naturalText = "alt-str", processor = "alt-str", dept = "alt-str", department = "alt-str", service = "alt-str", startDate = "alt-str", endDate = "alt-str", unit = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(WidgetRefreshRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(WidgetRefreshRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(WidgetRefreshRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(WidgetRefreshRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("global_params" in fullObj)
        assertTrue("natural_text" in fullObj)
        assertTrue("processor" in fullObj)
        assertTrue("dept" in fullObj)
        assertTrue("department" in fullObj)
        assertTrue("service" in fullObj)
        assertTrue("start_date" in fullObj)
        assertTrue("end_date" in fullObj)
        assertTrue("unit" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(WidgetRefreshRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(WidgetRefreshRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.globalParams, decFull.globalParams)
        assertEquals(fullVal.naturalText, decFull.naturalText)
        assertEquals(fullVal.processor, decFull.processor)
        assertEquals(fullVal.dept, decFull.dept)
        assertEquals(fullVal.department, decFull.department)
        assertEquals(fullVal.service, decFull.service)
        assertEquals(fullVal.startDate, decFull.startDate)
        assertEquals(fullVal.endDate, decFull.endDate)
        assertEquals(fullVal.unit, decFull.unit)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(WidgetRefreshRequest.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [WidgetReorderItem]. */
    @Test
    fun testWidgetReorderItemContract() {
        val minVal = WidgetReorderItem(id = "req-str", order = 7)
        val fullVal = WidgetReorderItem(id = "req-str", order = 7, group = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(WidgetReorderItem.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(WidgetReorderItem.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(WidgetReorderItem.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(WidgetReorderItem.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("id" in defObj)
        assertTrue("order" in defObj)
        assertTrue("id" in fullObj)
        assertTrue("order" in fullObj)
        assertTrue("group" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderItem.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderItem.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.order, decFull.order)
        assertEquals(fullVal.group, decFull.group)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderItem.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [WidgetReorderRequest]. */
    @Test
    fun testWidgetReorderRequestContract() {
        val minVal = WidgetReorderRequest(items = listOf(WidgetReorderItem(id = "req-str", order = 7)))
        val fullVal = WidgetReorderRequest(items = listOf(WidgetReorderItem(id = "req-str", order = 7)))
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(WidgetReorderRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(WidgetReorderRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(WidgetReorderRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(WidgetReorderRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("items" in defObj)
        assertTrue("items" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.items, decFull.items)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderRequest.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [WidgetResponse]. */
    @Test
    fun testWidgetResponseContract() {
        val minVal = WidgetResponse(title = "req-str", type = "req-str", visualization = "req-str", config = SqlWidgetConfig(query = "SELECT 1"), id = "req-str", dashboardId = "req-str")
        val fullVal = WidgetResponse(title = "req-str", type = "req-str", visualization = "req-str", config = SqlWidgetConfig(query = "SELECT 1"), id = "req-str", dashboardId = "req-str", subtitle = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(WidgetResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(WidgetResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(WidgetResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(WidgetResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("title" in defObj)
        assertTrue("type" in defObj)
        assertTrue("visualization" in defObj)
        assertTrue("config" in defObj)
        assertTrue("id" in defObj)
        assertTrue("dashboard_id" in defObj)
        assertTrue("title" in fullObj)
        assertTrue("type" in fullObj)
        assertTrue("visualization" in fullObj)
        assertTrue("config" in fullObj)
        assertTrue("id" in fullObj)
        assertTrue("dashboard_id" in fullObj)
        assertTrue("subtitle" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(WidgetResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(WidgetResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.type, decFull.type)
        assertEquals(fullVal.visualization, decFull.visualization)
        assertEquals(fullVal.config, decFull.config)
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.dashboardId, decFull.dashboardId)
        assertEquals(fullVal.subtitle, decFull.subtitle)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [WidgetUpdate]. */
    @Test
    fun testWidgetUpdateContract() {
        val minVal = WidgetUpdate()
        val fullVal = WidgetUpdate(title = "alt-str", subtitle = "alt-str", visualization = "alt-str", config = HttpWidgetConfig(url = "https://api.hospital.org/metrics", subtitle = "Sub"))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(WidgetUpdate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(WidgetUpdate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(WidgetUpdate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(WidgetUpdate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("title" in fullObj)
        assertTrue("subtitle" in fullObj)
        assertTrue("visualization" in fullObj)
        assertTrue("config" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(WidgetUpdate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(WidgetUpdate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.subtitle, decFull.subtitle)
        assertEquals(fullVal.visualization, decFull.visualization)
        assertEquals(fullVal.config, decFull.config)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(WidgetUpdate.serializer(), "{}"))
    }

    /** Verifies discriminated and structural-fallback serialization across [WidgetConfig], [WidgetIn], and [WidgetExecutionPayload]. */
    @Test
    fun testPolymorphicWidgetHierarchiesContract() {
        val sqlCfgMin = SqlWidgetConfig()
        val sqlCfgFull = SqlWidgetConfig(
            x = 2, y = 4, w = 8, h = 5, subtitle = "Sub", description = "Desc",
            order = 3, group = "ICU", query = "SELECT 1", xKey = "unit", yKey = "beds",
            allowNaturalText = true, processor = "ollama:llama3",
            naturalTextPrompt = "Count beds", placeholderText = "Ask...", placeholder = "SQL..."
        )
        assertNotEquals<WidgetConfig>(sqlCfgMin, sqlCfgFull)
        val sqlEnc = ApiClient.JSON_DEFAULT.encodeToString(WidgetConfig.serializer(), sqlCfgFull)
        val sqlDefEnc = jsonEncodeDefaults.encodeToString(WidgetConfig.serializer(), sqlCfgMin)
        val sqlObj = Json.parseToJsonElement(sqlEnc).jsonObject
        assertTrue("query" in Json.parseToJsonElement(sqlDefEnc).jsonObject)
        assertEquals("SQL", sqlObj["widget_type"]?.jsonPrimitive?.content)
        assertEquals(sqlCfgFull, ApiClient.JSON_DEFAULT.decodeFromString(WidgetConfig.serializer(), sqlEnc))
        assertEquals(sqlCfgMin, ApiClient.JSON_DEFAULT.decodeFromString(WidgetConfig.serializer(), "{}"))
        assertEquals(
            SqlWidgetConfig(query = "SELECT 2"),
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetConfig.serializer(),
                buildJsonObject {
                    put("content", JsonPrimitive("ignored"))
                    put("query", JsonPrimitive("SELECT 2"))
                }.toString()
            )
        )
        assertTrue(sqlCfgFull.toJsonObject().containsKey("query"))
        assertTrue(sqlCfgFull.extensions.isEmpty())
        assertEquals(
            SqlWidgetConfig(query = "SELECT 9"),
            buildJsonObject { put("query", JsonPrimitive("SELECT 9")) }.toWidgetConfig()
        )
        assertEquals(
            SqlWidgetConfig(query = "SELECT 9"),
            buildJsonObject { put("query", JsonPrimitive("SELECT 9")) }.toWidgetConfig(ApiClient.JSON_DEFAULT)
        )
        assertEquals(
            SqlWidgetConfig(),
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetConfig.serializer(),
                buildJsonObject { put("type", buildJsonObject {}) }.toString()
            )
        )

        val httpCfgMin = HttpWidgetConfig()
        val httpCfgFull = HttpWidgetConfig(
            x = 1, y = 2, w = 6, h = 4, subtitle = "HTTP Sub", description = "HTTP Desc",
            order = 1, group = "Ops", url = "https://api.hospital.org/v1", method = "POST",
            headers = mapOf("X-Test" to "1"), params = mapOf("dept" to "PICU"),
            body = buildJsonObject { put("k", JsonPrimitive("v")) }, metaForwardAuth = true, xKey = "k", yKey = "v"
        )
        val httpEnc = ApiClient.JSON_DEFAULT.encodeToString(WidgetConfig.serializer(), httpCfgFull)
        assertTrue("method" in Json.parseToJsonElement(jsonEncodeDefaults.encodeToString(HttpWidgetConfig.serializer(), httpCfgMin)).jsonObject)
        assertEquals(httpCfgFull, ApiClient.JSON_DEFAULT.decodeFromString(WidgetConfig.serializer(), httpEnc))
        assertEquals(
            HttpWidgetConfig(url = "https://type-tag.local"),
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetConfig.serializer(),
                buildJsonObject {
                    put("type", JsonPrimitive("HTTP"))
                    put("url", JsonPrimitive("https://type-tag.local"))
                }.toString()
            )
        )
        assertEquals(
            HttpWidgetConfig(url = "https://fallback.local"),
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetConfig.serializer(),
                buildJsonObject { put("url", JsonPrimitive("https://fallback.local")) }.toString()
            )
        )
        assertEquals(httpCfgMin, ApiClient.JSON_DEFAULT.decodeFromString(HttpWidgetConfig.serializer(), "{}"))

        val textCfgMin = TextWidgetConfig()
        val textCfgFull = TextWidgetConfig(
            x = 0, y = 1, w = 12, h = 3, subtitle = "Note", description = "Guidance",
            order = 0, group = "Header", content = "# Markdown"
        )
        val textEnc = ApiClient.JSON_DEFAULT.encodeToString(WidgetConfig.serializer(), textCfgFull)
        assertTrue("x" in Json.parseToJsonElement(jsonEncodeDefaults.encodeToString(TextWidgetConfig.serializer(), textCfgMin)).jsonObject)
        assertEquals(textCfgFull, ApiClient.JSON_DEFAULT.decodeFromString(WidgetConfig.serializer(), textEnc))
        assertEquals(
            TextWidgetConfig(content = "Hi"),
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetConfig.serializer(),
                buildJsonObject { put("content", JsonPrimitive("Hi")) }.toString()
            )
        )
        assertEquals(textCfgMin, ApiClient.JSON_DEFAULT.decodeFromString(TextWidgetConfig.serializer(), "{}"))

        val inSqlMin: WidgetIn = WidgetIn.Sql(title = "SQL", config = SqlConfig(query = "SELECT 1"))
        val inSqlFull: WidgetIn = WidgetIn.Sql(title = "SQL", subtitle = "S", type = "SQL", visualization = "bar_chart", config = SqlConfig(query = "SELECT 1"))
        val inHttpMin: WidgetIn = WidgetIn.Http(title = "HTTP", config = HttpConfig(url = "https://x.org"))
        val inHttpFull: WidgetIn = WidgetIn.Http(title = "HTTP", subtitle = "H", type = "HTTP", visualization = "metric", config = HttpConfig(url = "https://x.org"))
        val inTextMin: WidgetIn = WidgetIn.Text(title = "TEXT", config = TextConfig(content = "Body"))
        val inTextFull: WidgetIn = WidgetIn.Text(title = "TEXT", subtitle = "T", type = "TEXT", visualization = "markdown", config = TextConfig(content = "Body"))
        for (variant in listOf(inSqlMin, inSqlFull, inHttpMin, inHttpFull, inTextMin, inTextFull)) {
            val raw = ApiClient.JSON_DEFAULT.encodeToString(WidgetIn.serializer(), variant)
            assertEquals(variant, ApiClient.JSON_DEFAULT.decodeFromString(WidgetIn.serializer(), raw))
            assertTrue(variant.title.isNotEmpty() && variant.type.isNotEmpty() && variant.visualization.isNotEmpty())
        }
        assertEquals(
            inSqlMin,
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetIn.serializer(),
                buildJsonObject {
                    put("type", JsonPrimitive("SQL"))
                    put("title", JsonPrimitive("SQL"))
                    put("config", buildJsonObject { put("query", JsonPrimitive("SELECT 1")) })
                }.toString()
            )
        )
        assertEquals(
            inHttpMin,
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetIn.serializer(),
                buildJsonObject {
                    put("type", JsonPrimitive("HTTP"))
                    put("title", JsonPrimitive("HTTP"))
                    put("config", buildJsonObject { put("url", JsonPrimitive("https://x.org")) })
                }.toString()
            )
        )
        assertEquals(
            inTextMin,
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetIn.serializer(),
                buildJsonObject {
                    put("type", JsonPrimitive("TEXT"))
                    put("title", JsonPrimitive("TEXT"))
                    put("config", buildJsonObject { put("content", JsonPrimitive("Body")) })
                }.toString()
            )
        )
        assertEquals(
            inSqlMin,
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetIn.serializer(),
                buildJsonObject {
                    put("title", JsonPrimitive("SQL"))
                    put("config", buildJsonObject { put("query", JsonPrimitive("SELECT 1")) })
                }.toString()
            )
        )
        assertTrue(
            runCatching {
                ApiClient.JSON_DEFAULT.decodeFromString(
                    WidgetIn.serializer(),
                    buildJsonObject {
                        put("type", buildJsonObject {})
                        put("title", JsonPrimitive("SQL"))
                        put("config", buildJsonObject { put("query", JsonPrimitive("SELECT 1")) })
                    }.toString()
                )
            }.isFailure
        )

        val exSqlMin = WidgetExecutionPayload.SqlExecutionPayload()
        val exSqlFull = WidgetExecutionPayload.SqlExecutionPayload(
            data = listOf(mapOf("c" to JsonPrimitive(1))), columns = listOf("c"),
            error = "warn", generatedSql = "SELECT 1", processorUsed = "SQL", naturalText = "one"
        )
        val exHttpMin = WidgetExecutionPayload.HttpExecutionPayload()
        val exHttpFull = WidgetExecutionPayload.HttpExecutionPayload(
            status = 201, data = JsonPrimitive("ok"), error = "none"
        )
        val exTextMin = WidgetExecutionPayload.TextExecutionPayload()
        val exTextFull = WidgetExecutionPayload.TextExecutionPayload(
            status = "custom", data = JsonPrimitive("md"), error = "none"
        )
        val exErrMin = WidgetExecutionPayload.ErrorExecutionPayload(error = "min-err")
        val exErrFull = WidgetExecutionPayload.ErrorExecutionPayload(
            error = "boom", data = JsonPrimitive("d"), columns = listOf("c"),
            generatedSql = "SELECT 0", processorUsed = "SQL", naturalText = "bad"
        )
        for (payload in listOf(exSqlMin, exSqlFull, exHttpMin, exHttpFull, exTextMin, exTextFull, exErrMin, exErrFull)) {
            val encoded = ApiClient.JSON_DEFAULT.encodeToString(WidgetExecutionPayload.serializer(), payload)
            val encodedDef = jsonEncodeDefaults.encodeToString(WidgetExecutionPayload.serializer(), payload)
            assertEquals(payload, ApiClient.JSON_DEFAULT.decodeFromString(WidgetExecutionPayload.serializer(), encoded))
            assertEquals(payload, ApiClient.JSON_DEFAULT.decodeFromString(WidgetExecutionPayload.serializer(), encodedDef))
            assertTrue(payload.toJsonElement().jsonObject.isNotEmpty())
        }
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject { put("type", JsonPrimitive("text")) }.toString()
            ) is WidgetExecutionPayload.TextExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject { put("error", JsonPrimitive("")) }.toString()
            ) is WidgetExecutionPayload.SqlExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject { put("error", JsonPrimitive(500)) }.toString()
            ) is WidgetExecutionPayload.SqlExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject {
                    put("status", JsonPrimitive(200))
                    put("columns", kotlinx.serialization.json.JsonArray(emptyList()))
                }.toString()
            ) is WidgetExecutionPayload.SqlExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject {
                    put("error", JsonPrimitive("partial"))
                    put("data", kotlinx.serialization.json.JsonArray(emptyList()))
                }.toString()
            ) is WidgetExecutionPayload.SqlExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject {
                    put("error", JsonPrimitive("http-err"))
                    put("status", JsonPrimitive(502))
                }.toString()
            ) is WidgetExecutionPayload.HttpExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject { put("columns", kotlinx.serialization.json.JsonArray(emptyList())) }.toString()
            ) is WidgetExecutionPayload.SqlExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject { put("status", JsonPrimitive(200)) }.toString()
            ) is WidgetExecutionPayload.HttpExecutionPayload
        )
        assertTrue(
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                buildJsonObject { put("error", JsonPrimitive("timeout")) }.toString()
            ) is WidgetExecutionPayload.ErrorExecutionPayload
        )
    }
}

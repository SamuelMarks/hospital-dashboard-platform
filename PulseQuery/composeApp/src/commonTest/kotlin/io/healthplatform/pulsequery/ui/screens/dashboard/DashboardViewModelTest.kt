/**
 * Unit tests for [DashboardViewModel] dashboard CRUD, widget execution, offline cache fallback, and undo/redo history.
 */
package io.healthplatform.pulsequery.ui.screens.dashboard

import io.healthplatform.pulsequery.api.apis.DashboardsApi
import io.healthplatform.pulsequery.api.apis.ExecutionApi
import io.healthplatform.pulsequery.api.models.DashboardResponse
import io.healthplatform.pulsequery.api.models.HttpConfig
import io.healthplatform.pulsequery.api.models.HttpWidgetConfig
import io.healthplatform.pulsequery.api.models.SqlWidgetConfig
import io.healthplatform.pulsequery.api.models.TextWidgetConfig
import io.healthplatform.pulsequery.api.models.WidgetIn
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.awaitIdle
import io.healthplatform.pulsequery.createUnconfinedMockEngine
import io.healthplatform.pulsequery.database.WidgetCacheStorage
import io.healthplatform.pulsequery.di.AppContainer
import io.healthplatform.pulsequery.network.DashboardWebSocketRepository
import io.healthplatform.pulsequery.network.NetworkHealthRepository
import io.healthplatform.pulsequery.network.QueryCartRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Comprehensive unit tests for [DashboardViewModel], [DashboardUiState], and [WidgetRenderState].
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    /** Initializes isolated test state and mock dependencies before each `DashboardViewModelTest` case. */
    @BeforeTest
    fun setUp() {
        AppContainer.resetForTest()
        AppContainer.currentBaseUrl = "http://localhost"
    }

    /** Resets singleton containers and coroutine dispatchers after each `DashboardViewModelTest` case. */
    @AfterTest
    fun tearDown() {
        AppContainer.resetForTest()
    }

    /**
     * Executes create client.
     *
     * @param engine Ktor [HttpClientEngine] transport backing the mock HTTP client.
     * @return Configured mock [HttpClient].
     */
    private fun createClient(engine: MockEngine): HttpClient = HttpClient(engine) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true; isLenient = true })
        }
    }

    /** Canned JSON payload fixture representing dashboard json. */
    private val dashboardJson = """
        [
            {
                "id": "d-1",
                "name": "Executive",
                "owner_id": "u-1",
                "permission_level": "OWNER",
                "widgets": [
                    {
                        "id": "w-sql",
                        "dashboard_id": "d-1",
                        "title": "SQL Chart",
                        "type": "SQL",
                        "visualization": "bar_chart",
                        "config": {"query": "SELECT dept, cnt FROM t", "xKey": "dept", "yKey": "cnt"}
                    },
                    {
                        "id": "w-text",
                        "dashboard_id": "d-1",
                        "title": "Notes",
                        "type": "TEXT",
                        "visualization": "markdown",
                        "config": {"content": "Hello markdown"}
                    }
                ]
            }
        ]
    """.trimIndent()

    /** Canned JSON payload fixture representing refresh json. */
    private val refreshJson = """
        {
            "w-sql": {
                "data": [
                    {"dept": "ICU", "cnt": 12.5}
                ],
                "columns": ["dept", "cnt"],
                "error": null
            }
        }
    """.trimIndent()

    /** Verifies state and render models. */
    @Test
    fun testStateAndRenderModels() {
        val render = WidgetRenderState(
            data = listOf("ICU" to 10f),
            tableColumns = listOf("unit"),
            tableRows = listOf(listOf("ICU")),
            textContent = "md",
            errorMessage = "err"
        )
        assertEquals(1, render.data.size)
        assertEquals(listOf("unit"), render.tableColumns)
        assertEquals(1, render.tableRows.size)
        assertEquals("md", render.textContent)
        assertEquals("err", render.errorMessage)

        val uiState = DashboardUiState(
            dashboards = emptyList(),
            activeDashboard = null,
            widgetDataMap = mapOf("w1" to render),
            isLoading = false,
            errorMessage = "e",
            filterDepartment = "ICU",
            filterTimeRange = "7d",
            isOfflineSnapshot = true
        )
        assertTrue(uiState.dashboards.isEmpty())
        assertNull(uiState.activeDashboard)
        assertEquals(1, uiState.widgetDataMap.size)
        assertFalse(uiState.isLoading)
        assertEquals("e", uiState.errorMessage)
        assertEquals("ICU", uiState.filterDepartment)
        assertEquals("7d", uiState.filterTimeRange)
        assertTrue(uiState.isOfflineSnapshot)
    }

    /** Verifies load dashboards refresh filters and collaborators. */
    @Test
    fun testLoadDashboardsRefreshFiltersAndCollaborators() = io.healthplatform.pulsequery.runAsyncTest {
        val cache = WidgetCacheStorage()
        var lastRefreshBody: String? = null
        val engine = createUnconfinedMockEngine { req ->
            when {
                req.url.encodedPath.endsWith("/refresh") -> {
                    lastRefreshBody = req.body.toString()
                    respond(
                        content = refreshJson,
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
                else -> respond(
                    content = dashboardJson,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        AppContainer.setHttpClientForTest(createClient(engine))
        AppContainer.widgetCacheStorage = cache

        val vm = DashboardViewModel(scope = this, dependencies = AppContainer)
        assertTrue(vm.collaborators.value.isEmpty())
        assertTrue(vm.cartItems.value.isEmpty())

        vm.loadDashboards()
        awaitIdle()
        assertEquals(1, vm.state.value.dashboards.size)
        assertEquals("d-1", vm.state.value.activeDashboard?.id)
        assertEquals("Hello markdown", vm.state.value.widgetDataMap["w-text"]?.textContent)
        assertEquals(listOf("ICU" to 12.5f), vm.state.value.widgetDataMap["w-sql"]?.data)
        assertEquals(1, cache.getCachedWidgets("d-1").size)

        // Reloading when activeDashboard is already set preserves activeDashboard
        vm.loadDashboards()
        awaitIdle()
        assertEquals("d-1", vm.state.value.activeDashboard?.id)

        // updateFilters & resetFilters
        vm.updateFilters("Cardiology", "24h")
        awaitIdle()
        assertEquals("Cardiology", vm.state.value.filterDepartment)
        assertEquals("24h", vm.state.value.filterTimeRange)
        assertNotNull(lastRefreshBody)

        vm.updateFilters("  ", "  ")
        awaitIdle()

        vm.resetFilters()
        awaitIdle()
        assertNull(vm.state.value.filterDepartment)
        assertNull(vm.state.value.filterTimeRange)

        // selectDashboard
        val active = assertNotNull(vm.state.value.activeDashboard)
        vm.selectDashboard(active)
        awaitIdle()

        // Encrypted cache write failure surfaces errorMessage without dropping widget payload
        val failingCache = WidgetCacheStorage(
            database = null,
            vault = object : io.healthplatform.pulsequery.database.PlatformVaultProvider {
                /** Simulates a master key retrieval failure. */
                override fun getOrCreateMasterKeyResult(): Result<ByteArray> =
                    Result.failure(io.healthplatform.pulsequery.core.error.PulseQueryError.Storage.WriteFailure("w-sql", "vault"))

                /** Simulates an envelope encryption failure. */
                override fun encryptValueResult(contextKey: String, plaintext: String): Result<String> =
                    Result.failure(io.healthplatform.pulsequery.core.error.PulseQueryError.Storage.WriteFailure(contextKey, "vault"))

                /** Simulates an envelope decryption failure. */
                override fun decryptValueResult(contextKey: String, ciphertext: String): Result<String> =
                    Result.failure(io.healthplatform.pulsequery.core.error.PulseQueryError.Storage.WriteFailure(contextKey, "vault"))
            }
        )
        val vmCacheFail = DashboardViewModel(
            scope = this,
            dependencies = AppContainer,
            widgetCacheProvider = { failingCache }
        )
        vmCacheFail.loadDashboards()
        awaitIdle()
        assertNotNull(vmCacheFail.state.value.errorMessage)
        assertEquals(listOf("ICU" to 12.5f), vmCacheFail.state.value.widgetDataMap["w-sql"]?.data)

        vm.onCleared()
    }

    /** Verifies load dashboards empty and text only dashboard. */
    @Test
    fun testLoadDashboardsEmptyAndTextOnlyDashboard() = io.healthplatform.pulsequery.runAsyncTest {
        var returnEmptyList = true
        val textOnlyDashboardJson = """
            [
                {
                    "id": "d-text",
                    "name": "Text Only",
                    "owner_id": "u-1",
                    "widgets": [
                        {
                            "id": "w-t1",
                            "dashboard_id": "d-text",
                            "title": "T1",
                            "type": "TEXT",
                            "visualization": "markdown",
                            "config": {"text": "Fallback text field"}
                        },
                        {
                            "id": "w-t2",
                            "dashboard_id": "d-text",
                            "title": "T2",
                            "type": "TEXT",
                            "visualization": "markdown",
                            "config": {}
                        }
                    ]
                }
            ]
        """.trimIndent()

        val engine = createUnconfinedMockEngine {
            respond(
                content = if (returnEmptyList) "[]" else textOnlyDashboardJson,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val client = createClient(engine)
        val vm = DashboardViewModel(
            scope = this,
            dependencies = AppContainer,
            dashboardsApi = DashboardsApi(baseUrl = "http://localhost", httpClient = client),
            executionApi = ExecutionApi(baseUrl = "http://localhost", httpClient = client)
        )

        // Empty dashboard list -> activeDashboard is null, updateFilters is no-op
        vm.loadDashboards()
        awaitIdle()
        assertNull(vm.state.value.activeDashboard)
        assertTrue(vm.state.value.widgetDataMap.isEmpty())
        vm.updateFilters("ICU", "7d")
        awaitIdle()

        // Text-only dashboard -> skips execution API call and populates textMap
        returnEmptyList = false
        vm.loadDashboards()
        awaitIdle()
        assertEquals("Fallback text field", vm.state.value.widgetDataMap["w-t1"]?.textContent)
        assertEquals("", vm.state.value.widgetDataMap["w-t2"]?.textContent)
    }

    /** Verifies offline cache fallbacks on load and refresh failures. */
    @Test
    fun testOfflineCacheFallbacksOnLoadAndRefreshFailures() = io.healthplatform.pulsequery.runAsyncTest {
        val cache = WidgetCacheStorage()
        var failList = false
        var failRefresh = false
        val engine = createUnconfinedMockEngine { req ->
            if (req.url.encodedPath.endsWith("/refresh")) {
                if (failRefresh) throw IllegalStateException("Refresh failed")
                respond(
                    content = """{}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            } else {
                if (failList) throw IllegalStateException("List failed")
                respond(
                    content = dashboardJson,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val client = createClient(engine)
        val vm = DashboardViewModel(
            scope = this,
            dependencies = AppContainer,
            dashboardsApi = DashboardsApi(baseUrl = "http://localhost", httpClient = client),
            executionApi = ExecutionApi(baseUrl = "http://localhost", httpClient = client),
            widgetCacheProvider = { cache }
        )

        // First load when payloadMap has no entry for w-sql -> returns empty WidgetRenderState()
        vm.loadDashboards()
        awaitIdle()
        assertEquals(WidgetRenderState(), vm.state.value.widgetDataMap["w-sql"])

        // Select a dashboard whose widgets list is null
        vm.selectDashboard(DashboardResponse(id = "d-null-widgets", name = "NullW", ownerId = "u-1", widgets = null))
        awaitIdle()

        // Restore d-1 as active dashboard
        failRefresh = false
        vm.loadDashboards()
        awaitIdle()

        // Refresh failure when cache is empty -> populates errorMessage on WidgetRenderState
        failRefresh = true
        vm.selectDashboard(assertNotNull(vm.state.value.activeDashboard))
        awaitIdle()
        assertEquals("Refresh failed", vm.state.value.widgetDataMap["w-sql"]?.errorMessage)

        // Refresh failure with null exception message when cache is empty
        val engineRefreshNull = createUnconfinedMockEngine { req ->
            if (req.url.encodedPath.endsWith("/refresh")) throw RuntimeException()
            respond(
                content = dashboardJson,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val clientNull = createClient(engineRefreshNull)
        val vmNull = DashboardViewModel(
            scope = this,
            dependencies = AppContainer,
            dashboardsApi = DashboardsApi(baseUrl = "http://localhost", httpClient = clientNull),
            executionApi = ExecutionApi(baseUrl = "http://localhost", httpClient = clientNull),
            widgetCacheProvider = { null }
        )
        vmNull.loadDashboards()
        awaitIdle()
        assertEquals("Failed to load data", vmNull.state.value.widgetDataMap["w-sql"]?.errorMessage)

        // Now populate cache (including valid JSON, invalid JSON, and another widget so cached list is non-empty when w-sql is absent)
        cache.cacheWidget("w-sql", "d-1", """{"data":[{"dept":"ER","cnt":5}]}""")
        vm.selectDashboard(assertNotNull(vm.state.value.activeDashboard))
        awaitIdle()
        assertTrue(vm.state.value.isOfflineSnapshot)
        assertEquals(listOf("ER" to 5f), vm.state.value.widgetDataMap["w-sql"]?.data)

        // List failure when activeDashboard is set and cache is non-empty -> restores from cache
        failList = true
        vm.loadDashboards()
        awaitIdle()
        assertTrue(vm.state.value.isOfflineSnapshot)
        assertNull(vm.state.value.errorMessage)

        // List failure when activeDashboard has widgets = null and cache is non-empty
        vm.selectDashboard(DashboardResponse(id = "d-1", name = "Exec", ownerId = "u-1", widgets = null))
        awaitIdle()
        vm.loadDashboards()
        awaitIdle()
        assertTrue(vm.state.value.isOfflineSnapshot)

        // Restore activeDashboard with widgets, then test invalid JSON in cache and missing widget in cache
        failList = false
        failRefresh = false
        vm.loadDashboards()
        awaitIdle()
        failList = true
        cache.cacheWidget("w-sql", "d-1", "NOT_JSON")
        vm.loadDashboards()
        awaitIdle()
        assertEquals(WidgetRenderState(), vm.state.value.widgetDataMap["w-sql"])

        // When cache has a different widget ID for d-1 so cached is non-empty, but w-sql is absent from cachedJsonByWidgetId
        cache.clearDashboardWidgets("d-1")
        cache.cacheWidget("w-other", "d-1", """{"data":[]}""")
        vm.loadDashboards()
        awaitIdle()
        assertEquals(WidgetRenderState(), vm.state.value.widgetDataMap["w-sql"])

        // List failure when widgetCacheProvider returns null while activeDashboard is non-null
        val vmNullCacheWithActive = DashboardViewModel(
            scope = this,
            dependencies = AppContainer,
            dashboardsApi = DashboardsApi(baseUrl = "http://localhost", httpClient = client),
            executionApi = ExecutionApi(baseUrl = "http://localhost", httpClient = client),
            widgetCacheProvider = { null }
        )
        failList = false
        vmNullCacheWithActive.loadDashboards()
        awaitIdle()
        failList = true
        vmNullCacheWithActive.loadDashboards()
        awaitIdle()
        assertEquals("Failed to load dashboards: List failed", vmNullCacheWithActive.state.value.errorMessage)
        // Also call retryHealthAndLoad on vmNullCacheWithActive (uses default AppContainer.networkHealthRepository)
        vmNullCacheWithActive.retryHealthAndLoad()
        awaitIdle()

        // List failure when cache is empty -> sets top-level errorMessage
        cache.clearDashboardWidgets("d-1")
        vm.loadDashboards()
        awaitIdle()
        assertEquals("Failed to load dashboards: List failed", vm.state.value.errorMessage)

        // List failure when activeDashboard is null and error.message is null
        vmNull.selectDashboard(DashboardResponse(id = "d-none", name = "N", ownerId = "u-1", widgets = null))
        awaitIdle()
        val vmNoActive = DashboardViewModel(
            scope = this,
            dependencies = AppContainer,
            dashboardsApi = DashboardsApi(
                baseUrl = "http://localhost",
                httpClient = createClient(createUnconfinedMockEngine { throw RuntimeException() })
            ),
            widgetCacheProvider = { null }
        )
        vmNoActive.loadDashboards()
        awaitIdle()
        assertEquals("Failed to load dashboards: Unknown error", vmNoActive.state.value.errorMessage)
    }

    /** Verifies parse widget execution element all branches. */
    @Test
    fun testParseWidgetExecutionElementAllBranches() = io.healthplatform.pulsequery.runAsyncTest {
        val vm = DashboardViewModel(scope = this, dependencies = AppContainer)
        val widgetNoKeys = WidgetResponse(
            id = "w-1",
            dashboardId = "d-1",
            title = "Chart",
            type = "SQL",
            visualization = "bar_chart",
            config = SqlWidgetConfig()
        )

        // Non-JsonObject element
        assertEquals(WidgetRenderState(), vm.parseWidgetExecutionElement(widgetNoKeys, JsonNull))

        // Error primitive: non-primitive error and non-array data
        val nonPrimErrObj = Json.parseToJsonElement("""{"error": {}, "data": "not-an-array"}""")
        assertEquals(WidgetRenderState(), vm.parseWidgetExecutionElement(widgetNoKeys, nonPrimErrObj))

        // Error primitive: non-blank string
        val errObj = Json.parseToJsonElement("""{"error": "Query timeout"}""")
        assertEquals("Query timeout", vm.parseWidgetExecutionElement(widgetNoKeys, errObj).errorMessage)

        // Error primitive: blank string and non-string primitive
        val blankErrObj = Json.parseToJsonElement("""{"error": "   ", "data": []}""")
        assertEquals(WidgetRenderState(), vm.parseWidgetExecutionElement(widgetNoKeys, blankErrObj))
        val numErrObj = Json.parseToJsonElement("""{"error": 123}""")
        assertEquals(WidgetRenderState(), vm.parseWidgetExecutionElement(widgetNoKeys, numErrObj))

        // Data array with single column, missing/non-numeric/non-primitive values, and configured keys not in cols
        val widgetUnmatchedKeys = widgetNoKeys.copy(
            config = SqlWidgetConfig(
                xKey = "missing_x",
                yKey = "   "
            )
        )
        val singleColObj = Json.parseToJsonElement("""{"data": [{"only_col": "val"}, {"only_col": null}, {"only_col": {}}]}""")
        val singleParsed = vm.parseWidgetExecutionElement(widgetUnmatchedKeys, singleColObj)
        assertEquals(listOf("only_col"), singleParsed.tableColumns)
        assertEquals(3, singleParsed.data.size)

        // Empty JsonObject row in data array (cols is empty)
        val emptyRowObj = Json.parseToJsonElement("""{"data": [{}]}""")
        val emptyRowParsed = vm.parseWidgetExecutionElement(widgetNoKeys, emptyRowObj)
        assertEquals(listOf("Unknown" to 0f), emptyRowParsed.data)
        val emptyRowWithConfig = vm.parseWidgetExecutionElement(widgetUnmatchedKeys, emptyRowObj)
        assertEquals(listOf("Unknown" to 0f), emptyRowWithConfig.data)

        // Multi-column result where column 1 is a string and column 2 is numeric (e.g., Throughput Velocity)
        val multiColObj = Json.parseToJsonElement(
            """{"data": [{"activity_date": "2077-09-03", "Location": "PCU_Mixed_D", "total_churn": 437}]}"""
        )
        val multiColParsed = vm.parseWidgetExecutionElement(widgetNoKeys, multiColObj)
        assertEquals(listOf("2077-09-03" to 437f), multiColParsed.data)

        // Multi-column result where column 1 is a non-JsonPrimitive object and column 2 is numeric
        val nonPrimColObj = Json.parseToJsonElement(
            """{"data": [{"c1": "a", "c2": {}, "c3": 99}]}"""
        )
        val nonPrimColParsed = vm.parseWidgetExecutionElement(widgetNoKeys, nonPrimColObj)
        assertEquals(listOf("a" to 99f), nonPrimColParsed.data)

        // Multi-column result where all remaining columns are non-numeric strings
        val allStringColsObj = Json.parseToJsonElement(
            """{"data": [{"c1": "a", "c2": "b", "c3": "c"}]}"""
        )
        val allStringParsed = vm.parseWidgetExecutionElement(widgetNoKeys, allStringColsObj)
        assertEquals(listOf("a" to 0f), allStringParsed.data)
    }

    /** Verifies create delete dashboard delete widget undo redo and reorder. */
    @Test
    fun testCreateDeleteDashboardDeleteWidgetUndoRedoAndReorder() = io.healthplatform.pulsequery.runAsyncTest {
        var failDeleteWidget = false
        var failCreateWidget = false
        var failReorder = false
        val engine = createUnconfinedMockEngine { req ->
            when {
                req.method == HttpMethod.Post && req.url.encodedPath.trimEnd('/').endsWith("/dashboards") -> respond(
                    content = """{"id":"d-2","name":"New","owner_id":"u-1","widgets":[]}""",
                    status = HttpStatusCode.Created,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                req.method == HttpMethod.Delete && req.url.encodedPath.contains("/dashboards/d-") -> respond(
                    content = "",
                    status = HttpStatusCode.NoContent
                )
                req.method == HttpMethod.Delete && req.url.encodedPath.contains("/widgets/") -> {
                    if (failDeleteWidget) throw IllegalStateException("Delete widget err")
                    respond(content = "", status = HttpStatusCode.NoContent)
                }
                req.method == HttpMethod.Post && req.url.encodedPath.endsWith("/widgets") -> {
                    if (failCreateWidget) throw IllegalStateException("Restore widget err")
                    respond(
                        content = """{"id":"w-restored","dashboard_id":"d-1","title":"Restored","type":"SQL","visualization":"table","config":{}}""",
                        status = HttpStatusCode.Created,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
                req.method == HttpMethod.Post && req.url.encodedPath.endsWith("/reorder") -> {
                    if (failReorder) throw IllegalStateException("Reorder failed")
                    respond(
                        content = dashboardJson.trimStart('[').trimEnd(']'),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
                req.url.encodedPath.endsWith("/refresh") -> respond(
                    content = refreshJson,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                else -> respond(
                    content = dashboardJson,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val client = createClient(engine)
        val wsRepo = DashboardWebSocketRepository(httpClient = client, coroutineScope = this)
        val healthRepo = NetworkHealthRepository(systemApi = AppContainer.systemApi, scope = this)
        val vm = DashboardViewModel(
            scope = this,
            dependencies = AppContainer,
            dashboardsApi = DashboardsApi(baseUrl = "http://localhost", httpClient = client),
            executionApi = ExecutionApi(baseUrl = "http://localhost", httpClient = client),
            webSocketRepository = wsRepo,
            networkHealthRepository = healthRepo,
            queryCartRepository = QueryCartRepository()
        )

        // observeRemoteWidgetUpdates triggers loadDashboards
        val obsJob = launch { vm.observeRemoteWidgetUpdates() }
        kotlinx.coroutines.yield()
        wsRepo.onRemoteWidgetUpdate("w-sql")
        kotlinx.coroutines.yield()
        awaitIdle(excludeJob = obsJob)
        assertEquals("d-1", vm.state.value.activeDashboard?.id)

        // createDashboard blank and valid
        vm.createDashboard("   ")
        vm.createDashboard("New Dashboard")
        awaitIdle(excludeJob = obsJob)

        // deleteDashboard (both String and DashboardId value class overloads)
        vm.deleteDashboard("d-1")
        awaitIdle(excludeJob = obsJob)
        vm.deleteDashboard(io.healthplatform.pulsequery.core.model.DashboardId("d-1"))
        awaitIdle(excludeJob = obsJob)

        // buildWidgetInFromResponse for TEXT, HTTP, and SQL variants (plus extractConfigString overloads)
        val textW1 = WidgetResponse("T", "TEXT", "markdown", TextWidgetConfig(content = "c"), "w1", "d1")
        val textW2 = WidgetResponse("T", "TEXT", "markdown", TextWidgetConfig(content = "t"), "w2", "d1")
        val textW3 = WidgetResponse("T", "TEXT", "markdown", TextWidgetConfig(), "w3", "d1")
        val textW4 = WidgetResponse("T", "TEXT", "markdown", SqlWidgetConfig(), "w3b", "d1")
        assertNull(extractConfigString(buildJsonObject { put("content", JsonObject(emptyMap())) }, "content"))
        assertNull(extractConfigString(TextWidgetConfig(), "unknown_custom_key"))
        assertTrue(vm.buildWidgetInFromResponse(textW1) is WidgetIn.Text)
        assertTrue(vm.buildWidgetInFromResponse(textW2) is WidgetIn.Text)
        assertTrue(vm.buildWidgetInFromResponse(textW3) is WidgetIn.Text)
        assertTrue(vm.buildWidgetInFromResponse(textW4) is WidgetIn.Text)

        val httpW1 = WidgetResponse(
            "H",
            "HTTP",
            "table",
            HttpWidgetConfig(url = "https://api", method = "POST", xKey = "x", yKey = "y"),
            "w4",
            "d1"
        )
        val httpW2 = WidgetResponse("H", "HTTP", "table", HttpWidgetConfig(method = "UNKNOWN"), "w5", "d1")
        val httpW3 = WidgetResponse("H", "HTTP", "table", SqlWidgetConfig(), "w5b", "d1")
        assertEquals("x", extractConfigString(httpW1.config, "xKey"))
        assertEquals("y", extractConfigString(httpW1.config, "yKey"))
        assertEquals(HttpConfig.Method.POST, (vm.buildWidgetInFromResponse(httpW1) as WidgetIn.Http).config.method)
        assertEquals(HttpConfig.Method.GET, (vm.buildWidgetInFromResponse(httpW2) as WidgetIn.Http).config.method)
        assertEquals(HttpConfig.Method.GET, (vm.buildWidgetInFromResponse(httpW3) as WidgetIn.Http).config.method)

        val sqlW1 = WidgetResponse("S", "SQL", "table", SqlWidgetConfig(query = "SELECT 2"), "w6", "d1")
        val sqlW2 = WidgetResponse("S", "SQL", "table", SqlWidgetConfig(query = null), "w7", "d1")
        val sqlW3 = WidgetResponse("S", "SQL", "table", TextWidgetConfig(), "w7b", "d1")
        assertEquals("SELECT 2", (vm.buildWidgetInFromResponse(sqlW1) as WidgetIn.Sql).config.query)
        assertEquals("SELECT 1", (vm.buildWidgetInFromResponse(sqlW2) as WidgetIn.Sql).config.query)
        assertEquals("SELECT 1", (vm.buildWidgetInFromResponse(sqlW3) as WidgetIn.Sql).config.query)

        val jsonSer = Json { ignoreUnknownKeys = true }
        val decodedText = jsonSer.decodeFromString<WidgetIn>("""{"type":"TEXT","title":"T","visualization":"markdown","config":{"content":"hi"}}""")
        val decodedHttp = jsonSer.decodeFromString<WidgetIn>("""{"type":"HTTP","title":"H","visualization":"table","config":{"url":"https://api"}}""")
        val decodedSql = jsonSer.decodeFromString<WidgetIn>("""{"type":"SQL","title":"S","visualization":"table","config":{"query":"SELECT 1"}}""")
        val decodedNoType = jsonSer.decodeFromString<WidgetIn>("""{"title":"S","visualization":"table","config":{"query":"SELECT 1"}}""")
        assertTrue(decodedText is WidgetIn.Text)
        assertTrue(decodedHttp is WidgetIn.Http)
        assertTrue(decodedSql is WidgetIn.Sql)
        assertTrue(decodedNoType is WidgetIn.Sql)

        // deleteWidgetWithUndo, undo, redo
        vm.deleteWidgetWithUndo(sqlW1)
        awaitIdle(excludeJob = obsJob)
        vm.undo()
        awaitIdle(excludeJob = obsJob)
        vm.redo()
        awaitIdle(excludeJob = obsJob)

        // Undo failure
        failCreateWidget = true
        vm.undo()
        awaitIdle(excludeJob = obsJob)
        assertEquals("Failed to restore widget: Restore widget err", vm.state.value.errorMessage)

        // Delete widget failure (with message and null message)
        failDeleteWidget = true
        vm.deleteWidgetWithUndo(sqlW1)
        awaitIdle(excludeJob = obsJob)
        assertEquals("Failed to delete widget: Delete widget err", vm.state.value.errorMessage)

        // reorderWidget: valid indices, out-of-bounds indices, and failure
        vm.reorderWidget(-1, 0)
        vm.reorderWidget(99, 0)
        vm.reorderWidget(0, -1)
        vm.reorderWidget(0, 99)
        vm.reorderWidget(0, 1)
        awaitIdle(excludeJob = obsJob)

        failReorder = true
        vm.reorderWidget(0, 1)
        awaitIdle(excludeJob = obsJob)
        assertEquals("Failed to persist widget order: Reorder failed", vm.state.value.errorMessage)

        // reorderWidget when activeDashboard is null or widgets is null
        vm.selectDashboard(DashboardResponse(id = "d-null-w", name = "NoW", ownerId = "u-1", widgets = null))
        awaitIdle(excludeJob = obsJob)
        vm.reorderWidget(0, 1)

        // retryHealthAndLoad
        vm.retryHealthAndLoad()
        awaitIdle(excludeJob = obsJob)

        obsJob.cancel()
        wsRepo.disconnect()
    }

    /** Verifies create and delete dashboard and widget failures. */
    @Test
    fun testCreateAndDeleteDashboardAndWidgetFailures() = io.healthplatform.pulsequery.runAsyncTest {
        var errMsg: String? = "Server error"
        val failClient = createClient(createUnconfinedMockEngine { throw RuntimeException(errMsg) })
        val vm = DashboardViewModel(
            scope = this,
            dependencies = AppContainer,
            dashboardsApi = DashboardsApi(baseUrl = "http://localhost", httpClient = failClient)
        )

        vm.createDashboard("D1")
        awaitIdle()
        assertEquals("Failed to create dashboard: Server error", vm.state.value.errorMessage)

        vm.deleteDashboard("d-1")
        awaitIdle()
        assertEquals("Failed to delete dashboard: Server error", vm.state.value.errorMessage)

        errMsg = null
        vm.createDashboard("D1")
        awaitIdle()
        assertEquals("Failed to create dashboard: Unknown error", vm.state.value.errorMessage)

        vm.deleteDashboard("d-1")
        awaitIdle()
        assertEquals("Failed to delete dashboard: Unknown error", vm.state.value.errorMessage)

        val w = WidgetResponse("S", "SQL", "table", SqlWidgetConfig(), "w1", "d1")
        vm.deleteWidgetWithUndo(w)
        awaitIdle()
        assertEquals("Failed to delete widget: Unknown error", vm.state.value.errorMessage)

        vm.reorderWidget(0, 1)
    }

    /** Verifies execute widget natural text branches. */
    @Test
    fun testExecuteWidgetNaturalTextBranches() = io.healthplatform.pulsequery.runAsyncTest {
        var failRefreshWidget = false
        var omitWidgetPayload = false
        val engine = createUnconfinedMockEngine { req ->
            when {
                req.url.encodedPath.contains("/widgets/") && req.url.encodedPath.endsWith("/refresh") -> {
                    if (failRefreshWidget) throw IllegalStateException("LLM error")
                    val body = if (omitWidgetPayload) {
                        "{}"
                    } else {
                        """{"w-sql":{"data":[{"dept":"ICU","cnt":99}],"columns":["dept","cnt"],"generated_sql":"SELECT 'ICU' AS dept, 99 AS cnt","processor_used":"ollama:llama3","natural_text":"Show ICU"}}"""
                    }
                    respond(
                        content = body,
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
                req.url.encodedPath.endsWith("/refresh") -> respond(
                    content = refreshJson,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                else -> respond(
                    content = dashboardJson,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val client = createClient(engine)
        val vm = DashboardViewModel(
            scope = this,
            dependencies = AppContainer,
            dashboardsApi = DashboardsApi(baseUrl = "http://localhost", httpClient = client),
            executionApi = ExecutionApi(baseUrl = "http://localhost", httpClient = client)
        )

        // Guard when activeDashboard is null
        vm.executeWidgetNaturalText("w-sql", "Show ICU")

        // Guard when activeDashboard has widgets = null
        vm.selectDashboard(DashboardResponse(id = "d-nw", name = "NW", ownerId = "u-1", widgets = null))
        awaitIdle()
        vm.executeWidgetNaturalText("w-sql", "Show ICU")

        vm.loadDashboards()
        awaitIdle()

        // Guard when widgetId not found or blank text
        vm.executeWidgetNaturalText("missing-id", "Show ICU")
        vm.executeWidgetNaturalText("w-sql", "   ")

        // Also test when widgetId is not in widgetDataMap initially (by clearing map via a widget with no initial data)
        val nlWidgetConfigured = WidgetResponse(
            id = "w-nl-cfg",
            dashboardId = "d-1",
            title = "NL Cfg",
            type = "SQL",
            visualization = "table",
            config = SqlWidgetConfig(
                allowNaturalText = true,
                processor = "ollama:llama3",
                naturalTextPrompt = "Default prompt"
            )
        )
        val parsedCfg = vm.parseWidgetExecutionElement(nlWidgetConfigured, JsonObject(emptyMap()))
        assertTrue(parsedCfg.allowNaturalText)
        assertEquals("ollama:llama3", parsedCfg.processor.value)
        assertEquals("Default prompt", parsedCfg.naturalTextPrompt)

        val directSqlPayload = buildJsonObject {
            put("generated_sql", JsonPrimitive("SELECT 1"))
            put("processor_used", JsonPrimitive("SQL"))
        }
        val parsedDirectSql = vm.parseWidgetExecutionElement(nlWidgetConfigured, directSqlPayload)
        assertNull(parsedDirectSql.generatedSql)
        assertEquals("SQL", parsedDirectSql.processor.value)

        // Success with processorOverride (both String and WidgetId value class overloads)
        vm.executeWidgetNaturalText(
            "w-sql",
            "Show ICU",
            io.healthplatform.pulsequery.core.model.ProcessorId("ollama:llama3")
        )
        awaitIdle()
        vm.executeWidgetNaturalText(
            io.healthplatform.pulsequery.core.model.WidgetId("w-sql"),
            "Show ICU"
        )
        awaitIdle()
        vm.executeWidgetNaturalText(
            io.healthplatform.pulsequery.core.model.WidgetId("w-sql"),
            "Show ICU",
            io.healthplatform.pulsequery.core.model.ProcessorId("ollama:llama3")
        )
        awaitIdle()
        val stateAfterOk = assertNotNull(vm.state.value.widgetDataMap["w-sql"])
        assertEquals("SELECT 'ICU' AS dept, 99 AS cnt", stateAfterOk.generatedSql)
        assertEquals("ollama:llama3", stateAfterOk.processor.value)
        assertEquals("Show ICU", stateAfterOk.naturalTextPrompt)
        assertTrue(stateAfterOk.allowNaturalText)

        // Success when payload omits widget key
        omitWidgetPayload = true
        vm.executeWidgetNaturalText("w-sql", "Show ICU")
        awaitIdle()
        assertFalse(assertNotNull(vm.state.value.widgetDataMap["w-sql"]).isExecutingNaturalText)

        // Failure path (and when widgetDataMap does not contain the target widget ID)
        failRefreshWidget = true
        vm.selectDashboard(
            DashboardResponse(
                id = "d-1",
                name = "Exec",
                ownerId = "u-1",
                widgets = listOf(
                    WidgetResponse("Unmapped", "SQL", "table", SqlWidgetConfig(), "w-unmapped", "d-1")
                )
            )
        )
        vm.executeWidgetNaturalText("w-unmapped", "Show ICU")
        awaitIdle()
        assertEquals("LLM error", assertNotNull(vm.state.value.widgetDataMap["w-unmapped"]).errorMessage)

        // Verify extractWidgetSubtitle branches
        val wTopSub = WidgetResponse(
            title = "T",
            type = "SQL",
            visualization = "table",
            config = SqlWidgetConfig(),
            id = "w1",
            dashboardId = "d1",
            subtitle = "  Top Sub  "
        )
        assertEquals("Top Sub", extractWidgetSubtitle(wTopSub))

        val wCfgSub = WidgetResponse(
            title = "T",
            type = "SQL",
            visualization = "table",
            config = SqlWidgetConfig(subtitle = "  Config Sub  "),
            id = "w2",
            dashboardId = "d1",
            subtitle = "   "
        )
        assertEquals("Config Sub", extractWidgetSubtitle(wCfgSub))

        val wCfgDesc = WidgetResponse(
            title = "T",
            type = "SQL",
            visualization = "table",
            config = SqlWidgetConfig(subtitle = "   ", description = "  Desc Sub  "),
            id = "w3",
            dashboardId = "d1",
            subtitle = null
        )
        assertEquals("Desc Sub", extractWidgetSubtitle(wCfgDesc))

        val wEmptySub = WidgetResponse(
            title = "T",
            type = "SQL",
            visualization = "table",
            config = SqlWidgetConfig(description = "   "),
            id = "w4",
            dashboardId = "d1",
            subtitle = null
        )
        assertNull(extractWidgetSubtitle(wEmptySub))

        val wMissingAll = WidgetResponse(
            title = "T",
            type = "SQL",
            visualization = "table",
            config = SqlWidgetConfig(),
            id = "w5",
            dashboardId = "d1",
            subtitle = null
        )
        assertNull(extractWidgetSubtitle(wMissingAll))
    }
}

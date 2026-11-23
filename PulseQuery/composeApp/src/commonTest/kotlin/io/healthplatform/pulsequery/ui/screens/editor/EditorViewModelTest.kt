/**
 * Unit tests for [EditorViewModel] ad-hoc SQL and HTTP widget creation, AI SQL generation, and validation.
 */
package io.healthplatform.pulsequery.ui.screens.editor

import io.healthplatform.pulsequery.api.apis.AiApi
import io.healthplatform.pulsequery.awaitIdle
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.error.UiMessage
import io.healthplatform.pulsequery.createUnconfinedMockEngine
import io.healthplatform.pulsequery.di.AppContainer
import io.healthplatform.pulsequery.network.QueryCartRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Comprehensive unit tests for [EditorViewModel] and [EditorUiState].
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class EditorViewModelTest {

    /** Initializes isolated test state and mock dependencies before each `EditorViewModelTest` case. */
    @BeforeTest
    fun setUp() {
        AppContainer.resetForTest()
        AppContainer.currentBaseUrl = "http://localhost"
    }

    /** Resets singleton containers and coroutine dispatchers after each `EditorViewModelTest` case. */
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

    /** Verifies editor ui state properties. */
    @Test
    fun testEditorUiStateProperties() {
        val errMsg = UiMessage.Resource(UiErrorKey.EDITOR_EXECUTE_SQL_PREFIX)
        val state = EditorUiState(sqlQuery = "SELECT 1", result = null, isLoading = false, errorMessage = errMsg)
        assertEquals("SELECT 1", state.sqlQuery)
        assertNull(state.result)
        assertFalse(state.isLoading)
        assertEquals(errMsg, state.errorMessage)
    }

    /** Verifies update sql query and stage to cart. */
    @Test
    fun testUpdateSqlQueryAndStageToCart() = io.healthplatform.pulsequery.runAsyncTest {
        val cart = QueryCartRepository()
        val vm = EditorViewModel(scope = this, dependencies = AppContainer, queryCartRepository = cart)

        vm.updateSqlQuery("   ")
        assertEquals("   ", vm.state.value.sqlQuery)
        vm.stageToCart()
        assertTrue(cart.stagedQueries.value.isEmpty())

        vm.updateSqlQuery("SELECT count(*) FROM admissions;")
        vm.stageToCart("Admissions Count")
        assertEquals(1, cart.stagedQueries.value.size)
        assertEquals("Admissions Count", cart.stagedQueries.value[0].title)
        assertEquals("SELECT count(*) FROM admissions;", cart.stagedQueries.value[0].sql)

        // Default title
        vm.stageToCart()
        assertEquals(2, cart.stagedQueries.value.size)
        assertEquals("Editor Query", cart.stagedQueries.value[1].title)
    }

    /** Verifies execute sql blank and success default and explicit. */
    @Test
    fun testExecuteSqlBlankAndSuccessDefaultAndExplicit() = io.healthplatform.pulsequery.runAsyncTest {
        val responseJson = """
            {
                "data": [{"cnt": 42}],
                "columns": ["cnt"],
                "error": null
            }
        """.trimIndent()
        var callCount = 0
        val engine = createUnconfinedMockEngine {
            callCount++
            respond(
                content = responseJson,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val client = createClient(engine)
        AppContainer.setHttpClientForTest(client)

        val vmDefault = EditorViewModel(scope = this, dependencies = AppContainer)
        // Blank query is ignored
        vmDefault.updateSqlQuery("   ")
        vmDefault.executeSql()
        awaitIdle()
        assertEquals(0, callCount)

        // Non-blank query succeeds using default AppContainer.aiApi
        vmDefault.updateSqlQuery("SELECT count(*) AS cnt FROM admissions;")
        vmDefault.executeSql()
        awaitIdle()
        assertEquals(1, callCount)
        assertNotNull(vmDefault.state.value.result)
        assertEquals(listOf("cnt"), vmDefault.state.value.result?.columns)
        assertFalse(vmDefault.state.value.isLoading)
        assertNull(vmDefault.state.value.errorMessage)

        // Explicit aiApi
        val explicitApi = AiApi(baseUrl = "http://localhost", httpClient = client)
        val vmExplicit = EditorViewModel(scope = this, dependencies = AppContainer, aiApi = explicitApi)
        vmExplicit.executeSql()
        awaitIdle()
        assertEquals(2, callCount)
        assertNotNull(vmExplicit.state.value.result)
    }

    /** Verifies execute sql failure with and without message. */
    @Test
    fun testExecuteSqlFailureWithAndWithoutMessage() = io.healthplatform.pulsequery.runAsyncTest {
        val engineWithMsg = createUnconfinedMockEngine {
            throw IllegalStateException("DuckDB syntax error")
        }
        val api1 = AiApi(baseUrl = "http://localhost", httpClient = createClient(engineWithMsg))
        val vm1 = EditorViewModel(scope = this, dependencies = AppContainer, aiApi = api1)
        vm1.executeSql()
        awaitIdle()
        assertEquals(
            UiMessage.ServerDetail(UiErrorKey.EDITOR_EXECUTE_SQL_PREFIX, "DuckDB syntax error"),
            vm1.state.value.errorMessage
        )
        assertFalse(vm1.state.value.isLoading)

        val engineNullMsg = createUnconfinedMockEngine {
            throw RuntimeException(null as String?)
        }
        val api2 = AiApi(baseUrl = "http://localhost", httpClient = createClient(engineNullMsg))
        val vm2 = EditorViewModel(scope = this, dependencies = AppContainer, aiApi = api2)
        vm2.executeSql()
        awaitIdle()
        assertEquals(
            UiMessage.Resource(UiErrorKey.EDITOR_EXECUTE_SQL_PREFIX),
            vm2.state.value.errorMessage
        )
    }

    /** Verifies load available dashboards and save query. */
    @Test
    fun testLoadAvailableDashboardsAndSaveQuery() = io.healthplatform.pulsequery.runAsyncTest {
        val engine = createUnconfinedMockEngine { request ->
            val path = request.url.encodedPath
            when {
                path.endsWith("/dashboards") -> respond(
                    content = """[{"id":"d1","name":"ICU Dashboard","owner_id":"u1","widgets":[]}]""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                path.contains("/widgets") -> respond(
                    content = """{"id":"w1","dashboard_id":"d1","title":"Saved Widget","type":"SQL","visualization":"table","config":{"query":"SELECT 1"}}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                path.contains("/templates") -> respond(
                    content = """{"id":"t1","title":"Saved Template","sql_template":"SELECT 1","category":"Clinical"}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                else -> respond("", HttpStatusCode.NotFound)
            }
        }
        val client = createClient(engine)
        AppContainer.setHttpClientForTest(client)

        // Default APIs via AppContainer
        val vmDefault = EditorViewModel(scope = this, dependencies = AppContainer)
        val dashRes = vmDefault.loadAvailableDashboards()
        assertTrue(dashRes.isSuccess)
        assertEquals(1, dashRes.getOrThrow().size)

        val saveWidgetRes = vmDefault.saveQuery(
            SaveQueryCommand(
                destination = SaveQueryDestination.DASHBOARD_WIDGET,
                title = "Saved Widget",
                sql = "SELECT 1",
                dashboardId = "d1"
            )
        )
        assertTrue(saveWidgetRes.isSuccess)
        assertEquals("Widget successfully added to dashboard", saveWidgetRes.getOrThrow())

        val saveTemplateRes = vmDefault.saveQuery(
            SaveQueryCommand(
                destination = SaveQueryDestination.TEMPLATE,
                title = "Saved Template",
                sql = "SELECT 1",
                dashboardId = null,
                category = "   ",
                description = "Desc"
            )
        )
        assertTrue(saveTemplateRes.isSuccess)
        assertEquals("Template successfully registered in library", saveTemplateRes.getOrThrow())

        // Fallback to TEMPLATE when destination is DASHBOARD_WIDGET but dashboardId is null, with explicit APIs
        val explicitDashApi = io.healthplatform.pulsequery.api.apis.DashboardsApi(baseUrl = "http://localhost", httpClient = client)
        val explicitTmplApi = io.healthplatform.pulsequery.api.apis.TemplatesApi(baseUrl = "http://localhost", httpClient = client)
        val vmExplicit = EditorViewModel(
            scope = this,
            dependencies = AppContainer,
            dashboardsApi = explicitDashApi,
            templatesApi = explicitTmplApi
        )
        assertTrue(vmExplicit.loadAvailableDashboards().isSuccess)
        val saveExplicitWidget = vmExplicit.saveQuery(
            SaveQueryCommand(
                destination = SaveQueryDestination.DASHBOARD_WIDGET,
                title = "Explicit Widget",
                sql = "SELECT 1",
                dashboardId = "d1",
                visualization = "bar_chart"
            )
        )
        assertTrue(saveExplicitWidget.isSuccess)

        val saveFallbackTemplate = vmExplicit.saveQuery(
            SaveQueryCommand(
                destination = SaveQueryDestination.DASHBOARD_WIDGET,
                title = "Fallback Template",
                sql = "SELECT 1",
                dashboardId = null,
                category = "ICU",
                description = "Desc"
            )
        )
        assertTrue(saveFallbackTemplate.isSuccess)

        val failEngine = createUnconfinedMockEngine { throw IllegalStateException("Network down") }
        val failClient = createClient(failEngine)
        val vmFail = EditorViewModel(
            scope = this,
            dependencies = AppContainer,
            dashboardsApi = io.healthplatform.pulsequery.api.apis.DashboardsApi(baseUrl = "http://localhost", httpClient = failClient),
            templatesApi = io.healthplatform.pulsequery.api.apis.TemplatesApi(baseUrl = "http://localhost", httpClient = failClient)
        )
        assertTrue(vmFail.loadAvailableDashboards().isFailure)
        assertTrue(
            vmFail.saveQuery(
                SaveQueryCommand(
                    destination = SaveQueryDestination.DASHBOARD_WIDGET,
                    title = "W",
                    sql = "SELECT 1",
                    dashboardId = "d1"
                )
            ).isFailure
        )
        assertTrue(
            vmFail.saveQuery(
                SaveQueryCommand(
                    destination = SaveQueryDestination.TEMPLATE,
                    title = "T",
                    sql = "SELECT 1",
                    dashboardId = null
                )
            ).isFailure
        )
    }
}

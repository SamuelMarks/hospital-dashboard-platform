/**
 * Unit tests for [TvDashboardViewModel] command-center kiosk carousel rotation and auto-refresh.
 */
package io.healthplatform.pulsequery.ui.screens.tv

import io.healthplatform.pulsequery.api.apis.DashboardsApi
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.error.UiMessage
import io.healthplatform.pulsequery.di.AppContainer
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * Comprehensive unit tests for [TvDashboardViewModel] and [TvDashboardUiState].
 */
class TvDashboardViewModelTest {

    /** Initializes isolated test state and mock dependencies before each `TvDashboardViewModelTest` case. */
    @BeforeTest
    fun setUp() {
        AppContainer.resetForTest()
        AppContainer.currentBaseUrl = "http://localhost"
    }

    /** Resets singleton containers and coroutine dispatchers after each `TvDashboardViewModelTest` case. */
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

    /** Verifies tv dashboard ui state properties. */
    @Test
    fun testTvDashboardUiStateProperties() {
        val errMsg = UiMessage.Resource(UiErrorKey.LOAD_TV_DASHBOARD)
        val state = TvDashboardUiState(activeDashboard = null, isLoading = false, errorMessage = errMsg)
        assertNull(state.activeDashboard)
        assertFalse(state.isLoading)
        assertEquals(errMsg, state.errorMessage)
    }

    /** Verifies load dashboard success non empty and empty. */
    @Test
    fun testLoadDashboardSuccessNonEmptyAndEmpty() = runTest {
        val engineNonEmpty = MockEngine {
            respond(
                content = """[{"id":"d1","name":"TV Main","owner_id":"u1","widgets":[]}]""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val clientNonEmpty = createClient(engineNonEmpty)
        AppContainer.setHttpClientForTest(clientNonEmpty)

        // Default api (via AppContainer)
        val vmDefault = TvDashboardViewModel(scope = this, dependencies = AppContainer)
        vmDefault.loadDashboard()
        val state1 = vmDefault.state.first { !it.isLoading }
        assertNotNull(state1.activeDashboard)
        assertEquals("TV Main", state1.activeDashboard.name)
        assertNull(state1.errorMessage)

        // Explicit api with empty list
        val engineEmpty = MockEngine {
            respond(
                content = "[]",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val explicitApi = DashboardsApi(baseUrl = "http://localhost", httpClient = createClient(engineEmpty))
        val vmEmpty = TvDashboardViewModel(scope = this, dashboardsApi = explicitApi)
        vmEmpty.loadDashboard()
        val state2 = vmEmpty.state.first { !it.isLoading }
        assertNull(state2.activeDashboard)
        assertNull(state2.errorMessage)
    }

    /** Verifies load dashboard failure with and without message. */
    @Test
    fun testLoadDashboardFailureWithAndWithoutMessage() = runTest {
        val engineWithMsg = MockEngine {
            throw IllegalStateException("TV API offline")
        }
        val api1 = DashboardsApi(baseUrl = "http://localhost", httpClient = createClient(engineWithMsg))
        val vm1 = TvDashboardViewModel(scope = this, dashboardsApi = api1)
        vm1.loadDashboard()
        val state1 = vm1.state.first { !it.isLoading }
        assertEquals(
            UiMessage.ServerDetail(UiErrorKey.LOAD_TV_DASHBOARD, "TV API offline"),
            state1.errorMessage
        )

        val engineNullMsg = MockEngine {
            throw RuntimeException(null as String?)
        }
        val api2 = DashboardsApi(baseUrl = "http://localhost", httpClient = createClient(engineNullMsg))
        val vm2 = TvDashboardViewModel(scope = this, dashboardsApi = api2)
        vm2.loadDashboard()
        val state2 = vm2.state.first { !it.isLoading }
        assertEquals(
            UiMessage.Resource(UiErrorKey.LOAD_TV_DASHBOARD),
            state2.errorMessage
        )
    }
}

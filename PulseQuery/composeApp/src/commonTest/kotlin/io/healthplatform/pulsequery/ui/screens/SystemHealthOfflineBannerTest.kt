/**
 * Compose UI and live-region tests for the system health and offline status banner.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.waitUntilAtLeastOneExists
import androidx.compose.ui.test.waitUntilDoesNotExist
import io.healthplatform.pulsequery.App
import io.healthplatform.pulsequery.createUnconfinedMockEngine
import io.healthplatform.pulsequery.di.AppContainer
import io.ktor.client.HttpClient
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

/**
 * Compose UI tests verifying [BackendOfflineBanner] and [DatabaseErrorCard]
 * display and retry behaviors across application screens.
 */
class SystemHealthOfflineBannerTest : io.healthplatform.pulsequery.testing.BaseComposeTest() {

    /** Canned JSON payload fixture representing healthy system response. */
    private val healthySystemResponse = """
        {
          "overall_status": "healthy",
          "timestamp": "2026-09-14T12:00:00Z",
          "postgres": { "status": "connected" },
          "duckdb": { "status": "ready", "total_tables": 1, "tables": {} },
          "data": { "has_default_data": true, "fallback_generated": false, "missing_files": [], "row_counts": {} },
          "datasets": { "has_default_data": true, "fallback_generated": false, "missing_files": [], "row_counts": {} },
          "templates": { "templates_loaded": 1, "has_templates": true, "missing_file": false },
          "llm": { "providers_count": 1, "mock_mode": false, "models": [] },
          "warnings": []
        }
    """.trimIndent()

    /** Canned JSON payload fixture representing degraded database response. */
    private val degradedDatabaseResponse = """
        {
          "overall_status": "critical",
          "timestamp": "2026-09-14T12:00:00Z",
          "postgres": { "status": "error", "error": "Postgres unavailable" },
          "duckdb": { "status": "error", "error": "DuckDB lock error" },
          "data": { "has_default_data": false, "fallback_generated": false, "missing_files": [], "row_counts": {} },
          "datasets": { "has_default_data": false, "fallback_generated": false, "missing_files": [], "row_counts": {} },
          "templates": { "templates_loaded": 0, "has_templates": false, "missing_file": true },
          "llm": { "providers_count": 0, "mock_mode": true, "models": [] },
          "warnings": []
        }
    """.trimIndent()

    /** Holds mock system status configured for `SystemHealthOfflineBannerTest`. */
    private var mockSystemStatus = HttpStatusCode.OK
    /** Canned JSON payload fixture representing mock system json. */
    private var mockSystemJson = healthySystemResponse

    /** Configures the Ktor `MockEngine` HTTP handler and binds it to `AppContainer` for `SystemHealthOfflineBannerTest`. */
    private fun setupMockEngine() {
        val mockEngine = createUnconfinedMockEngine { request ->
            when {
                request.url.encodedPath.contains("system/health") -> {
                    if (mockSystemStatus == HttpStatusCode.OK) {
                        respond(
                            mockSystemJson,
                            HttpStatusCode.OK,
                            headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                        )
                    } else {
                        respond("Service Unavailable", HttpStatusCode.ServiceUnavailable)
                    }
                }
                request.url.encodedPath.contains("dashboards") -> {
                    respond("[]", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
                }
                request.url.encodedPath.contains("analytics") -> {
                    respond("[]", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
                }
                else -> respond("Not Found", HttpStatusCode.NotFound)
            }
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
        AppContainer.setHttpClientForTest(client)
    }

    /** Initializes isolated test state and mock dependencies before each `SystemHealthOfflineBannerTest` case. */
    @BeforeTest
    fun setUp() {
        AppContainer.currentBaseUrl = "http://localhost"
        mockSystemStatus = HttpStatusCode.OK
        mockSystemJson = healthySystemResponse
    }

    /** Verifies backend offline banner appears when server unreachable. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testBackendOfflineBannerAppearsWhenServerUnreachable() = runComposeUiTest {
        mockSystemStatus = HttpStatusCode.ServiceUnavailable
        setupMockEngine()

        io.healthplatform.pulsequery.checkHealthUnconfined()

        setContent {
            App()
        }

        // Offline banner should appear with Offline indicator
        waitUntilAtLeastOneExists(hasText("Backend Inaccessible"), timeoutMillis = 30000)
        onNodeWithText("Backend Inaccessible").assertExists()
        onNodeWithContentDescription("Offline indicator").assertExists()
        onNodeWithContentDescription("Retry").assertExists().assertHasClickAction()

        // Recover the server and retry
        mockSystemStatus = HttpStatusCode.OK
        mockSystemJson = healthySystemResponse
        onNodeWithContentDescription("Retry").performClick()
        io.healthplatform.pulsequery.checkHealthUnconfined()

        // Banner should dismiss upon recovery
        waitUntilDoesNotExist(hasText("Backend Inaccessible"), timeoutMillis = 30000)
        kotlin.test.assertFalse(io.healthplatform.pulsequery.isNavDestinationInRoute(null, "dashboard"))
    }

    /** Verifies database error card appears in dashboard when degraded. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testDatabaseErrorCardAppearsInDashboardWhenDegraded() = runComposeUiTest {
        mockSystemStatus = HttpStatusCode.OK
        mockSystemJson = degradedDatabaseResponse
        setupMockEngine()

        io.healthplatform.pulsequery.checkHealthUnconfined()

        setContent {
            MaterialTheme {
                DashboardScreen()
            }
        }

        waitUntilAtLeastOneExists(hasText("Database Misconfiguration"), timeoutMillis = 30000)
        onNodeWithText("Database Misconfiguration").assertExists()
        onNodeWithText("Retry Query").assertExists().assertHasClickAction()
    }

    /** Verifies database error card appears in simulation when degraded. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testDatabaseErrorCardAppearsInSimulationWhenDegraded() = runComposeUiTest {
        mockSystemStatus = HttpStatusCode.OK
        mockSystemJson = degradedDatabaseResponse
        setupMockEngine()

        io.healthplatform.pulsequery.checkHealthUnconfined()

        setContent {
            MaterialTheme {
                OptimizationScreen()
            }
        }

        waitUntilAtLeastOneExists(hasText("Database Misconfiguration"), timeoutMillis = 30000)
        onNodeWithText("Database Misconfiguration").assertExists()
    }

    /** Verifies database error card appears in analytics when degraded. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testDatabaseErrorCardAppearsInAnalyticsWhenDegraded() = runComposeUiTest {
        mockSystemStatus = HttpStatusCode.OK
        mockSystemJson = degradedDatabaseResponse
        setupMockEngine()

        io.healthplatform.pulsequery.checkHealthUnconfined()

        setContent {
            MaterialTheme {
                AnalyticsScreen()
            }
        }

        waitUntilAtLeastOneExists(hasText("Database Misconfiguration"), timeoutMillis = 30000)
        onNodeWithText("Database Misconfiguration").assertExists()
    }

    /** Resets singleton containers and coroutine dispatchers after each `SystemHealthOfflineBannerTest` case. */
    @AfterTest
    fun tearDown() {
        AppContainer.resetForTest()
    }
}

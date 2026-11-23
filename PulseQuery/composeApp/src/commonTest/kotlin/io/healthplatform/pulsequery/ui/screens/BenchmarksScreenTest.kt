/**
 * Unit tests for the BenchmarksScreen component.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.healthplatform.pulsequery.createUnconfinedMockEngine
import io.healthplatform.pulsequery.di.AppContainer
import io.healthplatform.pulsequery.ui.screens.benchmarks.BenchmarksViewModel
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
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Compose UI tests verifying the display, tab switching, helpers, and error handling of BenchmarksScreen.
 */
class BenchmarksScreenTest : io.healthplatform.pulsequery.testing.BaseComposeTest() {

    /** Initializes isolated test state and mock dependencies before each `BenchmarksScreenTest` case. */
    @BeforeTest
    fun setUp() {
        AppContainer.resetForTest()
        AppContainer.currentBaseUrl = "http://localhost"
    }

    /** Resets singleton containers and coroutine dispatchers after each `BenchmarksScreenTest` case. */
    @AfterTest
    fun tearDown() {
        AppContainer.resetForTest()
    }

    /**
     * Sets up mock HTTP engine for benchmarks endpoints.
     *
     * @param shouldSucceed Whether API calls should return valid data.
     * @param isEmpty Whether benchmarks lists should be empty.
     */
    private fun setupMockApi(shouldSucceed: Boolean = true, isEmpty: Boolean = false) {
        val mockEngine = createUnconfinedMockEngine { request ->
            val path = request.url.encodedPath.removeSuffix("/")
            if (path.contains("system/health")) {
                respond(
                    """{"overall_status":"healthy","timestamp":"2026-09-14T12:00:00Z","postgres":{"status":"connected"},"duckdb":{"status":"ready","total_tables":1,"tables":{}},"data":{"has_default_data":true,"fallback_generated":false,"missing_files":[],"row_counts":{}},"datasets":{"has_default_data":true,"fallback_generated":false,"missing_files":[],"row_counts":{}},"templates":{"templates_loaded":1,"has_templates":true,"missing_file":false},"llm":{"providers_count":1,"mock_mode":false,"models":[]},"warnings":[]}""",
                    HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            } else if (!shouldSucceed) {
                respond("Internal Server Error", HttpStatusCode.InternalServerError)
            } else if (path.endsWith("/benchmarks/sql")) {
                val body = if (isEmpty) "[]" else """[
                    {
                        "theme": "ICU Census",
                        "gold_sql": "SELECT COUNT(*) FROM icu_admissions",
                        "complexity": "Hard",
                        "question": "Calculate daily census of ICU admissions."
                    }
                ]"""
                respond(body, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
            } else if (path.endsWith("/benchmarks/optimization")) {
                val body = if (isEmpty) "[]" else """[
                    {
                        "scenario": "Surge Response",
                        "complexity": "Complex",
                        "prompt": "Reallocate overflow beds to stepdown units.",
                        "use_case": "Critical Care"
                    }
                ]"""
                respond(body, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
            } else {
                respond("Not Found", HttpStatusCode.NotFound)
            }
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
        AppContainer.setHttpClientForTest(client)
    }

    /** Verifies benchmarks pure helpers. */
    @Test
    fun testBenchmarksPureHelpers() {
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)
        val vm = BenchmarksViewModel(scope = scope, dependencies = AppContainer)
        assertTrue(shouldAutoLoadBenchmarks(initialState = null, viewModel = null))
        assertFalse(shouldAutoLoadBenchmarks(initialState = BenchmarksUiState(), viewModel = null))
        assertFalse(shouldAutoLoadBenchmarks(initialState = null, viewModel = vm))

        val withDesc = MpaxBenchmarkItem(
            title = "Title A",
            difficulty = "Hard",
            description = "Detailed Prompt",
            targetService = "ICU"
        )
        val blankDesc = MpaxBenchmarkItem(
            title = "Fallback Title",
            difficulty = "Easy",
            description = "   ",
            targetService = "NICU"
        )
        assertEquals("Detailed Prompt", resolveMpaxSimulationPrompt(withDesc))
        assertEquals("Fallback Title", resolveMpaxSimulationPrompt(blankDesc))
        assertEquals("Custom Error", resolveBenchmarksErrorMessage("Custom Error", "Unknown"))
        assertEquals("Unknown", resolveBenchmarksErrorMessage(null, "Unknown"))
    }

    /** Verifies benchmarks screen success and tab switch. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testBenchmarksScreenSuccessAndTabSwitch() = runComposeUiTest {
        setupMockApi(shouldSucceed = true)
        val sqlItem = SqlBenchmarkItem(
            theme = "ICU Census",
            sql = "SELECT COUNT(*) FROM icu_admissions",
            difficulty = "Hard",
            description = "Calculate daily census of ICU admissions."
        )
        val mpaxItem = MpaxBenchmarkItem(
            title = "Surge Response",
            difficulty = "Complex",
            description = "Reallocate overflow beds to stepdown units.",
            targetService = "Critical Care"
        )

        var simulatedPrompt: String? = null

        setContent {
            MaterialTheme {
                BenchmarksScreen(
                    initialState = BenchmarksUiState(
                        isLoading = false,
                        sqlBenchmarks = listOf(sqlItem),
                        mpaxBenchmarks = listOf(mpaxItem)
                    ),
                    onSimulateMpax = { simulatedPrompt = it }
                )
            }
        }

        onNodeWithText("ICU Census").assertIsDisplayed()
        onNodeWithText("Hard").assertIsDisplayed()

        // Switch to MPAX Scenarios Tab and launch simulation
        onNodeWithTag("tab-mpax").performClick()

        onNodeWithText("Surge Response").assertIsDisplayed()
        onNodeWithText("Service: Critical Care").assertIsDisplayed()
        onNodeWithText("Simulate in Arena").performClick()
        assertEquals("Reallocate overflow beds to stepdown units.", simulatedPrompt)

        // Switch back to SQL tab and click refresh
        onNodeWithTag("tab-sql").performClick()
        onNodeWithContentDescription("Refresh Benchmarks").performClick()
    }

    /** Verifies benchmarks screen empty state. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testBenchmarksScreenEmptyState() = runComposeUiTest {
        setContent {
            MaterialTheme {
                BenchmarksScreen(
                    initialState = BenchmarksUiState(
                        isLoading = false,
                        sqlBenchmarks = emptyList(),
                        mpaxBenchmarks = emptyList()
                    )
                )
            }
        }

        onNodeWithText("No SQL benchmarks available.").assertIsDisplayed()
        onNodeWithTag("tab-mpax").performClick()
        onNodeWithText("No MPAX benchmarks available.").assertIsDisplayed()
    }

    /** Verifies benchmarks screen error state. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testBenchmarksScreenErrorState() = runComposeUiTest {
        setupMockApi(shouldSucceed = false)

        setContent {
            MaterialTheme {
                BenchmarksScreen()
            }
        }

        waitUntil(timeoutMillis = 30000) {
            onAllNodesWithText("Retry").fetchSemanticsNodes().isNotEmpty()
        }
        onNodeWithText("Retry").assertIsDisplayed().performClick()
    }
}

/**
 * Unit tests for [BenchmarksViewModel] clinical SQL and hospital optimization benchmark execution.
 */
package io.healthplatform.pulsequery.ui.screens.benchmarks

import io.healthplatform.pulsequery.api.apis.BenchmarksApi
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
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

/**
 * Comprehensive unit tests for [BenchmarksViewModel], [BenchmarksUiState],
 * [SqlBenchmarkItem], and [MpaxBenchmarkItem].
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class BenchmarksViewModelTest {

    /** Executes set up. */
    @BeforeTest
    fun setUp() {
        AppContainer.resetForTest()
        AppContainer.currentBaseUrl = "http://localhost"
    }

    /** Executes tear down. */
    @AfterTest
    fun tearDown() {
        AppContainer.resetForTest()
    }

    /**
     * Executes create client.
     *
     * @param engine Engine input.
     * @return Configured mock [HttpClient].
     */
    private fun createClient(engine: MockEngine): HttpClient = HttpClient(engine) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true; isLenient = true })
        }
    }

    /** Verifies models and ui state properties. */
    @Test
    fun testModelsAndUiStateProperties() {
        val sqlItem = SqlBenchmarkItem(
            theme = "Admissions",
            sql = "SELECT 1",
            difficulty = "Easy",
            description = "Desc"
        )
        assertEquals("Admissions", sqlItem.theme)
        assertEquals("SELECT 1", sqlItem.sql)
        assertEquals("Easy", sqlItem.difficulty)
        assertEquals("Desc", sqlItem.description)

        val mpaxItem = MpaxBenchmarkItem(
            title = "ICU Surge",
            difficulty = "Hard",
            description = "Surge desc",
            targetService = "ICU"
        )
        assertEquals("ICU Surge", mpaxItem.title)
        assertEquals("Hard", mpaxItem.difficulty)
        assertEquals("Surge desc", mpaxItem.description)
        assertEquals("ICU", mpaxItem.targetService)

        val state = BenchmarksUiState(
            isLoading = false,
            errorMessage = "err",
            selectedTabIndex = 1,
            sqlBenchmarks = listOf(sqlItem),
            mpaxBenchmarks = listOf(mpaxItem)
        )
        assertFalse(state.isLoading)
        assertEquals("err", state.errorMessage)
        assertEquals(1, state.selectedTabIndex)
        assertEquals(1, state.sqlBenchmarks.size)
        assertEquals(1, state.mpaxBenchmarks.size)

        // Verify copy and structural equality contracts
        val sqlCopy = sqlItem.copy(difficulty = "Hard")
        assertNotEquals(sqlItem, sqlCopy)
        assertEquals(sqlItem, sqlCopy.copy(difficulty = "Easy"))
        val mpaxCopy = mpaxItem.copy(targetService = "Emergency")
        assertNotEquals(mpaxItem, mpaxCopy)
        val stateCopy = state.copy(selectedTabIndex = 0, errorMessage = null)
        assertEquals(0, stateCopy.selectedTabIndex)
        assertNull(stateCopy.errorMessage)
    }

    /** Verifies select tab and load benchmarks success with fallbacks. */
    @Test
    fun testSelectTabAndLoadBenchmarksSuccessWithFallbacks() = runTest {
        val sqlJson = """
            [
                {
                    "theme": "Cardiology",
                    "sql": "SELECT * FROM admissions",
                    "difficulty": "Hard",
                    "description": "Explicit description"
                },
                {
                    "question": "Question fallback"
                },
                {}
            ]
        """.trimIndent()
        val mpaxJson = """
            [
                {
                    "title": "Ward Rebalancing",
                    "difficulty": "Complex",
                    "description": "Rebalance beds",
                    "target_service": "Med-Surg"
                },
                {
                    "theme": "Surgical BEDS/POINTS",
                    "complexity": "High",
                    "prompt": "Smooth surgical blocks",
                    "use_case": "surgical_scheduling"
                },
                {}
            ]
        """.trimIndent()

        val engine = MockEngine { req ->
            val content = if (req.url.encodedPath.endsWith("/sql")) sqlJson else mpaxJson
            respond(
                content = content,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        AppContainer.setHttpClientForTest(createClient(engine))

        val vm = BenchmarksViewModel(scope = this)
        vm.selectTab(1)
        assertEquals(1, vm.state.value.selectedTabIndex)

        vm.loadBenchmarks()
        val loadedState = vm.state.first { !it.isLoading && it.sqlBenchmarks.isNotEmpty() }
        assertFalse(loadedState.isLoading)
        assertNull(loadedState.errorMessage)
        assertEquals(3, loadedState.sqlBenchmarks.size)
        assertEquals("Cardiology", loadedState.sqlBenchmarks[0].theme)
        assertEquals("Explicit description", loadedState.sqlBenchmarks[0].description)
        assertEquals("General", loadedState.sqlBenchmarks[1].theme)
        assertEquals("Medium", loadedState.sqlBenchmarks[1].difficulty)
        assertEquals("Question fallback", loadedState.sqlBenchmarks[1].description)
        assertEquals("", loadedState.sqlBenchmarks[2].description)

        assertEquals(3, loadedState.mpaxBenchmarks.size)
        assertEquals("Ward Rebalancing", loadedState.mpaxBenchmarks[0].title)
        assertEquals("Med-Surg", loadedState.mpaxBenchmarks[0].targetService)
        assertEquals("Surgical BEDS/POINTS", loadedState.mpaxBenchmarks[1].title)
        assertEquals("High", loadedState.mpaxBenchmarks[1].difficulty)
        assertEquals("Smooth surgical blocks", loadedState.mpaxBenchmarks[1].description)
        assertEquals("surgical_scheduling", loadedState.mpaxBenchmarks[1].targetService)
        assertEquals("Optimization Scenario", loadedState.mpaxBenchmarks[2].title)
        assertEquals("Standard", loadedState.mpaxBenchmarks[2].difficulty)
        assertEquals("Hospital Wide", loadedState.mpaxBenchmarks[2].targetService)
    }

    /** Verifies load benchmarks with raw string values and failures. */
    @Test
    fun testLoadBenchmarksWithRawStringValuesAndFailures() = runTest {
        val engine = MockEngine {
            respond(
                content = "[]",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val baseClient = createClient(engine)

        // Subclass BenchmarksApi to return custom Map<String, JsonElement> values
        val customApi = object : BenchmarksApi(baseUrl = "http://localhost", httpClient = baseClient) {
            override suspend fun getSqlBenchmarksApiV1BenchmarksSqlGet(): Result<List<Map<String, kotlinx.serialization.json.JsonElement>>> =
                Result.success(
                    listOf(
                        mapOf(
                            "theme" to JsonPrimitive("RawTheme"),
                            "sql" to JsonPrimitive("SELECT 2")
                        )
                    )
                )
        }
        val vmCustom = BenchmarksViewModel(scope = this, benchmarksApi = customApi)
        vmCustom.performLoadBenchmarks()
        assertEquals("RawTheme", vmCustom.state.value.sqlBenchmarks.first().theme)

        // SQL benchmarks succeed while optimization benchmarks fail
        val partialFailApi = object : BenchmarksApi(baseUrl = "http://localhost", httpClient = baseClient) {
            /** Test stub override implementation. */
            override suspend fun getOptimizationBenchmarksApiV1BenchmarksOptimizationGet(): Result<List<Map<String, kotlinx.serialization.json.JsonElement>>> =
                Result.failure(IllegalStateException("Optimization benchmarks offline"))
        }
        val vmPartialFail = BenchmarksViewModel(scope = this, benchmarksApi = partialFailApi)
        vmPartialFail.performLoadBenchmarks()
        assertEquals("Optimization benchmarks offline", vmPartialFail.state.value.errorMessage)

        // Failure with message
        val engineFailMsg = MockEngine { throw IllegalStateException("Benchmarks offline") }
        val vmFail1 = BenchmarksViewModel(
            scope = this,
            benchmarksApi = BenchmarksApi(baseUrl = "http://localhost", httpClient = createClient(engineFailMsg))
        )
        vmFail1.loadBenchmarks()
        val errState1 = vmFail1.state.first { !it.isLoading && it.errorMessage != null }
        assertEquals("Benchmarks offline", errState1.errorMessage)

        // Failure with null message
        val engineFailNull = MockEngine { throw RuntimeException(null as String?) }
        val vmFail2 = BenchmarksViewModel(
            scope = this,
            benchmarksApi = BenchmarksApi(baseUrl = "http://localhost", httpClient = createClient(engineFailNull))
        )
        vmFail2.loadBenchmarks()
        val errState2 = vmFail2.state.first { !it.isLoading && it.errorMessage != null }
        assertEquals("Failed to load benchmarks", errState2.errorMessage)
    }
}

/**
 * Unit tests for [AdminViewModel] LLM provider configuration, API key management, and DuckDB ingestion.
 */
package io.healthplatform.pulsequery.ui.screens.admin

import io.healthplatform.pulsequery.api.apis.AdminApi
import io.healthplatform.pulsequery.awaitIdle
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.error.UiMessage
import io.healthplatform.pulsequery.createUnconfinedMockEngine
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
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Comprehensive unit tests for [AdminViewModel] and [AdminUiState].
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AdminViewModelTest {

    /** Initializes isolated test state and mock dependencies before each `AdminViewModelTest` case. */
    @BeforeTest
    fun setUp() {
        AppContainer.resetForTest()
        AppContainer.currentBaseUrl = "http://localhost"
    }

    /** Resets singleton containers and coroutine dispatchers after each `AdminViewModelTest` case. */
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

    /** Canned JSON payload fixture representing settings json. */
    private val settingsJson = """
        {
            "api_keys": {"openai": "sk-123"},
            "visible_models": ["gpt-4o"]
        }
    """.trimIndent()

    /** Verifies admin ui state properties. */
    @Test
    fun testAdminUiStateProperties() {
        val errMsg = UiMessage.Resource(UiErrorKey.ADMIN_LOAD_SETTINGS_PREFIX)
        val state = AdminUiState(
            apiKeys = mapOf("k" to "v"),
            visibleModels = listOf("m1"),
            isLoading = false,
            errorMessage = errMsg
        )
        assertEquals(mapOf("k" to "v"), state.apiKeys)
        assertEquals(listOf("m1"), state.visibleModels)
        assertFalse(state.isLoading)
        assertEquals(errMsg, state.errorMessage)
    }

    /** Verifies load settings and local mutations. */
    @Test
    fun testLoadSettingsAndLocalMutations() = io.healthplatform.pulsequery.runAsyncTest {
        val engine = createUnconfinedMockEngine {
            respond(
                content = settingsJson,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        AppContainer.setHttpClientForTest(createClient(engine))

        val vm = AdminViewModel(scope = this, dependencies = AppContainer)
        vm.loadSettings()
        awaitIdle()
        assertEquals(mapOf("openai" to "sk-123"), vm.state.value.apiKeys)
        assertEquals(listOf("gpt-4o"), vm.state.value.visibleModels)
        assertFalse(vm.state.value.isLoading)
        assertNull(vm.state.value.errorMessage)

        // putApiKey guards and success
        vm.putApiKey("  ", "key")
        vm.putApiKey("anthropic", "  ")
        assertEquals(1, vm.state.value.apiKeys.size)
        vm.putApiKey("anthropic", "sk-ant")
        assertEquals("sk-ant", vm.state.value.apiKeys["anthropic"])

        // removeApiKey
        vm.removeApiKey("openai")
        assertEquals(mapOf("anthropic" to "sk-ant"), vm.state.value.apiKeys)

        // addVisibleModel guards, duplicate, and new
        vm.addVisibleModel("   ")
        vm.addVisibleModel("gpt-4o")
        assertEquals(listOf("gpt-4o"), vm.state.value.visibleModels)
        vm.addVisibleModel("claude-3-5-sonnet")
        assertEquals(listOf("gpt-4o", "claude-3-5-sonnet"), vm.state.value.visibleModels)

        // removeVisibleModel
        vm.removeVisibleModel("gpt-4o")
        assertEquals(listOf("claude-3-5-sonnet"), vm.state.value.visibleModels)
    }

    /** Verifies load settings failures. */
    @Test
    fun testLoadSettingsFailures() = io.healthplatform.pulsequery.runAsyncTest {
        val engineMsg = createUnconfinedMockEngine { throw IllegalStateException("Unauthorized") }
        val vm1 = AdminViewModel(
            scope = this,
            adminApi = AdminApi(baseUrl = "http://localhost", httpClient = createClient(engineMsg))
        )
        vm1.loadSettings()
        awaitIdle()
        assertEquals(
            UiMessage.ServerDetail(UiErrorKey.ADMIN_LOAD_SETTINGS_PREFIX, "Unauthorized"),
            vm1.state.value.errorMessage
        )

        val engineNull = createUnconfinedMockEngine { throw RuntimeException(null as String?) }
        val vm2 = AdminViewModel(
            scope = this,
            adminApi = AdminApi(baseUrl = "http://localhost", httpClient = createClient(engineNull))
        )
        vm2.loadSettings()
        awaitIdle()
        assertEquals(
            UiMessage.Resource(UiErrorKey.ADMIN_LOAD_SETTINGS_PREFIX),
            vm2.state.value.errorMessage
        )

        val emptySettingsEngine = createUnconfinedMockEngine {
            respond(
                content = """{"api_keys":null,"visible_models":null}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val vmEmpty = AdminViewModel(
            scope = this,
            adminApi = AdminApi(baseUrl = "http://localhost", httpClient = createClient(emptySettingsEngine))
        )
        vmEmpty.loadSettings()
        awaitIdle()
        assertTrue(vmEmpty.state.value.apiKeys.isEmpty() && vmEmpty.state.value.visibleModels.isEmpty())
    }

    /** Verifies save settings success and failures. */
    @Test
    fun testSaveSettingsSuccessAndFailures() = io.healthplatform.pulsequery.runAsyncTest {
        val engine = createUnconfinedMockEngine {
            respond(
                content = settingsJson,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val vm = AdminViewModel(
            scope = this,
            adminApi = AdminApi(baseUrl = "http://localhost", httpClient = createClient(engine))
        )
        val notifications = mutableListOf<UiMessage>()
        val job = launch {
            vm.notifications.collect { notifications.add(it) }
        }
        kotlinx.coroutines.yield()

        vm.saveSettings()
        awaitIdle(excludeJob = job)
        kotlinx.coroutines.yield()
        assertNull(vm.state.value.errorMessage)
        assertTrue(notifications.contains(UiMessage.Resource(UiErrorKey.ADMIN_SAVE_SETTINGS_SUCCESS)))

        // Save failure with message
        val engineFailMsg = createUnconfinedMockEngine { throw IllegalStateException("Write error") }
        val vmFail1 = AdminViewModel(
            scope = this,
            adminApi = AdminApi(baseUrl = "http://localhost", httpClient = createClient(engineFailMsg))
        )
        vmFail1.saveSettings()
        awaitIdle(excludeJob = job)
        assertEquals(
            UiMessage.ServerDetail(UiErrorKey.ADMIN_SAVE_SETTINGS_PREFIX, "Write error"),
            vmFail1.state.value.errorMessage
        )

        // Save failure with null message
        val engineFailNull = createUnconfinedMockEngine { throw RuntimeException(null as String?) }
        val vmFail2 = AdminViewModel(
            scope = this,
            adminApi = AdminApi(baseUrl = "http://localhost", httpClient = createClient(engineFailNull))
        )
        vmFail2.saveSettings()
        awaitIdle(excludeJob = job)
        assertEquals(
            UiMessage.Resource(UiErrorKey.ADMIN_SAVE_SETTINGS_PREFIX),
            vmFail2.state.value.errorMessage
        )

        job.cancel()
    }
}

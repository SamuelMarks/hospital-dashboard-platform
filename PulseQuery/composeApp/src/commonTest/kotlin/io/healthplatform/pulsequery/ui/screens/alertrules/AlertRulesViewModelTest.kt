/**
 * Unit tests for [AlertRulesViewModel] hospital capacity alert threshold CRUD and evaluation.
 */
package io.healthplatform.pulsequery.ui.screens.alertrules

import io.healthplatform.pulsequery.api.apis.AlertRulesApi
import io.healthplatform.pulsequery.api.models.AlertSeverity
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
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Comprehensive unit tests for [AlertRulesViewModel] and [AlertRulesUiState].
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AlertRulesViewModelTest {

    /** Initializes isolated test state and mock dependencies before each `AlertRulesViewModelTest` case. */
    @BeforeTest
    fun setUp() {
        AppContainer.resetForTest()
        AppContainer.currentBaseUrl = "http://localhost"
    }

    /** Resets singleton containers and coroutine dispatchers after each `AlertRulesViewModelTest` case. */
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

    /** Canned JSON payload fixture representing sample rule json. */
    private val sampleRuleJson = """
        {
            "id": "r-1",
            "unit_category": "ICU",
            "threshold_percentage": 85.0,
            "severity": "CRITICAL",
            "is_active": true,
            "created_at": "2026-01-01T00:00:00Z"
        }
    """.trimIndent()

    /** Verifies alert rules ui state properties. */
    @Test
    fun testAlertRulesUiStateProperties() {
        val errMsg = UiMessage.Resource(UiErrorKey.LOAD_ALERT_RULES)
        val dlgErr = UiMessage.Resource(UiErrorKey.ALERT_RULE_UNIT_REQUIRED)
        val state = AlertRulesUiState(
            rules = emptyList(),
            isLoading = false,
            errorMessage = errMsg,
            isSaving = true,
            dialogError = dlgErr
        )
        assertTrue(state.rules.isEmpty())
        assertFalse(state.isLoading)
        assertEquals(errMsg, state.errorMessage)
        assertTrue(state.isSaving)
        assertEquals(dlgErr, state.dialogError)
    }

    /** Verifies load rules success and failure. */
    @Test
    fun testLoadRulesSuccessAndFailure() = io.healthplatform.pulsequery.runAsyncTest {
        val engineSuccess = createUnconfinedMockEngine {
            respond(
                content = "[$sampleRuleJson]",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        AppContainer.setHttpClientForTest(createClient(engineSuccess))

        val vmDefault = AlertRulesViewModel(scope = this, dependencies = AppContainer)
        vmDefault.loadRules()
        awaitIdle()
        assertEquals(1, vmDefault.state.value.rules.size)
        assertEquals("ICU", vmDefault.state.value.rules[0].unitCategory)
        assertFalse(vmDefault.state.value.isLoading)
        assertNull(vmDefault.state.value.errorMessage)

        // Failure with message
        val engineFailMsg = createUnconfinedMockEngine { throw IllegalStateException("DB down") }
        val vmFailMsg = AlertRulesViewModel(
            scope = this,
            alertRulesApi = AlertRulesApi(baseUrl = "http://localhost", httpClient = createClient(engineFailMsg))
        )
        vmFailMsg.loadRules()
        awaitIdle()
        assertEquals(
            UiMessage.ServerDetail(UiErrorKey.LOAD_ALERT_RULES, "DB down"),
            vmFailMsg.state.value.errorMessage
        )

        // Failure with null message
        val engineFailNull = createUnconfinedMockEngine { throw RuntimeException(null as String?) }
        val vmFailNull = AlertRulesViewModel(
            scope = this,
            alertRulesApi = AlertRulesApi(baseUrl = "http://localhost", httpClient = createClient(engineFailNull))
        )
        vmFailNull.loadRules()
        awaitIdle()
        assertEquals(
            UiMessage.Resource(UiErrorKey.LOAD_ALERT_RULES),
            vmFailNull.state.value.errorMessage
        )
    }

    /** Verifies delete rule success and failure. */
    @Test
    fun testDeleteRuleSuccessAndFailure() = io.healthplatform.pulsequery.runAsyncTest {
        var deleteCount = 0
        val engine = createUnconfinedMockEngine { req ->
            if (req.method == HttpMethod.Delete) {
                deleteCount++
                respond(content = "", status = HttpStatusCode.NoContent)
            } else {
                respond(
                    content = "[]",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val vm = AlertRulesViewModel(
            scope = this,
            alertRulesApi = AlertRulesApi(baseUrl = "http://localhost", httpClient = createClient(engine))
        )
        assertTrue(vm.canModifyRules(io.healthplatform.pulsequery.core.model.ClinicalRole.ADMIN))
        assertTrue(vm.canModifyRules(io.healthplatform.pulsequery.core.model.ClinicalRole.PHYSICIAN))
        assertFalse(vm.canModifyRules(io.healthplatform.pulsequery.core.model.ClinicalRole.ANALYST))
        vm.deleteRule(io.healthplatform.pulsequery.core.model.AlertRuleId("r-1"))
        awaitIdle()
        assertEquals(1, deleteCount)
        assertTrue(vm.state.value.rules.isEmpty())

        // Delete failure with message
        val engineFailMsg = createUnconfinedMockEngine { throw IllegalStateException("Cannot delete") }
        val vmFail1 = AlertRulesViewModel(
            scope = this,
            alertRulesApi = AlertRulesApi(baseUrl = "http://localhost", httpClient = createClient(engineFailMsg))
        )
        vmFail1.deleteRule("r-1")
        awaitIdle()
        assertEquals(
            UiMessage.ServerDetail(UiErrorKey.DELETE_ALERT_RULE, "Cannot delete"),
            vmFail1.state.value.errorMessage
        )

        // Delete failure with null message
        val engineFailNull = createUnconfinedMockEngine { throw RuntimeException(null as String?) }
        val vmFail2 = AlertRulesViewModel(
            scope = this,
            alertRulesApi = AlertRulesApi(baseUrl = "http://localhost", httpClient = createClient(engineFailNull))
        )
        vmFail2.deleteRule("r-1")
        awaitIdle()
        assertEquals(
            UiMessage.Resource(UiErrorKey.DELETE_ALERT_RULE),
            vmFail2.state.value.errorMessage
        )
    }

    /** Verifies create rule validation success and failure. */
    @Test
    fun testCreateRuleValidationSuccessAndFailure() = io.healthplatform.pulsequery.runAsyncTest {
        val engine = createUnconfinedMockEngine { req ->
            if (req.method == HttpMethod.Post) {
                respond(
                    content = sampleRuleJson,
                    status = HttpStatusCode.Created,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            } else {
                respond(
                    content = "[$sampleRuleJson]",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val vm = AlertRulesViewModel(
            scope = this,
            alertRulesApi = AlertRulesApi(baseUrl = "http://localhost", httpClient = createClient(engine))
        )

        // Validation errors
        vm.createRule(unitCategory = "   ", thresholdText = "85")
        assertEquals(UiMessage.Resource(UiErrorKey.ALERT_RULE_UNIT_REQUIRED), vm.state.value.dialogError)
        vm.clearDialogError()
        assertNull(vm.state.value.dialogError)

        vm.createRule(unitCategory = "ICU", thresholdText = "abc")
        assertEquals(UiMessage.Resource(UiErrorKey.ALERT_RULE_THRESHOLD_RANGE), vm.state.value.dialogError)

        vm.createRule(unitCategory = "ICU", thresholdText = "0.5")
        assertEquals(UiMessage.Resource(UiErrorKey.ALERT_RULE_THRESHOLD_RANGE), vm.state.value.dialogError)

        vm.createRule(unitCategory = "ICU", thresholdText = "101")
        assertEquals(UiMessage.Resource(UiErrorKey.ALERT_RULE_THRESHOLD_RANGE), vm.state.value.dialogError)

        // Success with default severity & onSuccess
        vm.createRule(unitCategory = " ICU ", thresholdText = "85")
        awaitIdle()
        assertNull(vm.state.value.dialogError)
        assertFalse(vm.state.value.isSaving)

        // Success with explicit severity & onSuccess callback
        var callbackInvoked = false
        vm.createRule(
            unitCategory = "ICU",
            thresholdText = "90",
            severity = AlertSeverity.CRITICAL,
            onSuccess = { callbackInvoked = true }
        )
        awaitIdle()
        assertTrue(callbackInvoked)

        // Failure with message
        val engineFailMsg = createUnconfinedMockEngine { throw IllegalStateException("Duplicate rule") }
        val vmFail1 = AlertRulesViewModel(
            scope = this,
            alertRulesApi = AlertRulesApi(baseUrl = "http://localhost", httpClient = createClient(engineFailMsg))
        )
        vmFail1.createRule(unitCategory = "ICU", thresholdText = "85")
        awaitIdle()
        assertEquals(
            UiMessage.ServerDetail(UiErrorKey.CREATE_ALERT_RULE, "Duplicate rule"),
            vmFail1.state.value.dialogError
        )

        // Failure with null message
        val engineFailNull = createUnconfinedMockEngine { throw RuntimeException(null as String?) }
        val vmFail2 = AlertRulesViewModel(
            scope = this,
            alertRulesApi = AlertRulesApi(baseUrl = "http://localhost", httpClient = createClient(engineFailNull))
        )
        vmFail2.createRule(unitCategory = "ICU", thresholdText = "85")
        awaitIdle()
        assertEquals(
            UiMessage.Resource(UiErrorKey.CREATE_ALERT_RULE),
            vmFail2.state.value.dialogError
        )
    }

    /** Verifies update rule validation success and failure. */
    @Test
    fun testUpdateRuleValidationSuccessAndFailure() = io.healthplatform.pulsequery.runAsyncTest {
        val engine = createUnconfinedMockEngine { req ->
            if (req.method == HttpMethod.Put) {
                respond(
                    content = sampleRuleJson,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            } else {
                respond(
                    content = "[$sampleRuleJson]",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val vm = AlertRulesViewModel(
            scope = this,
            alertRulesApi = AlertRulesApi(baseUrl = "http://localhost", httpClient = createClient(engine))
        )

        // Validation errors
        vm.updateRule("r-1", "  ", "80", AlertSeverity.WARNING, true)
        assertEquals(UiMessage.Resource(UiErrorKey.ALERT_RULE_UNIT_REQUIRED), vm.state.value.dialogError)

        vm.updateRule("r-1", "ICU", "notanumber", AlertSeverity.WARNING, true)
        assertEquals(UiMessage.Resource(UiErrorKey.ALERT_RULE_THRESHOLD_RANGE), vm.state.value.dialogError)

        vm.updateRule("r-1", "ICU", "0", AlertSeverity.WARNING, true)
        assertEquals(UiMessage.Resource(UiErrorKey.ALERT_RULE_THRESHOLD_RANGE), vm.state.value.dialogError)

        vm.updateRule("r-1", "ICU", "105", AlertSeverity.WARNING, true)
        assertEquals(UiMessage.Resource(UiErrorKey.ALERT_RULE_THRESHOLD_RANGE), vm.state.value.dialogError)

        // Success with default callback
        vm.updateRule("r-1", " ICU ", "80", AlertSeverity.WARNING, false)
        awaitIdle()
        assertNull(vm.state.value.dialogError)

        // Success with explicit callback
        var updatedCallback = false
        vm.updateRule("r-1", "ICU", "95", AlertSeverity.CRITICAL, true) {
            updatedCallback = true
        }
        awaitIdle()
        assertTrue(updatedCallback)

        // Failure with message
        val engineFailMsg = createUnconfinedMockEngine { throw IllegalStateException("Update rejected") }
        val vmFail1 = AlertRulesViewModel(
            scope = this,
            alertRulesApi = AlertRulesApi(baseUrl = "http://localhost", httpClient = createClient(engineFailMsg))
        )
        vmFail1.updateRule("r-1", "ICU", "80", AlertSeverity.WARNING, true)
        awaitIdle()
        assertEquals(
            UiMessage.ServerDetail(UiErrorKey.UPDATE_ALERT_RULE, "Update rejected"),
            vmFail1.state.value.dialogError
        )

        // Failure with null message
        val engineFailNull = createUnconfinedMockEngine { throw RuntimeException(null as String?) }
        val vmFail2 = AlertRulesViewModel(
            scope = this,
            alertRulesApi = AlertRulesApi(baseUrl = "http://localhost", httpClient = createClient(engineFailNull))
        )
        vmFail2.updateRule("r-1", "ICU", "80", AlertSeverity.WARNING, true)
        awaitIdle()
        assertEquals(
            UiMessage.Resource(UiErrorKey.UPDATE_ALERT_RULE),
            vmFail2.state.value.dialogError
        )
    }
}

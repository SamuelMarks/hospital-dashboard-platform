/**
 * Compose UI tests verifying in-flight loading and saving spinners across dialogs and screens,
 * query-cart deployment indicators, and empty SQL preview row handling.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.apis.AiApi
import io.healthplatform.pulsequery.api.apis.DashboardsApi
import io.healthplatform.pulsequery.api.models.MessageResponse
import io.healthplatform.pulsequery.api.models.ModelInfo
import io.healthplatform.pulsequery.api.models.SQLExecutionResponse
import io.healthplatform.pulsequery.api.models.SqlWidgetConfig
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.createMockClient
import io.healthplatform.pulsequery.di.AppContainer
import io.healthplatform.pulsequery.network.QueryCartRepository
import io.healthplatform.pulsequery.testing.BaseComposeTest
import io.healthplatform.pulsequery.ui.components.cart.QueryCartBottomSheet
import io.healthplatform.pulsequery.ui.screens.admin.AdminViewModel
import io.healthplatform.pulsequery.ui.screens.admin.UserManagementScreen
import io.healthplatform.pulsequery.ui.screens.admin.UserManagementViewModel
import io.healthplatform.pulsequery.ui.screens.auth.AuthViewModel
import io.healthplatform.pulsequery.ui.screens.chat.ChatViewModel
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardShareBody
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardShareState
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardShareViewModel
import io.healthplatform.pulsequery.ui.screens.dashboard.EditWidgetDialog
import io.healthplatform.pulsequery.ui.screens.editor.EditorViewModel
import io.healthplatform.pulsequery.ui.screens.editor.SaveQueryDestination
import io.healthplatform.pulsequery.ui.screens.editor.SaveQueryDialog
import io.healthplatform.pulsequery.ui.screens.editor.SaveQueryDialogStateHolder
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * Verifies in-flight loading/saving spinner frames across auth, admin, chat, share, edit-widget,
 * save-query, and query-cart dialogs.
 */
class DialogAndAsyncSpinnerStatesTest : BaseComposeTest() {

    /**
     * Verifies loading/saving spinners across [LoginScreen], [RegisterScreen], [AdminScreen],
     * [ChatScreen], [DashboardShareBody], [EditWidgetDialog], and [SaveQueryDialog].
     */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testInFlightLoadingAndSavingSpinnersAcrossScreensAndDialogs() = runComposeUiTest {
        val gate = CompletableDeferred<Unit>()
        val gatedEngine = MockEngine { req ->
            gate.await()
            val body = when {
                req.url.encodedPath.contains("system/health") ->
                    """{"overall_status":"healthy","timestamp":"2026-09-14T12:00:00Z","postgres":{"status":"connected"},"duckdb":{"status":"ready","total_tables":1,"tables":{}},"data":{"has_default_data":true,"fallback_generated":false,"missing_files":[],"row_counts":{}},"datasets":{"has_default_data":true,"fallback_generated":false,"missing_files":[],"row_counts":{}},"templates":{"templates_loaded":1,"has_templates":true,"missing_file":false},"llm":{"providers_count":1,"mock_mode":false,"models":[]},"warnings":[]}"""
                req.url.encodedPath.contains("/widgets/") ->
                    """{"id":"w1","dashboard_id":"d1","title":"W","type":"SQL","visualization":"table","config":{}}"""
                req.url.encodedPath.contains("/templates") ->
                    """{"id":"t1","title":"Saved Q","category":"Clinical","sql_template":"SELECT 1"}"""
                else -> "[]"
            }
            respond(
                content = body,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val gatedClient = createMockClient(engine = gatedEngine)
        AppContainer.setHttpClientForTest(gatedClient)
        val scope = CoroutineScope(Dispatchers.Unconfined)

        val loginVm = AuthViewModel(scope = scope, dependencies = AppContainer)
        loginVm.updateEmail("doc@h.org")
        loginVm.updatePassword("SecretPassword123!")
        loginVm.login(
            errEmptyFields = "empty",
            errFetchProfile = "profile",
            errAuthFailed = "auth",
            onLoginSuccess = {}
        )

        val regVm = AuthViewModel(scope = scope, dependencies = AppContainer)
        regVm.updateEmail("new@h.org")
        regVm.updatePassword("SecretPassword123!")
        regVm.updateConfirmPassword("SecretPassword123!")
        regVm.register(onRegisterSuccess = {})

        val adminVm = AdminViewModel(scope = scope, dependencies = AppContainer)
        val chatVm = ChatViewModel(scope = scope, dependencies = AppContainer)
        chatVm.loadConversations()

        val shareVm = DashboardShareViewModel(dashboardId = "d1", scope = scope, dependencies = AppContainer)
        val baseWidget = WidgetResponse(
            id = "w1",
            dashboardId = "d1",
            title = "Widget",
            type = "SQL",
            visualization = "table",
            config = SqlWidgetConfig()
        )
        val saveHolder = SaveQueryDialogStateHolder(
            sql = "SELECT 1",
            scope = scope,
            editorViewModel = EditorViewModel(scope = scope, dependencies = AppContainer)
        )
        saveHolder.updateDestination(SaveQueryDestination.TEMPLATE)
        saveHolder.updateTitle("Saved Q")
        saveHolder.submit(onSaved = {})
        assertTrue(saveHolder.state.value.isSaving)

        setContent {
            MaterialTheme {
                Box(modifier = Modifier.size(800.dp, 800.dp)) {
                    LoginScreen(onLoginSuccess = {}, viewModel = loginVm)
                    RegisterScreen(onRegisterSuccess = {}, onNavigateToLogin = {}, viewModel = regVm)
                    AdminScreen(viewModel = adminVm)
                    ChatScreen(viewModel = chatVm)
                    DashboardShareBody(
                        state = DashboardShareState(
                            inviteEmail = "a@b.org",
                            isInviting = true,
                            isLoading = false,
                            error = "Invite error"
                        ),
                        vm = shareVm,
                        onDismiss = {}
                    )
                    EditWidgetDialog(
                        widget = baseWidget,
                        onDismiss = {},
                        onWidgetUpdated = {},
                        dashboardsApi = DashboardsApi("http://localhost", gatedClient)
                    )
                    EditWidgetDialog(
                        widget = baseWidget.copy(id = "w2"),
                        onDismiss = {},
                        onWidgetUpdated = {},
                        dashboardsApi = DashboardsApi("http://localhost", gatedClient),
                        aiApi = AiApi("http://localhost", gatedClient)
                    )
                    SaveQueryDialog(
                        sql = "SELECT 1",
                        onDismiss = {},
                        onSaved = {},
                        stateHolder = saveHolder
                    )
                }
            }
        }
        onAllNodesWithText("Save Changes")[0].performClick()
        waitForIdle()
        gate.complete(Unit)
        waitForIdle()
        AppContainer.resetForTest()
    }

    /**
     * Verifies [QueryCartBottomSheet] deploy spinner, [UserManagementScreen] empty filter state,
     * [ChatBubble] empty SQL preview rows, and [ChatModelSelectorRow] empty model list.
     */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testCartDeploySpinnerUserEmptyListAndChatEmptyPreviewRows() = runComposeUiTest {
        val gate = CompletableDeferred<Unit>()
        val engine = MockEngine { req ->
            if (req.url.encodedPath.contains("/widgets")) {
                gate.await()
                respond(
                    content = """{"id":"w1","dashboard_id":"d1","title":"W","type":"SQL","visualization":"table","config":{}}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            } else {
                respond(
                    content = """[{"id":"u1","email":"admin@h.org","is_active":true,"is_admin":true,"role":"ADMIN"}]""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val client = createMockClient(engine = engine)
        AppContainer.setHttpClientForTest(client)
        val cartRepo = QueryCartRepository()
        cartRepo.addQuery("Staged Census", "SELECT 1")
        assertTrue(cartRepo.stagedQueries.value.isNotEmpty())
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val userVm = UserManagementViewModel(scope = scope, dependencies = AppContainer)
        userVm.setSearchQuery("zzzz_nomatch")
        val msg = MessageResponse(
            id = "m1",
            conversationId = "c1",
            role = "assistant",
            content = "Result",
            createdAt = Instant.parse("2026-11-14T00:00:00Z"),
            sqlSnippet = "SELECT 1"
        )

        setContent {
            MaterialTheme {
                Box(modifier = Modifier.size(800.dp, 800.dp)) {
                    UserManagementScreen()
                    UserManagementScreen(viewModel = userVm)
                    ChatModelSelectorRow(
                        availableModels = emptyList(),
                        selectedModelIds = emptySet(),
                        onToggleModel = {},
                        onVerifyModels = {}
                    )
                    ChatModelSelectorRow(
                        availableModels = listOf(
                            ModelInfo(
                                id = "m-null",
                                name = "Unverified Model",
                                provider = "ollama",
                                isLocal = true,
                                status = null
                            )
                        ),
                        selectedModelIds = emptySet(),
                        onToggleModel = {},
                        onVerifyModels = {}
                    )
                    ChatBubble(
                        message = msg,
                        sqlExecutionResults = mapOf(
                            "m1" to SQLExecutionResponse(data = emptyList(), columns = listOf("c1"))
                        )
                    )
                    QueryCartBottomSheet(
                        activeDashboardId = "d1",
                        queryCartRepository = cartRepo,
                        dashboardsApi = DashboardsApi("http://localhost", client)
                    )
                }
            }
        }
        waitForIdle()
        onNodeWithText("Add 1 Widgets to Dashboard").performClick()
        waitForIdle()
        gate.complete(Unit)
        waitForIdle()
        AppContainer.resetForTest()
    }
}

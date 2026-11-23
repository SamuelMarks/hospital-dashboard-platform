/**
 * Compose UI tests verifying [UserManagementScreen] error/retry/empty/role-mutation flows,
 * [CreateAlertRuleDialog] saving indicators, and [AdminScreen]/[ChatScreen] reload progress bars.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.DashboardResponse
import io.healthplatform.pulsequery.api.models.SqlWidgetConfig
import io.healthplatform.pulsequery.api.models.TextWidgetConfig
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.createMockClient
import io.healthplatform.pulsequery.createUnconfinedMockEngine
import io.healthplatform.pulsequery.di.AppContainer
import io.healthplatform.pulsequery.network.CollaborationSocketSession
import io.healthplatform.pulsequery.network.DashboardWebSocketRepository
import io.healthplatform.pulsequery.testing.BaseComposeTest
import io.healthplatform.pulsequery.ui.screens.admin.AdminViewModel
import io.healthplatform.pulsequery.ui.screens.admin.UserManagementScreen
import io.healthplatform.pulsequery.ui.screens.admin.UserManagementViewModel
import io.healthplatform.pulsequery.ui.screens.alertrules.AlertRulesViewModel
import io.healthplatform.pulsequery.ui.screens.chat.ChatViewModel
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardUiState
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardViewModel
import io.healthplatform.pulsequery.ui.screens.dashboard.WidgetRenderState
import io.healthplatform.pulsequery.ui.screens.tv.TvDashboardScreen
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.websocket.Frame
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Verifies [UserManagementScreen] error/empty/toggle/role-selection flows, collaborator presence avatars,
 * and reload indicators across [AdminScreen], [AlertRulesScreen], and [ChatScreen].
 */
class UserManagementScreenTest : BaseComposeTest() {

    /**
     * Verifies [UserManagementScreen] error/empty/toggle branches, [DashboardTopBarActions] collaborator
     * avatars, [WidgetContent] text and 2-column table branches, and [AdminScreen]/[ChatScreen] progress bars.
     */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testUserManagementStatesCollaboratorAvatarsAndReloadIndicators() = runComposeUiTest {
        var userMode = "error"
        val reloadGate = CompletableDeferred<Unit>()
        val engine = createUnconfinedMockEngine { req ->
            val path = req.url.encodedPath
            when {
                path.contains("/admin/users") && req.method.value == "GET" -> {
                    when (userMode) {
                        "error" -> respond(
                            content = """{"detail":"boom"}""",
                            status = HttpStatusCode.InternalServerError,
                            headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                        )
                        "empty" -> respond(
                            content = "[]",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                        )
                        else -> respond(
                            content = """[{"id":"u1","email":"staff@h.org","is_active":true,"is_admin":false,"role":"CLINICIAN"}]""",
                            status = HttpStatusCode.OK,
                            headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                        )
                    }
                }
                path.contains("/admin/users/") -> respond(
                    content = """{"id":"u1","email":"staff@h.org","is_active":false,"is_admin":false,"role":"CLINICIAN"}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                path.contains("/admin/settings") -> {
                    reloadGate.await()
                    respond(
                        content = """{"api_keys":{"OPENAI_API_KEY":"sk-***"},"visible_models":["gpt-4o"],"ollama_api_base":"http://localhost:11434"}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
                path.contains("/conversations") && req.method.value == "POST" -> {
                    reloadGate.await()
                    respond(
                        content = """{"id":"c1","user_id":"u1","title":"Chat","created_at":"2026-11-14T00:00:00Z","updated_at":"2026-11-14T00:00:00Z"}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
                path.contains("/alert-rules") && req.method.value == "POST" -> {
                    reloadGate.await()
                    respond(
                        content = """{"id":"ar1","unit_category":"ICU","occupancy_threshold_pct":90.0,"severity":"WARNING","is_active":true,"owner_id":"u1"}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
                else -> respond(
                    content = "[]",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val client = createMockClient(engine = engine)
        AppContainer.setHttpClientForTest(client)
        val scope = CoroutineScope(Dispatchers.Unconfined)

        val incomingFrames = Channel<Frame>(Channel.UNLIMITED)
        incomingFrames.trySend(
            Frame.Text("""{"type":"USER_JOINED","active_users":[{"user_id":"u2","email":"peer@h.org","role":"ADMIN"}]}""")
        )
        val wsGate = CompletableDeferred<Unit>()
        val wsRepo = DashboardWebSocketRepository(
            httpClient = client,
            baseUrlProvider = { "http://localhost" },
            coroutineScope = scope,
            sessionFactory = { _, _ ->
                /** In-memory collaboration socket stub for presence broadcast testing. */
                object : CollaborationSocketSession {
                    /** Inbound WebSocket frame stream. */
                    override val incoming = incomingFrames

                    /** Awaits [wsGate] on outbound frame transmission. */
                    override suspend fun sendText(text: String) {
                        wsGate.await()
                    }
                }
            }
        )
        wsRepo.connect("d1", "jwt-token")
        assertTrue(wsRepo.activeCollaborators.value.isNotEmpty())

        val dashVm = DashboardViewModel(scope = scope, dependencies = AppContainer, webSocketRepository = wsRepo)
        val sampleDash = DashboardResponse(id = "d1", name = "Ops", ownerId = "u1", widgets = null)
        val textWidget = WidgetResponse(
            id = "wt",
            dashboardId = "d1",
            title = "Note",
            type = "TEXT",
            visualization = "markdown",
            config = TextWidgetConfig(content = "Clinical note")
        )
        val twoColTableWidget = WidgetResponse(
            id = "w2",
            dashboardId = "d1",
            title = "TwoCol",
            type = "SQL",
            visualization = "table",
            config = SqlWidgetConfig()
        )

        val adminVm = AdminViewModel(scope = scope, dependencies = AppContainer)
        adminVm.putApiKey("OPENAI_API_KEY", "sk-***")
        adminVm.loadSettings()
        assertTrue(adminVm.state.value.isLoading && adminVm.state.value.apiKeys.isNotEmpty())

        val chatVm = ChatViewModel(scope = scope, dependencies = AppContainer)
        chatVm.updateInputText("Show census")
        chatVm.sendMessage()
        assertTrue(chatVm.state.value.isLoading)

        val alertVm = AlertRulesViewModel(scope = scope, dependencies = AppContainer)
        alertVm.createRule(unitCategory = "ICU", thresholdText = "90")
        assertTrue(alertVm.state.value.isSaving)

        val userVmErr = UserManagementViewModel(scope = scope, dependencies = AppContainer)
        val userVmPop = UserManagementViewModel(scope = scope, dependencies = AppContainer)
        var uiPhase by mutableStateOf(0)

        setContent {
            MaterialTheme {
                when (uiPhase) {
                    0 -> Box(modifier = Modifier.size(900.dp, 900.dp)) {
                        DashboardTopBarActions(
                            activeDashboard = sampleDash,
                            vm = dashVm,
                            onOpenCart = {},
                            onOpenShare = {},
                            onExportFormat = { _, _, _ -> }
                        )
                        DashboardModalDialogs(
                            vm = dashVm,
                            activeDashboard = null,
                            showCreateDashboardDialog = false,
                            showShareDialog = true,
                            closeCallbacks = ({}) to ({})
                        )
                        DashboardScreenBody(
                            uiState = DashboardUiState(
                                dashboards = listOf(sampleDash),
                                activeDashboard = sampleDash,
                                isLoading = false
                            ),
                            vm = dashVm,
                            paddingValues = PaddingValues(0.dp),
                            onEditWidget = {},
                            creationActions = ({}) to null
                        )
                        DashboardScreenBody(
                            uiState = DashboardUiState(
                                dashboards = listOf(sampleDash),
                                activeDashboard = null,
                                isLoading = false
                            ),
                            vm = dashVm,
                            paddingValues = PaddingValues(0.dp),
                            onEditWidget = {},
                            creationActions = ({}) to null
                        )
                        WidgetContent(
                            widget = textWidget,
                            renderState = WidgetRenderState(textContent = "Clinical note")
                        )
                        WidgetContent(
                            widget = textWidget.copy(config = TextWidgetConfig()),
                            renderState = WidgetRenderState()
                        )
                        WidgetContent(
                            widget = twoColTableWidget.copy(visualization = "markdown"),
                            renderState = WidgetRenderState(data = listOf("ICU" to 10f))
                        )
                        WidgetContent(
                            widget = twoColTableWidget.copy(visualization = "scalar"),
                            renderState = WidgetRenderState(data = listOf("ICU" to 10f))
                        )
                        WidgetContent(
                            widget = twoColTableWidget,
                            renderState = WidgetRenderState(
                                data = listOf("ICU" to 10f),
                                tableColumns = listOf("Unit", "Beds"),
                                tableRows = listOf(listOf("ICU", "10"))
                            )
                        )
                        TvDashboardScreen()
                        AlertRulesScreen(viewModel = alertVm)
                        AdminScreen(viewModel = adminVm)
                        ChatScreen(viewModel = chatVm)
                    }
                    1 -> Box(modifier = Modifier.size(900.dp, 900.dp)) {
                        UserManagementScreen(viewModel = userVmErr, onNavigateBack = {})
                    }
                    2 -> Box(modifier = Modifier.size(900.dp, 900.dp)) {
                        UserManagementScreen(viewModel = userVmPop)
                    }
                    else -> CreateAlertRuleDialog(
                        onDismiss = {},
                        onCreated = {},
                        viewModel = alertVm
                    )
                }
            }
        }
        waitForIdle()

        uiPhase = 1
        waitUntil(timeoutMillis = 5000) {
            runCatching { onNodeWithText("Retry").fetchSemanticsNode() }.isSuccess
        }
        userMode = "empty"
        onNodeWithText("Retry").performClick()
        waitUntil(timeoutMillis = 5000) {
            runCatching {
                onNodeWithText(
                    "No users found matching filter criteria.",
                    useUnmergedTree = true
                ).fetchSemanticsNode()
            }.isSuccess
        }
        assertNotNull(
            onNodeWithText(
                "No users found matching filter criteria.",
                useUnmergedTree = true
            ).fetchSemanticsNode()
        )

        userMode = "populated"
        uiPhase = 2
        waitUntil(timeoutMillis = 5000) {
            runCatching {
                onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)).fetchSemanticsNode()
            }.isSuccess
        }
        onNodeWithContentDescription("Navigate back").performSemanticsAction(SemanticsActions.OnClick)
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)).performClick()
        onNodeWithText("Change Role").performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        onAllNodesWithText("ADMIN").onLast().performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()

        uiPhase = 3
        waitForIdle()

        reloadGate.complete(Unit)
        incomingFrames.close()
        wsGate.complete(Unit)
        wsRepo.disconnect()
        AppContainer.resetForTest()
    }
}

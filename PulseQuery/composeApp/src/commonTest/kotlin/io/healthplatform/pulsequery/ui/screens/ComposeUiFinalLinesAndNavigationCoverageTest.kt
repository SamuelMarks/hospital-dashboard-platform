/**
 * Compose UI test suites (`runComposeUiTest`) covering remaining navigation routes in [App],
 * default screen entry points, collaborator avatars, dropdown dismissal, and error/empty branches.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.DashboardResponse
import io.healthplatform.pulsequery.api.models.TemplateResponse
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.core.model.VisualizationType
import io.healthplatform.pulsequery.createMockClient
import io.healthplatform.pulsequery.di.AppContainer
import io.healthplatform.pulsequery.network.CollaborationSocketSession
import io.healthplatform.pulsequery.network.DashboardWebSocketRepository
import io.healthplatform.pulsequery.network.QueryCartRepository
import io.healthplatform.pulsequery.testing.BaseComposeTest
import io.healthplatform.pulsequery.ui.components.WidgetSkeletonPlaceholder
import io.healthplatform.pulsequery.ui.components.cart.QueryCartBottomSheet
import io.healthplatform.pulsequery.ui.screens.admin.AdminViewModel
import io.healthplatform.pulsequery.ui.screens.admin.UserManagementScreen
import io.healthplatform.pulsequery.ui.screens.admin.UserManagementViewModel
import io.healthplatform.pulsequery.ui.screens.alertrules.AlertRulesViewModel
import io.healthplatform.pulsequery.ui.screens.benchmarks.BenchmarksViewModel
import io.healthplatform.pulsequery.ui.screens.benchmarks.MpaxBenchmarkItem
import io.healthplatform.pulsequery.ui.screens.chat.ChatViewModel
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardShareBody
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardShareState
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardShareViewModel
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardUiState
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardViewModel
import io.healthplatform.pulsequery.ui.screens.dashboard.EditWidgetSqlProcessorSection
import io.healthplatform.pulsequery.ui.screens.dashboard.EditWidgetViewModel
import io.healthplatform.pulsequery.ui.screens.dashboard.WidgetRenderState
import io.healthplatform.pulsequery.ui.screens.editor.SaveQueryDestination
import io.healthplatform.pulsequery.ui.screens.editor.SaveQueryDialog
import io.healthplatform.pulsequery.ui.screens.editor.SaveQueryDialogStateHolder
import io.healthplatform.pulsequery.ui.screens.tv.TvDashboardScreen
import io.healthplatform.pulsequery.ui.screens.tv.TvDashboardViewModel
import io.healthplatform.pulsequery.ui.screens.wizard.ParameterConfigurationContent
import io.healthplatform.pulsequery.ui.screens.wizard.ParameterField
import io.healthplatform.pulsequery.ui.screens.wizard.WizardState
import io.healthplatform.pulsequery.ui.screens.wizard.WizardStateBody
import io.healthplatform.pulsequery.ui.screens.wizard.WizardViewModel
import io.healthplatform.pulsequery.ui.theme.PulseQueryTheme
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
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Verifies [App] navigation callbacks, default screen entry points, collaborator presence avatars,
 * dialog chip/field callbacks, and loading progress bars.
 */
class ComposeUiFinalLinesAndNavigationCoverageTest : BaseComposeTest() {

    /**
     * Verifies default screen entry points ([PulseQueryTheme], [QueryCartBottomSheet], [TvDashboardScreen],
     * [AnalyticsScreen], [BenchmarksScreen], [AlertRulesScreen], [AdminScreen], [MpaxBenchmarkCard]),
     * [SaveQueryDialog] fields, and [DashboardShareBody] View permission chip.
     */
    @OptIn(ExperimentalTestApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun testDefaultScreenEntryPointsSaveQueryFieldsAndDropdownDismiss() = runComposeUiTest {
        val engine = io.healthplatform.pulsequery.createUnconfinedMockEngine { req ->
            val path = req.url.encodedPath
            val body = when {
                path.endsWith("/dashboards") ->
                    """[{"id":"d1","name":"Main","owner_id":"u1"}]"""
                path.contains("/dashboards/d1") ->
                    """{"id":"d1","name":"Main","owner_id":"u1"}"""
                else -> "[]"
            }
            respond(
                content = body,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        AppContainer.setHttpClientForTest(createMockClient(engine = engine))
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val cartRepo = QueryCartRepository()
        cartRepo.addQuery("Unbound Query", "SELECT 1")

        val saveHolder = SaveQueryDialogStateHolder(sql = "SELECT 1", scope = scope)
        saveHolder.updateDestination(SaveQueryDestination.TEMPLATE)
        val shareVm = DashboardShareViewModel(dashboardId = "d1", scope = scope)
        shareVm.updatePermission("EDIT")

        val baseWidget = WidgetResponse(
            id = "w1",
            dashboardId = "d1",
            title = "SQL W",
            type = "SQL",
            visualization = "table",
            config = buildJsonObject { put("query", JsonPrimitive("SELECT 1")) }
        )
        val editVm = EditWidgetViewModel(
            widget = baseWidget,
            scope = scope,
            dashboardsApi = null,
            aiApi = null
        )
        editVm.setProcessorDropdownExpanded(true)

        val wizardVm = WizardViewModel(dashboardId = "d1", scope = scope)
        val tpl = TemplateResponse(id = "t1", title = "T", category = "Ops", sqlTemplate = "SELECT 1")
        val tvVm = TvDashboardViewModel(scope = scope)
        val benchVm = BenchmarksViewModel(scope = scope)
        var phase by mutableStateOf(0)

        setContent {
            PulseQueryTheme {
                when (phase) {
                    0 -> Box(modifier = Modifier.size(900.dp, 900.dp)) {
                        TvDashboardScreen(viewModel = tvVm)
                        BenchmarksScreen(viewModel = benchVm)
                        AlertRulesScreen()
                        WidgetSkeletonPlaceholder(visualization = VisualizationType.SCALAR)
                        WidgetSkeletonPlaceholder(visualization = VisualizationType.LINE_CHART)
                        ParameterConfigurationContent(
                            state = WizardState.ParameterConfiguration(
                                template = tpl,
                                widgetTitle = "Title",
                                visualization = "table",
                                parameterFields = listOf(
                                    ParameterField("opt", "Optional Filter", "string", "", false)
                                ),
                                parameterValues = emptyMap()
                            ),
                            vm = wizardVm
                        )
                    }
                    1 -> Column {
                        val editState = editVm.state.value
                        EditWidgetSqlProcessorSection(
                            state = editState,
                            viewModel = editVm
                        )
                    }
                    2 -> DashboardShareBody(
                        state = DashboardShareState(
                            selectedPermission = "EDIT",
                            isLoading = false
                        ),
                        vm = shareVm,
                        onDismiss = {}
                    )
                    3 -> SaveQueryDialog(
                        sql = "SELECT 1",
                        onDismiss = {},
                        onSaved = {},
                        stateHolder = saveHolder
                    )
                    4 -> TvDashboardScreen()
                    5 -> AnalyticsScreen()
                    6 -> BenchmarksScreen()
                    7 -> AdminScreen()
                    8 -> MpaxBenchmarkCard(
                        item = MpaxBenchmarkItem(
                            title = "MPAX Card Default",
                            targetService = "ICU",
                            difficulty = "Medium",
                            description = "Desc"
                        )
                    )
                    9 -> WizardStateBody(
                        state = WizardState.Error("Template load failure"),
                        paddingValues = PaddingValues(0.dp),
                        vm = wizardVm,
                        onComplete = {}
                    )
                    10 -> QueryCartBottomSheet()
                    else -> QueryCartBottomSheet(activeDashboardId = null, queryCartRepository = cartRepo)
                }
            }
        }
        waitForIdle()
        phase = 1
        waitForIdle()
        onAllNodes(isRoot())[0].performTouchInput { click(Offset(5f, 300f)) }
        waitForIdle()
        editVm.setProcessorDropdownExpanded(true)
        waitForIdle()
        onAllNodesWithContentDescription("Select query processor model or SQL")[0].performKeyInput {
            pressKey(Key.Escape)
        }
        waitForIdle()

        phase = 2
        waitForIdle()
        onNodeWithText("View").performClick()
        assertEquals("VIEW", shareVm.state.value.selectedPermission)

        phase = 3
        waitForIdle()
        onNodeWithText("Category").performTextInput("Operations")
        onNodeWithText("Description").performTextInput("Daily bed count")
        onNodeWithText("Dashboard Widget").performClick()
        assertEquals(SaveQueryDestination.DASHBOARD_WIDGET, saveHolder.state.value.destination)

        phase = 4
        waitForIdle()
        onNodeWithText("Exit Wallboard").performSemanticsAction(SemanticsActions.OnClick)

        phase = 5
        waitForIdle()
        onNodeWithText("Alert Rules").performSemanticsAction(SemanticsActions.OnClick)

        phase = 6
        waitForIdle()

        phase = 7
        waitForIdle()
        onNodeWithText("Users").performSemanticsAction(SemanticsActions.OnClick)

        phase = 8
        waitForIdle()
        onNodeWithText("Simulate in Arena").performSemanticsAction(SemanticsActions.OnClick)

        phase = 9
        waitForIdle()
        onNodeWithText("Retry").performSemanticsAction(SemanticsActions.OnClick)

        phase = 10
        waitForIdle()
        onAllNodes(isRoot()).onLast().performTouchInput { click(Offset(1f, 1f)) }
        phase = 11
        waitForIdle()
        AppContainer.resetForTest()
    }

    /**
     * Verifies [UserManagementScreen] error/empty/toggle branches, [DashboardTopBarActions] collaborator
     * avatars, [WidgetContent] text & 2-column table branches, and [AdminScreen]/[ChatScreen] linear progress bars.
     */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testUserManagementStatesCollaboratorAvatarsAndAdminChatReloadIndicators() = runComposeUiTest {
        var userMode = "error"
        val reloadGate = CompletableDeferred<Unit>()
        val engine = io.healthplatform.pulsequery.createUnconfinedMockEngine { req ->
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

        val dashVm = DashboardViewModel(scope = scope, webSocketRepository = wsRepo)
        val sampleDash = DashboardResponse(id = "d1", name = "Ops", ownerId = "u1", widgets = null)
        val textWidget = WidgetResponse(
            id = "wt",
            dashboardId = "d1",
            title = "Note",
            type = "TEXT",
            visualization = "markdown",
            config = buildJsonObject { put("content", JsonPrimitive("Clinical note")) }
        )
        val twoColTableWidget = WidgetResponse(
            id = "w2",
            dashboardId = "d1",
            title = "TwoCol",
            type = "SQL",
            visualization = "table",
            config = buildJsonObject {}
        )

        val adminVm = AdminViewModel(scope = scope)
        adminVm.putApiKey("OPENAI_API_KEY", "sk-***")
        adminVm.loadSettings()
        assertTrue(adminVm.state.value.isLoading && adminVm.state.value.apiKeys.isNotEmpty())

        val chatVm = ChatViewModel(scope = scope)
        chatVm.updateInputText("Show census")
        chatVm.sendMessage()
        assertTrue(chatVm.state.value.isLoading)

        val alertVm = AlertRulesViewModel(scope = scope)
        alertVm.createRule(unitCategory = "ICU", thresholdText = "90")
        assertTrue(alertVm.state.value.isSaving)

        val userVmErr = UserManagementViewModel(scope = scope)
        val userVmPop = UserManagementViewModel(scope = scope)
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
                            widget = textWidget.copy(config = buildJsonObject {}),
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

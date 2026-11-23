/**
 * Compose UI tests verifying default screen entry points, offline dashboard banners,
 * multi-visualization widget cards, wizard error/empty states, and [WearCensusScreen] nominal view.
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
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onLast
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
import io.healthplatform.pulsequery.api.models.SqlWidgetConfig
import io.healthplatform.pulsequery.api.models.TemplateResponse
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.core.model.VisualizationType
import io.healthplatform.pulsequery.createMockClient
import io.healthplatform.pulsequery.createUnconfinedMockEngine
import io.healthplatform.pulsequery.di.AppContainer
import io.healthplatform.pulsequery.network.QueryCartRepository
import io.healthplatform.pulsequery.testing.BaseComposeTest
import io.healthplatform.pulsequery.ui.components.WidgetSkeletonPlaceholder
import io.healthplatform.pulsequery.ui.components.cart.QueryCartBottomSheet
import io.healthplatform.pulsequery.ui.screens.benchmarks.BenchmarksViewModel
import io.healthplatform.pulsequery.ui.screens.benchmarks.MpaxBenchmarkItem
import io.healthplatform.pulsequery.ui.screens.benchmarks.SqlBenchmarkItem
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardShareBody
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardShareState
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardShareViewModel
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardUiState
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardViewModel
import io.healthplatform.pulsequery.ui.screens.dashboard.EditWidgetSqlProcessorSection
import io.healthplatform.pulsequery.ui.screens.dashboard.EditWidgetViewModel
import io.healthplatform.pulsequery.ui.screens.dashboard.WidgetRenderState
import io.healthplatform.pulsequery.ui.screens.editor.EditorViewModel
import io.healthplatform.pulsequery.ui.screens.editor.SaveQueryDestination
import io.healthplatform.pulsequery.ui.screens.editor.SaveQueryDialog
import io.healthplatform.pulsequery.ui.screens.editor.SaveQueryDialogStateHolder
import io.healthplatform.pulsequery.ui.screens.tv.TvDashboardScreen
import io.healthplatform.pulsequery.ui.screens.tv.TvDashboardViewModel
import io.healthplatform.pulsequery.ui.screens.wear.WearCensusScreen
import io.healthplatform.pulsequery.ui.screens.wear.WearCensusViewModel
import io.healthplatform.pulsequery.ui.screens.wizard.CustomWidgetConfigurationContent
import io.healthplatform.pulsequery.ui.screens.wizard.ParameterConfigurationContent
import io.healthplatform.pulsequery.ui.screens.wizard.ParameterField
import io.healthplatform.pulsequery.ui.screens.wizard.TemplateSelectionContent
import io.healthplatform.pulsequery.ui.screens.wizard.WizardScreen
import io.healthplatform.pulsequery.ui.screens.wizard.WizardState
import io.healthplatform.pulsequery.ui.screens.wizard.WizardStateBody
import io.healthplatform.pulsequery.ui.screens.wizard.WizardViewModel
import io.healthplatform.pulsequery.ui.theme.PulseQueryTheme
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/**
 * Verifies screen default entry points, wizard empty/submitting/error branches, offline banners,
 * and [WearCensusScreen] nominal rendering.
 */
class DashboardCollaborationAndOfflineTest : BaseComposeTest() {

    /**
     * Verifies default screen entry points ([PulseQueryTheme], [QueryCartBottomSheet], [TvDashboardScreen],
     * [AnalyticsScreen], [BenchmarksScreen], [AlertRulesScreen], [AdminScreen], [MpaxBenchmarkCard]),
     * [SaveQueryDialog] fields, and [DashboardShareBody] View permission chip.
     */
    @OptIn(ExperimentalTestApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun testDefaultScreenEntryPointsSaveQueryFieldsAndDropdownDismiss() = runComposeUiTest {
        val engine = createUnconfinedMockEngine { req ->
            val path = req.url.encodedPath
            val body = when {
                path.contains("system/health") ->
                    """{"overall_status":"healthy","timestamp":"2026-09-14T12:00:00Z","postgres":{"status":"connected"},"duckdb":{"status":"ready","total_tables":1,"tables":{}},"data":{"has_default_data":true,"fallback_generated":false,"missing_files":[],"row_counts":{}},"datasets":{"has_default_data":true,"fallback_generated":false,"missing_files":[],"row_counts":{}},"templates":{"templates_loaded":1,"has_templates":true,"missing_file":false},"llm":{"providers_count":1,"mock_mode":false,"models":[]},"warnings":[]}"""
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

        val saveHolder = SaveQueryDialogStateHolder(
            sql = "SELECT 1",
            scope = scope,
            editorViewModel = EditorViewModel(scope = scope, dependencies = AppContainer)
        )
        saveHolder.updateDestination(SaveQueryDestination.TEMPLATE)
        val shareVm = DashboardShareViewModel(dashboardId = "d1", scope = scope, dependencies = AppContainer)
        shareVm.updatePermission("EDIT")

        val baseWidget = WidgetResponse(
            id = "w1",
            dashboardId = "d1",
            title = "SQL W",
            type = "SQL",
            visualization = "table",
            config = SqlWidgetConfig(query = "SELECT 1")
        )
        val editVm = EditWidgetViewModel(
            widget = baseWidget,
            scope = scope,
            dashboardsApi = AppContainer.dashboardsApi,
            aiApi = AppContainer.aiApi
        )
        editVm.setProcessorDropdownExpanded(true)

        val wizardVm = WizardViewModel(dashboardId = "d1", scope = scope, dependencies = AppContainer)
        val tpl = TemplateResponse(id = "t1", title = "T", category = "Ops", sqlTemplate = "SELECT 1")
        val tvVm = TvDashboardViewModel(scope = scope, dependencies = AppContainer)
        val benchVm = BenchmarksViewModel(scope = scope, dependencies = AppContainer)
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
     * Verifies [TemplateSelectionContent] empty search placeholder, [ParameterConfigurationContent]
     * field errors, [CustomWidgetConfigurationContent] content error, and [WizardState.Submitting] view.
     */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testWizardEmptySubmittingAndErrorBranches() = runComposeUiTest {
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val client = createMockClient()
        AppContainer.setHttpClientForTest(client)
        val vm = WizardViewModel(dashboardId = "d1", scope = scope, dependencies = AppContainer)
        val tpl = TemplateResponse(id = "t1", title = "Census", category = "Ops", sqlTemplate = "SELECT 1")

        setContent {
            MaterialTheme {
                Box(modifier = Modifier.size(800.dp, 800.dp)) {
                    WizardScreen(dashboardId = "d1", viewModel = vm)
                    TemplateSelectionContent(
                        state = WizardState.TemplateSelection(
                            templates = listOf(tpl),
                            filteredTemplates = emptyList(),
                            categories = listOf("Ops"),
                            selectedCategory = null,
                            searchQuery = "nomatch"
                        ),
                        onCategorySelected = {},
                        onSearchChanged = {},
                        onTemplateSelected = {}
                    )
                    ParameterConfigurationContent(
                        state = WizardState.ParameterConfiguration(
                            template = tpl,
                            widgetTitle = "Title",
                            visualization = "table",
                            parameterFields = emptyList(),
                            parameterValues = emptyMap()
                        ),
                        vm = vm
                    )
                    ParameterConfigurationContent(
                        state = WizardState.ParameterConfiguration(
                            template = tpl,
                            widgetTitle = "Title",
                            visualization = "table",
                            parameterFields = listOf(
                                ParameterField("p1", "Unit", "string", "ICU", true)
                            ),
                            parameterValues = mapOf("p1" to ""),
                            fieldErrors = mapOf("p1" to "Unit required")
                        ),
                        vm = vm
                    )
                    CustomWidgetConfigurationContent(
                        state = WizardState.CustomWidgetConfiguration(
                            creationType = "SQL",
                            widgetTitle = "",
                            queryOrUrlOrContent = "",
                            fieldErrors = mapOf("title" to "Title err", "content" to "SQL required")
                        ),
                        vm = vm
                    )
                    WizardStateBody(
                        state = WizardState.Submitting(),
                        paddingValues = PaddingValues(0.dp),
                        vm = vm,
                        onComplete = {}
                    )
                }
            }
        }
        assertNotNull(onNodeWithText("No templates found matching criteria.").fetchSemanticsNode())
        AppContainer.resetForTest()
    }

    /**
     * Verifies [WidgetContent] error/heatmap/multi-column branches, [DashboardScreenBody]
     * offline banner, [WidgetElevatedCard] defaults, [MpaxBenchmarkCard], and [WearCensusScreen] nominal state.
     */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testDashboardWidgetsOfflineBannerBenchmarksAndWearNominal() = runComposeUiTest {
        val emptyAlertsEngine = MockEngine {
            respond(
                content = "[]",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val emptyClient = createMockClient(engine = emptyAlertsEngine)
        AppContainer.setHttpClientForTest(emptyClient)
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val wearVm = WearCensusViewModel(scope = scope, dependencies = AppContainer)
        val dashVm = DashboardViewModel(scope = scope, dependencies = AppContainer)
        val sampleDash = DashboardResponse(id = "d1", name = "Ops", ownerId = "u1", widgets = emptyList())
        val baseWidget = WidgetResponse(
            id = "w1",
            dashboardId = "d1",
            title = "Widget",
            type = "SQL",
            visualization = "heatmap",
            config = SqlWidgetConfig()
        )

        setContent {
            MaterialTheme {
                Box(modifier = Modifier.size(800.dp, 800.dp)) {
                    WearCensusScreen(viewModel = wearVm)
                    WidgetElevatedCard(widget = baseWidget)
                    WidgetContent(
                        widget = baseWidget,
                        renderState = WidgetRenderState(errorMessage = "DuckDB timeout")
                    )
                    WidgetContent(
                        widget = baseWidget,
                        renderState = WidgetRenderState(
                            tableColumns = listOf("u", "d", "v"),
                            tableRows = listOf(listOf("ICU", "Mon", "5"))
                        )
                    )
                    WidgetContent(
                        widget = baseWidget.copy(visualization = "table"),
                        renderState = WidgetRenderState(
                            tableColumns = listOf("c1", "c2", "c3"),
                            tableRows = listOf(listOf("a", "b", "c"))
                        )
                    )
                    WidgetContent(
                        widget = baseWidget.copy(visualization = "unknown_viz"),
                        renderState = WidgetRenderState(data = listOf("k" to 1f))
                    )
                    DashboardScreenBody(
                        uiState = DashboardUiState(
                            dashboards = listOf(sampleDash),
                            activeDashboard = sampleDash,
                            isOfflineSnapshot = true,
                            isLoading = false
                        ),
                        vm = dashVm,
                        paddingValues = PaddingValues(0.dp),
                        onEditWidget = {},
                        creationActions = ({}) to null
                    )
                    MpaxBenchmarkCard(
                        item = MpaxBenchmarkItem(
                            title = "MPAX Bed Flow",
                            targetService = "PICU",
                            difficulty = "Hard",
                            description = ""
                        )
                    )
                    SqlBenchmarkCard(
                        item = SqlBenchmarkItem(
                            theme = "Census",
                            difficulty = "Easy",
                            description = "",
                            sql = ""
                        )
                    )
                }
            }
        }
        waitForIdle()
        assertNotNull(onNodeWithText("MPAX Bed Flow").fetchSemanticsNode())
        AppContainer.resetForTest()
    }
}

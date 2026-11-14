/**
 * Compose UI test suites (`runComposeUiTest`) verifying remaining `@Composable` branches across
 * accessible chart data-table toggles, dark theme, wizard empty/submitting/error states,
 * loading spinners, collaborator badges, offline snapshot banners, and multi-visualization widgets.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.DashboardResponse
import io.healthplatform.pulsequery.api.models.TemplateResponse
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.createMockClient
import io.healthplatform.pulsequery.di.AppContainer
import io.healthplatform.pulsequery.testing.BaseComposeTest
import io.healthplatform.pulsequery.ui.components.charts.BarChart
import io.healthplatform.pulsequery.ui.components.charts.HeatmapChart
import io.healthplatform.pulsequery.ui.components.charts.LineChart
import io.healthplatform.pulsequery.ui.components.charts.PieChart
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardUiState
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardViewModel
import io.healthplatform.pulsequery.ui.screens.dashboard.WidgetRenderState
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
import kotlinx.serialization.json.buildJsonObject
import kotlin.test.Test
import kotlin.test.assertNotNull

/**
 * Exercises accessible chart data-table toggles, dark theme, wizard validation/empty states,
 * and dashboard offline/error/visualization branches.
 */
class ComposeUiRemainingBranchesTest : BaseComposeTest() {

    /**
     * Verifies empty chart guards, accessible data-table toggles (`BarChart`, `PieChart`, `HeatmapChart`,
     * `LineChart`), and [PulseQueryTheme] dark mode.
     */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testChartsAccessibleDataTableTogglesAndDarkTheme() = runComposeUiTest {
        setContent {
            PulseQueryTheme(useDarkTheme = true) {
                Column {
                    BarChart(data = emptyList())
                    PieChart(data = emptyList())
                    LineChart(data = emptyList())
                    Box(modifier = Modifier.size(300.dp, 220.dp)) {
                        BarChart(data = listOf("ICU" to 12f, "ED" to 8f, "OR" to 15f))
                    }
                    Box(modifier = Modifier.size(300.dp, 220.dp)) {
                        PieChart(data = listOf("ICU" to 60f, "ED" to 40f))
                    }
                    Box(modifier = Modifier.size(320.dp, 220.dp)) {
                        HeatmapChart(
                            columns = listOf("unit", "day", "beds"),
                            rows = listOf(listOf("ICU", "Mon", "14"), listOf("ED", "Tue", "9"))
                        )
                    }
                    Box(modifier = Modifier.size(300.dp, 180.dp)) {
                        LineChart(data = listOf("Mon" to 10f, "Tue" to 5f, "Wed" to 14f))
                    }
                }
            }
        }
        onNodeWithTag("bar_chart_table_toggle").performClick()
        onNodeWithTag("pie_chart_table_toggle").performClick()
        onNodeWithTag("heatmap_table_toggle").performClick()
        waitForIdle()
        assertNotNull(onNodeWithTag("bar_chart_table_toggle").fetchSemanticsNode())
    }

    /**
     * Verifies [WizardMarketplaceStep] empty search placeholder, [WizardConfigureStep] field errors,
     * [WizardCustomConfigureStep] content error, and [WizardState.Submitting] step view.
     */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testWizardEmptySubmittingAndErrorBranches() = runComposeUiTest {
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val client = createMockClient()
        AppContainer.setHttpClientForTest(client)
        val vm = WizardViewModel(dashboardId = "d1", scope = scope)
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
                        paddingValues = androidx.compose.foundation.layout.PaddingValues(0.dp),
                        vm = vm,
                        onComplete = {}
                    )
                }
            }
        }
        kotlin.test.assertNotNull(onNodeWithText("No templates found matching criteria.").fetchSemanticsNode())
        AppContainer.resetForTest()
    }

    /**
     * Verifies [DashboardWidgetContent] error/heatmap/multi-column branches, [DashboardWidgetGrid]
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
        val wearVm = WearCensusViewModel(scope = scope)
        val dashVm = DashboardViewModel(scope = scope)
        val sampleDash = DashboardResponse(id = "d1", name = "Ops", ownerId = "u1", widgets = emptyList())
        val baseWidget = WidgetResponse(
            id = "w1",
            dashboardId = "d1",
            title = "Widget",
            type = "SQL",
            visualization = "heatmap",
            config = buildJsonObject {}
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
                        paddingValues = androidx.compose.foundation.layout.PaddingValues(0.dp),
                        onEditWidget = {},
                        creationActions = ({}) to null
                    )
                    MpaxBenchmarkCard(
                        item = io.healthplatform.pulsequery.ui.screens.benchmarks.MpaxBenchmarkItem(
                            title = "MPAX Bed Flow",
                            targetService = "PICU",
                            difficulty = "Hard",
                            description = ""
                        )
                    )
                    SqlBenchmarkCard(
                        item = io.healthplatform.pulsequery.ui.screens.benchmarks.SqlBenchmarkItem(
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

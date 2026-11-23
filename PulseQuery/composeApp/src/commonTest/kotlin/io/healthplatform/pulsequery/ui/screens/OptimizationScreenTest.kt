/**
 * Compose UI tests for [OptimizationScreen].
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import io.healthplatform.pulsequery.api.models.DataHealthSchema
import io.healthplatform.pulsequery.api.models.DesEvaluationSummary
import io.healthplatform.pulsequery.api.models.DuckDbHealthSchema
import io.healthplatform.pulsequery.api.models.ExpertBaselineMetricItem
import io.healthplatform.pulsequery.api.models.FederatedAggregationResponse
import io.healthplatform.pulsequery.api.models.InstitutionProfileSchema
import io.healthplatform.pulsequery.api.models.LlmHealthSchema
import io.healthplatform.pulsequery.api.models.ModelBenchmarkSummaryItem
import io.healthplatform.pulsequery.api.models.ModelComparisonReportResponse
import io.healthplatform.pulsequery.api.models.ModelCompendiumEntrySchema
import io.healthplatform.pulsequery.api.models.OptimizationSolutionPayload
import io.healthplatform.pulsequery.api.models.OptimizationUseCase
import io.healthplatform.pulsequery.api.models.PostgresHealthSchema
import io.healthplatform.pulsequery.api.models.QuickActionExecutionResponse
import io.healthplatform.pulsequery.api.models.QuickActionType
import io.healthplatform.pulsequery.api.models.ServiceUnitAssignmentRow
import io.healthplatform.pulsequery.api.models.StaffingShiftAssignmentRow
import io.healthplatform.pulsequery.api.models.SurgicalBlockAssignmentRow
import io.healthplatform.pulsequery.api.models.SystemHealthResponse
import io.healthplatform.pulsequery.api.models.TemplateHealthSchema
import io.healthplatform.pulsequery.api.models.TpuOperationalCostEstimate
import io.healthplatform.pulsequery.createUnconfinedMockEngine
import io.healthplatform.pulsequery.di.AppContainer
import io.healthplatform.pulsequery.ml.LiteRtRuntimeState
import io.healthplatform.pulsequery.testing.BaseComposeTest
import io.healthplatform.pulsequery.ui.screens.optimization.OptimizationUiState
import io.healthplatform.pulsequery.ui.screens.optimization.OptimizationViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Verifies [OptimizationScreen] rendering, Use Case switching, Quick Actions,
 * LiteRT hot-loading controls, DES metrics display, and survey submission.
 */
class OptimizationScreenTest : BaseComposeTest() {

    /** Initializes isolated test state and mock dependencies before each `OptimizationScreenTest` case. */
    @BeforeTest
    fun setUp() {
        AppContainer.resetForTest()
        AppContainer.currentBaseUrl = "http://localhost"
        val mockEngine = createUnconfinedMockEngine {
            respond(
                content = "[]",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        AppContainer.setHttpClientForTest(
            HttpClient(mockEngine) {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            }
        )
    }

    /** Resets singleton containers and coroutine dispatchers after each `OptimizationScreenTest` case. */
    @AfterTest
    fun tearDown() {
        AppContainer.resetForTest()
    }

    /** Verifies optimization screen renders and handles interactions. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testOptimizationScreenRendersAndHandlesInteractions() = runComposeUiTest {
        val sampleSolution = OptimizationSolutionPayload(
            useCase = OptimizationUseCase.service_unit,
            objectiveValue = 100.0,
            solveTimeMs = 3.2,
            serviceUnitAssignments = listOf(
                ServiceUnitAssignmentRow("Peds", "PCU 350", true, 400.0, 420.0, 415.0, 14, 15.0)
            ),
            clarifyingQuestions = listOf("Open PCU 360 with 10 beds?"),
            desEvaluation = DesEvaluationSummary(
                useCase = OptimizationUseCase.service_unit,
                overallExpertGapPct = 1.2,
                metrics = listOf(
                    ExpertBaselineMetricItem(
                        metricKey = "off_service_patient_days",
                        label = "Off-Service Patient Days",
                        unitLabel = "patient-days",
                        manualHistoricalValue = 400.0,
                        expertBaselineValue = 95.0,
                        llmMpaxValue = 102.0,
                        improvementVsManualPct = 74.5,
                        expertAttainmentPct = 97.7
                    )
                )
            )
        )
        val sampleReport = QuickActionExecutionResponse(
            actionId = QuickActionType.patient_days_by_unit,
            title = "Patient Days by Hospital Unit",
            summaryMarkdown = "Analyzed 6 units",
            columns = listOf("Unit"),
            rows = emptyList()
        )
        val sampleComp = ModelComparisonReportResponse(
            scenarioCount = 15,
            models = listOf(
                ModelBenchmarkSummaryItem("medgemma-27b-text-it", "MedGemma 27B", "medgemma", true, false, false, 98.0, 97.0, 100.0, 97.9, 49.5)
            ),
            fineTunedMeanCompositePct = 97.9,
            outOfBoxMeanCompositePct = 80.2,
            fineTunedGainPct = 17.7,
            maxtextTpuSummary = "MaxText",
            referenceHospitalFootprint = TpuOperationalCostEstimate(700, 2555000, true, 18.5, 57.5)
        )
        val sampleFed = FederatedAggregationResponse(
            participatingInstitutions = listOf("stanford_childrens", "chop"),
            totalHospitalBedsCovered = 702,
            dpEpsilon = 2.0,
            dpDelta = 1e-5,
            noiseSigma = 0.1,
            aggregatedLosPriorsDays = listOf(3.4, 2.1),
            aggregatedSeasonalMultipliers = listOf(1.1, 1.0, 0.9),
            nodeContributions = emptyList()
        )

        val vm = OptimizationViewModel(
            scope = CoroutineScope(Dispatchers.Unconfined),
            dependencies = AppContainer,
            initialState = OptimizationUiState(
                institutions = listOf(
                    InstitutionProfileSchema("stanford_childrens", "Stanford", "Stanford", InstitutionProfileSchema.HospitalType.pediatric, 156, mapOf("PCU" to 20), listOf("Peds"), mapOf("Peds" to listOf("PCU")), listOf("BEDS")),
                    InstitutionProfileSchema("chop", "CHOP", "CHOP", InstitutionProfileSchema.HospitalType.pediatric, 546, mapOf("PICU" to 40), listOf("Peds"), mapOf("Peds" to listOf("PICU")), listOf("BEDS"))
                ),
                models = listOf(
                    ModelCompendiumEntrySchema("gemini-2.5-pro", "Gemini", ModelCompendiumEntrySchema.Family.gemini, ModelCompendiumEntrySchema.DeploymentTarget.gcp_cloud),
                    ModelCompendiumEntrySchema("medgemma-27b-text-it", "MedGemma", ModelCompendiumEntrySchema.Family.medgemma, ModelCompendiumEntrySchema.DeploymentTarget.tpu_fine_tuned, isFineTuned = true)
                ),
                latestSolution = sampleSolution,
                quickActionReport = sampleReport,
                modelComparison = sampleComp,
                federatedStatus = sampleFed,
                activeLiteRtModel = LiteRtRuntimeState.DEFAULT_LITERT_MODELS.first(),
                errorMessage = io.healthplatform.pulsequery.core.error.UiMessage.ServerDetail(
                    io.healthplatform.pulsequery.core.error.UiErrorKey.OPTIMIZATION_FAILED,
                    "Sample warning"
                ),
                surveySubmitted = true
            )
        )

        setContent {
            MaterialTheme {
                OptimizationScreen(viewModel = vm)
            }
        }

        onNodeWithTag("optimization-title").assertIsDisplayed()

        // Scroll to and interact with below-the-fold cards & buttons first before switching use cases
        onNodeWithTag("optimization-screen").performScrollToNode(hasTestTag("chip-clarify-0"))
        onNodeWithTag("chip-clarify-0").performClick()
        onNodeWithTag("optimization-screen").performScrollToNode(hasTestTag("input-survey-feedback"))
        onNodeWithTag("input-survey-feedback").performTextReplacement("Great clinician workflow")
        onNodeWithTag("optimization-screen").performScrollToNode(hasTestTag("input-optimization-prompt"))
        onNodeWithTag("input-optimization-prompt").performTextReplacement("Open 8 beds on PCU 360")
        onNodeWithTag("optimization-screen").performScrollToNode(hasTestTag("btn-submit-optimization"))
        onNodeWithTag("btn-submit-optimization").performClick()
        onNodeWithTag("optimization-screen").performScrollToNode(hasTestTag("btn-submit-survey"))
        onNodeWithTag("btn-submit-survey").performClick()
        onNodeWithTag("optimization-screen").performScrollToNode(hasTestTag("quick-action-report-card"))
        onNodeWithTag("quick-action-report-card").assertIsDisplayed()
        onNodeWithTag("optimization-screen").performScrollToNode(hasTestTag("kmp-model-comparison-card"))
        onNodeWithTag("kmp-model-comparison-card").assertIsDisplayed()
        onNodeWithTag("optimization-screen").performScrollToNode(hasTestTag("kmp-federated-status-card"))
        onNodeWithTag("kmp-federated-status-card").assertIsDisplayed()
        onNodeWithTag("optimization-screen").performScrollToNode(hasTestTag("kmp-schedule-preview-card"))
        onNodeWithTag("kmp-schedule-preview-card").assertIsDisplayed()

        // Scroll back up to top controls and exercise chips & buttons
        onNodeWithTag("optimization-screen").performScrollToNode(hasTestTag("btn-litert-hot-load"))
        onNodeWithTag("btn-litert-hot-load").performClick()
        onNodeWithTag("btn-load-compendium-kmp").performClick()
        onNodeWithTag("btn-run-federated-kmp").performClick()
        onNodeWithTag("chip-inst-chop").performClick()
        onNodeWithTag("chip-model-medgemma-27b-text-it").performClick()
        onNodeWithTag("badge-litert-active").assertIsDisplayed()
        onNodeWithTag("optimization-screen").performScrollToNode(hasTestTag("qa-patient_days_by_unit"))
        onNodeWithTag("qa-patient_days_by_unit").performClick()
        onNodeWithTag("optimization-screen").performScrollToNode(hasTestTag("chip-uc-surgical"))
        onNodeWithTag("chip-uc-surgical").performClick()
        onNodeWithTag("chip-uc-staffing").performClick()
        onNodeWithTag("chip-uc-service-unit").performClick()
    }

    /** Verifies optimization screen default view model and loading state. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testOptimizationScreenDefaultViewModelAndLoadingState() = runComposeUiTest {
        val loadingVm = OptimizationViewModel(
            scope = CoroutineScope(Dispatchers.Unconfined),
            dependencies = AppContainer,
            initialState = OptimizationUiState(isLoading = true)
        )
        setContent {
            MaterialTheme {
                OptimizationScreen(initialPrompt = "Custom prompt", viewModel = loadingVm)
            }
        }
        onNodeWithTag("optimization-screen").performScrollToNode(hasTestTag("optimization-loading"))
        onNodeWithTag("optimization-loading").assertIsDisplayed()
    }

    /** Verifies optimization screen auto init and unhealthy database retry. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testOptimizationScreenAutoInitAndUnhealthyDatabaseRetry() = runComposeUiTest {
        val mockEngine = createUnconfinedMockEngine { request ->
            if (request.url.encodedPath.contains("health")) {
                respond(
                    content = """{"overall_status":"degraded","timestamp":"2026-09-14T12:00:00Z","postgres":{"status":"error","error":"PG Down"},"duckdb":{"status":"ready","total_tables":1,"tables":{}},"data":{"has_default_data":false,"fallback_generated":false,"missing_files":[],"row_counts":{}},"datasets":{"has_default_data":false,"fallback_generated":false},"templates":{"templates_loaded":0,"has_templates":false,"missing_file":false},"llm":{"providers_count":0,"mock_mode":false,"models":[]},"warnings":[]}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            } else {
                respond(
                    content = "[]",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        AppContainer.setHttpClientForTest(
            HttpClient(mockEngine) {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            }
        )
        io.healthplatform.pulsequery.checkHealthUnconfined()

        setContent {
            MaterialTheme {
                OptimizationScreen(initialPrompt = null, viewModel = null)
            }
        }

        waitForIdle()
        onNodeWithText("Retry Query").performClick()
    }

    /** Verifies optimization screen pure helpers. */
    @Test
    fun testOptimizationScreenPureHelpers() {
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val existingVm = OptimizationViewModel(scope = scope, dependencies = AppContainer)
        assertSame(existingVm, resolveOptimizationViewModel(existingVm, "Ignored", scope, AppContainer))

        val promptVm = resolveOptimizationViewModel(null, "Open 4 beds", scope, AppContainer)
        assertEquals("Open 4 beds", promptVm.state.value.prompt)

        val blankVm = resolveOptimizationViewModel(null, "   ", scope, AppContainer)
        assertEquals(OptimizationUiState().prompt, blankVm.state.value.prompt)

        val nullPromptVm = resolveOptimizationViewModel(null, null, scope, AppContainer)
        assertEquals(OptimizationUiState().prompt, nullPromptVm.state.value.prompt)

        assertTrue(shouldInitializeOptimizationWorkspace(OptimizationUiState(latestSolution = null, isLoading = false)))
        assertFalse(shouldInitializeOptimizationWorkspace(OptimizationUiState(latestSolution = null, isLoading = true)))

        val sampleSolution = OptimizationSolutionPayload(
            useCase = OptimizationUseCase.service_unit,
            objectiveValue = 100.0,
            solveTimeMs = 3.2,
            desEvaluation = DesEvaluationSummary(
                useCase = OptimizationUseCase.service_unit,
                overallExpertGapPct = 1.2,
                metrics = listOf(
                    ExpertBaselineMetricItem(
                        metricKey = "k1",
                        label = "L1",
                        unitLabel = "u",
                        manualHistoricalValue = 1.0,
                        expertBaselineValue = 1.0,
                        llmMpaxValue = 1.0,
                        improvementVsManualPct = 0.0,
                        expertAttainmentPct = 100.0
                    )
                )
            )
        )
        assertFalse(shouldInitializeOptimizationWorkspace(OptimizationUiState(latestSolution = sampleSolution, isLoading = false)))
        assertTrue(extractDesMetrics(OptimizationUiState(latestSolution = null)).isEmpty())
        assertEquals(1, extractDesMetrics(OptimizationUiState(latestSolution = sampleSolution)).size)
        assertTrue(extractClarifyingQuestions(null).isEmpty())
        assertTrue(extractClarifyingQuestions(sampleSolution).isEmpty())
        assertEquals(1, extractClarifyingQuestions(sampleSolution.copy(clarifyingQuestions = listOf("Q1"))).size)

        // Verify extractScheduleSummaryLines across null, empty/null lists, and all 3 use cases
        assertTrue(extractScheduleSummaryLines(null).isEmpty())
        assertTrue(extractScheduleSummaryLines(sampleSolution).isEmpty())
        assertTrue(
            extractScheduleSummaryLines(
                sampleSolution.copy(useCase = OptimizationUseCase.surgical_scheduling)
            ).isEmpty()
        )
        assertTrue(
            extractScheduleSummaryLines(
                sampleSolution.copy(useCase = OptimizationUseCase.staffing_optimization)
            ).isEmpty()
        )
        assertEquals(
            1,
            extractScheduleSummaryLines(
                sampleSolution.copy(
                    serviceUnitAssignments = listOf(
                        ServiceUnitAssignmentRow("Peds", "PCU", true, 10.0, 10.0, 10.0, 2, 0.0)
                    )
                )
            ).size
        )
        assertEquals(
            1,
            extractScheduleSummaryLines(
                sampleSolution.copy(
                    useCase = OptimizationUseCase.surgical_scheduling,
                    surgicalScheduleAssignments = listOf(
                        SurgicalBlockAssignmentRow(
                            SurgicalBlockAssignmentRow.Program.BEDS,
                            "Spine",
                            "PICU",
                            SurgicalBlockAssignmentRow.DayOfWeek.Mon,
                            2.0,
                            2.0,
                            3.0,
                            4.0,
                            20
                        )
                    )
                )
            ).size
        )
        assertEquals(
            1,
            extractScheduleSummaryLines(
                sampleSolution.copy(
                    useCase = OptimizationUseCase.staffing_optimization,
                    staffingAssignments = listOf(
                        StaffingShiftAssignmentRow("PICU", "Winter", 8.0, 2.0, 3.0, 1.0, 0.0, 900.0, 1200.0)
                    )
                )
            ).size
        )

        assertEquals("Default DB Error", resolveOptimizationDatabaseErrorMessage(null, "Default DB Error"))
        val duckErrHealth = SystemHealthResponse(
            overallStatus = "degraded",
            timestamp = "2026-09-14T12:00:00Z",
            postgres = PostgresHealthSchema(status = "connected", error = null),
            duckdb = DuckDbHealthSchema(status = "error", path = "mem", error = "DuckDB Locked"),
            data = DataHealthSchema(hasDefaultData = false, fallbackGenerated = false),
            datasets = DataHealthSchema(hasDefaultData = false, fallbackGenerated = false),
            templates = TemplateHealthSchema(templatesLoaded = 0, hasTemplates = false, missingFile = false),
            llm = LlmHealthSchema(providersCount = 0, mockMode = false)
        )
        assertEquals("DuckDB Locked", resolveOptimizationDatabaseErrorMessage(duckErrHealth, "Default DB Error"))

        val pgErrHealth = duckErrHealth.copy(
            duckdb = DuckDbHealthSchema(status = "ready", path = "mem", error = null),
            postgres = PostgresHealthSchema(status = "error", error = "PG Refused")
        )
        assertEquals("PG Refused", resolveOptimizationDatabaseErrorMessage(pgErrHealth, "Default DB Error"))

        val cleanHealth = pgErrHealth.copy(
            postgres = PostgresHealthSchema(status = "connected", error = null)
        )
        assertEquals("Default DB Error", resolveOptimizationDatabaseErrorMessage(cleanHealth, "Default DB Error"))

        retryOptimizationDatabaseAndInitialize(existingVm, AppContainer)
    }
}

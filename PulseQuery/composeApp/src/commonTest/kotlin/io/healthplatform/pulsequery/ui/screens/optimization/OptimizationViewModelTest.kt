/**
 * Comprehensive unit tests for [OptimizationViewModel], [OptimizationUiState],
 * [LiteRtModelManager], [LiteRtModelDescriptor], and [LiteRtRuntimeState].
 */
package io.healthplatform.pulsequery.ui.screens.optimization

import io.healthplatform.pulsequery.api.apis.OptimizationApi
import io.healthplatform.pulsequery.core.error.PulseQueryError
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.error.UiMessage
import io.healthplatform.pulsequery.core.error.toUiMessage
import io.healthplatform.pulsequery.core.model.InstitutionId
import io.healthplatform.pulsequery.core.model.OptimizationUseCaseType
import io.healthplatform.pulsequery.core.model.QuickActionId
import io.healthplatform.pulsequery.core.model.SurveyScore
import io.healthplatform.pulsequery.di.AppContainer
import io.healthplatform.pulsequery.ml.LiteRtModelDescriptor
import io.healthplatform.pulsequery.ml.LiteRtModelManager
import io.healthplatform.pulsequery.ml.LiteRtRuntimeState
import io.healthplatform.pulsequery.ml.computeSha256Hex
import io.healthplatform.pulsequery.ui.components.formatResolvedUiMessage
import io.healthplatform.pulsequery.ui.components.toStringResource
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Canned JSON payload fixture representing mock solution json. */
private const val MOCK_SOLUTION_JSON = """
{
  "use_case": "service_unit",
  "institution_id": "stanford_childrens",
  "solver_status": "OPTIMAL",
  "objective_value": 100.0,
  "solve_time_ms": 3.5,
  "service_unit_assignments": [
    {
      "service": "General Pediatrics",
      "unit": "PCU 350",
      "is_home_unit": true,
      "baseline_patient_days": 400.0,
      "expert_baseline_patient_days": 460.0,
      "optimized_patient_days": 455.0,
      "allocated_beds": 18,
      "delta_patient_days": 55.0
    }
  ],
  "surgical_schedule_assignments": [],
  "staffing_assignments": [],
  "des_evaluation": {
    "use_case": "service_unit",
    "replications": 128,
    "horizon_days": 180,
    "overall_expert_gap_pct": 1.2,
    "metrics": [
      {
        "metric_key": "off_service_patient_days",
        "label": "Off-Service Patient Days",
        "unit_label": "patient-days",
        "lower_is_better": true,
        "manual_historical_value": 420.0,
        "expert_baseline_value": 95.0,
        "llm_mpax_value": 102.0,
        "improvement_vs_manual_pct": 75.7,
        "expert_attainment_pct": 97.8
      }
    ]
  }
}
"""

/**
 * Unit test suite verifying [OptimizationViewModel] and [LiteRtModelManager].
 */
class OptimizationViewModelTest {

    /** Initializes isolated test state and mock dependencies before each `OptimizationViewModelTest` case. */
    @BeforeTest
    fun setUp() {
        AppContainer.resetForTest()
        AppContainer.currentBaseUrl = "http://localhost"
    }

    /** Resets singleton containers and coroutine dispatchers after each `OptimizationViewModelTest` case. */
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

    /**
     * Executes create success mock engine.
     *
     * @param sessionHasSolution Target session has solution (`Boolean`) supplied to this operation.
     * @param quickActionHasSolution Target quick action has solution (`argument`) supplied to this operation.
     * @param sessionHasNullIterations Target session has null iterations (`argument`) supplied to this operation.
     * @return Computed `value` produced by create success mock engine.
     */
    private fun createSuccessMockEngine(
        sessionHasSolution: Boolean = true,
        quickActionHasSolution: Boolean = true,
        sessionHasNullIterations: Boolean = false
    ): MockEngine = MockEngine { req ->
        val path = req.url.encodedPath
        val body = when {
            path.endsWith("/institutions") -> """
                [{"institution_id":"stanford_childrens","name":"Stanford Children's","short_name":"Stanford Children's","hospital_type":"pediatric","total_licensed_beds":156,"unit_capacities":{"PCU 350":28},"clinical_services":["General Pediatrics"],"home_unit_map":{"General Pediatrics":["PCU 350"]},"surgical_programs":["BEDS","POINTS"],"federated_node_enabled":true}]
            """.trimIndent()
            path.endsWith("/models") -> """
                [{"model_id":"gemini-2.5-pro","display_name":"Gemini 2.5 Pro","family":"gemini","deployment_target":"gcp_cloud","supports_differential_privacy":false,"supports_hot_loading":false}]
            """.trimIndent()
            path.contains("/quick-actions/") -> {
                val qaSol = if (quickActionHasSolution) MOCK_SOLUTION_JSON else "null"
                """
                {"action_id":"patient_days_by_unit","title":"Patient Days by Unit","summary_markdown":"Summary","columns":["Unit"],"rows":[{"Unit":"PCU 350"}],"optimization_solution":$qaSol}
                """.trimIndent()
            }
            path.endsWith("/quick-actions") -> """
                [{"action_id":"patient_days_by_unit","label":"Patient Days by Unit","icon":"📊","description":"Desc","use_case":"service_unit","default_prompt":"Prompt"}]
            """.trimIndent()
            path.endsWith("/solve") -> MOCK_SOLUTION_JSON
            path.endsWith("/iterate") -> """
                {"id":"it-2","session_id":"sess-1","turn_index":2,"user_prompt":"Open 10 beds","model_id":"gemini-2.5-pro","assistant_explanation":"Explanation","follow_up_suggestions":["S1"],"solution":$MOCK_SOLUTION_JSON,"latency_ms":10,"created_at":"2026-10-30T00:00:00Z"}
            """.trimIndent()
            path.endsWith("/sessions") -> {
                val solField = if (sessionHasSolution) MOCK_SOLUTION_JSON else "null"
                val iterField = if (sessionHasNullIterations) "null" else "[]"
                """
                {"id":"sess-1","user_id":"u-1","use_case":"service_unit","institution_id":"stanford_childrens","title":"Session 1","latest_solution":$solField,"iterations":$iterField,"created_at":"2026-10-30T00:00:00Z","updated_at":"2026-10-30T00:00:00Z"}
                """.trimIndent()
            }
            path.endsWith("/surveys") -> """
                {"id":"surv-1","user_id":"u-1","session_id":"sess-1","use_case":"service_unit","role_category":"Physician","score_vs_manual_process":5,"score_vs_other_workflow_tech":5,"interpretability_score":5,"qualitative_feedback":"Great","created_at":"2026-10-30T00:00:00Z"}
            """.trimIndent()
            path.endsWith("/benchmarks/comparison") -> """
                {"scenario_count":15,"models":[{"model_id":"medgemma-27b-text-it","display_name":"MedGemma 27B","family":"medgemma","is_fine_tuned":true,"supports_differential_privacy":false,"supports_hot_loading":false,"mean_constraint_f1_score":98.0,"mean_expert_attainment_pct":97.0,"mean_explanation_faithfulness_score":100.0,"mean_composite_score":97.9,"mean_latency_ms":49.5}],"fine_tuned_mean_composite_pct":97.9,"out_of_box_mean_composite_pct":80.2,"fine_tuned_gain_pct":17.7,"maxtext_tpu_summary":"MaxText","reference_hospital_footprint":{"licensed_beds":700,"annual_discrete_data_points":2555000,"under_three_million_points_target":true,"estimated_tfrc_spot_hours_per_year":18.5,"estimated_annual_gcp_storage_compute_usd":57.5},"kaggle_export_ready":true}
            """.trimIndent()
            path.endsWith("/federated/status") || path.endsWith("/federated/aggregate") -> """
                {"participating_institutions":["stanford_childrens","chop"],"total_hospital_beds_covered":702,"dp_epsilon":2.0,"dp_delta":0.00001,"noise_sigma":0.1,"aggregated_los_priors_days":[3.4,2.1],"aggregated_seasonal_multipliers":[1.1,1.0,0.9],"zero_phi_verified":true,"node_contributions":[]}
            """.trimIndent()
            else -> "{}"
        }
        respond(
            content = body,
            status = HttpStatusCode.OK,
            headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
        )
    }

    /** Verifies [LiteRtModelManager], [computeSha256Hex], [PulseQueryError.Ml], and [UiErrorKey] mappings. */
    @Test
    fun testLiteRtModelManagerLifecycleAndValidation() {
        val manager = LiteRtModelManager()
        assertNull(manager.state.value.activeModel)
        assertNull(manager.state.value.lastError)
        assertEquals(0, manager.state.value.hotLoadCount)
        assertTrue(LiteRtRuntimeState.DEFAULT_LITERT_MODELS.isNotEmpty())
        assertEquals(
            "960cd360fae4125c8e1378be88ff945d1e86aa750de74a532df80ee00767106c",
            LiteRtRuntimeState.MEDGEMMA_4B_INT4_SHA256
        )

        // FIPS 180-4 / NIST SHA-256 test vectors (empty, short "abc", and >=56-byte multi-block padding branch)
        assertEquals(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            computeSha256Hex(byteArrayOf())
        )
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            computeSha256Hex("abc".encodeToByteArray())
        )
        val sixtyBytes = "abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq".encodeToByteArray()
        assertEquals(
            "248d6a61d20638b8e5c026930c3e6039a33ce45964ff2167f6ecedd419db06c1",
            computeSha256Hex(sixtyBytes)
        )

        assertFalse(manager.isValidSha256Hex("short"))
        assertFalse(manager.isValidSha256Hex("z".repeat(64)))
        assertTrue(manager.isValidSha256Hex("0123456789abcdefABCDEF" + "a".repeat(42)))

        // Hot-load valid default model
        val loadOk = manager.hotLoadModelResult("litert-medgemma-4b-int4")
        assertTrue(loadOk.isSuccess)
        assertEquals("litert-medgemma-4b-int4", manager.state.value.activeModel?.modelId)
        assertEquals(1, manager.state.value.hotLoadCount)
        assertNull(manager.state.value.lastError)

        // Hot-load unknown model -> PulseQueryError.Ml.ModelNotFound + LITERT_MODEL_NOT_FOUND
        val loadMissing = manager.hotLoadModelResult("nonexistent-model")
        assertTrue(loadMissing.isFailure)
        assertTrue(loadMissing.exceptionOrNull() is PulseQueryError.Ml.ModelNotFound)
        assertNotNull(manager.state.value.lastError)
        assertEquals(UiErrorKey.LITERT_MODEL_NOT_FOUND, manager.state.value.lastError?.key)

        // Register custom artifact backed by real bytes and verify SHA-256 byte integrity (both match and mismatch)
        val samplePayload = "LITERTLM_SAMPLE_INT4_WEIGHTS".encodeToByteArray()
        val validDigest = computeSha256Hex(samplePayload)
        val customDesc = LiteRtModelDescriptor(
            modelId = "custom-gemma-tpu-int4",
            displayName = "Custom TPU Gemma",
            quantization = "INT4",
            artifactFilename = "custom.litertlm",
            sha256Checksum = validDigest,
            targetPlatforms = listOf("android_arm64")
        )
        assertTrue(manager.registerCustomArtifactResult(customDesc, activateImmediately = false).isSuccess)
        assertNull(manager.state.value.lastError)
        assertTrue(manager.verifyArtifactBytesResult(customDesc, samplePayload).isSuccess)
        assertTrue(manager.hotLoadModelResult("custom-gemma-tpu-int4", artifactBytes = samplePayload).isSuccess)
        assertEquals("custom-gemma-tpu-int4", manager.state.value.activeModel?.modelId)

        // Corrupted bytes fail SHA-256 verification with ChecksumMismatch + LITERT_CHECKSUM_MISMATCH
        val tamperedRes = manager.hotLoadModelResult(
            "custom-gemma-tpu-int4",
            artifactBytes = "TAMPERED_BYTES".encodeToByteArray()
        )
        assertTrue(tamperedRes.isFailure)
        assertTrue(tamperedRes.exceptionOrNull() is PulseQueryError.Ml.ChecksumMismatch)
        assertEquals(UiErrorKey.LITERT_CHECKSUM_MISMATCH, manager.state.value.lastError?.key)

        assertTrue(manager.registerCustomArtifactResult(customDesc, activateImmediately = true).isSuccess)

        // Malformed SHA-256 checksum fails both verifyArtifactBytesResult and hotLoadModelResult
        val badChecksumDesc = customDesc.copy(modelId = "corrupt-sha-model", sha256Checksum = "invalid-sha")
        assertTrue(manager.verifyArtifactBytesResult(badChecksumDesc, samplePayload).isFailure)
        assertEquals(UiErrorKey.LITERT_CHECKSUM_INVALID, manager.state.value.lastError?.key)
        val badLoadRes = manager.registerCustomArtifactResult(badChecksumDesc, activateImmediately = true)
        assertTrue(badLoadRes.isFailure)
        assertTrue(badLoadRes.exceptionOrNull() is PulseQueryError.Ml.InvalidChecksumFormat)

        // Register custom artifact with blank modelId -> InvalidDescriptor + LITERT_DESCRIPTOR_INVALID
        val blankIdDesc = customDesc.copy(modelId = "   ")
        val blankRes = manager.registerCustomArtifactResult(blankIdDesc, activateImmediately = false)
        assertTrue(blankRes.isFailure)
        assertTrue(blankRes.exceptionOrNull() is PulseQueryError.Ml.InvalidDescriptor)
        assertEquals(UiErrorKey.LITERT_DESCRIPTOR_INVALID, manager.state.value.lastError?.key)

        // Unload active model clears activeModel and error state
        manager.unloadActiveModel()
        assertNull(manager.state.value.activeModel)
        assertNull(manager.state.value.lastError)
    }

    /** Verifies 100% coverage of [UiMessage], [toUiMessage], [toStringResource], and [formatResolvedUiMessage]. */
    @Test
    fun testUiMessageAndUiMessageStringsCoverage() {
        val defaultRes = UiMessage.Resource(UiErrorKey.UNKNOWN_ERROR)
        assertEquals(UiErrorKey.UNKNOWN_ERROR, defaultRes.key)
        assertTrue(defaultRes.args.isEmpty())

        val argsRes = UiMessage.Resource(UiErrorKey.UNKNOWN_ERROR, args = listOf("a"))
        assertEquals(listOf("a"), argsRes.args)

        val serverDetail = UiMessage.ServerDetail(UiErrorKey.OPTIMIZATION_FAILED, "detail")
        assertEquals(UiErrorKey.OPTIMIZATION_FAILED, serverDetail.key)
        assertEquals("detail", serverDetail.detail)

        assertEquals(
            UiMessage.ServerDetail(UiErrorKey.OPTIMIZATION_FAILED, "boom"),
            PulseQueryError.General("Unknown error occurred", RuntimeException("boom"))
                .toUiMessage(UiErrorKey.OPTIMIZATION_FAILED)
        )
        assertEquals(
            UiMessage.ServerDetail(UiErrorKey.OPTIMIZATION_FAILED, "Explicit general message"),
            PulseQueryError.General("Explicit general message", null)
                .toUiMessage(UiErrorKey.OPTIMIZATION_FAILED)
        )
        assertEquals(
            UiMessage.Resource(UiErrorKey.OPTIMIZATION_FAILED),
            PulseQueryError.General("Unknown error occurred", RuntimeException("   "))
                .toUiMessage(UiErrorKey.OPTIMIZATION_FAILED)
        )
        assertEquals(
            UiMessage.Resource(UiErrorKey.OPTIMIZATION_FAILED),
            PulseQueryError.General("   ", RuntimeException()).toUiMessage(UiErrorKey.OPTIMIZATION_FAILED)
        )
        assertEquals(
            UiMessage.Resource(UiErrorKey.OPTIMIZATION_FAILED),
            PulseQueryError.General("Unknown error occurred", null).toUiMessage(UiErrorKey.OPTIMIZATION_FAILED)
        )
        assertEquals(
            UiMessage.Resource(UiErrorKey.OPTIMIZATION_FAILED),
            RuntimeException().toUiMessage(UiErrorKey.OPTIMIZATION_FAILED)
        )
        assertEquals(
            UiMessage.Resource(UiErrorKey.OPTIMIZATION_FAILED),
            RuntimeException("").toUiMessage(UiErrorKey.OPTIMIZATION_FAILED)
        )
        assertEquals(
            UiMessage.Resource(UiErrorKey.OPTIMIZATION_FAILED),
            RuntimeException("Optimization failed").toUiMessage(UiErrorKey.OPTIMIZATION_FAILED)
        )
        assertEquals(
            UiMessage.ServerDetail(UiErrorKey.OPTIMIZATION_FAILED, "Distinct detail"),
            RuntimeException("Distinct detail").toUiMessage(UiErrorKey.OPTIMIZATION_FAILED)
        )

        UiErrorKey.entries.forEach { key ->
            assertNotNull(key.toStringResource())
        }
        assertEquals(
            "Base",
            formatResolvedUiMessage("Base", UiMessage.Resource(UiErrorKey.UNKNOWN_ERROR))
        )
        assertEquals(
            "Server returned 503",
            formatResolvedUiMessage(
                "Server returned %1\$s",
                UiMessage.Resource(UiErrorKey.CHAT_STREAM_HTTP_ERROR, listOf("503"))
            )
        )
        assertEquals(
            "Prefix: 500",
            formatResolvedUiMessage(
                "Prefix: ",
                UiMessage.ServerDetail(UiErrorKey.ADMIN_LOAD_SETTINGS_PREFIX, "500")
            )
        )
    }

    /** Verifies view model initialization quick actions session and survey flows. */
    @Test
    fun testViewModelInitializationQuickActionsSessionAndSurveyFlows() = runTest {
        val client = createClient(createSuccessMockEngine(sessionHasSolution = true))
        AppContainer.setHttpClientForTest(client)

        val vm = OptimizationViewModel(scope = this, dependencies = AppContainer)
        assertTrue(vm.performInitializeWorkspace().isSuccess)
        assertEquals(1, vm.state.value.institutions.size)
        assertNotNull(vm.state.value.latestSolution)

        // Switch across all 3 use cases, institution, model, and prompt
        for (uc in OptimizationUseCaseType.entries) {
            vm.selectUseCase(uc)
            assertEquals(uc, vm.state.value.selectedUseCase)
            assertTrue(vm.performInitializeWorkspace().isSuccess)
            assertTrue(vm.performExecuteQuickAction(QuickActionId("patient_days_by_unit")).isSuccess)
            assertTrue(
                vm.performSubmitSurvey(
                    SurveyScore(5),
                    SurveyScore(5),
                    SurveyScore(5),
                    "Fast"
                ).isSuccess
            )
        }

        vm.selectInstitution(InstitutionId("chop"))
        assertEquals("chop", vm.state.value.selectedInstitutionId.value)
        vm.selectModel("medgemma-27b-text-it")
        assertEquals("medgemma-27b-text-it", vm.state.value.selectedModelId)

        // Hot-load LiteRT model (success & failure)
        assertTrue(vm.hotLoadLiteRtModel("litert-medgemma-4b-int4").isSuccess)
        assertNotNull(vm.state.value.activeLiteRtModel)
        assertTrue(vm.hotLoadLiteRtModel("unknown-litert").isFailure)
        assertEquals(UiErrorKey.LITERT_MODEL_NOT_FOUND, vm.state.value.errorMessage?.key)

        // Empty prompt validation failure
        vm.updatePrompt("   ")
        assertTrue(vm.performSubmitPrompt().isFailure)
        assertEquals(UiErrorKey.OPTIMIZATION_FAILED, vm.state.value.errorMessage?.key)

        // Create session (first turn) and iterate session (second turn) across use cases
        for (uc in OptimizationUseCaseType.entries) {
            vm.selectUseCase(uc)
            vm.updatePrompt("Open 10 beds on PCU 360")
            assertTrue(vm.performSubmitPrompt().isSuccess)
            assertNotNull(vm.state.value.activeSession)

            // Second turn iterates the active session
            vm.updatePrompt("Reserve 6 beds for Cardiology")
            assertTrue(vm.performSubmitPrompt().isSuccess)
            assertEquals(1, vm.state.value.activeSession?.iterations?.size)
        }

        // Also test session creation when latestSolution in response is null (fallback solve),
        // quickActionHasSolution = false, sessionHasNullIterations = true, and explicit liteRtManager
        val fallbackApi = OptimizationApi(
            baseUrl = "http://localhost",
            httpClient = createClient(
                createSuccessMockEngine(
                    sessionHasSolution = false,
                    quickActionHasSolution = false,
                    sessionHasNullIterations = true
                )
            )
        )
        val vmFallback = OptimizationViewModel(
            scope = this,
            dependencies = AppContainer,
            optimizationApi = fallbackApi,
            liteRtManager = LiteRtModelManager(),
            initialState = OptimizationUiState()
        )
        assertTrue(vmFallback.hotLoadLiteRtModel("litert-medgemma-4b-int4").isSuccess)
        assertTrue(vmFallback.performExecuteQuickAction(QuickActionId("patient_days_by_unit")).isSuccess)
        assertTrue(vmFallback.performSubmitPrompt().isSuccess)
        assertTrue(vmFallback.performSubmitPrompt().isSuccess)
        assertTrue(
            vmFallback.performSubmitSurvey(
                SurveyScore(5),
                SurveyScore(5),
                SurveyScore(5),
                "No active session"
            ).isSuccess
        )
    }

    /** Verifies view model failure branches and wrapper functions. */
    @Test
    fun testViewModelFailureBranchesAndWrapperFunctions() = runTest {
        val failEngine = MockEngine {
            respond(
                content = """{"detail":"Optimization engine offline"}""",
                status = HttpStatusCode.InternalServerError,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val failApi = OptimizationApi(baseUrl = "http://localhost", httpClient = createClient(failEngine))
        val vm = OptimizationViewModel(scope = this, dependencies = AppContainer, optimizationApi = failApi)

        assertTrue(vm.performInitializeWorkspace().isFailure)
        assertEquals(UiErrorKey.OPTIMIZATION_FAILED, vm.state.value.errorMessage?.key)

        assertTrue(vm.performExecuteQuickAction(QuickActionId("patient_days_by_unit")).isFailure)
        assertEquals(UiErrorKey.QUICK_ACTION_FAILED, vm.state.value.errorMessage?.key)

        assertTrue(vm.performSubmitPrompt().isFailure)
        assertEquals(UiErrorKey.OPTIMIZATION_FAILED, vm.state.value.errorMessage?.key)

        assertTrue(vm.performSubmitSurvey(SurveyScore(5), SurveyScore(5), SurveyScore(5), "").isFailure)
        assertEquals(UiErrorKey.SURVEY_SUBMISSION_FAILED, vm.state.value.errorMessage?.key)

        assertTrue(vm.performLoadCompendiumAndFederation().isFailure)
        assertTrue(vm.performRunFederatedRound().isFailure)
        assertTrue(vm.performRunFederatedRound(1.5).isFailure)

        // Partial compendium load where /benchmarks/comparison succeeds and /federated/status fails
        val compOnlyEngine = MockEngine { req ->
            if (req.url.encodedPath.endsWith("/benchmarks/comparison")) {
                respond(
                    content = """{"scenario_count":5,"models":[],"fine_tuned_mean_composite_pct":95.0,"out_of_box_mean_composite_pct":80.0,"fine_tuned_gain_pct":15.0,"maxtext_tpu_summary":"MaxText","reference_hospital_footprint":{"licensed_beds":700,"annual_discrete_data_points":2555000,"under_three_million_points_target":true,"estimated_tfrc_spot_hours_per_year":18.5,"estimated_annual_gcp_storage_compute_usd":57.5},"kaggle_export_ready":true}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            } else {
                respond(
                    content = """{"detail":"Fed offline"}""",
                    status = HttpStatusCode.InternalServerError,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val vmCompPartial = OptimizationViewModel(
            scope = this,
            dependencies = AppContainer,
            optimizationApi = OptimizationApi(baseUrl = "http://localhost", httpClient = createClient(compOnlyEngine))
        )
        assertTrue(vmCompPartial.performLoadCompendiumAndFederation().isFailure)

        // Fallback stateless solve fails after session creation succeeds (latestSolution == null),
        // and iterate fails when activeSession is already populated
        val partialSessionJson =
            """{"id":"sess-p","user_id":"u-1","use_case":"service_unit","institution_id":"stanford_childrens",""" +
                """"title":"Partial","latest_solution":null,"iterations":[],"created_at":"2026-10-30T00:00:00Z",""" +
                """"updated_at":"2026-10-30T00:00:00Z"}"""
        val partialFailEngine = MockEngine { req ->
            if (req.url.encodedPath.endsWith("/sessions") && req.method == io.ktor.http.HttpMethod.Post) {
                respond(
                    content = partialSessionJson,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            } else {
                respond(
                    content = """{"detail":"Downstream solver error"}""",
                    status = HttpStatusCode.InternalServerError,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }
        val partialApi = OptimizationApi(baseUrl = "http://localhost", httpClient = createClient(partialFailEngine))
        val vmPartial = OptimizationViewModel(scope = this, dependencies = AppContainer, optimizationApi = partialApi)
        assertTrue(vmPartial.performSubmitPrompt().isFailure)

        val existingSession = io.healthplatform.pulsequery.api.infrastructure.ApiClient.JSON_DEFAULT.decodeFromString(
            io.healthplatform.pulsequery.api.models.OptimizationSessionResponse.serializer(),
            partialSessionJson
        )
        val vmIterFail = OptimizationViewModel(
            scope = this,
            dependencies = AppContainer,
            optimizationApi = failApi,
            initialState = OptimizationUiState(activeSession = existingSession)
        )
        assertTrue(vmIterFail.performSubmitPrompt().isFailure)

        // Also exercise non-suspending launch wrappers
        val okClient = createClient(createSuccessMockEngine())
        AppContainer.setHttpClientForTest(okClient)
        val vmOk = OptimizationViewModel(scope = this, dependencies = AppContainer)
        vmOk.updateSurveyFeedback("Streamlines hospital scheduling")
        assertEquals("Streamlines hospital scheduling", vmOk.state.value.surveyFeedback)
        assertTrue(vmOk.performLoadCompendiumAndFederation().isSuccess)
        assertNotNull(vmOk.state.value.modelComparison)
        assertNotNull(vmOk.state.value.federatedStatus)
        assertTrue(vmOk.performRunFederatedRound(1.8).isSuccess)
        vmOk.initializeWorkspace()
        vmOk.executeQuickAction(QuickActionId("patient_days_by_unit"))
        vmOk.submitPrompt()
        vmOk.submitSurvey()
        vmOk.loadCompendiumAndFederation()
        vmOk.runFederatedRound()
        vmOk.runFederatedRound(2.5)
    }
}

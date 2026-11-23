/**
 * Auto-generated Kotlin Multiplatform OpenAPI client returning idiomatic `Result<T>` for all endpoints.
 */
@file:Suppress(
    "REDUNDANT_CALL_OF_CONVERSION_METHOD",
    "UNNECESSARY_SAFE_CALL",
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport",
    "LargeClass",
    "FunctionNaming",
    "ktlint:standard:function-naming"
)

package io.healthplatform.pulsequery.api.apis

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.infrastructure.RequestConfig
import io.healthplatform.pulsequery.api.infrastructure.RequestMethod
import io.healthplatform.pulsequery.api.models.CustomCensusCalibrationResponse
import io.healthplatform.pulsequery.api.models.CustomCensusUploadRequest
import io.healthplatform.pulsequery.api.models.FederatedAggregationRequest
import io.healthplatform.pulsequery.api.models.FederatedAggregationResponse
import io.healthplatform.pulsequery.api.models.InstitutionProfileSchema
import io.healthplatform.pulsequery.api.models.ModelComparisonReportResponse
import io.healthplatform.pulsequery.api.models.ModelCompendiumEntrySchema
import io.healthplatform.pulsequery.api.models.OptimizationEvaluationSummaryResponse
import io.healthplatform.pulsequery.api.models.OptimizationIterationRequest
import io.healthplatform.pulsequery.api.models.OptimizationIterationResponse
import io.healthplatform.pulsequery.api.models.OptimizationSessionCreate
import io.healthplatform.pulsequery.api.models.OptimizationSessionResponse
import io.healthplatform.pulsequery.api.models.OptimizationSolutionPayload
import io.healthplatform.pulsequery.api.models.OptimizationSolveRequest
import io.healthplatform.pulsequery.api.models.OptimizationSurveyCreate
import io.healthplatform.pulsequery.api.models.OptimizationSurveyResponse
import io.healthplatform.pulsequery.api.models.QuickActionDefinitionSchema
import io.healthplatform.pulsequery.api.models.QuickActionExecutionRequest
import io.healthplatform.pulsequery.api.models.QuickActionExecutionResponse
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.serialization.json.Json

/**
 * REST client for `OptimizationApi` endpoints returning `Result<T>` without throwing domain or network exceptions.
 */
open class OptimizationApi : ApiClient {

    /**
     * Constructs a [OptimizationApi] instance with an optional [HttpClientEngine] and [Json] serializer.
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClientEngine Optional Ktor engine for HTTP requests.
     * @param httpClientConfig Optional configuration block for the Ktor client.
     * @param jsonSerializer Custom kotlinx.serialization [Json] instance.
     */
    constructor(
        baseUrl: String = ApiClient.BASE_URL,
        httpClientEngine: HttpClientEngine? = null,
        httpClientConfig: ((HttpClientConfig<*>) -> Unit)? = null,
        jsonSerializer: Json = ApiClient.JSON_DEFAULT
    ) : super(baseUrl = baseUrl, httpClientEngine = httpClientEngine, httpClientConfig = httpClientConfig, jsonBlock = jsonSerializer)

    /**
     * Constructs a [OptimizationApi] instance backed by a pre-configured [HttpClient].
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClient Pre-configured Ktor [HttpClient] instance.
     */
    constructor(
        baseUrl: String,
        httpClient: HttpClient
    ) : super(baseUrl = baseUrl, httpClient = httpClient)

    /**
     * Create Optimization Session
     * Creates a new iterative Hospital Optimization session for Use Case 1, 2, or 3.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     payload (OptimizationSessionCreate): Session creation parameters.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSessionResponse: Created session state with initial MPAX baseline solution.
     * @param optimizationSessionCreate Request parameter `optimizationSessionCreate` (`OptimizationSessionCreate`) passed to [createOptimizationSessionApiV1OptimizationSessionsPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<OptimizationSessionResponse>
     */
    open suspend fun createOptimizationSessionApiV1OptimizationSessionsPost(
        optimizationSessionCreate: OptimizationSessionCreate,
        token: kotlin.String? = null
    ): Result<OptimizationSessionResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = optimizationSessionCreate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/optimization/sessions",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Delete Optimization Session
     * Deletes an iterative Hospital Optimization session owned by the authenticated user.  Args:     session_id (str): Target session UUID string.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     dict[str, str]: Deletion confirmation dictionary.
     * @param sessionId Request parameter `sessionId` (`kotlin.String`) passed to [deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.Map<kotlin.String, kotlin.String>>
     */
    open suspend fun deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete(
        sessionId: kotlin.String,
        token: kotlin.String? = null
    ): Result<kotlin.collections.Map<kotlin.String, kotlin.String>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.DELETE,
            "/api/v1/optimization/sessions/{session_id}".replace("{" + "session_id" + "}", "$sessionId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Execute Optimization Quick Action
     * Executes a deterministic Quick Action (&#x60;patient_days_by_unit&#x60;, &#x60;patient_days_by_service&#x60;,  &#x60;combined_analysis&#x60;, &#x60;summary_statistics&#x60;, &#x60;optimize_service_units&#x60;, &#x60;smooth_surgical_schedule&#x60;, or &#x60;optimize_nurse_staffing&#x60;).  Args:     action_id (str): Quick Action identifier.     request (QuickActionExecutionRequest): Institution and use-case request parameters.     current_user (User): Authenticated hospital user.  Returns:     QuickActionExecutionResponse: Tabular rows and optional solved MPAX payload.
     * @param actionId Request parameter `actionId` (`kotlin.String`) passed to [executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost].
     * @param quickActionExecutionRequest Request parameter `quickActionExecutionRequest` (`QuickActionExecutionRequest`) passed to [executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<QuickActionExecutionResponse>
     */
    open suspend fun executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost(
        actionId: kotlin.String,
        quickActionExecutionRequest: QuickActionExecutionRequest,
        token: kotlin.String? = null
    ): Result<QuickActionExecutionResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = quickActionExecutionRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/optimization/quick-actions/{action_id}".replace("{" + "action_id" + "}", "$actionId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Get Federated Learning Status
     * Returns the default privacy-preserving Federated Averaging + Differential Privacy status  across all enabled partner hospital institutions (&#x60;stanford_childrens&#x60;, &#x60;chop&#x60;, &#x60;mgh&#x60;, etc.).  Args:     current_user (User): Authenticated hospital user.  Returns:     FederatedAggregationResponse: Consensus non-PHI LOS priors and seasonal multipliers.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<FederatedAggregationResponse>
     */
    open suspend fun getFederatedLearningStatusApiV1OptimizationFederatedStatusGet(
        token: kotlin.String? = null
    ): Result<FederatedAggregationResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/optimization/federated/status",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Get Optimization Evaluation Summary
     * Returns aggregated quantitative (DES Expert Baseline gap) and qualitative (User Survey)  evaluation metrics across all hospital optimization sessions.  Args:     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationEvaluationSummaryResponse: Aggregated quantitative and qualitative metrics.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<OptimizationEvaluationSummaryResponse>
     */
    open suspend fun getOptimizationEvaluationSummaryApiV1OptimizationSurveysSummaryGet(
        token: kotlin.String? = null
    ): Result<OptimizationEvaluationSummaryResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/optimization/surveys/summary",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Get Optimization Institutions
     * Lists all partner hospital institution profiles and their operational baseline parameters.  Args:     current_user (User): Authenticated hospital user.  Returns:     list[InstitutionProfileSchema]: Partner hospital profiles.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<InstitutionProfileSchema>>
     */
    open suspend fun getOptimizationInstitutionsApiV1OptimizationInstitutionsGet(
        token: kotlin.String? = null
    ): Result<kotlin.collections.List<InstitutionProfileSchema>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/optimization/institutions",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Get Optimization Model Comparison
     * Returns the reproducible model compendium benchmark comparison (Out-of-the-Box vs.  JAX/MaxText/TPU Fine-Tuned LLMs and LiteRT ODML) and TFRC TPU operational footprint.  Args:     current_user (User): Authenticated hospital user.  Returns:     ModelComparisonReportResponse: Ranked model benchmark dataset for reproducible charts.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<ModelComparisonReportResponse>
     */
    open suspend fun getOptimizationModelComparisonApiV1OptimizationBenchmarksComparisonGet(
        token: kotlin.String? = null
    ): Result<ModelComparisonReportResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/optimization/benchmarks/comparison",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Get Optimization Model Compendium
     * Lists the compendium of out-of-the-box, JAX/TPU fine-tuned, and LiteRT on-device models.  Args:     current_user (User): Authenticated hospital user.  Returns:     list[ModelCompendiumEntrySchema]: Supported LLM and LiteRT models.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<ModelCompendiumEntrySchema>>
     */
    open suspend fun getOptimizationModelCompendiumApiV1OptimizationModelsGet(
        token: kotlin.String? = null
    ): Result<kotlin.collections.List<ModelCompendiumEntrySchema>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/optimization/models",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Get Optimization Quick Actions
     * Lists localized Quick Action buttons available in the Hospital Optimization Workspace.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     current_user (User): Authenticated hospital user.     use_case (str | None): Optional optimization use case filter.  Returns:     list[QuickActionDefinitionSchema]: Localized Quick Action button definitions.
     * @param useCase Optional use case filter (optional)
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<QuickActionDefinitionSchema>>
     */
    open suspend fun getOptimizationQuickActionsApiV1OptimizationQuickActionsGet(
        useCase: kotlin.String? = null,
        token: kotlin.String? = null
    ): Result<kotlin.collections.List<QuickActionDefinitionSchema>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        useCase?.apply { localVariableQuery["use_case"] = listOf("$useCase") }
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/optimization/quick-actions",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Get Optimization Session
     * Retrieves a specific Hospital Optimization session and its iteration history.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     session_id (str): Target session UUID string.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSessionResponse: Session state and chronological iteration history.
     * @param sessionId Request parameter `sessionId` (`kotlin.String`) passed to [getOptimizationSessionApiV1OptimizationSessionsSessionIdGet].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<OptimizationSessionResponse>
     */
    open suspend fun getOptimizationSessionApiV1OptimizationSessionsSessionIdGet(
        sessionId: kotlin.String,
        token: kotlin.String? = null
    ): Result<OptimizationSessionResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/optimization/sessions/{session_id}".replace("{" + "session_id" + "}", "$sessionId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Iterate Optimization Session
     * Submits a natural-language prompt or constraint update to an active optimization session,  solves the updated JAX/MPAX model, and returns the clinical explanation + DES comparison.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     session_id (str): Target optimization session UUID string.     request (OptimizationIterationRequest): Conversational turn request.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationIterationResponse: Completed turn with updated MPAX solution and explanation.
     * @param sessionId Request parameter `sessionId` (`kotlin.String`) passed to [iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost].
     * @param optimizationIterationRequest Request parameter `optimizationIterationRequest` (`OptimizationIterationRequest`) passed to [iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<OptimizationIterationResponse>
     */
    open suspend fun iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost(
        sessionId: kotlin.String,
        optimizationIterationRequest: OptimizationIterationRequest,
        token: kotlin.String? = null
    ): Result<OptimizationIterationResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = optimizationIterationRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/optimization/sessions/{session_id}/iterate".replace("{" + "session_id" + "}", "$sessionId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * List Optimization Sessions
     * Lists all iterative Hospital Optimization sessions owned by the authenticated user.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     list[OptimizationSessionResponse]: User&#39;s optimization sessions.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<OptimizationSessionResponse>>
     */
    open suspend fun listOptimizationSessionsApiV1OptimizationSessionsGet(
        token: kotlin.String? = null
    ): Result<kotlin.collections.List<OptimizationSessionResponse>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/optimization/sessions",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Run Federated Learning Round
     * Executes a parameterized privacy-preserving Federated Learning + Differential Privacy round.  Args:     request (FederatedAggregationRequest): Participating institution IDs and DP &#x60;(epsilon, delta)&#x60; parameters.     current_user (User): Authenticated hospital user.  Returns:     FederatedAggregationResponse: Privacy-preserving consensus priors and node diagnostics.
     * @param federatedAggregationRequest Request parameter `federatedAggregationRequest` (`FederatedAggregationRequest`) passed to [runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<FederatedAggregationResponse>
     */
    open suspend fun runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost(
        federatedAggregationRequest: FederatedAggregationRequest,
        token: kotlin.String? = null
    ): Result<FederatedAggregationResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = federatedAggregationRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/optimization/federated/aggregate",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Solve Optimization Stateless
     * Solves Use Case 1, Use Case 2, or Use Case 3 statelessly in JAX/MPAX and evaluates  against the JAX Discrete Event Simulation (DES) expert baseline.  Args:     http_request (Request): Incoming HTTP request carrying optional &#x60;Accept-Language&#x60;.     request (OptimizationSolveRequest): Stateless optimization solve payload.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSolutionPayload: Solved assignments/schedule and DES baseline metrics.
     * @param optimizationSolveRequest Request parameter `optimizationSolveRequest` (`OptimizationSolveRequest`) passed to [solveOptimizationStatelessApiV1OptimizationSolvePost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<OptimizationSolutionPayload>
     */
    open suspend fun solveOptimizationStatelessApiV1OptimizationSolvePost(
        optimizationSolveRequest: OptimizationSolveRequest,
        token: kotlin.String? = null
    ): Result<OptimizationSolutionPayload> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = optimizationSolveRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/optimization/solve",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Submit Optimization Survey
     * Submits a qualitative and quantitative UX evaluation survey comparing the self-service  LLM-MPAX workflow against (A) the manual graduate-student email loop and (B) other hospital tech.  Args:     payload (OptimizationSurveyCreate): Survey submission payload.     db (AsyncSession): Active PostgreSQL async session.     current_user (User): Authenticated hospital user.  Returns:     OptimizationSurveyResponse: Persisted survey record.
     * @param optimizationSurveyCreate Request parameter `optimizationSurveyCreate` (`OptimizationSurveyCreate`) passed to [submitOptimizationSurveyApiV1OptimizationSurveysPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<OptimizationSurveyResponse>
     */
    open suspend fun submitOptimizationSurveyApiV1OptimizationSurveysPost(
        optimizationSurveyCreate: OptimizationSurveyCreate,
        token: kotlin.String? = null
    ): Result<OptimizationSurveyResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = optimizationSurveyCreate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/optimization/surveys",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Upload And Solve Custom Census
     * Screens a custom non-PHI hospital census CSV or row upload, calibrates local operational  parameters, estimates annual TPU discrete data points, and solves Use Case 1 in JAX/MPAX.  Args:     request (CustomCensusUploadRequest): Non-PHI CSV text or structured unit-by-service rows.     current_user (User): Authenticated hospital user.  Returns:     CustomCensusCalibrationResponse: Calibrated profile, TPU footprint, and MPAX solution.
     * @param customCensusUploadRequest Request parameter `customCensusUploadRequest` (`CustomCensusUploadRequest`) passed to [uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<CustomCensusCalibrationResponse>
     */
    open suspend fun uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost(
        customCensusUploadRequest: CustomCensusUploadRequest,
        token: kotlin.String? = null
    ): Result<CustomCensusCalibrationResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = customCensusUploadRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/optimization/custom-census",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }
}

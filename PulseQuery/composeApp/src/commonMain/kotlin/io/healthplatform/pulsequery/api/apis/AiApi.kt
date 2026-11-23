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
import io.healthplatform.pulsequery.api.models.ExperimentJobResponse
import io.healthplatform.pulsequery.api.models.ExperimentResponse
import io.healthplatform.pulsequery.api.models.FeedbackUpdate
import io.healthplatform.pulsequery.api.models.LlmConnectionTestRequest
import io.healthplatform.pulsequery.api.models.LlmHealthSummaryResponse
import io.healthplatform.pulsequery.api.models.LlmProviderHealthResponse
import io.healthplatform.pulsequery.api.models.ModelInfo
import io.healthplatform.pulsequery.api.models.SQLExecutionRequest
import io.healthplatform.pulsequery.api.models.SQLExecutionResponse
import io.healthplatform.pulsequery.api.models.SQLGenerationRequest
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.serialization.json.Json

/**
 * REST client for `AiApi` endpoints returning `Result<T>` without throwing domain or network exceptions.
 */
open class AiApi : ApiClient {

    /**
     * Constructs a [AiApi] instance with an optional [HttpClientEngine] and [Json] serializer.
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
     * Constructs a [AiApi] instance backed by a pre-configured [HttpClient].
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClient Pre-configured Ktor [HttpClient] instance.
     */
    constructor(
        baseUrl: String,
        httpClient: HttpClient
    ) : super(baseUrl = baseUrl, httpClient = httpClient)

    /**
     * Create Sql Generation Job
     * Dispatches an asynchronous Multi-LLM Arena SQL generation job persisted in PostgreSQL and  returns a &#x60;&#39;pending&#39;&#x60; &#x60;ExperimentJobResponse&#x60; for polling via &#x60;/api/v1/ai/generate/jobs/{job_id}&#x60; or &#x60;/api/v1/ai/experiments/{job_id}&#x60;.  Args:     request (SQLGenerationRequest): The prompt payload.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session for persisting the &#x60;ExperimentJob&#x60; row.  Returns:     ExperimentJobResponse: Job record with &#x60;job_id&#x60; and &#x60;status&#x3D;&#39;pending&#39;&#x60;.
     * @param sqLGenerationRequest Request parameter `sqLGenerationRequest` (`SQLGenerationRequest`) passed to [createSqlGenerationJobApiV1AiGenerateJobsPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<ExperimentJobResponse>
     */
    open suspend fun createSqlGenerationJobApiV1AiGenerateJobsPost(
        sqLGenerationRequest: SQLGenerationRequest,
        token: kotlin.String? = null
    ): Result<ExperimentJobResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = sqLGenerationRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/ai/generate/jobs",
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
     * Execute Sql Preview
     * Executes SQL (read-only) and returns a small preview result.  Intended for Arena candidate comparison in the UI.  Args:     request (SQLExecutionRequest): SQL query and optional global filter parameters.     current_user (User): Authenticated user session.     olap_conn (duckdb.DuckDBPyConnection | None): Optional pre-opened DuckDB connection.  Returns:     SQLExecutionResponse: Tabular rows, column names, or error details.
     * @param sqLExecutionRequest Request parameter `sqLExecutionRequest` (`SQLExecutionRequest`) passed to [executeSqlPreviewApiV1AiExecutePost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<SQLExecutionResponse>
     */
    open suspend fun executeSqlPreviewApiV1AiExecutePost(
        sqLExecutionRequest: SQLExecutionRequest,
        token: kotlin.String? = null
    ): Result<SQLExecutionResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = sqLExecutionRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/ai/execute",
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
     * Generate Sql Comparison
     * Generates SQL using the Multi-LLM Arena.  Args:     request (SQLGenerationRequest): The prompt payload.     current_user (User): Authenticated user.     db (AsyncSession): Database session for logging.  Returns:     ExperimentResponse: Object containing experiment ID and list of candidate SQLs.
     * @param sqLGenerationRequest Request parameter `sqLGenerationRequest` (`SQLGenerationRequest`) passed to [generateSqlComparisonApiV1AiGeneratePost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<ExperimentResponse>
     */
    open suspend fun generateSqlComparisonApiV1AiGeneratePost(
        sqLGenerationRequest: SQLGenerationRequest,
        token: kotlin.String? = null
    ): Result<ExperimentResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = sqLGenerationRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/ai/generate",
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
     * Get Experiment Job
     * Polls an asynchronous Multi-LLM Arena experiment job by &#x60;job_id&#x60; from PostgreSQL across Uvicorn workers.  Args:     job_id (UUID): Target Arena experiment job UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session.  Returns:     ExperimentJobResponse: Current job status and completed &#x60;ExperimentResponse&#x60; when ready.
     * @param jobId Request parameter `jobId` (`kotlin.String`) passed to [getExperimentJobApiV1AiExperimentsJobIdGet].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<ExperimentJobResponse>
     */
    open suspend fun getExperimentJobApiV1AiExperimentsJobIdGet(
        jobId: kotlin.String,
        token: kotlin.String? = null
    ): Result<ExperimentJobResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/ai/experiments/{job_id}".replace("{" + "job_id" + "}", "$jobId"),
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
     * Get Llm Health
     * Probes connection validity across all configured LLM models (&#x60;any-llm&#x60;, Ollama, &#x60;gemma-4-sql&#x60;, Gemini)  and verifies read-only DuckDB analytical readiness.  Args:     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.     run_smoke_test (bool): Whether to run a 1-token smoke completion against each model.  Returns:     LlmHealthSummaryResponse: Aggregated connection status and per-provider telemetry.
     * @param runSmokeTest Request parameter `runSmokeTest` (`kotlin.Boolean`) passed to [getLlmHealthApiV1AiHealthGet]. (optional, default to false)
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<LlmHealthSummaryResponse>
     */
    open suspend fun getLlmHealthApiV1AiHealthGet(
        runSmokeTest: kotlin.Boolean? = false,
        token: kotlin.String? = null
    ): Result<LlmHealthSummaryResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        runSmokeTest?.apply { localVariableQuery["run_smoke_test"] = listOf("$runSmokeTest") }
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/ai/health",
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
     * Get Sql Generation Job
     * Polls the PostgreSQL-persisted status of an asynchronous Multi-LLM Arena SQL generation job  until &#x60;status&#x60; transitions from &#x60;&#39;pending&#39;&#x60; to &#x60;&#39;complete&#39;&#x60; (returning the &#x60;experiment&#x60; record).  Args:     job_id (UUID): Target Arena generation job UUID.     current_user (User): Authenticated user.     db (AsyncSession): Active PostgreSQL session.  Returns:     ExperimentJobResponse: Current job status and completed &#x60;ExperimentResponse&#x60; when ready.
     * @param jobId Request parameter `jobId` (`kotlin.String`) passed to [getSqlGenerationJobApiV1AiGenerateJobsJobIdGet].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<ExperimentJobResponse>
     */
    open suspend fun getSqlGenerationJobApiV1AiGenerateJobsJobIdGet(
        jobId: kotlin.String,
        token: kotlin.String? = null
    ): Result<ExperimentJobResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/ai/generate/jobs/{job_id}".replace("{" + "job_id" + "}", "$jobId"),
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
     * List Available Models
     * Returns the list of currently configured LLMs and processors available for the Arena or Widgets.  Args:     current_user (User | None): Optional authenticated user session.     db (AsyncSession): Active database session.     show_all (bool): Whether to bypass admin model visibility and availability filtering.     include_sql (bool): Whether to include the &#x60;&#39;SQL&#39;&#x60; (&#x60;SQL [no model]&#x60;) processor option.     discover_ollama (bool): Whether to dynamically query Ollama &#x60;/api/tags&#x60; for local models.  Returns:     list[ModelInfo]: List of configured LLM combatants and/or SQL processor.
     * @param showAll Request parameter `showAll` (`kotlin.Boolean`) passed to [listAvailableModelsApiV1AiModelsGet]. (optional, default to false)
     * @param includeSql Request parameter `includeSql` (`kotlin.Boolean`) passed to [listAvailableModelsApiV1AiModelsGet]. (optional, default to false)
     * @param discoverOllama Request parameter `discoverOllama` (`kotlin.Boolean`) passed to [listAvailableModelsApiV1AiModelsGet]. (optional, default to false)
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<ModelInfo>>
     */
    open suspend fun listAvailableModelsApiV1AiModelsGet(
        showAll: kotlin.Boolean? = false,
        includeSql: kotlin.Boolean? = false,
        discoverOllama: kotlin.Boolean? = false,
        token: kotlin.String? = null
    ): Result<kotlin.collections.List<ModelInfo>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        showAll?.apply { localVariableQuery["show_all"] = listOf("$showAll") }
        includeSql?.apply { localVariableQuery["include_sql"] = listOf("$includeSql") }
        discoverOllama?.apply { localVariableQuery["discover_ollama"] = listOf("$discoverOllama") }
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/ai/models",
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
     * Verify Model Connection
     * Verifies connection validity and optional 1-token smoke inference for a specific LLM model or provider.  Args:     request (LlmConnectionTestRequest): Provider and model verification parameters.     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.  Returns:     LlmProviderHealthResponse: Detailed connection status, latency, and remediation guidance.
     * @param llmConnectionTestRequest Request parameter `llmConnectionTestRequest` (`LlmConnectionTestRequest`) passed to [verifyModelConnectionApiV1AiModelsVerifyPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<LlmProviderHealthResponse>
     */
    open suspend fun verifyModelConnectionApiV1AiModelsVerifyPost(
        llmConnectionTestRequest: LlmConnectionTestRequest,
        token: kotlin.String? = null
    ): Result<LlmProviderHealthResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = llmConnectionTestRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/ai/models/verify",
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
     * Vote Experiment Candidate
     * Records a user vote and optional execution telemetry for an Arena &#x60;ModelCandidate&#x60;.  Args:     experiment_id (UUID): Target experiment UUID.     candidate_id (UUID): Winning candidate UUID.     payload (FeedbackUpdate): Selection flag and optional execution telemetry.     current_user (User): Authenticated user session.     db (AsyncSession): Active database session.  Returns:     ExperimentResponse: Updated experiment state with selected candidate reflected.
     * @param experimentId Request parameter `experimentId` (`kotlin.String`) passed to [voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost].
     * @param candidateId Request parameter `candidateId` (`kotlin.String`) passed to [voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost].
     * @param feedbackUpdate Request parameter `feedbackUpdate` (`FeedbackUpdate`) passed to [voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<ExperimentResponse>
     */
    open suspend fun voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost(
        experimentId: kotlin.String,
        candidateId: kotlin.String,
        feedbackUpdate: FeedbackUpdate,
        token: kotlin.String? = null
    ): Result<ExperimentResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = feedbackUpdate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/ai/experiments/{experiment_id}/candidates/{candidate_id}/vote".replace("{" + "experiment_id" + "}", "$experimentId").replace("{" + "candidate_id" + "}", "$candidateId"),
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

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
import io.healthplatform.pulsequery.api.models.ReingestResponse
import io.healthplatform.pulsequery.api.models.SystemDiagnosticsResponse
import io.healthplatform.pulsequery.api.models.SystemHealthResponse
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.serialization.json.Json

/**
 * REST client for `SystemApi` endpoints returning `Result<T>` without throwing domain or network exceptions.
 */
open class SystemApi : ApiClient {

    /**
     * Constructs a [SystemApi] instance with an optional [HttpClientEngine] and [Json] serializer.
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
     * Constructs a [SystemApi] instance backed by a pre-configured [HttpClient].
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClient Pre-configured Ktor [HttpClient] instance.
     */
    constructor(
        baseUrl: String,
        httpClient: HttpClient
    ) : super(baseUrl = baseUrl, httpClient = httpClient)

    /**
     * Detailed system diagnostics and troubleshooting guides
     * Provides in-depth diagnostics, environment checks, and actionable troubleshooting guides.  Requires an authenticated user session.  Args:     response (Response): FastAPI response object for setting no-store cache headers.     current_user (User): The authenticated user making the request.  Returns:     SystemDiagnosticsResponse: Detailed diagnostic summary with copyable fix commands.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<SystemDiagnosticsResponse>
     */
    open suspend fun getSystemDiagnosticsApiV1SystemDiagnosticsGet(token: kotlin.String? = null): Result<SystemDiagnosticsResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/system/diagnostics",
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
     * Check aggregate system health and database readiness
     * Queries live health states for PostgreSQL, DuckDB, data ingestion, templates, and LLM configuration.  Returns HTTP 503 Service Unavailable with the full SystemHealthResponse payload whenever &#x60;summary.status !&#x3D; \&quot;healthy\&quot;&#x60;.  Args:     response (Response): FastAPI response object for setting status code 503 when unhealthy.     strict (bool): Whether to require populated datasets and templates.  Returns:     SystemHealthResponse: Consolidated system health model.
     * @param strict If true, requires clinical datasets and templates to be populated. (optional, default to true)
     * @return Result<SystemHealthResponse>
     */
    open suspend fun getSystemHealthApiV1SystemHealthGet(strict: kotlin.Boolean? = true): Result<SystemHealthResponse> {
        val localVariableAuthNames = listOf<String>()

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        strict?.apply { localVariableQuery["strict"] = listOf("$strict") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/system/health",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Trigger manual CSV re-ingestion into DuckDB
     * Forces reload of all CSV datasets from the data folder into DuckDB tables.  Requires administrative privileges.  Args:     current_user (User): The authenticated administrative user.  Returns:     ReingestResponse: ReingestResponse with updated table row counts.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [triggerReingestApiV1SystemReingestPost]. (optional)
     * @return Result<ReingestResponse>
     */
    open suspend fun triggerReingestApiV1SystemReingestPost(
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<ReingestResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/system/reingest",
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
}

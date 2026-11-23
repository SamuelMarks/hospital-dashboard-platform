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
import io.healthplatform.pulsequery.api.models.BedCapacityAlert
import io.healthplatform.pulsequery.api.models.LlmOutputAnalyticsRow
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.serialization.json.Json

/**
 * REST client for `AnalyticsApi` endpoints returning `Result<T>` without throwing domain or network exceptions.
 */
open class AnalyticsApi : ApiClient {

    /**
     * Constructs a [AnalyticsApi] instance with an optional [HttpClientEngine] and [Json] serializer.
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
     * Constructs a [AnalyticsApi] instance backed by a pre-configured [HttpClient].
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClient Pre-configured Ktor [HttpClient] instance.
     */
    constructor(
        baseUrl: String,
        httpClient: HttpClient
    ) : super(baseUrl = baseUrl, httpClient = httpClient)

    /**
     * Get Capacity Alerts
     * Evaluates real-time DuckDB hospital census against configured AlertRules.  Args:     current_user (User): Authenticated user requesting alerts.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[BedCapacityAlert]: List of active capacity alerts exceeding configured thresholds.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<BedCapacityAlert>>
     */
    open suspend fun getCapacityAlertsApiV1AnalyticsAlertsGet(
        token: kotlin.String? = null
    ): Result<kotlin.collections.List<BedCapacityAlert>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/analytics/alerts",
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
     * List Llm Outputs
     * Returns a flattened, database-paginated (&#x60;UNION ALL&#x60;) view of chat, AI, and MPAX Arena candidates.  Args:     current_user (User): Authenticated user requesting LLM telemetry.     db (AsyncSession): Active transactional database session.     limit (int): Maximum number of combined rows to return.     offset (int): Number of rows to skip before returning results.  Returns:     list[LlmOutputAnalyticsRow]: Combined and chronologically sorted LLM candidate telemetry rows.
     * @param limit Request parameter `limit` (`kotlin.Int`) passed to [listLlmOutputsApiV1AnalyticsLlmGet]. (optional, default to 500)
     * @param offset Request parameter `offset` (`kotlin.Int`) passed to [listLlmOutputsApiV1AnalyticsLlmGet]. (optional, default to 0)
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<LlmOutputAnalyticsRow>>
     */
    open suspend fun listLlmOutputsApiV1AnalyticsLlmGet(
        limit: kotlin.Int? = 500,
        offset: kotlin.Int? = 0,
        token: kotlin.String? = null
    ): Result<kotlin.collections.List<LlmOutputAnalyticsRow>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        limit?.apply { localVariableQuery["limit"] = listOf("$limit") }
        offset?.apply { localVariableQuery["offset"] = listOf("$offset") }
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/analytics/llm",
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

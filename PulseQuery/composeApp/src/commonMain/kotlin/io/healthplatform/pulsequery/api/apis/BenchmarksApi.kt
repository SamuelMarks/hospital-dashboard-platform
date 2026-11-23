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
import io.healthplatform.pulsequery.api.models.BenchmarkProgressUpdateRequest
import io.healthplatform.pulsequery.api.models.BenchmarkScenarioSchema
import io.healthplatform.pulsequery.api.models.BenchmarkTelemetryStateDict
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.serialization.json.Json

/**
 * REST client for `BenchmarksApi` endpoints returning `Result<T>` without throwing domain or network exceptions.
 */
open class BenchmarksApi : ApiClient {

    /**
     * Constructs a [BenchmarksApi] instance with an optional [HttpClientEngine] and [Json] serializer.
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
     * Constructs a [BenchmarksApi] instance backed by a pre-configured [HttpClient].
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClient Pre-configured Ktor [HttpClient] instance.
     */
    constructor(
        baseUrl: String,
        httpClient: HttpClient
    ) : super(baseUrl = baseUrl, httpClient = httpClient)

    /**
     * Get Optimization Benchmarks
     * Returns the gold-standard Hospital Operations Optimization benchmarks across  Use Case 1 (&#x60;service_unit&#x60;), Use Case 2 (&#x60;surgical_scheduling&#x60;), and Use Case 3 (&#x60;staffing_optimization&#x60;).  Returns:     list[BenchmarkScenarioSchema]: Parsed optimization benchmark scenario items.
     * @return Result<kotlin.collections.List<BenchmarkScenarioSchema>>
     */
    open suspend fun getOptimizationBenchmarksApiV1BenchmarksOptimizationGet(): Result<kotlin.collections.List<BenchmarkScenarioSchema>> {
        val localVariableAuthNames = listOf<String>()

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/benchmarks/optimization",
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
     * Get Sql Benchmarks
     * Returns the gold standard text-to-SQL benchmarks.  Returns:     list[BenchmarkScenarioSchema]: Parsed benchmark list from benchmark_gold.json.
     * @return Result<kotlin.collections.List<BenchmarkScenarioSchema>>
     */
    open suspend fun getSqlBenchmarksApiV1BenchmarksSqlGet(): Result<kotlin.collections.List<BenchmarkScenarioSchema>> {
        val localVariableAuthNames = listOf<String>()

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/benchmarks/sql",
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
     * Post Benchmark Progress
     * Updates the benchmark progress telemetry state (Admin only).  Args:     payload (BenchmarkProgressUpdateRequest): Telemetry progress fields.     current_user (User): Authenticated administrator.  Returns:     BenchmarkTelemetryStateDict: Updated telemetry state snapshot.
     * @param benchmarkProgressUpdateRequest Request parameter `benchmarkProgressUpdateRequest` (`BenchmarkProgressUpdateRequest`) passed to [postBenchmarkProgressApiV1BenchmarksProgressPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [postBenchmarkProgressApiV1BenchmarksProgressPost]. (optional)
     * @return Result<BenchmarkTelemetryStateDict>
     */
    open suspend fun postBenchmarkProgressApiV1BenchmarksProgressPost(
        benchmarkProgressUpdateRequest: BenchmarkProgressUpdateRequest,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<BenchmarkTelemetryStateDict> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = benchmarkProgressUpdateRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/benchmarks/progress",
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
     * Stream Benchmark Progress
     * Server-Sent Events (SSE) endpoint providing real-time telemetry on active benchmark runs.  Args:     poll_interval_seconds (float): Optional delay after emitting a telemetry frame.  Returns:     StreamingResponse: SSE stream emitting live benchmark progress events.
     * @param pollIntervalSeconds Request parameter `pollIntervalSeconds` (`kotlin.Double`) passed to [streamBenchmarkProgressApiV1BenchmarksProgressGet]. (optional, default to 0.0)
     * @return Result<kotlinx.serialization.json.JsonElement>
     */
    open suspend fun streamBenchmarkProgressApiV1BenchmarksProgressGet(
        pollIntervalSeconds: kotlin.Double? = 0.0
    ): Result<kotlinx.serialization.json.JsonElement> {
        val localVariableAuthNames = listOf<String>()

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        pollIntervalSeconds?.apply { localVariableQuery["poll_interval_seconds"] = listOf("$pollIntervalSeconds") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/benchmarks/progress",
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
}

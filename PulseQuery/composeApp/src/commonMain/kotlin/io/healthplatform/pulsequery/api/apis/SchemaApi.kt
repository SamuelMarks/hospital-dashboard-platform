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
import io.healthplatform.pulsequery.api.models.TableInfo
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.serialization.json.Json

/**
 * REST client for `SchemaApi` endpoints returning `Result<T>` without throwing domain or network exceptions.
 */
open class SchemaApi : ApiClient {

    /**
     * Constructs a [SchemaApi] instance with an optional [HttpClientEngine] and [Json] serializer.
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
     * Constructs a [SchemaApi] instance backed by a pre-configured [HttpClient].
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClient Pre-configured Ktor [HttpClient] instance.
     */
    constructor(
        baseUrl: String,
        httpClient: HttpClient
    ) : super(baseUrl = baseUrl, httpClient = httpClient)

    /**
     * Get Database Schema
     * Retrieves the current OLAP database schema (Tables and Columns).  This endpoint introspects the active DuckDB connection in a background worker thread via &#x60;asyncio.to_thread&#x60;, preventing blocking of the main event loop.  Args:     current_user (User): Authenticated user (required for access).  Returns:     list[TableInfo]: A structured list of tables and their column definitions.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<TableInfo>>
     */
    open suspend fun getDatabaseSchemaApiV1SchemaGet(token: kotlin.String? = null): Result<kotlin.collections.List<TableInfo>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/schema/",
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

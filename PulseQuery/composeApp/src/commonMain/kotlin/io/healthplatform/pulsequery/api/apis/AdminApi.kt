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
import io.healthplatform.pulsequery.api.models.AdminSettingsResponse
import io.healthplatform.pulsequery.api.models.AdminSettingsUpdateRequest
import io.healthplatform.pulsequery.api.models.LlmConnectionTestRequest
import io.healthplatform.pulsequery.api.models.LlmProviderHealthResponse
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.serialization.json.Json

/**
 * REST client for `AdminApi` endpoints returning `Result<T>` without throwing domain or network exceptions.
 */
open class AdminApi : ApiClient {

    /**
     * Constructs a [AdminApi] instance with an optional [HttpClientEngine] and [Json] serializer.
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
     * Constructs a [AdminApi] instance backed by a pre-configured [HttpClient].
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClient Pre-configured Ktor [HttpClient] instance.
     */
    constructor(
        baseUrl: String,
        httpClient: HttpClient
    ) : super(baseUrl = baseUrl, httpClient = httpClient)

    /**
     * Read Admin Settings
     * Get system-wide admin settings like API keys and visible models.  Args:     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     AdminSettingsResponse: Current admin settings state.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [readAdminSettingsApiV1AdminSettingsGet]. (optional)
     * @return Result<AdminSettingsResponse>
     */
    open suspend fun readAdminSettingsApiV1AdminSettingsGet(
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<AdminSettingsResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/admin/settings",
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
     * Test Llm Connection
     * Tests connectivity and optional 1-token smoke inference for an LLM provider or model configuration.  Args:     request (LlmConnectionTestRequest): Provider, model, and optional override credentials.     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     LlmProviderHealthResponse: Connection health status, latency, and remediation steps.
     * @param llmConnectionTestRequest Request parameter `llmConnectionTestRequest` (`LlmConnectionTestRequest`) passed to [testLlmConnectionApiV1AdminLlmTestConnectionPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [testLlmConnectionApiV1AdminLlmTestConnectionPost]. (optional)
     * @return Result<LlmProviderHealthResponse>
     */
    open suspend fun testLlmConnectionApiV1AdminLlmTestConnectionPost(
        llmConnectionTestRequest: LlmConnectionTestRequest,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<LlmProviderHealthResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = llmConnectionTestRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/admin/llm/test-connection",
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
     * Write Admin Settings
     * Update system-wide admin settings like API keys and visible models.  Args:     request (AdminSettingsUpdateRequest): Updated admin settings payload.     db (AsyncSession): Active PostgreSQL session.     current_user (User): Authenticated administrator.  Returns:     AdminSettingsResponse: Updated admin settings state.
     * @param adminSettingsUpdateRequest Request parameter `adminSettingsUpdateRequest` (`AdminSettingsUpdateRequest`) passed to [writeAdminSettingsApiV1AdminSettingsPut].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [writeAdminSettingsApiV1AdminSettingsPut]. (optional)
     * @return Result<AdminSettingsResponse>
     */
    open suspend fun writeAdminSettingsApiV1AdminSettingsPut(
        adminSettingsUpdateRequest: AdminSettingsUpdateRequest,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<AdminSettingsResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = adminSettingsUpdateRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.PUT,
            "/api/v1/admin/settings",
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

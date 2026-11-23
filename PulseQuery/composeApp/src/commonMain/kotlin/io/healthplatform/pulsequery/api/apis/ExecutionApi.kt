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
import io.healthplatform.pulsequery.api.models.GlobalFilterParams
import io.healthplatform.pulsequery.api.models.WidgetExecutionPayload
import io.healthplatform.pulsequery.api.models.WidgetRefreshRequest
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.serialization.json.Json

/**
 * REST client for `ExecutionApi` endpoints returning `Result<T>` without throwing domain or network exceptions.
 */
open class ExecutionApi : ApiClient {

    /**
     * Constructs a [ExecutionApi] instance with an optional [HttpClientEngine] and [Json] serializer.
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
     * Constructs a [ExecutionApi] instance backed by a pre-configured [HttpClient].
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClient Pre-configured Ktor [HttpClient] instance.
     */
    constructor(
        baseUrl: String,
        httpClient: HttpClient
    ) : super(baseUrl = baseUrl, httpClient = httpClient)

    /**
     * Refresh Dashboard
     * Refreshes data for ALL widgets in a specific dashboard.  Injects &#x60;global_params&#x60; into SQL queries before execution.  Args:     dashboard_id (UUID): ID of the target dashboard to refresh.     current_user (User): Authenticated user requesting the refresh.     db (AsyncSession): PostgreSQL async database session.     authorization (str | None): Authorization header for token forwarding.     accept_language (str | None): Preferred response language header.     global_params (GlobalFilterParams): Global filter parameters for queries.  Returns:     dict[UUID, WidgetCachePayload]: Map of widget UUID to execution results.
     * @param dashboardId Request parameter `dashboardId` (`kotlin.String`) passed to [refreshDashboardApiV1DashboardsDashboardIdRefreshPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param authorization Request parameter `authorization` (`kotlin.String`) passed to [refreshDashboardApiV1DashboardsDashboardIdRefreshPost]. (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [refreshDashboardApiV1DashboardsDashboardIdRefreshPost]. (optional)
     * @param globalFilterParams Request parameter `globalFilterParams` (`GlobalFilterParams`) passed to [refreshDashboardApiV1DashboardsDashboardIdRefreshPost]. (optional)
     * @return Result<kotlin.collections.Map<kotlin.String, WidgetExecutionPayload>>
     */
    open suspend fun refreshDashboardApiV1DashboardsDashboardIdRefreshPost(
        dashboardId: kotlin.String,
        token: kotlin.String? = null,
        authorization: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null,
        globalFilterParams: GlobalFilterParams? = null
    ): Result<kotlin.collections.Map<kotlin.String, WidgetExecutionPayload>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = globalFilterParams

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        authorization?.apply { localVariableHeaders["authorization"] = this.toString() }
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/dashboards/{dashboard_id}/refresh".replace("{" + "dashboard_id" + "}", "$dashboardId"),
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
     * Refresh Widget
     * Refreshes data for a SINGLE widget.  Supports &#x60;?force_refresh&#x3D;true&#x60; to bypass cache, optional &#x60;natural_text&#x60; and &#x60;processor&#x60; (either as query params or inside &#x60;WidgetRefreshRequest&#x60;), and optional global filter parameters.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_id (UUID): Target widget ID within the dashboard.     current_user (User): Authenticated user requesting refresh.     db (AsyncSession): PostgreSQL async database session.     authorization (str | None): Optional authorization header for forwarding.     accept_language (str | None): Preferred response language header.     force_refresh (bool): Whether to bypass query cache.     natural_text (str | None): Optional user-entered natural text or SQL query.     processor (str | None): Optional processor override (&#x60;&#39;SQL&#39;&#x60;, &#x60;&#39;ollama:&lt;model&gt;&#39;&#x60;, or &#x60;&#39;&lt;provider&gt;:&lt;model&gt;&#39;&#x60;).     refresh_request (WidgetRefreshRequest | None): Optional strongly typed widget refresh request body.  Returns:     dict[UUID, WidgetCachePayload]: Dictionary mapping widget ID to query execution payload.
     * @param dashboardId Request parameter `dashboardId` (`kotlin.String`) passed to [refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost].
     * @param widgetId Request parameter `widgetId` (`kotlin.String`) passed to [refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost].
     * @param forceRefresh Request parameter `forceRefresh` (`kotlin.Boolean`) passed to [refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost]. (optional, default to false)
     * @param naturalText Request parameter `naturalText` (`kotlin.String`) passed to [refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost]. (optional)
     * @param processor Request parameter `processor` (`kotlin.String`) passed to [refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost]. (optional)
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param authorization Request parameter `authorization` (`kotlin.String`) passed to [refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost]. (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost]. (optional)
     * @param widgetRefreshRequest Request parameter `widgetRefreshRequest` (`WidgetRefreshRequest`) passed to [refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost]. (optional)
     * @return Result<kotlin.collections.Map<kotlin.String, WidgetExecutionPayload>>
     */
    open suspend fun refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost(
        dashboardId: kotlin.String,
        widgetId: kotlin.String,
        forceRefresh: kotlin.Boolean? = false,
        naturalText: kotlin.String? = null,
        processor: kotlin.String? = null,
        token: kotlin.String? = null,
        authorization: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null,
        widgetRefreshRequest: WidgetRefreshRequest? = null
    ): Result<kotlin.collections.Map<kotlin.String, WidgetExecutionPayload>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = widgetRefreshRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        forceRefresh?.apply { localVariableQuery["force_refresh"] = listOf("$forceRefresh") }
        naturalText?.apply { localVariableQuery["natural_text"] = listOf("$naturalText") }
        processor?.apply { localVariableQuery["processor"] = listOf("$processor") }
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        authorization?.apply { localVariableHeaders["authorization"] = this.toString() }
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/dashboards/{dashboard_id}/widgets/{widget_id}/refresh".replace("{" + "dashboard_id" + "}", "$dashboardId").replace("{" + "widget_id" + "}", "$widgetId"),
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

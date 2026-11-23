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
import io.healthplatform.pulsequery.api.models.DashboardCreate
import io.healthplatform.pulsequery.api.models.DashboardResponse
import io.healthplatform.pulsequery.api.models.DashboardShareCreate
import io.healthplatform.pulsequery.api.models.DashboardShareResponse
import io.healthplatform.pulsequery.api.models.WidgetIn
import io.healthplatform.pulsequery.api.models.WidgetReorderRequest
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.api.models.WidgetUpdate
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.serialization.json.Json

/**
 * REST client for `DashboardsApi` endpoints returning `Result<T>` without throwing domain or network exceptions.
 */
open class DashboardsApi : ApiClient {

    /**
     * Constructs a [DashboardsApi] instance with an optional [HttpClientEngine] and [Json] serializer.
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
     * Constructs a [DashboardsApi] instance backed by a pre-configured [HttpClient].
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClient Pre-configured Ktor [HttpClient] instance.
     */
    constructor(
        baseUrl: String,
        httpClient: HttpClient
    ) : super(baseUrl = baseUrl, httpClient = httpClient)

    /**
     * Clone Dashboard
     * Creates a deep copy of an existing dashboard and all its widgets.  Args:     dashboard_id (UUID): The ID of the dashboard to clone.     current_user (User): Authenticated user.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Newly cloned dashboard.
     * @param dashboardId Request parameter `dashboardId` (`kotlin.String`) passed to [cloneDashboardApiV1DashboardsDashboardIdClonePost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [cloneDashboardApiV1DashboardsDashboardIdClonePost]. (optional)
     * @return Result<DashboardResponse>
     */
    open suspend fun cloneDashboardApiV1DashboardsDashboardIdClonePost(
        dashboardId: kotlin.String,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<DashboardResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/dashboards/{dashboard_id}/clone".replace("{" + "dashboard_id" + "}", "$dashboardId"),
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
     * Create Dashboard
     * Creates a new empty dashboard.  Args:     dashboard_in (DashboardCreate): Dashboard creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Dashboard: Newly created dashboard.
     * @param dashboardCreate Request parameter `dashboardCreate` (`DashboardCreate`) passed to [createDashboardApiV1DashboardsPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<DashboardResponse>
     */
    open suspend fun createDashboardApiV1DashboardsPost(
        dashboardCreate: DashboardCreate,
        token: kotlin.String? = null
    ): Result<DashboardResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = dashboardCreate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/dashboards/",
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
     * Create Widget
     * Adds a widget to the dashboard with dry-run SQL validation.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_in (WidgetCreate): Polymorphic widget creation payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Widget: Created widget model.
     * @param dashboardId Request parameter `dashboardId` (`kotlin.String`) passed to [createWidgetApiV1DashboardsDashboardIdWidgetsPost].
     * @param widgetIn Request parameter `widgetIn` (`WidgetIn`) passed to [createWidgetApiV1DashboardsDashboardIdWidgetsPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [createWidgetApiV1DashboardsDashboardIdWidgetsPost]. (optional)
     * @return Result<WidgetResponse>
     */
    open suspend fun createWidgetApiV1DashboardsDashboardIdWidgetsPost(
        dashboardId: kotlin.String,
        widgetIn: WidgetIn,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<WidgetResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = widgetIn

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/dashboards/{dashboard_id}/widgets".replace("{" + "dashboard_id" + "}", "$dashboardId"),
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
     * Delete Dashboard
     * Deletes a dashboard (cascading to widgets and shares). Only the owner can delete.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated owner.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.
     * @param dashboardId Request parameter `dashboardId` (`kotlin.String`) passed to [deleteDashboardApiV1DashboardsDashboardIdDelete].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [deleteDashboardApiV1DashboardsDashboardIdDelete]. (optional)
     * @return Result<Unit>
     */
    open suspend fun deleteDashboardApiV1DashboardsDashboardIdDelete(
        dashboardId: kotlin.String,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<Unit> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.DELETE,
            "/api/v1/dashboards/{dashboard_id}".replace("{" + "dashboard_id" + "}", "$dashboardId"),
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
     * Delete Dashboard Share
     * Revokes a dashboard share. Only the dashboard owner can revoke shares.  Args:     dashboard_id (UUID): Target dashboard ID.     share_id (UUID): Share ID to revoke.     current_user (User): Authenticated user (must be owner).     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.
     * @param dashboardId Request parameter `dashboardId` (`kotlin.String`) passed to [deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete].
     * @param shareId Request parameter `shareId` (`kotlin.String`) passed to [deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete]. (optional)
     * @return Result<Unit>
     */
    open suspend fun deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete(
        dashboardId: kotlin.String,
        shareId: kotlin.String,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<Unit> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.DELETE,
            "/api/v1/dashboards/{dashboard_id}/shares/{share_id}".replace("{" + "dashboard_id" + "}", "$dashboardId").replace("{" + "share_id" + "}", "$shareId"),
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
     * Delete Widget
     * Deletes a widget from a dashboard.  Args:     widget_id (UUID): Target widget ID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.
     * @param widgetId Request parameter `widgetId` (`kotlin.String`) passed to [deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete]. (optional)
     * @return Result<Unit>
     */
    open suspend fun deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete(
        widgetId: kotlin.String,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<Unit> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.DELETE,
            "/api/v1/dashboards/widgets/{widget_id}".replace("{" + "widget_id" + "}", "$widgetId"),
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
     * Export Dashboard
     * Exports dashboard layout, configuration, and data snapshot in JSON or CSV format.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user requesting export.     db (AsyncSession): Database session.     format (str): Export format (&#39;json&#39; or &#39;csv&#39;).     accept_language (str | None): Language preference header.  Returns:     Response: File download stream with appropriate media type.
     * @param dashboardId Request parameter `dashboardId` (`kotlin.String`) passed to [exportDashboardApiV1DashboardsDashboardIdExportGet].
     * @param format Request parameter `format` (`kotlin.String`) passed to [exportDashboardApiV1DashboardsDashboardIdExportGet]. (optional, default to "json")
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [exportDashboardApiV1DashboardsDashboardIdExportGet]. (optional)
     * @return Result<kotlinx.serialization.json.JsonElement>
     */
    open suspend fun exportDashboardApiV1DashboardsDashboardIdExportGet(
        dashboardId: kotlin.String,
        format: kotlin.String? = "json",
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<kotlin.String> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        format?.apply { localVariableQuery["format"] = listOf("$format") }
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/dashboards/{dashboard_id}/export".replace("{" + "dashboard_id" + "}", "$dashboardId"),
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
     * Export Dashboard Pdf
     * Exports dashboard layout, clinical metadata, and data snapshot formatted as a PDF report.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user requesting export.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     Response: Binary stream formatted as an application/pdf document.
     * @param dashboardId Request parameter `dashboardId` (`kotlin.String`) passed to [exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet]. (optional)
     * @return Result<kotlinx.serialization.json.JsonElement>
     */
    open suspend fun exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet(
        dashboardId: kotlin.String,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<kotlin.ByteArray> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/dashboards/{dashboard_id}/export/pdf".replace("{" + "dashboard_id" + "}", "$dashboardId"),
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
     * Export Widget
     * Exports an individual widget configuration and its analytical data snapshot.  Args:     dashboard_id (UUID): Target dashboard ID.     widget_id (UUID): Target widget ID within the dashboard.     current_user (User): Authenticated user requesting export.     db (AsyncSession): PostgreSQL async database session.     format (str): Export format (&#39;json&#39; or &#39;csv&#39;).     accept_language (str | None): Language preference header.  Returns:     Response: Streaming file download with appropriate MIME type and Content-Disposition.
     * @param dashboardId Request parameter `dashboardId` (`kotlin.String`) passed to [exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet].
     * @param widgetId Request parameter `widgetId` (`kotlin.String`) passed to [exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet].
     * @param format Request parameter `format` (`kotlin.String`) passed to [exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet]. (optional, default to "json")
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet]. (optional)
     * @return Result<kotlinx.serialization.json.JsonElement>
     */
    open suspend fun exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet(
        dashboardId: kotlin.String,
        widgetId: kotlin.String,
        format: kotlin.String? = "json",
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<kotlinx.serialization.json.JsonElement> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        format?.apply { localVariableQuery["format"] = listOf("$format") }
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/dashboards/{dashboard_id}/widgets/{widget_id}/export".replace("{" + "dashboard_id" + "}", "$dashboardId").replace("{" + "widget_id" + "}", "$widgetId"),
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
     * Get Dashboard
     * Gets details for a specific dashboard.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Authorized dashboard model.
     * @param dashboardId Request parameter `dashboardId` (`kotlin.String`) passed to [getDashboardApiV1DashboardsDashboardIdGet].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [getDashboardApiV1DashboardsDashboardIdGet]. (optional)
     * @return Result<DashboardResponse>
     */
    open suspend fun getDashboardApiV1DashboardsDashboardIdGet(
        dashboardId: kotlin.String,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<DashboardResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/dashboards/{dashboard_id}".replace("{" + "dashboard_id" + "}", "$dashboardId"),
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
     * List Dashboard Shares
     * Lists all active shares on a dashboard. Accessible to owners and collaborators.  Args:     dashboard_id (UUID): Target dashboard ID.     current_user (User): Authenticated user with access.     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     list[DashboardShareResponse]: List of active shares.
     * @param dashboardId Request parameter `dashboardId` (`kotlin.String`) passed to [listDashboardSharesApiV1DashboardsDashboardIdSharesGet].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [listDashboardSharesApiV1DashboardsDashboardIdSharesGet]. (optional)
     * @return Result<kotlin.collections.List<DashboardShareResponse>>
     */
    open suspend fun listDashboardSharesApiV1DashboardsDashboardIdSharesGet(
        dashboardId: kotlin.String,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<kotlin.collections.List<DashboardShareResponse>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/dashboards/{dashboard_id}/shares".replace("{" + "dashboard_id" + "}", "$dashboardId"),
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
     * List Dashboards
     * Lists all dashboards owned by or shared with the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Dashboard]: List of accessible dashboards.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<DashboardResponse>>
     */
    open suspend fun listDashboardsApiV1DashboardsGet(token: kotlin.String? = null): Result<kotlin.collections.List<DashboardResponse>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/dashboards",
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
     * List Dashboards
     * Lists all dashboards owned by or shared with the current user.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     list[Dashboard]: List of accessible dashboards.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<DashboardResponse>>
     */
    open suspend fun listDashboardsApiV1DashboardsGet_0(token: kotlin.String? = null): Result<kotlin.collections.List<DashboardResponse>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/dashboards/",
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
     * Reorder Widgets
     * Bulk updates widget positions and groups for drag-and-drop persistence.  Args:     dashboard_id (UUID): Target dashboard ID.     request (WidgetReorderRequest): Bulk reorder items.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     dict[str, int]: Count of updated widgets.
     * @param dashboardId Request parameter `dashboardId` (`kotlin.String`) passed to [reorderWidgetsApiV1DashboardsDashboardIdReorderPost].
     * @param widgetReorderRequest Request parameter `widgetReorderRequest` (`WidgetReorderRequest`) passed to [reorderWidgetsApiV1DashboardsDashboardIdReorderPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [reorderWidgetsApiV1DashboardsDashboardIdReorderPost]. (optional)
     * @return Result<kotlin.collections.Map<kotlin.String, kotlin.Int>>
     */
    open suspend fun reorderWidgetsApiV1DashboardsDashboardIdReorderPost(
        dashboardId: kotlin.String,
        widgetReorderRequest: WidgetReorderRequest,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<kotlin.collections.Map<kotlin.String, kotlin.Int>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = widgetReorderRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/dashboards/{dashboard_id}/reorder".replace("{" + "dashboard_id" + "}", "$dashboardId"),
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
     * Restore Default Dashboard
     * Re-creates the standard &#39;Hospital Command Center&#39; dashboard.  Args:     current_user (User): Authenticated user.     db (AsyncSession): Active database session.  Returns:     Dashboard: Restored default dashboard.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<DashboardResponse>
     */
    open suspend fun restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost(token: kotlin.String? = null): Result<DashboardResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/dashboards/restore-defaults",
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
     * Share Dashboard
     * Shares a dashboard with another user by email. Only the dashboard owner can share.  Args:     dashboard_id (UUID): Target dashboard ID.     share_in (DashboardShareCreate): Email and permission level (&#39;VIEW&#39; or &#39;EDIT&#39;).     current_user (User): Authenticated user (must be owner).     db (AsyncSession): Database session.     accept_language (str | None): Language preference header.  Returns:     DashboardShareResponse: Details of created or updated share.
     * @param dashboardId Request parameter `dashboardId` (`kotlin.String`) passed to [shareDashboardApiV1DashboardsDashboardIdSharesPost].
     * @param dashboardShareCreate Request parameter `dashboardShareCreate` (`DashboardShareCreate`) passed to [shareDashboardApiV1DashboardsDashboardIdSharesPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [shareDashboardApiV1DashboardsDashboardIdSharesPost]. (optional)
     * @return Result<DashboardShareResponse>
     */
    open suspend fun shareDashboardApiV1DashboardsDashboardIdSharesPost(
        dashboardId: kotlin.String,
        dashboardShareCreate: DashboardShareCreate,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<DashboardShareResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = dashboardShareCreate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/dashboards/{dashboard_id}/shares".replace("{" + "dashboard_id" + "}", "$dashboardId"),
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
     * Update Dashboard
     * Renames an existing dashboard.  Args:     dashboard_id (UUID): Target dashboard ID.     dashboard_update (DashboardCreate): Updated name payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Dashboard: Updated dashboard model.
     * @param dashboardId Request parameter `dashboardId` (`kotlin.String`) passed to [updateDashboardApiV1DashboardsDashboardIdPut].
     * @param dashboardCreate Request parameter `dashboardCreate` (`DashboardCreate`) passed to [updateDashboardApiV1DashboardsDashboardIdPut].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [updateDashboardApiV1DashboardsDashboardIdPut]. (optional)
     * @return Result<DashboardResponse>
     */
    open suspend fun updateDashboardApiV1DashboardsDashboardIdPut(
        dashboardId: kotlin.String,
        dashboardCreate: DashboardCreate,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<DashboardResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = dashboardCreate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.PUT,
            "/api/v1/dashboards/{dashboard_id}".replace("{" + "dashboard_id" + "}", "$dashboardId"),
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
     * Update Widget
     * Updates widget configuration (e.g., resize, change query) with dry-run SQL validation.  Args:     widget_id (UUID): Target widget ID.     widget_in (WidgetUpdate): Partial widget update payload.     current_user (User): Authenticated user.     db (AsyncSession): Active database session.     accept_language (str | None): Language preference header.  Returns:     Widget: Updated widget model.
     * @param widgetId Request parameter `widgetId` (`kotlin.String`) passed to [updateWidgetApiV1DashboardsWidgetsWidgetIdPut].
     * @param widgetUpdate Request parameter `widgetUpdate` (`WidgetUpdate`) passed to [updateWidgetApiV1DashboardsWidgetsWidgetIdPut].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [updateWidgetApiV1DashboardsWidgetsWidgetIdPut]. (optional)
     * @return Result<WidgetResponse>
     */
    open suspend fun updateWidgetApiV1DashboardsWidgetsWidgetIdPut(
        widgetId: kotlin.String,
        widgetUpdate: WidgetUpdate,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<WidgetResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = widgetUpdate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.PUT,
            "/api/v1/dashboards/widgets/{widget_id}".replace("{" + "widget_id" + "}", "$widgetId"),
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

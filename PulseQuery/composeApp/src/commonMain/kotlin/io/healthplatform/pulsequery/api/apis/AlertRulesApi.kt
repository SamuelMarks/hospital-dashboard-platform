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
import io.healthplatform.pulsequery.api.models.AlertRuleCreate
import io.healthplatform.pulsequery.api.models.AlertRuleResponse
import io.healthplatform.pulsequery.api.models.AlertRuleUpdate
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.serialization.json.Json

/**
 * REST client for `AlertRulesApi` endpoints returning `Result<T>` without throwing domain or network exceptions.
 */
open class AlertRulesApi : ApiClient {

    /**
     * Constructs a [AlertRulesApi] instance with an optional [HttpClientEngine] and [Json] serializer.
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
     * Constructs a [AlertRulesApi] instance backed by a pre-configured [HttpClient].
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClient Pre-configured Ktor [HttpClient] instance.
     */
    constructor(
        baseUrl: String,
        httpClient: HttpClient
    ) : super(baseUrl = baseUrl, httpClient = httpClient)

    /**
     * Create Alert Rule
     * Creates a new clinical alert rule with configured unit and occupancy threshold.  Args:     request (AlertRuleCreate): Creation payload with category, threshold, and severity.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The newly created and persisted alert rule.
     * @param alertRuleCreate Request parameter `alertRuleCreate` (`AlertRuleCreate`) passed to [createAlertRuleApiV1AnalyticsAlertRulesPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<AlertRuleResponse>
     */
    open suspend fun createAlertRuleApiV1AnalyticsAlertRulesPost(
        alertRuleCreate: AlertRuleCreate,
        token: kotlin.String? = null
    ): Result<AlertRuleResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = alertRuleCreate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/analytics/alert-rules/",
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
     * Create Alert Rule
     * Creates a new clinical alert rule with configured unit and occupancy threshold.  Args:     request (AlertRuleCreate): Creation payload with category, threshold, and severity.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The newly created and persisted alert rule.
     * @param alertRuleCreate Request parameter `alertRuleCreate` (`AlertRuleCreate`) passed to [createAlertRuleApiV1AnalyticsAlertRulesPost_0].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<AlertRuleResponse>
     */
    open suspend fun createAlertRuleApiV1AnalyticsAlertRulesPost_0(
        alertRuleCreate: AlertRuleCreate,
        token: kotlin.String? = null
    ): Result<AlertRuleResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = alertRuleCreate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/analytics/alert-rules",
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
     * Delete Alert Rule
     * Deletes an existing clinical alert rule by UUID.  Args:     rule_id (UUID): Unique alert rule identifier to remove.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Raises:     HTTPException: 404 if the rule does not exist.
     * @param ruleId Request parameter `ruleId` (`kotlin.String`) passed to [deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<Unit>
     */
    open suspend fun deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete(
        ruleId: kotlin.String,
        token: kotlin.String? = null
    ): Result<Unit> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.DELETE,
            "/api/v1/analytics/alert-rules/{rule_id}".replace("{" + "rule_id" + "}", "$ruleId"),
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
     * Get Alert Rule
     * Retrieves a single clinical alert rule by its UUID.  Args:     rule_id (UUID): Unique alert rule identifier.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The requested alert rule entity.  Raises:     HTTPException: 404 if the rule does not exist.
     * @param ruleId Request parameter `ruleId` (`kotlin.String`) passed to [getAlertRuleApiV1AnalyticsAlertRulesRuleIdGet].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<AlertRuleResponse>
     */
    open suspend fun getAlertRuleApiV1AnalyticsAlertRulesRuleIdGet(
        ruleId: kotlin.String,
        token: kotlin.String? = null
    ): Result<AlertRuleResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/analytics/alert-rules/{rule_id}".replace("{" + "rule_id" + "}", "$ruleId"),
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
     * List Alert Rules
     * Lists all configured hospital capacity alert rules.  Args:     current_user (User): Authenticated requesting user.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[AlertRule]: List of active and inactive alert rules.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<AlertRuleResponse>>
     */
    open suspend fun listAlertRulesApiV1AnalyticsAlertRulesGet(
        token: kotlin.String? = null
    ): Result<kotlin.collections.List<AlertRuleResponse>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/analytics/alert-rules/",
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
     * List Alert Rules
     * Lists all configured hospital capacity alert rules.  Args:     current_user (User): Authenticated requesting user.     db (AsyncSession): PostgreSQL async database session.  Returns:     list[AlertRule]: List of active and inactive alert rules.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<AlertRuleResponse>>
     */
    open suspend fun listAlertRulesApiV1AnalyticsAlertRulesGet_0(
        token: kotlin.String? = null
    ): Result<kotlin.collections.List<AlertRuleResponse>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/analytics/alert-rules",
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
     * Update Alert Rule
     * Updates an existing clinical alert rule with partial attribute modifications.  Args:     rule_id (UUID): Unique alert rule identifier.     request (AlertRuleUpdate): Attributes to update.     current_user (User): Authenticated user.     db (AsyncSession): PostgreSQL async database session.  Returns:     AlertRule: The updated alert rule entity.  Raises:     HTTPException: 404 if the rule does not exist.
     * @param ruleId Request parameter `ruleId` (`kotlin.String`) passed to [updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut].
     * @param alertRuleUpdate Request parameter `alertRuleUpdate` (`AlertRuleUpdate`) passed to [updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<AlertRuleResponse>
     */
    open suspend fun updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut(
        ruleId: kotlin.String,
        alertRuleUpdate: AlertRuleUpdate,
        token: kotlin.String? = null
    ): Result<AlertRuleResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = alertRuleUpdate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.PUT,
            "/api/v1/analytics/alert-rules/{rule_id}".replace("{" + "rule_id" + "}", "$ruleId"),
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

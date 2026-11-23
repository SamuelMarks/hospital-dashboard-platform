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
import io.healthplatform.pulsequery.api.models.UserResponse
import io.healthplatform.pulsequery.api.models.UserRoleUpdate
import io.healthplatform.pulsequery.api.models.UserStatusUpdate
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.serialization.json.Json

/**
 * REST client for `AdminUsersApi` endpoints returning `Result<T>` without throwing domain or network exceptions.
 */
open class AdminUsersApi : ApiClient {

    /**
     * Constructs a [AdminUsersApi] instance with an optional [HttpClientEngine] and [Json] serializer.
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
     * Constructs a [AdminUsersApi] instance backed by a pre-configured [HttpClient].
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClient Pre-configured Ktor [HttpClient] instance.
     */
    constructor(
        baseUrl: String,
        httpClient: HttpClient
    ) : super(baseUrl = baseUrl, httpClient = httpClient)

    /**
     * List Users
     * Lists hospital platform users with optional role filtering and email search.  Args:     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.     limit (int): Pagination batch size limit (1 - 200). Defaults to 50.     offset (int): Pagination record offset. Defaults to 0.     role (str | None): Optional clinical role filter. Defaults to None.     search (str | None): Optional email search substring. Defaults to None.  Returns:     list[User]: Filtered list of registered user profiles.
     * @param limit Request parameter `limit` (`kotlin.Int`) passed to [listUsersApiV1AdminUsersGet]. (optional, default to 50)
     * @param offset Request parameter `offset` (`kotlin.Int`) passed to [listUsersApiV1AdminUsersGet]. (optional, default to 0)
     * @param role Request parameter `role` (`kotlin.String`) passed to [listUsersApiV1AdminUsersGet]. (optional)
     * @param search Request parameter `search` (`kotlin.String`) passed to [listUsersApiV1AdminUsersGet]. (optional)
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [listUsersApiV1AdminUsersGet]. (optional)
     * @return Result<kotlin.collections.List<UserResponse>>
     */
    open suspend fun listUsersApiV1AdminUsersGet(
        limit: kotlin.Int? = 50,
        offset: kotlin.Int? = 0,
        role: kotlin.String? = null,
        search: kotlin.String? = null,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<kotlin.collections.List<UserResponse>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        limit?.apply { localVariableQuery["limit"] = listOf("$limit") }
        offset?.apply { localVariableQuery["offset"] = listOf("$offset") }
        role?.apply { localVariableQuery["role"] = listOf("$role") }
        search?.apply { localVariableQuery["search"] = listOf("$search") }
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/admin/users/",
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
     * List Users
     * Lists hospital platform users with optional role filtering and email search.  Args:     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.     limit (int): Pagination batch size limit (1 - 200). Defaults to 50.     offset (int): Pagination record offset. Defaults to 0.     role (str | None): Optional clinical role filter. Defaults to None.     search (str | None): Optional email search substring. Defaults to None.  Returns:     list[User]: Filtered list of registered user profiles.
     * @param limit Request parameter `limit` (`kotlin.Int`) passed to [listUsersApiV1AdminUsersGet_0]. (optional, default to 50)
     * @param offset Request parameter `offset` (`kotlin.Int`) passed to [listUsersApiV1AdminUsersGet_0]. (optional, default to 0)
     * @param role Request parameter `role` (`kotlin.String`) passed to [listUsersApiV1AdminUsersGet_0]. (optional)
     * @param search Request parameter `search` (`kotlin.String`) passed to [listUsersApiV1AdminUsersGet_0]. (optional)
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [listUsersApiV1AdminUsersGet_0]. (optional)
     * @return Result<kotlin.collections.List<UserResponse>>
     */
    open suspend fun listUsersApiV1AdminUsersGet_0(
        limit: kotlin.Int? = 50,
        offset: kotlin.Int? = 0,
        role: kotlin.String? = null,
        search: kotlin.String? = null,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<kotlin.collections.List<UserResponse>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        limit?.apply { localVariableQuery["limit"] = listOf("$limit") }
        offset?.apply { localVariableQuery["offset"] = listOf("$offset") }
        role?.apply { localVariableQuery["role"] = listOf("$role") }
        search?.apply { localVariableQuery["search"] = listOf("$search") }
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/admin/users",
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
     * Update User Role
     * Updates the clinical or administrative role assignment for a target user.  Args:     user_id (UUID): Target user identifier.     payload (UserRoleUpdate): Desired new clinical role string.     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.  Returns:     User: The updated user profile entity.  Raises:     HTTPException: 400 if the role is invalid, 404 if the user is not found.
     * @param userId Request parameter `userId` (`kotlin.String`) passed to [updateUserRoleApiV1AdminUsersUserIdRolePut].
     * @param userRoleUpdate Request parameter `userRoleUpdate` (`UserRoleUpdate`) passed to [updateUserRoleApiV1AdminUsersUserIdRolePut].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [updateUserRoleApiV1AdminUsersUserIdRolePut]. (optional)
     * @return Result<UserResponse>
     */
    open suspend fun updateUserRoleApiV1AdminUsersUserIdRolePut(
        userId: kotlin.String,
        userRoleUpdate: UserRoleUpdate,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<UserResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = userRoleUpdate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.PUT,
            "/api/v1/admin/users/{user_id}/role".replace("{" + "user_id" + "}", "$userId"),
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
     * Update User Status
     * Activates or suspends a hospital user platform account.  Prevents administrators from suspending their own active account.  Args:     user_id (UUID): Target user identifier.     payload (UserStatusUpdate): New active flag state.     db (AsyncSession): PostgreSQL async database session.     current_user (User): Requesting administrator user.  Returns:     User: The updated user profile entity.  Raises:     HTTPException: 400 if administrator attempts self-suspension, 404 if not found.
     * @param userId Request parameter `userId` (`kotlin.String`) passed to [updateUserStatusApiV1AdminUsersUserIdStatusPut].
     * @param userStatusUpdate Request parameter `userStatusUpdate` (`UserStatusUpdate`) passed to [updateUserStatusApiV1AdminUsersUserIdStatusPut].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [updateUserStatusApiV1AdminUsersUserIdStatusPut]. (optional)
     * @return Result<UserResponse>
     */
    open suspend fun updateUserStatusApiV1AdminUsersUserIdStatusPut(
        userId: kotlin.String,
        userStatusUpdate: UserStatusUpdate,
        token: kotlin.String? = null,
        acceptLanguage: kotlin.String? = null
    ): Result<UserResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = userStatusUpdate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.PUT,
            "/api/v1/admin/users/{user_id}/status".replace("{" + "user_id" + "}", "$userId"),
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

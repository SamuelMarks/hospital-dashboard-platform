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
import io.healthplatform.pulsequery.api.models.ForgotPasswordRequest
import io.healthplatform.pulsequery.api.models.PasswordResetResponse
import io.healthplatform.pulsequery.api.models.RefreshTokenRequest
import io.healthplatform.pulsequery.api.models.ResetPasswordRequest
import io.healthplatform.pulsequery.api.models.Token
import io.healthplatform.pulsequery.api.models.UserCreate
import io.healthplatform.pulsequery.api.models.UserResponse
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.http.ParametersBuilder
import kotlinx.serialization.json.Json

/**
 * REST client for `AuthApi` endpoints returning `Result<T>` without throwing domain or network exceptions.
 */
open class AuthApi : ApiClient {

    /**
     * Constructs a [AuthApi] instance with an optional [HttpClientEngine] and [Json] serializer.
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
     * Constructs a [AuthApi] instance backed by a pre-configured [HttpClient].
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClient Pre-configured Ktor [HttpClient] instance.
     */
    constructor(
        baseUrl: String,
        httpClient: HttpClient
    ) : super(baseUrl = baseUrl, httpClient = httpClient)

    /**
     * Forgot Password
     * Generates a secure password reset token and dispatches reset instructions.  Args:     payload (ForgotPasswordRequest): Email address of requesting user.     db (AsyncSession): PostgreSQL async database session.     email_service (EmailNotificationService): Transactional email service dependency.  Returns:     PasswordResetResponse: Confirmation message (reset token omitted from response).
     * @param forgotPasswordRequest Request parameter `forgotPasswordRequest` (`ForgotPasswordRequest`) passed to [forgotPasswordApiV1AuthForgotPasswordPost].
     * @return Result<PasswordResetResponse>
     */
    open suspend fun forgotPasswordApiV1AuthForgotPasswordPost(
        forgotPasswordRequest: ForgotPasswordRequest
    ): Result<PasswordResetResponse> {
        val localVariableAuthNames = listOf<String>()

        val localVariableBody = forgotPasswordRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/auth/forgot-password",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Login Access Token
     * OAuth2 compatible token login issuing an access token and setting an &#x60;HttpOnly; Secure; SameSite&#x3D;Strict&#x60; refresh cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for setting the &#x60;HttpOnly&#x60; refresh cookie.     form_data (OAuth2PasswordRequestForm): Login credentials (&#x60;username&#x3D;email&#x60;).     db (AsyncSession): Database session.     accept_language (str | None): Optional HTTP &#x60;Accept-Language&#x60; header for localized error messages.  Returns:     Token: Access and refresh tokens.
     * @param username Request parameter `username` (`kotlin.String`) passed to [loginAccessTokenApiV1AuthLoginPost].
     * @param password Request parameter `password` (`kotlin.String`) passed to [loginAccessTokenApiV1AuthLoginPost].
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [loginAccessTokenApiV1AuthLoginPost]. (optional)
     * @param grantType Request parameter `grantType` (`kotlin.String`) passed to [loginAccessTokenApiV1AuthLoginPost]. (optional)
     * @param scope Request parameter `scope` (`kotlin.String`) passed to [loginAccessTokenApiV1AuthLoginPost]. (optional, default to "")
     * @param clientId Request parameter `clientId` (`kotlin.String`) passed to [loginAccessTokenApiV1AuthLoginPost]. (optional)
     * @param clientSecret Request parameter `clientSecret` (`kotlin.String`) passed to [loginAccessTokenApiV1AuthLoginPost]. (optional)
     * @return Result<Token>
     */
    open suspend fun loginAccessTokenApiV1AuthLoginPost(
        username: kotlin.String,
        password: kotlin.String,
        acceptLanguage: kotlin.String? = null,
        grantType: kotlin.String? = null,
        scope: kotlin.String? = "",
        clientId: kotlin.String? = null,
        clientSecret: kotlin.String? = null
    ): Result<Token> {
        val localVariableAuthNames = listOf<String>()

        val localVariableBody = ParametersBuilder().also {
            grantType?.apply { it.append("grant_type", grantType.toString()) }
            it.append("username", username.toString())
            it.append("password", password.toString())
            scope?.apply { it.append("scope", scope.toString()) }
            clientId?.apply { it.append("client_id", clientId.toString()) }
            clientSecret?.apply { it.append("client_secret", clientSecret.toString()) }
        }.build()

        val localVariableQuery = mutableMapOf<String, List<String>>()
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/auth/login",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
        )

        return urlEncodedFormRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Read Users Me
     * Fetches the current logged in user profile.  Args:     current_user (User): Authenticated user.  Returns:     User: Current user model instance.
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<UserResponse>
     */
    open suspend fun readUsersMeApiV1AuthMeGet(token: kotlin.String? = null): Result<UserResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/auth/me",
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
     * Refresh Access Token
     * Rotates an active refresh token supplied via &#x60;HttpOnly&#x60; cookie (or native client JSON body)  and issues a new access token and rotated &#x60;HttpOnly; Secure; SameSite&#x3D;Strict&#x60; refresh cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for rotating the &#x60;HttpOnly&#x60; refresh cookie.     db (AsyncSession): PostgreSQL async database session.     payload (RefreshTokenRequest | None): Optional JSON refresh token body for native mobile/desktop clients.     refresh_cookie (str | None): &#x60;HttpOnly&#x60; refresh token cookie sent by browser clients.  Returns:     Token: New rotated access and refresh tokens.
     * @param pulseRefreshToken Request parameter `pulseRefreshToken` (`kotlin.String`) passed to [refreshAccessTokenApiV1AuthRefreshPost]. (optional)
     * @param refreshTokenRequest Request parameter `refreshTokenRequest` (`RefreshTokenRequest`) passed to [refreshAccessTokenApiV1AuthRefreshPost]. (optional)
     * @return Result<Token>
     */
    open suspend fun refreshAccessTokenApiV1AuthRefreshPost(
        pulseRefreshToken: kotlin.String? = null,
        refreshTokenRequest: RefreshTokenRequest? = null
    ): Result<Token> {
        val localVariableAuthNames = listOf<String>()

        val localVariableBody = refreshTokenRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/auth/refresh",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Register User
     * Registers a new user in the system and provisions their default dashboard.  Args:     user_in (UserCreate): The payload containing email and password.     db (AsyncSession): Database session.     accept_language (str | None): Optional HTTP &#x60;Accept-Language&#x60; header for localized error messages.  Returns:     User: The newly created user object.
     * @param userCreate Request parameter `userCreate` (`UserCreate`) passed to [registerUserApiV1AuthRegisterPost].
     * @param acceptLanguage Request parameter `acceptLanguage` (`kotlin.String`) passed to [registerUserApiV1AuthRegisterPost]. (optional)
     * @return Result<UserResponse>
     */
    open suspend fun registerUserApiV1AuthRegisterPost(
        userCreate: UserCreate,
        acceptLanguage: kotlin.String? = null
    ): Result<UserResponse> {
        val localVariableAuthNames = listOf<String>()

        val localVariableBody = userCreate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        val localVariableHeaders = mutableMapOf<String, String>()
        acceptLanguage?.apply { localVariableHeaders["Accept-Language"] = this.toString() }

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/auth/register",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Reset Password
     * Resets user account password and revokes existing sessions.  Args:     payload (ResetPasswordRequest): Reset token and new password.     db (AsyncSession): PostgreSQL async database session.  Returns:     PasswordResetResponse: Success confirmation message.
     * @param resetPasswordRequest Request parameter `resetPasswordRequest` (`ResetPasswordRequest`) passed to [resetPasswordApiV1AuthResetPasswordPost].
     * @return Result<PasswordResetResponse>
     */
    open suspend fun resetPasswordApiV1AuthResetPasswordPost(resetPasswordRequest: ResetPasswordRequest): Result<PasswordResetResponse> {
        val localVariableAuthNames = listOf<String>()

        val localVariableBody = resetPasswordRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/auth/reset-password",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Revoke Session
     * Revokes an active refresh token session from cookie or JSON body and clears the &#x60;HttpOnly&#x60; cookie.  Args:     response (Response): Outgoing FastAPI HTTP response for expiring the &#x60;HttpOnly&#x60; refresh cookie.     db (AsyncSession): PostgreSQL async database session.     payload (RefreshTokenRequest | None): Optional JSON refresh token body for native clients.     refresh_cookie (str | None): &#x60;HttpOnly&#x60; refresh token cookie sent by browser clients.
     * @param pulseRefreshToken Request parameter `pulseRefreshToken` (`kotlin.String`) passed to [revokeSessionApiV1AuthRevokePost]. (optional)
     * @param refreshTokenRequest Request parameter `refreshTokenRequest` (`RefreshTokenRequest`) passed to [revokeSessionApiV1AuthRevokePost]. (optional)
     * @return Result<Unit>
     */
    open suspend fun revokeSessionApiV1AuthRevokePost(
        pulseRefreshToken: kotlin.String? = null,
        refreshTokenRequest: RefreshTokenRequest? = null
    ): Result<Unit> {
        val localVariableAuthNames = listOf<String>()

        val localVariableBody = refreshTokenRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/auth/revoke",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = false,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }
}

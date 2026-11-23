/**
 * Dependency Injection container and immutable API service registry for PulseQuery.
 */
package io.healthplatform.pulsequery.di

import androidx.compose.runtime.staticCompositionLocalOf
import io.healthplatform.pulsequery.api.apis.AdminApi
import io.healthplatform.pulsequery.api.apis.AdminUsersApi
import io.healthplatform.pulsequery.api.apis.AiApi
import io.healthplatform.pulsequery.api.apis.AlertRulesApi
import io.healthplatform.pulsequery.api.apis.AnalyticsApi
import io.healthplatform.pulsequery.api.apis.AuthApi
import io.healthplatform.pulsequery.api.apis.BenchmarksApi
import io.healthplatform.pulsequery.api.apis.ChatApi
import io.healthplatform.pulsequery.api.apis.DashboardsApi
import io.healthplatform.pulsequery.api.apis.ExecutionApi
import io.healthplatform.pulsequery.api.apis.OptimizationApi
import io.healthplatform.pulsequery.api.apis.SchemaApi
import io.healthplatform.pulsequery.api.apis.SystemApi
import io.healthplatform.pulsequery.api.apis.TemplatesApi
import io.healthplatform.pulsequery.api.models.RefreshTokenRequest
import io.healthplatform.pulsequery.api.models.UserResponse
import io.healthplatform.pulsequery.core.error.PulseQueryError
import io.healthplatform.pulsequery.core.result.flatMap
import io.healthplatform.pulsequery.core.result.runResultPulseAsync
import io.healthplatform.pulsequery.core.result.valueOrNull
import io.healthplatform.pulsequery.database.DatabaseDriverFactory
import io.healthplatform.pulsequery.database.KeyValueStorage
import io.healthplatform.pulsequery.database.PulseQueryDatabase
import io.healthplatform.pulsequery.database.WidgetCacheStorage
import io.healthplatform.pulsequery.database.createDatabaseResult
import io.healthplatform.pulsequery.getDefaultLocalHost
import io.healthplatform.pulsequery.ml.LiteRtModelManager
import io.healthplatform.pulsequery.network.ChatStreamingRepository
import io.healthplatform.pulsequery.network.DashboardWebSocketRepository
import io.healthplatform.pulsequery.network.NetworkHealthRepository
import io.healthplatform.pulsequery.network.QueryCartRepository
import io.healthplatform.pulsequery.network.createHttpClient
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Immutable snapshot of the active user authentication session and latest storage persistence outcome.
 *
 * @property accessToken Active short-lived JWT Bearer access token, or `null` when signed out.
 * @property refreshToken Active long-lived JWT refresh token, or `null` when signed out.
 * @property user Authenticated clinical user profile, or `null` when signed out.
 * @property lastStorageError Most recent persistence or decryption failure encountered during token synchronization, if any.
 */
data class AuthSessionState(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val user: UserResponse? = null,
    val lastStorageError: Throwable? = null
) {
    /** True when a non-blank [accessToken] is present. */
    val isAuthenticated: Boolean
        get() = !accessToken.isNullOrBlank()
}

/**
 * Immutable snapshot of the active endpoint and authentication configuration.
 *
 * @property baseUrl Canonical backend API base URL (e.g. `http://localhost:8000`).
 * @property accessToken Active JWT Bearer token attached to outgoing requests, if authenticated.
 */
data class PulseSessionConfig(
    val baseUrl: String,
    val accessToken: String? = null
)

/**
 * Provider contract exposing the active [PulseSessionConfig] without coupling consumers
 * directly to mutable singleton properties.
 */
fun interface SessionConfigProvider {
    /**
     * Returns the current [PulseSessionConfig] snapshot.
     *
     * @return Immutable [PulseSessionConfig] containing `baseUrl` and `accessToken`.
     */
    fun currentSessionConfig(): PulseSessionConfig
}

/**
 * Reactive session state manager encapsulating JWT token persistence and [AuthSessionState] updates
 * with explicit [Result] error propagation instead of silently dropping storage errors.
 */
class AuthSessionManager {
    /** Backing mutable state flow holding the current [AuthSessionState]. */
    private val _sessionState = MutableStateFlow(AuthSessionState())

    /** Reactive [StateFlow] of the current [AuthSessionState]. */
    val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

    /**
     * Updates the active access token and synchronizes with optional [storage], propagating any storage failure.
     *
     * @param token New JWT access token or `null` to clear.
     * @param storage Optional persistent [KeyValueStorage].
     * @return [Result] containing [Unit] on success or the underlying storage [Throwable] on failure.
     */
    fun updateAccessToken(token: String?, storage: KeyValueStorage?): Result<Unit> {
        val persistResult = when {
            storage == null -> Result.success(Unit)
            token != null -> storage.saveResult(AppContainer.KEY_AUTH_TOKEN, token)
            else -> storage.removeResult(AppContainer.KEY_AUTH_TOKEN)
        }
        _sessionState.update {
            it.copy(accessToken = token, lastStorageError = persistResult.exceptionOrNull())
        }
        return persistResult
    }

    /**
     * Updates the active refresh token and synchronizes with optional [storage], propagating any storage failure.
     *
     * @param token New JWT refresh token or `null` to clear.
     * @param storage Optional persistent [KeyValueStorage].
     * @return [Result] containing [Unit] on success or the underlying storage [Throwable] on failure.
     */
    fun updateRefreshToken(token: String?, storage: KeyValueStorage?): Result<Unit> {
        val persistResult = when {
            storage == null -> Result.success(Unit)
            token != null -> storage.saveResult(AppContainer.KEY_REFRESH_TOKEN, token)
            else -> storage.removeResult(AppContainer.KEY_REFRESH_TOKEN)
        }
        _sessionState.update {
            it.copy(refreshToken = token, lastStorageError = persistResult.exceptionOrNull())
        }
        return persistResult
    }

    /**
     * Updates the active authenticated [UserResponse].
     *
     * @param user Authenticated user profile or `null`.
     */
    fun updateUser(user: UserResponse?) {
        _sessionState.update { it.copy(user = user) }
    }

    /**
     * Restores persisted tokens from [storage] when no active token is in memory, propagating decryption failures.
     *
     * @param storage Persistent [KeyValueStorage] source.
     * @return [Result] containing [Unit] when token lookup succeeded, or the first encountered read error.
     */
    fun restoreFromStorage(storage: KeyValueStorage): Result<Unit> {
        if (_sessionState.value.accessToken != null) {
            return Result.success(Unit)
        }
        val accessRes = storage.getResult(AppContainer.KEY_AUTH_TOKEN)
        val refreshRes = storage.getResult(AppContainer.KEY_REFRESH_TOKEN)
        val err = accessRes.exceptionOrNull() ?: refreshRes.exceptionOrNull()
        _sessionState.update {
            it.copy(
                accessToken = accessRes.valueOrNull(),
                refreshToken = refreshRes.valueOrNull(),
                lastStorageError = err
            )
        }
        return if (err != null) Result.failure(err) else Result.success(Unit)
    }

    /**
     * Clears all in-memory and persisted session state, propagating any storage deletion failure.
     *
     * @param storage Optional persistent [KeyValueStorage] to clear.
     * @return [Result] containing [Unit] on clean wipe or the encountered storage error.
     */
    fun clear(storage: KeyValueStorage?): Result<Unit> {
        val clearResult = if (storage == null) {
            Result.success(Unit)
        } else {
            storage.removeResult(AppContainer.KEY_AUTH_TOKEN).flatMap {
                storage.removeResult(AppContainer.KEY_REFRESH_TOKEN)
            }
        }
        _sessionState.value = AuthSessionState(lastStorageError = clearResult.exceptionOrNull())
        return clearResult
    }
}

/**
 * Contract defining all backend API clients and network repositories provided by the DI container.
 */
interface AppDependencies {
    /** Active Ktor [HttpClient] instance. */
    val httpClient: HttpClient

    /** Client for authentication endpoints. */
    val authApi: AuthApi

    /** Client for dashboard layout and widget persistence endpoints. */
    val dashboardsApi: DashboardsApi

    /** Client for conversational AI chat and SQL generation endpoints. */
    val chatApi: ChatApi

    /** Client for analytical report queries. */
    val analyticsApi: AnalyticsApi

    /** Client for LLM + JAX + MPAX hospital operations optimization endpoints. */
    val optimizationApi: OptimizationApi

    /** Client for admin configuration endpoints. */
    val adminApi: AdminApi

    /** Client for admin user management endpoints (listing, roles, active status). */
    val adminUsersApi: AdminUsersApi

    /** Client for LLM model discovery and arena queries. */
    val aiApi: AiApi

    /** Client for analytical database catalog schemas. */
    val schemaApi: SchemaApi

    /** Client for widget template marketplace endpoints. */
    val templatesApi: TemplatesApi

    /** Client for widget analytical query execution endpoints. */
    val executionApi: ExecutionApi

    /** Client for system diagnostics and health endpoints. */
    val systemApi: SystemApi

    /** Client for SQL and hospital optimization benchmark query endpoints. */
    val benchmarksApi: BenchmarksApi

    /** Client for hospital capacity alerting thresholds and alert rules endpoints. */
    val alertRulesApi: AlertRulesApi

    /** On-Device ML (ODML) LiteRT model hot-loading manager. */
    val liteRtModelManager: LiteRtModelManager

    /** Repository managing live WebSocket collaboration and collaborator presence. */
    val dashboardWebSocketRepository: DashboardWebSocketRepository

    /** Repository managing live Server-Sent Events chat token streaming. */
    val chatStreamingRepository: ChatStreamingRepository

    /** Repository monitoring backend health and reachability. */
    val networkHealthRepository: NetworkHealthRepository

    /** Encrypted SQLDelight key-value store for persisted session tokens and exports. */
    var keyValueStorage: KeyValueStorage?

    /** Offline SQLite cache storage for widget query snapshots. */
    var widgetCacheStorage: WidgetCacheStorage?

    /** Repository managing staged SQL queries in the mobile query cart. */
    val queryCartRepository: QueryCartRepository

    /** Active JWT access token for authenticated requests, or null when logged out. */
    var currentToken: String?

    /** Active authenticated [UserResponse] profile, or null when logged out. */
    var currentUser: UserResponse?

    /** Active backend server base URL. */
    var currentBaseUrl: String
}

/**
 * Immutable registry encapsulating all generated OpenAPI clients and network repositories
 * bound to a specific [baseUrl] and lazy [httpClientProvider].
 *
 * @property baseUrl Target backend base URL for all API clients in this registry.
 * @property httpClientProvider Lazy factory supplying the configured Ktor [HttpClient].
 */
class ApiServiceRegistry(
    val baseUrl: String,
    private val httpClientProvider: () -> HttpClient
) {
    /** Active Ktor [HttpClient] instance resolved lazily on first network access. */
    val httpClient: HttpClient by lazy { httpClientProvider() }

    /**
     * Secondary constructor accepting an already-created [HttpClient] instance.
     *
     * @param baseUrl Target backend base URL.
     * @param httpClient Pre-built Ktor [HttpClient] instance.
     */
    constructor(baseUrl: String, httpClient: HttpClient) : this(
        baseUrl = baseUrl,
        httpClientProvider = { httpClient }
    )

    /** Client for authentication endpoints. */
    val authApi: AuthApi by lazy { AuthApi(baseUrl = baseUrl, httpClient = httpClient) }

    /** Client for dashboard layout and widget persistence endpoints. */
    val dashboardsApi: DashboardsApi by lazy { DashboardsApi(baseUrl = baseUrl, httpClient = httpClient) }

    /** Client for conversational AI chat and SQL generation endpoints. */
    val chatApi: ChatApi by lazy { ChatApi(baseUrl = baseUrl, httpClient = httpClient) }

    /** Client for analytical report queries. */
    val analyticsApi: AnalyticsApi by lazy { AnalyticsApi(baseUrl = baseUrl, httpClient = httpClient) }

    /** Client for LLM + JAX + MPAX hospital operations optimization endpoints. */
    val optimizationApi: OptimizationApi by lazy { OptimizationApi(baseUrl = baseUrl, httpClient = httpClient) }

    /** Client for admin configuration endpoints. */
    val adminApi: AdminApi by lazy { AdminApi(baseUrl = baseUrl, httpClient = httpClient) }

    /** Client for admin user management endpoints (listing, roles, active status). */
    val adminUsersApi: AdminUsersApi by lazy { AdminUsersApi(baseUrl = baseUrl, httpClient = httpClient) }

    /** Client for LLM model discovery and arena queries. */
    val aiApi: AiApi by lazy { AiApi(baseUrl = baseUrl, httpClient = httpClient) }

    /** Client for analytical database catalog schemas. */
    val schemaApi: SchemaApi by lazy { SchemaApi(baseUrl = baseUrl, httpClient = httpClient) }

    /** Client for widget template marketplace endpoints. */
    val templatesApi: TemplatesApi by lazy { TemplatesApi(baseUrl = baseUrl, httpClient = httpClient) }

    /** Client for widget analytical query execution endpoints. */
    val executionApi: ExecutionApi by lazy { ExecutionApi(baseUrl = baseUrl, httpClient = httpClient) }

    /** Client for system diagnostics and health endpoints. */
    val systemApi: SystemApi by lazy { SystemApi(baseUrl = baseUrl, httpClient = httpClient) }

    /** Client for SQL and hospital optimization benchmark query endpoints. */
    val benchmarksApi: BenchmarksApi by lazy { BenchmarksApi(baseUrl = baseUrl, httpClient = httpClient) }

    /** Client for hospital capacity alerting thresholds and alert rules endpoints. */
    val alertRulesApi: AlertRulesApi by lazy { AlertRulesApi(baseUrl = baseUrl, httpClient = httpClient) }

    /** On-Device ML (ODML) LiteRT model hot-loading manager. */
    val liteRtModelManager: LiteRtModelManager by lazy { LiteRtModelManager() }

    /** Repository managing live WebSocket collaboration and collaborator presence. */
    val dashboardWebSocketRepository: DashboardWebSocketRepository by lazy {
        DashboardWebSocketRepository(httpClient = httpClient, baseUrlProvider = { baseUrl })
    }

    /** Repository managing live Server-Sent Events chat token streaming. */
    val chatStreamingRepository: ChatStreamingRepository by lazy {
        ChatStreamingRepository(
            httpClient = httpClient,
            baseUrlProvider = { baseUrl },
            defaultTokenProvider = { AppContainer.currentToken }
        )
    }

    /** Repository monitoring backend health and reachability. */
    val networkHealthRepository: NetworkHealthRepository by lazy {
        NetworkHealthRepository(systemApi = systemApi)
    }
}

/**
 * Lightweight Dependency Injection container for PulseQuery.
 * Holds an immutable [ApiServiceRegistry] in a [StateFlow] and manages session persistence.
 */
object AppContainer : AppDependencies, SessionConfigProvider {

    /**
     * Returns the current immutable [PulseSessionConfig] snapshot (`currentBaseUrl` and `currentToken`).
     *
     * @return Current [PulseSessionConfig].
     */
    override fun currentSessionConfig(): PulseSessionConfig =
        PulseSessionConfig(baseUrl = currentBaseUrl, accessToken = currentToken)

    /** Storage key for the active JWT access token. */
    const val KEY_AUTH_TOKEN: String = "pulse_auth_token"

    /** Storage key for the active JWT refresh token. */
    const val KEY_REFRESH_TOKEN: String = "pulse_refresh_token"

    /** Reactive session manager holding [AuthSessionState]. */
    val sessionManager: AuthSessionManager = AuthSessionManager()

    /** Reactive [StateFlow] of the current [AuthSessionState]. */
    val sessionState: StateFlow<AuthSessionState>
        get() = sessionManager.sessionState

    /** Backing encrypted SQLDelight key-value store for persisted session tokens. */
    private var _keyValueStorage: KeyValueStorage? = null

    /** Encrypted SQLDelight key-value storage for persisted session tokens and exports. */
    override var keyValueStorage: KeyValueStorage?
        get() = _keyValueStorage
        set(value) {
            _keyValueStorage = value
            if (value != null) {
                sessionManager.restoreFromStorage(value).let {}
            }
        }

    /** Cache storage for offline widget query snapshots. */
    override var widgetCacheStorage: WidgetCacheStorage? = null

    /**
     * Initializes the database, key-value storage, and widget cache storage
     * using the supplied platform-specific driver factory.
     *
     * @param driverFactory Factory providing the platform SQLite driver.
     * @return [Result] containing the initialized [PulseQueryDatabase] or a [PulseQueryError].
     */
    fun initDatabase(driverFactory: DatabaseDriverFactory): Result<PulseQueryDatabase> {
        val result = createDatabaseResult(driverFactory)
        result.valueOrNull()?.let { database ->
            keyValueStorage = KeyValueStorage(database)
            widgetCacheStorage = WidgetCacheStorage(database)
        }
        return result
    }

    /** Repository for staging ad-hoc clinical queries in mobile query cart. */
    override val queryCartRepository: QueryCartRepository = QueryCartRepository()

    /**
     * Stores the current auth token across the session, persisting to [KeyValueStorage] if present.
     */
    override var currentToken: String?
        get() = sessionManager.sessionState.value.accessToken
        set(value) {
            sessionManager.updateAccessToken(value, _keyValueStorage).let {}
        }

    /**
     * Stores the current refresh token across the session, persisting to [KeyValueStorage] if present.
     */
    var refreshToken: String?
        get() = sessionManager.sessionState.value.refreshToken
        set(value) {
            sessionManager.updateRefreshToken(value, _keyValueStorage).let {}
        }

    /**
     * Stores the current authenticated user profile.
     */
    override var currentUser: UserResponse?
        get() = sessionManager.sessionState.value.user
        set(value) {
            sessionManager.updateUser(value)
        }

    /**
     * Clears authentication state and persistent tokens, returning the storage cleanup [Result].
     *
     * @return [Result] containing [Unit] when storage wipe succeeds or the encountered error.
     */
    fun logoutResult(): Result<Unit> = sessionManager.clear(_keyValueStorage)

    /**
     * Clears authentication state (logout) and clears persistent tokens.
     */
    fun logout() {
        logoutResult().let {}
    }

    /**
     * Refreshes the active authentication session using the current [refreshToken].
     * Updates [currentToken] and [refreshToken] on success, or logs out on failure.
     *
     * @return [Result] containing true if refresh succeeded, or [PulseQueryError] on failure.
     */
    suspend fun refreshSession(): Result<Boolean> {
        val ref = refreshToken ?: return Result.failure(
            PulseQueryError.Auth.Unauthenticated("No refresh token present")
        )
        return runResultPulseAsync {
            authApi.refreshAccessTokenApiV1AuthRefreshPost(
                refreshTokenRequest = RefreshTokenRequest(refreshToken = ref)
            ).map { body ->
                currentToken = body.accessToken
                body.refreshToken?.let { refreshToken = it }
                true
            }
        }.onFailure {
            logout()
        }
    }

    /**
     * Constructs the default [ApiServiceRegistry] bound to [baseUrl] and the active session token provider.
     *
     * @param baseUrl Base URL of the Pulse Query backend API.
     * @return Newly constructed [ApiServiceRegistry] instance.
     */
    private fun buildDefaultRegistry(baseUrl: String): ApiServiceRegistry {
        return ApiServiceRegistry(
            baseUrl = baseUrl,
            httpClientProvider = {
                createHttpClient(
                    baseUrl = baseUrl,
                    tokenProvider = { currentToken }
                )
            }
        )
    }

    /** Backing mutable state flow broadcasting updates for registry flow. */
    private val _registryFlow = MutableStateFlow(buildDefaultRegistry(getDefaultLocalHost()))

    /** Reactive [StateFlow] of the current immutable [ApiServiceRegistry]. */
    val registryFlow: StateFlow<ApiServiceRegistry> = _registryFlow.asStateFlow()

    /**
     * The base URL to use for API requests. Updating this atomically replaces [registryFlow]
     * with a fresh [ApiServiceRegistry] instance.
     */
    override var currentBaseUrl: String
        get() = _registryFlow.value.baseUrl
        set(value) {
            _registryFlow.value = buildDefaultRegistry(value)
        }

    /**
     * Resets all cached HTTP clients, tokens, storage, and API services for test isolation.
     */
    fun resetForTest() {
        _registryFlow.value.dashboardWebSocketRepository.disconnect()
        sessionManager.clear(null).let {}
        _keyValueStorage = null
        widgetCacheStorage = null
        queryCartRepository.clearCart()
        _registryFlow.value = buildDefaultRegistry(currentBaseUrl)
    }

    /**
     * Overrides the active HTTP client for mock test execution by publishing a new [ApiServiceRegistry].
     *
     * @param client Mocked [HttpClient] instance.
     */
    fun setHttpClientForTest(client: HttpClient) {
        _registryFlow.value = ApiServiceRegistry(baseUrl = currentBaseUrl, httpClient = client)
    }

    /** Active Ktor [HttpClient] from the current [ApiServiceRegistry]. */
    override val httpClient: HttpClient
        get() = _registryFlow.value.httpClient

    /** Client for authentication endpoints. */
    override val authApi: AuthApi
        get() = _registryFlow.value.authApi

    /** Client for dashboard layout and widget persistence endpoints. */
    override val dashboardsApi: DashboardsApi
        get() = _registryFlow.value.dashboardsApi

    /** Client for conversational AI chat and SQL generation endpoints. */
    override val chatApi: ChatApi
        get() = _registryFlow.value.chatApi

    /** Client for analytical report queries. */
    override val analyticsApi: AnalyticsApi
        get() = _registryFlow.value.analyticsApi

    /** Client for LLM + JAX + MPAX hospital operations optimization endpoints. */
    override val optimizationApi: OptimizationApi
        get() = _registryFlow.value.optimizationApi

    /** Client for admin configuration endpoints. */
    override val adminApi: AdminApi
        get() = _registryFlow.value.adminApi

    /** Client for admin user management endpoints (listing, roles, active status). */
    override val adminUsersApi: AdminUsersApi
        get() = _registryFlow.value.adminUsersApi

    /** Repository managing live WebSocket collaboration and collaborator presence. */
    override val dashboardWebSocketRepository: DashboardWebSocketRepository
        get() = _registryFlow.value.dashboardWebSocketRepository

    /** Repository managing live Server-Sent Events chat token streaming. */
    override val chatStreamingRepository: ChatStreamingRepository
        get() = _registryFlow.value.chatStreamingRepository

    /** Client for LLM model discovery and arena queries. */
    override val aiApi: AiApi
        get() = _registryFlow.value.aiApi

    /** Client for analytical database catalog schemas. */
    override val schemaApi: SchemaApi
        get() = _registryFlow.value.schemaApi

    /** Client for widget template marketplace endpoints. */
    override val templatesApi: TemplatesApi
        get() = _registryFlow.value.templatesApi

    /** Client for widget analytical query execution endpoints. */
    override val executionApi: ExecutionApi
        get() = _registryFlow.value.executionApi

    /** Client for system diagnostics and health endpoints. */
    override val systemApi: SystemApi
        get() = _registryFlow.value.systemApi

    /** Client for SQL and hospital optimization benchmark query endpoints. */
    override val benchmarksApi: BenchmarksApi
        get() = _registryFlow.value.benchmarksApi

    /** Client for hospital capacity alerting thresholds and alert rules endpoints. */
    override val alertRulesApi: AlertRulesApi
        get() = _registryFlow.value.alertRulesApi

    /** On-Device ML (ODML) LiteRT model hot-loading manager. */
    override val liteRtModelManager: LiteRtModelManager
        get() = _registryFlow.value.liteRtModelManager

    /** Repository monitoring backend health and reachability. */
    override val networkHealthRepository: NetworkHealthRepository
        get() = _registryFlow.value.networkHealthRepository
}

/**
 * Compose [androidx.compose.runtime.CompositionLocal] supplying the active [AppDependencies] graph
 * to screen composables and ViewModels without hardcoding singleton lookups.
 */
val LocalAppDependencies = staticCompositionLocalOf<AppDependencies> { AppContainer }

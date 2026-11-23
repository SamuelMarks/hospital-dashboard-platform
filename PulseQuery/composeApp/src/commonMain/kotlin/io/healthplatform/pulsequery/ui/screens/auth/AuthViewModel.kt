/**
 * Authentication ViewModel module orchestrating user login, account registration,
 * password validation, and server URL configuration.
 */
package io.healthplatform.pulsequery.ui.screens.auth

import io.healthplatform.pulsequery.api.apis.AuthApi
import io.healthplatform.pulsequery.api.models.UserCreate
import io.healthplatform.pulsequery.api.models.UserResponse
import io.healthplatform.pulsequery.core.error.PulseQueryError
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.result.messageOrDefault
import io.healthplatform.pulsequery.core.result.runResultPulseAsync
import io.healthplatform.pulsequery.di.AppDependencies
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Abstraction for mutating active authentication session state (`baseUrl`, `token`, `user`),
 * decoupling [AuthViewModel] from direct global singleton mutations.
 *
 * @property onUpdateBaseUrl Callback updating the backend server base URL.
 * @property onUpdateToken Callback updating the active JWT bearer token.
 * @property onUpdateUser Callback updating the authenticated [UserResponse].
 */
data class AuthSessionMutator(
    val onUpdateBaseUrl: (String) -> Unit = {},
    val onUpdateToken: (String?) -> Unit = {},
    val onUpdateUser: (UserResponse?) -> Unit = {}
) {
    /** Companion factory functions for [AuthSessionMutator]. */
    companion object {
        /**
         * Builds an [AuthSessionMutator] delegating session updates to constructor-injected [dependencies].
         *
         * @param dependencies Active [AppDependencies] container.
         * @return Bound [AuthSessionMutator] instance.
         */
        fun fromDependencies(dependencies: AppDependencies): AuthSessionMutator = AuthSessionMutator(
            onUpdateBaseUrl = { dependencies.currentBaseUrl = it },
            onUpdateToken = { dependencies.currentToken = it },
            onUpdateUser = { dependencies.currentUser = it }
        )
    }
}

/**
 * Immutable UI state for [io.healthplatform.pulsequery.ui.screens.LoginScreen]
 * and [io.healthplatform.pulsequery.ui.screens.RegisterScreen].
 *
 * @property email Entered user email address.
 * @property password Entered user password.
 * @property confirmPassword Repeated confirmation password used during registration.
 * @property isLoading Whether an authentication or registration request is currently in flight.
 * @property errorMessage Validation or backend error message, if any.
 * @property successMessage Confirmation message upon successful account registration.
 * @property passwordVisible Whether password characters are currently visible in plain text.
 * @property isRegisterMode Whether the login form is toggled into inline registration mode.
 * @property showSettingsDialog Whether the server URL configuration dialog is currently open.
 */
data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val passwordVisible: Boolean = false,
    val isRegisterMode: Boolean = false,
    val showSettingsDialog: Boolean = false
)

/**
 * ViewModel managing state and backend calls for authentication and registration screens.
 *
 * @property scope Coroutine scope used for asynchronous API requests.
 * @property authApiProvider Dynamic provider resolving the active [AuthApi] client (reflecting runtime server URL updates).
 * @property sessionMutator Session state mutator updating base URL, bearer token, and authenticated user profile.
 */
class AuthViewModel(
    private val scope: CoroutineScope,
    private val authApiProvider: () -> AuthApi,
    private val sessionMutator: AuthSessionMutator = AuthSessionMutator()
) {
    /**
     * Secondary constructor binding [AuthViewModel] to constructor-injected [AppDependencies].
     *
     * @param scope Coroutine scope used for asynchronous API requests.
     * @param dependencies Active [AppDependencies] container provided via composition or DI.
     */
    constructor(
        scope: CoroutineScope,
        dependencies: AppDependencies
    ) : this(
        scope = scope,
        authApiProvider = { dependencies.authApi },
        sessionMutator = AuthSessionMutator.fromDependencies(dependencies)
    )

    /**
     * Secondary constructor binding [AuthViewModel] to an explicit [AuthApi] client.
     *
     * @param scope Coroutine scope used for asynchronous API requests.
     * @param authApi Explicit [AuthApi] client instance.
     * @param sessionMutator Optional [AuthSessionMutator] override.
     */
    constructor(
        scope: CoroutineScope,
        authApi: AuthApi,
        sessionMutator: AuthSessionMutator = AuthSessionMutator()
    ) : this(
        scope = scope,
        authApiProvider = { authApi },
        sessionMutator = sessionMutator
    )

    /** Backing mutable state flow holding the active [AuthUiState]. */
    private val _state = MutableStateFlow(AuthUiState())

    /** Reactive [StateFlow] of the current [AuthUiState]. */
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    /**
     * Updates the email input field and clears any active error message.
     *
     * @param email New email string.
     */
    fun updateEmail(email: String) {
        _state.update { it.copy(email = email, errorMessage = null) }
    }

    /**
     * Updates the password input field and clears any active error message.
     *
     * @param password New password string.
     */
    fun updatePassword(password: String) {
        _state.update { it.copy(password = password, errorMessage = null) }
    }

    /**
     * Updates the confirmation password input field and clears any active error message.
     *
     * @param confirmPassword New confirmation password string.
     */
    fun updateConfirmPassword(confirmPassword: String) {
        _state.update { it.copy(confirmPassword = confirmPassword, errorMessage = null) }
    }

    /**
     * Toggles plain-text visibility for password fields.
     */
    fun togglePasswordVisibility() {
        _state.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    /**
     * Toggles between login and inline registration modes on the login screen.
     */
    fun toggleRegisterMode() {
        _state.update { it.copy(isRegisterMode = !it.isRegisterMode, errorMessage = null) }
    }

    /**
     * Shows or hides the server URL settings dialog.
     *
     * @param show True to display the dialog, false to dismiss it.
     */
    fun setShowSettingsDialog(show: Boolean) {
        _state.update { it.copy(showSettingsDialog = show) }
    }

    /**
     * Updates the backend server base URL via [sessionMutator] and closes the settings dialog.
     *
     * @param newUrl Updated server base URL string.
     */
    fun saveBaseUrl(newUrl: String) {
        sessionMutator.onUpdateBaseUrl(newUrl)
        _state.update { it.copy(showSettingsDialog = false) }
    }

    /**
     * Authenticates the user (and optionally registers them first when in inline register mode),
     * stores the access token, and fetches the authenticated user's profile.
     *
     * @param errEmptyFields Localized error message when email or password is blank.
     * @param errFetchProfile Localized error message when fetching user profile fails.
     * @param errAuthFailed Localized fallback error message when authentication fails.
     * @param onLoginSuccess Callback invoked upon successful login and profile retrieval.
     */
    fun login(
        errEmptyFields: String,
        errFetchProfile: String,
        errAuthFailed: String,
        onLoginSuccess: () -> Unit
    ) {
        val current = _state.value
        if (current.email.isBlank() || current.password.isBlank()) {
            _state.update { it.copy(errorMessage = errEmptyFields) }
            return
        }

        _state.update { it.copy(isLoading = true, errorMessage = null) }

        scope.launch {
            runResultPulseAsync {
                executeLoginFlow(current, errFetchProfile, onLoginSuccess)
            }.onFailure { e ->
                val formattedError = formatLoginError(e, current.isRegisterMode, errAuthFailed)
                _state.update { it.copy(isLoading = false, errorMessage = formattedError) }
            }
        }
    }

    /**
     * Executes the network calls for login (and optional inline registration) and profile lookup.
     *
     * @param current Snapshot of the active [AuthUiState].
     * @param errFetchProfile Fallback error message when `/me` profile retrieval fails.
     * @param onLoginSuccess Callback invoked upon successful login and profile retrieval.
     * @return [Result] wrapping `Unit` on success or a [PulseQueryError] on failure.
     */
    private suspend fun executeLoginFlow(
        current: AuthUiState,
        errFetchProfile: String,
        onLoginSuccess: () -> Unit
    ): Result<Unit> {
        val activeAuthApi = authApiProvider()
        if (current.isRegisterMode) {
            val userCreate = UserCreate(email = current.email, password = current.password)
            activeAuthApi.registerUserApiV1AuthRegisterPost(userCreate)
                .onFailure { return Result.failure(it) }
        }

        val tokenResponse = activeAuthApi.loginAccessTokenApiV1AuthLoginPost(
            grantType = "password",
            username = current.email,
            password = current.password,
            scope = "",
            clientId = null,
            clientSecret = null
        )
        return tokenResponse.map { tokenBody ->
            sessionMutator.onUpdateToken(tokenBody.accessToken)
            val meResponse = activeAuthApi.readUsersMeApiV1AuthMeGet()
            meResponse.fold(
                onSuccess = { user ->
                    sessionMutator.onUpdateUser(user)
                    _state.update { it.copy(isLoading = false, errorMessage = null) }
                    onLoginSuccess()
                },
                onFailure = {
                    _state.update { it.copy(isLoading = false, errorMessage = errFetchProfile) }
                }
            )
        }
    }

    /**
     * Maps a thrown authentication or registration error to a user-friendly message.
     *
     * @param error Caught [Throwable] or [PulseQueryError].
     * @param isRegisterMode Whether the failure occurred during inline registration.
     * @param errAuthFailed Fallback authentication failure message.
     * @return User-friendly error message string.
     */
    private fun formatLoginError(
        error: Throwable,
        isRegisterMode: Boolean,
        errAuthFailed: String
    ): String {
        val msg = PulseQueryError.fromThrowable(error).messageOrDefault("")
        if (isRegisterMode) {
            val detail = if (msg.contains("already registered", ignoreCase = true)) {
                UiErrorKey.AUTH_EMAIL_ALREADY_REGISTERED.fallbackMessage
            } else {
                msg.ifBlank { errAuthFailed }
            }
            return "${UiErrorKey.REGISTRATION_FAILED.fallbackMessage}: $detail"
        }
        return when {
            msg.contains("401", ignoreCase = true) || msg.contains("Unauthorized", ignoreCase = true) ->
                UiErrorKey.AUTH_INVALID_CREDENTIALS.fallbackMessage
            msg.contains("timeout", ignoreCase = true) ->
                UiErrorKey.AUTH_NETWORK_TIMEOUT.fallbackMessage
            else -> errAuthFailed
        }
    }

    /**
     * Validates registration inputs and creates a new user account via [AuthApi].
     *
     * @param onRegisterSuccess Callback invoked when registration succeeds.
     */
    fun register(onRegisterSuccess: () -> Unit) {
        val current = _state.value
        val validated = validateRegistrationInput(current).getOrElse { err ->
            _state.update { it.copy(errorMessage = err.message) }
            return
        }

        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            executeRegistrationFlow(validated, onRegisterSuccess)
        }
    }

    /**
     * Validates registration fields and returns a [Result] wrapping a validated [UserCreate] payload
     * or a typed [PulseQueryError.Validation] failure.
     *
     * @param current Current [AuthUiState] to validate.
     * @return [Result] containing [UserCreate] when valid, or [PulseQueryError.Validation] when invalid.
     */
    internal fun validateRegistrationInput(current: AuthUiState): Result<UserCreate> {
        val email = current.email.trim()
        val password = current.password
        val confirm = current.confirmPassword
        return when {
            email.isBlank() || password.isBlank() || confirm.isBlank() ->
                Result.failure(
                    PulseQueryError.Validation.RequiredField(
                        field = "registration",
                        message = UiErrorKey.AUTH_ALL_FIELDS_REQUIRED.fallbackMessage
                    )
                )
            password != confirm ->
                Result.failure(
                    PulseQueryError.Validation.InvalidValue(
                        field = "confirmPassword",
                        message = UiErrorKey.AUTH_PASSWORDS_DO_NOT_MATCH.fallbackMessage
                    )
                )
            password.length < 6 ->
                Result.failure(
                    PulseQueryError.Validation.InvalidValue(
                        field = "password",
                        message = UiErrorKey.AUTH_PASSWORD_TOO_SHORT.fallbackMessage
                    )
                )
            else -> Result.success(UserCreate(email = email, password = password))
        }
    }

    /**
     * Executes the user registration API request and updates [state] accordingly.
     *
     * @param req Validated [UserCreate] payload.
     * @param onRegisterSuccess Callback invoked when registration succeeds.
     */
    private suspend fun executeRegistrationFlow(
        req: UserCreate,
        onRegisterSuccess: () -> Unit
    ) {
        runResultPulseAsync {
            authApiProvider().registerUserApiV1AuthRegisterPost(req)
        }.fold(
            onSuccess = {
                _state.update {
                    it.copy(
                        isLoading = false,
                        successMessage = UiErrorKey.AUTH_REGISTER_SUCCESS.fallbackMessage
                    )
                }
                onRegisterSuccess()
            },
            onFailure = { err ->
                _state.update { it.copy(isLoading = false, errorMessage = formatRegistrationError(err)) }
            }
        )
    }

    /**
     * Formats a thrown registration error into a user-facing error message.
     *
     * @param error Caught [Throwable] or [PulseQueryError].
     * @return Formatted registration error string.
     */
    private fun formatRegistrationError(error: Throwable): String {
        val pulseError = PulseQueryError.fromThrowable(error)
        if (pulseError is PulseQueryError.Http && pulseError.statusCode != 400) {
            return "${UiErrorKey.REGISTRATION_FAILED.fallbackMessage} (Error ${pulseError.statusCode})."
        }
        val msg = pulseError.messageOrDefault(UiErrorKey.REGISTRATION_FAILED.fallbackMessage)
        return if (isDuplicateRegistrationError(pulseError, msg)) {
            UiErrorKey.AUTH_EMAIL_EXISTS.fallbackMessage
        } else {
            msg
        }
    }

    /**
     * Checks whether [pulseError] or its [msg] indicates an existing registered account.
     *
     * @param pulseError Normalized [PulseQueryError] instance.
     * @param msg Fallback message string.
     * @return True if the failure represents a duplicate registration conflict.
     */
    private fun isDuplicateRegistrationError(pulseError: PulseQueryError, msg: String): Boolean {
        return pulseError is PulseQueryError.Http.BadRequest ||
            msg.contains("400") ||
            msg.contains("already registered", ignoreCase = true)
    }
}

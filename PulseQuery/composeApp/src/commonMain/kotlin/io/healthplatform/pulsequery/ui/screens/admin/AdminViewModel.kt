/**
 * Admin ViewModel module orchestrating platform configuration settings
 * including LLM provider API keys and visible model identifiers.
 */
package io.healthplatform.pulsequery.ui.screens.admin

import io.healthplatform.pulsequery.api.apis.AdminApi
import io.healthplatform.pulsequery.api.models.AdminSettingsUpdateRequest
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.error.UiMessage
import io.healthplatform.pulsequery.core.error.toUiMessage
import io.healthplatform.pulsequery.core.result.runResultPulseAsync
import io.healthplatform.pulsequery.di.AppDependencies
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Immutable UI state for [io.healthplatform.pulsequery.ui.screens.AdminScreen].
 *
 * @property apiKeys Map of configured LLM provider names to their masked or raw API keys.
 * @property visibleModels List of model identifiers visible to clinical users.
 * @property isLoading Whether an administrative load or save request is currently in flight.
 * @property errorMessage User-visible localized [UiMessage] if an operation fails.
 */
data class AdminUiState(
    val apiKeys: Map<String, String> = emptyMap(),
    val visibleModels: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: UiMessage? = null
)

/**
 * ViewModel managing platform configuration state and backend persistence for [io.healthplatform.pulsequery.ui.screens.AdminScreen].
 *
 * @property scope Coroutine scope used for asynchronous API requests.
 * @property adminApi Constructor-injected [AdminApi] client for reading and writing platform admin settings.
 */
class AdminViewModel(
    private val scope: CoroutineScope,
    private val adminApi: AdminApi
) {
    /**
     * Secondary constructor resolving [AdminApi] from constructor-injected [AppDependencies].
     *
     * @param scope Coroutine scope used for asynchronous API requests.
     * @param dependencies Active [AppDependencies] container provided via composition or DI.
     */
    constructor(
        scope: CoroutineScope,
        dependencies: AppDependencies
    ) : this(
        scope = scope,
        adminApi = dependencies.adminApi
    )

    /** Backing mutable state flow holding the current [AdminUiState]. */
    private val _state = MutableStateFlow(AdminUiState())

    /** Reactive [StateFlow] of the current [AdminUiState]. */
    val state: StateFlow<AdminUiState> = _state.asStateFlow()

    /** Backing shared flow emitting transient administrative snackbar notifications. */
    private val _notifications = MutableSharedFlow<UiMessage>(extraBufferCapacity = 8)

    /** Stream of user-facing localized snackbar notification messages. */
    val notifications: SharedFlow<UiMessage> = _notifications.asSharedFlow()

    /**
     * Loads the current administrative settings from the backend on [scope].
     */
    fun loadSettings() {
        scope.launch {
            performLoadSettings()
        }
    }

    /**
     * Executes the suspending retrieval of the current administrative settings from the backend.
     */
    suspend fun performLoadSettings() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        runResultPulseAsync {
            adminApi.readAdminSettingsApiV1AdminSettingsGet()
        }.fold(
            onSuccess = { settings ->
                _state.update {
                    it.copy(
                        apiKeys = settings.apiKeys.orEmpty().toMap(),
                        visibleModels = settings.visibleModels.orEmpty().toList(),
                        isLoading = false,
                        errorMessage = null
                    )
                }
            },
            onFailure = { e ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.toUiMessage(UiErrorKey.ADMIN_LOAD_SETTINGS_PREFIX)
                    )
                }
            }
        )
    }

    /**
     * Adds or updates an API key entry for a given [provider].
     *
     * @param provider LLM provider identifier.
     * @param key Secret API key string.
     */
    fun putApiKey(provider: String, key: String) {
        if (provider.isBlank() || key.isBlank()) return
        _state.update { current ->
            val updated = current.apiKeys.toMutableMap()
            updated[provider] = key
            current.copy(apiKeys = updated.toMap())
        }
    }

    /**
     * Removes an API key entry for a given [provider].
     *
     * @param provider LLM provider identifier to remove.
     */
    fun removeApiKey(provider: String) {
        _state.update { current ->
            val updated = current.apiKeys.toMutableMap()
            updated.remove(provider)
            current.copy(apiKeys = updated.toMap())
        }
    }

    /**
     * Adds a model identifier to the visible models list if not already present.
     *
     * @param modelName Model identifier string.
     */
    fun addVisibleModel(modelName: String) {
        if (modelName.isBlank()) return
        _state.update { current ->
            if (current.visibleModels.contains(modelName)) {
                current
            } else {
                current.copy(visibleModels = current.visibleModels + modelName)
            }
        }
    }

    /**
     * Removes a model identifier from the visible models list.
     *
     * @param modelName Model identifier string to remove.
     */
    fun removeVisibleModel(modelName: String) {
        _state.update { current ->
            current.copy(visibleModels = current.visibleModels.filterNot { it == modelName })
        }
    }

    /**
     * Persists the current API keys and visible models to the backend.
     */
    fun saveSettings() {
        val snapshot = _state.value
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            runResultPulseAsync {
                val updateReq = AdminSettingsUpdateRequest(
                    apiKeys = snapshot.apiKeys,
                    visibleModels = snapshot.visibleModels
                )
                adminApi.writeAdminSettingsApiV1AdminSettingsPut(updateReq)
            }.fold(
                onSuccess = {
                    _state.update { it.copy(isLoading = false, errorMessage = null) }
                    _notifications.tryEmit(UiMessage.Resource(UiErrorKey.ADMIN_SAVE_SETTINGS_SUCCESS))
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.toUiMessage(UiErrorKey.ADMIN_SAVE_SETTINGS_PREFIX)
                        )
                    }
                }
            )
        }
    }
}

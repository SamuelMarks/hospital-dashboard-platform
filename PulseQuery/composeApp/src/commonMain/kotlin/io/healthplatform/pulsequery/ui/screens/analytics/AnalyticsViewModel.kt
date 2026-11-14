/**
 * Analytics ViewModel module orchestrating high-level LLM output analytics retrieval.
 */
package io.healthplatform.pulsequery.ui.screens.analytics

import io.healthplatform.pulsequery.api.apis.AnalyticsApi
import io.healthplatform.pulsequery.api.models.LlmOutputAnalyticsRow
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.error.UiMessage
import io.healthplatform.pulsequery.core.error.toUiMessage
import io.healthplatform.pulsequery.core.result.runResultPulseAsync
import io.healthplatform.pulsequery.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Immutable UI state for [io.healthplatform.pulsequery.ui.screens.AnalyticsScreen].
 *
 * @property records List of [LlmOutputAnalyticsRow] records fetched from the backend.
 * @property isLoading Whether the analytics list is currently loading.
 * @property errorMessage User-visible localized [UiMessage] if the request fails.
 */
data class AnalyticsUiState(
    val records: List<LlmOutputAnalyticsRow> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: UiMessage? = null
)

/**
 * ViewModel managing state and backend calls for the LLM Analytics screen.
 *
 * @property scope Coroutine scope used for asynchronous API requests.
 * @property analyticsApi Optional explicit [AnalyticsApi] client for analytical telemetry endpoints.
 */
class AnalyticsViewModel(
    private val scope: CoroutineScope,
    private val analyticsApi: AnalyticsApi? = null
) {
    /** Current analytics api property. */
    private val currentAnalyticsApi: AnalyticsApi
        get() = analyticsApi ?: AppContainer.analyticsApi

    /** State property. */
    private val _state = MutableStateFlow(AnalyticsUiState())

    /** Reactive [StateFlow] of the current [AnalyticsUiState]. */
    val state: StateFlow<AnalyticsUiState> = _state.asStateFlow()

    /**
     * Fetches the latest LLM output analytics records from the backend on [scope].
     *
     * @param fallbackKey Fallback [UiErrorKey] used when no specific domain error mapping applies.
     */
    fun loadAnalytics(fallbackKey: UiErrorKey = UiErrorKey.LOAD_ANALYTICS) {
        scope.launch {
            performLoadAnalytics(fallbackKey)
        }
    }

    /**
     * Executes the suspending retrieval of LLM output analytics records from the backend.
     *
     * @param fallbackKey Fallback [UiErrorKey] used when no specific domain error mapping applies.
     */
    suspend fun performLoadAnalytics(fallbackKey: UiErrorKey = UiErrorKey.LOAD_ANALYTICS) {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        runResultPulseAsync {
            currentAnalyticsApi.listLlmOutputsApiV1AnalyticsLlmGet(limit = 100)
        }.fold(
            onSuccess = { rows ->
                _state.update { it.copy(records = rows, isLoading = false, errorMessage = null) }
            },
            onFailure = { e ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.toUiMessage(fallbackKey)
                    )
                }
            }
        )
    }
}

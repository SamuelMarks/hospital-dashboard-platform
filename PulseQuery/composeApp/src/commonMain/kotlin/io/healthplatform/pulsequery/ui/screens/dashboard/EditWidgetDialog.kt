/**
 * Edit Widget Dialog module providing state management and in-place editing of dashboard widget configurations.
 */
package io.healthplatform.pulsequery.ui.screens.dashboard

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.apis.AiApi
import io.healthplatform.pulsequery.api.apis.DashboardsApi
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.model.ProcessorId
import io.healthplatform.pulsequery.core.model.extractWidgetSqlConfig
import io.healthplatform.pulsequery.core.result.messageOrDefault
import io.healthplatform.pulsequery.core.result.runResultPulseAsync
import io.healthplatform.pulsequery.di.LocalAppDependencies
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.cancel
import pulsequery.composeapp.generated.resources.edit_widget_title_blank_error
import pulsequery.composeapp.generated.resources.edit_widget_title_format
import pulsequery.composeapp.generated.resources.save_changes

/**
 * ViewModel managing form state, processor discovery, validation, and widget updates for [EditWidgetDialog].
 *
 * @property widget Target [WidgetResponse] being edited.
 * @property scope Coroutine scope used for asynchronous API operations.
 * @property dashboardsApi Constructor-injected [DashboardsApi] client.
 * @property aiApi Constructor-injected [AiApi] client.
 */
class EditWidgetViewModel(
    private val widget: WidgetResponse,
    private val scope: CoroutineScope,
    private val dashboardsApi: DashboardsApi,
    private val aiApi: AiApi
) {
    /** Extracted initial SQL configuration from [widget]. */
    private val sqlConfig = extractWidgetSqlConfig(widget.config)

    /** Backing mutable state flow for [state]. */
    private val _state = MutableStateFlow(
        EditWidgetUiState(
            title = widget.title,
            subtitle = extractWidgetSubtitle(widget).orEmpty(),
            selectedViz = widget.visualization.lowercase(),
            allowNaturalText = sqlConfig.allowNaturalText,
            selectedProcessor = sqlConfig.processor,
            naturalTextPrompt = sqlConfig.naturalTextPrompt,
            queryOrContent = extractInitialWidgetContent(widget)
        )
    )

    /** Reactive [StateFlow] of the current [EditWidgetUiState]. */
    val state: StateFlow<EditWidgetUiState> = _state.asStateFlow()

    /**
     * Loads available AI and SQL processors from [AiApi].
     */
    suspend fun loadAvailableProcessors() {
        runResultPulseAsync {
            aiApi.listAvailableModelsApiV1AiModelsGet(includeSql = true, discoverOllama = true)
        }.onSuccess { models ->
            _state.update { it.copy(availableProcessors = resolveAvailableProcessors(models)) }
        }
    }

    /**
     * Updates the editable widget title.
     *
     * @param newTitle Updated title string.
     */
    fun updateTitle(newTitle: String) {
        _state.update { it.copy(title = newTitle) }
    }

    /**
     * Updates the editable widget subtitle.
     *
     * @param newSubtitle Updated subtitle string.
     */
    fun updateSubtitle(newSubtitle: String) {
        _state.update { it.copy(subtitle = newSubtitle) }
    }

    /**
     * Selects a visualization type and collapses the visualization dropdown.
     *
     * @param viz Visualization type string.
     */
    fun selectVisualization(viz: String) {
        _state.update { it.copy(selectedViz = viz, showVizDropdown = false) }
    }

    /**
     * Sets whether the visualization dropdown menu is expanded.
     *
     * @param expanded True when expanded.
     */
    fun setVizDropdownExpanded(expanded: Boolean) {
        _state.update { it.copy(showVizDropdown = expanded) }
    }

    /**
     * Updates whether user natural-text querying is enabled on the widget.
     *
     * @param enabled True when enabled.
     */
    fun updateAllowNaturalText(enabled: Boolean) {
        _state.update { it.copy(allowNaturalText = enabled) }
    }

    /**
     * Selects a [ProcessorId] and collapses the processor dropdown.
     *
     * @param processorId Selected [ProcessorId].
     */
    fun selectProcessor(processorId: ProcessorId) {
        _state.update { it.copy(selectedProcessor = processorId, showProcessorDropdown = false) }
    }

    /**
     * Sets whether the processor dropdown menu is expanded.
     *
     * @param expanded True when expanded.
     */
    fun setProcessorDropdownExpanded(expanded: Boolean) {
        _state.update { it.copy(showProcessorDropdown = expanded) }
    }

    /**
     * Updates the default natural-text prompt string.
     *
     * @param prompt Updated prompt string.
     */
    fun updateNaturalTextPrompt(prompt: String) {
        _state.update { it.copy(naturalTextPrompt = prompt) }
    }

    /**
     * Updates the primary SQL query, Markdown text, or HTTP URL content.
     *
     * @param content Updated content string.
     */
    fun updateQueryOrContent(content: String) {
        _state.update { it.copy(queryOrContent = content) }
    }

    /**
     * Validates the current form state and submits the widget update to [DashboardsApi].
     *
     * @param blankTitleError Localized validation message when title is blank.
     * @param onWidgetUpdated Callback invoked with the updated [WidgetResponse] on success.
     */
    fun submit(blankTitleError: String, onWidgetUpdated: (WidgetResponse) -> Unit) {
        val current = _state.value
        val validationError = validateWidgetTitle(current.title, blankTitleError)
        if (validationError != null) {
            _state.update { it.copy(errorMessage = validationError) }
            return
        }
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            val updateReq = buildWidgetUpdateFromState(widget = widget, state = current)
            submitWidgetUpdate(dashboardsApi, widget.id, updateReq).fold(
                onSuccess = { updated ->
                    _state.update { it.copy(isLoading = false) }
                    onWidgetUpdated(updated)
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.messageOrDefault(UiErrorKey.UPDATE_WIDGET_FAILED)
                        )
                    }
                }
            )
        }
    }
}

/**
 * Dialog allowing clinicians and analysts to modify an existing dashboard widget's configuration.
 *
 * @param widget The target [WidgetResponse] to edit.
 * @param onDismiss Callback invoked when dismissing the dialog without saving.
 * @param onWidgetUpdated Callback invoked with the updated [WidgetResponse] upon successful save.
 * @param dashboardsApi [DashboardsApi] client resolved from [LocalAppDependencies] unless overridden.
 * @param aiApi [AiApi] client resolved from [LocalAppDependencies] unless overridden.
 */
@Composable
fun EditWidgetDialog(
    widget: WidgetResponse,
    onDismiss: () -> Unit,
    onWidgetUpdated: (WidgetResponse) -> Unit,
    dashboardsApi: DashboardsApi = LocalAppDependencies.current.dashboardsApi,
    aiApi: AiApi = LocalAppDependencies.current.aiApi
) {
    val scope = rememberCoroutineScope()
    val viewModel = remember(widget, dashboardsApi, aiApi) {
        EditWidgetViewModel(widget = widget, scope = scope, dashboardsApi = dashboardsApi, aiApi = aiApi)
    }
    val state by viewModel.state.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.loadAvailableProcessors()
    }

    val blankTitleError = stringResource(Res.string.edit_widget_title_blank_error)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(Res.string.edit_widget_title_format, widget.title),
                modifier = Modifier.semantics { heading() }
            )
        },
        text = { EditWidgetDialogForm(widgetType = widget.type, state = state, viewModel = viewModel) },
        confirmButton = {
            EditWidgetDialogConfirmButton(
                isLoading = state.isLoading,
                onConfirm = { viewModel.submit(blankTitleError = blankTitleError, onWidgetUpdated = onWidgetUpdated) }
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !state.isLoading,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(stringResource(Res.string.cancel))
            }
        }
    )
}

/**
 * Renders the primary Save Changes confirmation button for [EditWidgetDialog].
 *
 * @param isLoading Whether a save operation is currently in progress.
 * @param onConfirm Callback invoked when the button is clicked.
 */
@Composable
@NonRestartableComposable
private fun EditWidgetDialogConfirmButton(
    isLoading: Boolean,
    onConfirm: () -> Unit
) {
    Button(
        onClick = onConfirm,
        enabled = !isLoading,
        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
    ) {
        EditWidgetConfirmButtonContent(isLoading = isLoading)
    }
}

/**
 * Renders the interior spinner or label for [EditWidgetDialogConfirmButton].
 *
 * @param isLoading Whether a save operation is currently in progress.
 */
@Composable
private fun EditWidgetConfirmButtonContent(isLoading: Boolean) {
    if (isLoading) {
        CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onPrimary
        )
    } else {
        Text(stringResource(Res.string.save_changes))
    }
}

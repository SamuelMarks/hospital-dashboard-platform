/**
 * Modular Composable form sections for [EditWidgetDialog] with accessible touch targets and live-region feedback.
 */
package io.healthplatform.pulsequery.ui.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.allow_natural_text_label
import pulsequery.composeapp.generated.resources.edit_widget_http_url_label
import pulsequery.composeapp.generated.resources.edit_widget_markdown_content_label
import pulsequery.composeapp.generated.resources.edit_widget_sql_query_label
import pulsequery.composeapp.generated.resources.natural_text_prompt_label
import pulsequery.composeapp.generated.resources.processor_label
import pulsequery.composeapp.generated.resources.select_processor_content_desc
import pulsequery.composeapp.generated.resources.visualization_type
import pulsequery.composeapp.generated.resources.widget_subtitle_label
import pulsequery.composeapp.generated.resources.widget_subtitle_placeholder
import pulsequery.composeapp.generated.resources.widget_title

/**
 * Renders the scrollable form fields inside [EditWidgetDialog].
 *
 * @param widgetType Widget type identifier (`SQL`, `TEXT`, or `HTTP`).
 * @param state Current [EditWidgetUiState] values for the form fields.
 * @param viewModel [EditWidgetViewModel] handling field mutations.
 */
@Composable
internal fun EditWidgetDialogForm(
    widgetType: String,
    state: EditWidgetUiState,
    viewModel: EditWidgetViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        state.errorMessage?.let { err ->
            Text(
                text = err,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }

        EditWidgetMetadataSection(
            title = state.title,
            onTitleChange = viewModel::updateTitle,
            subtitle = state.subtitle,
            onSubtitleChange = viewModel::updateSubtitle
        )

        EditWidgetVisualizationField(
            selectedViz = state.selectedViz,
            showVizDropdown = state.showVizDropdown,
            onSelectViz = viewModel::selectVisualization,
            onVizDropdownExpandedChange = viewModel::setVizDropdownExpanded
        )

        if (widgetType.equals("SQL", ignoreCase = true)) {
            EditWidgetSqlProcessorSection(state = state, viewModel = viewModel)
        }

        EditWidgetContentField(
            widgetType = widgetType,
            queryOrContent = state.queryOrContent,
            onQueryOrContentChange = viewModel::updateQueryOrContent
        )
    }
}

/**
 * Renders the editable widget title and subtitle text fields.
 *
 * @param title Current widget title value.
 * @param onTitleChange Callback invoked when title changes.
 * @param subtitle Current widget subtitle value.
 * @param onSubtitleChange Callback invoked when subtitle changes.
 */
@Composable
@NonRestartableComposable
internal fun EditWidgetMetadataSection(
    title: String,
    onTitleChange: (String) -> Unit,
    subtitle: String,
    onSubtitleChange: (String) -> Unit
) {
    OutlinedTextField(
        value = title,
        onValueChange = onTitleChange,
        label = { Text(stringResource(Res.string.widget_title)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = subtitle,
        onValueChange = onSubtitleChange,
        label = { Text(stringResource(Res.string.widget_subtitle_label)) },
        placeholder = { Text(stringResource(Res.string.widget_subtitle_placeholder)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

/**
 * Renders the visualization type exposed dropdown selector.
 *
 * @param selectedViz Currently selected visualization identifier.
 * @param showVizDropdown Whether the visualization dropdown menu is expanded.
 * @param onSelectViz Callback invoked when a visualization option is chosen.
 * @param onVizDropdownExpandedChange Callback invoked when dropdown expansion changes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
@NonRestartableComposable
internal fun EditWidgetVisualizationField(
    selectedViz: String,
    showVizDropdown: Boolean,
    onSelectViz: (String) -> Unit,
    onVizDropdownExpandedChange: (Boolean) -> Unit
) {
    ExposedDropdownMenuBox(
        expanded = showVizDropdown,
        onExpandedChange = onVizDropdownExpandedChange
    ) {
        OutlinedTextField(
            value = selectedViz,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(Res.string.visualization_type)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showVizDropdown) },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = showVizDropdown,
            onDismissRequest = { onVizDropdownExpandedChange(false) }
        ) {
            AVAILABLE_VISUALIZATIONS.forEach { viz ->
                val vizLabel = io.healthplatform.pulsequery.ui.screens.wizard.formatWizardVisualizationLabel(viz)
                DropdownMenuItem(
                    text = { Text(vizLabel) },
                    onClick = { onSelectViz(viz) },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                )
            }
        }
    }
}

/**
 * Renders SQL-specific natural-language toggle, processor model selector, and default prompt input.
 *
 * @param state Current [EditWidgetUiState] snapshot.
 * @param viewModel [EditWidgetViewModel] receiving SQL/processor configuration updates.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditWidgetSqlProcessorSection(
    state: EditWidgetUiState,
    viewModel: EditWidgetViewModel
) {
    val toggleLabel = stringResource(Res.string.allow_natural_text_label)
    val procDesc = stringResource(Res.string.select_processor_content_desc)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = toggleLabel, style = MaterialTheme.typography.bodyMedium)
        Switch(
            checked = state.allowNaturalText,
            onCheckedChange = viewModel::updateAllowNaturalText,
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .semantics { contentDescription = toggleLabel }
        )
    }

    val procDisplay = resolveProcessorDisplayName(state.availableProcessors, state.selectedProcessor)
    ExposedDropdownMenuBox(
        expanded = state.showProcessorDropdown,
        onExpandedChange = viewModel::setProcessorDropdownExpanded
    ) {
        OutlinedTextField(
            value = procDisplay,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(Res.string.processor_label)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = state.showProcessorDropdown) },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .semantics { contentDescription = procDesc }
        )
        ExposedDropdownMenu(
            expanded = state.showProcessorDropdown,
            onDismissRequest = { viewModel.setProcessorDropdownExpanded(false) }
        ) {
            state.availableProcessors.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt.displayName) },
                    onClick = { viewModel.selectProcessor(opt.id) },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                )
            }
        }
    }

    if (state.allowNaturalText) {
        OutlinedTextField(
            value = state.naturalTextPrompt,
            onValueChange = viewModel::updateNaturalTextPrompt,
            label = { Text(stringResource(Res.string.natural_text_prompt_label)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Renders the multi-line SQL query, Markdown content, or HTTP endpoint URL input field.
 *
 * @param widgetType Widget type string (`SQL`, `TEXT`, or `HTTP`).
 * @param queryOrContent Current primary content value.
 * @param onQueryOrContentChange Callback invoked when primary content changes.
 */
@Composable
@NonRestartableComposable
internal fun EditWidgetContentField(
    widgetType: String,
    queryOrContent: String,
    onQueryOrContentChange: (String) -> Unit
) {
    val labelText = resolveWidgetContentLabel(
        widgetType = widgetType,
        markdownLabel = stringResource(Res.string.edit_widget_markdown_content_label),
        httpLabel = stringResource(Res.string.edit_widget_http_url_label),
        sqlLabel = stringResource(Res.string.edit_widget_sql_query_label)
    )

    OutlinedTextField(
        value = queryOrContent,
        onValueChange = onQueryOrContentChange,
        label = { Text(labelText) },
        minLines = 3,
        maxLines = 8,
        modifier = Modifier.fillMaxWidth()
    )
}

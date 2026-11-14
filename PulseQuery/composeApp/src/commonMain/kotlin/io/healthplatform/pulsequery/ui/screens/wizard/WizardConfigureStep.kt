/**
 * Template parameter configuration step for the widget creation wizard.
 */
package io.healthplatform.pulsequery.ui.screens.wizard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.parameters
import pulsequery.composeapp.generated.resources.visualization_type
import pulsequery.composeapp.generated.resources.widget_subtitle_label
import pulsequery.composeapp.generated.resources.widget_subtitle_placeholder
import pulsequery.composeapp.generated.resources.widget_title
import pulsequery.composeapp.generated.resources.wizard_default_value_fmt

/**
 * Renders the parameter configuration form for a chosen template.
 *
 * @param state Active parameter configuration state.
 * @param vm Active [WizardViewModel] handling updates and submission.
 * @param onComplete Callback invoked when widget creation succeeds.
 */
@Composable
fun ParameterConfigurationContent(
    state: WizardState.ParameterConfiguration,
    vm: WizardViewModel,
    onComplete: () -> Unit = {}
) {
    val visualizations = listOf("table", "bar_chart", "line_chart", "metric")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            WizardTitleField(
                title = state.widgetTitle,
                error = state.fieldErrors["title"],
                onTitleChanged = { vm.updateWidgetTitle(it) }
            )
        }

        item {
            OutlinedTextField(
                value = state.widgetSubtitle,
                onValueChange = { vm.updateWidgetSubtitle(it) },
                label = { Text(stringResource(Res.string.widget_subtitle_label)) },
                placeholder = { Text(stringResource(Res.string.widget_subtitle_placeholder)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            ProcessorNaturalTextSection(
                availableProcessors = state.availableProcessors,
                allowNaturalText = state.allowNaturalText,
                selectedProcessor = state.selectedProcessor,
                naturalTextPrompt = state.naturalTextPrompt,
                vm = vm
            )
        }

        item {
            WizardVisualizationChipsRow(
                headerText = stringResource(Res.string.visualization_type),
                visualizations = visualizations,
                selectedViz = state.visualization,
                onVisualizationChanged = { vm.updateVisualization(it) }
            )
        }

        item {
            ParameterFieldsListSection(
                state = state,
                onParameterChanged = { k, v -> vm.updateParameterValue(k, v) }
            )
        }

        item {
            WizardActionFooterRow(
                onBack = { vm.backToTemplates() },
                onSubmit = { vm.submitWidget { onComplete() } }
            )
        }
    }
}

/**
 * Renders the Parameters section heading and parameter input rows when parameter fields are present.
 *
 * @param state Active parameter configuration state.
 * @param onParameterChanged Callback invoked when a parameter value is modified.
 */
@Composable
private fun ParameterFieldsListSection(
    state: WizardState.ParameterConfiguration,
    onParameterChanged: (String, String) -> Unit
) {
    if (state.parameterFields.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = stringResource(Res.string.parameters),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )
            state.parameterFields.forEach { field ->
                WizardParameterFieldRow(
                    field = field,
                    currentValue = state.parameterValues[field.key].orEmpty(),
                    error = state.fieldErrors[field.key],
                    onValueChange = { onParameterChanged(field.key, it) }
                )
            }
        }
    }
}

/**
 * Renders the widget title input field with optional validation error text.
 *
 * @param title Current widget title value.
 * @param error Optional field validation error string.
 * @param onTitleChanged Callback invoked when title changes.
 */
@Composable
@NonRestartableComposable
internal fun WizardTitleField(
    title: String,
    error: String?,
    onTitleChanged: (String) -> Unit
) {
    OutlinedTextField(
        value = title,
        onValueChange = onTitleChanged,
        label = { Text(stringResource(Res.string.widget_title)) },
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error) }
        } else {
            null
        },
        modifier = Modifier.fillMaxWidth()
    )
}

/**
 * Renders a single template parameter input field row.
 *
 * @param field Parameter schema definition.
 * @param currentValue Current parameter string value.
 * @param error Optional validation error message.
 * @param onValueChange Callback invoked when parameter text changes.
 */
@Composable
@NonRestartableComposable
private fun WizardParameterFieldRow(
    field: ParameterField,
    currentValue: String,
    error: String?,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = currentValue,
        onValueChange = onValueChange,
        label = { Text(if (field.isRequired) "${field.title} *" else field.title) },
        isError = error != null,
        supportingText = {
            WizardParameterSupportingText(error = error, defaultValue = field.defaultValue)
        },
        modifier = Modifier.fillMaxWidth()
    )
}

/**
 * Renders the supporting text (validation error or default value hint) for [WizardParameterFieldRow].
 *
 * @param error Optional validation error message.
 * @param defaultValue Default parameter value string.
 */
@Composable
private fun WizardParameterSupportingText(
    error: String?,
    defaultValue: String
) {
    if (error != null) {
        Text(error)
    } else if (defaultValue.isNotBlank()) {
        Text(stringResource(Res.string.wizard_default_value_fmt, defaultValue))
    }
}

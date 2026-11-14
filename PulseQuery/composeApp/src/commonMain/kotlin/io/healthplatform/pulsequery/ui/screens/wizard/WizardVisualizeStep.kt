/**
 * Query processor selection, natural-text prompt toggle, and visualization format chips for the widget wizard.
 */
package io.healthplatform.pulsequery.ui.screens.wizard

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.core.model.ProcessorId
import io.healthplatform.pulsequery.core.model.ProcessorSelectionOption
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.allow_natural_text_label
import pulsequery.composeapp.generated.resources.natural_text_prompt_label
import pulsequery.composeapp.generated.resources.processor_label
import pulsequery.composeapp.generated.resources.select_processor_content_desc

/**
 * Renders the processor selection dropdown (`SQL [no model]`, Ollama models, `any-llm` models)
 * and interactive natural-text toggle for SQL widgets.
 *
 * @param availableProcessors List of selectable [ProcessorSelectionOption] items.
 * @param allowNaturalText Whether interactive natural text entry is enabled.
 * @param selectedProcessor Currently selected [ProcessorId].
 * @param naturalTextPrompt Default natural text prompt string.
 * @param vm Active [WizardViewModel] receiving processor and natural-text updates.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcessorNaturalTextSection(
    availableProcessors: List<ProcessorSelectionOption>,
    allowNaturalText: Boolean,
    selectedProcessor: ProcessorId,
    naturalTextPrompt: String,
    vm: WizardViewModel
) {
    var expanded by remember { mutableStateOf(false) }
    val closeMenu = { expanded = false }
    val selectedDisplay = resolveWizardProcessorDisplayName(availableProcessors, selectedProcessor)
    val toggleLabel = stringResource(Res.string.allow_natural_text_label)
    val procDesc = stringResource(Res.string.select_processor_content_desc)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = toggleLabel,
                style = MaterialTheme.typography.bodyMedium
            )
            Switch(
                checked = allowNaturalText,
                onCheckedChange = { vm.updateAllowNaturalText(it) },
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = toggleLabel }
            )
        }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = selectedDisplay,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(Res.string.processor_label)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .semantics { contentDescription = procDesc }
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = closeMenu
            ) {
                availableProcessors.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.displayName) },
                        onClick = {
                            vm.selectProcessor(option.id)
                            closeMenu()
                        }
                    )
                }
            }
        }

        if (allowNaturalText) {
            OutlinedTextField(
                value = naturalTextPrompt,
                onValueChange = { vm.updateNaturalTextPrompt(it) },
                label = { Text(stringResource(Res.string.natural_text_prompt_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Renders the visualization filter chips row with WCAG 48.dp touch targets and heading semantics.
 *
 * @param headerText Section heading text.
 * @param visualizations Selectable visualization identifiers.
 * @param selectedViz Currently selected visualization identifier.
 * @param onVisualizationChanged Callback invoked when a visualization chip is clicked.
 */
@Composable
internal fun WizardVisualizationChipsRow(
    headerText: String,
    visualizations: List<String>,
    selectedViz: String,
    onVisualizationChanged: (String) -> Unit
) {
    Text(
        text = headerText,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.semantics { heading() }
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        visualizations.forEach { vis ->
            FilterChip(
                selected = selectedViz.equals(vis, ignoreCase = true),
                onClick = { onVisualizationChanged(vis) },
                label = { Text(formatWizardVisualizationLabel(vis)) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            )
        }
    }
}

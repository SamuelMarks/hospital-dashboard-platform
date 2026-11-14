/**
 * Custom SQL, HTTP endpoint, and Markdown note widget configuration step for the widget wizard.
 */
package io.healthplatform.pulsequery.ui.screens.wizard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilterChip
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
import pulsequery.composeapp.generated.resources.endpoint_url_label
import pulsequery.composeapp.generated.resources.http_verb
import pulsequery.composeapp.generated.resources.markdown_content_label
import pulsequery.composeapp.generated.resources.sql_query_label
import pulsequery.composeapp.generated.resources.visualization_format
import pulsequery.composeapp.generated.resources.widget_subtitle_label
import pulsequery.composeapp.generated.resources.widget_subtitle_placeholder
import pulsequery.composeapp.generated.resources.wizard_authoring_widget_fmt

/**
 * Renders the authoring form for custom widgets (Custom SQL, HTTP endpoint, or Markdown Note).
 *
 * @param state Active custom configuration state.
 * @param vm Active [WizardViewModel] handling updates and submission.
 * @param onComplete Callback invoked when custom widget creation succeeds.
 */
@Composable
fun CustomWidgetConfigurationContent(
    state: WizardState.CustomWidgetConfiguration,
    vm: WizardViewModel,
    onComplete: () -> Unit = {}
) {
    val visualizations = listOf("table", "bar_chart", "line_chart", "metric", "markdown")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = stringResource(Res.string.wizard_authoring_widget_fmt, state.creationType),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )
        }

        item {
            WizardTitleField(
                title = state.widgetTitle,
                error = state.fieldErrors["title"],
                onTitleChanged = { vm.updateCustomWidgetTitle(it) }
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
            CustomWidgetTypeSpecificControls(state = state, vm = vm)
        }

        item {
            CustomWidgetContentField(
                creationType = state.creationType,
                content = state.queryOrUrlOrContent,
                error = state.fieldErrors["content"],
                onContentChanged = { vm.updateCustomWidgetContent(it) }
            )
        }

        item {
            WizardVisualizationChipsRow(
                headerText = stringResource(Res.string.visualization_format),
                visualizations = visualizations,
                selectedViz = state.visualization,
                onVisualizationChanged = { vm.updateCustomWidgetViz(it) }
            )
        }

        item {
            WizardActionFooterRow(
                onBack = { vm.backToTemplates() },
                onSubmit = { vm.submitCustomWidget { onComplete() } }
            )
        }
    }
}

/**
 * Renders the SQL processor controls or HTTP verb selector based on [WizardState.CustomWidgetConfiguration.creationType].
 *
 * @param state Active custom widget configuration state.
 * @param vm Active [WizardViewModel].
 */
@Composable
private fun CustomWidgetTypeSpecificControls(
    state: WizardState.CustomWidgetConfiguration,
    vm: WizardViewModel
) {
    val httpMethods = listOf("GET", "POST", "PUT")
    if (state.creationType == "SQL") {
        ProcessorNaturalTextSection(
            availableProcessors = state.availableProcessors,
            allowNaturalText = state.allowNaturalText,
            selectedProcessor = state.selectedProcessor,
            naturalTextPrompt = state.naturalTextPrompt,
            vm = vm
        )
    }
    if (state.creationType == "HTTP") {
        Text(
            text = stringResource(Res.string.http_verb),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            httpMethods.forEach { method ->
                FilterChip(
                    selected = state.httpMethod.equals(method, ignoreCase = true),
                    onClick = { vm.updateCustomWidgetHttpMethod(method) },
                    label = { Text(method) },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                )
            }
        }
    }
}

/**
 * Renders the primary content field (SQL query, HTTP endpoint URL, or Markdown text) for custom widgets.
 *
 * @param creationType Custom creation type (`SQL`, `HTTP`, or `TEXT`).
 * @param content Current query/URL/content string.
 * @param error Optional field validation error message.
 * @param onContentChanged Callback invoked when content text changes.
 */
@Composable
@NonRestartableComposable
private fun CustomWidgetContentField(
    creationType: String,
    content: String,
    error: String?,
    onContentChanged: (String) -> Unit
) {
    val contentLabel = when (creationType) {
        "HTTP" -> stringResource(Res.string.endpoint_url_label)
        "TEXT" -> stringResource(Res.string.markdown_content_label)
        else -> stringResource(Res.string.sql_query_label)
    }
    OutlinedTextField(
        value = content,
        onValueChange = onContentChanged,
        label = { Text(contentLabel) },
        minLines = 4,
        maxLines = 10,
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error) }
        } else {
            null
        },
        modifier = Modifier.fillMaxWidth()
    )
}

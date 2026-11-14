/**
 * Inline natural-language query bar and multi-visualization content renderer for dashboard widgets.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.core.model.VisualizationType
import io.healthplatform.pulsequery.ui.components.WidgetSkeletonPlaceholder
import io.healthplatform.pulsequery.ui.components.charts.BarChart
import io.healthplatform.pulsequery.ui.components.charts.HeatmapChart
import io.healthplatform.pulsequery.ui.components.charts.LineChart
import io.healthplatform.pulsequery.ui.components.charts.MetricCard
import io.healthplatform.pulsequery.ui.components.charts.MultiColumnTableView
import io.healthplatform.pulsequery.ui.components.charts.PieChart
import io.healthplatform.pulsequery.ui.components.charts.TableView
import io.healthplatform.pulsequery.ui.components.charts.TextMarkdownWidget
import io.healthplatform.pulsequery.ui.screens.dashboard.WidgetRenderState
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.error
import pulsequery.composeapp.generated.resources.generated_sql_label
import pulsequery.composeapp.generated.resources.natural_text_placeholder_default
import pulsequery.composeapp.generated.resources.no_data_returned_for_query
import pulsequery.composeapp.generated.resources.run_natural_text_button
import pulsequery.composeapp.generated.resources.sql_input_placeholder_default

/**
 * Renders the inline natural-language / SQL input bar and generated SQL preview inside [WidgetElevatedCard].
 *
 * @param widgetId Widget UUID.
 * @param cfgProcessor Resolved processor name.
 * @param cfgPrompt Stored configuration prompt.
 * @param renderState Current [WidgetRenderState].
 * @param onExecuteNaturalText Callback invoked when Run is clicked.
 */
@Composable
internal fun WidgetNaturalQueryInputBar(
    widgetId: String,
    cfgProcessor: String,
    cfgPrompt: String,
    renderState: WidgetRenderState,
    onExecuteNaturalText: (String) -> Unit
) {
    var naturalInput by remember(widgetId, renderState.naturalTextPrompt, cfgPrompt) {
        mutableStateOf(resolveWidgetNaturalTextInitialPrompt(renderState.naturalTextPrompt, cfgPrompt))
    }
    val defaultHint = if (cfgProcessor.equals("SQL", ignoreCase = true)) {
        stringResource(Res.string.sql_input_placeholder_default)
    } else {
        stringResource(Res.string.natural_text_placeholder_default)
    }

    Spacer(modifier = Modifier.height(6.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = naturalInput,
            onValueChange = { naturalInput = it },
            placeholder = { Text(defaultHint, style = MaterialTheme.typography.bodySmall) },
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .testTag("widget_natural_text_input_$widgetId")
                .semantics { contentDescription = defaultHint }
        )
        Button(
            onClick = { onExecuteNaturalText(naturalInput) },
            enabled = !renderState.isExecutingNaturalText && naturalInput.isNotBlank(),
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .testTag("widget_natural_text_run_$widgetId")
        ) {
            Text(stringResource(Res.string.run_natural_text_button))
        }
    }
    val generatedSql = renderState.generatedSql
    if (!generatedSql.isNullOrBlank() && !renderState.processor.isDirectSql) {
        Text(
            text = stringResource(Res.string.generated_sql_label, generatedSql),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

/**
 * Stateless renderer for a widget's visualization (charts, tables, or markdown notes)
 * based on the widget's type, visualization schema, and pre-parsed [renderState].
 *
 * @param widget The [WidgetResponse] metadata model.
 * @param renderState The [WidgetRenderState] containing parsed data rows, columns, text, or error.
 */
@Composable
fun WidgetContent(
    widget: WidgetResponse,
    renderState: WidgetRenderState = WidgetRenderState()
) {
    val errText = renderState.errorMessage
    val textContent = renderState.textContent

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            renderState.isExecutingNaturalText -> {
                WidgetSkeletonPlaceholder(
                    visualization = VisualizationType.fromWire(widget.visualization)
                )
            }
            errText != null -> {
                val errorTxt = stringResource(Res.string.error, errText)
                Text(
                    text = errorTxt,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive }
                )
            }
            textContent != null -> TextMarkdownWidget(content = textContent)
            renderState.data.isEmpty() && renderState.tableRows.isEmpty() -> {
                Text(
                    text = stringResource(Res.string.no_data_returned_for_query),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            else -> WidgetVisualizationSwitch(visualization = widget.visualization, renderState = renderState)
        }
    }
}

/**
 * Dispatches non-empty widget data to the matching chart, metric, heatmap, markdown, or table component.
 *
 * @param visualization Raw visualization identifier string.
 * @param renderState Non-empty [WidgetRenderState].
 */
@Composable
private fun WidgetVisualizationSwitch(
    visualization: String,
    renderState: WidgetRenderState
) {
    when (VisualizationType.fromWire(visualization)) {
        VisualizationType.BAR_CHART -> BarChart(data = renderState.data)
        VisualizationType.LINE_CHART -> LineChart(data = renderState.data)
        VisualizationType.PIE_CHART -> PieChart(data = renderState.data)
        VisualizationType.METRIC, VisualizationType.SCALAR -> MetricCard(data = renderState.data)
        VisualizationType.HEATMAP -> HeatmapChart(columns = renderState.tableColumns, rows = renderState.tableRows)
        VisualizationType.MARKDOWN -> TextMarkdownWidget(content = formatMarkdownPairsContent(renderState.data))
        else -> {
            if (renderState.tableColumns.size > 2) {
                MultiColumnTableView(columns = renderState.tableColumns, rows = renderState.tableRows)
            } else {
                TableView(data = renderState.data)
            }
        }
    }
}

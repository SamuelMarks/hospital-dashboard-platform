/**
 * Material 3 vertical Bar Chart Canvas visualization component module with keyboard-focusable
 * series point semantics and an expandable accessible data-table toggle.
 */
package io.healthplatform.pulsequery.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.a11y_bar_chart_summary
import pulsequery.composeapp.generated.resources.a11y_hide_data_table
import pulsequery.composeapp.generated.resources.a11y_show_data_table
import kotlin.math.max
import kotlin.math.roundToInt

/** Layout dimension constant specifying bar spacing dp. */
private val BAR_SPACING_DP = 12.dp
/** Minimum horizontal width in dp assigned to each rendered bar column. */
private val MIN_BAR_WIDTH_DP = 4.dp
/** Vertical padding in dp reserved above the tallest bar for numeric value badges. */
private val TOP_RESERVE_DP = 18.dp
/** Vertical padding in dp reserved below the baseline for category axis labels. */
private val BOTTOM_RESERVE_DP = 28.dp
/** Minimal bounding box size in dp attached to focusable screen-reader semantics nodes. */
private val FOCUS_NODE_SIZE_DP = 1.dp

/**
 * Formats a bar chart numeric value into a compact badge string (e.g. `110.8` or `76`).
 *
 * @param value Numeric value of the bar.
 * @return Compact display string for the bar value badge.
 */
internal fun formatBarValueBadge(value: Float): String {
    val roundedTenths = (value * 10f).roundToInt() / 10f
    return if (roundedTenths == roundedTenths.toInt().toFloat()) {
        roundedTenths.toInt().toString()
    } else {
        roundedTenths.toString()
    }
}

/**
 * A natively drawn Material 3 Bar Chart component exposing individual focusable data-point
 * semantics nodes and an expandable accessible tabular view toggle.
 *
 * @param data List of Pair<Label, Value> representing the chart bars.
 * @param modifier Compose modifier for layout.
 * @param barColor Color of the bars, defaults to primary theme color.
 * @param labelColor Color for axis text labels.
 * @param textStyle Typography style for axis text labels.
 */
@Composable
fun BarChart(
    data: List<Pair<String, Float>>,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary,
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    textStyle: TextStyle = MaterialTheme.typography.labelSmall
) {
    if (data.isEmpty()) return

    var showDataTable by remember { mutableStateOf(false) }
    val itemsSummary = data.joinToString(separator = ", ") { "${it.first}: ${it.second}" }
    val chartDescription = stringResource(Res.string.a11y_bar_chart_summary, data.size, itemsSummary)
    val toggleLabel = if (showDataTable) {
        stringResource(Res.string.a11y_hide_data_table)
    } else {
        stringResource(Res.string.a11y_show_data_table)
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { showDataTable = !showDataTable },
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("bar_chart_table_toggle")
                    .semantics {
                        role = Role.Button
                        stateDescription = toggleLabel
                    }
            ) {
                Text(text = toggleLabel, style = MaterialTheme.typography.labelSmall)
            }
        }

        if (showDataTable) {
            TableView(data = data, modifier = Modifier.weight(1f))
        } else {
            BarChartCanvasSection(
                data = data,
                chartDescription = chartDescription,
                barColor = barColor,
                labelColor = labelColor,
                textStyle = textStyle,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            data.forEach { (label, value) ->
                val pointDesc = "$label: ${formatBarValueBadge(value)}"
                Box(
                    modifier = Modifier
                        .size(FOCUS_NODE_SIZE_DP)
                        .focusable()
                        .semantics { contentDescription = pointDesc }
                )
            }
        }
    }
}

/**
 * Renders the vector bar chart canvas with proportional bar heights, value badges, and category labels.
 *
 * @param data Non-empty list of `(label, value)` pairs.
 * @param chartDescription Localized summary accessibility description.
 * @param barColor Bar fill color.
 * @param labelColor Axis/badge text color.
 * @param textStyle Label typography style.
 * @param modifier Layout modifier.
 */
@Composable
private fun BarChartCanvasSection(
    data: List<Pair<String, Float>>,
    chartDescription: String,
    barColor: Color,
    labelColor: Color,
    textStyle: TextStyle,
    modifier: Modifier = Modifier
) {
    val textMeasurer: TextMeasurer = rememberTextMeasurer()
    val maxValue = data.fold(1f) { acc, pair -> max(acc, pair.second) }

    Canvas(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp).semantics {
            contentDescription = chartDescription
        }
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val barSpacing = BAR_SPACING_DP.toPx()
        val barWidth = max((canvasWidth - (barSpacing * (data.size - 1))) / data.size, MIN_BAR_WIDTH_DP.toPx())
        val topReserve = TOP_RESERVE_DP.toPx()
        val bottomReserve = BOTTOM_RESERVE_DP.toPx()
        val usableHeight = max(canvasHeight - topReserve - bottomReserve, 1f)

        data.forEachIndexed { index, (label, value) ->
            val barHeight = (value / maxValue) * usableHeight
            val startX = index * (barWidth + barSpacing)
            val startY = canvasHeight - bottomReserve - barHeight

            drawRoundRect(
                color = barColor,
                topLeft = Offset(startX, startY),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )

            val valueBadgeResult = textMeasurer.measure(formatBarValueBadge(value), textStyle)
            val valueX = startX + (barWidth / 2) - (valueBadgeResult.size.width / 2)
            val valueY = max(0f, startY - valueBadgeResult.size.height - 2.dp.toPx())
            drawText(
                textLayoutResult = valueBadgeResult,
                color = labelColor,
                topLeft = Offset(valueX, valueY)
            )

            val textLayoutResult = textMeasurer.measure(label, textStyle)
            val textX = startX + (barWidth / 2) - (textLayoutResult.size.width / 2)
            val textY = canvasHeight - 20.dp.toPx()
            drawText(
                textLayoutResult = textLayoutResult,
                color = labelColor,
                topLeft = Offset(textX, textY)
            )
        }
    }
}

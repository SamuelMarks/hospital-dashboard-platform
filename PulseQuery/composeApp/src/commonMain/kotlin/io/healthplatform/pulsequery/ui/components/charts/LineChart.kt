/**
 * Material 3 trend Line Chart Canvas visualization component module.
 */
package io.healthplatform.pulsequery.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
import pulsequery.composeapp.generated.resources.a11y_hide_data_table
import pulsequery.composeapp.generated.resources.a11y_line_chart_summary
import pulsequery.composeapp.generated.resources.a11y_show_data_table
import kotlin.math.max

/**
 * Palette and typography configuration for [LineChartCanvasSection].
 *
 * @property lineColor Color of the polyline stroke.
 * @property dotColor Color of point markers.
 * @property labelColor Color for axis text labels.
 * @property textStyle Typography style for axis text labels.
 */
private data class LineChartVisualStyle(
    val lineColor: Color,
    val dotColor: Color,
    val labelColor: Color,
    val textStyle: TextStyle
)

/**
 * A natively drawn Material 3 Line Chart component exposing an accessible 48.dp
 * tabular data view toggle and localized screen-reader trend summary.
 *
 * @param data List of Pair<Label, Value> representing the data points.
 * @param modifier Compose modifier for layout.
 * @param lineColor Color of the line, defaults to primary theme color.
 * @param dotColor Color of point markers along the line.
 * @param labelColor Color for axis text labels.
 * @param textStyle Typography style for axis text labels.
 */
@Composable
fun LineChart(
    data: List<Pair<String, Float>>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    dotColor: Color = MaterialTheme.colorScheme.secondary,
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    textStyle: TextStyle = MaterialTheme.typography.labelSmall
) {
    if (data.isEmpty()) return

    var showDataTable by remember { mutableStateOf(false) }
    val itemsSummary = data.joinToString(separator = ", ") { "${it.first}: ${it.second}" }
    val chartDescription = stringResource(Res.string.a11y_line_chart_summary, data.size, itemsSummary)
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
                    .testTag("line_chart_table_toggle")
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
            LineChartCanvasSection(
                data = data,
                chartDescription = chartDescription,
                visualStyle = LineChartVisualStyle(
                    lineColor = lineColor,
                    dotColor = dotColor,
                    labelColor = labelColor,
                    textStyle = textStyle
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Draws the Canvas line trajectory, point markers, and x-axis labels for [LineChart].
 *
 * @param data List of Pair<Label, Value> representing the data points.
 * @param chartDescription Localized screen-reader summary description.
 * @param visualStyle Color and typography configuration.
 * @param modifier Compose layout modifier.
 */
@Composable
private fun LineChartCanvasSection(
    data: List<Pair<String, Float>>,
    chartDescription: String,
    visualStyle: LineChartVisualStyle,
    modifier: Modifier = Modifier
) {
    val textMeasurer: TextMeasurer = rememberTextMeasurer()
    val maxValue = data.fold(1f) { acc, pair -> max(acc, pair.second) }

    Canvas(
        modifier = modifier.fillMaxSize().padding(16.dp).semantics {
            contentDescription = chartDescription
        }
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val xSpacing = if (data.size > 1) canvasWidth / (data.size - 1) else canvasWidth
        val path = Path()
        val points = mutableListOf<Offset>()

        data.forEachIndexed { index, pair ->
            val label = pair.first
            val value = pair.second
            val x = index * xSpacing
            val y = canvasHeight - 30.dp.toPx() - ((value / maxValue) * (canvasHeight - 30.dp.toPx()))
            val offset = Offset(x, y)
            points.add(offset)

            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }

            val textLayoutResult = textMeasurer.measure(label, visualStyle.textStyle)
            val textX = x - (textLayoutResult.size.width / 2)
            val textY = canvasHeight - 20.dp.toPx()

            drawText(
                textLayoutResult = textLayoutResult,
                color = visualStyle.labelColor,
                topLeft = Offset(textX, textY)
            )
        }

        drawPath(
            path = path,
            color = visualStyle.lineColor,
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        points.forEach { point ->
            drawCircle(
                color = visualStyle.dotColor,
                radius = 4.dp.toPx(),
                center = point
            )
        }
    }
}

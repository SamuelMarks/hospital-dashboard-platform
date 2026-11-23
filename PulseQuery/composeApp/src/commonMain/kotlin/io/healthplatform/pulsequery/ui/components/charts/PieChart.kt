/**
 * Material 3 Pie / Donut Chart visualization component module with keyboard-focusable
 * slice semantics and an expandable accessible data-table toggle.
 */
package io.healthplatform.pulsequery.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.a11y_hide_data_table
import pulsequery.composeapp.generated.resources.a11y_pie_chart_summary
import pulsequery.composeapp.generated.resources.a11y_show_data_table
import kotlin.math.min

/** Compile-time constant defining slice blue hex (`0xFF2563EB`). */
private const val SLICE_BLUE_HEX = 0xFF2563EB
/** Compile-time constant defining slice green hex (`0xFF10B981`). */
private const val SLICE_GREEN_HEX = 0xFF10B981
/** Compile-time constant defining slice amber hex (`0xFFF59E0B`). */
private const val SLICE_AMBER_HEX = 0xFFF59E0B
/** Compile-time constant defining slice red hex (`0xFFEF4444`). */
private const val SLICE_RED_HEX = 0xFFEF4444
/** Compile-time constant defining slice purple hex (`0xFF8B5CF6`). */
private const val SLICE_PURPLE_HEX = 0xFF8B5CF6
/** Compile-time constant defining slice pink hex (`0xFFEC4899`). */
private const val SLICE_PINK_HEX = 0xFFEC4899
/** Compile-time constant defining slice cyan hex (`0xFF06B6D4`). */
private const val SLICE_CYAN_HEX = 0xFF06B6D4
/** Compile-time constant defining pie stroke ratio (`0.25f`). */
private const val PIE_STROKE_RATIO = 0.25f
/** Compile-time constant defining initial arc angle deg (`-90f`). */
private const val INITIAL_ARC_ANGLE_DEG = -90f
/** Layout dimension constant specifying pie canvas size. */
private val PIE_CANVAS_SIZE = 140.dp

/** Tracks default pie slice colors (`List<Color>`) for `PieChart`. */
private val DEFAULT_PIE_SLICE_COLORS: List<Color> = listOf(
    Color(SLICE_BLUE_HEX),
    Color(SLICE_GREEN_HEX),
    Color(SLICE_AMBER_HEX),
    Color(SLICE_RED_HEX),
    Color(SLICE_PURPLE_HEX),
    Color(SLICE_PINK_HEX),
    Color(SLICE_CYAN_HEX)
)

/**
 * A natively drawn Material 3 Pie / Donut Chart component exposing individual focusable
 * slice legend nodes and an expandable accessible tabular summary toggle.
 *
 * @param data List of Pair<Label, Value> representing pie slices.
 * @param modifier Compose modifier for layout.
 * @param sliceColors Optional custom color palette for slices.
 */
@Composable
fun PieChart(
    data: List<Pair<String, Float>>,
    modifier: Modifier = Modifier,
    sliceColors: List<Color> = DEFAULT_PIE_SLICE_COLORS
) {
    if (data.isEmpty()) return

    var showDataTable by remember { mutableStateOf(false) }
    val total = data.sumOf { it.second.toDouble() }.toFloat()
    val slicesSummary = data.joinToString(separator = ", ") { "${it.first}: ${it.second}" }
    val chartDescription = stringResource(Res.string.a11y_pie_chart_summary, data.size, slicesSummary)
    val toggleLabel = if (showDataTable) {
        stringResource(Res.string.a11y_hide_data_table)
    } else {
        stringResource(Res.string.a11y_show_data_table)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .semantics { contentDescription = chartDescription },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = { showDataTable = !showDataTable },
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("pie_chart_table_toggle")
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
            PieChartCanvasAndLegend(data = data, total = total, sliceColors = sliceColors)
        }
    }
}

/**
 * Renders the circular pie arcs and keyboard-focusable slice legend items.
 *
 * @param data Non-empty list of `(label, value)` pairs.
 * @param total Sum of slice values.
 * @param sliceColors Palette of slice colors.
 */
@Composable
private fun PieChartCanvasAndLegend(
    data: List<Pair<String, Float>>,
    total: Float,
    sliceColors: List<Color>
) {
    Canvas(
        modifier = Modifier
            .size(PIE_CANVAS_SIZE)
            .padding(4.dp)
    ) {
        val canvasSize = min(size.width, size.height)
        val strokeWidth = canvasSize * PIE_STROKE_RATIO
        val diameter = canvasSize - strokeWidth
        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        val arcSize = Size(diameter, diameter)

        var startAngle = INITIAL_ARC_ANGLE_DEG
        data.forEachIndexed { index, (_, value) ->
            val sweepAngle = if (total > 0f) (value / total) * 360f else 0f
            val color = sliceColors[index % sliceColors.size]
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize
            )
            startAngle += sweepAngle
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        data.take(4).forEachIndexed { index, (label, value) ->
            val color = sliceColors[index % sliceColors.size]
            val itemDesc = "$label: $value"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .focusable()
                    .semantics(mergeDescendants = true) { contentDescription = itemDesc }
            ) {
                Canvas(modifier = Modifier.size(8.dp)) {
                    drawCircle(color = color)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

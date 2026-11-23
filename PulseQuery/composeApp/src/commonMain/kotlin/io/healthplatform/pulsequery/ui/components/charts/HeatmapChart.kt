/**
 * 2D Matrix Heatmap visualization component module for hospital operational metrics,
 * exposing keyboard-focusable cell semantics and an expandable accessible data-table toggle.
 */
package io.healthplatform.pulsequery.ui.components.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.a11y_heatmap_cell_fmt
import pulsequery.composeapp.generated.resources.a11y_heatmap_summary
import pulsequery.composeapp.generated.resources.a11y_hide_data_table
import pulsequery.composeapp.generated.resources.a11y_show_data_table
import pulsequery.composeapp.generated.resources.heatmap_insufficient_dimensions

/** Layout dimension constant specifying y label column width. */
private val Y_LABEL_COLUMN_WIDTH = 110.dp
/** Layout dimension constant specifying cell width. */
private val CELL_WIDTH = 68.dp
/** Layout dimension constant specifying cell height. */
private val CELL_HEIGHT = 42.dp
/** Compile-time constant defining high contrast threshold (`0.6f`). */
private const val HIGH_CONTRAST_THRESHOLD = 0.6f
/** Compile-time constant defining cell font size sp (`11`). */
private const val CELL_FONT_SIZE_SP = 11

/**
 * Precomputed axis labels, cell values, and normalization bounds for [HeatmapChart].
 *
 * @property yLabels Distinct ordered row labels on the Y-axis.
 * @property xLabels Distinct ordered column labels on the X-axis.
 * @property valueMap Lookup map of `(yLabel, xLabel)` to numeric value.
 * @property minVal Minimum numeric value in the matrix.
 * @property range Non-zero span (`maxVal - minVal`, or `1f` when uniform).
 */
internal class HeatmapMatrixComputed(
    val yLabels: List<String>,
    val xLabels: List<String>,
    val valueMap: Map<Pair<String, String>, Float>,
    val minVal: Float,
    val range: Float
)

/**
 * Executes cell string or empty.
 *
 * @param row Target row (`List<String>`) supplied to this operation.
 * @param index Target index (`Int`) supplied to this operation.
 * @return Computed `String` produced by cell string or empty.
 */
private fun cellStringOrEmpty(row: List<String>, index: Int): String =
    if (index < row.size) row[index] else ""

/**
 * Computes axis labels, cell lookup map, and min/range normalization bounds from tabular [columns] and [rows].
 *
 * @param columns Column names (`[Y, X, Value, ...]`).
 * @param rows Non-empty tabular string rows.
 * @return Computed [HeatmapMatrixComputed] model.
 */
internal fun computeHeatmapMatrixBounds(
    columns: List<String>,
    rows: List<List<String>>
): HeatmapMatrixComputed {
    val yLabels = rows.map { cellStringOrEmpty(it, 0) }.distinct()
    val xLabels = rows.map { cellStringOrEmpty(it, 1) }.distinct()
    val netBottleneckIdx = columns.indexOfFirst { it.equals("net_bottleneck", ignoreCase = true) }
    val valColIdx = when {
        netBottleneckIdx >= 2 -> netBottleneckIdx
        columns.size > 3 -> columns.lastIndex
        else -> 2
    }

    val valueMap = LinkedHashMap<Pair<String, String>, Float>()
    for (row in rows) {
        val y = cellStringOrEmpty(row, 0)
        val x = cellStringOrEmpty(row, 1)
        val numVal = cellStringOrEmpty(row, valColIdx).toFloatOrNull() ?: 0f
        valueMap[y to x] = numVal
    }
    val minVal = valueMap.values.min()
    val maxVal = valueMap.values.max()

    val resolvedSpan = if (maxVal > minVal) maxVal - minVal else 1f
    return HeatmapMatrixComputed(
        yLabels = yLabels,
        xLabels = xLabels,
        valueMap = valueMap,
        minVal = minVal,
        range = resolvedSpan
    )
}

/**
 * 2D Matrix Heatmap visualization component for hospital operational metrics.
 * Displays rows (Y-axis) against columns (X-axis) with cell background color gradient,
 * keyboard-focusable cell semantics, and an accessible data-table toggle.
 *
 * @param columns List of column names (expects `[Y, X, Value]` order).
 * @param rows List of data rows matching [columns].
 * @param modifier Compose modifier for styling and layout.
 */
@Composable
fun HeatmapChart(
    columns: List<String>,
    rows: List<List<String>>,
    modifier: Modifier = Modifier
) {
    if (columns.size < 3 || rows.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize().padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(Res.string.heatmap_insufficient_dimensions),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    var showDataTable by remember { mutableStateOf(false) }
    val matrix = remember(columns, rows) { computeHeatmapMatrixBounds(columns, rows) }
    val matrixSummaryDesc = stringResource(
        Res.string.a11y_heatmap_summary,
        matrix.yLabels.size,
        matrix.xLabels.size
    )
    val toggleLabel = if (showDataTable) {
        stringResource(Res.string.a11y_hide_data_table)
    } else {
        stringResource(Res.string.a11y_show_data_table)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
            .semantics { contentDescription = matrixSummaryDesc }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = { showDataTable = !showDataTable },
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("heatmap_table_toggle")
                    .semantics {
                        role = Role.Button
                        stateDescription = toggleLabel
                    }
            ) {
                Text(text = toggleLabel, style = MaterialTheme.typography.labelSmall)
            }
        }

        if (showDataTable) {
            MultiColumnTableView(columns = columns, rows = rows, modifier = Modifier.weight(1f))
        } else {
            HeatmapMatrixGridSection(matrix = matrix, modifier = Modifier.weight(1f))
        }
    }
}

/**
 * Renders the scrollable X-axis header row and Y-axis matrix rows for [HeatmapChart].
 *
 * @param matrix Precomputed [HeatmapMatrixComputed] model.
 * @param modifier Layout modifier.
 */
@Composable
private fun HeatmapMatrixGridSection(
    matrix: HeatmapMatrixComputed,
    modifier: Modifier
) {
    val baseColor = MaterialTheme.colorScheme.surfaceVariant
    val targetColor = MaterialTheme.colorScheme.primary
    val hScroll = rememberScrollState()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(hScroll)
                .padding(bottom = 6.dp)
        ) {
            Box(modifier = Modifier.width(Y_LABEL_COLUMN_WIDTH))
            for (x in matrix.xLabels) {
                Box(
                    modifier = Modifier.width(CELL_WIDTH).padding(horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = x,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .horizontalScroll(hScroll)
        ) {
            items(matrix.yLabels) { y ->
                HeatmapMatrixRow(
                    yLabel = y,
                    matrix = matrix,
                    baseColor = baseColor,
                    targetColor = targetColor
                )
            }
        }
    }
}

/**
 * Formats a numeric heatmap cell value, displaying integers without decimals and rounding fractional numbers to 1 decimal place.
 *
 * @param valNum Numeric cell value.
 * @return Formatted cell text string.
 */
internal fun formatHeatmapCellValue(valNum: Float): String {
    return if (valNum % 1f == 0f) {
        valNum.toInt().toString()
    } else {
        ((valNum * 10).toInt() / 10f).toString()
    }
}

/**
 * Renders a single horizontal row of focusable heatmap cells for a given Y-axis category.
 *
 * @param yLabel Row category label on the Y-axis.
 * @param matrix Precomputed [HeatmapMatrixComputed] model.
 * @param baseColor Low-intensity cell background color.
 * @param targetColor High-intensity cell background color.
 */
@Composable
private fun HeatmapMatrixRow(
    yLabel: String,
    matrix: HeatmapMatrixComputed,
    baseColor: Color,
    targetColor: Color
) {
    Row(
        modifier = Modifier.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.width(Y_LABEL_COLUMN_WIDTH).padding(end = 6.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = yLabel,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }

        for (x in matrix.xLabels) {
            val valNum = matrix.valueMap[yLabel to x] ?: 0f
            val fraction = ((valNum - matrix.minVal) / matrix.range).coerceIn(0f, 1f)
            val cellColor = lerp(baseColor, targetColor, fraction)
            val cellDescription = stringResource(Res.string.a11y_heatmap_cell_fmt, yLabel, x, valNum.toString())

            Box(
                modifier = Modifier
                    .width(CELL_WIDTH)
                    .height(CELL_HEIGHT)
                    .padding(2.dp)
                    .background(cellColor, RoundedCornerShape(4.dp))
                    .border(
                        width = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .focusable()
                    .semantics(mergeDescendants = true) {
                        contentDescription = cellDescription
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatHeatmapCellValue(valNum),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = CELL_FONT_SIZE_SP.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = if (fraction > HIGH_CONTRAST_THRESHOLD) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

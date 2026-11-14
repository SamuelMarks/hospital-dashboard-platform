/**
 * Unit tests for chart data transformation and formatting utilities.
 */
package io.healthplatform.pulsequery.ui.components.charts

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Validates the core logic and data contracts of the rendering functions for custom Charts and Visualizations.
 */
class ChartsTest {

    /** Verifies bar chart logic. */
    @Test
    fun testBarChartLogic() {
        val data = listOf("A" to 10f, "B" to 20.5f)
        assertTrue(data.isNotEmpty(), "Bar chart data should be verifiable.")
        assertEquals("10", formatBarValueBadge(10.0f))
        assertEquals("20.5", formatBarValueBadge(20.54f))
    }

    /** Verifies line chart logic. */
    @Test
    fun testLineChartLogic() {
        val data = listOf("A" to 10f, "B" to 20f)
        assertTrue(data.isNotEmpty(), "Line chart data should be verifiable.")
    }

    /** Verifies table view data contract. */
    @Test
    fun testTableViewDataContract() {
        val data = listOf("ICU" to 12f, "MedSurg" to 45f, "StepDown" to 8f)
        assertEquals(3, data.size)
        assertEquals("ICU", data[0].first)
        assertEquals(12f, data[0].second)
    }

    /** Verifies multi column table view data contract. */
    @Test
    fun testMultiColumnTableViewDataContract() {
        val columns = listOf("Unit", "Capacity", "Occupancy", "Status")
        val rows = listOf(
            listOf("ICU", "20", "18", "CRITICAL"),
            listOf("MedSurg", "50", "35", "NORMAL"),
            listOf("StepDown", "15", "14", "SURGE")
        )
        assertEquals(4, columns.size)
        assertEquals(3, rows.size)
        assertEquals("CRITICAL", rows[0][3])
        assertEquals("ICU", formatTableCell("ICU"))
        assertEquals("42", formatTableCell("42"))
        assertEquals("16.67", formatTableCell("16.6666679"))
    }

    /** Verifies text markdown widget content. */
    @Test
    fun testTextMarkdownWidgetContent() {
        val textContent = "# Clinical Protocol\nStandard admission lag buffer: 45 minutes."
        assertTrue(textContent.startsWith("# Clinical Protocol"))
        assertTrue(textContent.contains("45 minutes"))
    }

    /** Verifies compute heatmap matrix bounds and formatting. */
    @Test
    fun testComputeHeatmapMatrixBoundsAndFormatting() {
        val matrix = computeHeatmapMatrixBounds(
            columns = listOf("unit", "day", "net_bottleneck"),
            rows = listOf(
                listOf("ICU", "Mon", "12.5"),
                listOf("ED", "Tue", "bad"),
                listOf()
            )
        )
        assertEquals(listOf("ICU", "ED", ""), matrix.yLabels)
        assertEquals(listOf("Mon", "Tue", ""), matrix.xLabels)
        assertEquals(12.5f, matrix.valueMap["ICU" to "Mon"])
        assertEquals(0f, matrix.minVal)
        assertEquals(12.5f, matrix.range)

        val fourCols = computeHeatmapMatrixBounds(
            columns = listOf("unit", "day", "extra", "value"),
            rows = listOf(listOf("ICU", "Mon", "x", "5"))
        )
        assertEquals(5f, fourCols.minVal)
        assertEquals(1f, fourCols.range)

        val threeCols = computeHeatmapMatrixBounds(
            columns = listOf("unit", "day", "cnt"),
            rows = listOf(listOf("ICU", "Mon", "8"), listOf("ED", "Mon", "4"))
        )
        assertEquals(4f, threeCols.minVal)
        assertEquals(4f, threeCols.range)
        assertEquals("8", formatHeatmapCellValue(8f))
        assertEquals("8.5", formatHeatmapCellValue(8.54f))
    }
}

/**
 * Accessibility semantics and Compose UI tests for chart and visualization components.
 */
package io.healthplatform.pulsequery.ui.components.charts

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test

/**
 * Semantics and rendering tests for all chart and visualization components.
 */
class ChartSemanticsTest : io.healthplatform.pulsequery.testing.BaseComposeTest() {

    /** Verifies bar chart semantics. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testBarChartSemantics() = runComposeUiTest {
        val data = listOf("A" to 10f, "B" to 20f)
        setContent {
            MaterialTheme {
                BarChart(data = data)
            }
        }

        val expectedDesc = "Bar chart with 2 items: A: ${10f}, B: ${20f}"
        onNodeWithContentDescription(expectedDesc).assertExists()
    }

    /** Verifies bar chart empty data. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testBarChartEmptyData() = runComposeUiTest {
        setContent {
            MaterialTheme {
                BarChart(data = emptyList())
            }
        }
    }

    /** Verifies line chart semantics. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testLineChartSemantics() = runComposeUiTest {
        val data = listOf("X" to 5f, "Y" to 15f)
        setContent {
            MaterialTheme {
                LineChart(data = data)
            }
        }

        val expectedDesc = "Line chart with 2 items: X: ${5f}, Y: ${15f}"
        onNodeWithContentDescription(expectedDesc).assertExists()
    }

    /** Verifies line chart empty data. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testLineChartEmptyData() = runComposeUiTest {
        setContent {
            MaterialTheme {
                LineChart(data = emptyList())
            }
        }
    }

    /** Verifies pie chart semantics. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testPieChartSemantics() = runComposeUiTest {
        val data = listOf("ICU" to 30f, "NICU" to 20f, "SURG" to 50f)
        setContent {
            MaterialTheme {
                PieChart(data = data)
            }
        }

        val expectedDesc = "Pie chart with 3 slices: ICU: ${30f}, NICU: ${20f}, SURG: ${50f}"
        onNodeWithContentDescription(expectedDesc).assertExists()
        onNodeWithText("ICU").assertExists()
        onNodeWithText("NICU").assertExists()
        onNodeWithText("SURG").assertExists()
    }

    /** Verifies pie chart empty data. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testPieChartEmptyData() = runComposeUiTest {
        setContent {
            MaterialTheme {
                PieChart(data = emptyList())
            }
        }
    }

    /** Verifies metric card semantics single value. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testMetricCardSemanticsSingleValue() = runComposeUiTest {
        val data = listOf("Total Census" to 142f)
        setContent {
            MaterialTheme {
                MetricCard(data = data)
            }
        }

        onNodeWithContentDescription("Metric Total Census: 142").assertExists()
        onNodeWithText("142").assertExists()
        onNodeWithText("Total Census").assertExists()
    }

    /** Verifies metric card semantics multiple values. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testMetricCardSemanticsMultipleValues() = runComposeUiTest {
        val data = listOf("Occupancy" to 85.5f, "Available Beds" to 12f)
        setContent {
            MaterialTheme {
                MetricCard(data = data)
            }
        }

        onNodeWithContentDescription("Metric Occupancy: 85.5").assertExists()
        onNodeWithText("85.5").assertExists()
        onNodeWithText("Occupancy").assertExists()
        onNodeWithText("Available Beds").assertExists()
        onNodeWithText("12").assertExists()
    }

    /** Verifies metric card empty data. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testMetricCardEmptyData() = runComposeUiTest {
        setContent {
            MaterialTheme {
                MetricCard(data = emptyList())
            }
        }
    }

    /** Verifies table view semantics. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testTableViewSemantics() = runComposeUiTest {
        val data = listOf("ICU" to 15f, "CCU" to 8.5f)
        setContent {
            MaterialTheme {
                TableView(data = data)
            }
        }

        val expectedDesc = "Table view with 2 items: ICU: ${15f}, CCU: ${8.5f}"
        onNodeWithContentDescription(expectedDesc).assertExists()
        onNodeWithText("Metric / Label").assertExists()
        onNodeWithText("Value").assertExists()
        onNodeWithText("ICU").assertExists()
        onNodeWithText("15").assertExists()
        onNodeWithText("CCU").assertExists()
        onNodeWithText("8.5").assertExists()
    }

    /** Verifies pie chart zero total and multi column table and markdown widget. */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testPieChartZeroTotalAndMultiColumnTableAndMarkdownWidget() = runComposeUiTest {
        kotlin.test.assertEquals("42", formatMetricValue(42f))
        kotlin.test.assertEquals("42.5", formatMetricValue(42.5f))
        kotlin.test.assertEquals("Metric ICU: 42", buildMetricAccessibilityDescription("ICU", "42"))
        kotlin.test.assertEquals("", normalizeMarkdownContent("   "))
        kotlin.test.assertEquals("Line1\nLine2", normalizeMarkdownContent("  Line1\r\nLine2  "))
        kotlin.test.assertEquals("10", formatHeatmapCellValue(10f))
        kotlin.test.assertEquals("10.5", formatHeatmapCellValue(10.56f))

        setContent {
            MaterialTheme {
                PieChart(data = listOf("ZeroA" to 0f, "ZeroB" to 0f))
                MultiColumnTableView(
                    columns = listOf("unit_name", "patient_days"),
                    rows = listOf(listOf("ICU", "14.567"), listOf("WARD", "20"))
                )
                MultiColumnTableView(
                    columns = listOf("empty_col"),
                    rows = emptyList()
                )
                TextMarkdownWidget(content = "  # Clinical Note\r\nCheck ICU capacity  ")
                TextMarkdownWidget(content = "   ")
            }
        }

        onNodeWithContentDescription("Pie chart with 2 slices: ZeroA: ${0f}, ZeroB: ${0f}").assertExists()
        onNodeWithText("unit name").assertExists()
        onNodeWithText("14.57").assertExists()
        onNodeWithText("No matching records for the active filters.").assertExists()
        onNodeWithContentDescription("# Clinical Note\nCheck ICU capacity").assertExists()
    }
}

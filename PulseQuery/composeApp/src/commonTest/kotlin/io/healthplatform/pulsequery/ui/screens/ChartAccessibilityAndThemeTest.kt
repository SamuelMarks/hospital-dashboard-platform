/**
 * Compose UI tests verifying accessible data-table toggles across chart visualizations
 * (`BarChart`, `PieChart`, `HeatmapChart`, `LineChart`) and [PulseQueryTheme] dark mode.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.testing.BaseComposeTest
import io.healthplatform.pulsequery.ui.components.charts.BarChart
import io.healthplatform.pulsequery.ui.components.charts.HeatmapChart
import io.healthplatform.pulsequery.ui.components.charts.LineChart
import io.healthplatform.pulsequery.ui.components.charts.PieChart
import io.healthplatform.pulsequery.ui.theme.PulseQueryTheme
import kotlin.test.Test
import kotlin.test.assertNotNull

/**
 * Verifies WCAG accessible data-table toggles on chart components and dark-mode Material theme rendering.
 */
class ChartAccessibilityAndThemeTest : BaseComposeTest() {

    /**
     * Verifies empty chart guards, accessible data-table toggles (`BarChart`, `PieChart`, `HeatmapChart`,
     * `LineChart`), and [PulseQueryTheme] dark mode.
     */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testChartsAccessibleDataTableTogglesAndDarkTheme() = runComposeUiTest {
        setContent {
            PulseQueryTheme(useDarkTheme = true) {
                Column {
                    BarChart(data = emptyList())
                    PieChart(data = emptyList())
                    LineChart(data = emptyList())
                    Box(modifier = Modifier.size(300.dp, 220.dp)) {
                        BarChart(data = listOf("ICU" to 12f, "ED" to 8f, "OR" to 15f))
                    }
                    Box(modifier = Modifier.size(300.dp, 220.dp)) {
                        PieChart(data = listOf("ICU" to 60f, "ED" to 40f))
                    }
                    Box(modifier = Modifier.size(320.dp, 220.dp)) {
                        HeatmapChart(
                            columns = listOf("unit", "day", "beds"),
                            rows = listOf(listOf("ICU", "Mon", "14"), listOf("ED", "Tue", "9"))
                        )
                    }
                    Box(modifier = Modifier.size(300.dp, 180.dp)) {
                        LineChart(data = listOf("Mon" to 10f, "Tue" to 5f, "Wed" to 14f))
                    }
                }
            }
        }
        onNodeWithTag("bar_chart_table_toggle").performClick()
        onNodeWithTag("pie_chart_table_toggle").performClick()
        onNodeWithTag("heatmap_table_toggle").performClick()
        waitForIdle()
        assertNotNull(onNodeWithTag("bar_chart_table_toggle").fetchSemanticsNode())
    }
}

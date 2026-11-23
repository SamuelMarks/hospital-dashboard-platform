/**
 * Wearable Form Factor module providing glanceable hospital census and capacity alert tiles,
 * delegating state and alert rule fetching to [WearCensusViewModel].
 */
package io.healthplatform.pulsequery.ui.screens.wear

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.healthplatform.pulsequery.api.models.AlertRuleResponse
import io.healthplatform.pulsequery.di.LocalAppDependencies
import io.healthplatform.pulsequery.ui.components.asComposeString
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.all_units_nominal
import pulsequery.composeapp.generated.resources.exit_button
import pulsequery.composeapp.generated.resources.hospital_census_upper
import pulsequery.composeapp.generated.resources.pulse_watch
import pulsequery.composeapp.generated.resources.refresh_wear_data
import pulsequery.composeapp.generated.resources.wear_active_alerts
import pulsequery.composeapp.generated.resources.wear_alert_threshold_label
import pulsequery.composeapp.generated.resources.wear_census_summary_desc
import pulsequery.composeapp.generated.resources.wear_occupancy_percent
import pulsequery.composeapp.generated.resources.wear_open_beds
import pulsequery.composeapp.generated.resources.wearable_header

/** Theme color token applied to wear card surface. */
private val WEAR_CARD_SURFACE = Color(0xFF1A1A1A)
/** Theme color token applied to wear accent blue. */
private val WEAR_ACCENT_BLUE = Color(0xFF64B5F6)
/** Theme color token applied to wear header blue. */
private val WEAR_HEADER_BLUE = Color(0xFF90CAF9)
/** Theme color token applied to wear occupancy amber. */
private val WEAR_OCCUPANCY_AMBER = Color(0xFFFFB74D)
/** Theme color token applied to wear nominal green. */
private val WEAR_NOMINAL_GREEN = Color(0xFF81C784)
/** Theme color token applied to wear alert red. */
private val WEAR_ALERT_RED = Color(0xFFE57373)
/** Theme color token applied to wear alert card bg. */
private val WEAR_ALERT_CARD_BG = Color(0xFF241414)
/** Theme color token applied to wear alert dot red. */
private val WEAR_ALERT_DOT_RED = Color(0xFFE53935)
/** Theme color token applied to wear alert threshold pink. */
private val WEAR_ALERT_THRESHOLD_PINK = Color(0xFFEF9A9A)
/** Theme color token applied to wear exit button bg. */
private val WEAR_EXIT_BUTTON_BG = Color(0xFF263238)
/** Compile-time constant defining wear caption font sp (`11`). */
private const val WEAR_CAPTION_FONT_SP = 11
/** Compile-time constant defining wear occupancy font sp (`28`). */
private const val WEAR_OCCUPANCY_FONT_SP = 28
/** Compile-time constant defining wear subcaption font sp (`9`). */
private const val WEAR_SUBCAPTION_FONT_SP = 9

/**
 * Builds the accessibility content description for a wearable alert card.
 *
 * @param unitCategory Clinical unit category name.
 * @return Accessibility announcement string.
 */
internal fun buildWearAlertAccessibilityDescription(unitCategory: String): String {
    return "Alert: $unitCategory"
}

/**
 * Checks whether the wearable census state contains any active capacity alerts.
 *
 * @param alerts List of [AlertRuleResponse] items.
 * @return True if at least one alert rule is present.
 */
internal fun hasActiveWearAlerts(alerts: List<AlertRuleResponse>): Boolean {
    return alerts.isNotEmpty()
}

/**
 * Wearable companion screen optimized for round and compact smartwatches,
 * presenting hospital census metrics and high-priority bed capacity alerts.
 *
 * @param onExit Optional callback to exit wearable view mode.
 * @param viewModel Optional [WearCensusViewModel] instance for state orchestration.
 */
@Composable
@NonRestartableComposable
fun WearCensusScreen(
    onExit: () -> Unit = {},
    viewModel: WearCensusViewModel? = null
) {
    val coroutineScope = rememberCoroutineScope()
    val dependencies = LocalAppDependencies.current
    val vm = remember(viewModel, coroutineScope, dependencies) {
        viewModel ?: WearCensusViewModel(scope = coroutineScope, dependencies = dependencies)
    }

    val uiState by vm.state.collectAsState()
    val censusDesc = stringResource(
        Res.string.wear_census_summary_desc,
        uiState.occupancyPercent,
        uiState.openBeds
    )

    LaunchedEffect(vm) {
        vm.performLoadWearData()
    }

    Surface(
        color = Color.Black,
        modifier = Modifier.fillMaxSize()
    ) {
        WearCensusContent(
            uiState = uiState,
            censusDesc = censusDesc,
            onRefresh = { vm.loadWearData() },
            onExit = onExit
        )
    }
}

/**
 * Renders the scrollable wearable census and alert tiles inside [WearCensusScreen].
 *
 * @param uiState Current [WearCensusUiState].
 * @param censusDesc Localized accessibility description for the census summary card.
 * @param onRefresh Callback invoked when refreshing wearable data.
 * @param onExit Callback invoked to exit wearable view mode.
 */
@Composable
private fun WearCensusContent(
    uiState: WearCensusUiState,
    censusDesc: String,
    onRefresh: () -> Unit,
    onExit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        WearHeaderRow()

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = WEAR_CARD_SURFACE),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = censusDesc }
        ) {
            WearCensusSummaryBody(
                occupancyPercent = uiState.occupancyPercent,
                openBeds = uiState.openBeds
            )
        }

        WearAlertsHeaderRow(
            alertCount = uiState.alerts.size,
            onRefresh = onRefresh
        )

        when {
            uiState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(24.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    strokeWidth = 2.dp,
                    color = WEAR_ACCENT_BLUE
                )
            }
            uiState.errorMessage != null -> {
                Text(
                    text = uiState.errorMessage.asComposeString(),
                    fontSize = WEAR_CAPTION_FONT_SP.sp,
                    color = WEAR_ALERT_RED,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive }
                )
            }
            !hasActiveWearAlerts(uiState.alerts) -> {
                Text(
                    text = stringResource(Res.string.all_units_nominal),
                    fontSize = WEAR_CAPTION_FONT_SP.sp,
                    color = WEAR_NOMINAL_GREEN,
                    textAlign = TextAlign.Center
                )
            }
            else -> {
                uiState.alerts.forEach { alert ->
                    WearAlertCard(alert = alert)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onExit,
            colors = ButtonDefaults.buttonColors(containerColor = WEAR_EXIT_BUTTON_BG),
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Text(stringResource(Res.string.exit_button), fontSize = WEAR_CAPTION_FONT_SP.sp)
        }
    }
}

/**
 * Renders the top watch icon and title row for [WearCensusScreen].
 */
@Composable
private fun WearHeaderRow() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.padding(top = 8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Watch,
            contentDescription = stringResource(Res.string.wearable_header),
            tint = WEAR_ACCENT_BLUE,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = stringResource(Res.string.pulse_watch),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = WEAR_HEADER_BLUE,
            modifier = Modifier.semantics { heading() }
        )
    }
}

/**
 * Renders the occupancy percentage and open bed count inside the census card.
 *
 * @param occupancyPercent Current hospital occupancy percentage.
 * @param openBeds Current number of open beds.
 */
@Composable
private fun WearCensusSummaryBody(
    occupancyPercent: Int,
    openBeds: Int
) {
    Column(
        modifier = Modifier.padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(Res.string.hospital_census_upper),
            fontSize = 10.sp,
            color = Color.Gray,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.wear_occupancy_percent, occupancyPercent),
            fontSize = WEAR_OCCUPANCY_FONT_SP.sp,
            fontWeight = FontWeight.ExtraBold,
            color = WEAR_OCCUPANCY_AMBER
        )
        Text(
            stringResource(Res.string.wear_open_beds, openBeds),
            fontSize = WEAR_CAPTION_FONT_SP.sp,
            color = WEAR_NOMINAL_GREEN
        )
    }
}

/**
 * Renders the active alerts count label and 48.dp accessible refresh button row.
 *
 * @param alertCount Number of active alerts.
 * @param onRefresh Callback invoked when the refresh icon button is clicked.
 */
@Composable
@NonRestartableComposable
private fun WearAlertsHeaderRow(
    alertCount: Int,
    onRefresh: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Text(
            text = stringResource(Res.string.wear_active_alerts, alertCount),
            fontSize = 10.sp,
            color = WEAR_ALERT_RED,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        IconButton(
            onClick = onRefresh,
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = stringResource(Res.string.refresh_wear_data),
                tint = Color.Gray,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

/**
 * Compact alert card for smart watch displays.
 *
 * @param alert The [AlertRuleResponse] alerting configuration to display.
 */
@Composable
fun WearAlertCard(alert: AlertRuleResponse) {
    val alertDesc = buildWearAlertAccessibilityDescription(alert.unitCategory)
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = WEAR_ALERT_CARD_BG),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = alertDesc }
    ) {
        WearAlertCardBody(alert = alert)
    }
}

/**
 * Renders the interior row of [WearAlertCard].
 *
 * @param alert The [AlertRuleResponse] alerting configuration to display.
 */
@Composable
private fun WearAlertCardBody(alert: AlertRuleResponse) {
    Row(
        modifier = Modifier.padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(WEAR_ALERT_DOT_RED, CircleShape)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = alert.unitCategory,
                fontSize = WEAR_CAPTION_FONT_SP.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = stringResource(Res.string.wear_alert_threshold_label, alert.thresholdPercentage.toInt()),
                fontSize = WEAR_SUBCAPTION_FONT_SP.sp,
                color = WEAR_ALERT_THRESHOLD_PINK
            )
        }
    }
}

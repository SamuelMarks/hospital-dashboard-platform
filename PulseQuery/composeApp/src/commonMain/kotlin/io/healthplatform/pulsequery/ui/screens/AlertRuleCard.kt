/**
 * Card component and pure formatting helpers for displaying individual capacity alert rules.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.AlertRuleResponse
import io.healthplatform.pulsequery.api.models.AlertSeverity
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.delete_rule
import pulsequery.composeapp.generated.resources.edit_rule

/** Compile-time constant defining progress indicator width fraction (`0.6f`). */
private const val PROGRESS_INDICATOR_WIDTH_FRACTION = 0.6f

/**
 * Formats the threshold and severity summary line for an [AlertRuleResponse].
 *
 * @param rule Target alert rule response.
 * @return Formatted threshold and severity summary text.
 */
internal fun formatAlertRuleSummary(rule: AlertRuleResponse): String {
    val severity = rule.severity ?: AlertSeverity.WARNING
    return "Threshold: ${rule.thresholdPercentage}% • Severity: ${severity.name}"
}

/**
 * Converts a percentage occupancy threshold (`0.0..100.0`) into a normalized progress fraction (`0f..1f`).
 *
 * @param thresholdPercentage Threshold percentage value.
 * @return Normalized progress value clamped to `0f..1f`.
 */
internal fun calculateAlertRuleProgress(thresholdPercentage: Double): Float {
    return (thresholdPercentage / 100.0).toFloat().coerceIn(0f, 1f)
}

/**
 * Card rendering an individual clinical alert rule with 48.dp action touch targets.
 *
 * @param rule The alert rule data to display.
 * @param onEdit Callback triggered to open the edit dialog for this rule.
 * @param onDelete Callback triggered to remove the alert rule.
 */
@Composable
fun AlertRuleCard(
    rule: AlertRuleResponse,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        AlertRuleCardBody(
            rule = rule,
            onEdit = onEdit,
            onDelete = onDelete
        )
    }
}

/**
 * Renders the interior row of [AlertRuleCard].
 *
 * @param rule The alert rule data to display.
 * @param onEdit Callback triggered to open the edit dialog for this rule.
 * @param onDelete Callback triggered to remove the alert rule.
 */
@Composable
private fun AlertRuleCardBody(
    rule: AlertRuleResponse,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val progressValue = calculateAlertRuleProgress(rule.thresholdPercentage)
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = rule.unitCategory,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatAlertRuleSummary(rule),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progressValue },
                modifier = Modifier.fillMaxWidth(PROGRESS_INDICATOR_WIDTH_FRACTION)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onEdit,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = stringResource(Res.string.edit_rule),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = stringResource(Res.string.delete_rule),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

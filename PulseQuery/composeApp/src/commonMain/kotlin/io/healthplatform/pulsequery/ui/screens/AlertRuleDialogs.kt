/**
 * Edit modal dialog and shared form inputs for hospital capacity alert rules.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.AlertRuleResponse
import io.healthplatform.pulsequery.api.models.AlertSeverity
import io.healthplatform.pulsequery.di.LocalAppDependencies
import io.healthplatform.pulsequery.ui.components.asComposeString
import io.healthplatform.pulsequery.ui.screens.alertrules.AlertRulesViewModel
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.active_evaluation
import pulsequery.composeapp.generated.resources.edit_alert_rule
import pulsequery.composeapp.generated.resources.occupancy_threshold_pct
import pulsequery.composeapp.generated.resources.save_changes
import pulsequery.composeapp.generated.resources.severity
import pulsequery.composeapp.generated.resources.severity_critical
import pulsequery.composeapp.generated.resources.severity_info
import pulsequery.composeapp.generated.resources.severity_warning
import pulsequery.composeapp.generated.resources.unit_category

/**
 * Resolves the initial [AlertSeverity] for editing a rule, defaulting to [AlertSeverity.WARNING] when null.
 *
 * @param rule Target alert rule response.
 * @return Non-null [AlertSeverity].
 */
internal fun resolveInitialAlertSeverity(rule: AlertRuleResponse): AlertSeverity {
    return rule.severity ?: AlertSeverity.WARNING
}

/**
 * Resolves the initial active evaluation flag for editing a rule, defaulting to `true` when null.
 *
 * @param rule Target alert rule response.
 * @return Non-null active flag.
 */
internal fun resolveInitialAlertActive(rule: AlertRuleResponse): Boolean {
    return rule.isActive ?: true
}

/**
 * Dialog enabling clinicians to edit an existing capacity alert rule.
 *
 * @param rule The existing alert rule being modified.
 * @param onDismiss Invoked when the user cancels or closes the dialog.
 * @param onUpdated Invoked when the alert rule has been successfully updated on the backend.
 * @param viewModel Optional [AlertRulesViewModel] instance for state orchestration.
 */
@Composable
fun EditAlertRuleDialog(
    rule: AlertRuleResponse,
    onDismiss: () -> Unit,
    onUpdated: () -> Unit,
    viewModel: AlertRulesViewModel? = null
) {
    val scope = rememberCoroutineScope()
    val dependencies = LocalAppDependencies.current
    val vm = remember(viewModel, scope, dependencies) {
        viewModel ?: AlertRulesViewModel(scope = scope, dependencies = dependencies)
    }
    val uiState by vm.state.collectAsState()

    var unitCategory by remember(rule.id) { mutableStateOf(rule.unitCategory) }
    var thresholdText by remember(rule.id) { mutableStateOf(rule.thresholdPercentage.toString()) }
    var severity by remember(rule.id) { mutableStateOf(resolveInitialAlertSeverity(rule)) }
    var isActive by remember(rule.id) { mutableStateOf(resolveInitialAlertActive(rule)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(Res.string.edit_alert_rule),
                modifier = Modifier.semantics { heading() }
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AlertRuleTextFieldsSection(
                    unitCategory = unitCategory,
                    onUnitCategoryChange = { unitCategory = it },
                    thresholdText = thresholdText,
                    onThresholdTextChange = { thresholdText = it }
                )
                EditAlertRuleOptionsSection(
                    severity = severity,
                    onSeverityChange = { severity = it },
                    isActive = isActive,
                    onActiveChange = { isActive = it },
                    dialogError = uiState.dialogError?.asComposeString()
                )
            }
        },
        confirmButton = {
            AlertRuleConfirmButton(
                isSaving = uiState.isSaving,
                idleLabel = stringResource(Res.string.save_changes),
                onConfirm = {
                    vm.updateRule(
                        ruleId = rule.id,
                        unitCategory = unitCategory,
                        thresholdText = thresholdText,
                        severity = severity,
                        isActive = isActive,
                        onSuccess = onUpdated
                    )
                }
            )
        },
        dismissButton = {
            AlertRuleDialogDismissButton(isSaving = uiState.isSaving, onDismiss = onDismiss)
        }
    )
}

/**
 * Shared unit category and occupancy threshold text inputs for alert rule dialogs.
 *
 * @param unitCategory Current unit category text.
 * @param onUnitCategoryChange Callback when unit category text changes.
 * @param thresholdText Current threshold percentage text.
 * @param onThresholdTextChange Callback when threshold text changes.
 */
@Composable
internal fun AlertRuleTextFieldsSection(
    unitCategory: String,
    onUnitCategoryChange: (String) -> Unit,
    thresholdText: String,
    onThresholdTextChange: (String) -> Unit
) {
    OutlinedTextField(
        value = unitCategory,
        onValueChange = onUnitCategoryChange,
        label = { Text(stringResource(Res.string.unit_category)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = thresholdText,
        onValueChange = onThresholdTextChange,
        label = { Text(stringResource(Res.string.occupancy_threshold_pct)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

/**
 * Severity filter chips, active switch, and error display for [EditAlertRuleDialog].
 *
 * @param severity Selected [AlertSeverity].
 * @param onSeverityChange Callback when a severity chip is clicked.
 * @param isActive Whether active evaluation is enabled.
 * @param onActiveChange Callback when the active switch is toggled.
 * @param dialogError Optional localized validation or API error string.
 */
@Composable
@NonRestartableComposable
private fun EditAlertRuleOptionsSection(
    severity: AlertSeverity,
    onSeverityChange: (AlertSeverity) -> Unit,
    isActive: Boolean,
    onActiveChange: (Boolean) -> Unit,
    dialogError: String?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(Res.string.severity), style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            FilterChip(
                selected = severity == AlertSeverity.INFO,
                onClick = { onSeverityChange(AlertSeverity.INFO) },
                label = { Text(stringResource(Res.string.severity_info)) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            )
            FilterChip(
                selected = severity == AlertSeverity.WARNING,
                onClick = { onSeverityChange(AlertSeverity.WARNING) },
                label = { Text(stringResource(Res.string.severity_warning)) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            )
            FilterChip(
                selected = severity == AlertSeverity.CRITICAL,
                onClick = { onSeverityChange(AlertSeverity.CRITICAL) },
                label = { Text(stringResource(Res.string.severity_critical)) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            )
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(Res.string.active_evaluation), style = MaterialTheme.typography.bodyMedium)
        Switch(
            checked = isActive,
            onCheckedChange = onActiveChange,
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        )
    }
    dialogError?.let { err ->
        Text(
            text = err,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}

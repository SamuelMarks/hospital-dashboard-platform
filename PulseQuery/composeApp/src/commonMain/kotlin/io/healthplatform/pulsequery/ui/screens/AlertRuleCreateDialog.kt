/**
 * Create modal dialog and shared confirm/dismiss action buttons for hospital capacity alert rules.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.AlertSeverity
import io.healthplatform.pulsequery.di.LocalAppDependencies
import io.healthplatform.pulsequery.ui.components.asComposeString
import io.healthplatform.pulsequery.ui.screens.alertrules.AlertRulesViewModel
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.cancel
import pulsequery.composeapp.generated.resources.create_alert_rule
import pulsequery.composeapp.generated.resources.save
import pulsequery.composeapp.generated.resources.saving

/**
 * Dialog enabling clinicians to create a new capacity alert rule.
 *
 * @param onDismiss Invoked when the user cancels the dialog.
 * @param onCreated Invoked when the new rule is successfully saved.
 * @param viewModel Optional [AlertRulesViewModel] instance for state orchestration.
 */
@Composable
@NonRestartableComposable
fun CreateAlertRuleDialog(
    onDismiss: () -> Unit,
    onCreated: () -> Unit,
    viewModel: AlertRulesViewModel? = null
) {
    val scope = rememberCoroutineScope()
    val dependencies = LocalAppDependencies.current
    val vm = remember(viewModel, scope, dependencies) {
        viewModel ?: AlertRulesViewModel(scope = scope, dependencies = dependencies)
    }
    val uiState by vm.state.collectAsState()

    var unitCategory by remember { mutableStateOf("") }
    var thresholdText by remember { mutableStateOf("85") }
    val severity by remember { mutableStateOf(AlertSeverity.WARNING) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(Res.string.create_alert_rule),
                modifier = Modifier.semantics { heading() }
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AlertRuleTextFieldsSection(
                    unitCategory = unitCategory,
                    onUnitCategoryChange = { unitCategory = it },
                    thresholdText = thresholdText,
                    onThresholdTextChange = { thresholdText = it }
                )
                uiState.dialogError?.asComposeString()?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }
            }
        },
        confirmButton = {
            AlertRuleConfirmButton(
                isSaving = uiState.isSaving,
                idleLabel = stringResource(Res.string.save),
                onConfirm = {
                    vm.createRule(
                        unitCategory = unitCategory,
                        thresholdText = thresholdText,
                        severity = severity,
                        onSuccess = onCreated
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
 * Renders the primary confirm button for alert rule dialogs.
 *
 * @param isSaving Whether a save operation is in progress.
 * @param idleLabel Localized button label when not saving.
 * @param onConfirm Callback invoked when the button is clicked.
 */
@Composable
@NonRestartableComposable
internal fun AlertRuleConfirmButton(
    isSaving: Boolean,
    idleLabel: String,
    onConfirm: () -> Unit
) {
    val label = if (isSaving) stringResource(Res.string.saving) else idleLabel
    Button(
        onClick = onConfirm,
        enabled = !isSaving,
        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
    ) {
        Text(label)
    }
}

/**
 * Renders the cancel dismissal button for alert rule dialogs.
 *
 * @param isSaving Whether a save operation is in progress.
 * @param onDismiss Callback invoked when the button is clicked.
 */
@Composable
internal fun AlertRuleDialogDismissButton(
    isSaving: Boolean,
    onDismiss: () -> Unit
) {
    TextButton(
        onClick = onDismiss,
        enabled = !isSaving,
        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
    ) {
        Text(stringResource(Res.string.cancel))
    }
}

/**
 * Create-dashboard dialog, share-dashboard dialog, query-cart bottom sheet,
 * and edit-widget dialog hosts for [DashboardScreen].
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.DashboardResponse
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.ui.components.cart.QueryCartBottomSheet
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardShareDialog
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardViewModel
import io.healthplatform.pulsequery.ui.screens.dashboard.EditWidgetDialog
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.cancel
import pulsequery.composeapp.generated.resources.create
import pulsequery.composeapp.generated.resources.create_dashboard
import pulsequery.composeapp.generated.resources.dashboard_name
import pulsequery.composeapp.generated.resources.failed_to_create_dashboard
import pulsequery.composeapp.generated.resources.failed_to_load_dashboards

/**
 * Renders the Create Dashboard and Share Dashboard modal dialogs.
 *
 * @param vm Active [DashboardViewModel].
 * @param activeDashboard Active [DashboardResponse] or null.
 * @param showCreateDashboardDialog Whether the Create Dashboard dialog is visible.
 * @param showShareDialog Whether the Share Dashboard dialog is visible.
 * @param closeCallbacks Pair of `(onCloseCreateDialog, onCloseShareDialog)` callbacks.
 */
@Composable
internal fun DashboardModalDialogs(
    vm: DashboardViewModel,
    activeDashboard: DashboardResponse?,
    showCreateDashboardDialog: Boolean,
    showShareDialog: Boolean,
    closeCallbacks: Pair<() -> Unit, () -> Unit>
) {
    val errCreateDb = stringResource(Res.string.failed_to_create_dashboard, "")
    if (showCreateDashboardDialog) {
        CreateDashboardAlertDialog(
            onDismiss = closeCallbacks.first,
            onCreate = { newName ->
                submitCreateDashboardIfValid(newName, vm, errCreateDb)
                closeCallbacks.first()
            }
        )
    }

    if (showShareDialog && activeDashboard != null) {
        DashboardShareDialog(
            dashboardId = activeDashboard.id,
            onDismiss = closeCallbacks.second
        )
    }
}

/**
 * Renders the Query Cart bottom sheet and Edit Widget modal dialog.
 *
 * @param vm Active [DashboardViewModel].
 * @param activeDashboardId Active dashboard ID or null.
 * @param showCartSheet Whether the Query Cart bottom sheet is visible.
 * @param widgetToEdit Currently selected [WidgetResponse] for editing, or null.
 * @param closeCallbacks Pair of `(onCloseCartSheet, onDismissEditWidget)` callbacks.
 */
@Composable
internal fun DashboardCartAndWidgetDialogs(
    vm: DashboardViewModel,
    activeDashboardId: String?,
    showCartSheet: Boolean,
    widgetToEdit: WidgetResponse?,
    closeCallbacks: Pair<() -> Unit, () -> Unit>
) {
    val errLoadDb = stringResource(Res.string.failed_to_load_dashboards, "")
    if (showCartSheet) {
        QueryCartBottomSheet(
            activeDashboardId = activeDashboardId,
            onDismiss = closeCallbacks.first,
            onQueriesDeployed = { vm.loadDashboards(errLoadDb) }
        )
    }

    if (widgetToEdit != null) {
        EditWidgetDialog(
            widget = widgetToEdit,
            onDismiss = closeCallbacks.second,
            onWidgetUpdated = {
                closeCallbacks.second()
                vm.loadDashboards(errLoadDb)
            }
        )
    }
}

/**
 * Renders the dialog for creating a new dashboard.
 *
 * @param onDismiss Callback invoked when the dialog is dismissed or cancelled.
 * @param onCreate Callback invoked with the entered dashboard name when Create is clicked.
 */
@Composable
@NonRestartableComposable
private fun CreateDashboardAlertDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var newName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(Res.string.create_dashboard),
                modifier = Modifier.semantics { heading() }
            )
        },
        text = {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text(stringResource(Res.string.dashboard_name)) }
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(newName) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(stringResource(Res.string.create))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(stringResource(Res.string.cancel))
            }
        }
    )
}

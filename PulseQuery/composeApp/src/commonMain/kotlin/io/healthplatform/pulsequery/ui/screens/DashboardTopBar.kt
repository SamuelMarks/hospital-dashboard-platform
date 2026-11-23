/**
 * Top app bar, dashboard switcher dropdown, collaborator presence avatars,
 * and undo/redo/cart/share/delete action controls for [DashboardScreen].
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.DashboardResponse
import io.healthplatform.pulsequery.network.CollaboratorPresence
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardUiState
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardViewModel
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.create_new_dashboard
import pulsequery.composeapp.generated.resources.dashboards
import pulsequery.composeapp.generated.resources.delete_dashboard
import pulsequery.composeapp.generated.resources.failed_to_delete_dashboard
import pulsequery.composeapp.generated.resources.query_cart
import pulsequery.composeapp.generated.resources.redo
import pulsequery.composeapp.generated.resources.select_dashboard
import pulsequery.composeapp.generated.resources.share_dashboard
import pulsequery.composeapp.generated.resources.undo

/** Layout dimension constant specifying collaborator avatar size. */
private val COLLABORATOR_AVATAR_SIZE = 22.dp

/**
 * Renders the top app bar for [DashboardScreen].
 *
 * @param uiState Current [DashboardUiState].
 * @param vm Active [DashboardViewModel].
 * @param onOpenCreateDashboard Callback invoked to open the Create Dashboard dialog.
 * @param onOpenModal Callback invoked with `true` for Query Cart or `false` for Share Dashboard.
 * @param onExportFormat Callback invoked with `(dashboardId, format, fallbackError)` when an export item is clicked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DashboardTopBar(
    uiState: DashboardUiState,
    vm: DashboardViewModel,
    onOpenCreateDashboard: () -> Unit,
    onOpenModal: (Boolean) -> Unit,
    onExportFormat: (String, String, String) -> Unit
) {
    var showDashboardMenu by remember { mutableStateOf(false) }
    val activeDashboard = uiState.activeDashboard
    val dashboards = uiState.dashboards

    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = activeDashboard?.name ?: stringResource(Res.string.dashboards),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false).semantics { heading() }
                )
                if (dashboards.isNotEmpty()) {
                    IconButton(onClick = { showDashboardMenu = true }) {
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = stringResource(Res.string.select_dashboard)
                        )
                    }
                    DropdownMenu(
                        expanded = showDashboardMenu,
                        onDismissRequest = { showDashboardMenu = false }
                    ) {
                        dashboards.forEach { db ->
                            DropdownMenuItem(
                                text = { Text(db.name) },
                                onClick = {
                                    vm.selectDashboard(db)
                                    showDashboardMenu = false
                                }
                            )
                        }
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.create_new_dashboard)) },
                            onClick = {
                                showDashboardMenu = false
                                onOpenCreateDashboard()
                            }
                        )
                    }
                }
            }
        },
        actions = {
            DashboardTopBarActions(
                activeDashboard = activeDashboard,
                vm = vm,
                onOpenCart = { onOpenModal(true) },
                onOpenShare = { onOpenModal(false) },
                onExportFormat = onExportFormat
            )
        }
    )
}

/**
 * Renders the action icons and collaborator presence avatars inside [DashboardTopBar].
 *
 * @param activeDashboard Active [DashboardResponse] or null.
 * @param vm Active [DashboardViewModel] providing undo/redo, collaborators, cart count, and deletion.
 * @param onOpenCart Callback invoked when Query Cart is clicked.
 * @param onOpenShare Callback invoked when Share Dashboard is clicked.
 * @param onExportFormat Callback invoked with `(dashboardId, format, fallbackError)` when an export item is clicked.
 */
@Composable
internal fun DashboardTopBarActions(
    activeDashboard: DashboardResponse?,
    vm: DashboardViewModel,
    onOpenCart: () -> Unit,
    onOpenShare: () -> Unit,
    onExportFormat: (String, String, String) -> Unit
) {
    if (activeDashboard == null) return

    val collaborators by vm.collaborators.collectAsState()
    val cartItems by vm.cartItems.collectAsState()
    val canUndo by vm.undoRedoManager.canUndo.collectAsState()
    val canRedo by vm.undoRedoManager.canRedo.collectAsState()
    val errDeleteDb = stringResource(Res.string.failed_to_delete_dashboard, "")

    if (collaborators.isNotEmpty()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(end = 4.dp)
        ) {
            collaborators.take(3).forEach { user ->
                CollaboratorPresenceAvatar(user = user)
            }
        }
    }
    IconButton(
        onClick = { vm.undo() },
        enabled = canUndo
    ) {
        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = stringResource(Res.string.undo))
    }
    IconButton(
        onClick = { vm.redo() },
        enabled = canRedo
    ) {
        Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = stringResource(Res.string.redo))
    }
    IconButton(onClick = onOpenCart) {
        BadgedBox(
            badge = {
                if (cartItems.isNotEmpty()) {
                    Badge { Text(cartItems.size.toString()) }
                }
            }
        ) {
            Icon(Icons.AutoMirrored.Filled.List, contentDescription = stringResource(Res.string.query_cart))
        }
    }
    IconButton(onClick = onOpenShare) {
        Icon(Icons.Filled.Share, contentDescription = stringResource(Res.string.share_dashboard))
    }
    DashboardExportDropdownButton(
        dashboardId = activeDashboard.id,
        onExportFormat = onExportFormat
    )
    IconButton(onClick = { vm.deleteDashboard(activeDashboard.id, errDeleteDb) }) {
        Icon(Icons.Default.Delete, contentDescription = stringResource(Res.string.delete_dashboard))
    }
}

/**
 * Renders a circular collaborator avatar badge inside [DashboardTopBarActions].
 *
 * @param user Collaborator presence entry.
 */
@Composable
internal fun CollaboratorPresenceAvatar(user: CollaboratorPresence) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(COLLABORATOR_AVATAR_SIZE)
    ) {
        CollaboratorAvatarInitial(email = user.email)
    }
}

/**
 * Renders the centered uppercase initial inside [CollaboratorPresenceAvatar].
 *
 * @param email Collaborator email address.
 */
@Composable
private fun CollaboratorAvatarInitial(email: String) {
    Box(contentAlignment = Alignment.Center) {
        Text(
            text = email.take(1).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

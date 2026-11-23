/**
 * Component for rendering the DashboardScreen.
 * Provides the main user interface for this screen with full multi-modal widget lifecycle,
 * reordering, global filtering, undo/redo, and collaboration delegated to [DashboardViewModel].
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.DashboardResponse
import io.healthplatform.pulsequery.api.models.SystemHealthResponse
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.di.AppDependencies
import io.healthplatform.pulsequery.di.LocalAppDependencies
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.add_widget
import pulsequery.composeapp.generated.resources.failed_to_load_dashboards

/**
 * Resolves the active [DashboardViewModel], returning [viewModel] when provided or creating a scoped instance.
 *
 * @param viewModel Optional caller-supplied [DashboardViewModel].
 * @param scope CoroutineScope used when constructing a default [DashboardViewModel].
 * @param dependencies Active [AppDependencies] container provided via composition.
 * @return Active [DashboardViewModel] instance.
 */
internal fun resolveDashboardViewModel(
    viewModel: DashboardViewModel?,
    scope: CoroutineScope,
    dependencies: AppDependencies
): DashboardViewModel {
    return viewModel ?: DashboardViewModel(scope = scope, dependencies = dependencies)
}

/**
 * Resolves the diagnostic database error message from [SystemHealthResponse], falling back to [defaultError].
 *
 * @param healthState Optional system health payload.
 * @param defaultError Localized fallback error string.
 * @return Specific database error string or [defaultError].
 */
internal fun resolveDashboardDatabaseErrorMessage(
    healthState: SystemHealthResponse?,
    defaultError: String
): String {
    if (healthState == null) return defaultError
    return healthState.duckdb.error ?: healthState.postgres.error ?: defaultError
}

/**
 * Invokes [onAddWidget] with [dashboardId] when the callback is non-null.
 *
 * @param onAddWidget Optional callback for navigating to the widget creation wizard.
 * @param dashboardId Active dashboard ID.
 */
internal fun invokeAddWidgetCallback(
    onAddWidget: ((String) -> Unit)?,
    dashboardId: String
) {
    if (onAddWidget != null) {
        onAddWidget(dashboardId)
    }
}

/**
 * Submits a dashboard creation request to [vm] when [newName] is non-blank.
 *
 * @param newName Candidate dashboard name.
 * @param vm Target [DashboardViewModel].
 * @param errorPrefix Localized error message prefix.
 */
internal fun submitCreateDashboardIfValid(
    newName: String,
    vm: DashboardViewModel,
    errorPrefix: String
) {
    if (newName.isNotBlank()) {
        vm.createDashboard(newName, errorPrefix)
    }
}

/**
 * Main application dashboard screen delegating all state and network operations to [DashboardViewModel].
 *
 * @param onAddWidget Optional callback invoked with the active dashboard ID to navigate to the widget creation wizard.
 * @param viewModel Optional [DashboardViewModel] instance for state orchestration.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onAddWidget: ((String) -> Unit)? = null,
    viewModel: DashboardViewModel? = null
) {
    val coroutineScope = rememberCoroutineScope()
    val dependencies = LocalAppDependencies.current
    val vm = remember(viewModel, coroutineScope, dependencies) {
        resolveDashboardViewModel(viewModel, coroutineScope, dependencies)
    }

    val uiState by vm.state.collectAsState()
    var showShareDialog by remember { mutableStateOf(false) }
    var showCreateDashboardDialog by remember { mutableStateOf(false) }
    var showCartSheet by remember { mutableStateOf(false) }
    var widgetToEdit by remember { mutableStateOf<WidgetResponse?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val errLoadDb = stringResource(Res.string.failed_to_load_dashboards, "")

    DisposableEffect(vm) {
        onDispose { vm.onCleared() }
    }

    LaunchedEffect(vm) {
        vm.observeRemoteWidgetUpdates()
    }

    LaunchedEffect(vm) {
        vm.performLoadDashboards(errLoadDb)
    }

    val launchExport: (String, String, String) -> Unit = { dashId, fmt, fallbackErr ->
        coroutineScope.launch {
            val msg = performDashboardExportAction(dashId, fmt, fallbackErr, dependencies)
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        },
        topBar = {
            DashboardTopBar(
                uiState = uiState,
                vm = vm,
                onOpenCreateDashboard = { showCreateDashboardDialog = true },
                onOpenModal = { isCart ->
                    if (isCart) showCartSheet = true else showShareDialog = true
                },
                onExportFormat = launchExport
            )
        },
        floatingActionButton = {
            DashboardAddWidgetFab(
                activeDashboard = uiState.activeDashboard,
                onAddWidget = onAddWidget
            )
        }
    ) { paddingValues ->
        DashboardScreenBody(
            uiState = uiState,
            vm = vm,
            paddingValues = paddingValues,
            onEditWidget = { widgetToEdit = it },
            creationActions = ({ showCreateDashboardDialog = true }) to onAddWidget
        )
    }

    DashboardModalDialogs(
        vm = vm,
        activeDashboard = uiState.activeDashboard,
        showCreateDashboardDialog = showCreateDashboardDialog,
        showShareDialog = showShareDialog,
        closeCallbacks = ({ showCreateDashboardDialog = false }) to ({ showShareDialog = false })
    )

    DashboardCartAndWidgetDialogs(
        vm = vm,
        activeDashboardId = uiState.activeDashboard?.id,
        showCartSheet = showCartSheet,
        widgetToEdit = widgetToEdit,
        closeCallbacks = ({ showCartSheet = false }) to ({ widgetToEdit = null })
    )
}

/**
 * Renders the Add Widget floating action button when an active dashboard is present.
 *
 * @param activeDashboard Active [DashboardResponse] or null.
 * @param onAddWidget Optional callback invoked with the active dashboard ID.
 */
@Composable
private fun DashboardAddWidgetFab(
    activeDashboard: DashboardResponse?,
    onAddWidget: ((String) -> Unit)?
) {
    if (activeDashboard != null) {
        val addWidgetDesc = stringResource(Res.string.add_widget)
        FloatingActionButton(
            onClick = { invokeAddWidgetCallback(onAddWidget, activeDashboard.id) },
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .semantics { contentDescription = addWidgetDesc }
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
        }
    }
}

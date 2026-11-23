/**
 * Responsive dashboard widget grid, global filter ribbon integration, and offline snapshot banner.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.DashboardResponse
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.di.LocalAppDependencies
import io.healthplatform.pulsequery.ui.components.DatabaseErrorCard
import io.healthplatform.pulsequery.ui.components.FilterRibbon
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardUiState
import io.healthplatform.pulsequery.ui.screens.dashboard.DashboardViewModel
import io.healthplatform.pulsequery.ui.screens.dashboard.WidgetRenderState
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.database_default_error
import pulsequery.composeapp.generated.resources.database_misconfiguration
import pulsequery.composeapp.generated.resources.failed_to_delete_widget
import pulsequery.composeapp.generated.resources.failed_to_load_dashboards
import pulsequery.composeapp.generated.resources.offline_snapshot_mode

/** Layout dimension constant specifying adaptive grid min column width. */
private val ADAPTIVE_GRID_MIN_COLUMN_WIDTH = 300.dp

/**
 * Immutable presentation model bundling a [WidgetResponse], its [WidgetRenderState], and callbacks
 * for rendering inside [LazyVerticalGrid] without capturing outer scope state in the grid item lambda.
 *
 * @property widget Target [WidgetResponse].
 * @property renderState Parsed [WidgetRenderState].
 * @property canMoveUp Whether the widget can move earlier in display order.
 * @property canMoveDown Whether the widget can move later in display order.
 * @property onMoveUp Callback to move the widget up.
 * @property onMoveDown Callback to move the widget down.
 * @property onEdit Callback to open the edit dialog for the widget.
 * @property onDelete Callback to delete the widget.
 * @property onExecuteNaturalText Callback to execute natural text or SQL for the widget.
 */
internal data class DashboardGridWidgetItemModel(
    val widget: WidgetResponse,
    val renderState: WidgetRenderState,
    val canMoveUp: Boolean,
    val canMoveDown: Boolean,
    val onMoveUp: () -> Unit,
    val onMoveDown: () -> Unit,
    val onEdit: () -> Unit,
    val onDelete: () -> Unit,
    val onExecuteNaturalText: (String) -> Unit
)

/**
 * Maps an ordered list of [WidgetResponse] models into [DashboardGridWidgetItemModel] items for [LazyVerticalGrid].
 *
 * @param widgetDataMap Map of widget IDs to [WidgetRenderState].
 * @param onReorderWidget Callback invoked with `(fromIndex, toIndex)`.
 * @param onEditWidget Callback invoked to edit a widget.
 * @param onDeleteWidget Callback invoked to delete a widget.
 * @param onExecuteWidgetNaturalText Callback invoked with `(widgetId, text)`.
 * @return Ordered list of [DashboardGridWidgetItemModel] instances.
 */
internal fun List<WidgetResponse>.toDashboardGridWidgetItems(
    widgetDataMap: Map<String, WidgetRenderState>,
    onReorderWidget: (Int, Int) -> Unit,
    onEditWidget: (WidgetResponse) -> Unit,
    onDeleteWidget: (WidgetResponse) -> Unit,
    onExecuteWidgetNaturalText: (String, String) -> Unit
): List<DashboardGridWidgetItemModel> {
    return mapIndexed { index, widget ->
        DashboardGridWidgetItemModel(
            widget = widget,
            renderState = resolveWidgetRenderState(widgetDataMap, widget.id),
            canMoveUp = index > 0,
            canMoveDown = index < size - 1,
            onMoveUp = { onReorderWidget(index, index - 1) },
            onMoveDown = { onReorderWidget(index, index + 1) },
            onEdit = { onEditWidget(widget) },
            onDelete = { onDeleteWidget(widget) },
            onExecuteNaturalText = { text -> onExecuteWidgetNaturalText(widget.id, text) }
        )
    }
}

/**
 * Renders the main body of [DashboardScreen].
 *
 * @param uiState Current [DashboardUiState].
 * @param vm Active [DashboardViewModel].
 * @param paddingValues Scaffold inner padding.
 * @param onEditWidget Callback invoked to edit a widget.
 * @param creationActions Pair of `(onOpenCreateDashboard, onAddWidget)` callbacks.
 */
@Composable
internal fun DashboardScreenBody(
    uiState: DashboardUiState,
    vm: DashboardViewModel,
    paddingValues: PaddingValues,
    onEditWidget: (WidgetResponse) -> Unit,
    creationActions: Pair<() -> Unit, ((String) -> Unit)?>
) {
    val onOpenCreateDashboard = creationActions.first
    val onAddWidget = creationActions.second
    val dependencies = LocalAppDependencies.current
    val isDatabaseHealthy by dependencies.networkHealthRepository.isDatabaseHealthy.collectAsState()
    val healthState by dependencies.networkHealthRepository.healthState.collectAsState()
    val errLoadDb = stringResource(Res.string.failed_to_load_dashboards, "")
    val activeDashboard = uiState.activeDashboard
    val currentError = uiState.errorMessage

    Box(
        modifier = Modifier.fillMaxSize().padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        when {
            uiState.isLoading -> DashboardLoadingView()
            !isDatabaseHealthy -> {
                val dbMsg = resolveDashboardDatabaseErrorMessage(
                    healthState = healthState,
                    defaultError = stringResource(Res.string.database_default_error)
                )
                DatabaseErrorCard(
                    title = stringResource(Res.string.database_misconfiguration),
                    message = dbMsg,
                    onRetry = { vm.retryHealthAndLoad() },
                    modifier = Modifier.padding(16.dp)
                )
            }
            currentError != null -> {
                DashboardErrorView(
                    currentError = currentError,
                    onRetryLoadDashboards = { vm.loadDashboards(errLoadDb) }
                )
            }
            uiState.dashboards.isEmpty() -> {
                DashboardNoDashboardsView(onOpenCreateDashboard = onOpenCreateDashboard)
            }
            activeDashboard != null -> {
                DashboardActiveWorkspaceContent(
                    activeDashboard = activeDashboard,
                    uiState = uiState,
                    vm = vm,
                    onEditWidget = onEditWidget,
                    onAddWidget = onAddWidget
                )
            }
        }
    }
}

/**
 * Renders the global [FilterRibbon], optional offline banner, and widget grid or empty state.
 *
 * @param activeDashboard Active [DashboardResponse].
 * @param uiState Current [DashboardUiState].
 * @param vm Active [DashboardViewModel].
 * @param onEditWidget Callback invoked to edit a widget.
 * @param onAddWidget Optional callback invoked to add a widget.
 */
@Composable
private fun DashboardActiveWorkspaceContent(
    activeDashboard: DashboardResponse,
    uiState: DashboardUiState,
    vm: DashboardViewModel,
    onEditWidget: (WidgetResponse) -> Unit,
    onAddWidget: ((String) -> Unit)?
) {
    val widgets = activeDashboard.widgets ?: emptyList()
    val errDeleteWidget = stringResource(Res.string.failed_to_delete_widget, "")

    Column(modifier = Modifier.fillMaxSize()) {
        FilterRibbon(
            activeDepartment = uiState.filterDepartment,
            activeTimeRange = uiState.filterTimeRange,
            onFiltersChanged = { dept, tr -> vm.updateFilters(dept, tr) },
            onResetFilters = { vm.resetFilters() }
        )

        if (uiState.isOfflineSnapshot) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            ) {
                Text(
                    text = stringResource(Res.string.offline_snapshot_mode),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        if (widgets.isEmpty()) {
            DashboardEmptyWidgetsView(
                onAddWidget = { invokeAddWidgetCallback(onAddWidget, activeDashboard.id) }
            )
        } else {
            val gridItems = widgets.toDashboardGridWidgetItems(
                widgetDataMap = uiState.widgetDataMap,
                onReorderWidget = { fromIdx, toIdx -> vm.reorderWidget(fromIdx, toIdx) },
                onEditWidget = onEditWidget,
                onDeleteWidget = { vm.deleteWidgetWithUndo(it, errDeleteWidget) },
                onExecuteWidgetNaturalText = { wid, text -> vm.executeWidgetNaturalText(wid, text) }
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = ADAPTIVE_GRID_MIN_COLUMN_WIDTH),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize().testTag("dashboard_grid")
            ) {
                items(gridItems) { item ->
                    DashboardGridWidgetCardItem(item = item)
                }
                item {
                    DashboardTrailingAddWidgetCtaSection(
                        showCta = widgets.size < 2,
                        onAddWidget = { invokeAddWidgetCallback(onAddWidget, activeDashboard.id) }
                    )
                }
            }
        }
    }
}

/**
 * Renders a single [DashboardGridWidgetItemModel] inside [LazyVerticalGrid].
 *
 * @param item Bundled widget item model.
 */
@Composable
private fun DashboardGridWidgetCardItem(item: DashboardGridWidgetItemModel) {
    WidgetElevatedCard(
        widget = item.widget,
        renderState = item.renderState,
        canMoveUp = item.canMoveUp,
        canMoveDown = item.canMoveDown,
        onMoveUp = item.onMoveUp,
        onMoveDown = item.onMoveDown,
        onEdit = item.onEdit,
        onDelete = item.onDelete,
        onExecuteNaturalText = item.onExecuteNaturalText
    )
}

/**
 * Renders the trailing [AddWidgetPromptCard] inside the dashboard grid when fewer than 2 widgets exist.
 *
 * @param showCta Whether the CTA card should be shown.
 * @param onAddWidget Callback invoked when the user clicks to add a widget.
 */
@Composable
@NonRestartableComposable
private fun DashboardTrailingAddWidgetCtaSection(
    showCta: Boolean,
    onAddWidget: () -> Unit
) {
    if (showCta) {
        AddWidgetPromptCard(onAddWidget = onAddWidget)
    }
}

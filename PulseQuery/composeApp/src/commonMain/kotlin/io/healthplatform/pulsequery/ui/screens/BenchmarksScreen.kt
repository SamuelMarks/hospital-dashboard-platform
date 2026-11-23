/**
 * Benchmarks Screen module for displaying SQL and MPAX evaluation benchmarks,
 * delegating state and API calls to [BenchmarksViewModel].
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.di.LocalAppDependencies
import io.healthplatform.pulsequery.ui.screens.benchmarks.BenchmarksViewModel
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.ai_optimization_benchmarks
import pulsequery.composeapp.generated.resources.benchmark_service_label
import pulsequery.composeapp.generated.resources.benchmark_tab_mpax
import pulsequery.composeapp.generated.resources.benchmark_tab_sql
import pulsequery.composeapp.generated.resources.no_mpax_benchmarks
import pulsequery.composeapp.generated.resources.no_sql_benchmarks
import pulsequery.composeapp.generated.resources.refresh_benchmarks
import pulsequery.composeapp.generated.resources.retry
import pulsequery.composeapp.generated.resources.simulate_in_arena
import pulsequery.composeapp.generated.resources.unknown_error
import io.healthplatform.pulsequery.ui.screens.benchmarks.BenchmarksUiState as ViewModelBenchmarksUiState
import io.healthplatform.pulsequery.ui.screens.benchmarks.MpaxBenchmarkItem as ViewModelMpaxBenchmarkItem
import io.healthplatform.pulsequery.ui.screens.benchmarks.SqlBenchmarkItem as ViewModelSqlBenchmarkItem

/**
 * Re-exported [ViewModelSqlBenchmarkItem] typealias preserving package compatibility for callers and tests.
 */
typealias SqlBenchmarkItem = ViewModelSqlBenchmarkItem

/**
 * Re-exported [ViewModelSqlBenchmarkItem] scenario typealias preserving package compatibility for callers and tests.
 */
typealias SqlBenchmarkScenario = ViewModelSqlBenchmarkItem

/**
 * Re-exported [ViewModelMpaxBenchmarkItem] typealias preserving package compatibility for callers and tests.
 */
typealias MpaxBenchmarkItem = ViewModelMpaxBenchmarkItem

/**
 * Re-exported [ViewModelMpaxBenchmarkItem] scenario typealias preserving package compatibility for callers and tests.
 */
typealias MpaxBenchmarkScenario = ViewModelMpaxBenchmarkItem

/**
 * Re-exported [ViewModelBenchmarksUiState] typealias preserving package compatibility for callers and tests.
 */
typealias BenchmarksUiState = ViewModelBenchmarksUiState

/**
 * Determines whether [BenchmarksScreen] should automatically trigger an initial benchmark load on mount.
 *
 * @param initialState Optional pre-populated state override.
 * @param viewModel Optional injected [BenchmarksViewModel].
 * @return True if no explicit state or ViewModel was supplied.
 */
internal fun shouldAutoLoadBenchmarks(
    initialState: BenchmarksUiState?,
    viewModel: BenchmarksViewModel?
): Boolean {
    return initialState == null && viewModel == null
}

/**
 * Resolves the prompt text passed to the MPAX Arena simulator, preferring the scenario description when non-blank.
 *
 * @param item Target [MpaxBenchmarkItem].
 * @return Non-blank prompt string.
 */
internal fun resolveMpaxSimulationPrompt(item: MpaxBenchmarkItem): String {
    return item.description.ifBlank { item.title }
}

/**
 * Resolves the display error message for [BenchmarksScreen], falling back to [fallbackError] when null.
 *
 * @param errorMessage Optional error message from [BenchmarksUiState].
 * @param fallbackError Localized fallback error string.
 * @return Non-null display error message.
 */
internal fun resolveBenchmarksErrorMessage(errorMessage: String?, fallbackError: String): String {
    return errorMessage ?: fallbackError
}

/**
 * Screen rendering golden evaluation benchmarks for SQL generation and MPAX optimization.
 *
 * @param modifier Optional layout modifier.
 * @param initialState Optional initial [BenchmarksUiState] (useful for deterministic state testing and previews).
 * @param onSimulateMpax Callback invoked with scenario prompt to launch MPAX arena.
 * @param viewModel Optional [BenchmarksViewModel] instance for state orchestration.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
@NonRestartableComposable
fun BenchmarksScreen(
    modifier: Modifier = Modifier,
    initialState: BenchmarksUiState? = null,
    onSimulateMpax: ((String) -> Unit)? = null,
    viewModel: BenchmarksViewModel? = null
) {
    val resolvedSimulate = onSimulateMpax ?: {}
    val coroutineScope = rememberCoroutineScope()
    val dependencies = LocalAppDependencies.current
    val vm = remember(viewModel, initialState, coroutineScope, dependencies) {
        viewModel ?: BenchmarksViewModel(
            scope = coroutineScope,
            dependencies = dependencies,
            initialState = initialState ?: BenchmarksUiState(isLoading = true)
        )
    }

    val uiState by vm.state.collectAsState()

    if (shouldAutoLoadBenchmarks(initialState, viewModel)) {
        LaunchedEffect(vm) {
            vm.performLoadBenchmarks()
        }
    }

    Scaffold(
        topBar = {
            BenchmarksTopBar(onRefresh = { vm.loadBenchmarks() })
        },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        BenchmarksScreenBody(
            uiState = uiState,
            paddingValues = padding,
            onSelectTab = { vm.selectTab(it) },
            onRetry = { vm.loadBenchmarks() },
            onSimulateMpax = resolvedSimulate
        )
    }
}

/**
 * Renders the top app bar for [BenchmarksScreen].
 *
 * @param onRefresh Callback invoked when the Refresh icon button is clicked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
@NonRestartableComposable
private fun BenchmarksTopBar(onRefresh: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                stringResource(Res.string.ai_optimization_benchmarks),
                modifier = Modifier.semantics { heading() }
            )
        },
        actions = {
            IconButton(onClick = onRefresh) {
                Icon(
                    Icons.Filled.Refresh,
                    contentDescription = stringResource(Res.string.refresh_benchmarks)
                )
            }
        }
    )
}

/**
 * Renders the tab bar and content area for [BenchmarksScreen].
 *
 * @param uiState Current [BenchmarksUiState].
 * @param paddingValues Scaffold inner padding.
 * @param onSelectTab Callback invoked when a tab index is selected.
 * @param onRetry Callback invoked when retrying after an error.
 * @param onSimulateMpax Callback invoked to launch an MPAX scenario in the arena.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BenchmarksScreenBody(
    uiState: BenchmarksUiState,
    paddingValues: PaddingValues,
    onSelectTab: (Int) -> Unit,
    onRetry: () -> Unit,
    onSimulateMpax: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        PrimaryTabRow(selectedTabIndex = uiState.selectedTabIndex) {
            BenchmarksTabRowContent(
                selectedTabIndex = uiState.selectedTabIndex,
                sqlCount = uiState.sqlBenchmarks.size,
                mpaxCount = uiState.mpaxBenchmarks.size,
                onSelectTab = onSelectTab
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator()
                }
                uiState.errorMessage != null -> {
                    val errMsg = resolveBenchmarksErrorMessage(
                        errorMessage = uiState.errorMessage,
                        fallbackError = stringResource(Res.string.unknown_error)
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive }
                    ) {
                        Text(
                            text = errMsg,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = onRetry) {
                            Text(stringResource(Res.string.retry))
                        }
                    }
                }
                uiState.selectedTabIndex == 0 -> {
                    if (uiState.sqlBenchmarks.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.no_sql_benchmarks),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.sqlBenchmarks) { item ->
                                SqlBenchmarkCard(item = item)
                            }
                        }
                    }
                }
                else -> {
                    if (uiState.mpaxBenchmarks.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.no_mpax_benchmarks),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.mpaxBenchmarks) { item ->
                                MpaxBenchmarkCard(
                                    item = item,
                                    onSimulateMpax = onSimulateMpax
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Renders the SQL and MPAX tabs inside the [PrimaryTabRow].
 *
 * @param selectedTabIndex Active tab index (`0` for SQL, `1` for MPAX).
 * @param sqlCount Total number of SQL benchmark items.
 * @param mpaxCount Total number of MPAX benchmark items.
 * @param onSelectTab Callback invoked when a tab is clicked.
 */
@Composable
@NonRestartableComposable
private fun BenchmarksTabRowContent(
    selectedTabIndex: Int,
    sqlCount: Int,
    mpaxCount: Int,
    onSelectTab: (Int) -> Unit
) {
    Tab(
        selected = selectedTabIndex == 0,
        onClick = { onSelectTab(0) },
        text = { Text(stringResource(Res.string.benchmark_tab_sql, sqlCount)) },
        modifier = Modifier.testTag("tab-sql")
    )
    Tab(
        selected = selectedTabIndex == 1,
        onClick = { onSelectTab(1) },
        text = { Text(stringResource(Res.string.benchmark_tab_mpax, mpaxCount)) },
        modifier = Modifier.testTag("tab-mpax")
    )
}

/**
 * Card displaying an individual SQL benchmark item with theme, question, and SQL snippet.
 *
 * @param item The SQL benchmark item to render.
 * @param modifier Optional modifier for the card container.
 */
@Composable
fun SqlBenchmarkCard(
    item: SqlBenchmarkItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        SqlBenchmarkCardBody(item = item)
    }
}

/**
 * Renders the interior content of [SqlBenchmarkCard].
 *
 * @param item The SQL benchmark item to render.
 */
@Composable
private fun SqlBenchmarkCardBody(item: SqlBenchmarkItem) {
    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.theme,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() }
            )
            AssistChip(
                onClick = {},
                label = { Text(item.difficulty) }
            )
        }
        if (item.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (item.sql.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(12.dp)
            ) {
                Text(
                    text = item.sql,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * Card displaying an individual MPAX linear programming benchmark item.
 *
 * @param item The MPAX benchmark item to render.
 * @param modifier Optional modifier for the card container.
 * @param onSimulateMpax Callback when launching scenario into MPAX arena.
 */
@Composable
@NonRestartableComposable
fun MpaxBenchmarkCard(
    item: MpaxBenchmarkItem,
    modifier: Modifier = Modifier,
    onSimulateMpax: ((String) -> Unit)? = null
) {
    val resolvedSimulate = onSimulateMpax ?: {}
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        MpaxBenchmarkCardBody(
            item = item,
            onSimulateMpax = resolvedSimulate
        )
    }
}

/**
 * Renders the interior content of [MpaxBenchmarkCard].
 *
 * @param item The MPAX benchmark item to render.
 * @param onSimulateMpax Callback when launching scenario into MPAX arena.
 */
@Composable
@NonRestartableComposable
private fun MpaxBenchmarkCardBody(
    item: MpaxBenchmarkItem,
    onSimulateMpax: (String) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() }
            )
            AssistChip(
                onClick = {},
                label = { Text(item.difficulty) }
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.benchmark_service_label, item.targetService),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        if (item.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = { onSimulateMpax(resolveMpaxSimulationPrompt(item)) },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(stringResource(Res.string.simulate_in_arena))
        }
    }
}

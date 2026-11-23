/**
 * Component for rendering the AlertRulesScreen in Compose Multiplatform.
 * Provides administrators and clinical analysts with capabilities to review
 * and configure hospital capacity alerting thresholds, delegating state and API calls
 * to [AlertRulesViewModel].
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import io.healthplatform.pulsequery.di.LocalAppDependencies
import io.healthplatform.pulsequery.ui.components.asComposeString
import io.healthplatform.pulsequery.ui.screens.alertrules.AlertRulesUiState
import io.healthplatform.pulsequery.ui.screens.alertrules.AlertRulesViewModel
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.add_rule
import pulsequery.composeapp.generated.resources.alert_rules
import pulsequery.composeapp.generated.resources.configured_occupancy_thresholds
import pulsequery.composeapp.generated.resources.create_rule
import pulsequery.composeapp.generated.resources.no_alert_rules_configured
import pulsequery.composeapp.generated.resources.refresh_rules
import pulsequery.composeapp.generated.resources.retry

/**
 * Screen displaying and managing clinical alert rules for hospital occupancy.
 *
 * @param viewModel Optional [AlertRulesViewModel] instance for state orchestration.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertRulesScreen(
    viewModel: AlertRulesViewModel? = null
) {
    val scope = rememberCoroutineScope()
    val dependencies = LocalAppDependencies.current
    val vm = remember(viewModel, scope, dependencies) {
        viewModel ?: AlertRulesViewModel(scope = scope, dependencies = dependencies)
    }

    val uiState by vm.state.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var ruleToEdit by remember { mutableStateOf<AlertRuleResponse?>(null) }

    LaunchedEffect(vm) {
        vm.performLoadRules()
    }

    Scaffold(
        topBar = {
            AlertRulesTopBar(
                onRefresh = { vm.loadRules() },
                onAddRule = {
                    vm.clearDialogError()
                    showCreateDialog = true
                }
            )
        }
    ) { padding ->
        AlertRulesBody(
            uiState = uiState,
            paddingValues = padding,
            viewModel = vm,
            onOpenCreateDialog = {
                vm.clearDialogError()
                showCreateDialog = true
            },
            onEditRule = { rule ->
                vm.clearDialogError()
                ruleToEdit = rule
            }
        )
    }

    if (showCreateDialog) {
        CreateAlertRuleDialog(
            onDismiss = { showCreateDialog = false },
            onCreated = { showCreateDialog = false },
            viewModel = vm
        )
    }

    ruleToEdit?.let { targetRule ->
        EditAlertRuleDialog(
            rule = targetRule,
            onDismiss = { ruleToEdit = null },
            onUpdated = { ruleToEdit = null },
            viewModel = vm
        )
    }
}

/**
 * Renders the top app bar for [AlertRulesScreen] with WCAG 48.dp touch targets and heading semantics.
 *
 * @param onRefresh Callback invoked when the refresh icon button is clicked.
 * @param onAddRule Callback invoked when the add rule icon button is clicked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
@NonRestartableComposable
private fun AlertRulesTopBar(
    onRefresh: () -> Unit,
    onAddRule: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(Res.string.alert_rules),
                modifier = Modifier.semantics { heading() }
            )
        },
        actions = {
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = stringResource(Res.string.refresh_rules))
            }
            IconButton(
                onClick = onAddRule,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(Res.string.add_rule))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

/**
 * Renders the main body states (loading, error, empty, or rules list) for [AlertRulesScreen].
 *
 * @param uiState Current [AlertRulesUiState].
 * @param paddingValues Scaffold inner padding.
 * @param viewModel Active [AlertRulesViewModel] handling reload and deletion actions.
 * @param onOpenCreateDialog Callback invoked to open the create rule dialog.
 * @param onEditRule Callback invoked to open the edit dialog for a specific rule.
 */
@Composable
private fun AlertRulesBody(
    uiState: AlertRulesUiState,
    paddingValues: PaddingValues,
    viewModel: AlertRulesViewModel,
    onOpenCreateDialog: () -> Unit,
    onEditRule: (AlertRuleResponse) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
            uiState.errorMessage != null -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive }
                ) {
                    Text(text = uiState.errorMessage.asComposeString(), color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.loadRules() },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Text(stringResource(Res.string.retry))
                    }
                }
            }
            uiState.rules.isEmpty() -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        stringResource(Res.string.no_alert_rules_configured),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onOpenCreateDialog,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Text(stringResource(Res.string.create_rule))
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            stringResource(Res.string.configured_occupancy_thresholds),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() }
                        )
                    }
                    items(uiState.rules, key = { it.id }) { rule ->
                        AlertRuleCard(
                            rule = rule,
                            onEdit = { onEditRule(rule) },
                            onDelete = { viewModel.deleteRule(rule.id) }
                        )
                    }
                }
            }
        }
    }
}

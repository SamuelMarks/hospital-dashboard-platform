/**
 * Component for rendering the EditorScreen.
 * Provides the main user interface for writing, previewing, and saving custom SQL queries,
 * delegating all state and API calls to [EditorViewModel].
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.SqlRowValue
import io.healthplatform.pulsequery.di.AppDependencies
import io.healthplatform.pulsequery.di.LocalAppDependencies
import io.healthplatform.pulsequery.ui.components.SqlVisualTransformation
import io.healthplatform.pulsequery.ui.components.asComposeString
import io.healthplatform.pulsequery.ui.screens.editor.EditorUiState
import io.healthplatform.pulsequery.ui.screens.editor.EditorViewModel
import io.healthplatform.pulsequery.ui.screens.editor.SaveQueryDialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.add_to_cart
import pulsequery.composeapp.generated.resources.enter_sql_query_here
import pulsequery.composeapp.generated.resources.execute
import pulsequery.composeapp.generated.resources.query
import pulsequery.composeapp.generated.resources.results_rows
import pulsequery.composeapp.generated.resources.save_query
import pulsequery.composeapp.generated.resources.sql_editor
import pulsequery.composeapp.generated.resources.sql_error_msg

/**
 * Resolves the active [EditorViewModel], returning [viewModel] when provided or creating a scoped instance.
 *
 * @param viewModel Optional caller-supplied [EditorViewModel].
 * @param scope CoroutineScope used when constructing a default [EditorViewModel].
 * @param dependencies Active [AppDependencies] container provided via composition.
 * @return Active [EditorViewModel] instance.
 */
internal fun resolveEditorViewModel(
    viewModel: EditorViewModel?,
    scope: CoroutineScope,
    dependencies: AppDependencies
): EditorViewModel {
    return viewModel ?: EditorViewModel(scope = scope, dependencies = dependencies)
}

/**
 * Editor Screen for writing, previewing, and saving custom SQL queries.
 *
 * @param viewModel Optional [EditorViewModel] instance for state orchestration.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel? = null
) {
    val coroutineScope = rememberCoroutineScope()
    val dependencies = LocalAppDependencies.current
    val vm = remember(viewModel, coroutineScope, dependencies) {
        resolveEditorViewModel(viewModel, coroutineScope, dependencies)
    }

    val uiState by vm.state.collectAsState()
    var showSaveDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            EditorTopBar(
                isSaveEnabled = uiState.sqlQuery.isNotBlank(),
                onSaveClick = { showSaveDialog = true },
                onStageToCart = { vm.stageToCart() }
            )
        },
        floatingActionButton = {
            EditorExecuteFab(
                isLoading = uiState.isLoading,
                onExecute = { vm.executeSql() }
            )
        }
    ) { paddingValues ->
        EditorContentBody(
            uiState = uiState,
            paddingValues = paddingValues,
            onSqlQueryChange = { vm.updateSqlQuery(it) }
        )
    }

    if (showSaveDialog) {
        SaveQueryDialog(
            sql = uiState.sqlQuery,
            onDismiss = { showSaveDialog = false },
            onSaved = { msg ->
                showSaveDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(msg)
                }
            },
            viewModel = vm
        )
    }
}

/**
 * Renders the top app bar for [EditorScreen].
 *
 * @param isSaveEnabled Whether the Save Query action button is enabled.
 * @param onSaveClick Callback invoked when the Save Query button is clicked.
 * @param onStageToCart Callback invoked when the Add to Cart button is clicked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
@NonRestartableComposable
private fun EditorTopBar(
    isSaveEnabled: Boolean,
    onSaveClick: () -> Unit,
    onStageToCart: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                stringResource(Res.string.sql_editor),
                modifier = Modifier.semantics { heading() }
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        ),
        actions = {
            IconButton(
                onClick = onSaveClick,
                enabled = isSaveEnabled
            ) {
                Icon(
                    Icons.Filled.Save,
                    contentDescription = stringResource(Res.string.save_query)
                )
            }
            TextButton(onClick = onStageToCart) {
                Text(stringResource(Res.string.add_to_cart))
            }
        }
    )
}

/**
 * Renders the floating action button for executing SQL in [EditorScreen].
 *
 * @param isLoading Whether a SQL query is currently executing.
 * @param onExecute Callback invoked when the FAB is clicked.
 */
@Composable
@NonRestartableComposable
private fun EditorExecuteFab(
    isLoading: Boolean,
    onExecute: () -> Unit
) {
    val execDesc = stringResource(Res.string.execute)
    ExtendedFloatingActionButton(
        onClick = onExecute,
        modifier = Modifier.semantics { contentDescription = execDesc },
        icon = { EditorFabIcon(isLoading = isLoading) },
        text = { Text(execDesc) },
        expanded = !isLoading
    )
}

/**
 * Renders the leading icon or loading spinner inside [EditorExecuteFab].
 *
 * @param isLoading Whether a SQL query is currently executing.
 */
@Composable
internal fun EditorFabIcon(isLoading: Boolean) {
    if (isLoading) {
        CircularProgressIndicator(modifier = Modifier.size(24.dp))
    } else {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
    }
}

/**
 * Renders the main SQL input, error banners, and tabular result rows for [EditorScreen].
 *
 * @param uiState Current [EditorUiState].
 * @param paddingValues Scaffold inner padding.
 * @param onSqlQueryChange Callback invoked when the SQL query text changes.
 */
@Composable
private fun EditorContentBody(
    uiState: EditorUiState,
    paddingValues: PaddingValues,
    onSqlQueryChange: (String) -> Unit
) {
    val sqlVisualTransformation = remember { SqlVisualTransformation() }
    Column(
        modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = uiState.sqlQuery,
            onValueChange = onSqlQueryChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = 250.dp),
            textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace),
            visualTransformation = sqlVisualTransformation,
            placeholder = { Text(stringResource(Res.string.enter_sql_query_here)) },
            label = { Text(stringResource(Res.string.query)) },
            shape = MaterialTheme.shapes.medium
        )

        uiState.errorMessage?.let { err ->
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Assertive }
            ) {
                Text(
                    text = err.asComposeString(),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        uiState.result?.let { res ->
            HorizontalDivider()

            val sqlErr = res.error
            if (sqlErr != null) {
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { liveRegion = LiveRegionMode.Assertive }
                ) {
                    Text(
                        text = stringResource(Res.string.sql_error_msg, sqlErr),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Text(
                    text = pluralStringResource(Res.plurals.results_rows, res.data.size, res.data.size),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.semantics { heading() }
                )

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(res.data) { row ->
                        EditorResultRowCard(row = row)
                    }
                }
            }
        }
    }
}

/**
 * Renders a single result row card inside [EditorScreen].
 *
 * @param row Key-value map representing a single SQL result row.
 */
@Composable
private fun EditorResultRowCard(row: Map<String, SqlRowValue>) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            row.entries.forEach { (key, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = key,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = value.toString(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

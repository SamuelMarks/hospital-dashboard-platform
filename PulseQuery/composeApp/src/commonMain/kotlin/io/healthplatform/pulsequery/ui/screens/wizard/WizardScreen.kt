/**
 * Wizard UI module providing guided template selection and multi-modal custom widget instantiation.
 */
package io.healthplatform.pulsequery.ui.screens.wizard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.core.model.ProcessorId
import io.healthplatform.pulsequery.core.model.ProcessorSelectionOption
import io.healthplatform.pulsequery.di.AppDependencies
import io.healthplatform.pulsequery.di.LocalAppDependencies
import kotlinx.coroutines.CoroutineScope
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.back
import pulsequery.composeapp.generated.resources.configure_widget
import pulsequery.composeapp.generated.resources.custom_widget_builder
import pulsequery.composeapp.generated.resources.template_marketplace

/**
 * Resolves the active [WizardViewModel], returning [viewModel] when provided or creating a scoped instance
 * wired to [dependencies].
 *
 * @param dashboardId Target dashboard ID.
 * @param viewModel Optional caller-supplied [WizardViewModel].
 * @param scope CoroutineScope used when constructing a default [WizardViewModel].
 * @param dependencies Active [AppDependencies] providing backend API clients.
 * @return Active [WizardViewModel] instance.
 */
internal fun resolveWizardViewModel(
    dashboardId: String,
    viewModel: WizardViewModel?,
    scope: CoroutineScope,
    dependencies: AppDependencies
): WizardViewModel {
    return viewModel ?: WizardViewModel(dashboardId = dashboardId, scope = scope, dependencies = dependencies)
}

/**
 * Handles top-bar back navigation in [WizardScreen], returning to the template marketplace when
 * inside a configuration step or invoking [onBack] when already at the root step.
 *
 * @param state Current [WizardState].
 * @param onBackToTemplates Callback to return to template selection.
 * @param onBack Callback to exit the wizard.
 */
internal fun handleWizardNavigationBack(
    state: WizardState,
    onBackToTemplates: () -> Unit,
    onBack: () -> Unit
) {
    if (state is WizardState.ParameterConfiguration || state is WizardState.CustomWidgetConfiguration) {
        onBackToTemplates()
    } else {
        onBack()
    }
}

/**
 * Resolves the human-readable processor display label for the currently selected [ProcessorId].
 *
 * @param availableProcessors List of selectable [ProcessorSelectionOption] items.
 * @param selectedProcessor Currently selected [ProcessorId].
 * @return Display name or raw wire identifier fallback.
 */
internal fun resolveWizardProcessorDisplayName(
    availableProcessors: List<ProcessorSelectionOption>,
    selectedProcessor: ProcessorId
): String {
    val matched = availableProcessors.firstOrNull { it.id == selectedProcessor }
    return if (matched != null) matched.displayName else selectedProcessor.value
}

/**
 * Formats a snake_case visualization identifier into a capitalized label (e.g. `bar_chart` -> `Bar chart`).
 *
 * @param vis Raw visualization identifier.
 * @return Formatted display label.
 */
internal fun formatWizardVisualizationLabel(vis: String): String {
    return vis.replace('_', ' ').replaceFirstChar { it.uppercase() }
}

/**
 * Screen providing a guided wizard to browse template marketplace, configure parameters,
 * and instantiate new analytical widgets on a dashboard.
 *
 * @param dashboardId The identifier of the dashboard being configured.
 * @param onComplete Callback invoked when the widget has been created.
 * @param onBack Callback invoked when navigating backwards or dismissing the wizard.
 * @param viewModel Optional pre-configured ViewModel, default constructs standard instance.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WizardScreen(
    dashboardId: String = "",
    onComplete: () -> Unit = {},
    onBack: () -> Unit = {},
    viewModel: WizardViewModel? = null
) {
    val dependencies = LocalAppDependencies.current
    val coroutineScope = rememberCoroutineScope()
    val vm = remember(dashboardId, viewModel, coroutineScope, dependencies) {
        resolveWizardViewModel(dashboardId, viewModel, coroutineScope, dependencies)
    }
    val state by vm.state.collectAsState()

    val screenTitle = when (state) {
        is WizardState.ParameterConfiguration -> stringResource(Res.string.configure_widget)
        is WizardState.CustomWidgetConfiguration -> stringResource(Res.string.custom_widget_builder)
        else -> stringResource(Res.string.template_marketplace)
    }

    Scaffold(
        topBar = {
            WizardTopBar(
                screenTitle = screenTitle,
                onNavigateBack = {
                    handleWizardNavigationBack(
                        state = vm.state.value,
                        onBackToTemplates = { vm.backToTemplates() },
                        onBack = onBack
                    )
                }
            )
        }
    ) { paddingValues ->
        WizardStateBody(
            state = state,
            paddingValues = paddingValues,
            vm = vm,
            onComplete = onComplete
        )
    }
}

/**
 * Renders the main state-dependent content body for [WizardScreen].
 *
 * @param state Current [WizardState].
 * @param paddingValues Scaffold inner padding.
 * @param vm Active [WizardViewModel].
 * @param onComplete Callback invoked when widget creation completes.
 */
@Composable
internal fun WizardStateBody(
    state: WizardState,
    paddingValues: PaddingValues,
    vm: WizardViewModel,
    onComplete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        when (val s = state) {
            is WizardState.TemplateSelection -> {
                TemplateSelectionContent(
                    state = s,
                    onCategorySelected = { vm.selectCategory(it) },
                    onSearchChanged = { vm.updateSearchQuery(it) },
                    onTemplateSelected = { vm.selectTemplate(it) },
                    onStartCustom = { vm.startCustomWidget(it) }
                )
            }
            is WizardState.ParameterConfiguration -> {
                ParameterConfigurationContent(
                    state = s,
                    vm = vm,
                    onComplete = onComplete
                )
            }
            is WizardState.CustomWidgetConfiguration -> {
                CustomWidgetConfigurationContent(
                    state = s,
                    vm = vm,
                    onComplete = onComplete
                )
            }
            is WizardState.Submitting -> WizardSubmittingStepView()
            is WizardState.Success -> WizardSuccessStepView(onComplete = onComplete)
            is WizardState.Error -> WizardErrorStepView(message = s.message, onRetry = { vm.loadTemplates() })
            else -> WizardLoadingStepView()
        }
    }
}

/**
 * Renders the top app bar for [WizardScreen] with WCAG 48.dp touch target and heading semantics.
 *
 * @param screenTitle Current step title string.
 * @param onNavigateBack Callback invoked when the back navigation icon is clicked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
@NonRestartableComposable
private fun WizardTopBar(
    screenTitle: String,
    onNavigateBack: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = screenTitle,
                modifier = Modifier.semantics { heading() }
            )
        },
        navigationIcon = {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

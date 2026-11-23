/**
 * Hospital Operations Optimization Copilot & Self-Service Workspace Screen (`OptimizationScreen`).
 *
 * Implements the three clinical optimization workflows from `MPAX_PROJECT_PLAN.md` and
 * `[Technical_addendum]_MPAX_PROJECT_PLAN.md` in Compose Multiplatform with full i18n,
 * accessibility semantics (`heading`, `liveRegion`, `contentDescription`, `48.dp` touch targets),
 * and On-Device ML (LiteRT) hot-loading controls.
 */
package io.healthplatform.pulsequery.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.healthplatform.pulsequery.api.models.ExpertBaselineMetricItem
import io.healthplatform.pulsequery.api.models.OptimizationSolutionPayload
import io.healthplatform.pulsequery.api.models.OptimizationUseCase
import io.healthplatform.pulsequery.api.models.SystemHealthResponse
import io.healthplatform.pulsequery.core.model.InstitutionId
import io.healthplatform.pulsequery.core.model.OptimizationUseCaseType
import io.healthplatform.pulsequery.core.model.QuickActionId
import io.healthplatform.pulsequery.di.AppDependencies
import io.healthplatform.pulsequery.di.LocalAppDependencies
import io.healthplatform.pulsequery.ui.components.DatabaseErrorCard
import io.healthplatform.pulsequery.ui.components.asComposeString
import io.healthplatform.pulsequery.ui.screens.optimization.OptimizationUiState
import io.healthplatform.pulsequery.ui.screens.optimization.OptimizationViewModel
import kotlinx.coroutines.CoroutineScope
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.database_default_error
import pulsequery.composeapp.generated.resources.database_misconfiguration
import pulsequery.composeapp.generated.resources.optimization_compendium_gain_summary
import pulsequery.composeapp.generated.resources.optimization_copilot_title
import pulsequery.composeapp.generated.resources.optimization_des_baseline_title
import pulsequery.composeapp.generated.resources.optimization_des_header_with_gap
import pulsequery.composeapp.generated.resources.optimization_disclaimer
import pulsequery.composeapp.generated.resources.optimization_federated_summary
import pulsequery.composeapp.generated.resources.optimization_litert_active_fmt
import pulsequery.composeapp.generated.resources.optimization_litert_hot_load
import pulsequery.composeapp.generated.resources.optimization_load_compendium_button
import pulsequery.composeapp.generated.resources.optimization_metric_comparison_summary
import pulsequery.composeapp.generated.resources.optimization_model_score_fmt
import pulsequery.composeapp.generated.resources.optimization_prompt_label
import pulsequery.composeapp.generated.resources.optimization_quick_actions
import pulsequery.composeapp.generated.resources.optimization_run_federated_button
import pulsequery.composeapp.generated.resources.optimization_schedule_preview_title
import pulsequery.composeapp.generated.resources.optimization_solve_button
import pulsequery.composeapp.generated.resources.optimization_solving_loading
import pulsequery.composeapp.generated.resources.optimization_survey_button
import pulsequery.composeapp.generated.resources.optimization_survey_feedback_label
import pulsequery.composeapp.generated.resources.optimization_survey_recorded
import pulsequery.composeapp.generated.resources.optimization_use_case_service_unit
import pulsequery.composeapp.generated.resources.optimization_use_case_staffing
import pulsequery.composeapp.generated.resources.optimization_use_case_surgical
import pulsequery.composeapp.generated.resources.optimization_what_i_can_do
import pulsequery.composeapp.generated.resources.optimization_what_i_can_do_desc
import pulsequery.composeapp.generated.resources.quick_action_combined_analysis
import pulsequery.composeapp.generated.resources.quick_action_optimize_service_units
import pulsequery.composeapp.generated.resources.quick_action_optimize_staffing
import pulsequery.composeapp.generated.resources.quick_action_patient_days_service
import pulsequery.composeapp.generated.resources.quick_action_patient_days_unit
import pulsequery.composeapp.generated.resources.quick_action_smooth_surgical
import pulsequery.composeapp.generated.resources.quick_action_summary_statistics

/**
 * Localized descriptor for an interactive Quick Action chip, separating decorative iconography
 * from accessible localized labels across `en`, `es`, and `fr`.
 *
 * @property actionId Canonical Quick Action identifier.
 * @property labelRes Localized Compose [StringResource] label.
 * @property icon Decorative Material [ImageVector] icon.
 */
private data class QuickActionChipDescriptor(
    val actionId: String,
    val labelRes: StringResource,
    val icon: ImageVector
)

/**
 * Default Quick Action chips localized via `Res.string.quick_action_*`.
 */
private val DEFAULT_QUICK_ACTION_CHIPS: List<QuickActionChipDescriptor> = listOf(
    QuickActionChipDescriptor("patient_days_by_unit", Res.string.quick_action_patient_days_unit, Icons.Default.Analytics),
    QuickActionChipDescriptor("patient_days_by_service", Res.string.quick_action_patient_days_service, Icons.Default.LocalHospital),
    QuickActionChipDescriptor("combined_analysis", Res.string.quick_action_combined_analysis, Icons.Default.QueryStats),
    QuickActionChipDescriptor("summary_statistics", Res.string.quick_action_summary_statistics, Icons.AutoMirrored.Filled.EventNote),
    QuickActionChipDescriptor("optimize_service_units", Res.string.quick_action_optimize_service_units, Icons.Default.Bed),
    QuickActionChipDescriptor("smooth_surgical_schedule", Res.string.quick_action_smooth_surgical, Icons.Default.MedicalServices),
    QuickActionChipDescriptor("optimize_nurse_staffing", Res.string.quick_action_optimize_staffing, Icons.Default.Groups)
)

/**
 * Resolves the active [OptimizationViewModel], returning [viewModel] when provided or constructing
 * a new instance pre-populated with [initialPrompt] when non-blank.
 *
 * @param viewModel Optional caller-supplied [OptimizationViewModel].
 * @param initialPrompt Optional initial prompt text.
 * @param scope CoroutineScope used when constructing a default [OptimizationViewModel].
 * @param dependencies Active [AppDependencies] container provided via composition.
 * @return Active [OptimizationViewModel] instance.
 */
internal fun resolveOptimizationViewModel(
    viewModel: OptimizationViewModel?,
    initialPrompt: String?,
    scope: CoroutineScope,
    dependencies: AppDependencies
): OptimizationViewModel {
    if (viewModel != null) return viewModel
    val initState = if (!initialPrompt.isNullOrBlank()) {
        OptimizationUiState(prompt = initialPrompt)
    } else {
        OptimizationUiState()
    }
    return OptimizationViewModel(scope = scope, dependencies = dependencies, initialState = initState)
}

/**
 * Determines whether the optimization workspace should auto-initialize when mounted.
 *
 * @param state Current [OptimizationUiState].
 * @return True when no solution is loaded and no request is currently in flight.
 */
internal fun shouldInitializeOptimizationWorkspace(state: OptimizationUiState): Boolean {
    return state.latestSolution == null && !state.isLoading
}

/**
 * Resolves the diagnostic database error message from [SystemHealthResponse], falling back to [defaultError].
 *
 * @param healthState Optional system health payload.
 * @param defaultError Localized fallback error string.
 * @return Specific database error string or [defaultError].
 */
internal fun resolveOptimizationDatabaseErrorMessage(
    healthState: SystemHealthResponse?,
    defaultError: String
): String {
    if (healthState == null) return defaultError
    return healthState.duckdb.error ?: healthState.postgres.error ?: defaultError
}

/**
 * Extracts the list of [ExpertBaselineMetricItem] entries from [OptimizationUiState].
 *
 * @param state Current [OptimizationUiState].
 * @return List of DES evaluation metrics, or empty list when no solution is present.
 */
internal fun extractDesMetrics(state: OptimizationUiState): List<ExpertBaselineMetricItem> {
    val solution = state.latestSolution ?: return emptyList()
    return solution.desEvaluation.metrics
}

/**
 * Extracts clarifying questions from an optional [OptimizationSolutionPayload].
 *
 * @param solution Optional solved MPAX payload.
 * @return Clarifying prompt strings, or an empty list when absent.
 */
internal fun extractClarifyingQuestions(solution: OptimizationSolutionPayload?): List<String> =
    solution?.clarifyingQuestions ?: emptyList()

/**
 * Formats concise clinician-readable schedule summary lines for the active [OptimizationSolutionPayload].
 *
 * @param solution Optional solved MPAX payload.
 * @return Up to 5 formatted schedule summary strings across Use Case 1, 2, or 3.
 */
internal fun extractScheduleSummaryLines(solution: OptimizationSolutionPayload?): List<String> {
    if (solution == null) return emptyList()
    return when (solution.useCase) {
        OptimizationUseCase.service_unit ->
            (solution.serviceUnitAssignments ?: emptyList()).take(5).map { r ->
                "${r.service} → ${r.unit}: ${r.allocatedBeds} beds (${r.optimizedPatientDays} days)"
            }
        OptimizationUseCase.surgical_scheduling ->
            (solution.surgicalScheduleAssignments ?: emptyList()).take(5).map { r ->
                "${r.program} ${r.procedureGroup} (${r.dayOfWeek}): ${r.optimizedCases} cases → ${r.recoveryUnit}"
            }
        OptimizationUseCase.staffing_optimization ->
            (solution.staffingAssignments ?: emptyList()).take(5).map { r ->
                "${r.unit} (${r.seasonWindow}): Core RN ${r.scheduledCoreRns}, Float ${r.scheduledFloatRns}, OT ${r.unexpectedOvertimeShifts}"
            }
    }
}

/**
 * Refreshes network/database health and re-initializes the optimization workspace.
 *
 * @param vm Target [OptimizationViewModel] instance.
 * @param dependencies Active [AppDependencies] container providing [io.healthplatform.pulsequery.network.NetworkHealthRepository].
 */
internal fun retryOptimizationDatabaseAndInitialize(
    vm: OptimizationViewModel,
    dependencies: AppDependencies
) {
    dependencies.networkHealthRepository.refreshHealth()
    vm.initializeWorkspace()
}

/**
 * Renders the Hospital Operations Optimization Copilot & Self-Service Workspace screen.
 *
 * @param initialPrompt Optional prompt pre-populated from the Benchmarks screen.
 * @param viewModel Optional [OptimizationViewModel] instance override for deterministic testing.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OptimizationScreen(
    initialPrompt: String? = null,
    viewModel: OptimizationViewModel? = null
) {
    val scope = rememberCoroutineScope()
    val dependencies = LocalAppDependencies.current
    val vm = remember(viewModel, initialPrompt, scope, dependencies) {
        resolveOptimizationViewModel(viewModel, initialPrompt, scope, dependencies)
    }

    val state by vm.state.collectAsState()
    val isDatabaseHealthy by dependencies.networkHealthRepository.isDatabaseHealthy.collectAsState()
    val healthState by dependencies.networkHealthRepository.healthState.collectAsState()

    if (shouldInitializeOptimizationWorkspace(state)) {
        LaunchedEffect(vm) {
            vm.performInitializeWorkspace()
        }
    }

    val desMetrics = extractDesMetrics(state)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("optimization-screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OptimizationDatabaseBannerSection(
                isDatabaseHealthy = isDatabaseHealthy,
                healthState = healthState,
                onRetry = { retryOptimizationDatabaseAndInitialize(vm, dependencies) }
            )
            OptimizationTitleHeader()
        }

        // Use Case Selector Row
        item {
            OptimizationUseCaseSelectorRow(
                selectedUseCase = state.selectedUseCase,
                onSelectUseCase = { vm.selectUseCase(it) }
            )
        }

        // On-Device ML (LiteRT) Hot-Loading & Compendium / Federated DP Controls
        item {
            OptimizationLiteRtControlsRow(state = state, vm = vm)
        }

        // Alpha Bed-Use Tool Card: "What I Can Do" & "Quick Actions"
        item {
            OptimizationCopilotCard(state = state, vm = vm)
        }

        item {
            OptimizationStatusAndSolutionHeaderSection(state = state)
        }

        item {
            OptimizationCompendiumAndScheduleSection(state = state)
        }

        items(desMetrics) { metric ->
            OptimizationDesMetricCard(metric = metric)
        }
    }
}

/**
 * Renders the database error card when the backend database is unhealthy.
 *
 * @param isDatabaseHealthy Whether backend databases are healthy.
 * @param healthState Optional [SystemHealthResponse] payload.
 * @param onRetry Callback invoked when the user clicks retry.
 */
@Composable
private fun OptimizationDatabaseBannerSection(
    isDatabaseHealthy: Boolean,
    healthState: SystemHealthResponse?,
    onRetry: () -> Unit
) {
    if (!isDatabaseHealthy) {
        val dbMsg = resolveOptimizationDatabaseErrorMessage(
            healthState = healthState,
            defaultError = stringResource(Res.string.database_default_error)
        )
        DatabaseErrorCard(
            title = stringResource(Res.string.database_misconfiguration),
            message = dbMsg,
            onRetry = onRetry
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

/**
 * Renders the main title heading for [OptimizationScreen].
 */
@Composable
private fun OptimizationTitleHeader() {
    Text(
        text = stringResource(Res.string.optimization_copilot_title),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .semantics { heading() }
            .testTag("optimization-title")
    )
}

/**
 * Renders the three MPAX optimization use case filter chips.
 *
 * @param selectedUseCase Currently selected [OptimizationUseCaseType].
 * @param onSelectUseCase Callback invoked when a use case chip is selected.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
@NonRestartableComposable
private fun OptimizationUseCaseSelectorRow(
    selectedUseCase: OptimizationUseCaseType,
    onSelectUseCase: (OptimizationUseCaseType) -> Unit
) {
    val uc1Label = stringResource(Res.string.optimization_use_case_service_unit)
    val uc2Label = stringResource(Res.string.optimization_use_case_surgical)
    val uc3Label = stringResource(Res.string.optimization_use_case_staffing)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedUseCase == OptimizationUseCaseType.SERVICE_UNIT,
            onClick = { onSelectUseCase(OptimizationUseCaseType.SERVICE_UNIT) },
            label = { Text(uc1Label) },
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("chip-uc-service-unit")
        )
        FilterChip(
            selected = selectedUseCase == OptimizationUseCaseType.SURGICAL_SCHEDULING,
            onClick = { onSelectUseCase(OptimizationUseCaseType.SURGICAL_SCHEDULING) },
            label = { Text(uc2Label) },
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("chip-uc-surgical")
        )
        FilterChip(
            selected = selectedUseCase == OptimizationUseCaseType.STAFFING_OPTIMIZATION,
            onClick = { onSelectUseCase(OptimizationUseCaseType.STAFFING_OPTIMIZATION) },
            label = { Text(uc3Label) },
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("chip-uc-staffing")
        )
    }
}

/**
 * Renders On-Device ML (LiteRT) hot-loading, Model Compendium & Federated DP buttons,
 * and Partner Hospital / Model selector chips.
 *
 * @param state Current [OptimizationUiState].
 * @param vm Active [OptimizationViewModel] handling user actions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptimizationLiteRtControlsRow(
    state: OptimizationUiState,
    vm: OptimizationViewModel
) {
    val hotLoadLabel = stringResource(Res.string.optimization_litert_hot_load)
    val loadCompLabel = stringResource(Res.string.optimization_load_compendium_button)
    val runFedLabel = stringResource(Res.string.optimization_run_federated_button)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { vm.hotLoadLiteRtModel("litert-medgemma-4b-int4") },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn-litert-hot-load")
            ) {
                Text(hotLoadLabel)
            }
            OutlinedButton(
                onClick = { vm.loadCompendiumAndFederation() },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn-load-compendium-kmp")
            ) {
                Text(loadCompLabel)
            }
            OutlinedButton(
                onClick = { vm.runFederatedRound() },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn-run-federated-kmp")
            ) {
                Text(runFedLabel)
            }
        }

        state.activeLiteRtModel?.let { activeOdml ->
            Text(
                text = stringResource(Res.string.optimization_litert_active_fmt, activeOdml.displayName),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .semantics { liveRegion = LiveRegionMode.Polite }
                    .testTag("badge-litert-active")
            )
        }

        if (state.institutions.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                state.institutions.forEach { inst ->
                    FilterChip(
                        selected = state.selectedInstitutionId.value == inst.institutionId,
                        onClick = { vm.selectInstitution(InstitutionId(inst.institutionId)) },
                        label = { Text(inst.shortName) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("chip-inst-${inst.institutionId}")
                    )
                }
            }
        }

        if (state.models.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                state.models.forEach { mod ->
                    FilterChip(
                        selected = state.selectedModelId == mod.modelId,
                        onClick = { vm.selectModel(mod.modelId) },
                        label = { Text(mod.modelId) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("chip-model-${mod.modelId}")
                    )
                }
            }
        }
    }
}

/**
 * Renders the main Optimization Copilot card with quick actions, prompt input, and solve/survey buttons.
 *
 * @param state Current [OptimizationUiState].
 * @param vm Active [OptimizationViewModel] handling prompt, quick action, and survey interactions.
 */
@Composable
private fun OptimizationCopilotCard(
    state: OptimizationUiState,
    vm: OptimizationViewModel
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        OptimizationCopilotCardContent(state = state, vm = vm)
    }
}

/**
 * Renders the interior content of [OptimizationCopilotCard].
 *
 * @param state Current [OptimizationUiState].
 * @param vm Active [OptimizationViewModel] handling prompt, quick action, and survey interactions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptimizationCopilotCardContent(
    state: OptimizationUiState,
    vm: OptimizationViewModel
) {
    val whatICanDoTitle = stringResource(Res.string.optimization_what_i_can_do)
    val whatICanDoDesc = stringResource(Res.string.optimization_what_i_can_do_desc)
    val quickActionsTitle = stringResource(Res.string.optimization_quick_actions)
    val promptLabel = stringResource(Res.string.optimization_prompt_label)
    val feedbackLabel = stringResource(Res.string.optimization_survey_feedback_label)
    val solveButtonLabel = stringResource(Res.string.optimization_solve_button)
    val surveyButtonLabel = stringResource(Res.string.optimization_survey_button)
    val disclaimerText = stringResource(Res.string.optimization_disclaimer)

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = whatICanDoTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = whatICanDoDesc,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = quickActionsTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DEFAULT_QUICK_ACTION_CHIPS.forEach { chip ->
                val localizedLabel = stringResource(chip.labelRes)
                AssistChip(
                    onClick = { vm.executeQuickAction(QuickActionId(chip.actionId)) },
                    leadingIcon = { Icon(imageVector = chip.icon, contentDescription = null) },
                    label = { Text(localizedLabel) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .semantics { contentDescription = localizedLabel }
                        .testTag("qa-${chip.actionId}")
                )
            }
        }

        val clarifying = extractClarifyingQuestions(state.latestSolution)
        if (clarifying.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                clarifying.forEachIndexed { idx, q ->
                    AssistChip(
                        onClick = { vm.updatePrompt(q) },
                        label = { Text(q) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("chip-clarify-$idx")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = state.prompt,
            onValueChange = { vm.updatePrompt(it) },
            label = { Text(promptLabel) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input-optimization-prompt")
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = state.surveyFeedback,
            onValueChange = { vm.updateSurveyFeedback(it) },
            label = { Text(feedbackLabel) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input-survey-feedback")
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { vm.submitPrompt() },
                enabled = !state.isLoading && state.prompt.isNotBlank(),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn-submit-optimization")
            ) {
                Text(solveButtonLabel)
            }
            OutlinedButton(
                onClick = { vm.submitSurvey() },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn-submit-survey")
            ) {
                Text(surveyButtonLabel)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = disclaimerText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Renders loading progress, error cards, survey confirmation, and quick action report.
 *
 * @param state Current [OptimizationUiState].
 */
@Composable
private fun OptimizationStatusAndSolutionHeaderSection(state: OptimizationUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .semantics { liveRegion = LiveRegionMode.Polite }
                    .testTag("optimization-loading")
            ) {
                CircularProgressIndicator()
                Text(stringResource(Res.string.optimization_solving_loading))
            }
        }

        state.errorMessage?.let { errorMsg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Assertive }
                    .testTag("optimization-error")
            ) {
                Text(
                    text = errorMsg.asComposeString(),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (state.surveySubmitted) {
            Text(
                text = stringResource(Res.string.optimization_survey_recorded),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .semantics { liveRegion = LiveRegionMode.Polite }
                    .testTag("survey-submitted-banner")
            )
        }

        state.quickActionReport?.let { report ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick-action-report-card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = report.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = report.summaryMarkdown,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

/**
 * Renders Model Compendium benchmark bars, Federated DP summary, solved MPAX schedule preview,
 * and the DES Expert Baseline section header.
 *
 * @param state Current [OptimizationUiState].
 */
@Composable
private fun OptimizationCompendiumAndScheduleSection(state: OptimizationUiState) {
    val desBaselineTitle = stringResource(Res.string.optimization_des_baseline_title)
    val scheduleTitle = stringResource(Res.string.optimization_schedule_preview_title)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.modelComparison?.let { comp ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kmp-model-comparison-card")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(
                            Res.string.optimization_compendium_gain_summary,
                            comp.fineTunedMeanCompositePct.toString(),
                            comp.outOfBoxMeanCompositePct.toString(),
                            comp.fineTunedGainPct.toString()
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    comp.models.forEach { m ->
                        Text(
                            text = stringResource(
                                Res.string.optimization_model_score_fmt,
                                m.displayName,
                                m.meanCompositeScore.toString()
                            ),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        state.federatedStatus?.let { fed ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kmp-federated-status-card")
            ) {
                Text(
                    text = stringResource(
                        Res.string.optimization_federated_summary,
                        fed.participatingInstitutions.size.toString(),
                        fed.totalHospitalBedsCovered.toString(),
                        fed.dpEpsilon.toString()
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        val scheduleLines = extractScheduleSummaryLines(state.latestSolution)
        if (scheduleLines.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kmp-schedule-preview-card")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = scheduleTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    scheduleLines.forEach { line ->
                        Text(text = line, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        state.latestSolution?.let { sol ->
            Text(
                text = stringResource(
                    Res.string.optimization_des_header_with_gap,
                    desBaselineTitle,
                    sol.desEvaluation.overallExpertGapPct.toString()
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .semantics { heading() }
                    .testTag("des-baseline-header")
            )
        }
    }
}

/**
 * Renders a single Discrete Event Simulation (DES) baseline comparison metric card.
 *
 * @param metric The [ExpertBaselineMetricItem] to display.
 */
@Composable
private fun OptimizationDesMetricCard(metric: ExpertBaselineMetricItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("des-metric-${metric.metricKey}")
    ) {
        OptimizationDesMetricCardContent(metric = metric)
    }
}

/**
 * Renders the interior text of [OptimizationDesMetricCard].
 *
 * @param metric The [ExpertBaselineMetricItem] to display.
 */
@Composable
private fun OptimizationDesMetricCardContent(metric: ExpertBaselineMetricItem) {
    Column(modifier = Modifier.padding(12.dp)) {
        Text(
            text = metric.label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = stringResource(
                Res.string.optimization_metric_comparison_summary,
                metric.manualHistoricalValue.toString(),
                metric.expertBaselineValue.toString(),
                metric.llmMpaxValue.toString(),
                metric.improvementVsManualPct.toString()
            ),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

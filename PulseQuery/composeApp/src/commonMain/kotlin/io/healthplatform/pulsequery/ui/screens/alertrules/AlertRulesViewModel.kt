/**
 * Alert Rules ViewModel module orchestrating hospital occupancy threshold alerting rules,
 * including listing, creating, updating, and deleting alert rules.
 */
package io.healthplatform.pulsequery.ui.screens.alertrules

import io.healthplatform.pulsequery.api.apis.AlertRulesApi
import io.healthplatform.pulsequery.api.models.AlertRuleCreate
import io.healthplatform.pulsequery.api.models.AlertRuleResponse
import io.healthplatform.pulsequery.api.models.AlertRuleUpdate
import io.healthplatform.pulsequery.api.models.AlertSeverity
import io.healthplatform.pulsequery.core.error.PulseQueryError
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.error.UiMessage
import io.healthplatform.pulsequery.core.error.toUiMessage
import io.healthplatform.pulsequery.core.model.AlertRuleId
import io.healthplatform.pulsequery.core.model.ClinicalRole
import io.healthplatform.pulsequery.core.result.runResultPulseAsync
import io.healthplatform.pulsequery.di.AppDependencies
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Immutable UI state for [io.healthplatform.pulsequery.ui.screens.AlertRulesScreen].
 *
 * @property rules List of configured hospital capacity [AlertRuleResponse] items.
 * @property isLoading Whether the alert rules list is currently being fetched.
 * @property errorMessage User-visible localized [UiMessage] if loading or deleting fails.
 * @property isSaving Whether a create or update dialog mutation is currently in flight.
 * @property dialogError Validation or API localized [UiMessage] inside the active create/edit dialog.
 */
data class AlertRulesUiState(
    val rules: List<AlertRuleResponse> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: UiMessage? = null,
    val isSaving: Boolean = false,
    val dialogError: UiMessage? = null
)

/**
 * ViewModel managing state and backend calls for the Alert Rules screen.
 *
 * @property scope Coroutine scope used for asynchronous API requests.
 * @property alertRulesApi Constructor-injected [AlertRulesApi] client for alert rule CRUD endpoints.
 */
class AlertRulesViewModel(
    private val scope: CoroutineScope,
    private val alertRulesApi: AlertRulesApi
) {
    /**
     * Secondary constructor resolving [AlertRulesApi] from constructor-injected [AppDependencies].
     *
     * @param scope Coroutine scope used for asynchronous API requests.
     * @param dependencies Active [AppDependencies] container provided via composition or DI.
     */
    constructor(
        scope: CoroutineScope,
        dependencies: AppDependencies
    ) : this(
        scope = scope,
        alertRulesApi = dependencies.alertRulesApi
    )

    /** Backing mutable state flow holding the active [AlertRulesUiState]. */
    private val _state = MutableStateFlow(AlertRulesUiState())

    /** Reactive [StateFlow] of the current [AlertRulesUiState]. */
    val state: StateFlow<AlertRulesUiState> = _state.asStateFlow()

    /**
     * Loads all configured alert rules from the backend on [scope].
     */
    fun loadRules() {
        scope.launch {
            performLoadRules()
        }
    }

    /**
     * Executes the suspending retrieval of all configured alert rules from the backend.
     */
    suspend fun performLoadRules() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        runResultPulseAsync {
            alertRulesApi.listAlertRulesApiV1AnalyticsAlertRulesGet()
        }.fold(
            onSuccess = { list ->
                _state.update { it.copy(rules = list, isLoading = false, errorMessage = null) }
            },
            onFailure = { e ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.toUiMessage(UiErrorKey.LOAD_ALERT_RULES)
                    )
                }
            }
        )
    }

    /**
     * Deletes an alert rule by ID and reloads the rule list on success.
     *
     * @param ruleId Identifier of the rule to delete.
     */
    fun deleteRule(ruleId: String) {
        scope.launch {
            runResultPulseAsync {
                alertRulesApi.deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete(ruleId)
            }.fold(
                onSuccess = {
                    performLoadRules()
                },
                onFailure = { e ->
                    _state.update { it.copy(errorMessage = e.toUiMessage(UiErrorKey.DELETE_ALERT_RULE)) }
                }
            )
        }
    }

    /**
     * Deletes an alert rule by strongly typed [AlertRuleId].
     *
     * @param ruleId Target [AlertRuleId].
     */
    fun deleteRule(ruleId: AlertRuleId) {
        deleteRule(ruleId.value)
    }

    /**
     * Checks whether a user with the specified [ClinicalRole] is permitted to mutate alert rules.
     *
     * @param role User's [ClinicalRole].
     * @return True when [role] is [ClinicalRole.ADMIN] or [ClinicalRole.PHYSICIAN].
     */
    fun canModifyRules(role: ClinicalRole): Boolean =
        role == ClinicalRole.ADMIN || role == ClinicalRole.PHYSICIAN

    /**
     * Clears any active dialog error message.
     */
    fun clearDialogError() {
        _state.update { it.copy(dialogError = null) }
    }

    /**
     * Validates unit category and occupancy threshold percentage inputs, returning a [Result]
     * containing the trimmed unit category and parsed threshold or a [PulseQueryError.Validation].
     *
     * @param unitCategory Raw unit category string.
     * @param thresholdText Raw occupancy threshold string.
     * @return [Result] wrapping `(trimmedUnitCategory, thresholdPercentage)` on success.
     */
    internal fun validateAlertRuleInputs(
        unitCategory: String,
        thresholdText: String
    ): Result<Pair<String, Double>> {
        if (unitCategory.isBlank()) {
            return Result.failure(
                PulseQueryError.Validation.RequiredField(
                    field = "unitCategory",
                    message = UiErrorKey.ALERT_RULE_UNIT_REQUIRED.fallbackMessage
                )
            )
        }
        val threshold = thresholdText.toDoubleOrNull()
        if (threshold == null || threshold < 1.0 || threshold > 100.0) {
            return Result.failure(
                PulseQueryError.Validation.InvalidValue(
                    field = "threshold",
                    message = UiErrorKey.ALERT_RULE_THRESHOLD_RANGE.fallbackMessage
                )
            )
        }
        return Result.success(unitCategory.trim() to threshold)
    }

    /**
     * Maps a validation [Throwable] from [validateAlertRuleInputs] to its localized [UiMessage.Resource].
     *
     * @param err Validation failure returned by [validateAlertRuleInputs].
     * @return Corresponding [UiMessage.Resource] for unit or threshold validation errors.
     */
    private fun validationErrorToUiMessage(err: Throwable): UiMessage =
        if (err is PulseQueryError.Validation.RequiredField) {
            UiMessage.Resource(UiErrorKey.ALERT_RULE_UNIT_REQUIRED)
        } else {
            UiMessage.Resource(UiErrorKey.ALERT_RULE_THRESHOLD_RANGE)
        }

    /**
     * Validates and creates a new capacity alert rule.
     *
     * @param unitCategory Hospital unit category name.
     * @param thresholdText Raw occupancy threshold percentage string.
     * @param severity Alert severity tier.
     * @param onSuccess Callback invoked when creation succeeds.
     */
    fun createRule(
        unitCategory: String,
        thresholdText: String,
        severity: AlertSeverity = AlertSeverity.WARNING,
        onSuccess: () -> Unit = {}
    ) {
        val (cleanUnit, threshold) = validateAlertRuleInputs(unitCategory, thresholdText).getOrElse { err ->
            _state.update { it.copy(dialogError = validationErrorToUiMessage(err)) }
            return
        }

        scope.launch {
            _state.update { it.copy(isSaving = true, dialogError = null) }
            runResultPulseAsync {
                alertRulesApi.createAlertRuleApiV1AnalyticsAlertRulesPost(
                    AlertRuleCreate(
                        unitCategory = cleanUnit,
                        thresholdPercentage = threshold,
                        severity = severity,
                        isActive = true
                    )
                )
            }.fold(
                onSuccess = {
                    _state.update { it.copy(isSaving = false, dialogError = null) }
                    onSuccess()
                    performLoadRules()
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            isSaving = false,
                            dialogError = e.toUiMessage(UiErrorKey.CREATE_ALERT_RULE)
                        )
                    }
                }
            )
        }
    }

    /**
     * Validates and updates an existing capacity alert rule.
     *
     * @param ruleId UUID of the alert rule to update.
     * @param unitCategory Updated hospital unit category name.
     * @param thresholdText Raw occupancy threshold percentage string.
     * @param severity Updated alert severity tier.
     * @param isActive Whether the alert rule is active.
     * @param onSuccess Callback invoked when the update succeeds.
     */
    fun updateRule(
        ruleId: String,
        unitCategory: String,
        thresholdText: String,
        severity: AlertSeverity,
        isActive: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        val (cleanUnit, threshold) = validateAlertRuleInputs(unitCategory, thresholdText).getOrElse { err ->
            _state.update { it.copy(dialogError = validationErrorToUiMessage(err)) }
            return
        }

        scope.launch {
            _state.update { it.copy(isSaving = true, dialogError = null) }
            runResultPulseAsync {
                alertRulesApi.updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut(
                    ruleId = ruleId,
                    alertRuleUpdate = AlertRuleUpdate(
                        unitCategory = cleanUnit,
                        thresholdPercentage = threshold,
                        severity = severity,
                        isActive = isActive
                    )
                )
            }.fold(
                onSuccess = {
                    _state.update { it.copy(isSaving = false, dialogError = null) }
                    onSuccess()
                    performLoadRules()
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            isSaving = false,
                            dialogError = e.toUiMessage(UiErrorKey.UPDATE_ALERT_RULE)
                        )
                    }
                }
            )
        }
    }
}

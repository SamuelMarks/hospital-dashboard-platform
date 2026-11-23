/**
 * Generated OpenAPI Multiplatform model definitions for PulseQuery.
 */
@file:Suppress(
    "REDUNDANT_CALL_OF_CONVERSION_METHOD",
    "UNNECESSARY_SAFE_CALL",
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport",
    "EnumNaming"
)

package io.healthplatform.pulsequery.api.models

import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Metadata describing a one-click Quick Action button in the Hospital Optimization Workspace.
 * @property actionId Canonical Quick Action identifier.
 * @property label Localized display label shown on the Quick Action button.
 * @property icon Material icon identifier associated with the Quick Action.
 * @property description Localized explanation of the analysis or optimization performed.
 * @property useCase Associated clinical optimization use case.
 * @property defaultPrompt Default natural-language prompt executed by this action.
 */
@Serializable
data class QuickActionDefinitionSchema(
    /** Canonical Quick Action identifier. */
    @SerialName(value = "action_id") @Required val actionId: QuickActionType,
    /** Localized display label shown on the Quick Action button. */
    @SerialName(value = "label") @Required val label: kotlin.String,
    /** Material icon identifier associated with the Quick Action. */
    @SerialName(value = "icon") @Required val icon: kotlin.String,
    /** Localized explanation of the analysis or optimization performed. */
    @SerialName(value = "description") @Required val description: kotlin.String,
    /** Associated clinical optimization use case. */
    @SerialName(value = "use_case") @Required val useCase: OptimizationUseCase,
    /** Default natural-language prompt executed by this action. */
    @SerialName(value = "default_prompt") @Required val defaultPrompt: kotlin.String
)

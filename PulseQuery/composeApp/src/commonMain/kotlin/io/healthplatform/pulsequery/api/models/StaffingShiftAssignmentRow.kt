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
 * Single row in the Use Case 3 (Physician & Nurse Scheduling) MPAX optimization output.
 * @property unit Hospital unit name.
 * @property seasonWindow Seasonal and weekday demand window label.
 * @property scheduledCoreRns Scheduled core unit RN FTE shifts per day.
 * @property scheduledFloatRns Cross-unit float pool RN FTE shifts allocated.
 * @property scheduledPhysicians Scheduled attending or fellow physician shifts.
 * @property unexpectedOvertimeShifts Expected non-voluntary overtime shifts per week.
 * @property administrativeADays Expected low-census administrative A-days per week.
 * @property staffingCostPerPatientDay Total RN staffing cost per patient day in USD.
 * @property netMarginContribution Estimated net revenue minus staffing cost per patient day in USD.
 */
@Serializable
data class StaffingShiftAssignmentRow(
    /** Hospital unit name. */
    @SerialName(value = "unit") @Required val unit: kotlin.String,
    /** Seasonal and weekday demand window label. */
    @SerialName(value = "season_window") @Required val seasonWindow: kotlin.String,
    /** Scheduled core unit RN FTE shifts per day. */
    @SerialName(value = "scheduled_core_rns") @Required val scheduledCoreRns: kotlin.Double,
    /** Cross-unit float pool RN FTE shifts allocated. */
    @SerialName(value = "scheduled_float_rns") @Required val scheduledFloatRns: kotlin.Double,
    /** Scheduled attending or fellow physician shifts. */
    @SerialName(value = "scheduled_physicians") @Required val scheduledPhysicians: kotlin.Double,
    /** Expected non-voluntary overtime shifts per week. */
    @SerialName(value = "unexpected_overtime_shifts") @Required val unexpectedOvertimeShifts: kotlin.Double,
    /** Expected low-census administrative A-days per week. */
    @SerialName(value = "administrative_a_days") @Required val administrativeADays: kotlin.Double,
    /** Total RN staffing cost per patient day in USD. */
    @SerialName(value = "staffing_cost_per_patient_day") @Required val staffingCostPerPatientDay: kotlin.Double,
    /** Estimated net revenue minus staffing cost per patient day in USD. */
    @SerialName(value = "net_margin_contribution") @Required val netMarginContribution: kotlin.Double
)

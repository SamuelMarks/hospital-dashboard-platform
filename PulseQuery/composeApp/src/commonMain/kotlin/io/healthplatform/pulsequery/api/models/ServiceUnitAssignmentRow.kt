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
 * Single row in the Use Case 1 Service-Unit Assignment MPAX optimization output.
 * @property service Clinical service name.
 * @property unit Hospital unit name.
 * @property isHomeUnit True if unit is a designated specialized home unit for service.
 * @property baselinePatientDays Historical manual patient days assigned to this (service, unit) pair.
 * @property expertBaselinePatientDays Expert Gurobi/MPAX reference patient days.
 * @property optimizedPatientDays User + LLM iterative MPAX optimized patient days.
 * @property allocatedBeds Integer beds dedicated to service on unit.
 * @property deltaPatientDays Change in patient days (optimized_patient_days - baseline_patient_days).
 */
@Serializable
data class ServiceUnitAssignmentRow(
    /** Clinical service name. */
    @SerialName(value = "service") @Required val service: kotlin.String,
    /** Hospital unit name. */
    @SerialName(value = "unit") @Required val unit: kotlin.String,
    /** True if unit is a designated specialized home unit for service. */
    @SerialName(value = "is_home_unit") @Required val isHomeUnit: kotlin.Boolean,
    /** Historical manual patient days assigned to this (service, unit) pair. */
    @SerialName(value = "baseline_patient_days") @Required val baselinePatientDays: kotlin.Double,
    /** Expert Gurobi/MPAX reference patient days. */
    @SerialName(value = "expert_baseline_patient_days") @Required val expertBaselinePatientDays: kotlin.Double,
    /** User + LLM iterative MPAX optimized patient days. */
    @SerialName(value = "optimized_patient_days") @Required val optimizedPatientDays: kotlin.Double,
    /** Integer beds dedicated to service on unit. */
    @SerialName(value = "allocated_beds") @Required val allocatedBeds: kotlin.Int,
    /** Change in patient days (optimized_patient_days - baseline_patient_days). */
    @SerialName(value = "delta_patient_days") @Required val deltaPatientDays: kotlin.Double
)

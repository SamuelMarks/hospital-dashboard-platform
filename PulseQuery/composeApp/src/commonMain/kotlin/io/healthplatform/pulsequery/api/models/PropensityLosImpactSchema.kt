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
 * Propensity-matched Length of Stay (LOS) impact estimate for Use Case 1.
 * @property baselineMeanLosDays Historical mean length of stay in days.
 * @property optimizedMeanLosDays Propensity-matched estimated mean LOS after reducing off-service placements.
 * @property estimatedPatientDaysSaved Annualized inpatient bed-days saved from on-service care specialization.
 * @property offServiceLosPenaltyDays Estimated additional LOS per off-service admission from propensity matching.
 */
@Serializable
data class PropensityLosImpactSchema(
    /** Historical mean length of stay in days. */
    @SerialName(value = "baseline_mean_los_days") @Required val baselineMeanLosDays: kotlin.Double,
    /** Propensity-matched estimated mean LOS after reducing off-service placements. */
    @SerialName(value = "optimized_mean_los_days") @Required val optimizedMeanLosDays: kotlin.Double,
    /** Annualized inpatient bed-days saved from on-service care specialization. */
    @SerialName(value = "estimated_patient_days_saved") @Required val estimatedPatientDaysSaved: kotlin.Double,
    /** Estimated additional LOS per off-service admission from propensity matching. */
    @SerialName(value = "off_service_los_penalty_days") @Required val offServiceLosPenaltyDays: kotlin.Double
)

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
 * Annual operational data footprint and Google Cloud TFRC TPU spot-cost estimate  implementing the Cost formula in `MPAX_PROJECT_PLAN_ADDENDUM.md`.
 * @property licensedBeds Total licensed inpatient beds.
 * @property annualDiscreteDataPoints Annual discrete operational data points (licensed_beds * 365 * 10).
 * @property underThreeMillionPointsTarget True when annual discrete points remain under 3,000,000.
 * @property estimatedTfrcSpotHoursPerYear Estimated annual TPU spot compute hours for MPAX and LoRA refreshes.
 * @property estimatedAnnualGcpStorageComputeUsd Estimated annual GCP storage and TPU compute cost in USD.
 */
@Serializable
data class TpuOperationalCostEstimate(
    /** Total licensed inpatient beds. */
    @SerialName(value = "licensed_beds") @Required val licensedBeds: kotlin.Int,
    /** Annual discrete operational data points (licensed_beds * 365 * 10). */
    @SerialName(value = "annual_discrete_data_points") @Required val annualDiscreteDataPoints: kotlin.Int,
    /** True when annual discrete points remain under 3,000,000. */
    @SerialName(value = "under_three_million_points_target") @Required val underThreeMillionPointsTarget: kotlin.Boolean,
    /** Estimated annual TPU spot compute hours for MPAX and LoRA refreshes. */
    @SerialName(value = "estimated_tfrc_spot_hours_per_year") @Required val estimatedTfrcSpotHoursPerYear: kotlin.Double,
    /** Estimated annual GCP storage and TPU compute cost in USD. */
    @SerialName(value = "estimated_annual_gcp_storage_compute_usd") @Required val estimatedAnnualGcpStorageComputeUsd: kotlin.Double
)

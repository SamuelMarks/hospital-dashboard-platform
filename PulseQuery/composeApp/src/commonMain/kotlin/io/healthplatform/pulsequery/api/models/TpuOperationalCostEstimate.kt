/**
 * Generated OpenAPI model for Google Cloud TFRC TPU operational footprint estimates.
 */
package io.healthplatform.pulsequery.api.models

import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Annual operational data footprint and Google Cloud TFRC TPU spot-cost estimate.
 *
 * @property licensedBeds Total licensed inpatient beds.
 * @property annualDiscreteDataPoints `licensedBeds * 365 * 10` discrete operational data points per year.
 * @property underThreeMillionPointsTarget True when `< 3,000,000` discrete points/yr.
 * @property estimatedTfrcSpotHoursPerYear Estimated annual TPU spot compute hours.
 * @property estimatedAnnualGcpStorageComputeUsd Estimated annual cloud compute/storage cost in USD.
 */
@Serializable
data class TpuOperationalCostEstimate(
    @SerialName(value = "licensed_beds") @Required val licensedBeds: kotlin.Int,
    @SerialName(value = "annual_discrete_data_points") @Required val annualDiscreteDataPoints: kotlin.Int,
    @SerialName(value = "under_three_million_points_target") @Required val underThreeMillionPointsTarget: kotlin.Boolean,
    @SerialName(value = "estimated_tfrc_spot_hours_per_year") @Required val estimatedTfrcSpotHoursPerYear: kotlin.Double,
    @SerialName(value = "estimated_annual_gcp_storage_compute_usd") @Required val estimatedAnnualGcpStorageComputeUsd: kotlin.Double
)

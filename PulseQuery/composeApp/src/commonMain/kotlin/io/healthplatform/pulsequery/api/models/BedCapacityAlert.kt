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
 * Real-time capacity alert triggered when unit occupancy exceeds configured thresholds.
 * @property unitCategory Hospital unit or department category triggering the alert.
 * @property currentCensus Current inpatient headcount in the unit.
 * @property maxCapacity Staffed physical bed capacity of the unit.
 * @property occupancyPercentage Computed bed occupancy percentage.
 * @property thresholdPercentage Configured rule trigger threshold percentage.
 * @property severity Triggered alert severity classification.
 * @property message Actionable human-readable capacity alert message.
 * @property timestamp UTC timestamp when the alert was evaluated.
 */
@Serializable
data class BedCapacityAlert(
    /** Hospital unit or department category triggering the alert. */
    @SerialName(value = "unit_category") @Required val unitCategory: kotlin.String,
    /** Current inpatient headcount in the unit. */
    @SerialName(value = "current_census") @Required val currentCensus: kotlin.Int,
    /** Staffed physical bed capacity of the unit. */
    @SerialName(value = "max_capacity") @Required val maxCapacity: kotlin.Int,
    /** Computed bed occupancy percentage. */
    @SerialName(value = "occupancy_percentage") @Required val occupancyPercentage: kotlin.Double,
    /** Configured rule trigger threshold percentage. */
    @SerialName(value = "threshold_percentage") @Required val thresholdPercentage: kotlin.Double,
    /** Triggered alert severity classification. */
    @SerialName(value = "severity") @Required val severity: BedCapacityAlert.Severity,
    /** Actionable human-readable capacity alert message. */
    @SerialName(value = "message") @Required val message: kotlin.String,
    /** UTC timestamp when the alert was evaluated. */
    @SerialName(value = "timestamp") @Required val timestamp: kotlin.time.Instant
) {
    /**
     * Triggered alert severity classification.
     *
     * @property value Wire string representation of [Severity].
     */
    @Serializable
    enum class Severity(/** Wire string representation of [Severity]. */ val value: kotlin.String) {
        /** Serialized [Severity] constant for `"INFO"`. */
        @SerialName(value = "INFO") INFO("INFO"),
        /** Serialized [Severity] constant for `"WARNING"`. */
        @SerialName(value = "WARNING") WARNING("WARNING"),
        /** Serialized [Severity] constant for `"CRITICAL"`. */
        @SerialName(value = "CRITICAL") CRITICAL("CRITICAL")
    }
}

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
 * Single row in the Use Case 2 (BEDS & POINTS) Surgical Scheduling MPAX optimization output.
 * @property program Non-cardiovascular ('BEDS') or cardiovascular ('POINTS') surgical program.
 * @property procedureGroup Elective surgical procedure cohort name.
 * @property recoveryUnit Primary post-operative recovery unit.
 * @property dayOfWeek Assigned weekday of surgery.
 * @property baselineCases Historical number of cases scheduled on this day.
 * @property optimizedCases MPAX-smoothed number of cases scheduled on this day.
 * @property expectedPostopLosDays JAX forecast mean post-operative length of stay in days.
 * @property expectedUnitOccupancy Expected recovery unit bed demand on this day.
 * @property unitCapacity Total recovery unit physical bed capacity.
 */
@Serializable
data class SurgicalBlockAssignmentRow(
    /** Non-cardiovascular ('BEDS') or cardiovascular ('POINTS') surgical program. */
    @SerialName(value = "program") @Required val program: SurgicalBlockAssignmentRow.Program,
    /** Elective surgical procedure cohort name. */
    @SerialName(value = "procedure_group") @Required val procedureGroup: kotlin.String,
    /** Primary post-operative recovery unit. */
    @SerialName(value = "recovery_unit") @Required val recoveryUnit: kotlin.String,
    /** Assigned weekday of surgery. */
    @SerialName(value = "day_of_week") @Required val dayOfWeek: SurgicalBlockAssignmentRow.DayOfWeek,
    /** Historical number of cases scheduled on this day. */
    @SerialName(value = "baseline_cases") @Required val baselineCases: kotlin.Double,
    /** MPAX-smoothed number of cases scheduled on this day. */
    @SerialName(value = "optimized_cases") @Required val optimizedCases: kotlin.Double,
    /** JAX forecast mean post-operative length of stay in days. */
    @SerialName(value = "expected_postop_los_days") @Required val expectedPostopLosDays: kotlin.Double,
    /** Expected recovery unit bed demand on this day. */
    @SerialName(value = "expected_unit_occupancy") @Required val expectedUnitOccupancy: kotlin.Double,
    /** Total recovery unit physical bed capacity. */
    @SerialName(value = "unit_capacity") @Required val unitCapacity: kotlin.Int
) {
    /**
     * Non-cardiovascular ('BEDS') or cardiovascular ('POINTS') surgical program.
     *
     * @property value Wire string representation of [Program].
     */
    @Serializable
    enum class Program(/** Wire string representation of [Program]. */ val value: kotlin.String) {
        /** Serialized [Program] constant for `"BEDS"`. */
        @SerialName(value = "BEDS") BEDS("BEDS"),
        /** Serialized [Program] constant for `"POINTS"`. */
        @SerialName(value = "POINTS") POINTS("POINTS")
    }
    /**
     * Assigned weekday of surgery.
     *
     * @property value Wire string representation of [DayOfWeek].
     */
    @Serializable
    enum class DayOfWeek(/** Wire string representation of [DayOfWeek]. */ val value: kotlin.String) {
        /** Serialized [DayOfWeek] constant for `"Mon"`. */
        @SerialName(value = "Mon") Mon("Mon"),
        /** Serialized [DayOfWeek] constant for `"Tue"`. */
        @SerialName(value = "Tue") Tue("Tue"),
        /** Serialized [DayOfWeek] constant for `"Wed"`. */
        @SerialName(value = "Wed") Wed("Wed"),
        /** Serialized [DayOfWeek] constant for `"Thu"`. */
        @SerialName(value = "Thu") Thu("Thu"),
        /** Serialized [DayOfWeek] constant for `"Fri"`. */
        @SerialName(value = "Fri") Fri("Fri")
    }
}

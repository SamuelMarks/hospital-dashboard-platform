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

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Enumerated OpenAPI values for [QuickActionType].
 *
 * @property value Wire string representation of [QuickActionType].
 */
@Serializable
enum class QuickActionType(/** Wire string representation of [QuickActionType]. */ val value: kotlin.String) {

    /** Serialized [QuickActionType] constant for `"patient_days_by_unit"`. */
    @SerialName(value = "patient_days_by_unit")
    patient_days_by_unit("patient_days_by_unit"),

    /** Serialized [QuickActionType] constant for `"patient_days_by_service"`. */
    @SerialName(value = "patient_days_by_service")
    patient_days_by_service("patient_days_by_service"),

    /** Serialized [QuickActionType] constant for `"combined_analysis"`. */
    @SerialName(value = "combined_analysis")
    combined_analysis("combined_analysis"),

    /** Serialized [QuickActionType] constant for `"summary_statistics"`. */
    @SerialName(value = "summary_statistics")
    summary_statistics("summary_statistics"),

    /** Serialized [QuickActionType] constant for `"optimize_service_units"`. */
    @SerialName(value = "optimize_service_units")
    optimize_service_units("optimize_service_units"),

    /** Serialized [QuickActionType] constant for `"smooth_surgical_schedule"`. */
    @SerialName(value = "smooth_surgical_schedule")
    smooth_surgical_schedule("smooth_surgical_schedule"),

    /** Serialized [QuickActionType] constant for `"optimize_nurse_staffing"`. */
    @SerialName(value = "optimize_nurse_staffing")
    optimize_nurse_staffing("optimize_nurse_staffing");

    /**
     * Returns the wire string representation of this [QuickActionType].
     *
     * @return Wire value string defined in the OpenAPI schema.
     */
    override fun toString(): kotlin.String = value

    /**
     * Companion encoding and case-insensitive decoding helpers for [QuickActionType].
     */
    companion object {
        /**
         * Converts [data] to its wire string representation, or `null` when [data] is `null`.
         *
         * @param data Optional [QuickActionType] instance to encode.
         * @return Wire string or `null`.
         */
        fun encode(data: QuickActionType?): kotlin.String? = data?.toString()

        /**
         * Parses [data] into a matching [QuickActionType] constant, or `null` if unrecognized.
         *
         * @param data Raw wire string representation.
         * @return Matching [QuickActionType] entry or `null`.
         */
        fun decode(data: kotlin.String?): QuickActionType? = data?.let { raw ->
            val normalizedData = raw.lowercase()
            entries.firstOrNull { entry ->
                raw == entry.toString() || normalizedData == entry.toString().lowercase()
            }
        }
    }
}

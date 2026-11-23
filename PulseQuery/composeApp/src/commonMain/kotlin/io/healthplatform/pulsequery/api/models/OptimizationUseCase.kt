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
 * Enumerated OpenAPI values for [OptimizationUseCase].
 *
 * @property value Wire string representation of [OptimizationUseCase].
 */
@Serializable
enum class OptimizationUseCase(/** Wire string representation of [OptimizationUseCase]. */ val value: kotlin.String) {

    /** Serialized [OptimizationUseCase] constant for `"service_unit"`. */
    @SerialName(value = "service_unit")
    service_unit("service_unit"),

    /** Serialized [OptimizationUseCase] constant for `"surgical_scheduling"`. */
    @SerialName(value = "surgical_scheduling")
    surgical_scheduling("surgical_scheduling"),

    /** Serialized [OptimizationUseCase] constant for `"staffing_optimization"`. */
    @SerialName(value = "staffing_optimization")
    staffing_optimization("staffing_optimization");

    /**
     * Returns the wire string representation of this [OptimizationUseCase].
     *
     * @return Wire value string defined in the OpenAPI schema.
     */
    override fun toString(): kotlin.String = value

    /**
     * Companion encoding and case-insensitive decoding helpers for [OptimizationUseCase].
     */
    companion object {
        /**
         * Converts [data] to its wire string representation, or `null` when [data] is `null`.
         *
         * @param data Optional [OptimizationUseCase] instance to encode.
         * @return Wire string or `null`.
         */
        fun encode(data: OptimizationUseCase?): kotlin.String? = data?.toString()

        /**
         * Parses [data] into a matching [OptimizationUseCase] constant, or `null` if unrecognized.
         *
         * @param data Raw wire string representation.
         * @return Matching [OptimizationUseCase] entry or `null`.
         */
        fun decode(data: kotlin.String?): OptimizationUseCase? = data?.let { raw ->
            val normalizedData = raw.lowercase()
            entries.firstOrNull { entry ->
                raw == entry.toString() || normalizedData == entry.toString().lowercase()
            }
        }
    }
}

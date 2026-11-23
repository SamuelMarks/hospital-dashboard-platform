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
 * Severity classification for bed occupancy alerts.
 * @property value Wire string representation of [AlertSeverity].
 */
@Serializable
enum class AlertSeverity(/** Wire string representation of [AlertSeverity]. */ val value: kotlin.String) {

    /** Serialized [AlertSeverity] constant for `"INFO"`. */
    @SerialName(value = "INFO")
    INFO("INFO"),

    /** Serialized [AlertSeverity] constant for `"WARNING"`. */
    @SerialName(value = "WARNING")
    WARNING("WARNING"),

    /** Serialized [AlertSeverity] constant for `"CRITICAL"`. */
    @SerialName(value = "CRITICAL")
    CRITICAL("CRITICAL");

    /**
     * Returns the wire string representation of this [AlertSeverity].
     *
     * @return Wire value string defined in the OpenAPI schema.
     */
    override fun toString(): kotlin.String = value

    /**
     * Companion encoding and case-insensitive decoding helpers for [AlertSeverity].
     */
    companion object {
        /**
         * Converts [data] to its wire string representation, or `null` when [data] is `null`.
         *
         * @param data Optional [AlertSeverity] instance to encode.
         * @return Wire string or `null`.
         */
        fun encode(data: AlertSeverity?): kotlin.String? = data?.toString()

        /**
         * Parses [data] into a matching [AlertSeverity] constant, or `null` if unrecognized.
         *
         * @param data Raw wire string representation.
         * @return Matching [AlertSeverity] entry or `null`.
         */
        fun decode(data: kotlin.String?): AlertSeverity? = data?.let { raw ->
            val normalizedData = raw.lowercase()
            entries.firstOrNull { entry ->
                raw == entry.toString() || normalizedData == entry.toString().lowercase()
            }
        }
    }
}

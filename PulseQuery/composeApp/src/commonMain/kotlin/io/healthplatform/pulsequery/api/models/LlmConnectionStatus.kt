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
 * Enumerated OpenAPI values for [LlmConnectionStatus].
 *
 * @property value Wire string representation of [LlmConnectionStatus].
 */
@Serializable
enum class LlmConnectionStatus(/** Wire string representation of [LlmConnectionStatus]. */ val value: kotlin.String) {

    /** Serialized [LlmConnectionStatus] constant for `"connected"`. */
    @SerialName(value = "connected")
    connected("connected"),

    /** Serialized [LlmConnectionStatus] constant for `"degraded"`. */
    @SerialName(value = "degraded")
    degraded("degraded"),

    /** Serialized [LlmConnectionStatus] constant for `"offline"`. */
    @SerialName(value = "offline")
    offline("offline"),

    /** Serialized [LlmConnectionStatus] constant for `"unconfigured"`. */
    @SerialName(value = "unconfigured")
    unconfigured("unconfigured"),

    /** Serialized [LlmConnectionStatus] constant for `"auth_error"`. */
    @SerialName(value = "auth_error")
    auth_error("auth_error"),

    /** Serialized [LlmConnectionStatus] constant for `"crashed"`. */
    @SerialName(value = "crashed")
    crashed("crashed"),

    /** Serialized [LlmConnectionStatus] constant for `"error"`. */
    @SerialName(value = "error")
    error("error");

    /**
     * Returns the wire string representation of this [LlmConnectionStatus].
     *
     * @return Wire value string defined in the OpenAPI schema.
     */
    override fun toString(): kotlin.String = value

    /**
     * Companion encoding and case-insensitive decoding helpers for [LlmConnectionStatus].
     */
    companion object {
        /**
         * Converts [data] to its wire string representation, or `null` when [data] is `null`.
         *
         * @param data Optional [LlmConnectionStatus] instance to encode.
         * @return Wire string or `null`.
         */
        fun encode(data: LlmConnectionStatus?): kotlin.String? = data?.toString()

        /**
         * Parses [data] into a matching [LlmConnectionStatus] constant, or `null` if unrecognized.
         *
         * @param data Raw wire string representation.
         * @return Matching [LlmConnectionStatus] entry or `null`.
         */
        fun decode(data: kotlin.String?): LlmConnectionStatus? = data?.let { raw ->
            val normalizedData = raw.lowercase()
            entries.firstOrNull { entry ->
                raw == entry.toString() || normalizedData == entry.toString().lowercase()
            }
        }
    }
}

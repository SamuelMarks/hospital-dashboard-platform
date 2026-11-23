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
 * Enumerated OpenAPI values for [ProcessorType].
 *
 * @property value Wire string representation of [ProcessorType].
 */
@Serializable
enum class ProcessorType(/** Wire string representation of [ProcessorType]. */ val value: kotlin.String) {

    /** Serialized [ProcessorType] constant for `"SQL"`. */
    @SerialName(value = "SQL")
    SQL("SQL"),

    /** Serialized [ProcessorType] constant for `"OLLAMA"`. */
    @SerialName(value = "OLLAMA")
    OLLAMA("OLLAMA"),

    /** Serialized [ProcessorType] constant for `"ANY_LLM"`. */
    @SerialName(value = "ANY_LLM")
    ANY_LLM("ANY_LLM"),

    /** Serialized [ProcessorType] constant for `"GEMMA_4_SQL"`. */
    @SerialName(value = "GEMMA_4_SQL")
    GEMMA_4_SQL("GEMMA_4_SQL"),

    /** Serialized [ProcessorType] constant for `"GEMINI"`. */
    @SerialName(value = "GEMINI")
    GEMINI("GEMINI");

    /**
     * Returns the wire string representation of this [ProcessorType].
     *
     * @return Wire value string defined in the OpenAPI schema.
     */
    override fun toString(): kotlin.String = value

    /**
     * Companion encoding and case-insensitive decoding helpers for [ProcessorType].
     */
    companion object {
        /**
         * Converts [data] to its wire string representation, or `null` when [data] is `null`.
         *
         * @param data Optional [ProcessorType] instance to encode.
         * @return Wire string or `null`.
         */
        fun encode(data: ProcessorType?): kotlin.String? = data?.toString()

        /**
         * Parses [data] into a matching [ProcessorType] constant, or `null` if unrecognized.
         *
         * @param data Raw wire string representation.
         * @return Matching [ProcessorType] entry or `null`.
         */
        fun decode(data: kotlin.String?): ProcessorType? = data?.let { raw ->
            val normalizedData = raw.lowercase()
            entries.firstOrNull { entry ->
                raw == entry.toString() || normalizedData == entry.toString().lowercase()
            }
        }
    }
}

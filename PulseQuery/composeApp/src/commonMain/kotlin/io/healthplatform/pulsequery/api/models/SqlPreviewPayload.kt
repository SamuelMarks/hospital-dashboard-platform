/**
 * Inline read-only DuckDB execution preview attached to a chat message or arena candidate.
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
import kotlinx.serialization.json.JsonObject

/**
 * Inline read-only DuckDB execution preview attached to a chat message or arena candidate.
 *
 * @property columns Ordered list of result column names.
 * @property data List of result rows represented as JSON objects.
 * @property rowCount Total number of rows returned.
 * @property executionMs Query execution wall-clock latency in milliseconds.
 * @property error Optional error message if DuckDB execution failed.
 */
@Serializable
data class SqlPreviewPayload(
    @SerialName(value = "columns") val columns: kotlin.collections.List<kotlin.String> = emptyList(),
    @SerialName(value = "data") val data: kotlin.collections.List<JsonObject> = emptyList(),
    @SerialName(value = "row_count") val rowCount: kotlin.Int = 0,
    @SerialName(value = "execution_ms") val executionMs: kotlin.Int = 0,
    @SerialName(value = "error") val error: kotlin.String? = null
)

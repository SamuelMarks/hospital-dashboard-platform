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

import io.healthplatform.pulsequery.api.infrastructure.JsonObjectSerializer
import io.healthplatform.pulsequery.api.infrastructure.JsonObjectWriter
import io.healthplatform.pulsequery.api.infrastructure.optField
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Aggregated connection health summary across all configured LLM models and read-only DuckDB.
 * @property overallStatus Aggregate connection status across configured models.
 * @property activeCount Total number of configured or discovered models evaluated.
 * @property healthyCount Number of models reporting 'connected' status.
 * @property unhealthyCount Number of models with offline, auth, or crash errors.
 * @property mockMode True if no live LLM providers are configured and synthetic fallback mode is active.
 * @property duckdbReadonlyReady True if the read-only DuckDB analytics connection is healthy.
 * @property providers Per-model connection probe results.
 */
@Serializable(with = LlmHealthSummaryResponse.Codec::class)
data class LlmHealthSummaryResponse(
    /** Aggregate connection status across configured models. */
    @SerialName(value = "overall_status") val overallStatus: LlmConnectionStatus? = null,
    /** Total number of configured or discovered models evaluated. */
    @SerialName(value = "active_count") val activeCount: kotlin.Int? = 0,
    /** Number of models reporting 'connected' status. */
    @SerialName(value = "healthy_count") val healthyCount: kotlin.Int? = 0,
    /** Number of models with offline, auth, or crash errors. */
    @SerialName(value = "unhealthy_count") val unhealthyCount: kotlin.Int? = 0,
    /** True if no live LLM providers are configured and synthetic fallback mode is active. */
    @SerialName(value = "mock_mode") val mockMode: kotlin.Boolean? = false,
    /** True if the read-only DuckDB analytics connection is healthy. */
    @SerialName(value = "duckdb_readonly_ready") val duckdbReadonlyReady: kotlin.Boolean? = true,
    /** Per-model connection probe results. */
    @SerialName(value = "providers") val providers: kotlin.collections.List<LlmProviderHealthResponse>? = null
) {
    /** JSON object codec for [LlmHealthSummaryResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<LlmHealthSummaryResponse>(
        "io.healthplatform.pulsequery.api.models.LlmHealthSummaryResponse"
    ) {
        /** Serializer for `overall_status`. */
        private val f0_overallStatusSer = LlmConnectionStatus.serializer().nullable
        /** Serializer for `active_count`. */
        private val f1_activeCountSer = Int.serializer().nullable
        /** Serializer for `healthy_count`. */
        private val f2_healthyCountSer = Int.serializer().nullable
        /** Serializer for `unhealthy_count`. */
        private val f3_unhealthyCountSer = Int.serializer().nullable
        /** Serializer for `mock_mode`. */
        private val f4_mockModeSer = Boolean.serializer().nullable
        /** Serializer for `duckdb_readonly_ready`. */
        private val f5_duckdbReadonlyReadySer = Boolean.serializer().nullable
        /** Serializer for `providers`. */
        private val f6_providersSer = ListSerializer(LlmProviderHealthResponse.serializer()).nullable

        /**
         * Decodes a [LlmHealthSummaryResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [LlmHealthSummaryResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): LlmHealthSummaryResponse =
            LlmHealthSummaryResponse(
                overallStatus = obj.optField(json, "overall_status", f0_overallStatusSer, null),
                activeCount = obj.optField(json, "active_count", f1_activeCountSer, 0),
                healthyCount = obj.optField(json, "healthy_count", f2_healthyCountSer, 0),
                unhealthyCount = obj.optField(json, "unhealthy_count", f3_unhealthyCountSer, 0),
                mockMode = obj.optField(json, "mock_mode", f4_mockModeSer, false),
                duckdbReadonlyReady = obj.optField(json, "duckdb_readonly_ready", f5_duckdbReadonlyReadySer, true),
                providers = obj.optField(json, "providers", f6_providersSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [LlmHealthSummaryResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: LlmHealthSummaryResponse) {
            writer.put("overall_status", f0_overallStatusSer, value.overallStatus, null)
            writer.put("active_count", f1_activeCountSer, value.activeCount, 0)
            writer.put("healthy_count", f2_healthyCountSer, value.healthyCount, 0)
            writer.put("unhealthy_count", f3_unhealthyCountSer, value.unhealthyCount, 0)
            writer.put("mock_mode", f4_mockModeSer, value.mockMode, false)
            writer.put("duckdb_readonly_ready", f5_duckdbReadonlyReadySer, value.duckdbReadonlyReady, true)
            writer.put("providers", f6_providersSer, value.providers, null)
        }
    }
}

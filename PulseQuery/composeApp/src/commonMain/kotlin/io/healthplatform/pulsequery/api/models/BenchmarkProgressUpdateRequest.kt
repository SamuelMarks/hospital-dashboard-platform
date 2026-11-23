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
import io.healthplatform.pulsequery.api.infrastructure.reqField
import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Request payload for updating active benchmark execution progress telemetry.
 * @property active True while a benchmark evaluation run is actively executing.
 * @property completed Number of benchmark scenarios evaluated so far.
 * @property total Total benchmark scenarios scheduled in the active run.
 * @property currentModel Identifier of the model currently being evaluated.
 * @property currentStatus Human-readable step or status message.
 * @property etaSeconds Estimated seconds remaining until completion.
 */
@Serializable(with = BenchmarkProgressUpdateRequest.Codec::class)
data class BenchmarkProgressUpdateRequest(
    /** True while a benchmark evaluation run is actively executing. */
    @SerialName(value = "active") @Required val active: kotlin.Boolean,
    /** Number of benchmark scenarios evaluated so far. */
    @SerialName(value = "completed") @Required val completed: kotlin.Int,
    /** Total benchmark scenarios scheduled in the active run. */
    @SerialName(value = "total") @Required val total: kotlin.Int,
    /** Identifier of the model currently being evaluated. */
    @SerialName(value = "current_model") @Required val currentModel: kotlin.String,
    /** Human-readable step or status message. */
    @SerialName(value = "current_status") @Required val currentStatus: kotlin.String,
    /** Estimated seconds remaining until completion. */
    @SerialName(value = "eta_seconds") val etaSeconds: kotlin.Int? = 0
) {
    /** JSON object codec for [BenchmarkProgressUpdateRequest] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<BenchmarkProgressUpdateRequest>(
        "io.healthplatform.pulsequery.api.models.BenchmarkProgressUpdateRequest"
    ) {
        /** Serializer for `active`. */
        private val f0_activeSer = Boolean.serializer()
        /** Serializer for `completed`. */
        private val f1_completedSer = Int.serializer()
        /** Serializer for `total`. */
        private val f2_totalSer = Int.serializer()
        /** Serializer for `current_model`. */
        private val f3_currentModelSer = String.serializer()
        /** Serializer for `current_status`. */
        private val f4_currentStatusSer = String.serializer()
        /** Serializer for `eta_seconds`. */
        private val f5_etaSecondsSer = Int.serializer().nullable

        /**
         * Decodes a [BenchmarkProgressUpdateRequest] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [BenchmarkProgressUpdateRequest] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): BenchmarkProgressUpdateRequest =
            BenchmarkProgressUpdateRequest(
                active = obj.reqField(json, "active", f0_activeSer),
                completed = obj.reqField(json, "completed", f1_completedSer),
                total = obj.reqField(json, "total", f2_totalSer),
                currentModel = obj.reqField(json, "current_model", f3_currentModelSer),
                currentStatus = obj.reqField(json, "current_status", f4_currentStatusSer),
                etaSeconds = obj.optField(json, "eta_seconds", f5_etaSecondsSer, 0)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [BenchmarkProgressUpdateRequest] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: BenchmarkProgressUpdateRequest) {
            writer.putReq("active", f0_activeSer, value.active)
            writer.putReq("completed", f1_completedSer, value.completed)
            writer.putReq("total", f2_totalSer, value.total)
            writer.putReq("current_model", f3_currentModelSer, value.currentModel)
            writer.putReq("current_status", f4_currentStatusSer, value.currentStatus)
            writer.put("eta_seconds", f5_etaSecondsSer, value.etaSeconds, 0)
        }
    }
}

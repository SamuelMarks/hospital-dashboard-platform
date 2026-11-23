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
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlin.time.Instant

/**
 * Response schema containing the experiment UUID and anonymized Arena candidates.
 * @property promptText Natural-language analytical question submitted by the user.
 * @property id Unique database UUID of the experiment.
 * @property userId UUID of the user who initiated the experiment.
 * @property createdAt UTC timestamp when the experiment was created.
 * @property promptStrategy Wire `prompt_strategy` attribute defined by the [ExperimentResponse] OpenAPI schema.
 * @property candidates Anonymized competing SQL candidates.
 */
@Serializable(with = ExperimentResponse.Codec::class)
data class ExperimentResponse(
    /** Natural-language analytical question submitted by the user. */
    @SerialName(value = "prompt_text") @Required val promptText: kotlin.String,
    /** Unique database UUID of the experiment. */
    @SerialName(value = "id") @Required val id: kotlin.String,
    /** UUID of the user who initiated the experiment. */
    @SerialName(value = "user_id") @Required val userId: kotlin.String,
    /** UTC timestamp when the experiment was created. */
    @SerialName(value = "created_at") @Required val createdAt: kotlin.time.Instant,
    /** Wire `prompt_strategy` attribute defined by the [ExperimentResponse] OpenAPI schema. */
    @SerialName(value = "prompt_strategy") val promptStrategy: kotlin.String? = null,
    /** Anonymized competing SQL candidates. */
    @SerialName(value = "candidates") val candidates: kotlin.collections.List<ModelCandidateResponse>? = null
) {
    /** JSON object codec for [ExperimentResponse] eliminating synthetic constructor bitmask branches. */
    @OptIn(kotlin.time.ExperimentalTime::class)
    object Codec : JsonObjectSerializer<ExperimentResponse>(
        "io.healthplatform.pulsequery.api.models.ExperimentResponse"
    ) {
        /** Serializer for `prompt_text`. */
        private val f0_promptTextSer = String.serializer()
        /** Serializer for `id`. */
        private val f1_idSer = String.serializer()
        /** Serializer for `user_id`. */
        private val f2_userIdSer = String.serializer()
        /** Serializer for `created_at`. */
        private val f3_createdAtSer = Instant.serializer()
        /** Serializer for `prompt_strategy`. */
        private val f4_promptStrategySer = String.serializer().nullable
        /** Serializer for `candidates`. */
        private val f5_candidatesSer = ListSerializer(ModelCandidateResponse.serializer()).nullable

        /**
         * Decodes a [ExperimentResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [ExperimentResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): ExperimentResponse =
            ExperimentResponse(
                promptText = obj.reqField(json, "prompt_text", f0_promptTextSer),
                id = obj.reqField(json, "id", f1_idSer),
                userId = obj.reqField(json, "user_id", f2_userIdSer),
                createdAt = obj.reqField(json, "created_at", f3_createdAtSer),
                promptStrategy = obj.optField(json, "prompt_strategy", f4_promptStrategySer, null),
                candidates = obj.optField(json, "candidates", f5_candidatesSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [ExperimentResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: ExperimentResponse) {
            writer.putReq("prompt_text", f0_promptTextSer, value.promptText)
            writer.putReq("id", f1_idSer, value.id)
            writer.putReq("user_id", f2_userIdSer, value.userId)
            writer.putReq("created_at", f3_createdAtSer, value.createdAt)
            writer.put("prompt_strategy", f4_promptStrategySer, value.promptStrategy, null)
            writer.put("candidates", f5_candidatesSer, value.candidates, null)
        }
    }
}

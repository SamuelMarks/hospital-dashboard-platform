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
 * Full state of an iterative Hospital Optimization session including its history of turns.
 * @property id Session UUID string.
 * @property userId Owner user UUID string.
 * @property useCase Session optimization use case.
 * @property institutionId Partner hospital institution identifier.
 * @property title Session display title.
 * @property createdAt UTC session creation timestamp.
 * @property updatedAt UTC session last update timestamp.
 * @property latestSolution Most recent JAX/MPAX solution payload.
 * @property iterations Chronological list of conversational optimization turns.
 */
@Serializable(with = OptimizationSessionResponse.Codec::class)
data class OptimizationSessionResponse(
    /** Session UUID string. */
    @SerialName(value = "id") @Required val id: kotlin.String,
    /** Owner user UUID string. */
    @SerialName(value = "user_id") @Required val userId: kotlin.String,
    /** Session optimization use case. */
    @SerialName(value = "use_case") @Required val useCase: OptimizationUseCase,
    /** Partner hospital institution identifier. */
    @SerialName(value = "institution_id") @Required val institutionId: kotlin.String,
    /** Session display title. */
    @SerialName(value = "title") @Required val title: kotlin.String,
    /** UTC session creation timestamp. */
    @SerialName(value = "created_at") @Required val createdAt: kotlin.time.Instant,
    /** UTC session last update timestamp. */
    @SerialName(value = "updated_at") @Required val updatedAt: kotlin.time.Instant,
    /** Most recent JAX/MPAX solution payload. */
    @SerialName(value = "latest_solution") val latestSolution: OptimizationSolutionPayload? = null,
    /** Chronological list of conversational optimization turns. */
    @SerialName(value = "iterations") val iterations: kotlin.collections.List<OptimizationIterationResponse>? = null
) {
    /** JSON object codec for [OptimizationSessionResponse] eliminating synthetic constructor bitmask branches. */
    @OptIn(kotlin.time.ExperimentalTime::class)
    object Codec : JsonObjectSerializer<OptimizationSessionResponse>(
        "io.healthplatform.pulsequery.api.models.OptimizationSessionResponse"
    ) {
        /** Serializer for `id`. */
        private val f0_idSer = String.serializer()
        /** Serializer for `user_id`. */
        private val f1_userIdSer = String.serializer()
        /** Serializer for `use_case`. */
        private val f2_useCaseSer = OptimizationUseCase.serializer()
        /** Serializer for `institution_id`. */
        private val f3_institutionIdSer = String.serializer()
        /** Serializer for `title`. */
        private val f4_titleSer = String.serializer()
        /** Serializer for `created_at`. */
        private val f5_createdAtSer = Instant.serializer()
        /** Serializer for `updated_at`. */
        private val f6_updatedAtSer = Instant.serializer()
        /** Serializer for `latest_solution`. */
        private val f7_latestSolutionSer = OptimizationSolutionPayload.serializer().nullable
        /** Serializer for `iterations`. */
        private val f8_iterationsSer = ListSerializer(OptimizationIterationResponse.serializer()).nullable

        /**
         * Decodes a [OptimizationSessionResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [OptimizationSessionResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): OptimizationSessionResponse =
            OptimizationSessionResponse(
                id = obj.reqField(json, "id", f0_idSer),
                userId = obj.reqField(json, "user_id", f1_userIdSer),
                useCase = obj.reqField(json, "use_case", f2_useCaseSer),
                institutionId = obj.reqField(json, "institution_id", f3_institutionIdSer),
                title = obj.reqField(json, "title", f4_titleSer),
                createdAt = obj.reqField(json, "created_at", f5_createdAtSer),
                updatedAt = obj.reqField(json, "updated_at", f6_updatedAtSer),
                latestSolution = obj.optField(json, "latest_solution", f7_latestSolutionSer, null),
                iterations = obj.optField(json, "iterations", f8_iterationsSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [OptimizationSessionResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: OptimizationSessionResponse) {
            writer.putReq("id", f0_idSer, value.id)
            writer.putReq("user_id", f1_userIdSer, value.userId)
            writer.putReq("use_case", f2_useCaseSer, value.useCase)
            writer.putReq("institution_id", f3_institutionIdSer, value.institutionId)
            writer.putReq("title", f4_titleSer, value.title)
            writer.putReq("created_at", f5_createdAtSer, value.createdAt)
            writer.putReq("updated_at", f6_updatedAtSer, value.updatedAt)
            writer.put("latest_solution", f7_latestSolutionSer, value.latestSolution, null)
            writer.put("iterations", f8_iterationsSer, value.iterations, null)
        }
    }
}

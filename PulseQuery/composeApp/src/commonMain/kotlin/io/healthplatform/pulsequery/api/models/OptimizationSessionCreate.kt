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
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Request payload to create a new iterative Hospital Optimization session.
 * @property useCase Clinical optimization use case ('service_unit', 'surgical_scheduling', or 'staffing_optimization').
 * @property institutionId Partner hospital institution profile identifier.
 * @property title Optional custom session title.
 * @property initialPrompt Optional initial natural-language instruction to execute immediately.
 * @property modelId Default LLM or LiteRT model identifier for the session.
 */
@Serializable(with = OptimizationSessionCreate.Codec::class)
data class OptimizationSessionCreate(
    /** Clinical optimization use case ('service_unit', 'surgical_scheduling', or 'staffing_optimization'). */
    @SerialName(value = "use_case") val useCase: OptimizationUseCase? = null,
    /** Partner hospital institution profile identifier. */
    @SerialName(value = "institution_id") val institutionId: kotlin.String? = "stanford_childrens",
    /** Optional custom session title. */
    @SerialName(value = "title") val title: kotlin.String? = null,
    /** Optional initial natural-language instruction to execute immediately. */
    @SerialName(value = "initial_prompt") val initialPrompt: kotlin.String? = null,
    /** Default LLM or LiteRT model identifier for the session. */
    @SerialName(value = "model_id") val modelId: kotlin.String? = "gemini-2.5-pro"
) {
    /** JSON object codec for [OptimizationSessionCreate] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<OptimizationSessionCreate>(
        "io.healthplatform.pulsequery.api.models.OptimizationSessionCreate"
    ) {
        /** Serializer for `use_case`. */
        private val f0_useCaseSer = OptimizationUseCase.serializer().nullable
        /** Serializer for `institution_id`. */
        private val f1_institutionIdSer = String.serializer().nullable
        /** Serializer for `title`. */
        private val f2_titleSer = String.serializer().nullable
        /** Serializer for `initial_prompt`. */
        private val f3_initialPromptSer = String.serializer().nullable
        /** Serializer for `model_id`. */
        private val f4_modelIdSer = String.serializer().nullable

        /**
         * Decodes a [OptimizationSessionCreate] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [OptimizationSessionCreate] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): OptimizationSessionCreate =
            OptimizationSessionCreate(
                useCase = obj.optField(json, "use_case", f0_useCaseSer, null),
                institutionId = obj.optField(json, "institution_id", f1_institutionIdSer, "stanford_childrens"),
                title = obj.optField(json, "title", f2_titleSer, null),
                initialPrompt = obj.optField(json, "initial_prompt", f3_initialPromptSer, null),
                modelId = obj.optField(json, "model_id", f4_modelIdSer, "gemini-2.5-pro")
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [OptimizationSessionCreate] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: OptimizationSessionCreate) {
            writer.put("use_case", f0_useCaseSer, value.useCase, null)
            writer.put("institution_id", f1_institutionIdSer, value.institutionId, "stanford_childrens")
            writer.put("title", f2_titleSer, value.title, null)
            writer.put("initial_prompt", f3_initialPromptSer, value.initialPrompt, null)
            writer.put("model_id", f4_modelIdSer, value.modelId, "gemini-2.5-pro")
        }
    }
}

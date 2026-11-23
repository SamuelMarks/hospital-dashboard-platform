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
 * Stateless request payload for solving any of the three JAX/MPAX clinical optimization models directly.
 * @property useCase Clinical optimization use case to solve.
 * @property institutionId Partner hospital institution profile identifier.
 * @property prompt Optional natural-language constraint instruction to parse and apply.
 * @property modelId LLM or LiteRT model identifier used when translating prompt.
 * @property serviceConstraints Explicit Use Case 1 linear constraints.
 * @property surgicalConstraints Explicit Use Case 2 linear constraints.
 * @property staffingConstraints Explicit Use Case 3 linear constraints.
 */
@Serializable(with = OptimizationSolveRequest.Codec::class)
data class OptimizationSolveRequest(
    /** Clinical optimization use case to solve. */
    @SerialName(value = "use_case") val useCase: OptimizationUseCase? = null,
    /** Partner hospital institution profile identifier. */
    @SerialName(value = "institution_id") val institutionId: kotlin.String? = "stanford_childrens",
    /** Optional natural-language constraint instruction to parse and apply. */
    @SerialName(value = "prompt") val prompt: kotlin.String? = null,
    /** LLM or LiteRT model identifier used when translating prompt. */
    @SerialName(value = "model_id") val modelId: kotlin.String? = "gemini-2.5-pro",
    /** Explicit Use Case 1 linear constraints. */
    @SerialName(value = "service_constraints") val serviceConstraints: kotlin.collections.List<ServiceUnitConstraint>? = null,
    /** Explicit Use Case 2 linear constraints. */
    @SerialName(value = "surgical_constraints") val surgicalConstraints: kotlin.collections.List<SurgicalScheduleConstraint>? = null,
    /** Explicit Use Case 3 linear constraints. */
    @SerialName(value = "staffing_constraints") val staffingConstraints: kotlin.collections.List<StaffingConstraint>? = null
) {
    /** JSON object codec for [OptimizationSolveRequest] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<OptimizationSolveRequest>(
        "io.healthplatform.pulsequery.api.models.OptimizationSolveRequest"
    ) {
        /** Serializer for `use_case`. */
        private val f0_useCaseSer = OptimizationUseCase.serializer().nullable
        /** Serializer for `institution_id`. */
        private val f1_institutionIdSer = String.serializer().nullable
        /** Serializer for `prompt`. */
        private val f2_promptSer = String.serializer().nullable
        /** Serializer for `model_id`. */
        private val f3_modelIdSer = String.serializer().nullable
        /** Serializer for `service_constraints`. */
        private val f4_serviceConstraintsSer = ListSerializer(ServiceUnitConstraint.serializer()).nullable
        /** Serializer for `surgical_constraints`. */
        private val f5_surgicalConstraintsSer = ListSerializer(SurgicalScheduleConstraint.serializer()).nullable
        /** Serializer for `staffing_constraints`. */
        private val f6_staffingConstraintsSer = ListSerializer(StaffingConstraint.serializer()).nullable

        /**
         * Decodes a [OptimizationSolveRequest] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [OptimizationSolveRequest] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): OptimizationSolveRequest =
            OptimizationSolveRequest(
                useCase = obj.optField(json, "use_case", f0_useCaseSer, null),
                institutionId = obj.optField(json, "institution_id", f1_institutionIdSer, "stanford_childrens"),
                prompt = obj.optField(json, "prompt", f2_promptSer, null),
                modelId = obj.optField(json, "model_id", f3_modelIdSer, "gemini-2.5-pro"),
                serviceConstraints = obj.optField(json, "service_constraints", f4_serviceConstraintsSer, null),
                surgicalConstraints = obj.optField(json, "surgical_constraints", f5_surgicalConstraintsSer, null),
                staffingConstraints = obj.optField(json, "staffing_constraints", f6_staffingConstraintsSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [OptimizationSolveRequest] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: OptimizationSolveRequest) {
            writer.put("use_case", f0_useCaseSer, value.useCase, null)
            writer.put("institution_id", f1_institutionIdSer, value.institutionId, "stanford_childrens")
            writer.put("prompt", f2_promptSer, value.prompt, null)
            writer.put("model_id", f3_modelIdSer, value.modelId, "gemini-2.5-pro")
            writer.put("service_constraints", f4_serviceConstraintsSer, value.serviceConstraints, null)
            writer.put("surgical_constraints", f5_surgicalConstraintsSer, value.surgicalConstraints, null)
            writer.put("staffing_constraints", f6_staffingConstraintsSer, value.staffingConstraints, null)
        }
    }
}

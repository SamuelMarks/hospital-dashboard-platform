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

/**
 * Request payload for submitting a conversational prompt or constraint update in an active session.
 * @property prompt Natural-language instruction from the hospital decision maker.
 * @property quickActionId Optional Quick Action triggered alongside the turn.
 * @property modelId Selected LLM or LiteRT model identifier.
 * @property serviceConstraints Optional explicit Use Case 1 constraint overrides.
 * @property surgicalConstraints Optional explicit Use Case 2 constraint overrides.
 * @property staffingConstraints Optional explicit Use Case 3 constraint overrides.
 * @property resetConstraints If true, clears prior session constraints before applying the new turn.
 */
@Serializable(with = OptimizationIterationRequest.Codec::class)
data class OptimizationIterationRequest(
    /** Natural-language instruction from the hospital decision maker. */
    @SerialName(value = "prompt") @Required val prompt: kotlin.String,
    /** Optional Quick Action triggered alongside the turn. */
    @SerialName(value = "quick_action_id") val quickActionId: QuickActionType? = null,
    /** Selected LLM or LiteRT model identifier. */
    @SerialName(value = "model_id") val modelId: kotlin.String? = "gemini-2.5-pro",
    /** Optional explicit Use Case 1 constraint overrides. */
    @SerialName(value = "service_constraints") val serviceConstraints: kotlin.collections.List<ServiceUnitConstraint>? = null,
    /** Optional explicit Use Case 2 constraint overrides. */
    @SerialName(value = "surgical_constraints") val surgicalConstraints: kotlin.collections.List<SurgicalScheduleConstraint>? = null,
    /** Optional explicit Use Case 3 constraint overrides. */
    @SerialName(value = "staffing_constraints") val staffingConstraints: kotlin.collections.List<StaffingConstraint>? = null,
    /** If true, clears prior session constraints before applying the new turn. */
    @SerialName(value = "reset_constraints") val resetConstraints: kotlin.Boolean? = false
) {
    /** JSON object codec for [OptimizationIterationRequest] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<OptimizationIterationRequest>(
        "io.healthplatform.pulsequery.api.models.OptimizationIterationRequest"
    ) {
        /** Serializer for `prompt`. */
        private val f0_promptSer = String.serializer()
        /** Serializer for `quick_action_id`. */
        private val f1_quickActionIdSer = QuickActionType.serializer().nullable
        /** Serializer for `model_id`. */
        private val f2_modelIdSer = String.serializer().nullable
        /** Serializer for `service_constraints`. */
        private val f3_serviceConstraintsSer = ListSerializer(ServiceUnitConstraint.serializer()).nullable
        /** Serializer for `surgical_constraints`. */
        private val f4_surgicalConstraintsSer = ListSerializer(SurgicalScheduleConstraint.serializer()).nullable
        /** Serializer for `staffing_constraints`. */
        private val f5_staffingConstraintsSer = ListSerializer(StaffingConstraint.serializer()).nullable
        /** Serializer for `reset_constraints`. */
        private val f6_resetConstraintsSer = Boolean.serializer().nullable

        /**
         * Decodes a [OptimizationIterationRequest] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [OptimizationIterationRequest] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): OptimizationIterationRequest =
            OptimizationIterationRequest(
                prompt = obj.reqField(json, "prompt", f0_promptSer),
                quickActionId = obj.optField(json, "quick_action_id", f1_quickActionIdSer, null),
                modelId = obj.optField(json, "model_id", f2_modelIdSer, "gemini-2.5-pro"),
                serviceConstraints = obj.optField(json, "service_constraints", f3_serviceConstraintsSer, null),
                surgicalConstraints = obj.optField(json, "surgical_constraints", f4_surgicalConstraintsSer, null),
                staffingConstraints = obj.optField(json, "staffing_constraints", f5_staffingConstraintsSer, null),
                resetConstraints = obj.optField(json, "reset_constraints", f6_resetConstraintsSer, false)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [OptimizationIterationRequest] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: OptimizationIterationRequest) {
            writer.putReq("prompt", f0_promptSer, value.prompt)
            writer.put("quick_action_id", f1_quickActionIdSer, value.quickActionId, null)
            writer.put("model_id", f2_modelIdSer, value.modelId, "gemini-2.5-pro")
            writer.put("service_constraints", f3_serviceConstraintsSer, value.serviceConstraints, null)
            writer.put("surgical_constraints", f4_surgicalConstraintsSer, value.surgicalConstraints, null)
            writer.put("staffing_constraints", f5_staffingConstraintsSer, value.staffingConstraints, null)
            writer.put("reset_constraints", f6_resetConstraintsSer, value.resetConstraints, false)
        }
    }
}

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
 * Response representing a completed conversational optimization iteration.
 * @property id Unique iteration UUID string.
 * @property sessionId Parent optimization session UUID string.
 * @property turnIndex 1-based sequential turn index.
 * @property userPrompt Submitted user prompt.
 * @property modelId Model identifier that translated constraints and explained the solution.
 * @property assistantExplanation Transparent, clinician-friendly explanation of the MPAX optimization result.
 * @property solution Deterministic JAX/MPAX solution and DES baseline evaluation.
 * @property latencyMs End-to-end turn execution time in milliseconds.
 * @property createdAt UTC turn completion timestamp.
 * @property quickActionId Optional Quick Action identifier.
 * @property followUpSuggestions Suggested next-step prompts for iterative refinement.
 * @property clarifyingQuestions Clarifying questions surfaced when user specifications are ambiguous.
 */
@Serializable(with = OptimizationIterationResponse.Codec::class)
data class OptimizationIterationResponse(
    /** Unique iteration UUID string. */
    @SerialName(value = "id") @Required val id: kotlin.String,
    /** Parent optimization session UUID string. */
    @SerialName(value = "session_id") @Required val sessionId: kotlin.String,
    /** 1-based sequential turn index. */
    @SerialName(value = "turn_index") @Required val turnIndex: kotlin.Int,
    /** Submitted user prompt. */
    @SerialName(value = "user_prompt") @Required val userPrompt: kotlin.String,
    /** Model identifier that translated constraints and explained the solution. */
    @SerialName(value = "model_id") @Required val modelId: kotlin.String,
    /** Transparent, clinician-friendly explanation of the MPAX optimization result. */
    @SerialName(value = "assistant_explanation") @Required val assistantExplanation: kotlin.String,
    /** Deterministic JAX/MPAX solution and DES baseline evaluation. */
    @SerialName(value = "solution") @Required val solution: OptimizationSolutionPayload,
    /** End-to-end turn execution time in milliseconds. */
    @SerialName(value = "latency_ms") @Required val latencyMs: kotlin.Int,
    /** UTC turn completion timestamp. */
    @SerialName(value = "created_at") @Required val createdAt: kotlin.time.Instant,
    /** Optional Quick Action identifier. */
    @SerialName(value = "quick_action_id") val quickActionId: kotlin.String? = null,
    /** Suggested next-step prompts for iterative refinement. */
    @SerialName(value = "follow_up_suggestions") val followUpSuggestions: kotlin.collections.List<kotlin.String>? = null,
    /** Clarifying questions surfaced when user specifications are ambiguous. */
    @SerialName(value = "clarifying_questions") val clarifyingQuestions: kotlin.collections.List<kotlin.String>? = null
) {
    /** JSON object codec for [OptimizationIterationResponse] eliminating synthetic constructor bitmask branches. */
    @OptIn(kotlin.time.ExperimentalTime::class)
    object Codec : JsonObjectSerializer<OptimizationIterationResponse>(
        "io.healthplatform.pulsequery.api.models.OptimizationIterationResponse"
    ) {
        /** Serializer for `id`. */
        private val f0_idSer = String.serializer()
        /** Serializer for `session_id`. */
        private val f1_sessionIdSer = String.serializer()
        /** Serializer for `turn_index`. */
        private val f2_turnIndexSer = Int.serializer()
        /** Serializer for `user_prompt`. */
        private val f3_userPromptSer = String.serializer()
        /** Serializer for `model_id`. */
        private val f4_modelIdSer = String.serializer()
        /** Serializer for `assistant_explanation`. */
        private val f5_assistantExplanationSer = String.serializer()
        /** Serializer for `solution`. */
        private val f6_solutionSer = OptimizationSolutionPayload.serializer()
        /** Serializer for `latency_ms`. */
        private val f7_latencyMsSer = Int.serializer()
        /** Serializer for `created_at`. */
        private val f8_createdAtSer = Instant.serializer()
        /** Serializer for `quick_action_id`. */
        private val f9_quickActionIdSer = String.serializer().nullable
        /** Serializer for `follow_up_suggestions`. */
        private val f10_followUpSuggestionsSer = ListSerializer(String.serializer()).nullable
        /** Serializer for `clarifying_questions`. */
        private val f11_clarifyingQuestionsSer = ListSerializer(String.serializer()).nullable

        /**
         * Decodes a [OptimizationIterationResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [OptimizationIterationResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): OptimizationIterationResponse =
            OptimizationIterationResponse(
                id = obj.reqField(json, "id", f0_idSer),
                sessionId = obj.reqField(json, "session_id", f1_sessionIdSer),
                turnIndex = obj.reqField(json, "turn_index", f2_turnIndexSer),
                userPrompt = obj.reqField(json, "user_prompt", f3_userPromptSer),
                modelId = obj.reqField(json, "model_id", f4_modelIdSer),
                assistantExplanation = obj.reqField(json, "assistant_explanation", f5_assistantExplanationSer),
                solution = obj.reqField(json, "solution", f6_solutionSer),
                latencyMs = obj.reqField(json, "latency_ms", f7_latencyMsSer),
                createdAt = obj.reqField(json, "created_at", f8_createdAtSer),
                quickActionId = obj.optField(json, "quick_action_id", f9_quickActionIdSer, null),
                followUpSuggestions = obj.optField(json, "follow_up_suggestions", f10_followUpSuggestionsSer, null),
                clarifyingQuestions = obj.optField(json, "clarifying_questions", f11_clarifyingQuestionsSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [OptimizationIterationResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: OptimizationIterationResponse) {
            writer.putReq("id", f0_idSer, value.id)
            writer.putReq("session_id", f1_sessionIdSer, value.sessionId)
            writer.putReq("turn_index", f2_turnIndexSer, value.turnIndex)
            writer.putReq("user_prompt", f3_userPromptSer, value.userPrompt)
            writer.putReq("model_id", f4_modelIdSer, value.modelId)
            writer.putReq("assistant_explanation", f5_assistantExplanationSer, value.assistantExplanation)
            writer.putReq("solution", f6_solutionSer, value.solution)
            writer.putReq("latency_ms", f7_latencyMsSer, value.latencyMs)
            writer.putReq("created_at", f8_createdAtSer, value.createdAt)
            writer.put("quick_action_id", f9_quickActionIdSer, value.quickActionId, null)
            writer.put("follow_up_suggestions", f10_followUpSuggestionsSer, value.followUpSuggestions, null)
            writer.put("clarifying_questions", f11_clarifyingQuestionsSer, value.clarifyingQuestions, null)
        }
    }
}

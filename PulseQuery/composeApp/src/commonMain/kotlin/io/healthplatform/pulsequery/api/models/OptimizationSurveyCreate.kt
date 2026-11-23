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
 * Payload for submitting the structured qualitative & quantitative UX evaluation survey  mandated in `[Technical_addendum]_MPAX_PROJECT_PLAN.md`.
 * @property scoreVsManualProcess 1-5 rating comparing against the manual graduate-student email loop.
 * @property scoreVsOtherWorkflowTech 1-5 rating comparing against other hospital workflow technology.
 * @property interpretabilityScore 1-5 rating of result transparency and clinical interpretability.
 * @property sessionId Optional optimization session UUID being evaluated.
 * @property useCase Evaluated optimization use case.
 * @property roleCategory Clinical or operational role of the respondent.
 * @property qualitativeFeedback Free-text feedback on workflow impact and suggested improvements.
 */
@Serializable(with = OptimizationSurveyCreate.Codec::class)
data class OptimizationSurveyCreate(
    /** 1-5 rating comparing against the manual graduate-student email loop. */
    @SerialName(value = "score_vs_manual_process") @Required val scoreVsManualProcess: kotlin.Int,
    /** 1-5 rating comparing against other hospital workflow technology. */
    @SerialName(value = "score_vs_other_workflow_tech") @Required val scoreVsOtherWorkflowTech: kotlin.Int,
    /** 1-5 rating of result transparency and clinical interpretability. */
    @SerialName(value = "interpretability_score") @Required val interpretabilityScore: kotlin.Int,
    /** Optional optimization session UUID being evaluated. */
    @SerialName(value = "session_id") val sessionId: kotlin.String? = null,
    /** Evaluated optimization use case. */
    @SerialName(value = "use_case") val useCase: OptimizationUseCase? = null,
    /** Clinical or operational role of the respondent. */
    @SerialName(value = "role_category") val roleCategory: kotlin.String? = "Physician",
    /** Free-text feedback on workflow impact and suggested improvements. */
    @SerialName(value = "qualitative_feedback") val qualitativeFeedback: kotlin.String? = ""
) {
    /** JSON object codec for [OptimizationSurveyCreate] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<OptimizationSurveyCreate>(
        "io.healthplatform.pulsequery.api.models.OptimizationSurveyCreate"
    ) {
        /** Serializer for `score_vs_manual_process`. */
        private val f0_scoreVsManualProcessSer = Int.serializer()
        /** Serializer for `score_vs_other_workflow_tech`. */
        private val f1_scoreVsOtherWorkflowTechSer = Int.serializer()
        /** Serializer for `interpretability_score`. */
        private val f2_interpretabilityScoreSer = Int.serializer()
        /** Serializer for `session_id`. */
        private val f3_sessionIdSer = String.serializer().nullable
        /** Serializer for `use_case`. */
        private val f4_useCaseSer = OptimizationUseCase.serializer().nullable
        /** Serializer for `role_category`. */
        private val f5_roleCategorySer = String.serializer().nullable
        /** Serializer for `qualitative_feedback`. */
        private val f6_qualitativeFeedbackSer = String.serializer().nullable

        /**
         * Decodes a [OptimizationSurveyCreate] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [OptimizationSurveyCreate] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): OptimizationSurveyCreate =
            OptimizationSurveyCreate(
                scoreVsManualProcess = obj.reqField(json, "score_vs_manual_process", f0_scoreVsManualProcessSer),
                scoreVsOtherWorkflowTech = obj.reqField(json, "score_vs_other_workflow_tech", f1_scoreVsOtherWorkflowTechSer),
                interpretabilityScore = obj.reqField(json, "interpretability_score", f2_interpretabilityScoreSer),
                sessionId = obj.optField(json, "session_id", f3_sessionIdSer, null),
                useCase = obj.optField(json, "use_case", f4_useCaseSer, null),
                roleCategory = obj.optField(json, "role_category", f5_roleCategorySer, "Physician"),
                qualitativeFeedback = obj.optField(json, "qualitative_feedback", f6_qualitativeFeedbackSer, "")
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [OptimizationSurveyCreate] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: OptimizationSurveyCreate) {
            writer.putReq("score_vs_manual_process", f0_scoreVsManualProcessSer, value.scoreVsManualProcess)
            writer.putReq("score_vs_other_workflow_tech", f1_scoreVsOtherWorkflowTechSer, value.scoreVsOtherWorkflowTech)
            writer.putReq("interpretability_score", f2_interpretabilityScoreSer, value.interpretabilityScore)
            writer.put("session_id", f3_sessionIdSer, value.sessionId, null)
            writer.put("use_case", f4_useCaseSer, value.useCase, null)
            writer.put("role_category", f5_roleCategorySer, value.roleCategory, "Physician")
            writer.put("qualitative_feedback", f6_qualitativeFeedbackSer, value.qualitativeFeedback, "")
        }
    }
}

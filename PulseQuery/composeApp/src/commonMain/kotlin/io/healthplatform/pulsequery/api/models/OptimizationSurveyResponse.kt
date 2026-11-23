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
import kotlin.time.Instant

/**
 * Persisted user survey record returned by the API.
 * @property id Survey UUID string.
 * @property userId Respondent user UUID string.
 * @property useCase Evaluated optimization use case.
 * @property roleCategory Respondent role category.
 * @property scoreVsManualProcess 1-5 rating comparing against the manual graduate-student email loop.
 * @property scoreVsOtherWorkflowTech 1-5 rating comparing against other hospital workflow technology.
 * @property interpretabilityScore 1-5 rating of clinical interpretability.
 * @property qualitativeFeedback Respondent's qualitative comments.
 * @property createdAt UTC survey submission timestamp.
 * @property sessionId Linked session UUID string if provided.
 */
@Serializable(with = OptimizationSurveyResponse.Codec::class)
data class OptimizationSurveyResponse(
    /** Survey UUID string. */
    @SerialName(value = "id") @Required val id: kotlin.String,
    /** Respondent user UUID string. */
    @SerialName(value = "user_id") @Required val userId: kotlin.String,
    /** Evaluated optimization use case. */
    @SerialName(value = "use_case") @Required val useCase: OptimizationUseCase,
    /** Respondent role category. */
    @SerialName(value = "role_category") @Required val roleCategory: kotlin.String,
    /** 1-5 rating comparing against the manual graduate-student email loop. */
    @SerialName(value = "score_vs_manual_process") @Required val scoreVsManualProcess: kotlin.Int,
    /** 1-5 rating comparing against other hospital workflow technology. */
    @SerialName(value = "score_vs_other_workflow_tech") @Required val scoreVsOtherWorkflowTech: kotlin.Int,
    /** 1-5 rating of clinical interpretability. */
    @SerialName(value = "interpretability_score") @Required val interpretabilityScore: kotlin.Int,
    /** Respondent's qualitative comments. */
    @SerialName(value = "qualitative_feedback") @Required val qualitativeFeedback: kotlin.String,
    /** UTC survey submission timestamp. */
    @SerialName(value = "created_at") @Required val createdAt: kotlin.time.Instant,
    /** Linked session UUID string if provided. */
    @SerialName(value = "session_id") val sessionId: kotlin.String? = null
) {
    /** JSON object codec for [OptimizationSurveyResponse] eliminating synthetic constructor bitmask branches. */
    @OptIn(kotlin.time.ExperimentalTime::class)
    object Codec : JsonObjectSerializer<OptimizationSurveyResponse>(
        "io.healthplatform.pulsequery.api.models.OptimizationSurveyResponse"
    ) {
        /** Serializer for `id`. */
        private val f0_idSer = String.serializer()
        /** Serializer for `user_id`. */
        private val f1_userIdSer = String.serializer()
        /** Serializer for `use_case`. */
        private val f2_useCaseSer = OptimizationUseCase.serializer()
        /** Serializer for `role_category`. */
        private val f3_roleCategorySer = String.serializer()
        /** Serializer for `score_vs_manual_process`. */
        private val f4_scoreVsManualProcessSer = Int.serializer()
        /** Serializer for `score_vs_other_workflow_tech`. */
        private val f5_scoreVsOtherWorkflowTechSer = Int.serializer()
        /** Serializer for `interpretability_score`. */
        private val f6_interpretabilityScoreSer = Int.serializer()
        /** Serializer for `qualitative_feedback`. */
        private val f7_qualitativeFeedbackSer = String.serializer()
        /** Serializer for `created_at`. */
        private val f8_createdAtSer = Instant.serializer()
        /** Serializer for `session_id`. */
        private val f9_sessionIdSer = String.serializer().nullable

        /**
         * Decodes a [OptimizationSurveyResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [OptimizationSurveyResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): OptimizationSurveyResponse =
            OptimizationSurveyResponse(
                id = obj.reqField(json, "id", f0_idSer),
                userId = obj.reqField(json, "user_id", f1_userIdSer),
                useCase = obj.reqField(json, "use_case", f2_useCaseSer),
                roleCategory = obj.reqField(json, "role_category", f3_roleCategorySer),
                scoreVsManualProcess = obj.reqField(json, "score_vs_manual_process", f4_scoreVsManualProcessSer),
                scoreVsOtherWorkflowTech = obj.reqField(json, "score_vs_other_workflow_tech", f5_scoreVsOtherWorkflowTechSer),
                interpretabilityScore = obj.reqField(json, "interpretability_score", f6_interpretabilityScoreSer),
                qualitativeFeedback = obj.reqField(json, "qualitative_feedback", f7_qualitativeFeedbackSer),
                createdAt = obj.reqField(json, "created_at", f8_createdAtSer),
                sessionId = obj.optField(json, "session_id", f9_sessionIdSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [OptimizationSurveyResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: OptimizationSurveyResponse) {
            writer.putReq("id", f0_idSer, value.id)
            writer.putReq("user_id", f1_userIdSer, value.userId)
            writer.putReq("use_case", f2_useCaseSer, value.useCase)
            writer.putReq("role_category", f3_roleCategorySer, value.roleCategory)
            writer.putReq("score_vs_manual_process", f4_scoreVsManualProcessSer, value.scoreVsManualProcess)
            writer.putReq("score_vs_other_workflow_tech", f5_scoreVsOtherWorkflowTechSer, value.scoreVsOtherWorkflowTech)
            writer.putReq("interpretability_score", f6_interpretabilityScoreSer, value.interpretabilityScore)
            writer.putReq("qualitative_feedback", f7_qualitativeFeedbackSer, value.qualitativeFeedback)
            writer.putReq("created_at", f8_createdAtSer, value.createdAt)
            writer.put("session_id", f9_sessionIdSer, value.sessionId, null)
        }
    }
}

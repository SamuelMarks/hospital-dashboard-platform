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
 * Aggregated quantitative (DES Expert Baseline) and qualitative (User Survey) evaluation metrics.
 * @property totalSessions Total optimization sessions created.
 * @property totalIterations Total conversational MPAX iterations executed.
 * @property meanExpertBaselineGapPct Average optimality gap (%) relative to the expert baseline.
 * @property surveyCount Total qualitative user experience surveys submitted.
 * @property meanScoreVsManualProcess Mean 1-5 rating comparing against the manual graduate-student loop.
 * @property meanScoreVsOtherWorkflowTech Mean 1-5 rating comparing against other hospital workflow technology.
 * @property meanInterpretabilityScore Mean 1-5 rating of result transparency and interpretability.
 * @property recentSurveys Most recent survey submissions.
 */
@Serializable(with = OptimizationEvaluationSummaryResponse.Codec::class)
data class OptimizationEvaluationSummaryResponse(
    /** Total optimization sessions created. */
    @SerialName(value = "total_sessions") @Required val totalSessions: kotlin.Int,
    /** Total conversational MPAX iterations executed. */
    @SerialName(value = "total_iterations") @Required val totalIterations: kotlin.Int,
    /** Average optimality gap (%) relative to the expert baseline. */
    @SerialName(value = "mean_expert_baseline_gap_pct") @Required val meanExpertBaselineGapPct: kotlin.Double,
    /** Total qualitative user experience surveys submitted. */
    @SerialName(value = "survey_count") @Required val surveyCount: kotlin.Int,
    /** Mean 1-5 rating comparing against the manual graduate-student loop. */
    @SerialName(value = "mean_score_vs_manual_process") @Required val meanScoreVsManualProcess: kotlin.Double,
    /** Mean 1-5 rating comparing against other hospital workflow technology. */
    @SerialName(value = "mean_score_vs_other_workflow_tech") @Required val meanScoreVsOtherWorkflowTech: kotlin.Double,
    /** Mean 1-5 rating of result transparency and interpretability. */
    @SerialName(value = "mean_interpretability_score") @Required val meanInterpretabilityScore: kotlin.Double,
    /** Most recent survey submissions. */
    @SerialName(value = "recent_surveys") val recentSurveys: kotlin.collections.List<OptimizationSurveyResponse>? = null
) {
    /** JSON object codec for [OptimizationEvaluationSummaryResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<OptimizationEvaluationSummaryResponse>(
        "io.healthplatform.pulsequery.api.models.OptimizationEvaluationSummaryResponse"
    ) {
        /** Serializer for `total_sessions`. */
        private val f0_totalSessionsSer = Int.serializer()
        /** Serializer for `total_iterations`. */
        private val f1_totalIterationsSer = Int.serializer()
        /** Serializer for `mean_expert_baseline_gap_pct`. */
        private val f2_meanExpertBaselineGapPctSer = Double.serializer()
        /** Serializer for `survey_count`. */
        private val f3_surveyCountSer = Int.serializer()
        /** Serializer for `mean_score_vs_manual_process`. */
        private val f4_meanScoreVsManualProcessSer = Double.serializer()
        /** Serializer for `mean_score_vs_other_workflow_tech`. */
        private val f5_meanScoreVsOtherWorkflowTechSer = Double.serializer()
        /** Serializer for `mean_interpretability_score`. */
        private val f6_meanInterpretabilityScoreSer = Double.serializer()
        /** Serializer for `recent_surveys`. */
        private val f7_recentSurveysSer = ListSerializer(OptimizationSurveyResponse.serializer()).nullable

        /**
         * Decodes a [OptimizationEvaluationSummaryResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [OptimizationEvaluationSummaryResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): OptimizationEvaluationSummaryResponse =
            OptimizationEvaluationSummaryResponse(
                totalSessions = obj.reqField(json, "total_sessions", f0_totalSessionsSer),
                totalIterations = obj.reqField(json, "total_iterations", f1_totalIterationsSer),
                meanExpertBaselineGapPct = obj.reqField(json, "mean_expert_baseline_gap_pct", f2_meanExpertBaselineGapPctSer),
                surveyCount = obj.reqField(json, "survey_count", f3_surveyCountSer),
                meanScoreVsManualProcess = obj.reqField(json, "mean_score_vs_manual_process", f4_meanScoreVsManualProcessSer),
                meanScoreVsOtherWorkflowTech = obj.reqField(json, "mean_score_vs_other_workflow_tech", f5_meanScoreVsOtherWorkflowTechSer),
                meanInterpretabilityScore = obj.reqField(json, "mean_interpretability_score", f6_meanInterpretabilityScoreSer),
                recentSurveys = obj.optField(json, "recent_surveys", f7_recentSurveysSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [OptimizationEvaluationSummaryResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: OptimizationEvaluationSummaryResponse) {
            writer.putReq("total_sessions", f0_totalSessionsSer, value.totalSessions)
            writer.putReq("total_iterations", f1_totalIterationsSer, value.totalIterations)
            writer.putReq("mean_expert_baseline_gap_pct", f2_meanExpertBaselineGapPctSer, value.meanExpertBaselineGapPct)
            writer.putReq("survey_count", f3_surveyCountSer, value.surveyCount)
            writer.putReq("mean_score_vs_manual_process", f4_meanScoreVsManualProcessSer, value.meanScoreVsManualProcess)
            writer.putReq("mean_score_vs_other_workflow_tech", f5_meanScoreVsOtherWorkflowTechSer, value.meanScoreVsOtherWorkflowTech)
            writer.putReq("mean_interpretability_score", f6_meanInterpretabilityScoreSer, value.meanInterpretabilityScore)
            writer.put("recent_surveys", f7_recentSurveysSer, value.recentSurveys, null)
        }
    }
}

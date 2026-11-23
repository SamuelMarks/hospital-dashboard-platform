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

import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Aggregated reproducible benchmark score for a single LLM or LiteRT model across all 3 hospital use cases.
 * @property modelId Canonical model identifier.
 * @property displayName Human-readable model name.
 * @property family Foundation model family.
 * @property isFineTuned True if JAX/MaxText/TPU fine-tuned on hospital optimization tasks.
 * @property supportsDifferentialPrivacy True if trained or inferred with Differential Privacy guarantees.
 * @property supportsHotLoading True if hot-loadable via LiteRT on Android and Chrome.
 * @property meanConstraintF1Score Mean constraint translation F1 accuracy (%) across benchmark scenarios.
 * @property meanExpertAttainmentPct Mean attainment (%) of the JAX DES Expert Baseline improvement.
 * @property meanExplanationFaithfulnessScore Mean clinical metric citation faithfulness (%).
 * @property meanCompositeScore Weighted composite benchmark score (%).
 * @property meanLatencyMs Measured wall-clock plus published reference latency in milliseconds.
 */
@Serializable
data class ModelBenchmarkSummaryItem(
    /** Canonical model identifier. */
    @SerialName(value = "model_id") @Required val modelId: kotlin.String,
    /** Human-readable model name. */
    @SerialName(value = "display_name") @Required val displayName: kotlin.String,
    /** Foundation model family. */
    @SerialName(value = "family") @Required val family: kotlin.String,
    /** True if JAX/MaxText/TPU fine-tuned on hospital optimization tasks. */
    @SerialName(value = "is_fine_tuned") @Required val isFineTuned: kotlin.Boolean,
    /** True if trained or inferred with Differential Privacy guarantees. */
    @SerialName(value = "supports_differential_privacy") @Required val supportsDifferentialPrivacy: kotlin.Boolean,
    /** True if hot-loadable via LiteRT on Android and Chrome. */
    @SerialName(value = "supports_hot_loading") @Required val supportsHotLoading: kotlin.Boolean,
    /** Mean constraint translation F1 accuracy (%) across benchmark scenarios. */
    @SerialName(value = "mean_constraint_f1_score") @Required val meanConstraintF1Score: kotlin.Double,
    /** Mean attainment (%) of the JAX DES Expert Baseline improvement. */
    @SerialName(value = "mean_expert_attainment_pct") @Required val meanExpertAttainmentPct: kotlin.Double,
    /** Mean clinical metric citation faithfulness (%). */
    @SerialName(value = "mean_explanation_faithfulness_score") @Required val meanExplanationFaithfulnessScore: kotlin.Double,
    /** Weighted composite benchmark score (%). */
    @SerialName(value = "mean_composite_score") @Required val meanCompositeScore: kotlin.Double,
    /** Measured wall-clock plus published reference latency in milliseconds. */
    @SerialName(value = "mean_latency_ms") @Required val meanLatencyMs: kotlin.Double
)

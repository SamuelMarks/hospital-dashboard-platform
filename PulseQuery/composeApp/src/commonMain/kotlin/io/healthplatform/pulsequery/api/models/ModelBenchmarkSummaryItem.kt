/**
 * Generated OpenAPI model for reproducible LLM and LiteRT benchmark summary rows.
 */
package io.healthplatform.pulsequery.api.models

import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Aggregated reproducible benchmark score for a single LLM or LiteRT model across all 3 hospital use cases.
 *
 * @property modelId Canonical model identifier.
 * @property displayName Human-readable model name.
 * @property family Model family (`gemini`, `gemma`, `medgemma`, `vaultgemma`, `deepseek`, `llama`, `litert_odml`).
 * @property isFineTuned True if JAX/MaxText/TPU fine-tuned on hospital optimization tasks; False if out-of-the-box.
 * @property supportsDifferentialPrivacy True if trained/inferred with Differential Privacy guarantees.
 * @property supportsHotLoading True if hot-loadable via LiteRT on Android and Chrome.
 * @property meanConstraintF1Score Mean constraint translation F1 accuracy (%).
 * @property meanExpertAttainmentPct Mean attainment (%) of the JAX DES Expert Baseline improvement.
 * @property meanExplanationFaithfulnessScore Mean clinical metric citation faithfulness (%).
 * @property meanCompositeScore Weighted composite benchmark score (%).
 * @property meanLatencyMs Representative inference + MPAX solve latency in milliseconds.
 */
@Serializable
data class ModelBenchmarkSummaryItem(
    @SerialName(value = "model_id") @Required val modelId: kotlin.String,
    @SerialName(value = "display_name") @Required val displayName: kotlin.String,
    @SerialName(value = "family") @Required val family: kotlin.String,
    @SerialName(value = "is_fine_tuned") @Required val isFineTuned: kotlin.Boolean,
    @SerialName(value = "supports_differential_privacy") @Required val supportsDifferentialPrivacy: kotlin.Boolean,
    @SerialName(value = "supports_hot_loading") @Required val supportsHotLoading: kotlin.Boolean,
    @SerialName(value = "mean_constraint_f1_score") @Required val meanConstraintF1Score: kotlin.Double,
    @SerialName(value = "mean_expert_attainment_pct") @Required val meanExpertAttainmentPct: kotlin.Double,
    @SerialName(value = "mean_explanation_faithfulness_score") @Required val meanExplanationFaithfulnessScore: kotlin.Double,
    @SerialName(value = "mean_composite_score") @Required val meanCompositeScore: kotlin.Double,
    @SerialName(value = "mean_latency_ms") @Required val meanLatencyMs: kotlin.Double
)

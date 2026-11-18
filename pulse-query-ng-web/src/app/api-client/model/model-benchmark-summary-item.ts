/**
 * @fileoverview Generated OpenAPI model for Hospital Analytics Platform.
 */

/**
 * Aggregated reproducible benchmark score for a single LLM or LiteRT model across all 3 hospital use cases.
 */
export interface ModelBenchmarkSummaryItem {
  /** Canonical model identifier. */
  model_id: string;
  /** Human-readable model name. */
  display_name: string;
  /** Model family (`gemini`, `gemma`, `medgemma`, `vaultgemma`, `deepseek`, `llama`, `litert_odml`). */
  family: string;
  /** True if JAX/MaxText/TPU fine-tuned on hospital optimization tasks; False if out-of-the-box. */
  is_fine_tuned: boolean;
  /** True if trained/inferred with Differential Privacy guarantees. */
  supports_differential_privacy: boolean;
  /** True if hot-loadable via LiteRT on Android and Chrome. */
  supports_hot_loading: boolean;
  /** Mean constraint translation F1 accuracy (%) across benchmark scenarios. */
  mean_constraint_f1_score: number;
  /** Mean attainment (%) of the JAX DES Expert Baseline improvement. */
  mean_expert_attainment_pct: number;
  /** Mean clinical metric citation faithfulness (%). */
  mean_explanation_faithfulness_score: number;
  /** Weighted composite benchmark score (%). */
  mean_composite_score: number;
  /** Representative inference + MPAX solve latency in milliseconds. */
  mean_latency_ms: number;
}

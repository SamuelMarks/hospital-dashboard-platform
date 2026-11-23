/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Metadata for an LLM or On-Device ML (LiteRT) model in the optimization compendium.
 */
export interface ModelCompendiumEntrySchema {
  /** Canonical model identifier (e.g., \'gemini-2.5-pro\'). */
  model_id: string;
  /** Human-readable model name. */
  display_name: string;
  /** Foundation model family classification. */
  family: string;
  /** Execution runtime target. */
  deployment_target: string;
  /** True when fine-tuned or calibrated in JAX/MaxText on hospital optimization corpora. */
  is_fine_tuned?: boolean;
  /** True for differentially private models such as VaultGemma. */
  supports_differential_privacy?: boolean;
  /** True if hot-loadable via LiteRT on Android and Chrome. */
  supports_hot_loading?: boolean;
}

/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Strict creation configuration schema for SQL-type widgets.
 */
export interface SqlConfig {
  /** Horizontal grid X position (0-12). */
  x?: number;
  /** Vertical grid Y position. */
  y?: number;
  /** Widget width in 12-column grid units. */
  w?: number;
  /** Widget height in grid row units. */
  h?: number;
  /** Serialized `subtitle` field (`string`) of `SqlConfig`. */
  subtitle?: string | null;
  /** Serialized `description` field (`string`) of `SqlConfig`. */
  description?: string | null;
  /** Serialized `query` field (`string`) of `SqlConfig`. */
  query?: string | null;
  /** Serialized `xKey` field (`string`) of `SqlConfig`. */
  xKey?: string | null;
  /** Serialized `yKey` field (`string`) of `SqlConfig`. */
  yKey?: string | null;
  /** Whether the widget allows the user to enter natural text on the dashboard. */
  allow_natural_text?: boolean;
  /** Processor identifier: \'SQL\' [no model], \'ollama:<model>\', or \'<any-llm-provider>:<model>\'. */
  processor?: string;
  /** Serialized `natural_text_prompt` field (`string`) of `SqlConfig`. */
  natural_text_prompt?: string | null;
  /** Serialized `placeholder_text` field (`string`) of `SqlConfig`. */
  placeholder_text?: string | null;
}

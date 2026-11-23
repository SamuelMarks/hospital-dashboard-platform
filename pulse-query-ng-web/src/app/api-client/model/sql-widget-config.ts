/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Discriminated OpenAPI model for persisted or partially updated SQL widget configurations.
 */
export interface SqlWidgetConfig {
  /** Horizontal grid X position (0-12). */
  x?: number;
  /** Vertical grid Y position. */
  y?: number;
  /** Widget width in 12-column grid units. */
  w?: number;
  /** Widget height in grid row units. */
  h?: number;
  /** Serialized `subtitle` field (`string`) of `SqlWidgetConfig`. */
  subtitle?: string | null;
  /** Serialized `description` field (`string`) of `SqlWidgetConfig`. */
  description?: string | null;
  /** Serialized `order` field (`number`) of `SqlWidgetConfig`. */
  order?: number | null;
  /** Serialized `group` field (`string`) of `SqlWidgetConfig`. */
  group?: string | null;
  /** Discriminator tag identifying a SQL widget configuration. */
  widget_type?: string;
  /** Serialized `query` field (`string`) of `SqlWidgetConfig`. */
  query?: string | null;
  /** Serialized `xKey` field (`string`) of `SqlWidgetConfig`. */
  xKey?: string | null;
  /** Serialized `yKey` field (`string`) of `SqlWidgetConfig`. */
  yKey?: string | null;
  /** Whether interactive natural-language query entry is enabled on the card. */
  allow_natural_text?: boolean;
  /** Processor identifier (\'SQL\', \'ollama:<model>\', or \'<provider>:<model>\'). */
  processor?: string;
  /** Serialized `natural_text_prompt` field (`string`) of `SqlWidgetConfig`. */
  natural_text_prompt?: string | null;
  /** Serialized `placeholder_text` field (`string`) of `SqlWidgetConfig`. */
  placeholder_text?: string | null;
  /** Serialized `placeholder` field (`string`) of `SqlWidgetConfig`. */
  placeholder?: string | null;
}

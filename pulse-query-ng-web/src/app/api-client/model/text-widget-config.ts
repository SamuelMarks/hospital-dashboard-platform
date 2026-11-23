/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Discriminated OpenAPI model for persisted or partially updated static Markdown text widget configurations.
 */
export interface TextWidgetConfig {
  /** Horizontal grid X position (0-12). */
  x?: number;
  /** Vertical grid Y position. */
  y?: number;
  /** Widget width in 12-column grid units. */
  w?: number;
  /** Widget height in grid row units. */
  h?: number;
  /** Serialized `subtitle` field (`string`) of `TextWidgetConfig`. */
  subtitle?: string | null;
  /** Serialized `description` field (`string`) of `TextWidgetConfig`. */
  description?: string | null;
  /** Serialized `order` field (`number`) of `TextWidgetConfig`. */
  order?: number | null;
  /** Serialized `group` field (`string`) of `TextWidgetConfig`. */
  group?: string | null;
  /** Discriminator tag identifying a static Markdown text widget configuration. */
  widget_type?: string;
  /** Serialized `content` field (`string`) of `TextWidgetConfig`. */
  content?: string | null;
}

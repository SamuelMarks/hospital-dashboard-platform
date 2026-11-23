/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Strict creation configuration schema for Static Text/Markdown widgets.
 */
export interface TextConfig {
  /** Horizontal grid X position (0-12). */
  x?: number;
  /** Vertical grid Y position. */
  y?: number;
  /** Widget width in 12-column grid units. */
  w?: number;
  /** Widget height in grid row units. */
  h?: number;
  /** Serialized `subtitle` field (`string`) of `TextConfig`. */
  subtitle?: string | null;
  /** Serialized `description` field (`string`) of `TextConfig`. */
  description?: string | null;
  /** Markdown text content rendered inside the widget. */
  content: string;
}

/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Represents a single widget\'s updated order and optional group during drag-and-drop reordering.
 */
export interface WidgetReorderItem {
  /** UUID of the widget being reordered. */
  id: string;
  /** Updated zero-based grid display index. */
  order: number;
  /** Serialized `group` field (`string`) of `WidgetReorderItem`. */
  group?: string | null;
}

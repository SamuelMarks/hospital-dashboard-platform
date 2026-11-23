/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { WidgetReorderItem } from './widget-reorder-item';

/**
 * Bulk update payload for persisting drag-and-drop widget ordering.
 */
export interface WidgetReorderRequest {
  /** Ordered widget position updates. */
  items: WidgetReorderItem[];
}

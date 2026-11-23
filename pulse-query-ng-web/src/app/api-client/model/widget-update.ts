/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { WidgetConfig } from './widget-config';

/**
 * Payload for partially updating an existing widget\'s metadata, visualization, or configuration.
 */
export interface WidgetUpdate {
  /** Serialized `title` field (`string`) of `WidgetUpdate`. */
  title?: string | null;
  /** Serialized `subtitle` field (`string`) of `WidgetUpdate`. */
  subtitle?: string | null;
  /** Serialized `visualization` field (`string`) of `WidgetUpdate`. */
  visualization?: string | null;
  /** Serialized `config` field (`WidgetConfig`) of `WidgetUpdate`. */
  config?: WidgetConfig | null;
}

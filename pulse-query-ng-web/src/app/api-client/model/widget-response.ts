/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { WidgetConfig } from './widget-config';

/**
 * API Response model for a persisted Dashboard Widget.
 */
export interface WidgetResponse {
  /** Display header title of the widget card. */
  title: string;
  /** Serialized `subtitle` field (`string`) of `WidgetResponse`. */
  subtitle?: string | null;
  /** Widget data-source discriminator (\'SQL\', \'HTTP\', or \'TEXT\'). */
  type: string;
  /** Visualization renderer identifier (\'table\', \'bar_chart\', \'line_chart\', \'pie_chart\', \'metric\', \'heatmap\', \'markdown\'). */
  visualization: string;
  /** Discriminated SQL, HTTP, or TEXT widget configuration and grid layout. */
  config: WidgetConfig;
  /** Unique database UUID of the widget. */
  id: string;
  /** UUID of the parent dashboard owning this widget. */
  dashboard_id: string;
}

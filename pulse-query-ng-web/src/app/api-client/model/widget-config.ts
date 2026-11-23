/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { TextWidgetConfig } from './text-widget-config';
import { HttpWidgetConfig } from './http-widget-config';
import { SqlWidgetConfig } from './sql-widget-config';

/**
 * Generated OpenAPI model `WidgetConfig`.
 */
export type WidgetConfig = HttpWidgetConfig | SqlWidgetConfig | TextWidgetConfig;

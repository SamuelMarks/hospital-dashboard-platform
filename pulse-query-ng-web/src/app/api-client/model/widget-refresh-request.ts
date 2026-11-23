/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { GlobalFilterParams } from './global-filter-params';

/**
 * Strongly typed request payload for refreshing a single widget (`POST /dashboards/{id}/widgets/{wid}/refresh`).
 */
export interface WidgetRefreshRequest {
  /** Serialized `global_params` field (`GlobalFilterParams`) of `WidgetRefreshRequest`. */
  global_params?: GlobalFilterParams | null;
  /** Serialized `natural_text` field (`string`) of `WidgetRefreshRequest`. */
  natural_text?: string | null;
  /** Serialized `processor` field (`string`) of `WidgetRefreshRequest`. */
  processor?: string | null;
  /** Serialized `dept` field (`string`) of `WidgetRefreshRequest`. */
  dept?: string | null;
  /** Serialized `department` field (`string`) of `WidgetRefreshRequest`. */
  department?: string | null;
  /** Serialized `service` field (`string`) of `WidgetRefreshRequest`. */
  service?: string | null;
  /** Serialized `start_date` field (`string`) of `WidgetRefreshRequest`. */
  start_date?: string | null;
  /** Serialized `end_date` field (`string`) of `WidgetRefreshRequest`. */
  end_date?: string | null;
  /** Serialized `unit` field (`string`) of `WidgetRefreshRequest`. */
  unit?: string | null;
}

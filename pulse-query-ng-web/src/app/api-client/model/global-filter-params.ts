/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Strongly typed global dashboard filter parameters injected into `{{global_*}}` SQL placeholders.
 */
export interface GlobalFilterParams {
  /** Serialized `dept` field (`string`) of `GlobalFilterParams`. */
  dept?: string | null;
  /** Serialized `department` field (`string`) of `GlobalFilterParams`. */
  department?: string | null;
  /** Serialized `service` field (`string`) of `GlobalFilterParams`. */
  service?: string | null;
  /** Serialized `unit` field (`string`) of `GlobalFilterParams`. */
  unit?: string | null;
  /** Serialized `start_date` field (`string`) of `GlobalFilterParams`. */
  start_date?: string | null;
  /** Serialized `end_date` field (`string`) of `GlobalFilterParams`. */
  end_date?: string | null;
  /** Serialized `time_range` field (`string`) of `GlobalFilterParams`. */
  time_range?: string | null;
}

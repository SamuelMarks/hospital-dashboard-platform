/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Schema for template seeder pack health.
 */
export interface TemplateHealthSchema {
  /** Template registry readiness status: ready, empty, or critical. */
  status?: string;
  /** Total number of templates present in the database. */
  template_count?: number;
  /** Number of widget templates seeded into database. */
  templates_loaded: number;
  /** True if one or more templates are available. */
  has_templates: boolean;
  /** True if initial_templates.json was missing. */
  missing_file: boolean;
}

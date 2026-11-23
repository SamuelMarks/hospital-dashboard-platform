/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { ExpectedConstraintsPayload } from './expected-constraints-payload';
import { ServiceDemandEntrySchema } from './service-demand-entry-schema';

/**
 * Strongly typed Pydantic model for SQL and Optimization benchmark entries.
 */
export interface BenchmarkScenarioSchema {
  /** Serialized `id` field (`string`) of `BenchmarkScenarioSchema`. */
  id?: string | null;
  /** Serialized `use_case` field (`string`) of `BenchmarkScenarioSchema`. */
  use_case?: string | null;
  /** Serialized `institution_id` field (`string`) of `BenchmarkScenarioSchema`. */
  institution_id?: string | null;
  /** Serialized `theme` field (`string`) of `BenchmarkScenarioSchema`. */
  theme?: string | null;
  /** Serialized `question` field (`string`) of `BenchmarkScenarioSchema`. */
  question?: string | null;
  /** Serialized `gold_sql` field (`string`) of `BenchmarkScenarioSchema`. */
  gold_sql?: string | null;
  /** Serialized `complexity` field (`string`) of `BenchmarkScenarioSchema`. */
  complexity?: string | null;
  /** Serialized `prompt` field (`string`) of `BenchmarkScenarioSchema`. */
  prompt?: string | null;
  /** Serialized `scenario` field (`string`) of `BenchmarkScenarioSchema`. */
  scenario?: string | null;
  /** Serialized `expected_constraints_json` field (`ExpectedConstraintsPayload`) of `BenchmarkScenarioSchema`. */
  expected_constraints_json?: ExpectedConstraintsPayload | null;
  /** Serialized `expert_baseline_metrics` field (`Record<string, number>`) of `BenchmarkScenarioSchema`. */
  expert_baseline_metrics?: Record<string, number> | null;
  /** Serialized `demand_data` field (`ServiceDemandEntrySchema[]`) of `BenchmarkScenarioSchema`. */
  demand_data?: ServiceDemandEntrySchema[] | null;
  /** Serialized `base_capacity` field (`Record<string, number>`) of `BenchmarkScenarioSchema`. */
  base_capacity?: Record<string, number> | null;
  /** Serialized `expected_metrics` field (`Record<string, number>`) of `BenchmarkScenarioSchema`. */
  expected_metrics?: Record<string, number> | null;
}

/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Request payload for updating active benchmark execution progress telemetry.
 */
export interface BenchmarkProgressUpdateRequest {
  /** True while a benchmark evaluation run is actively executing. */
  active: boolean;
  /** Number of benchmark scenarios evaluated so far. */
  completed: number;
  /** Total benchmark scenarios scheduled in the active run. */
  total: number;
  /** Identifier of the model currently being evaluated. */
  current_model: string;
  /** Human-readable step or status message. */
  current_status: string;
  /** Estimated seconds remaining until completion. */
  eta_seconds?: number;
}

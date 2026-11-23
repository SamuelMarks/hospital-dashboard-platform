/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Typed dictionary representing real-time benchmark execution progress state.
 */
export interface BenchmarkTelemetryStateDict {
  /** Serialized `active` field (`boolean`) of `BenchmarkTelemetryStateDict`. */
  active: boolean;
  /** Serialized `completed` field (`number`) of `BenchmarkTelemetryStateDict`. */
  completed: number;
  /** Serialized `total` field (`number`) of `BenchmarkTelemetryStateDict`. */
  total: number;
  /** Serialized `current_model` field (`string`) of `BenchmarkTelemetryStateDict`. */
  current_model: string;
  /** Serialized `status` field (`string`) of `BenchmarkTelemetryStateDict`. */
  status: string;
  /** Serialized `eta_seconds` field (`number`) of `BenchmarkTelemetryStateDict`. */
  eta_seconds: number;
}

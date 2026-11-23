/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { ExperimentResponse } from './experiment-response';

/**
 * Asynchronous Arena SQL generation job status and result schema.
 */
export interface ExperimentJobResponse {
  /** Unique identifier for the asynchronous Arena SQL generation job. */
  job_id: string;
  /** Lifecycle status of the Arena SQL generation job (\'pending\', \'complete\', \'failed\'). */
  status?: string;
  /** Serialized `experiment` field (`ExperimentResponse`) of `ExperimentJobResponse`. */
  experiment?: ExperimentResponse | null;
  /** Serialized `error` field (`string`) of `ExperimentJobResponse`. */
  error?: string | null;
}

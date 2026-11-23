/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { ModelCandidateResponse } from './model-candidate-response';

/**
 * Response schema containing the experiment UUID and anonymized Arena candidates.
 */
export interface ExperimentResponse {
  /** Natural-language analytical question submitted by the user. */
  prompt_text: string;
  /** Serialized `prompt_strategy` field (`string`) of `ExperimentResponse`. */
  prompt_strategy?: string | null;
  /** Unique database UUID of the experiment. */
  id: string;
  /** UUID of the user who initiated the experiment. */
  user_id: string;
  /** UTC timestamp when the experiment was created. */
  created_at: string;
  /** Anonymized competing SQL candidates. */
  candidates?: ModelCandidateResponse[];
}

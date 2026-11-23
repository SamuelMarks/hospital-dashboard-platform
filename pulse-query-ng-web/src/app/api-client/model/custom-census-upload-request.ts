/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { CustomCensusRowInput } from './custom-census-row-input';

/**
 * Request payload allowing non-technical hospital/clinic staff to upload non-PHI census CSV or JSON rows,  calibrate operational parameters, and immediately solve a Use Case 1 MPAX bed reassignment.
 */
export interface CustomCensusUploadRequest {
  /** Display name for the custom hospital or clinic dataset. */
  hospital_name?: string;
  /** Serialized `csv_text` field (`string`) of `CustomCensusUploadRequest`. */
  csv_text?: string | null;
  /** Optional structured census rows used when csv_text is omitted. */
  rows?: CustomCensusRowInput[];
  /** Serialized `prompt` field (`string`) of `CustomCensusUploadRequest`. */
  prompt?: string | null;
}

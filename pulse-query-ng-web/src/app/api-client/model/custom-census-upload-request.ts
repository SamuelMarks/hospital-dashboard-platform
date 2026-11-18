/**
 * @fileoverview Generated OpenAPI model for Hospital Analytics Platform.
 */
import { CustomCensusRowInput } from './custom-census-row-input';

/**
 * Request payload allowing non-technical hospital/clinic staff to upload non-PHI census CSV or JSON rows.
 */
export interface CustomCensusUploadRequest {
  /** Display name for the custom hospital/clinic dataset. */
  hospital_name?: string;
  /** Optional CSV text with headers `unit,service,patient_days,licensed_beds,is_home_unit`. */
  csv_text?: string | null;
  /** Optional structured census rows. */
  rows?: CustomCensusRowInput[];
  /** Optional natural-language constraint prompt applied to the custom census solve. */
  prompt?: string | null;
}

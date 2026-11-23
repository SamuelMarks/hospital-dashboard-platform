/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { Status } from './status';
import { JsonValueOutput } from './json-value-output';

/**
 * Strongly typed Pydantic model for an HTTP widget execution payload.
 */
export interface HttpExecutionPayload {
  /** Discriminator tag identifying an HTTP widget execution payload. */
  kind?: string;
  /** Parsed JSON or text payload returned by the target HTTP endpoint. */
  data?: JsonValueOutput;
  /** Serialized `status` field (`Status`) of `HttpExecutionPayload`. */
  status?: Status;
  /** Serialized `error` field (`string`) of `HttpExecutionPayload`. */
  error?: string | null;
}

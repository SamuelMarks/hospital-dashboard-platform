/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { JsonValueInput } from './json-value-input';

/**
 * Request payload for instantiating a SQL template with user-supplied parameters.
 */
export interface TemplateInstantiateRequest {
  /** Key-value parameter overrides to substitute into {{placeholders}}. */
  parameters?: Record<string, JsonValueInput>;
}

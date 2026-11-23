/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Response payload containing the instantiated SQL query and metadata for widget creation.
 */
export interface TemplateInstantiateResponse {
  /** Unique identifier of the source widget template. */
  template_id: string;
  /** Display title of the instantiated template. */
  title: string;
  /** Recommended visualization renderer type. */
  visualization: string;
  /** Interpolated SQL query string ready for execution. */
  query: string;
}

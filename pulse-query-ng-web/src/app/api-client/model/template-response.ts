/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { JsonSchemaDefinitionOutput } from './json-schema-definition-output';

/**
 * API Response model for a persisted Widget Template.
 */
export interface TemplateResponse {
  /** Display name of the clinical analytics template. */
  title: string;
  /** Serialized `description` field (`string`) of `TemplateResponse`. */
  description?: string | null;
  /** Raw DuckDB SQL query with {{handlebars}} placeholders. */
  sql_template: string;
  /** Thematic grouping tag for marketplace filtering. */
  category: string;
  /** JSON Schema Draft-7 object definition driving dynamic parameter forms. */
  parameters_schema?: JsonSchemaDefinitionOutput;
  /** Unique database UUID of the persisted widget template. */
  id: string;
}

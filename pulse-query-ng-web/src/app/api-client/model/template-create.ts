/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { JsonSchemaDefinitionInput } from './json-schema-definition-input';

/**
 * Payload for creating a new template.  Inherits all attributes and Handlebars validation from `TemplateBase`.
 */
export interface TemplateCreate {
  /** Display name of the clinical analytics template. */
  title: string;
  /** Serialized `description` field (`string`) of `TemplateCreate`. */
  description?: string | null;
  /** Raw DuckDB SQL query with {{handlebars}} placeholders. */
  sql_template: string;
  /** Thematic grouping tag for marketplace filtering. */
  category: string;
  /** JSON Schema Draft-7 object definition driving dynamic parameter forms. */
  parameters_schema?: JsonSchemaDefinitionInput;
}

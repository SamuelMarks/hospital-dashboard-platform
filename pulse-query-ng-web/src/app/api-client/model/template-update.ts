/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { JsonSchemaDefinitionInput } from './json-schema-definition-input';

/**
 * Payload for updating an existing template with partial fields.
 */
export interface TemplateUpdate {
  /** Serialized `title` field (`string`) of `TemplateUpdate`. */
  title?: string | null;
  /** Serialized `description` field (`string`) of `TemplateUpdate`. */
  description?: string | null;
  /** Serialized `sql_template` field (`string`) of `TemplateUpdate`. */
  sql_template?: string | null;
  /** Serialized `category` field (`string`) of `TemplateUpdate`. */
  category?: string | null;
  /** Serialized `parameters_schema` field (`JsonSchemaDefinitionInput`) of `TemplateUpdate`. */
  parameters_schema?: JsonSchemaDefinitionInput | null;
}

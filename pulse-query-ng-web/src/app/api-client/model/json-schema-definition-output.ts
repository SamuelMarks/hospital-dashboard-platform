/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { JsonSchemaProperty } from './json-schema-property';

/**
 * Strongly typed JSON Schema Draft-7 object definition for template parameters.
 */
export interface JsonSchemaDefinitionOutput {
  /** JSON Schema root container type, defaulting to \'object\'. */
  type?: string;
  /** Serialized `properties` field (`Record<string, JsonSchemaProperty>`) of `JsonSchemaDefinitionOutput`. */
  properties?: Record<string, JsonSchemaProperty> | null;
  /** List of required parameter names. */
  required?: string[];
}

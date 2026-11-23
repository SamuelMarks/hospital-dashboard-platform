/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { JsonPrimitive } from './json-primitive';

/**
 * Typed JSON Schema Draft-7 property definition for dynamic template form parameters.
 */
export interface JsonSchemaProperty {
  /** JSON Schema primitive type (\'string\', \'number\', \'integer\', \'boolean\'). */
  type?: string;
  /** Serialized `title` field (`string`) of `JsonSchemaProperty`. */
  title?: string | null;
  /** Serialized `description` field (`string`) of `JsonSchemaProperty`. */
  description?: string | null;
  /** Default parameter value when omitted. */
  default?: JsonPrimitive | null;
  /** Serialized `enum` field (`JsonPrimitive[]`) of `JsonSchemaProperty`. */
  enum?: JsonPrimitive[] | null;
  /** Serialized `minimum` field (`number`) of `JsonSchemaProperty`. */
  minimum?: number | null;
  /** Serialized `maximum` field (`number`) of `JsonSchemaProperty`. */
  maximum?: number | null;
}

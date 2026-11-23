/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { ValidationErrorLocInner } from './validation-error-loc-inner';

/**
 * Generated OpenAPI model `ValidationError`.
 */
export interface ValidationError {
  /** Serialized `loc` field (`ValidationErrorLocInner[]`) of `ValidationError`. */
  loc: ValidationErrorLocInner[];
  /** Serialized `msg` field (`string`) of `ValidationError`. */
  msg: string;
  /** Serialized `type` field (`string`) of `ValidationError`. */
  type: string;
}

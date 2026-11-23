/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { JsonValueInput } from './json-value-input';

/**
 * Strict creation configuration schema for HTTP-type widgets.
 */
export interface HttpConfig {
  /** Horizontal grid X position (0-12). */
  x?: number;
  /** Vertical grid Y position. */
  y?: number;
  /** Widget width in 12-column grid units. */
  w?: number;
  /** Widget height in grid row units. */
  h?: number;
  /** Serialized `subtitle` field (`string`) of `HttpConfig`. */
  subtitle?: string | null;
  /** Serialized `description` field (`string`) of `HttpConfig`. */
  description?: string | null;
  /** Target HTTP/HTTPS endpoint URL. */
  url: string;
  /** HTTP request verb. */
  method?: string;
  /** HTTP request headers dictionary. */
  headers?: Record<string, string>;
  /** URL query string parameters dictionary. */
  params?: Record<string, string>;
  /** Optional JSON request body payload. */
  body?: JsonValueInput;
  /** If true, forwards the caller\'s JWT Authorization header to the target endpoint. */
  meta_forward_auth?: boolean;
  /** Serialized `xKey` field (`string`) of `HttpConfig`. */
  xKey?: string | null;
  /** Serialized `yKey` field (`string`) of `HttpConfig`. */
  yKey?: string | null;
}

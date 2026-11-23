/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

export {};

/**
 * Discriminated OpenAPI model for persisted or partially updated HTTP widget configurations.
 */
export interface HttpWidgetConfig {
  /** Horizontal grid X position (0-12). */
  x?: number;
  /** Vertical grid Y position. */
  y?: number;
  /** Widget width in 12-column grid units. */
  w?: number;
  /** Widget height in grid row units. */
  h?: number;
  /** Serialized `subtitle` field (`string`) of `HttpWidgetConfig`. */
  subtitle?: string | null;
  /** Serialized `description` field (`string`) of `HttpWidgetConfig`. */
  description?: string | null;
  /** Serialized `order` field (`number`) of `HttpWidgetConfig`. */
  order?: number | null;
  /** Serialized `group` field (`string`) of `HttpWidgetConfig`. */
  group?: string | null;
  /** Discriminator tag identifying an HTTP widget configuration. */
  widget_type?: string;
  /** Serialized `url` field (`string`) of `HttpWidgetConfig`. */
  url?: string | null;
  /** HTTP request verb. */
  method?: string;
  /** HTTP request headers dictionary. */
  headers?: Record<string, string>;
  /** URL query string parameters dictionary. */
  params?: Record<string, string>;
  /** Serialized `body` field (`Record<string, string>`) of `HttpWidgetConfig`. */
  body?: Record<string, string> | null;
  /** Whether to forward the caller\'s Authorization Bearer header. */
  meta_forward_auth?: boolean;
  /** Serialized `xKey` field (`string`) of `HttpWidgetConfig`. */
  xKey?: string | null;
  /** Serialized `yKey` field (`string`) of `HttpWidgetConfig`. */
  yKey?: string | null;
}

/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { HttpConfig } from './http-config';

/**
 * Payload for creating an HTTP Widget (`type=\"HTTP\"`).
 */
export interface WidgetCreateHttp {
  /** Display title of the widget. */
  title: string;
  /** Serialized `subtitle` field (`string`) of `WidgetCreateHttp`. */
  subtitle?: string | null;
  /** Discriminator literal identifying an HTTP widget. */
  type: string;
  /** Visualization ID (e.g. \'table\', \'metric\'). */
  visualization: string;
  /** HTTP-specific widget configuration. */
  config: HttpConfig;
}

/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { TextConfig } from './text-config';

/**
 * Payload for creating a static Markdown Text Widget (`type=\"TEXT\"`).
 */
export interface WidgetCreateText {
  /** Display title of the widget. */
  title: string;
  /** Serialized `subtitle` field (`string`) of `WidgetCreateText`. */
  subtitle?: string | null;
  /** Discriminator literal identifying a static Markdown text widget. */
  type: string;
  /** Fixed visualization ID for text widgets. */
  visualization?: string;
  /** Text-specific widget configuration. */
  config: TextConfig;
}

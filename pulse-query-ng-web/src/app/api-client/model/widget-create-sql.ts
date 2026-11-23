/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { SqlConfig } from './sql-config';

/**
 * Payload for creating a SQL Widget (`type=\"SQL\"`).
 */
export interface WidgetCreateSql {
  /** Display title of the widget. */
  title: string;
  /** Serialized `subtitle` field (`string`) of `WidgetCreateSql`. */
  subtitle?: string | null;
  /** Discriminator literal identifying a SQL widget. */
  type: string;
  /** Visualization ID (e.g. \'table\', \'bar_chart\'). */
  visualization: string;
  /** SQL-specific widget configuration. */
  config: SqlConfig;
}

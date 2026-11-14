/**
 * @fileoverview Generated OpenAPI polymorphic widget input union for Hospital Analytics Platform.
 */
import { WidgetCreateSql } from './widget-create-sql';
import { WidgetCreateHttp } from './widget-create-http';
import { WidgetCreateText } from './widget-create-text';

/**
 * Discriminated union of SQL, HTTP, and Markdown text widget creation payloads.
 */
export type WidgetIn = WidgetCreateHttp | WidgetCreateSql | WidgetCreateText;

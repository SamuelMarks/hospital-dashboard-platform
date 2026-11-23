/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { SqlExecutionPayload } from './sql-execution-payload';
import { HttpExecutionPayload } from './http-execution-payload';
import { ErrorExecutionPayload } from './error-execution-payload';
import { TextExecutionPayload } from './text-execution-payload';

/**
 * Generated OpenAPI model `WidgetExecutionPayload`.
 */
export type WidgetExecutionPayload =
  ErrorExecutionPayload | HttpExecutionPayload | SqlExecutionPayload | TextExecutionPayload;

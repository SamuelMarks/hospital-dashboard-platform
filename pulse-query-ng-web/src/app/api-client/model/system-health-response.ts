/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { LlmHealthSchema } from './llm-health-schema';
import { DatabaseSummarySchema } from './database-summary-schema';
import { DiagnosticWarningSchema } from './diagnostic-warning-schema';
import { DataHealthSchema } from './data-health-schema';
import { PostgresHealthSchema } from './postgres-health-schema';
import { DuckDbHealthSchema } from './duck-db-health-schema';
import { TemplateHealthSchema } from './template-health-schema';

/**
 * Schema for aggregated system health response.
 */
export interface SystemHealthResponse {
  /** Overall health status: healthy, degraded, unhealthy, or critical. */
  status?: string;
  /** Overall health status: healthy, degraded, unhealthy, or critical. */
  overall_status: string;
  /** ISO timestamp of health assessment. */
  timestamp: string;
  /** Boolean connectivity summary for PostgreSQL and DuckDB. */
  database?: DatabaseSummarySchema;
  /** Relational database health. */
  postgres: PostgresHealthSchema;
  /** OLAP analytics database health. */
  duckdb: DuckDbHealthSchema;
  /** Data readiness and ingestion health. */
  data: DataHealthSchema;
  /** Clinical datasets readiness and row count health. */
  datasets: DataHealthSchema;
  /** Template registry health. */
  templates: TemplateHealthSchema;
  /** LLM provider configuration health. */
  llm: LlmHealthSchema;
  /** Active diagnostic warnings. */
  warnings?: DiagnosticWarningSchema[];
}

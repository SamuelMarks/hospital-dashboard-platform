/**
 * @fileoverview Generated OpenAPI artifact for Hospital Analytics Platform.
 */

import { ColumnInfo } from './column-info';

/**
 * Metadata for an analytical DuckDB table and its columns.
 */
export interface TableInfo {
  /** Unqualified or catalog-qualified DuckDB table name. */
  table_name: string;
  /** Ordered column metadata definitions. */
  columns: ColumnInfo[];
}

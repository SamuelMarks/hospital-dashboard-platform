"""
Database Schema Models.

Defines Pydantic models for representing the analytical database structure
(Tables and Columns). Used by the Schema API to support frontend IntelliSense.
"""

from pydantic import BaseModel, ConfigDict, Field


class ColumnInfo(BaseModel):
  """
  Metadata for a single DuckDB analytical column.

  Attributes:
      name (str): Column identifier in the DuckDB table.
      type (str): DuckDB SQL data type name (e.g., `'VARCHAR'`, `'BIGINT'`, `'TIMESTAMP'`).
  """

  name: str = Field(..., description="Column identifier in the DuckDB table.")
  type: str = Field(..., description="DuckDB SQL data type name (e.g., 'VARCHAR', 'BIGINT').")

  model_config = ConfigDict(from_attributes=True)


class TableInfo(BaseModel):
  """
  Metadata for an analytical DuckDB table and its columns.

  Attributes:
      table_name (str): Unqualified or catalog-qualified DuckDB table name.
      columns (list[ColumnInfo]): Ordered column metadata definitions.
  """

  table_name: str = Field(..., description="Unqualified or catalog-qualified DuckDB table name.")
  columns: list[ColumnInfo] = Field(..., description="Ordered column metadata definitions.")

  model_config = ConfigDict(from_attributes=True)

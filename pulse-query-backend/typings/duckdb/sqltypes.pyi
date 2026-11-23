"""Type stubs for `duckdb.sqltypes`."""

class DuckDBPyType:
  """DuckDB Python logical column/UDF parameter type descriptor."""

  def __init__(self, type_str: str = "") -> None:
    """Initializes a `DuckDBPyType` from a SQL type name."""

VARCHAR: DuckDBPyType
BIGINT: DuckDBPyType
INTEGER: DuckDBPyType
DOUBLE: DuckDBPyType
FLOAT: DuckDBPyType
BOOLEAN: DuckDBPyType
DATE: DuckDBPyType
TIMESTAMP: DuckDBPyType
BLOB: DuckDBPyType

__all__ = [
  "BIGINT",
  "BLOB",
  "BOOLEAN",
  "DATE",
  "DOUBLE",
  "FLOAT",
  "INTEGER",
  "TIMESTAMP",
  "VARCHAR",
  "DuckDBPyType",
]

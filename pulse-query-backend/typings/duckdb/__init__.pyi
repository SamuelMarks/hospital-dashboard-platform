"""Type stubs for `duckdb`."""

from collections.abc import Callable, Mapping, Sequence
from datetime import date, datetime, time
from decimal import Decimal
from types import TracebackType
from uuid import UUID

from duckdb import sqltypes as sqltypes
from duckdb.sqltypes import DuckDBPyType as DuckDBPyType

DuckDBScalar = str | int | float | bool | datetime | date | time | Decimal | UUID | None

class Error(Exception):
  """Base exception raised by DuckDB operations."""

class DatabaseError(Error):
  """Database engine error raised by DuckDB."""

class OperationalError(DatabaseError):
  """Operational database error raised by DuckDB."""

class ProgrammingError(DatabaseError):
  """SQL programming error raised by DuckDB."""

class IntegrityError(DatabaseError):
  """Constraint/integrity violation raised by DuckDB."""

class DataError(DatabaseError):
  """Data conversion/range error raised by DuckDB."""

class NotSupportedError(DatabaseError):
  """Unsupported feature error raised by DuckDB."""

class CatalogException(ProgrammingError):
  """Missing table/view/function catalog error raised by DuckDB."""

class BinderException(ProgrammingError):
  """Column/type binder error raised by DuckDB."""

class ParserException(ProgrammingError):
  """SQL syntax parser error raised by DuckDB."""

class IOException(OperationalError):
  """Filesystem or lock I/O error raised by DuckDB."""

class PermissionException(OperationalError):
  """External access or read-only permission violation raised by DuckDB."""

class InvalidInputException(ProgrammingError):
  """Invalid argument or SQL parameter input error raised by DuckDB."""

class ConstraintException(IntegrityError):
  """Primary key, foreign key, or check constraint error raised by DuckDB."""

class ConnectionException(OperationalError):
  """Closed or invalid connection error raised by DuckDB."""

class DuckDBPyConnection:
  """In-process DuckDB analytical connection and cursor handle."""

  @property
  def description(self) -> Sequence[Sequence[DuckDBScalar | DuckDBPyType]] | None:
    """Result-set column metadata tuples."""

  def execute(
    self,
    query: str,
    parameters: Sequence[object] | Mapping[str, object] | None = None,
  ) -> DuckDBPyConnection:
    """Executes `query` with optional bound `parameters`."""

  def executemany(
    self,
    query: str,
    parameters: Sequence[Sequence[object]] | None = None,
  ) -> DuckDBPyConnection:
    """Executes `query` across multiple parameter tuples."""

  def fetchall(self) -> list[tuple[DuckDBScalar, ...]]:
    """Fetches all remaining rows from the active result set."""

  def fetchone(self) -> tuple[DuckDBScalar, ...] | None:
    """Fetches the next row from the active result set, or `None`."""

  def fetchmany(self, size: int = 1) -> list[tuple[DuckDBScalar, ...]]:
    """Fetches up to `size` rows from the active result set."""

  def cursor(self) -> DuckDBPyConnection:
    """Creates a child cursor sharing the underlying database catalog."""

  def duplicate(self) -> DuckDBPyConnection:
    """Duplicates this DuckDB connection."""

  def close(self) -> None:
    """Closes this DuckDB connection handle."""

  def create_function(
    self,
    name: str,
    function: Callable[..., str | int | float | bool | None],
    parameters: Sequence[DuckDBPyType] | None = None,
    return_type: DuckDBPyType | None = None,
    *,
    type: str = "native",
    null_handling: str = "default",
    exception_handling: str = "default",
    side_effects: bool = False,
  ) -> DuckDBPyConnection:
    """Registers a Python scalar UDF on this DuckDB connection."""

  def remove_function(self, name: str) -> DuckDBPyConnection:
    """Removes a previously registered Python scalar UDF."""

  def __enter__(self) -> DuckDBPyConnection:
    """Enters context manager returning `self`."""

  def __exit__(
    self,
    exc_type: type[BaseException] | None,
    exc_val: BaseException | None,
    exc_tb: TracebackType | None,
  ) -> None:
    """Closes the connection upon exiting context manager."""

def connect(
  database: str = ":memory:",
  read_only: bool = False,
  config: Mapping[str, str | int | float | bool] | None = None,
) -> DuckDBPyConnection:
  """Opens a read-write or read-only DuckDB connection to `database`."""

__all__ = [
  "BinderException",
  "CatalogException",
  "ConnectionException",
  "ConstraintException",
  "DataError",
  "DatabaseError",
  "DuckDBPyConnection",
  "DuckDBPyType",
  "DuckDBScalar",
  "Error",
  "IOException",
  "IntegrityError",
  "InvalidInputException",
  "NotSupportedError",
  "OperationalError",
  "ParserException",
  "PermissionException",
  "ProgrammingError",
  "connect",
  "sqltypes",
]

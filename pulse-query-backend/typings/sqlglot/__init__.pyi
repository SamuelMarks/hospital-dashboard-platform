"""Type stubs for `sqlglot`."""

from sqlglot import errors as errors, exp as exp
from sqlglot.errors import (
  ErrorLevel as ErrorLevel,
  ParseError as ParseError,
  SqlglotError as SqlglotError,
  TokenError as TokenError,
)

def parse(
  sql: str,
  read: str | None = None,
  dialect: str | None = None,
  error_level: ErrorLevel | None = None,
) -> list[exp.Expression | None]:
  """Parses one or more SQL statements into SQLGlot AST nodes."""

def parse_one(
  sql: str,
  read: str | None = None,
  dialect: str | None = None,
  error_level: ErrorLevel | None = None,
) -> exp.Expression:
  """Parses a single SQL statement into a SQLGlot AST node."""

def transpile(
  sql: str,
  read: str | None = None,
  write: str | None = None,
  pretty: bool = False,
  error_level: ErrorLevel | None = None,
) -> list[str]:
  """Transpiles `sql` from `read` dialect into `write` dialect."""

__all__ = ["ErrorLevel", "ParseError", "SqlglotError", "TokenError", "errors", "exp", "parse", "parse_one", "transpile"]

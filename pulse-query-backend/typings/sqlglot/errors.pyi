"""Type stubs for `sqlglot.errors`."""

from enum import auto, Enum

class ErrorLevel(Enum):
  """SQLGlot parser error handling severity levels."""

  IGNORE = auto()
  WARN = auto()
  RAISE = auto()
  IMMEDIATE = auto()

class SqlglotError(Exception):
  """Base exception raised by `sqlglot` parsing and transpilation."""

class ParseError(SqlglotError):
  """Exception raised when SQL syntax cannot be parsed into an AST."""

class TokenError(SqlglotError):
  """Exception raised when SQL tokenization fails."""

class OptimizeError(SqlglotError):
  """Exception raised when AST optimization fails."""

__all__ = ["ErrorLevel", "OptimizeError", "ParseError", "SqlglotError", "TokenError"]

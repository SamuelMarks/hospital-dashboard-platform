"""Type stubs for `asyncpg` driver exception hierarchy."""

class PostgresError(Exception):
  """Base exception raised by the `asyncpg` PostgreSQL driver."""

__all__ = ["PostgresError"]

"""Type stubs for `sqlglot.exp`."""

from collections.abc import Iterator
from typing import TypeVar

_E = TypeVar("_E", bound="Expression")

class Expression:
  """Base SQLGlot AST node."""

  args: dict[str, object]

  @property
  def key(self) -> str:
    """Expression AST node kind key."""

  @property
  def name(self) -> str:
    """Identifier or expression string name."""

  @property
  def this(self) -> Expression | str | None:
    """Primary child AST node."""

  def walk(self, bfs: bool = True) -> Iterator[Expression]:
    """Yields all descendant AST expressions."""

  def find(self, *expression_types: type[_E]) -> _E | None:
    """Finds the first descendant matching `expression_types`."""

  def find_all(self, *expression_types: type[_E]) -> Iterator[_E]:
    """Yields all descendants matching `expression_types`."""

  def sql(self, dialect: str | None = None, pretty: bool = False) -> str:
    """Serializes this AST node back into SQL text."""

class Select(Expression):
  """SQL `SELECT` statement AST node."""

class Union(Expression):
  """SQL `UNION` statement AST node."""

class Subquery(Expression):
  """SQL subquery AST node."""

class With(Expression):
  """SQL `WITH` common table expression clause AST node."""

class CTE(Expression):
  """Single Common Table Expression AST node."""

class Table(Expression):
  """SQL table reference AST node."""

  @property
  def db(self) -> str:
    """Schema/database qualifier name."""

  @property
  def catalog(self) -> str:
    """Catalog qualifier name."""

class Column(Expression):
  """SQL column reference AST node."""

  @property
  def table(self) -> str:
    """Table qualifier name."""

class Identifier(Expression):
  """SQL identifier AST node."""

class Drop(Expression):
  """SQL `DROP` DDL statement AST node."""

class Delete(Expression):
  """SQL `DELETE` DML statement AST node."""

class Update(Expression):
  """SQL `UPDATE` DML statement AST node."""

class Insert(Expression):
  """SQL `INSERT` DML statement AST node."""

class Alter(Expression):
  """SQL `ALTER` DDL statement AST node."""

class Create(Expression):
  """SQL `CREATE` DDL statement AST node."""

class Command(Expression):
  """Arbitrary/unstructured SQL command AST node."""

class Copy(Expression):
  """SQL `COPY` statement AST node."""

class Attach(Expression):
  """DuckDB `ATTACH` statement AST node."""

class Detach(Expression):
  """DuckDB `DETACH` statement AST node."""

class Pragma(Expression):
  """SQL `PRAGMA` statement AST node."""

class Set(Expression):
  """SQL `SET` session statement AST node."""

class Anonymous(Expression):
  """Unrecognized/anonymous SQL function call AST node."""

class Func(Expression):
  """Typed SQL function call AST node."""

__all__ = [
  "CTE",
  "Alter",
  "Anonymous",
  "Attach",
  "Column",
  "Command",
  "Copy",
  "Create",
  "Delete",
  "Detach",
  "Drop",
  "Expression",
  "Func",
  "Identifier",
  "Insert",
  "Pragma",
  "Select",
  "Set",
  "Subquery",
  "Table",
  "Union",
  "Update",
  "With",
]

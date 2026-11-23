"""
DuckDB `ask_gemma(prompt)` Scalar UDF Registrar for `gemma-4-sql`.

Registers either the native `gemma_4_sql.sdk.duckdb_extension.embed_in_duckdb`
function or an in-process Python scalar UDF backed by a SQL generator callable.
"""

from __future__ import annotations

import json
from typing import Protocol, runtime_checkable, TYPE_CHECKING

from app.core.result import AppError, AppResult, Err, ErrorCode, Ok

if TYPE_CHECKING:
  from app.services.llm.gemma4_sdk_adapter import Gemma4SqlResultDict
  from types import ModuleType
  from collections.abc import Callable


@runtime_checkable
class DuckDBUdfConnProtocol(Protocol):
  """Runtime-checkable protocol for a DuckDB connection supporting `.create_function(...)`."""

  def create_function(self, name: str, function: Callable[[str], str]) -> None:
    """
    Registers a Python scalar UDF on the DuckDB connection.

    Args:
        name (str): SQL function name.
        function (Callable[[str], str]): Python callable accepting a prompt string and returning JSON string.
    """


@runtime_checkable
class Gemma4SqlDuckDbExtensionProtocol(Protocol):
  """Runtime-checkable protocol for `gemma_4_sql.sdk.duckdb_extension`."""

  def embed_in_duckdb(
    self,
    duck_conn: DuckDBUdfConnProtocol | None,
    model_name: str = "google/gemma-4-sql-9b",
    backend: str = "mlx",
    ddl: str = "",
  ) -> None:
    """
    Registers the `ask_gemma` scalar UDF inside a DuckDB connection.

    Args:
        duck_conn (DuckDBUdfConnProtocol | None): Active DuckDB connection.
        model_name (str): Target model identifier.
        backend (str): Backend engine identifier.
        ddl (str): Schema DDL string.
    """


def load_gemma4_sql_duckdb_module(
  import_module_fn: Callable[[str], ModuleType],
) -> Gemma4SqlDuckDbExtensionProtocol | None:
  """
  Dynamically loads `gemma_4_sql.sdk.duckdb_extension` via `import_module_fn` when installed.

  Args:
      import_module_fn (Callable[[str], ModuleType]): Module importer callable (`importlib.import_module`).

  Returns:
      Gemma4SqlDuckDbExtensionProtocol | None: Loaded extension module or None.
  """
  try:
    mod = import_module_fn("gemma_4_sql.sdk.duckdb_extension")
    if isinstance(mod, Gemma4SqlDuckDbExtensionProtocol):
      return mod
  except ImportError:
    return None
  return None


def register_gemma4_duckdb_udf_with_generator(
  duck_conn: DuckDBUdfConnProtocol | None,
  target_model: str,
  target_backend: str,
  ddl: str,
  ext_mod: Gemma4SqlDuckDbExtensionProtocol | None,
  sql_generator_fn: Callable[[str, str], Gemma4SqlResultDict],
) -> AppResult[bool]:
  """
  Registers the `ask_gemma(prompt)` scalar UDF on `duck_conn` using `ext_mod` or `sql_generator_fn`.

  Args:
      duck_conn (DuckDBUdfConnProtocol | None): Active DuckDB connection instance supporting `.create_function`.
      target_model (str): Resolved `gemma-4-sql` model identifier.
      target_backend (str): Resolved backend engine identifier.
      ddl (str): Schema DDL context string.
      ext_mod (Gemma4SqlDuckDbExtensionProtocol | None): Optional installed SDK DuckDB extension module.
      sql_generator_fn (Callable[[str, str], Gemma4SqlResultDict]): Fallback `(prompt, ddl)` SQL synthesis callable.

  Returns:
      AppResult[bool]: `Ok(True)` when registered, or `Err(AppError)` on failure.
  """
  try:
    if ext_mod is not None:
      ext_mod.embed_in_duckdb(duck_conn, model_name=target_model, backend=target_backend, ddl=ddl)
      return Ok(True)

    if not isinstance(duck_conn, DuckDBUdfConnProtocol):
      return Err(
        AppError(
          code=ErrorCode.DUCKDB_STORAGE_ERROR,
          message="DuckDB connection does not support create_function.",
          status_code=500,
        )
      )

    def _ask_gemma_udf(prompt: str) -> str:
      """
      Executes `gemma-4-sql` SQL synthesis from inside a DuckDB SQL expression.

      Args:
          prompt (str): Natural language question.

      Returns:
          str: JSON payload with `generated_sql` and `success`.
      """
      sql_res = sql_generator_fn(prompt, ddl)
      return json.dumps(
        {
          "generated_sql": sql_res["sql"],
          "backend": sql_res["backend"],
          "confidence": sql_res.get("confidence", 0.95),
          "success": True,
        }
      )

    duck_conn.create_function("ask_gemma", _ask_gemma_udf)
    return Ok(True)
  except (RuntimeError, ValueError, TypeError, OSError, AttributeError) as exc:
    return Err(
      AppError(
        code=ErrorCode.LLM_PROVIDER_ERROR,
        message=f"Failed to register ask_gemma UDF: {exc!s}",
        status_code=500,
      )
    )


__all__ = [
  "DuckDBUdfConnProtocol",
  "Gemma4SqlDuckDbExtensionProtocol",
  "load_gemma4_sql_duckdb_module",
  "register_gemma4_duckdb_udf_with_generator",
]

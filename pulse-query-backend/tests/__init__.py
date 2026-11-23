"""Backend unit and integration test suite package."""

from collections.abc import Generator
from pathlib import Path
import sys

import duckdb as _duckdb_prewarm
import mpax as _mpax_prewarm
import pytest

_ = (_duckdb_prewarm, _mpax_prewarm)

BACKEND_ROOT = Path(__file__).resolve().parents[1]
_SRC_DIR = str(BACKEND_ROOT / "src")
if _SRC_DIR not in sys.path:
  sys.path.insert(0, _SRC_DIR)


@pytest.hookimpl(hookwrapper=True)
def pytest_load_initial_conftests(
  early_config: pytest.Config, parser: pytest.Parser, args: list[str]
) -> Generator[None, None, None]:
  """
  Normalize coverage config and source paths when pytest is invoked from parent directories.

  Args:
      early_config (pytest.Config): Early pytest configuration object.
      parser (pytest.Parser): Command-line option parser.
      args (list[str]): Raw command-line arguments.

  Yields:
      None: Control back to pytest hook execution chain.
  """
  _ = parser, args
  ns = early_config.known_args_namespace
  cov_source: list[str] | None = ns.cov_source
  if cov_source:
    ns.cov_config = str(BACKEND_ROOT / "pyproject.toml")
    ns.cov_source = [
      str(BACKEND_ROOT / src) if src in {"scripts", "alembic"} and (BACKEND_ROOT / src).is_dir() else src
      for src in cov_source
    ]
  yield

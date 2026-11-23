"""
Chat SQL Extraction, `sqlglot` AST Validation, Hashing & Markdown Formatting Module.

Encapsulates Markdown SQL code-fence parsing, DuckDB `sqlglot` AST validation,
canonical SQL fingerprinting, model-identity query detection, system prompt
assembly, and tabular Markdown formatting for conversational analytics.
"""

from __future__ import annotations

import logging
import re

import sqlglot

from app.services.sql_utils import sql_fingerprint
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.schemas.json_types import SqlRow
  from collections.abc import Sequence

logger = logging.getLogger(__name__)

DIRECT_SQL_MODEL_IDS: frozenset[str] = frozenset({"sql", "sql [no model]", "sql/duckdb", "sql:duckdb"})

LOCAL_OLLAMA_MODEL_PREFIXES: tuple[str, ...] = (
  "ollama:",
  "ollama/",
  "gemma:2b",
  "gemma2:",
  "gemma3:",
  "gemma4:",
  "llama3",
  "phi4",
  "phi3",
  "qwen2.5",
)

_MODEL_IDENTITY_QUERY_RE: re.Pattern[str] = re.compile(
  r"^\s*(?:what\s+is\s+my\s+model|what\s+model\s+(?:are\s+you|is\s+this|am\s+i\s+using)|which\s+(?:model|llm)\s+(?:are\s+you|is\s+this|am\s+i\s+using)|what\s+is\s+your\s+model(?:\s+name)?)\s*[?.!]*\s*$",
  re.IGNORECASE,
)

_RAW_SQL_START_RE: re.Pattern[str] = re.compile(
  r"^\s*(?:--|/\*|SELECT\b|WITH\b|PRAGMA\b|EXPLAIN\b|VALUES\b|SHOW\b|DESCRIBE\b)",
  re.IGNORECASE,
)

_KNOWN_PROVIDER_PREFIXES: tuple[str, ...] = (
  "ollama:",
  "ollama/",
  "gemma4sql:",
  "gemma4sql/",
  "gemma-4-sql:",
  "gemma-4-sql/",
  "gemini:",
  "gemini/",
  "openai:",
  "openai/",
  "anthropic:",
  "anthropic/",
  "mistral:",
  "mistral/",
  "llamacpp:",
  "llamacpp/",
  "mock:",
  "mock/",
)


def is_local_ollama_identifier(model_id: str | None) -> bool:
  """
  Checks whether a model identifier targets a local Ollama model

  (e.g., `'ollama:gemma:2b'`, `'gemma:2b'`, `'llama3.2:1b'`, `'phi4-mini'`).

  Args:
      model_id (str | None): Target model identifier string.

  Returns:
      bool: True if the identifier targets a local Ollama model, False otherwise.
  """
  if not model_id:
    return False
  low = model_id.strip().lower()
  return any(low.startswith(prefix) for prefix in LOCAL_OLLAMA_MODEL_PREFIXES)


def is_model_identity_query(user_query: str | None) -> bool:
  """
  Checks whether the user prompt is a meta-question asking for the active LLM model identifier

  (e.g., `'What is my model'`).

  Args:
      user_query (str | None): Raw user message text.

  Returns:
      bool: True if the query asks for the active model identity, False otherwise.
  """
  if not user_query:
    return False
  return bool(_MODEL_IDENTITY_QUERY_RE.match(user_query.strip()))


def build_model_identity_sql_block(model_identifier: str, provider_name: str = "") -> str:
  """
  Constructs a markdown response with a natural-language model summary, an inline Markdown

  result table, and a ` ```sql ` block answering a model-identity query using a `SELECT '<model>'`
  query and `--` SQL comments explaining the SQL.

  Args:
      model_identifier (str): Model identifier string (e.g., `'ollama:gemma:2b'`).
      provider_name (str): Human-readable provider display name.

  Returns:
      str: Markdown response containing the active model identity, inline table, and ` ```sql ` block.
  """
  clean_model = model_identifier.strip()
  for prefix in _KNOWN_PROVIDER_PREFIXES:
    if clean_model.lower().startswith(prefix):
      clean_model = clean_model[len(prefix) :]
      break
  safe_literal = clean_model.replace("'", "''") or "unknown"
  label = provider_name.strip() or model_identifier.strip() or safe_literal
  nl = chr(10)
  return (
    f"Active model: **{safe_literal}** (`{label}`).{nl}{nl}"
    f"| model | processor |{nl}"
    f"| :--- | :--- |{nl}"
    f"| {safe_literal} | {label} |{nl}{nl}"
    f"```sql{nl}-- Active LLM processor for this query: {label}{nl}SELECT '{safe_literal}' AS model;{nl}```"
  )


def _is_valid_sql_block(candidate_sql: str) -> bool:
  """
  Checks whether a candidate SQL string parses as a valid non-column DuckDB statement.

  Args:
      candidate_sql (str): Candidate SQL text to validate.

  Returns:
      bool: True if valid DuckDB SQL statement, False otherwise.
  """
  parsed = sqlglot.parse(candidate_sql, read="duckdb")
  return bool(parsed and any(stmt for stmt in parsed if stmt and not isinstance(stmt, sqlglot.exp.Column)))


def _validate_first_sql_candidate(candidates: Sequence[str], log_failures: bool = False) -> str | None:
  """
  Iterates over candidate SQL strings and returns the first one that validates as DuckDB SQL.

  Args:
      candidates (Sequence[str]): Candidate SQL snippets to validate.
      log_failures (bool): Whether to log a warning when `sqlglot` validation raises an error.

  Returns:
      str | None: First valid SQL query string, or None if none validate.
  """
  for candidate in candidates:
    candidate_sql = str(candidate).strip()
    if candidate_sql:
      try:
        if _is_valid_sql_block(candidate_sql):
          return candidate_sql
      except (sqlglot.errors.SqlglotError, ValueError, TypeError, RuntimeError) as exc:
        if log_failures:
          logger.warning(f"Explicit SQL block failed validation: {exc}")
  return None


def extract_and_validate_chat_sql(text: str | None) -> str | None:
  """
  Scans text for Markdown SQL blocks (or raw SQL + SQL comments if no code fence is present),

  extracts the first valid statement, and performs a syntax check using `sqlglot`.

  Args:
      text (str | None): Raw LLM response text or raw SQL input.

  Returns:
      str | None: Valid SQL query string if found, otherwise None.
  """
  if not text:
    return None

  sql_matches: list[str] = re.findall(r"```sql\s+(.*?)\s*```", text, re.DOTALL | re.IGNORECASE)
  explicit_valid = _validate_first_sql_candidate(sql_matches, log_failures=True)
  if explicit_valid is not None:
    return explicit_valid

  generic_matches: list[str] = re.findall(r"```(?:[a-zA-Z0-9_-]+)?\s+(.*?)\s*```", text, re.DOTALL)
  generic_valid = _validate_first_sql_candidate(generic_matches, log_failures=False)
  if generic_valid is not None:
    return generic_valid

  stripped_raw = text.strip()
  if "```" not in stripped_raw and _RAW_SQL_START_RE.match(stripped_raw):
    return _validate_first_sql_candidate([stripped_raw], log_failures=False)

  return None


def compute_chat_sql_hash(sql_code: str | None) -> str | None:
  """
  Computes the normalized SHA-256 fingerprint for an extracted SQL query string.

  Args:
      sql_code (str | None): Validated SQL snippet or None.

  Returns:
      str | None: Canonical SQL hash string when `sql_code` is non-empty, else None.
  """
  return sql_fingerprint(sql_code) if sql_code else None


def build_chat_system_prompt(schema_context: str) -> str:
  """
  Constructs the system prompt for the Hospital Analytics Chat Assistant.

  Enforces the strict platform policy that LLMs are ONLY permitted to generate
  read-only DuckDB SQL and SQL comments (`-- ...`) explaining the SQL.

  Args:
      schema_context (str): Formatted database schema and macro documentation string.

  Returns:
      str: Complete system prompt string.
  """
  header = (
    "You are an expert Hospital Analytics SQL Generator. "
    "You are ONLY permitted to generate valid read-only DuckDB SQL and SQL comments (-- ...) explaining the SQL. "
    "Output your response strictly inside a single markdown block ```sql ... ``` containing only SQL comments and SQL statements. "
    "Never output conversational prose outside SQL comments. "
    "If the user asks for your model name, output `SELECT '<model_name>' AS model;` with a `--` SQL comment. "
    "Do not execute or generate DML/DDL (INSERT/UPDATE/DELETE/DROP)."
  )
  nl = chr(10)
  return f"{header}{nl}{nl}Schema:{nl}{schema_context}"


def format_markdown_table(columns: Sequence[str], data: Sequence[SqlRow]) -> str:
  """
  Formats tabular query results into a standard Markdown table string.

  Args:
      columns (Sequence[str]): Ordered column names from the query result.
      data (Sequence[SqlRow]): Sequence of row mappings.

  Returns:
      str: Formatted Markdown table string, or `'_No rows returned._'` if empty.
  """
  resolved_cols = list(columns) if columns else (list(data[0].keys()) if data else [])
  if not resolved_cols:
    return "_No rows returned._"
  nl = chr(10)
  escaped_headers = [str(col).replace("|", r"\|") for col in resolved_cols]
  header_line = "| " + " | ".join(escaped_headers) + " |"
  separator_line = "| " + " | ".join(["---"] * len(resolved_cols)) + " |"
  if not data:
    return f"{header_line}{nl}{separator_line}{nl}{nl}_No rows returned._"
  row_lines: list[str] = []
  for row in data:
    cells = [
      str(row.get(col, "") if row.get(col) is not None else "").replace("|", r"\|").replace(nl, " ")
      for col in resolved_cols
    ]
    row_lines.append("| " + " | ".join(cells) + " |")
  return nl.join([header_line, separator_line, *row_lines])


__all__ = [
  "DIRECT_SQL_MODEL_IDS",
  "LOCAL_OLLAMA_MODEL_PREFIXES",
  "build_chat_system_prompt",
  "build_model_identity_sql_block",
  "compute_chat_sql_hash",
  "extract_and_validate_chat_sql",
  "format_markdown_table",
  "is_local_ollama_identifier",
  "is_model_identity_query",
]

"""
Gemma-4-SQL Native SDK Adapter & OpenAI-Compatible Completion Chunk Wrappers.

Provides strongly typed runtime-checkable protocols and completion wrappers for
`gemma_4_sql.sdk.inference` (`generate_sql`) and `LLMArenaClient` integration.
"""

from __future__ import annotations

import re
from typing import Protocol, TypedDict, runtime_checkable, TYPE_CHECKING


if TYPE_CHECKING:
  from app.schemas.json_types import JsonValue
  from types import ModuleType
  from collections.abc import Callable


class Gemma4SqlResultDict(TypedDict, total=False):
  """
  Typed dictionary representing a `gemma-4-sql` generation payload.

  Attributes:
      sql (str): Generated DuckDB SQL query string.
      confidence (float): Optional beam search confidence score `[0.0, 1.0]`.
      backend (str): Backend framework identifier (`'mlx'`, `'jax'`, `'pytorch'`, `'api'`, `'schema_synth'`).
      status (str): Execution status string.
  """

  sql: str
  confidence: float
  backend: str
  status: str


@runtime_checkable
class Gemma4SqlInferenceModuleProtocol(Protocol):
  """Runtime-checkable protocol for `gemma_4_sql.sdk.inference`."""

  def generate_sql(
    self,
    model_name: str,
    prompt: str,
    beam_width: int = 3,
    max_length: int = 50,
    backend: str = "mlx",
    **kwargs: JsonValue,
  ) -> dict[str, JsonValue]:
    """
    Generates SQL from a natural language prompt using `gemma-4-sql`.

    Args:
        model_name (str): Target model name.
        prompt (str): Natural language and DDL prompt.
        beam_width (int): Beam search width.
        max_length (int): Maximum generated token length.
        backend (str): Target backend name.
        **kwargs (JsonValue): Additional generation parameters.

    Returns:
        dict[str, JsonValue]: Dictionary containing `'sql'` and optional `'confidence'`.
    """


class _CompletionMessage:
  """Completion message wrapper conforming to `CompletionMessageProtocol`."""

  def __init__(self, content: str) -> None:
    """
    Initializes the completion message with `content`.

    Args:
        content (str): Generated markdown/SQL content string.
    """
    self._content = content

  @property
  def content(self) -> str | None:
    """
    Returns the message content string.

    Returns:
        str | None: Generated completion text.
    """
    return self._content


class _CompletionChoice:
  """Completion choice wrapper conforming to `CompletionMessageChoiceProtocol`."""

  def __init__(self, content: str) -> None:
    """
    Initializes the choice with a `_CompletionMessage`.

    Args:
        content (str): Generated markdown/SQL content string.
    """
    self._message = _CompletionMessage(content)

  @property
  def message(self) -> _CompletionMessage:
    """
    Returns the completion message object.

    Returns:
        _CompletionMessage: Wrapped message object.
    """
    return self._message


class Gemma4SqlCompletionChunk:
  """Completion response object conforming to `CompletionChunkProtocol` for seamless `LLMArenaClient` integration."""

  def __init__(self, content: str) -> None:
    """
    Initializes the completion chunk with a single choice containing `content`.

    Args:
        content (str): Generated markdown/SQL response string.
    """
    self._choices = [_CompletionChoice(content)]

  @property
  def choices(self) -> list[_CompletionChoice]:
    """
    Returns the list of completion choices.

    Returns:
        list[_CompletionChoice]: Single-element completion choice list.
    """
    return self._choices


def extract_clean_sql(raw_sql: str) -> str:
  """
  Cleans markdown fences and trailing commentary from a raw SQL generation string.

  Args:
      raw_sql (str): Raw SQL or markdown text returned by a model.

  Returns:
      str: Trimmed DuckDB SQL query string.
  """
  cleaned = raw_sql.strip()
  fence_match = re.search(r"```(?:sql)?\s*(.*?)\s*```", cleaned, re.DOTALL | re.IGNORECASE)
  if fence_match:
    cleaned = fence_match.group(1).strip()
  if not cleaned.endswith(";"):
    cleaned = f"{cleaned};"
  return cleaned


def load_gemma4_sql_inference_module(
  import_module_fn: Callable[[str], ModuleType],
) -> Gemma4SqlInferenceModuleProtocol | None:
  """
  Dynamically loads `gemma_4_sql.sdk.inference` via `import_module_fn` when installed.

  Args:
      import_module_fn (Callable[[str], ModuleType]): Module importer callable (`importlib.import_module`).

  Returns:
      Gemma4SqlInferenceModuleProtocol | None: Validated inference module or None if unavailable.
  """
  try:
    mod = import_module_fn("gemma_4_sql.sdk.inference")
    if isinstance(mod, Gemma4SqlInferenceModuleProtocol):
      return mod
  except ImportError:
    return None
  return None


def invoke_gemma4_sdk_sql(
  sdk_mod: Gemma4SqlInferenceModuleProtocol,
  model_name: str,
  full_prompt: str,
  beam_width: int,
  max_length: int,
  backend: str,
  show_confidence: bool,
) -> Gemma4SqlResultDict | None:
  """
  Invokes `sdk_mod.generate_sql(...)` and normalizes non-placeholder SQL results.

  Args:
      sdk_mod (Gemma4SqlInferenceModuleProtocol): Loaded `gemma_4_sql.sdk.inference` module.
      model_name (str): Target `gemma-4-sql` model identifier.
      full_prompt (str): Combined DDL + question prompt.
      beam_width (int): Beam search width.
      max_length (int): Maximum generated token count.
      backend (str): Backend framework (`'mlx'`, `'jax'`, `'pytorch'`).
      show_confidence (bool): Whether confidence telemetry is requested.

  Returns:
      Gemma4SqlResultDict | None: Normalized SQL payload, or None if the SDK returned empty/placeholder SQL.
  """
  sdk_res = sdk_mod.generate_sql(
    model_name,
    full_prompt,
    beam_width=beam_width,
    max_length=max_length,
    backend=backend,
    show_confidence=show_confidence,
  )
  raw_sdk_sql = str(sdk_res.get("sql") or "")
  if raw_sdk_sql.strip() and not raw_sdk_sql.strip().lower().startswith("select * from table"):
    conf_val = sdk_res.get("confidence", 0.95)
    conf_num = float(conf_val) if isinstance(conf_val, (int, float)) else 0.95
    return {
      "sql": extract_clean_sql(raw_sdk_sql),
      "confidence": conf_num,
      "backend": backend,
      "status": str(sdk_res.get("status", f"success_{backend}")),
    }
  return None


__all__ = [
  "Gemma4SqlCompletionChunk",
  "Gemma4SqlInferenceModuleProtocol",
  "Gemma4SqlResultDict",
  "extract_clean_sql",
  "invoke_gemma4_sdk_sql",
  "load_gemma4_sql_inference_module",
]

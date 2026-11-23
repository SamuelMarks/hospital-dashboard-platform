"""
Gemma-4-SQL Remote Continuous-Batching HTTP Client Adapter.

Dispatches synchronous SQL generation requests to a `gemma-4-sql serve` endpoint
(`POST /v1/generate_sql`) and normalizes confidence and SQL output.
"""

from __future__ import annotations

import httpx

from app.services.llm.gemma4_sdk_adapter import Gemma4SqlResultDict, extract_clean_sql


class EmptyRemoteSqlError(ValueError):
  """Raised when a remote `gemma-4-sql serve` instance returns an empty SQL string."""

  def __init__(self) -> None:
    """Initializes `EmptyRemoteSqlError` with a descriptive diagnostic message."""
    super().__init__("Remote gemma-4-sql server returned empty SQL.")


def invoke_gemma4_http_sql(
  api_base: str,
  model_name: str,
  full_prompt: str,
  beam_width: int,
  max_length: int,
  backend: str,
  http_client_cls: type[httpx.Client] = httpx.Client,
) -> Gemma4SqlResultDict:
  """
  Calls a remote `gemma-4-sql serve` HTTP endpoint (`POST /v1/generate_sql`).

  Args:
      api_base (str): Base URL of the `gemma-4-sql serve` instance (without trailing slash).
      model_name (str): Target `gemma-4-sql` model name.
      full_prompt (str): Combined DuckDB DDL and user analytical question.
      beam_width (int): Beam search width.
      max_length (int): Maximum generated token length.
      backend (str): Target backend name.
      http_client_cls (type[httpx.Client]): HTTP client constructor (`httpx.Client`).

  Returns:
      Gemma4SqlResultDict: Normalized SQL, confidence, backend, and status dictionary.

  Raises:
      EmptyRemoteSqlError: If the remote server returns an empty SQL string.
      httpx.HTTPError: If the HTTP request fails or returns a non-2xx status code.
  """
  with http_client_cls(timeout=10.0) as client:
    resp = client.post(
      f"{api_base}/v1/generate_sql",
      json={
        "model": model_name,
        "prompt": full_prompt,
        "beam_width": beam_width,
        "max_length": max_length,
        "backend": backend,
      },
    )
    resp.raise_for_status()
    payload = resp.json()
    raw_sql = str(payload.get("sql") or payload.get("response") or "")
    if not raw_sql.strip():
      raise EmptyRemoteSqlError
    conf_raw = payload.get("confidence", 0.96)
    conf = float(conf_raw) if isinstance(conf_raw, (int, float)) else 0.96
    return {
      "sql": extract_clean_sql(raw_sql),
      "confidence": conf,
      "backend": backend,
      "status": "success_remote_api",
    }


__all__ = ["invoke_gemma4_http_sql"]

"""
Chat Multi-Model Arena Orchestrator Module.

Handles parallel LLM Arena model dispatch, direct DuckDB SQL candidate execution,
model-identity response synthesis, treatment-group prompt enrichment, and
candidate deduplication/formatting.
"""

from __future__ import annotations

from collections.abc import Awaitable, Callable, Sequence
import logging
import re
import time

import httpx
from sqlalchemy.exc import SQLAlchemyError

from app.models.chat import MessageCandidate
from app.schemas.chat import SqlPreviewPayload
from app.services.chat.self_correction_engine import execute_readonly_duckdb_preview
from app.services.chat.sql_extractor import (
  DIRECT_SQL_MODEL_IDS,
  build_model_identity_sql_block,
  compute_chat_sql_hash,
  extract_and_validate_chat_sql,
  format_markdown_table,
  is_model_identity_query,
)
from app.services.llm.error_classifier import classify_llm_error, format_classified_error_markdown
from app.services.llm_client import (
  ArenaResponse,
  LLMArenaClient,
  SwarmCombatantDict,
  pad_arena_responses,
)
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from app.schemas.admin import AdminSettingsResponse
  from uuid import UUID

logger = logging.getLogger(__name__)

type PadArenaFn = Callable[..., Awaitable[list[ArenaResponse]]]
type DirectPreviewFn = Callable[[str, int], Awaitable[SqlPreviewPayload]]

_TREATMENT_GROUP_PROMPT_RE: re.Pattern[str] = re.compile(
  r"\b(?:treatment[_\s-]?group|aid\b|hybrid\s+closed[- ]loop|mdi\b|insulin\s+pump|cgm\b|hba1c|time[_\s-]?in[_\s-]?range|hypoglycemia|dka)\b",
  re.IGNORECASE,
)

_TREATMENT_GROUP_SYSTEM_HINT: str = (
  "-- Cohort Hint: `treatment_group` in `hospital_data` / `patients` / `visits` stores clinical T1D/inpatient "
  "regimen cohorts alongside `hba1c`, `time_in_range`, `severe_hypoglycemia_events`, and `dka_events`."
)


def resolve_combatant_identifier(combatant: SwarmCombatantDict) -> str:
  """
  Resolves the canonical model identifier from a swarm combatant dictionary,

  falling back to `model_name`, `name`, or `'unknown'`.

  Args:
      combatant (SwarmCombatantDict): Active swarm combatant dictionary.

  Returns:
      str: Resolved model identifier string.
  """
  raw_id = combatant.get("id") or combatant.get("model_name") or combatant.get("name") or "unknown"
  return str(raw_id).strip() or "unknown"


def enrich_messages_for_treatment_groups(messages_payload: Sequence[dict[str, str]]) -> list[dict[str, str]]:
  """
  Enriches the system prompt with explicit `treatment_group` glycemic outcome column guidance

  when the latest user turn references treatment groups, AID/MDI cohorts, HbA1c, TIR, or DKA.

  Args:
      messages_payload (Sequence[dict[str, str]]): OpenAI-formatted conversation messages.

  Returns:
      list[dict[str, str]]: Cloned message list with treatment-group schema hint appended when applicable.
  """
  cloned = [dict(m) for m in messages_payload]
  user_msgs = [m.get("content", "") for m in cloned if m.get("role") == "user"]
  latest_user_msg = user_msgs[-1] if user_msgs else ""
  if not _TREATMENT_GROUP_PROMPT_RE.search(latest_user_msg):
    return cloned

  for msg in cloned:
    if msg.get("role") == "system":
      existing = msg.get("content", "")
      if _TREATMENT_GROUP_SYSTEM_HINT not in existing:
        msg["content"] = f"{existing}{chr(10)}{_TREATMENT_GROUP_SYSTEM_HINT}"
      return cloned
  return [{"role": "system", "content": _TREATMENT_GROUP_SYSTEM_HINT}, *cloned]


def deduplicate_arena_responses(responses: Sequence[ArenaResponse]) -> list[ArenaResponse]:
  """
  Deduplicates arena candidate responses that share an identical `(provider_name, model_identifier, content, error)`

  tuple while preserving candidate ordering and distinct model attributions.

  Args:
      responses (Sequence[ArenaResponse]): Raw arena candidate responses.

  Returns:
      list[ArenaResponse]: Deduplicated candidate responses in original order.
  """
  seen: set[tuple[str, str, str, str | None]] = set()
  deduped: list[ArenaResponse] = []
  for res in responses:
    sig = (res.provider_name, res.model_identifier, res.content, res.error)
    if sig not in seen:
      seen.add(sig)
      deduped.append(res)
  return deduped


def build_candidate_entities(
  assistant_msg_id: UUID,
  responses: Sequence[ArenaResponse],
) -> list[MessageCandidate]:
  """
  Constructs `MessageCandidate` ORM entities from `ArenaResponse` items with unique model tags,

  classified error markdown formatting, extracted SQL snippets, and canonical SQL hashes.

  Args:
      assistant_msg_id (UUID): Parent assistant `Message` UUID.
      responses (Sequence[ArenaResponse]): Arena responses to convert into ORM entities.

  Returns:
      list[MessageCandidate]: Ready-to-persist `MessageCandidate` ORM instances.
  """
  used_names: set[str] = set()
  auto_select_single_sql = len(responses) == 1 and responses[0].model_identifier.strip().lower() in DIRECT_SQL_MODEL_IDS
  entities: list[MessageCandidate] = []

  for idx, res in enumerate(responses):
    content_to_save = res.content
    if not content_to_save and res.error:
      classified = classify_llm_error(res.provider_name, res.model_identifier, res.error)
      content_to_save = format_classified_error_markdown(classified)
    elif not content_to_save:
      content_to_save = "(Empty Response)"

    is_direct_sql = res.model_identifier.strip().lower() in DIRECT_SQL_MODEL_IDS
    sql_code = None if is_direct_sql else extract_and_validate_chat_sql(content_to_save)
    sql_hash = compute_chat_sql_hash(sql_code)

    tag = f"{res.provider_name} {idx + 1}" if res.provider_name in used_names else res.provider_name
    used_names.add(tag)

    entities.append(
      MessageCandidate(
        message_id=assistant_msg_id,
        model_name=tag,
        content=content_to_save,
        sql_snippet=sql_code,
        sql_hash=sql_hash,
        is_selected=auto_select_single_sql,
      )
    )
  return entities


class ChatArenaOrchestrator:
  """
  Orchestrates multi-model Arena dispatch, direct DuckDB SQL execution,

  model-identity response synthesis, and treatment-group prompt enrichment.
  """

  async def build_direct_sql_arena_response(
    self,
    messages_payload: list[dict[str, str]],
    preview_fn: DirectPreviewFn = execute_readonly_duckdb_preview,
  ) -> ArenaResponse:
    """
    Executes raw user SQL directly against read-only DuckDB when the `'SQL'` (`SQL [no model]`)

    processor is selected.

    Args:
        messages_payload (list[dict[str, str]]): Conversation messages ending with the user's SQL query.
        preview_fn (DirectPreviewFn): Async callable executing read-only DuckDB previews.

    Returns:
        ArenaResponse: Direct SQL candidate containing the execution summary and Markdown result table.
    """
    start = time.perf_counter()
    user_msgs = [m.get("content", "") for m in messages_payload if m.get("role") == "user"]
    raw_input = (user_msgs[-1] if user_msgs else "").strip()
    extracted = extract_and_validate_chat_sql(raw_input) or raw_input
    preview = await preview_fn(extracted, 50)
    duration_ms = int((time.perf_counter() - start) * 1000)
    nl = chr(10)
    if preview.error:
      return ArenaResponse(
        provider_name="SQL [no model]",
        model_identifier="SQL",
        content=f"**DuckDB Validation Error:** {preview.error}",
        latency_ms=duration_ms,
        error=None,
      )
    md_table = format_markdown_table(preview.columns, preview.data)
    return ArenaResponse(
      provider_name="SQL [no model]",
      model_identifier="SQL",
      content=(
        f"Executed directly on read-only DuckDB ({preview.row_count} rows returned in {preview.execution_time_ms}ms)."
        f"{nl}{nl}{md_table}"
      ),
      latency_ms=duration_ms,
      error=None,
    )

  def build_model_identity_arena_responses(
    self,
    llm_targets: list[str] | None,
    arena_client: LLMArenaClient,
  ) -> list[ArenaResponse]:
    """
    Constructs SQL-only `ArenaResponse` items answering a model-identity query for each target model.

    Args:
        llm_targets (list[str] | None): Explicitly requested LLM identifiers, if any.
        arena_client (LLMArenaClient): Arena client containing active swarm combatants.

    Returns:
        list[ArenaResponse]: SQL-only candidate responses identifying each active model.
    """
    resolved_ids = (
      [mid.strip() or "unknown" for mid in llm_targets]
      if llm_targets
      else [resolve_combatant_identifier(c) for c in arena_client.swarm]
    )
    if not resolved_ids:
      resolved_ids = ["unknown"]
    return [
      ArenaResponse(
        provider_name=mid,
        model_identifier=mid,
        content=build_model_identity_sql_block(mid, mid),
        latency_ms=1,
        error=None,
      )
      for mid in resolved_ids
    ]

  async def collect_arena_responses(
    self,
    messages_payload: list[dict[str, str]],
    target_models: list[str] | None,
    admin_settings: AdminSettingsResponse | None,
    arena_client: LLMArenaClient,
    pad_fn: PadArenaFn = pad_arena_responses,
    preview_fn: DirectPreviewFn = execute_readonly_duckdb_preview,
  ) -> list[ArenaResponse]:
    """
    Collects candidate responses from the LLM Arena (and/or direct DuckDB SQL processor)

    with treatment-group prompt enrichment and retry padding up to `target_count`.

    Args:
        messages_payload (list[dict[str, str]]): OpenAI-formatted conversation history.
        target_models (list[str] | None): Optional list of model IDs to query.
        admin_settings (AdminSettingsResponse | None): Active admin settings configuration.
        arena_client (LLMArenaClient): LLM Arena client instance.
        pad_fn (PadArenaFn): Arena padding helper callable.
        preview_fn (DirectPreviewFn): Direct SQL DuckDB preview callable.

    Returns:
        list[ArenaResponse]: Non-empty list of candidate responses.
    """
    try:
      direct_sql_requested = bool(target_models and any(t.strip().lower() in DIRECT_SQL_MODEL_IDS for t in target_models))
      llm_targets = (
        [t for t in target_models if t.strip().lower() not in DIRECT_SQL_MODEL_IDS] if target_models is not None else None
      )

      responses: list[ArenaResponse] = []
      if direct_sql_requested:
        responses.append(await self.build_direct_sql_arena_response(messages_payload, preview_fn=preview_fn))
        if not llm_targets:
          return responses

      user_msgs = [m.get("content", "") for m in messages_payload if m.get("role") == "user"]
      latest_user_msg = (user_msgs[-1] if user_msgs else "").strip()
      if is_model_identity_query(latest_user_msg):
        responses.extend(self.build_model_identity_arena_responses(llm_targets, arena_client))
        return responses

      enriched_messages = enrich_messages_for_treatment_groups(messages_payload)
      default_target_count = 3
      target_count = (
        len(target_models) if (target_models and len(target_models) < default_target_count) else default_target_count
      )
      padded = await pad_fn(
        arena_client=arena_client,
        messages=enriched_messages,
        target_count=target_count,
        temperature=0.7,
        max_tokens=1000,
        target_model_ids=llm_targets,
        admin_settings=admin_settings,
        initial_responses=responses,
      )
      if not padded:
        return [ArenaResponse("System", "error", "I apologize, no models responded.", 0, "All providers failed")]

    except (httpx.HTTPError, SQLAlchemyError, RuntimeError, ValueError, TypeError, OSError) as exc:
      logger.exception("LLM Generation Failed")
      return [ArenaResponse("System", "error", "I apologize, but I am unable to process your request.", 0, str(exc))]
    else:
      return padded


__all__ = [
  "ChatArenaOrchestrator",
  "DirectPreviewFn",
  "PadArenaFn",
  "build_candidate_entities",
  "deduplicate_arena_responses",
  "enrich_messages_for_treatment_groups",
  "resolve_combatant_identifier",
]

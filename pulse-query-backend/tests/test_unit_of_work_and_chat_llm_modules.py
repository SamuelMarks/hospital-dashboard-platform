"""
Unit & Integration Tests for `UnitOfWork`, `app.services.chat`, and `app.services.llm` Adapters.

Verifies atomic commit/rollback boundaries, nested re-entrant `UnitOfWork` flush/rollback
semantics, treatment-group prompt enrichment, arena candidate deduplication, and
provider-specific LLM adapter instantiation (`OpenAiAdapter`, `AnthropicAdapter`,
`OllamaAdapter`, `AnyLlmAdapter`).
"""

from __future__ import annotations

import uuid

import pytest
from sqlalchemy import select

from app.database.unit_of_work import TransactionalSessionProtocol, UnitOfWork, transactional_session
from app.models.alert_rule import AlertRule
from app.models.feedback import ExperimentLog
from app.schemas.admin import AdminSettingsResponse
from app.services.chat.arena_orchestrator import (
  deduplicate_arena_responses,
  enrich_messages_for_treatment_groups,
)
from app.services.llm.anthropic_adapter import AnthropicAdapter
from app.services.llm.any_llm_adapter import (
  AnyLlmAdapter,
  ArenaResponse,
  CompletionChunkProtocol,
  LLMProviderClientProtocol,
)
from app.services.llm.arena_dispatcher import ArenaDispatcher
from app.services.llm.openai_adapter import OpenAiAdapter
from scripts.run_benchmark import InMemoryExperimentSession
from typing import TYPE_CHECKING

if TYPE_CHECKING:
  from sqlalchemy.ext.asyncio import AsyncSession


class RecordingTransactionalSession(TransactionalSessionProtocol):
  """
  Deterministic strongly typed `TransactionalSessionProtocol` double recording

  `flush`, `commit`, and `rollback` lifecycle events.
  """

  def __init__(self) -> None:
    """Initializes empty event log for transaction lifecycle assertions."""
    self.events: list[str] = []

  async def flush(self) -> None:
    """Records a `flush` operation."""
    self.events.append("flush")

  async def commit(self) -> None:
    """Records a `commit` operation."""
    self.events.append("commit")

  async def rollback(self) -> None:
    """Records a `rollback` operation."""
    self.events.append("rollback")


class FakeSdkClient(LLMProviderClientProtocol):
  """Deterministic `LLMProviderClientProtocol` test double recording initialization metadata."""

  def __init__(self, provider: str, api_key: str | None, api_base: str | None, timeout: int) -> None:
    """
    Stores constructor arguments passed by provider adapters.

    Args:
        provider (str): SDK provider identifier.
        api_key (str | None): Resolved API key.
        api_base (str | None): Normalized API base URL.
        timeout (int): Timeout in seconds.
    """
    self.provider = provider
    self.api_key = api_key
    self.api_base = api_base
    self.timeout = timeout

  def completion(
    self,
    *,
    model: str,
    messages: list[dict[str, str]],
    temperature: float = 0.0,
    max_tokens: int = 512,
    stop: list[str] | None = None,
    stream: bool = False,
    api_key: str | None = None,
  ) -> list[CompletionChunkProtocol]:
    """
    Protocol method returning an empty chunk list.

    Args:
        model (str): Target model name.
        messages (list[dict[str, str]]): Prompt messages.
        temperature (float): Sampling temperature.
        max_tokens (int): Maximum tokens.
        stop (list[str] | None): Optional stop sequences.
        stream (bool): Streaming flag.
        api_key (str | None): Optional key override.

    Returns:
        list[CompletionChunkProtocol]: Empty list of chunks.
    """
    _ = model, messages, temperature, max_tokens, stop, stream, api_key
    return []


@pytest.mark.asyncio
async def test_unit_of_work_reentrancy_commit_and_rollback_paths() -> None:
  """
  Verifies `UnitOfWork` and `transactional_session` depth tracking, nested `flush()`,

  outer `commit()`, exception `rollback()`, and `mark_rollback_only()` semantics.

  Raises:
      RuntimeError: Simulated `RuntimeError` raised intentionally to verify error handling.
  """
  rec = RecordingTransactionalSession()
  outside_uow = UnitOfWork(rec)
  assert outside_uow.depth == 0
  outside_uow.mark_rollback_only()
  assert rec.events == []

  async with transactional_session(rec) as outer_uow:
    assert outer_uow.depth == 1
    await outer_uow.flush()
    async with UnitOfWork(rec) as inner_uow:
      assert inner_uow.depth == 2
    assert outer_uow.depth == 1

  assert rec.events == ["flush", "flush", "commit"]

  rec_rb = RecordingTransactionalSession()
  async with UnitOfWork(rec_rb) as outer_rb:
    async with UnitOfWork(rec_rb) as inner_rb:
      inner_rb.mark_rollback_only()
    assert outer_rb.depth == 1
  assert rec_rb.events == ["rollback"]

  rec_exc = RecordingTransactionalSession()
  with pytest.raises(RuntimeError, match="boom"):
    async with UnitOfWork(rec_exc), UnitOfWork(rec_exc):
      raise RuntimeError("boom")
  assert rec_exc.events == ["rollback"]


@pytest.mark.asyncio
async def test_unit_of_work_rolls_back_multi_step_sqlalchemy_mutations_atomically(
  db_session: AsyncSession,
) -> None:
  """
  Verifies that when a second step inside a real `AsyncSession` `UnitOfWork` fails,

  staged mutations from the first step are rolled back atomically.

  Args:
      db_session (AsyncSession): Isolated SQLite async database session fixture.
  """
  rule_id = uuid.uuid4()

  async def _failing_multi_step() -> None:
    """
    Stages an `AlertRule` row, flushes inside `UnitOfWork`, and raises `ValueError`.

    Raises:
        ValueError: Always raised to trigger `UnitOfWork` rollback.
    """
    async with UnitOfWork(db_session) as uow:
      db_session.add(
        AlertRule(
          id=rule_id,
          unit_category="PICU_ATOMIC_TEST",
          threshold_percentage=90.0,
          severity="CRITICAL",
          is_active=True,
        )
      )
      await uow.flush()
      raise ValueError("abort second step")

  with pytest.raises(ValueError, match="abort second step"):
    await _failing_multi_step()

  persisted = (await db_session.execute(select(AlertRule).where(AlertRule.id == rule_id))).scalars().first()
  assert persisted is None


@pytest.mark.asyncio
async def test_in_memory_experiment_session_rollback_clears_store() -> None:
  """Verifies `InMemoryExperimentSession.rollback()` discards uncommitted entities."""
  mem_session = InMemoryExperimentSession()
  mem_session.add(ExperimentLog(user_id=uuid.uuid4(), prompt_text="SELECT 1", prompt_strategy="zero-shot"))
  assert len(mem_session.store) == 1
  await mem_session.rollback()
  assert mem_session.store == []


def test_treatment_group_enrichment_and_arena_deduplication() -> None:
  """
  Verifies `enrich_messages_for_treatment_groups` across system-present, idempotent,

  assistant-prefixed, and system-absent message lists, plus `deduplicate_arena_responses`.
  """
  untouched = enrich_messages_for_treatment_groups(
    [{"role": "system", "content": "Base schema"}, {"role": "user", "content": "Count ICU beds"}]
  )
  assert untouched[0]["content"] == "Base schema"

  with_leading_user = enrich_messages_for_treatment_groups(
    [
      {"role": "assistant", "content": "Prior"},
      {"role": "system", "content": "Base schema"},
      {"role": "user", "content": "Compare HbA1c by treatment_group for AID vs MDI"},
    ]
  )
  assert "Cohort Hint: `treatment_group`" in with_leading_user[1]["content"]

  idempotent = enrich_messages_for_treatment_groups(with_leading_user)
  assert idempotent[1]["content"] == with_leading_user[1]["content"]

  prepended = enrich_messages_for_treatment_groups([{"role": "user", "content": "Show time_in_range and DKA rates"}])
  assert prepended[0]["role"] == "system"
  assert "Cohort Hint: `treatment_group`" in prepended[0]["content"]

  r1 = ArenaResponse("Gemma", "ollama:gemma:2b", "SELECT 1;", 12, None)
  r1_dup = ArenaResponse("Gemma", "ollama:gemma:2b", "SELECT 1;", 18, None)
  r2 = ArenaResponse("Phi", "ollama:phi4-mini", "SELECT 1;", 15, None)
  assert deduplicate_arena_responses([r1, r1_dup, r2]) == [r1, r2]


def test_provider_adapters_and_dynamic_anthropic_combatant() -> None:
  """
  Verifies `OpenAiAdapter`, `AnthropicAdapter`, `AnyLlmAdapter`, and dynamic Anthropic

  combatant construction in `ArenaDispatcher.build_dynamic_combatant`.
  """

  def _factory(
    provider: str,
    *,
    api_key: str | None = None,
    api_base: str | None = None,
    timeout: int = 60,
  ) -> FakeSdkClient:
    """
    Constructs a `FakeSdkClient` recording adapter arguments.

    Args:
        provider (str): SDK provider name.
        api_key (str | None): Resolved API key.
        api_base (str | None): Normalized API base URL.
        timeout (int): Timeout in seconds.

    Returns:
        FakeSdkClient: Recorded fake SDK client.
    """
    return FakeSdkClient(provider=provider, api_key=api_key, api_base=api_base, timeout=timeout)

  oai_client = OpenAiAdapter.create_client(
    keys={"openai": "sk-oai"},
    api_base="https://api.openai.example/v1/",
    timeout=45,
    create_fn=_factory,
  )
  assert isinstance(oai_client, FakeSdkClient)
  assert oai_client.provider == "openai"
  assert oai_client.api_key == "sk-oai"
  assert oai_client.api_base == "https://api.openai.example/v1"

  ant_client = AnthropicAdapter.create_client(
    keys={"ANTHROPIC_API_KEY": "sk-ant"},
    api_base="https://api.anthropic.example/",
    timeout=50,
    create_fn=_factory,
  )
  assert isinstance(ant_client, FakeSdkClient)
  assert ant_client.provider == "anthropic"
  assert ant_client.api_key == "sk-ant"
  assert ant_client.api_base == "https://api.anthropic.example"

  generic_client = AnyLlmAdapter.create_client(
    provider="mistral",
    api_key="sk-mis",
    api_base=None,
    timeout=30,
    create_fn=_factory,
  )
  assert isinstance(generic_client, FakeSdkClient)
  assert generic_client.provider == "mistral"

  admin_cfg = AdminSettingsResponse(
    api_keys={"anthropic": "sk-ant-dyn"},
    visible_models=[],
    configured_models=[],
  )
  dyn_ant = ArenaDispatcher.build_dynamic_combatant(
    model_spec="anthropic:claude-3-5-sonnet-latest",
    timeout=30,
    admin_settings=admin_cfg,
    create_fn=_factory,
  )
  assert dyn_ant is not None
  assert dyn_ant["provider"] == "anthropic"
  assert isinstance(dyn_ant["client"], FakeSdkClient)
  assert dyn_ant["client"].api_key == "sk-ant-dyn"
  assert dyn_ant["client"].completion(model="claude", messages=[]) == []

  dyn_oai = ArenaDispatcher.build_dynamic_combatant(
    model_spec="openai:gpt-4o-mini",
    timeout=30,
    admin_settings=AdminSettingsResponse(api_keys={"openai": "sk-oai-dyn"}, visible_models=[], configured_models=[]),
    create_fn=_factory,
  )
  assert dyn_oai is not None
  assert dyn_oai["provider"] == "openai"
  assert isinstance(dyn_oai["client"], FakeSdkClient)
  assert dyn_oai["client"].api_key == "sk-oai-dyn"

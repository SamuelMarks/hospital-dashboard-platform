"""
Conversational Analytics Single-Responsibility Sub-Services Package.

Exports:
- `ConversationRepository`: PostgreSQL CRUD & ownership checks without mid-flow commits.
- `sql_extractor`: Markdown SQL fence parsing, `sqlglot` AST validation, and SQL hashing.
- `ChatSelfCorrectionEngine`: DuckDB `SqlPreviewPayload` binder-error retry loop.
- `ChatArenaOrchestrator`: Parallel LLM dispatch, deduplication, and treatment-group enrichment.
- `MessageLifecycleCoordinator`: Synchronous and PostgreSQL-persisted async message lifecycles.
- `ChatCandidateVotingService`: Candidate voting and conversation metadata mutations.
- `ChatStreamingSseController`: Server-Sent Events (`start`, `token`, `done`, `error`) streaming.
"""

from app.services.chat.arena_orchestrator import (
  ChatArenaOrchestrator,
  build_candidate_entities,
  deduplicate_arena_responses,
  enrich_messages_for_treatment_groups,
  resolve_combatant_identifier,
)
from app.services.chat.candidate_voting_service import ChatCandidateVotingService
from app.services.chat.conversation_repository import ConversationRepository
from app.services.chat.message_lifecycle_coordinator import MessageLifecycleCoordinator
from app.services.chat.self_correction_engine import (
  ChatSelfCorrectionEngine,
  execute_readonly_duckdb_preview,
)
from app.services.chat.sql_extractor import (
  DIRECT_SQL_MODEL_IDS,
  LOCAL_OLLAMA_MODEL_PREFIXES,
  build_chat_system_prompt,
  build_model_identity_sql_block,
  compute_chat_sql_hash,
  extract_and_validate_chat_sql,
  format_markdown_table,
  is_local_ollama_identifier,
  is_model_identity_query,
)
from app.services.chat.streaming_sse_controller import ChatStreamingSseController

__all__ = [
  "DIRECT_SQL_MODEL_IDS",
  "LOCAL_OLLAMA_MODEL_PREFIXES",
  "ChatArenaOrchestrator",
  "ChatCandidateVotingService",
  "ChatSelfCorrectionEngine",
  "ChatStreamingSseController",
  "ConversationRepository",
  "MessageLifecycleCoordinator",
  "build_candidate_entities",
  "build_chat_system_prompt",
  "build_model_identity_sql_block",
  "compute_chat_sql_hash",
  "deduplicate_arena_responses",
  "enrich_messages_for_treatment_groups",
  "execute_readonly_duckdb_preview",
  "extract_and_validate_chat_sql",
  "format_markdown_table",
  "is_local_ollama_identifier",
  "is_model_identity_query",
  "resolve_combatant_identifier",
]

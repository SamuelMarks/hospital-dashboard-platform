/**
 * @fileoverview Direct unit tests for `ChatModelHealthService` and `chat-message-ops.utils`.
 */

import { describe, expect, it } from 'vitest';

import {
  applyOptimisticCandidateVote,
  buildStreamFinalMessage,
  buildTempUserMessage,
  isPendingMessageResolved,
  replaceMessageIfPresent,
} from './chat-message-ops.utils';
import {
  applyHealthSummaryToModels,
  DEFAULT_CHAT_SQL_MODEL,
  normalizeDiscoveredModels,
} from './chat-model-health.service';

describe('ChatModelHealthService & chat-message-ops.utils', () => {
  it('normalizes discovered models and applies live health summaries', () => {
    const normalized = normalizeDiscoveredModels(
      [{ id: 'gemini:2.5-pro', name: 'Gemini', provider: 'google', is_local: false }],
      ['gemini:2.5-pro', 'stale-id'],
    );
    expect(normalized.availableModels[0]).toEqual(DEFAULT_CHAT_SQL_MODEL);
    expect(normalized.selectedModelIds).toEqual(['gemini:2.5-pro']);

    const enriched = applyHealthSummaryToModels(
      {
        duckdb_readonly_ready: true,
        providers: [
          {
            model_id: 'gemini/2.5-pro',
            display_name: 'Gemini 2.5 Pro',
            provider: 'google',
            status: 'offline',
            latency_ms: 42,
            message: 'Timeout',
          },
        ],
      },
      normalized.availableModels,
      normalized.selectedModelIds,
    );
    expect(enriched.selectedModelIds).toEqual([]);
  });

  it('evaluates pending status and applies optimistic candidate votes', () => {
    const now = new Date('2026-11-20T00:00:00Z');
    const temp = buildTempUserMessage('c1', 'Show ICU beds', now);
    expect(temp.conversation_id).toBe('c1');
    expect(isPendingMessageResolved({ ...temp, status: 'complete' })).toBe(true);

    const doneMsg = buildStreamFinalMessage(
      'c1',
      { event: 'done', message_id: 'm2', content: 'Done' },
      null,
      now,
    );
    expect(doneMsg.id).toBe('m2');

    const voted = applyOptimisticCandidateVote(
      [
        {
          ...doneMsg,
          candidates: [
            {
              id: 'cand-1',
              model_name: 'Gemini',
              content: 'SQL result',
              sql_hash: 'h1',
              is_selected: false,
            },
          ],
        },
      ],
      'm2',
      'cand-1',
    );
    expect(voted?.[0]?.candidates?.[0]?.is_selected).toBe(true);
    expect(replaceMessageIfPresent(voted ?? [], 'm2', doneMsg)?.[0]).toEqual(doneMsg);
  });
});

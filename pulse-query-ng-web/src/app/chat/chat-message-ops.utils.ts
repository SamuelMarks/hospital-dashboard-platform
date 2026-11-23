/**
 * @fileoverview Pure message, polling, streaming, and optimistic Arena candidate-voting
 * utilities for `ChatStore`.
 */

import { MessageResponse } from '../api-client';
import { ChatStreamEvent } from './chat-sse-client.service';

/** Terminal `'done'` event shape emitted at the end of a chat SSE stream. */
export type ChatStreamDoneEvent = Extract<ChatStreamEvent, { event: 'done' }>;

/**
 * Determines whether a polled assistant `MessageResponse` has transitioned out of `'pending'`.
 *
 * @param polled - Latest `MessageResponse` returned by the polling endpoint.
 * @returns `true` once the message is `'complete'`, `'failed'`, or carries resolved output.
 */
export function isPendingMessageResolved(polled: MessageResponse): boolean {
  return (
    polled.status === 'complete' ||
    polled.status === 'failed' ||
    (polled.status !== 'pending' && (Boolean(polled.content) || Boolean(polled.candidates?.length)))
  );
}

/**
 * Constructs an optimistic temporary user `MessageResponse` prior to server acknowledgement.
 *
 * @param conversationId - Active conversation ID, or `null` when creating a new thread.
 * @param content - User prompt text.
 * @param now - Current `Date` timestamp.
 * @returns Optimistic user `MessageResponse`.
 */
export function buildTempUserMessage(
  conversationId: string | null,
  content: string,
  now: Date,
): MessageResponse {
  return {
    id: `temp-${now.getTime()}`,
    conversation_id: conversationId || 'temp',
    role: 'user',
    content,
    created_at: now.toISOString(),
    candidates: [],
  };
}

/**
 * Constructs the final assistant `MessageResponse` emitted at the conclusion of an SSE stream.
 *
 * @param conversationId - Target conversation UUID.
 * @param data - Terminal SSE completion payload.
 * @param accumulatedContent - Accumulated streamed token buffer, or `null`.
 * @param now - Current `Date` timestamp.
 * @returns Completed assistant `MessageResponse`.
 */
export function buildStreamFinalMessage(
  conversationId: string,
  data: ChatStreamDoneEvent,
  accumulatedContent: string | null,
  now: Date,
): MessageResponse {
  return {
    id: data.message_id || `msg-${now.getTime()}`,
    conversation_id: conversationId,
    role: 'assistant',
    content: data.content || accumulatedContent || '',
    sql_snippet: data.sql_snippet || null,
    sql_preview: data.sql_preview ?? null,
    created_at: now.toISOString(),
    candidates: [],
  };
}

/**
 * Applies an optimistic Arena candidate vote to `messages`, matching co-winning `sql_hash` peers
 * when present, or returns `null` if `messageId` or `candidateId` is not found.
 *
 * @param messages - Current chronological message array.
 * @param messageId - Target assistant message UUID.
 * @param candidateId - Chosen candidate UUID.
 * @returns Updated `MessageResponse[]` with optimistic selection, or `null` if invalid.
 */
export function applyOptimisticCandidateVote(
  messages: readonly MessageResponse[],
  messageId: string,
  candidateId: string,
): MessageResponse[] | null {
  const idx = messages.findIndex((m) => m.id === messageId);
  const targetMsg = messages[idx];
  if (!targetMsg) return null;

  const candidates = targetMsg.candidates ?? [];
  const cand = candidates.find((c) => c.id === candidateId);
  if (!cand) return null;

  const selectedHash = cand.sql_hash;
  const updatedMsg: MessageResponse = {
    ...targetMsg,
    content: cand.content || '',
    sql_snippet: cand.sql_snippet || null,
    sql_preview: cand.sql_preview ?? targetMsg.sql_preview ?? null,
    candidates: candidates.map((c) => ({
      ...c,
      is_selected: selectedHash ? c.sql_hash === selectedHash : c.id === candidateId,
    })),
  };

  const nextMessages = [...messages];
  nextMessages[idx] = updatedMsg;
  return nextMessages;
}

/**
 * Replaces a message matching `messageId` in `messages` if still present, returning `null`
 * when `messageId` is no longer in the list.
 *
 * @param messages - Current chronological message array.
 * @param messageId - Target message UUID to replace.
 * @param serverMsg - Authoritative `MessageResponse` from the backend.
 * @returns Updated `MessageResponse[]`, or `null` if `messageId` was not found.
 */
export function replaceMessageIfPresent(
  messages: readonly MessageResponse[],
  messageId: string,
  serverMsg: MessageResponse,
): MessageResponse[] | null {
  const targetIdx = messages.findIndex((m) => m.id === messageId);
  if (targetIdx === -1) return null;
  const nextMessages = [...messages];
  nextMessages[targetIdx] = serverMsg;
  return nextMessages;
}

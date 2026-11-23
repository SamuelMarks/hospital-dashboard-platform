/**
 * @fileoverview Collaborator service (`ChatModelHealthService`) managing Arena LLM model
 * discovery, `SQL [no model]` fallback normalization, and live `/api/v1/ai/health` diagnostics
 * on behalf of `ChatStore`.
 */

import { DestroyRef, inject, Service } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize, retry } from 'rxjs/operators';

import {
  AiService,
  LlmHealthSummaryResponse,
  LlmProviderHealthResponse,
  ModelInfo,
} from '../api-client';
import { LoggerService } from '../core/logging/logger.service';

/** Default direct SQL processor option (`SQL [no model]`) executing on read-only pooled DuckDB. */
export const DEFAULT_CHAT_SQL_MODEL: ModelInfo = {
  id: 'SQL',
  name: 'SQL [no model]',
  provider: 'sql',
  is_local: true,
  processor_type: 'SQL',
  status: 'connected',
};

/**
 * State adapter bridging `ChatStore` model and health fields into `ChatModelHealthService`.
 */
export interface ChatModelHealthHost {
  /** Returns the current list of available Arena models. */
  readonly getAvailableModels: () => ModelInfo[];
  /** Returns the currently selected Arena model identifiers. */
  readonly getSelectedModelIds: () => string[];
  /** Patches model- and health-related slices of `ChatState`. */
  readonly patch: (slice: {
    availableModels?: ModelInfo[];
    selectedModelIds?: string[];
    llmHealthSummary?: LlmHealthSummaryResponse | null;
    isCheckingHealth?: boolean;
  }) => void;
}

/**
 * Normalizes a raw `ModelInfo[]` response by filtering disconnected models, ensuring
 * `DEFAULT_CHAT_SQL_MODEL` is always present, and pruning stale `selectedModelIds`.
 *
 * @param models - Raw model list returned by `/api/v1/ai/models`.
 * @param currentSelectedIds - Currently selected model IDs in store state.
 * @returns Normalized `availableModels` and pruned `selectedModelIds`.
 */
export function normalizeDiscoveredModels(
  models: ModelInfo[],
  currentSelectedIds: readonly string[],
): { availableModels: ModelInfo[]; selectedModelIds: string[] } {
  const list = Array.isArray(models) ? models : [];
  const connectedList = list.filter((m) => !m.status || m.status === 'connected');
  const hasSql = connectedList.some((m) => m.id === 'SQL' || m.processor_type === 'SQL');
  const availableModels = hasSql ? connectedList : [DEFAULT_CHAT_SQL_MODEL, ...connectedList];
  const validIds = new Set(availableModels.map((m) => m.id));
  const selectedModelIds = currentSelectedIds.filter((id) => validIds.has(id));
  return { availableModels, selectedModelIds };
}

/**
 * Enriches `availableModels` with provider status, latency, error message, and remediation
 * details from an `LlmHealthSummaryResponse`, pruning unhealthy selections.
 *
 * @param summary - Live health diagnostic summary from `/api/v1/ai/health`.
 * @param currentModels - Current list of available models.
 * @param currentSelectedIds - Currently selected model IDs.
 * @returns Enriched `availableModels` and healthy `selectedModelIds`.
 */
export function applyHealthSummaryToModels(
  summary: LlmHealthSummaryResponse,
  currentModels: readonly ModelInfo[],
  currentSelectedIds: readonly string[],
): { availableModels: ModelInfo[]; selectedModelIds: string[] } {
  const providerMap = new Map<string, LlmProviderHealthResponse>();
  for (const p of summary.providers || []) {
    providerMap.set(p.model_id, p);
    providerMap.set(p.model_id.replace(':', '/'), p);
  }
  const availableModels: ModelInfo[] = currentModels.map((m) => {
    const match = providerMap.get(m.id) || providerMap.get(m.id.replace(':', '/'));
    if (!match) return m;
    return {
      ...m,
      status: match.status ?? 'connected',
      latency_ms: match.latency_ms ?? null,
      error_message: match.message ?? null,
      remediation: match.remediation ?? null,
    };
  });
  const unhealthyIds = new Set(
    availableModels.filter((m) => m.status && m.status !== 'connected').map((m) => m.id),
  );
  const selectedModelIds = currentSelectedIds.filter((id) => !unhealthyIds.has(id));
  return { availableModels, selectedModelIds };
}

/**
 * Service encapsulating LLM Arena model discovery, selection toggling, and live health probing.
 */
@Service()
export class ChatModelHealthService {
  /** Generated OpenAPI client for AI model discovery and health endpoints. */
  private readonly aiApi = inject(AiService);
  /** Centralized diagnostic logger service. */
  private readonly logger = inject(LoggerService);

  /**
   * Fetches available Arena LLM models from `/api/v1/ai/models` and triggers a passive health check.
   *
   * @param host - Parent `ChatStore` state adapter.
   * @param destroyRef - Parent `DestroyRef` for subscription cleanup.
   */
  loadAvailableModels(host: ChatModelHealthHost, destroyRef: DestroyRef): void {
    this.aiApi
      .listAvailableModelsApiV1AiModelsGet(false, true, true)
      .pipe(retry(2), takeUntilDestroyed(destroyRef))
      .subscribe({
        next: (models: ModelInfo[]) => {
          const normalized = normalizeDiscoveredModels(models, host.getSelectedModelIds());
          host.patch(normalized);
          this.verifyModelConnections(false, host, destroyRef);
        },
        error: (err: unknown) => this.logger.error('Failed to load models', err),
      });
  }

  /**
   * Probes live connection validity across all configured LLM models and read-only DuckDB.
   *
   * @param runSmokeTest - Whether to execute a 1-token smoke completion against each model.
   * @param host - Parent `ChatStore` state adapter.
   * @param destroyRef - Parent `DestroyRef` for subscription cleanup.
   */
  verifyModelConnections(
    runSmokeTest: boolean,
    host: ChatModelHealthHost,
    destroyRef: DestroyRef,
  ): void {
    if (!this.aiApi.getLlmHealthApiV1AiHealthGet) return;
    host.patch({ isCheckingHealth: true });
    this.aiApi
      .getLlmHealthApiV1AiHealthGet(runSmokeTest)
      .pipe(
        finalize(() => host.patch({ isCheckingHealth: false })),
        takeUntilDestroyed(destroyRef),
      )
      .subscribe({
        next: (summary: LlmHealthSummaryResponse) => {
          const enriched = applyHealthSummaryToModels(
            summary,
            host.getAvailableModels(),
            host.getSelectedModelIds(),
          );
          host.patch({
            llmHealthSummary: summary,
            ...enriched,
          });
        },
        error: (err: unknown) => this.logger.error('Failed to verify model connections', err),
      });
  }

  /**
   * Toggles a model ID in the selected models list for Arena multi-model generation.
   *
   * @param modelId - Model identifier to toggle.
   * @param currentSelectedIds - Current array of selected model IDs.
   * @returns Updated array of selected model IDs.
   */
  toggleModelId(modelId: string, currentSelectedIds: readonly string[]): string[] {
    if (currentSelectedIds.includes(modelId)) {
      return currentSelectedIds.filter((id) => id !== modelId);
    }
    return [...currentSelectedIds, modelId];
  }
}

/**
 * @fileoverview Domain sub-store (`OptimizationSessionStore`) managing stateless JAX/MPAX solves,
 * one-click Quick Action executions, and multi-turn conversational optimization sessions.
 */

import { computed, DestroyRef, inject, Service, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs/operators';

import {
  OptimizationIterationResponse,
  OptimizationService,
  OptimizationSessionResponse,
  OptimizationSolutionPayload,
  QuickActionExecutionResponse,
} from '../api-client';
import { extractApiErrorMessage } from '../core/error.utils';
import {
  InstitutionId,
  OptimizationModelId,
  OptimizationUseCase,
  QuickActionType,
} from './optimization.types';

/** Execution context supplied by `OptimizationStore` when running solver or session operations. */
export interface OptimizationSessionExecutionContext {
  /** Active clinical optimization use case. */
  useCase: OptimizationUseCase;
  /** Active partner hospital institution identifier. */
  institutionId: InstitutionId;
  /** Active LLM or LiteRT on-device model identifier. */
  modelId: OptimizationModelId;
  /** Updates the workspace-level loading indicator. */
  setLoading: (loading: boolean) => void;
  /** Clears or sets the workspace-level error banner message. */
  setError: (message: string | null) => void;
}

/**
 * Signal-based domain sub-store managing conversational sessions, Quick Actions, and MPAX solutions.
 */
@Service()
export class OptimizationSessionStore {
  /** Generated OpenAPI optimization service client. */
  private readonly api = inject(OptimizationService);
  /** DestroyRef used to clean up in-flight subscriptions on store teardown. */
  private readonly destroyRef = inject(DestroyRef);

  /** Active conversational optimization session, if created. */
  readonly activeSession = signal<OptimizationSessionResponse | null>(null);
  /** Latest solved JAX/MPAX optimization payload. */
  readonly latestSolution = signal<OptimizationSolutionPayload | null>(null);
  /** Latest Quick Action tabular report response. */
  readonly quickActionResult = signal<QuickActionExecutionResponse | null>(null);

  /** Computed chronological list of conversational iterations in the active session. */
  readonly iterations = computed<OptimizationIterationResponse[]>(
    () => this.activeSession()?.iterations ?? [],
  );

  /** Computed latest assistant clinical explanation markdown. */
  readonly latestExplanation = computed<string | null>(() => {
    const last = this.iterations().at(-1);
    return last ? last.assistant_explanation : null;
  });

  /** Computed follow-up prompt suggestions from the most recent iteration. */
  readonly followUpSuggestions = computed<string[]>(() => {
    const last = this.iterations().at(-1);
    return last ? (last.follow_up_suggestions ?? []) : [];
  });

  /** Computed clarifying questions surfaced when the clinician's request is underspecified. */
  readonly clarifyingQuestions = computed<string[]>(
    () => this.latestSolution()?.clarifying_questions ?? [],
  );

  /**
   * Clears both the active conversational session and any cached Quick Action report.
   */
  clearSessionAndQuickAction(): void {
    this.activeSession.set(null);
    this.quickActionResult.set(null);
  }

  /**
   * Executes a stateless JAX/MPAX optimization solve for the active use case and institution.
   *
   * @param ctx - Workspace execution context containing active identifiers and status callbacks.
   * @param prompt - Optional natural-language prompt to apply.
   */
  runStatelessSolve(ctx: OptimizationSessionExecutionContext, prompt?: string): void {
    ctx.setLoading(true);
    ctx.setError(null);

    this.api
      .solveOptimizationStatelessApiV1OptimizationSolvePost({
        use_case: ctx.useCase,
        institution_id: ctx.institutionId,
        model_id: ctx.modelId,
        prompt: prompt ?? null,
      })
      .pipe(
        finalize(() => ctx.setLoading(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (sol: OptimizationSolutionPayload) => {
          this.latestSolution.set(sol);
        },
        error: (err: unknown) => {
          ctx.setError(
            extractApiErrorMessage(
              err,
              $localize`:@@msg_optimization_solver_failed_ecfeb8:Optimization solver failed.`,
            ),
          );
        },
      });
  }

  /**
   * Executes a one-click Quick Action button (`patient_days_by_unit`, `patient_days_by_service`,
   * `combined_analysis`, `summary_statistics`, `optimize_service_units`, `smooth_surgical_schedule`,
   * or `optimize_nurse_staffing`).
   *
   * @param actionId - Quick Action identifier to execute.
   * @param ctx - Workspace execution context containing active identifiers and status callbacks.
   */
  executeQuickAction(actionId: QuickActionType, ctx: OptimizationSessionExecutionContext): void {
    ctx.setLoading(true);
    ctx.setError(null);

    this.api
      .executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost(actionId, {
        institution_id: ctx.institutionId,
        use_case: ctx.useCase,
      })
      .pipe(
        finalize(() => ctx.setLoading(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (res: QuickActionExecutionResponse) => {
          this.quickActionResult.set(res);
          if (res.optimization_solution) {
            this.latestSolution.set(res.optimization_solution);
          }
        },
        error: (err: unknown) => {
          ctx.setError(
            extractApiErrorMessage(
              err,
              $localize`:@@msg_quick_action_execution_failed_ac3406:Quick Action execution failed.`,
            ),
          );
        },
      });
  }

  /**
   * Submits a conversational natural-language optimization prompt, creating a new session if none
   * exists yet or appending an iteration turn to the active session.
   *
   * @param prompt - Natural language instruction from the hospital decision maker.
   * @param ctx - Workspace execution context containing active identifiers and status callbacks.
   */
  submitPrompt(prompt: string, ctx: OptimizationSessionExecutionContext): void {
    const cleaned = prompt.trim();
    if (!cleaned) return;

    ctx.setLoading(true);
    ctx.setError(null);
    const currentSession = this.activeSession();

    if (!currentSession) {
      this.api
        .createOptimizationSessionApiV1OptimizationSessionsPost({
          use_case: ctx.useCase,
          institution_id: ctx.institutionId,
          initial_prompt: cleaned,
          model_id: ctx.modelId,
        })
        .pipe(
          finalize(() => ctx.setLoading(false)),
          takeUntilDestroyed(this.destroyRef),
        )
        .subscribe({
          next: (session: OptimizationSessionResponse) => {
            this.activeSession.set(session);
            if (session.latest_solution) {
              this.latestSolution.set(session.latest_solution);
            }
          },
          error: (err: unknown) => {
            ctx.setError(
              extractApiErrorMessage(
                err,
                $localize`:@@msg_failed_to_start_optimization_session_88b8ef:Failed to start optimization session.`,
              ),
            );
          },
        });
      return;
    }

    this.api
      .iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost(currentSession.id, {
        prompt: cleaned,
        model_id: ctx.modelId,
      })
      .pipe(
        finalize(() => ctx.setLoading(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (turn: OptimizationIterationResponse) => {
          this.latestSolution.set(turn.solution);
          this.activeSession.update((sess) =>
            sess
              ? {
                  ...sess,
                  latest_solution: turn.solution,
                  iterations: [...(sess.iterations ?? []), turn],
                }
              : null,
          );
        },
        error: (err: unknown) => {
          ctx.setError(
            extractApiErrorMessage(
              err,
              $localize`:@@msg_optimization_iteration_failed_f87597:Optimization iteration failed.`,
            ),
          );
        },
      });
  }
}

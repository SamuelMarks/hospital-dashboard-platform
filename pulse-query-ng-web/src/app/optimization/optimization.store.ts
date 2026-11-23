/**
 * @fileoverview Signal-based state store for the LLM + JAX + MPAX Hospital Operations
 * Optimization Workspace (`OptimizationStore`).
 *
 * Composes `OptimizationSessionStore` (stateless solves, Quick Actions, and multi-turn
 * conversational sessions) and `OptimizationFederationStore` (Model Compendium benchmarks,
 * Federated Learning + Differential Privacy rounds, custom non-PHI census CSV calibration,
 * UX evaluation surveys, and Chrome WebGPU/Wasm LiteRT `.litertlm` verification).
 */

import { computed, DestroyRef, inject, linkedSignal, Service, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { forkJoin } from 'rxjs';
import { finalize } from 'rxjs/operators';

import {
  InstitutionProfileSchema,
  ModelCompendiumEntrySchema,
  OptimizationService,
  OptimizationSurveyCreate,
  QuickActionDefinitionSchema,
} from '../api-client';
import { extractApiErrorMessage } from '../core/error.utils';
import {
  OptimizationFederationCallbacks,
  OptimizationFederationStore,
} from './optimization-federation.store';
import {
  OptimizationSessionExecutionContext,
  OptimizationSessionStore,
} from './optimization-session.store';
import {
  InstitutionId,
  OptimizationModelId,
  OptimizationUseCase,
  QuickActionType,
  toInstitutionId,
  toOptimizationModelId,
} from './optimization.types';

export {
  COMPENDIUM_MODEL_IDS,
  isInstitutionId,
  isOptimizationModelId,
  isOptimizationUseCase,
  KNOWN_INSTITUTION_IDS,
  LITERT_MAGIC_BYTES,
  toInstitutionId,
  toOptimizationModelId,
  verifyLitertHeaderBytes,
} from './optimization.types';
export type {
  InstitutionId,
  OptimizationModelId,
  OptimizationUseCase,
  QuickActionType,
} from './optimization.types';

/**
 * Signal-based singleton store coordinating state for the Hospital Optimization Copilot & Workspace.
 */
@Service()
export class OptimizationStore {
  /** Generated OpenAPI optimization service client. */
  private readonly api = inject(OptimizationService);
  /** DestroyRef used to clean up in-flight subscriptions on store teardown. */
  private readonly destroyRef = inject(DestroyRef);
  /** Delegated conversational session, Quick Action, and MPAX solution sub-store. */
  private readonly sessionStore = inject(OptimizationSessionStore);
  /** Delegated Federated DP, compendium benchmark, custom census, survey, and LiteRT sub-store. */
  private readonly federationStore = inject(OptimizationFederationStore);

  /** Partner hospital institution profiles loaded from `/api/v1/optimization/institutions`. */
  readonly institutions = signal<InstitutionProfileSchema[]>([]);
  /** Model compendium entries loaded from `/api/v1/optimization/models`. */
  readonly models = signal<ModelCompendiumEntrySchema[]>([]);
  /** Quick Action button definitions loaded from `/api/v1/optimization/quick-actions`. */
  readonly quickActions = signal<QuickActionDefinitionSchema[]>([]);

  /** Currently selected clinical optimization use case. */
  readonly selectedUseCase = signal<OptimizationUseCase>('service_unit');
  /** Currently selected partner hospital institution ID. */
  readonly selectedInstitutionId = signal<InstitutionId>('stanford_childrens');
  /** Currently selected LLM or LiteRT on-device model ID. */
  readonly selectedModelId = signal<OptimizationModelId>('gemini-2.5-pro');

  /** Whether metadata or solver execution is currently in progress. */
  readonly isLoading = signal<boolean>(false);
  /** Active error banner message, or null when healthy. */
  readonly error = signal<string | null>(null);

  /** Active conversational optimization session delegated to `OptimizationSessionStore`. */
  readonly activeSession = this.sessionStore.activeSession;
  /** Latest solved JAX/MPAX optimization payload delegated to `OptimizationSessionStore`. */
  readonly latestSolution = this.sessionStore.latestSolution;
  /** Latest Quick Action tabular report response delegated to `OptimizationSessionStore`. */
  readonly quickActionResult = this.sessionStore.quickActionResult;
  /** Computed chronological list of conversational iterations in the active session. */
  readonly iterations = this.sessionStore.iterations;
  /** Computed latest assistant clinical explanation markdown. */
  readonly latestExplanation = this.sessionStore.latestExplanation;
  /** Computed follow-up prompt suggestions from the most recent iteration. */
  readonly followUpSuggestions = this.sessionStore.followUpSuggestions;
  /** Computed clarifying questions surfaced when the clinician's request is underspecified. */
  readonly clarifyingQuestions = this.sessionStore.clarifyingQuestions;

  /** Aggregated quantitative (DES) and qualitative (Survey) evaluation summary. */
  readonly evaluationSummary = this.federationStore.evaluationSummary;
  /** Reproducible Out-of-the-Box vs. JAX/TPU Fine-Tuned model comparison report. */
  readonly modelComparison = this.federationStore.modelComparison;
  /** Multi-institutional Federated Learning + Differential Privacy summary. */
  readonly federatedStatus = this.federationStore.federatedStatus;
  /** Latest non-PHI custom hospital census calibration response. */
  readonly customCensusCalibration = this.federationStore.customCensusCalibration;
  /** Chrome WebGPU/Wasm LiteRT `.litertlm` hot-load status message. */
  readonly chromeLitertStatus = this.federationStore.chromeLitertStatus;
  /** Whether a qualitative user experience survey submission is in progress. */
  readonly isSubmittingSurvey = this.federationStore.isSubmittingSurvey;
  /** Confirmation banner shown after submitting the UX evaluation survey. */
  readonly surveySuccessMessage = this.federationStore.surveySuccessMessage;

  /** Linked signal tracking the active institution profile object for the selected institution ID. */
  readonly activeInstitution = linkedSignal<InstitutionProfileSchema | null>(() => {
    const id = this.selectedInstitutionId();
    return this.institutions().find((inst) => inst.institution_id === id) ?? null;
  });

  /** Computed list of Quick Actions filtered for the currently selected use case. */
  readonly visibleQuickActions = computed<QuickActionDefinitionSchema[]>(() => {
    const uc = this.selectedUseCase();
    const coreIds = new Set<string>([
      'patient_days_by_unit',
      'patient_days_by_service',
      'combined_analysis',
      'summary_statistics',
    ]);
    return this.quickActions().filter((qa) => qa.use_case === uc || coreIds.has(qa.action_id));
  });

  /**
   * Builds the execution context passed to `OptimizationSessionStore`.
   *
   * @returns Current use case, institution, model, and loading/error mutators.
   */
  private createSessionContext(): OptimizationSessionExecutionContext {
    return {
      useCase: this.selectedUseCase(),
      institutionId: this.selectedInstitutionId(),
      modelId: this.selectedModelId(),
      setLoading: (loading: boolean): void => this.isLoading.set(loading),
      setError: (message: string | null): void => this.error.set(message),
    };
  }

  /**
   * Builds the loading and error callback pair passed to `OptimizationFederationStore`.
   *
   * @returns Workspace loading and error mutators.
   */
  private createFederationCallbacks(): OptimizationFederationCallbacks {
    return {
      setLoading: (loading: boolean): void => this.isLoading.set(loading),
      setError: (message: string | null): void => this.error.set(message),
    };
  }

  /**
   * Loads institutions, model compendium, Quick Actions, and baseline solution on initialization.
   *
   * @param initialPrompt - Optional prompt passed via route query params (e.g., from Benchmarks).
   * @param initialUseCase - Optional use case passed via route query params.
   */
  initializeWorkspace(
    initialPrompt?: string | null,
    initialUseCase?: OptimizationUseCase | null,
  ): void {
    if (initialUseCase) {
      this.selectedUseCase.set(initialUseCase);
    }
    this.isLoading.set(true);
    this.error.set(null);

    forkJoin({
      institutions: this.api.getOptimizationInstitutionsApiV1OptimizationInstitutionsGet(),
      models: this.api.getOptimizationModelCompendiumApiV1OptimizationModelsGet(),
      quickActions: this.api.getOptimizationQuickActionsApiV1OptimizationQuickActionsGet(),
      summary: this.api.getOptimizationEvaluationSummaryApiV1OptimizationSurveysSummaryGet(),
    })
      .pipe(
        finalize(() => this.isLoading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: ({ institutions, models, quickActions, summary }) => {
          this.institutions.set(institutions);
          this.models.set(models);
          this.quickActions.set(quickActions);
          this.evaluationSummary.set(summary);

          if (initialPrompt && initialPrompt.trim()) {
            this.submitPrompt(initialPrompt.trim());
          } else {
            this.runStatelessSolve();
          }
        },
        error: (err: unknown) => {
          this.error.set(
            extractApiErrorMessage(
              err,
              $localize`:@@msg_failed_to_initialize_optimization_workspace_5b0492:Failed to initialize Optimization Workspace.`,
            ),
          );
        },
      });
  }

  /**
   * Updates the active clinical optimization use case and solves its baseline model.
   *
   * @param useCase - Target clinical use case (`service_unit`, `surgical_scheduling`, `staffing_optimization`).
   */
  selectUseCase(useCase: OptimizationUseCase): void {
    this.selectedUseCase.set(useCase);
    this.sessionStore.clearSessionAndQuickAction();
    this.runStatelessSolve();
  }

  /**
   * Updates the active partner hospital institution profile and refreshes the optimization baseline.
   *
   * @param institutionId - Target partner institution identifier.
   */
  selectInstitution(institutionId: InstitutionId | string): void {
    this.selectedInstitutionId.set(toInstitutionId(institutionId));
    this.sessionStore.clearSessionAndQuickAction();
    this.runStatelessSolve();
  }

  /**
   * Updates the active LLM or LiteRT on-device model identifier.
   *
   * @param modelId - Target model identifier.
   */
  selectModel(modelId: OptimizationModelId | string): void {
    this.selectedModelId.set(toOptimizationModelId(modelId));
  }

  /**
   * Executes a stateless JAX/MPAX optimization solve for the active use case and institution.
   *
   * @param prompt - Optional natural-language prompt to apply.
   */
  runStatelessSolve(prompt?: string): void {
    this.sessionStore.runStatelessSolve(this.createSessionContext(), prompt);
  }

  /**
   * Executes one of the Quick Action buttons via `OptimizationSessionStore`.
   *
   * @param actionId - Quick Action identifier to execute.
   */
  executeQuickAction(actionId: QuickActionType): void {
    this.sessionStore.executeQuickAction(actionId, this.createSessionContext());
  }

  /**
   * Submits a conversational natural-language optimization prompt via `OptimizationSessionStore`.
   *
   * @param prompt - Natural language instruction from the hospital decision maker.
   */
  submitPrompt(prompt: string): void {
    this.sessionStore.submitPrompt(prompt, this.createSessionContext());
  }

  /**
   * Submits the qualitative & quantitative User Experience Survey via `OptimizationFederationStore`.
   *
   * @param payload - Survey scores and qualitative feedback.
   */
  submitSurvey(payload: OptimizationSurveyCreate): void {
    this.federationStore.submitSurvey(
      payload,
      this.activeSession()?.id ?? null,
      this.selectedUseCase(),
      (msg) => this.error.set(msg),
    );
  }

  /**
   * Loads the reproducible LLM compendium comparison report and default Federated DP status.
   */
  loadCompendiumAndFederation(): void {
    this.federationStore.loadCompendiumAndFederation(this.createFederationCallbacks());
  }

  /**
   * Executes a privacy-preserving Federated Averaging + Differential Privacy round across partner hospitals.
   *
   * @param dpEpsilon - Differential Privacy epsilon budget (`> 0`).
   */
  runFederatedRound(dpEpsilon = 2.0): void {
    this.federationStore.runFederatedRound(dpEpsilon, this.createFederationCallbacks());
  }

  /**
   * Uploads non-PHI hospital census CSV text, runs zero-PHI screening, calibrates LoRA priors, and solves MPAX.
   *
   * @param hospitalName - Custom hospital display name.
   * @param csvText - Non-PHI CSV payload (`unit,service,patient_days,licensed_beds,is_home_unit`).
   */
  uploadCustomCensusCsv(hospitalName: string, csvText: string): void {
    this.federationStore.uploadCustomCensusCsv(
      hospitalName,
      csvText,
      this.createFederationCallbacks(),
      (sol) => this.latestSolution.set(sol),
    );
  }

  /**
   * Clears active conversational constraints and re-solves the clean institutional baseline.
   */
  resetActiveConstraints(): void {
    this.activeSession.set(null);
    this.runStatelessSolve();
  }

  /**
   * Verifies a Chrome WebGPU/Wasm LiteRT `.litertlm` INT4 AWQ bundle and switches active model on success.
   *
   * @param customBytes - Optional `.litertlm` binary buffer (defaults to a valid canonical demo header).
   */
  verifyChromeLitertBundle(customBytes?: Uint8Array): void {
    this.federationStore.verifyChromeLitertBundle(
      customBytes,
      (modelId) => this.selectedModelId.set(modelId),
      (msg) => this.error.set(msg),
    );
  }
}

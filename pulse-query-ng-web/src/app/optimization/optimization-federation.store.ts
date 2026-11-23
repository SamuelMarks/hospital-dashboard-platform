/**
 * @fileoverview Domain sub-store (`OptimizationFederationStore`) managing Model Compendium
 * benchmarks, Federated Learning + Differential Privacy rounds, non-PHI custom census CSV
 * calibration, UX evaluation surveys, and Chrome WebGPU/Wasm LiteRT `.litertlm` verification.
 */

import { DestroyRef, inject, Service, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { EMPTY, forkJoin } from 'rxjs';
import { catchError, finalize, switchMap } from 'rxjs/operators';

import {
  CustomCensusCalibrationResponse,
  FederatedAggregationResponse,
  ModelComparisonReportResponse,
  OptimizationEvaluationSummaryResponse,
  OptimizationService,
  OptimizationSolutionPayload,
  OptimizationSurveyCreate,
} from '../api-client';
import { extractApiErrorMessage } from '../core/error.utils';
import {
  LITERT_MAGIC_BYTES,
  OptimizationModelId,
  OptimizationUseCase,
  verifyLitertHeaderBytes,
} from './optimization.types';

/** Status callbacks linking `OptimizationFederationStore` operations to the parent workspace. */
export interface OptimizationFederationCallbacks {
  /** Updates the workspace-level loading indicator. */
  setLoading: (loading: boolean) => void;
  /** Clears or sets the workspace-level error banner message. */
  setError: (message: string | null) => void;
}

/**
 * Signal-based domain sub-store managing Federated DP aggregation, Model Compendium benchmarks,
 * custom non-PHI census calibration, UX surveys, and Chrome LiteRT `.litertlm` hot-loading.
 */
@Service()
export class OptimizationFederationStore {
  /** Generated OpenAPI optimization service client. */
  private readonly api = inject(OptimizationService);
  /** DestroyRef used to clean up in-flight subscriptions on store teardown. */
  private readonly destroyRef = inject(DestroyRef);

  /** Aggregated quantitative (DES) and qualitative (Survey) evaluation summary. */
  readonly evaluationSummary = signal<OptimizationEvaluationSummaryResponse | null>(null);
  /** Reproducible Out-of-the-Box vs. JAX/TPU Fine-Tuned model comparison report. */
  readonly modelComparison = signal<ModelComparisonReportResponse | null>(null);
  /** Multi-institutional Federated Learning + Differential Privacy summary. */
  readonly federatedStatus = signal<FederatedAggregationResponse | null>(null);
  /** Latest non-PHI custom hospital census calibration response. */
  readonly customCensusCalibration = signal<CustomCensusCalibrationResponse | null>(null);
  /** Chrome WebGPU/Wasm LiteRT `.litertlm` hot-load status message. */
  readonly chromeLitertStatus = signal<string | null>(null);
  /** Whether a qualitative user experience survey submission is in progress. */
  readonly isSubmittingSurvey = signal<boolean>(false);
  /** Confirmation banner shown after submitting the UX evaluation survey. */
  readonly surveySuccessMessage = signal<string | null>(null);

  /**
   * Submits the qualitative & quantitative User Experience Survey (Metric 2 of Technical Addendum).
   *
   * @param payload - Survey scores and qualitative feedback.
   * @param sessionId - Active optimization session UUID, if any.
   * @param useCase - Active clinical optimization use case.
   * @param setError - Callback to clear or record workspace-level errors.
   */
  submitSurvey(
    payload: OptimizationSurveyCreate,
    sessionId: string | null,
    useCase: OptimizationUseCase,
    setError: (message: string | null) => void,
  ): void {
    this.isSubmittingSurvey.set(true);
    setError(null);
    this.surveySuccessMessage.set(null);

    const requestPayload: OptimizationSurveyCreate = {
      ...payload,
      session_id: sessionId,
      use_case: useCase,
    };

    this.api
      .submitOptimizationSurveyApiV1OptimizationSurveysPost(requestPayload)
      .pipe(
        finalize(() => this.isSubmittingSurvey.set(false)),
        switchMap(() => {
          this.surveySuccessMessage.set(
            $localize`:@@msg_thank_you_your_clinical_workflow_dc3f12:Thank you! Your clinical workflow evaluation has been recorded.`,
          );
          return this.api
            .getOptimizationEvaluationSummaryApiV1OptimizationSurveysSummaryGet()
            .pipe(catchError(() => EMPTY));
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (summary: OptimizationEvaluationSummaryResponse) => {
          this.evaluationSummary.set(summary);
        },
        error: (err: unknown) => {
          setError(
            extractApiErrorMessage(
              err,
              $localize`:@@msg_failed_to_submit_user_survey_ba1d5e:Failed to submit user survey.`,
            ),
          );
        },
      });
  }

  /**
   * Loads the reproducible LLM compendium comparison report and default Federated DP status.
   *
   * @param callbacks - Workspace loading and error callbacks.
   */
  loadCompendiumAndFederation(callbacks: OptimizationFederationCallbacks): void {
    callbacks.setLoading(true);
    callbacks.setError(null);

    forkJoin({
      comparison: this.api.getOptimizationModelComparisonApiV1OptimizationBenchmarksComparisonGet(),
      federated: this.api.getFederatedLearningStatusApiV1OptimizationFederatedStatusGet(),
    })
      .pipe(
        finalize(() => callbacks.setLoading(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: ({ comparison, federated }) => {
          this.modelComparison.set(comparison);
          this.federatedStatus.set(federated);
        },
        error: (err: unknown) => {
          callbacks.setError(
            extractApiErrorMessage(
              err,
              $localize`:@@msg_failed_to_load_model_comparison_4f39b6:Failed to load model comparison benchmarks.`,
            ),
          );
        },
      });
  }

  /**
   * Executes a privacy-preserving Federated Averaging + Differential Privacy round across partner hospitals.
   *
   * @param dpEpsilon - Differential Privacy epsilon budget (`> 0`).
   * @param callbacks - Workspace loading and error callbacks.
   */
  runFederatedRound(dpEpsilon: number, callbacks: OptimizationFederationCallbacks): void {
    callbacks.setLoading(true);
    callbacks.setError(null);

    this.api
      .runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost({
        dp_epsilon: dpEpsilon,
      })
      .pipe(
        finalize(() => callbacks.setLoading(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (fed: FederatedAggregationResponse) => {
          this.federatedStatus.set(fed);
        },
        error: (err: unknown) => {
          callbacks.setError(
            extractApiErrorMessage(
              err,
              $localize`:@@msg_federated_dp_aggregation_failed_5b9b02:Federated DP aggregation failed.`,
            ),
          );
        },
      });
  }

  /**
   * Uploads non-PHI hospital census CSV text, runs zero-PHI screening, calibrates LoRA priors, and solves MPAX.
   *
   * @param hospitalName - Custom hospital display name.
   * @param csvText - Non-PHI CSV payload (`unit,service,patient_days,licensed_beds,is_home_unit`).
   * @param callbacks - Workspace loading and error callbacks.
   * @param onSolution - Callback updating the active MPAX solution in `OptimizationSessionStore`.
   */
  uploadCustomCensusCsv(
    hospitalName: string,
    csvText: string,
    callbacks: OptimizationFederationCallbacks,
    onSolution: (sol: OptimizationSolutionPayload) => void,
  ): void {
    callbacks.setLoading(true);
    callbacks.setError(null);

    this.api
      .uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost({
        hospital_name: hospitalName,
        csv_text: csvText,
      })
      .pipe(
        finalize(() => callbacks.setLoading(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (res: CustomCensusCalibrationResponse) => {
          this.customCensusCalibration.set(res);
          onSolution(res.solution);
        },
        error: (err: unknown) => {
          callbacks.setError(
            extractApiErrorMessage(
              err,
              $localize`:@@msg_custom_census_upload_failed_phi_87061c:Custom census upload failed PHI or schema check.`,
            ),
          );
        },
      });
  }

  /**
   * Verifies a Chrome WebGPU/Wasm LiteRT `.litertlm` INT4 AWQ bundle and switches active model on success.
   *
   * @param customBytes - Optional `.litertlm` binary buffer (defaults to a valid canonical demo header).
   * @param onSelectModel - Callback invoked with `'litert-medgemma-4b-int4'` when verification passes.
   * @param setError - Callback invoked when the binary header fails validation.
   */
  verifyChromeLitertBundle(
    customBytes: Uint8Array | undefined,
    onSelectModel: (modelId: OptimizationModelId) => void,
    setError: (message: string | null) => void,
  ): void {
    const sample =
      customBytes ?? new Uint8Array([...LITERT_MAGIC_BYTES, 0, 0, 0, 2, 0x7b, 0x7d, 0x12, 0x34]);
    const check = verifyLitertHeaderBytes(sample);
    if (!check.valid) {
      setError(
        $localize`:@@msg_invalid_litert_litertlm_binary_header_78334f:Invalid LiteRT .litertlm binary header.`,
      );
      return;
    }
    onSelectModel('litert-medgemma-4b-int4');
    this.chromeLitertStatus.set(
      $localize`:@@msg_hot_loaded_litert_medgemma_4b_bb126b:Hot-loaded litert-medgemma-4b-int4 (Chrome WebGPU/Wasm INT4 AWQ · digest ${check.digestHex}).`,
    );
  }
}

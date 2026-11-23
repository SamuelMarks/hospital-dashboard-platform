/**
 * @fileoverview Hospital Operations Optimization Copilot & Self-Service Workspace (`OptimizationComponent`),
 * composing single-responsibility child components (`OptimizationQuickActionsBarComponent`,
 * `OptimizationSessionSidebarComponent`, `OptimizationSurveyFormComponent`,
 * `OptimizationDesComparisonCardComponent`, and `OptimizationAssignmentTableComponent`).
 */

import { Component, computed, inject, linkedSignal, OnInit, signal } from '@angular/core';
import { DOCUMENT } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { FormField, FormRoot, form, required } from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { OptimizationSessionResponse } from '../api-client';
import { OptimizationAssignmentTableComponent } from './optimization-assignment-table.component';
import { OptimizationDesComparisonCardComponent } from './optimization-des-comparison-card.component';
import { OptimizationModelComparisonComponent } from './optimization-model-comparison.component';
import { OptimizationQuickActionsBarComponent } from './optimization-quick-actions-bar.component';
import { OptimizationSessionSidebarComponent } from './optimization-session-sidebar.component';
import { OptimizationSurveyFormComponent } from './optimization-survey-form.component';
import {
  InstitutionId,
  isOptimizationUseCase,
  OptimizationModelId,
  OptimizationStore,
  OptimizationUseCase,
  QuickActionType,
  toInstitutionId,
  toOptimizationModelId,
} from './optimization.store';

/** Reactive Signal Form model for the qualitative & quantitative UX evaluation survey. */
export interface OptimizationSurveyFormModel {
  /** Selected clinical or operational role category. */
  roleCategory: string;
  /** 1-5 Likert rating comparing against the manual graduate-student email loop. */
  scoreManual: number;
  /** 1-5 Likert rating comparing against existing hospital workflow technology. */
  scoreTech: number;
  /** 1-5 Likert rating of result transparency and clinical interpretability. */
  scoreInterpretability: number;
  /** Open-ended qualitative feedback comment. */
  qualitativeFeedback: string;
}

/**
 * Self-service Hospital Operations Optimization Copilot & Workspace component.
 */
@Component({
  selector: 'app-optimization',
  imports: [
    FormRoot,
    FormField,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatIconModule,
    MatProgressBarModule,
    MatSelectModule,
    OptimizationQuickActionsBarComponent,
    OptimizationSessionSidebarComponent,
    OptimizationSurveyFormComponent,
    OptimizationDesComparisonCardComponent,
    OptimizationAssignmentTableComponent,
    OptimizationModelComparisonComponent,
  ],
  templateUrl: './optimization.component.html',
  styleUrl: './optimization.component.scss',
})
export class OptimizationComponent implements OnInit {
  /** Injected signal-based optimization workspace store. */
  readonly store = inject(OptimizationStore);
  /** Injected activated route for reading optional `prompt` or `useCase` query params. */
  private readonly route = inject(ActivatedRoute);
  /** Injected DOM document for WAI-ARIA roving tab focus management. */
  private readonly doc = inject(DOCUMENT);

  /** Forward cyclic tab transition map for `ArrowRight` WAI-ARIA navigation. */
  private static readonly NEXT_USE_CASE: Readonly<
    Record<OptimizationUseCase, OptimizationUseCase>
  > = {
    service_unit: 'surgical_scheduling',
    surgical_scheduling: 'staffing_optimization',
    staffing_optimization: 'service_unit',
  };

  /** Backward cyclic tab transition map for `ArrowLeft` WAI-ARIA navigation. */
  private static readonly PREV_USE_CASE: Readonly<
    Record<OptimizationUseCase, OptimizationUseCase>
  > = {
    service_unit: 'staffing_optimization',
    surgical_scheduling: 'service_unit',
    staffing_optimization: 'surgical_scheduling',
  };

  /** Underlying reactive signal model for the conversational optimization prompt form. */
  readonly promptModel = signal({
    prompt: $localize`:@@optDefaultPromptServiceUnit:Place all General Pediatrics patients on PCU 350 and assume we open PCU 360 with 10 additional beds.`,
  });

  /** Signal Form binding and schema validation for the conversational prompt input. */
  readonly promptForm = form(this.promptModel, (s) => {
    required(s.prompt, { message: $localize`:@@msg_prompt_is_required_468cfb:Prompt is required` });
  });

  /** Synchronized Signal Form model for partner institution and optimization model selectors. */
  readonly workspaceConfigModel = linkedSignal(() => ({
    institutionId: this.store.selectedInstitutionId(),
    modelId: this.store.selectedModelId(),
  }));

  /** Signal Form binding for partner institution and optimization model selectors. */
  readonly workspaceConfigForm = form(this.workspaceConfigModel);

  /** Active optimization session resolved from `OptimizationStore`. */
  readonly activeSession = computed<OptimizationSessionResponse | null>(() =>
    this.store.activeSession(),
  );

  /** Whether the qualitative User Experience Survey drawer/card is expanded. */
  readonly showSurveyPanel = signal<boolean>(false);

  /** Whether the Reproducible Model Compendium, Federated DP & Chrome LiteRT panel is expanded. */
  readonly showCompendiumPanel = signal<boolean>(false);

  /** Status message displayed after exporting an approved schedule CSV or benchmark JSON. */
  readonly lastExportMessage = signal<string | null>(null);

  /** Reactive Signal Form model for the qualitative & quantitative UX evaluation survey. */
  readonly surveyModel = signal<OptimizationSurveyFormModel>({
    roleCategory: $localize`:@@optDefaultSurveyRolePhysician:Physician`,
    scoreManual: 5,
    scoreTech: 5,
    scoreInterpretability: 5,
    qualitativeFeedback: '',
  });

  /** Signal Form instance for the qualitative & quantitative UX evaluation survey. */
  readonly surveyForm = form(this.surveyModel, (s) => {
    required(s.roleCategory);
  });

  /**
   * Initializes the workspace and reads optional `prompt` and `useCase` route query parameters.
   */
  ngOnInit(): void {
    const queryPrompt = this.route.snapshot.queryParamMap.get('prompt');
    const rawUseCase = this.route.snapshot.queryParamMap.get('useCase');
    const queryUseCase: OptimizationUseCase | null = isOptimizationUseCase(rawUseCase)
      ? rawUseCase
      : null;

    if (queryPrompt && queryPrompt.trim()) {
      this.promptModel.update((m) => ({ ...m, prompt: queryPrompt.trim() }));
    }
    this.store.initializeWorkspace(queryPrompt, queryUseCase);
  }

  /**
   * Updates `promptModel` when `OptimizationQuickActionsBarComponent` edits the prompt text.
   *
   * @param nextPrompt - Updated prompt string.
   */
  onPromptTextChanged(nextPrompt: string): void {
    this.promptModel.set({ prompt: nextPrompt });
  }

  /**
   * Switches the active clinical optimization use case.
   *
   * @param useCase Target clinical optimization use case.
   */
  onSelectUseCase(useCase: OptimizationUseCase): void {
    this.store.selectUseCase(useCase);
    const defaultPrompts: Record<OptimizationUseCase, string> = {
      service_unit: $localize`:@@optDefaultPromptServiceUnit:Place all General Pediatrics patients on PCU 350 and assume we open PCU 360 with 10 additional beds.`,
      surgical_scheduling: $localize`:@@optDefaultPromptSurgical:Cap daily CVICU post-op admissions for POINTS cardiac procedures at 4 cases and reserve 4 emergency beds on PICU.`,
      staffing_optimization: $localize`:@@optDefaultPromptStaffing:Cap unexpected RN overtime shifts at 2 per week and expand cross-unit float pool capacity to 6 shifts.`,
    };
    this.promptModel.set({ prompt: defaultPrompts[useCase] });
  }

  /**
   * Handles WAI-ARIA `role="tab"` keyboard navigation (`ArrowRight`, `ArrowLeft`, `Home`, `End`),
   * activating and focusing the target use-case tab button.
   *
   * @param event - DOM `keydown` event fired on a use-case tab button.
   * @param current - Currently focused `OptimizationUseCase` tab identifier.
   */
  onUseCaseTabKeydown(event: KeyboardEvent, current: OptimizationUseCase): void {
    let targetUseCase: OptimizationUseCase | null = null;
    if (event.key === 'ArrowRight') {
      targetUseCase = OptimizationComponent.NEXT_USE_CASE[current];
    } else if (event.key === 'ArrowLeft') {
      targetUseCase = OptimizationComponent.PREV_USE_CASE[current];
    } else if (event.key === 'Home') {
      targetUseCase = 'service_unit';
    } else if (event.key === 'End') {
      targetUseCase = 'staffing_optimization';
    }
    if (targetUseCase === null) return;
    event.preventDefault();
    this.onSelectUseCase(targetUseCase);
    const tabEl = this.doc.getElementById(`tab-${targetUseCase}`);
    tabEl?.focus();
  }

  /**
   * Switches the active partner hospital institution profile.
   *
   * @param institutionId Target partner hospital institution ID.
   */
  onSelectInstitution(institutionId: InstitutionId | string): void {
    const resolved = toInstitutionId(institutionId);
    this.workspaceConfigModel.update((m) => ({ ...m, institutionId: resolved }));
    this.store.selectInstitution(resolved);
  }

  /**
   * Switches the active LLM or LiteRT on-device model.
   *
   * @param modelId Target model identifier.
   */
  onSelectModel(modelId: OptimizationModelId | string): void {
    const resolved = toOptimizationModelId(modelId);
    this.workspaceConfigModel.update((m) => ({ ...m, modelId: resolved }));
    this.store.selectModel(resolved);
  }

  /**
   * Executes a one-click Quick Action button.
   *
   * @param actionId Quick Action identifier.
   */
  onExecuteQuickAction(actionId: QuickActionType): void {
    this.store.executeQuickAction(actionId);
  }

  /**
   * Populates the prompt bar with a suggested follow-up prompt and submits it to the copilot.
   *
   * @param suggestion Suggested natural-language refinement prompt.
   */
  onApplySuggestion(suggestion: string): void {
    this.promptModel.set({ prompt: suggestion });
    this.store.submitPrompt(suggestion);
  }

  /**
   * Submits the conversational optimization prompt form to the JAX/MPAX copilot.
   */
  onSubmitPrompt(): void {
    if (this.promptForm().invalid()) return;
    const text = this.promptModel().prompt.trim();
    this.store.submitPrompt(text);
  }

  /**
   * Toggles the visibility of the qualitative User Experience Survey card.
   */
  toggleSurveyPanel(): void {
    this.showSurveyPanel.update((v) => !v);
  }

  /**
   * Submits the structured qualitative & quantitative UX evaluation survey.
   */
  onSubmitSurvey(): void {
    const val = this.surveyModel();
    this.store.submitSurvey({
      use_case: this.store.selectedUseCase(),
      role_category: val.roleCategory,
      score_vs_manual_process: val.scoreManual,
      score_vs_other_workflow_tech: val.scoreTech,
      interpretability_score: val.scoreInterpretability,
      qualitative_feedback: val.qualitativeFeedback,
    });
  }

  /**
   * Toggles the Reproducible Model Compendium & Federated ODML panel and loads data on first open.
   */
  toggleCompendiumPanel(): void {
    const next = !this.showCompendiumPanel();
    this.showCompendiumPanel.set(next);
    if (next && !this.store.modelComparison()) {
      this.store.loadCompendiumAndFederation();
    }
  }

  /**
   * Forwards uploaded non-PHI hospital census CSV content to `OptimizationStore`.
   *
   * @param payload - Uploaded hospital name and raw CSV text.
   * @param payload.hospitalName - Custom hospital display name.
   * @param payload.csvText - Raw non-PHI CSV text.
   */
  onUploadCensusCsv(payload: { hospitalName: string; csvText: string }): void {
    this.store.uploadCustomCensusCsv(payload.hospitalName, payload.csvText);
  }

  /**
   * Resets active constraints to the clean hospital baseline.
   */
  onResetConstraints(): void {
    this.store.resetActiveConstraints();
  }

  /**
   * Records exported CSV/JSON artifact confirmation for clinician review.
   *
   * @param content - Serialized schedule CSV or benchmark JSON payload.
   */
  onExportPayload(content: string): void {
    this.lastExportMessage.set(
      $localize`:@@msg_exported_14964d:Exported ${content.length} bytes of reproducible non-PHI operational data.`,
    );
  }

  /**
   * Triggers a fresh Differential Privacy Federated Averaging round across partner hospitals.
   */
  onRunFederated(): void {
    this.store.runFederatedRound();
  }

  /**
   * Verifies Chrome WebGPU/Wasm LiteRT `.litertlm` INT4 AWQ hot-loading.
   */
  onVerifyChromeLitert(): void {
    this.store.verifyChromeLitertBundle();
  }
}

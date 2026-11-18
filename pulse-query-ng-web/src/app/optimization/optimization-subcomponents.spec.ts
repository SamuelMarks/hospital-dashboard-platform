/**
 * @fileoverview Unit and DOM tests for the 5 decomposed optimization subcomponents:
 * `OptimizationQuickActionsBarComponent`, `OptimizationSessionSidebarComponent`,
 * `OptimizationSurveyFormComponent`, `OptimizationDesComparisonCardComponent`,
 * and `OptimizationAssignmentTableComponent`.
 */

import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { describe, expect, it } from 'vitest';
import {
  ModelComparisonReportResponse,
  OptimizationSessionResponse,
  OptimizationSolutionPayload,
} from '../api-client';
import {
  formatSolutionScheduleCsv,
  OptimizationAssignmentTableComponent,
} from './optimization-assignment-table.component';
import { OptimizationDesComparisonCardComponent } from './optimization-des-comparison-card.component';
import { OptimizationModelComparisonComponent } from './optimization-model-comparison.component';
import { OptimizationQuickActionsBarComponent } from './optimization-quick-actions-bar.component';
import { OptimizationSessionSidebarComponent } from './optimization-session-sidebar.component';
import { OptimizationSurveyFormComponent } from './optimization-survey-form.component';

describe('Optimization decomposed subcomponents', () => {
  it('OptimizationQuickActionsBarComponent renders actions, validates Signal Form, and emits events', async () => {
    const fixture = TestBed.createComponent(OptimizationQuickActionsBarComponent);
    const comp = fixture.componentInstance;

    const actions: string[] = [];
    let submits = 0;
    const suggestions: string[] = [];
    comp.executeQuickAction.subscribe((id) => actions.push(id));
    comp.submitPrompt.subscribe(() => (submits += 1));
    comp.applySuggestion.subscribe((s) => suggestions.push(s));

    fixture.componentRef.setInput('quickActions', [
      {
        action_id: 'patient_days_by_unit',
        label: 'Patient Days by Unit',
        icon: '📊',
        description: 'Desc',
        use_case: 'service_unit',
        default_prompt: 'Prompt',
      },
    ]);
    fixture.componentRef.setInput('selectedModelId', 'gemini-2.5-pro');
    fixture.componentRef.setInput('followUpSuggestions', []);
    fixture.detectChanges();

    // Empty / whitespace prompt does not submit
    comp.prompt.set('   ');
    fixture.detectChanges();
    comp.handleSubmit();
    expect(submits).toBe(0);

    // Valid prompt submits via form submit event
    comp.prompt.set('Add 6 beds on PICU');
    fixture.componentRef.setInput('followUpSuggestions', ['Cap overtime at 2']);
    fixture.detectChanges();

    fixture.debugElement
      .query(By.css('[data-testid="quick-action-patient_days_by_unit"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.debugElement.query(By.css('form')).triggerEventHandler('submit', new Event('submit'));
    fixture.debugElement
      .query(By.css('[data-testid="btn-followup-suggestion"]'))
      .triggerEventHandler('click', new Event('click'));

    expect(actions).toEqual(['patient_days_by_unit']);
    expect(submits).toBe(1);
    expect(suggestions).toEqual(['Cap overtime at 2']);

    // Clarifying questions and CSV file attachment branches
    const csvUploads: { hospitalName: string; csvText: string }[] = [];
    comp.uploadCensusCsv.subscribe((u) => csvUploads.push(u));
    fixture.componentRef.setInput('clarifyingQuestions', ['Which unit?']);
    fixture.detectChanges();
    fixture.debugElement
      .query(By.css('[data-testid="btn-clarifying-question"]'))
      .triggerEventHandler('click', new Event('click'));
    expect(suggestions).toContain('Which unit?');

    comp.emitCsvPayload('   ', '   ');
    expect(csvUploads.length).toBe(0);
    comp.emitCsvPayload('.csv', 'unit,service,patient_days,licensed_beds\nU,S,10,5');
    expect(csvUploads[0]?.hospitalName).toBe('Custom Partner Hospital');

    // Non-HTMLInputElement target, empty files list, and valid File.text() branches without casts
    comp.onCsvFileSelected(new Event('change'));
    const inputEl = fixture.debugElement.query(By.css('[data-testid="input-census-csv-file"]'))
      .nativeElement as HTMLInputElement;
    inputEl.dispatchEvent(new Event('change'));

    const realFile = new File(
      ['unit,service,patient_days,licensed_beds\nPCU,Peds,20,10'],
      'stanford_pilot.csv',
      { type: 'text/csv' },
    );
    Object.defineProperty(inputEl, 'files', {
      value: {
        item: (idx: number) => (idx === 0 ? realFile : null),
      },
      configurable: true,
    });
    inputEl.dispatchEvent(new Event('change'));
    await new Promise((resolve) => setTimeout(resolve, 10));
    expect(csvUploads.at(-1)?.hospitalName).toBe('stanford_pilot');
  });

  it('OptimizationSessionSidebarComponent renders null/empty/populated sessions and emits replayPrompt', () => {
    const fixture = TestBed.createComponent(OptimizationSessionSidebarComponent);
    const comp = fixture.componentInstance;

    fixture.detectChanges();
    expect(
      fixture.debugElement.query(By.css('[data-testid="optimization-session-sidebar"]')),
    ).toBeNull();

    const emptySession: OptimizationSessionResponse = {
      id: 's1',
      user_id: 'u1',
      title: 'Empty Session',
      use_case: 'service_unit',
      institution_id: 'stanford_childrens',
      created_at: '2026-11-13T00:00:00Z',
      updated_at: '2026-11-13T00:00:00Z',
      iterations: [],
    };
    fixture.componentRef.setInput('session', emptySession);
    fixture.detectChanges();
    expect(
      fixture.debugElement.query(By.css('[data-testid="optimization-session-sidebar"]')),
    ).toBeNull();

    const emptySol: OptimizationSolutionPayload = {
      use_case: 'service_unit',
      institution_id: 'stanford_childrens',
      solver_status: 'OPTIMAL',
      objective_value: 0,
      solve_time_ms: 1.2,
      des_evaluation: {
        use_case: 'service_unit',
        replications: 50,
        horizon_days: 14,
        overall_expert_gap_pct: 1.5,
        metrics: [],
      },
    };
    const populatedSession: OptimizationSessionResponse = {
      ...emptySession,
      iterations: [
        {
          id: 'it1',
          session_id: 's1',
          turn_index: 1,
          model_id: 'gemini-2.5-pro',
          user_prompt: 'Open 10 beds on PCU 360',
          assistant_explanation: 'Solved',
          solution: emptySol,
          latency_ms: 12,
          created_at: '2026-11-13T00:00:00Z',
        },
      ],
    };
    const replayed: string[] = [];
    comp.replayPrompt.subscribe((p) => replayed.push(p));

    fixture.componentRef.setInput('session', populatedSession);
    fixture.detectChanges();
    fixture.debugElement
      .query(By.css('[data-testid="btn-replay-iteration"]'))
      .triggerEventHandler('click', new Event('click'));
    expect(replayed).toEqual(['Open 10 beds on PCU 360']);
  });

  it('OptimizationSurveyFormComponent binds Signal Form fields, successMessage, and submitSurvey', () => {
    const fixture = TestBed.createComponent(OptimizationSurveyFormComponent);
    const comp = fixture.componentInstance;

    let submitted = 0;
    comp.submitSurvey.subscribe(() => (submitted += 1));

    fixture.componentRef.setInput('surveyModel', {
      roleCategory: 'Physician',
      scoreManual: 5,
      scoreTech: 4,
      scoreInterpretability: 5,
      qualitativeFeedback: '',
    });
    fixture.componentRef.setInput('isSubmitting', false);
    fixture.componentRef.setInput('successMessage', null);
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('[data-testid="survey-success-msg"]'))).toBeNull();

    fixture.componentRef.setInput('successMessage', 'Thank you!');
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('[data-testid="survey-success-msg"]'))).toBeTruthy();

    fixture.debugElement.query(By.css('form')).triggerEventHandler('submit', new Event('submit'));
    expect(submitted).toBe(1);
  });

  it('OptimizationDesComparisonCardComponent and OptimizationAssignmentTableComponent handle empty assignment arrays', () => {
    const emptySol: OptimizationSolutionPayload = {
      use_case: 'service_unit',
      institution_id: 'stanford_childrens',
      solver_status: 'OPTIMAL',
      objective_value: 0,
      solve_time_ms: 1.2,
      des_evaluation: {
        use_case: 'service_unit',
        replications: 50,
        horizon_days: 14,
        overall_expert_gap_pct: 1.5,
        metrics: [],
      },
    };

    const desFixture = TestBed.createComponent(OptimizationDesComparisonCardComponent);
    desFixture.componentRef.setInput('solution', emptySol);
    desFixture.detectChanges();
    expect(desFixture.debugElement.query(By.css('[data-testid="expert-gap-badge"]'))).toBeTruthy();

    const tableFixture = TestBed.createComponent(OptimizationAssignmentTableComponent);
    tableFixture.componentRef.setInput('solution', emptySol);
    tableFixture.detectChanges();
    expect(
      tableFixture.debugElement.query(By.css('[data-testid="table-service-unit-assignments"]')),
    ).toBeNull();
    expect(
      tableFixture.debugElement.query(By.css('[data-testid="btn-reset-constraints"]')),
    ).toBeNull();

    const exportedCsvs: string[] = [];
    let resets = 0;
    tableFixture.componentInstance.exportScheduleCsv.subscribe((c) => exportedCsvs.push(c));
    tableFixture.componentInstance.resetConstraints.subscribe(() => (resets += 1));

    tableFixture.componentRef.setInput('solution', {
      ...emptySol,
      applied_service_constraints: [
        { constraint_type: 'unit_capacity_delta', unit: 'PCU 350', value: 4 },
      ],
    });
    tableFixture.detectChanges();
    tableFixture.debugElement
      .query(By.css('[data-testid="btn-reset-constraints"]'))
      .triggerEventHandler('click', new Event('click'));
    tableFixture.debugElement
      .query(By.css('[data-testid="btn-export-schedule-csv"]'))
      .triggerEventHandler('click', new Event('click'));
    expect(resets).toBe(1);
    expect(exportedCsvs[0]).toContain('service,unit');

    // Verify formatSolutionScheduleCsv across all 3 use cases with populated and undefined arrays
    expect(
      formatSolutionScheduleCsv({
        ...emptySol,
        use_case: 'service_unit',
        service_unit_assignments: [
          {
            service: 'Peds',
            unit: 'PCU 350',
            is_home_unit: true,
            baseline_patient_days: 10,
            expert_baseline_patient_days: 10,
            optimized_patient_days: 10,
            allocated_beds: 2,
            delta_patient_days: 0,
          },
        ],
      }),
    ).toContain('Peds,PCU 350');
    expect(formatSolutionScheduleCsv({ ...emptySol, use_case: 'surgical_scheduling' })).toContain(
      'program,procedure_group',
    );
    expect(
      formatSolutionScheduleCsv({
        ...emptySol,
        use_case: 'surgical_scheduling',
        surgical_schedule_assignments: [
          {
            program: 'BEDS',
            procedure_group: 'Spine',
            recovery_unit: 'PICU',
            day_of_week: 'Mon',
            baseline_cases: 2,
            optimized_cases: 2,
            expected_postop_los_days: 3.1,
            expected_unit_occupancy: 4,
            unit_capacity: 20,
          },
        ],
      }),
    ).toContain('BEDS,Spine');
    expect(formatSolutionScheduleCsv({ ...emptySol, use_case: 'staffing_optimization' })).toContain(
      'unit,season_window',
    );
    expect(
      formatSolutionScheduleCsv({
        ...emptySol,
        use_case: 'staffing_optimization',
        staffing_assignments: [
          {
            unit: 'PICU',
            season_window: 'Winter',
            scheduled_core_rns: 8,
            scheduled_float_rns: 2,
            scheduled_physicians: 3,
            unexpected_overtime_shifts: 1,
            administrative_a_days: 0,
            staffing_cost_per_patient_day: 900,
            net_margin_contribution: 1200,
          },
        ],
      }),
    ).toContain('PICU,Winter');
  });

  it('OptimizationModelComparisonComponent renders Out-of-the-Box vs Fine-Tuned bars, Federated DP, and Chrome LiteRT status', () => {
    const fixture = TestBed.createComponent(OptimizationModelComparisonComponent);
    const comp = fixture.componentInstance;

    const exportedJsons: string[] = [];
    let fedRuns = 0;
    let litertRuns = 0;
    comp.exportComparisonJson.subscribe((j) => exportedJsons.push(j));
    comp.runFederated.subscribe(() => (fedRuns += 1));
    comp.verifyChromeLitert.subscribe(() => (litertRuns += 1));

    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('[data-testid="model-comparison-card"]'))).toBeNull();

    const report: ModelComparisonReportResponse = {
      scenario_count: 15,
      models: [
        {
          model_id: 'medgemma-27b-text-it',
          display_name: 'MedGemma 27B',
          family: 'medgemma',
          is_fine_tuned: true,
          supports_differential_privacy: false,
          supports_hot_loading: false,
          mean_constraint_f1_score: 98,
          mean_expert_attainment_pct: 97,
          mean_explanation_faithfulness_score: 100,
          mean_composite_score: 97.9,
          mean_latency_ms: 49.5,
        },
        {
          model_id: 'llama-3.3-70b',
          display_name: 'Llama 3.3 70B',
          family: 'llama',
          is_fine_tuned: false,
          supports_differential_privacy: false,
          supports_hot_loading: false,
          mean_constraint_f1_score: 72,
          mean_expert_attainment_pct: 84,
          mean_explanation_faithfulness_score: 95,
          mean_composite_score: 80.2,
          mean_latency_ms: 138,
        },
      ],
      fine_tuned_mean_composite_pct: 97.9,
      out_of_box_mean_composite_pct: 80.2,
      fine_tuned_gain_pct: 17.7,
      maxtext_tpu_summary: 'MaxText TPU v5e',
      reference_hospital_footprint: {
        licensed_beds: 700,
        annual_discrete_data_points: 2555000,
        under_three_million_points_target: true,
        estimated_tfrc_spot_hours_per_year: 18.5,
        estimated_annual_gcp_storage_compute_usd: 57.5,
      },
      kaggle_export_ready: true,
    };

    fixture.componentRef.setInput('comparison', report);
    fixture.componentRef.setInput('federatedStatus', {
      participating_institutions: ['stanford_childrens', 'chop'],
      total_hospital_beds_covered: 702,
      dp_epsilon: 2.0,
      dp_delta: 0.00001,
      noise_sigma: 0.1,
      aggregated_los_priors_days: [3.4, 2.1],
      aggregated_seasonal_multipliers: [1.1, 1.0, 0.9],
      zero_phi_verified: true,
      node_contributions: [],
    });
    fixture.componentRef.setInput('chromeLitertStatus', 'Hot-loaded litert-medgemma-4b-int4');
    fixture.detectChanges();

    fixture.debugElement
      .query(By.css('[data-testid="btn-export-benchmark-json"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.debugElement
      .query(By.css('[data-testid="btn-run-federated"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.debugElement
      .query(By.css('[data-testid="btn-verify-chrome-litert"]'))
      .triggerEventHandler('click', new Event('click'));

    expect(exportedJsons[0]).toContain('medgemma-27b-text-it');
    expect(fedRuns).toBe(1);
    expect(litertRuns).toBe(1);
  });
});

/**
 * @fileoverview Unit tests for `OptimizationComponent` achieving 100% statement, branch, function, and line coverage.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { ActivatedRoute, convertToParamMap } from '@angular/router';
import { signal } from '@angular/core';
import { vi, describe, beforeEach, it, expect } from 'vitest';

import {
  FederatedAggregationResponse,
  InstitutionProfileSchema,
  ModelComparisonReportResponse,
  ModelCompendiumEntrySchema,
  OptimizationSolutionPayload,
  QuickActionDefinitionSchema,
  QuickActionExecutionResponse,
} from '../api-client';
import { OptimizationComponent, OptimizationSurveyFormModel } from './optimization.component';
import { OptimizationSurveyFormComponent } from './optimization-survey-form.component';
import { InstitutionId, OptimizationModelId, OptimizationStore } from './optimization.store';

describe('OptimizationComponent', () => {
  let component: OptimizationComponent;
  let fixture: ComponentFixture<OptimizationComponent>;
  let mockStore: {
    institutions: ReturnType<typeof signal<InstitutionProfileSchema[]>>;
    models: ReturnType<typeof signal<ModelCompendiumEntrySchema[]>>;
    visibleQuickActions: ReturnType<typeof signal<QuickActionDefinitionSchema[]>>;
    selectedUseCase: ReturnType<
      typeof signal<'service_unit' | 'surgical_scheduling' | 'staffing_optimization'>
    >;
    selectedInstitutionId: ReturnType<typeof signal<InstitutionId>>;
    selectedModelId: ReturnType<typeof signal<OptimizationModelId>>;
    latestSolution: ReturnType<typeof signal<OptimizationSolutionPayload | null>>;
    quickActionResult: ReturnType<typeof signal<QuickActionExecutionResponse | null>>;
    latestExplanation: ReturnType<typeof signal<string | null>>;
    followUpSuggestions: ReturnType<typeof signal<string[]>>;
    clarifyingQuestions: ReturnType<typeof signal<string[]>>;
    modelComparison: ReturnType<typeof signal<ModelComparisonReportResponse | null>>;
    federatedStatus: ReturnType<typeof signal<FederatedAggregationResponse | null>>;
    chromeLitertStatus: ReturnType<typeof signal<string | null>>;
    isLoading: ReturnType<typeof signal<boolean>>;
    isSubmittingSurvey: ReturnType<typeof signal<boolean>>;
    error: ReturnType<typeof signal<string | null>>;
    surveySuccessMessage: ReturnType<typeof signal<string | null>>;
    activeSession: ReturnType<typeof signal<null>>;
    initializeWorkspace: ReturnType<typeof vi.fn>;
    selectUseCase: ReturnType<typeof vi.fn>;
    selectInstitution: ReturnType<typeof vi.fn>;
    selectModel: ReturnType<typeof vi.fn>;
    executeQuickAction: ReturnType<typeof vi.fn>;
    submitPrompt: ReturnType<typeof vi.fn>;
    submitSurvey: ReturnType<typeof vi.fn>;
    loadCompendiumAndFederation: ReturnType<typeof vi.fn>;
    uploadCustomCensusCsv: ReturnType<typeof vi.fn>;
    resetActiveConstraints: ReturnType<typeof vi.fn>;
    runFederatedRound: ReturnType<typeof vi.fn>;
    verifyChromeLitertBundle: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    mockStore = {
      institutions: signal<InstitutionProfileSchema[]>([
        {
          institution_id: 'stanford_childrens',
          name: "Stanford Medicine Children's Health",
          short_name: "Stanford Children's",
          hospital_type: 'pediatric',
          total_licensed_beds: 156,
          unit_capacities: { 'PCU 350': 28 },
          clinical_services: ['General Pediatrics'],
          home_unit_map: { 'General Pediatrics': ['PCU 350'] },
          surgical_programs: ['BEDS', 'POINTS'],
        },
      ]),
      models: signal<ModelCompendiumEntrySchema[]>([
        {
          model_id: 'gemini-2.5-pro',
          display_name: 'Gemini 2.5 Pro',
          family: 'gemini',
          deployment_target: 'gcp_cloud',
        },
      ]),
      visibleQuickActions: signal<QuickActionDefinitionSchema[]>([
        {
          action_id: 'patient_days_by_unit',
          label: 'Patient Days by Unit',
          icon: '📊',
          description: 'Desc',
          use_case: 'service_unit',
          default_prompt: 'Prompt',
        },
      ]),
      selectedUseCase: signal<'service_unit' | 'surgical_scheduling' | 'staffing_optimization'>(
        'service_unit',
      ),
      selectedInstitutionId: signal<InstitutionId>('stanford_childrens'),
      selectedModelId: signal<OptimizationModelId>('gemini-2.5-pro'),
      latestSolution: signal<OptimizationSolutionPayload | null>(null),
      quickActionResult: signal<QuickActionExecutionResponse | null>(null),
      latestExplanation: signal<string | null>(null),
      followUpSuggestions: signal<string[]>([]),
      clarifyingQuestions: signal<string[]>([]),
      modelComparison: signal<ModelComparisonReportResponse | null>(null),
      federatedStatus: signal<FederatedAggregationResponse | null>(null),
      chromeLitertStatus: signal<string | null>(null),
      isLoading: signal<boolean>(false),
      isSubmittingSurvey: signal<boolean>(false),
      error: signal<string | null>(null),
      surveySuccessMessage: signal<string | null>(null),
      activeSession: signal(null),
      initializeWorkspace: vi.fn(),
      selectUseCase: vi.fn(),
      selectInstitution: vi.fn(),
      selectModel: vi.fn(),
      executeQuickAction: vi.fn(),
      submitPrompt: vi.fn(),
      submitSurvey: vi.fn(),
      loadCompendiumAndFederation: vi.fn(),
      uploadCustomCensusCsv: vi.fn(),
      resetActiveConstraints: vi.fn(),
      runFederatedRound: vi.fn(),
      verifyChromeLitertBundle: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [OptimizationComponent],
      providers: [
        { provide: OptimizationStore, useValue: mockStore },
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              queryParamMap: convertToParamMap({
                prompt: '  Custom route prompt  ',
                useCase: 'surgical_scheduling',
              }),
            },
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(OptimizationComponent);
    component = fixture.componentInstance;
  });

  it('should initialize from route query params and render What I Can Do and Quick Actions', () => {
    fixture.detectChanges();
    expect(component.promptModel().prompt).toBe('Custom route prompt');
    expect(mockStore.initializeWorkspace).toHaveBeenCalledWith(
      '  Custom route prompt  ',
      'surgical_scheduling',
    );

    // Also test ngOnInit when queryParamMap has no prompt
    const route = TestBed.inject(ActivatedRoute);
    (route.snapshot as { queryParamMap: ReturnType<typeof convertToParamMap> }).queryParamMap =
      convertToParamMap({});
    component.ngOnInit();
    expect(mockStore.initializeWorkspace).toHaveBeenCalledWith(null, null);
  });

  it('should switch use cases, institution, model, and execute quick actions and suggestions', () => {
    fixture.detectChanges();

    component.onSelectUseCase('service_unit');
    expect(mockStore.selectUseCase).toHaveBeenCalledWith('service_unit');

    component.onSelectUseCase('surgical_scheduling');
    expect(mockStore.selectUseCase).toHaveBeenCalledWith('surgical_scheduling');

    component.onSelectUseCase('staffing_optimization');
    expect(mockStore.selectUseCase).toHaveBeenCalledWith('staffing_optimization');

    component.onSelectInstitution('chop');
    expect(mockStore.selectInstitution).toHaveBeenCalledWith('chop');

    component.onSelectModel('medgemma-27b-text-it');
    expect(mockStore.selectModel).toHaveBeenCalledWith('medgemma-27b-text-it');

    component.onExecuteQuickAction('patient_days_by_unit');
    expect(mockStore.executeQuickAction).toHaveBeenCalledWith('patient_days_by_unit');

    component.onApplySuggestion('Reserve 6 beds');
    expect(component.promptModel().prompt).toBe('Reserve 6 beds');
    expect(mockStore.submitPrompt).toHaveBeenCalledWith('Reserve 6 beds');

    const qaBar = fixture.debugElement.query(By.css('app-optimization-quick-actions-bar'));
    qaBar.triggerEventHandler('promptChange', 'Updated via child');
    expect(component.promptModel().prompt).toBe('Updated via child');
    qaBar.triggerEventHandler('executeQuickAction', 'patient_days_by_unit');
    qaBar.triggerEventHandler('submitPrompt', undefined);
    qaBar.triggerEventHandler('applySuggestion', 'Suggested via child');

    const sidebar = fixture.debugElement.query(By.css('app-optimization-session-sidebar'));
    sidebar.triggerEventHandler('replayPrompt', 'Replayed prompt');
    expect(mockStore.submitPrompt).toHaveBeenCalledWith('Replayed prompt');

    // Exercise activeSession when store defines a signal getter
    (mockStore as Record<string, unknown>)['activeSession'] = signal(null);
    expect(component.activeSession()).toBeNull();

    // Exercise header DOM triggers (btn-toggle-survey, use-case pills, institution/model selectionChange)
    fixture.debugElement
      .query(By.css('[data-testid="select-institution"]'))
      .triggerEventHandler('selectionChange', { value: 'stanford_childrens' });
    fixture.debugElement
      .query(By.css('[data-testid="select-model"]'))
      .triggerEventHandler('selectionChange', { value: 'gemini-2.5-pro' });
    fixture.debugElement
      .query(By.css('[data-testid="tab-use-case-service-unit"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.debugElement
      .query(By.css('[data-testid="tab-use-case-surgical"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.debugElement
      .query(By.css('[data-testid="tab-use-case-staffing"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.debugElement
      .query(By.css('[data-testid="btn-toggle-survey"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.detectChanges();
    const surveyComp = fixture.debugElement.query(By.css('app-optimization-survey-form'));
    surveyComp.triggerEventHandler('submitSurvey', undefined);
  });

  it('should submit valid prompt and skip invalid empty prompt', () => {
    fixture.detectChanges();
    component.promptModel.set({ prompt: '' });
    fixture.detectChanges();
    component.onSubmitPrompt();
    expect(mockStore.submitPrompt).not.toHaveBeenCalled();

    component.promptModel.set({ prompt: 'Open 10 beds on PCU 360' });
    fixture.detectChanges();
    component.onSubmitPrompt();
    expect(mockStore.submitPrompt).toHaveBeenCalledWith('Open 10 beds on PCU 360');
  });

  it('should toggle survey panel, bind Signal Form survey fields, and submit survey', () => {
    fixture.detectChanges();
    expect(component.showSurveyPanel()).toBe(false);
    component.toggleSurveyPanel();
    fixture.detectChanges();
    expect(component.showSurveyPanel()).toBe(true);

    const feedbackInput = (fixture.nativeElement as HTMLElement).querySelector(
      '[data-testid="input-survey-feedback"]',
    ) as HTMLInputElement;
    feedbackInput.value = 'Much faster than email';
    feedbackInput.dispatchEvent(new Event('input'));
    expect(component.surveyModel().qualitativeFeedback).toBe('Much faster than email');

    component.onSubmitSurvey();
    expect(mockStore.submitSurvey).toHaveBeenCalledWith({
      use_case: 'service_unit',
      role_category: 'Physician',
      score_vs_manual_process: 5,
      score_vs_other_workflow_tech: 5,
      interpretability_score: 5,
      qualitative_feedback: 'Much faster than email',
    });
  });

  it('should update surveyModel when OptimizationSurveyFormComponent emits surveyModelChange', () => {
    fixture.detectChanges();
    component.toggleSurveyPanel();
    fixture.detectChanges();
    expect(component.showSurveyPanel()).toBe(true);

    const updatedSurveyModel: OptimizationSurveyFormModel = {
      roleCategory: 'Nurse Leader',
      scoreManual: 4,
      scoreTech: 5,
      scoreInterpretability: 4,
      qualitativeFeedback: 'Clear trade-off table',
    };

    const surveyFormDebugEl = fixture.debugElement.query(
      By.directive(OptimizationSurveyFormComponent),
    );
    surveyFormDebugEl.triggerEventHandler('surveyModelChange', updatedSurveyModel);
    fixture.detectChanges();

    expect(component.surveyModel()).toEqual(updatedSurveyModel);
  });

  it('should render DES baseline tables across Use Case 1, Use Case 2, and Use Case 3 as well as Quick Action and Explanation cards', () => {
    mockStore.isLoading.set(true);
    mockStore.error.set('Sample error');
    mockStore.latestExplanation.set('Sample explanation');
    mockStore.followUpSuggestions.set(['Follow-up 1']);
    mockStore.quickActionResult.set({
      action_id: 'patient_days_by_unit',
      title: 'Patient Days by Unit',
      summary_markdown: 'Summary',
      columns: ['Unit'],
      rows: [{ Unit: 'PCU 350' }],
    });
    mockStore.latestSolution.set({
      use_case: 'service_unit',
      institution_id: 'stanford_childrens',
      solver_status: 'OPTIMAL',
      objective_value: 100,
      solve_time_ms: 3.1,
      service_unit_assignments: [
        {
          service: 'General Pediatrics',
          unit: 'PCU 350',
          is_home_unit: true,
          baseline_patient_days: 400,
          expert_baseline_patient_days: 450,
          optimized_patient_days: 445,
          allocated_beds: 18,
          delta_patient_days: 45,
        },
        {
          service: 'General Pediatrics',
          unit: 'PICU',
          is_home_unit: false,
          baseline_patient_days: 80,
          expert_baseline_patient_days: 20,
          optimized_patient_days: 25,
          allocated_beds: 2,
          delta_patient_days: -55,
        },
      ],
      des_evaluation: {
        use_case: 'service_unit',
        replications: 128,
        horizon_days: 180,
        overall_expert_gap_pct: 1.2,
        metrics: [
          {
            metric_key: 'off_service_patient_days',
            label: 'Off-Service Days',
            unit_label: 'days',
            manual_historical_value: 400,
            expert_baseline_value: 100,
            llm_mpax_value: 110,
            improvement_vs_manual_pct: 72.5,
            expert_attainment_pct: 96.7,
          },
        ],
      },
    });
    fixture.detectChanges();
    expect(
      (fixture.nativeElement as HTMLElement).querySelector(
        '[data-testid="table-service-unit-assignments"]',
      ),
    ).toBeTruthy();

    // Switch to Use Case 2 solution
    mockStore.latestSolution.set({
      use_case: 'surgical_scheduling',
      institution_id: 'stanford_childrens',
      solver_status: 'OPTIMAL',
      objective_value: 80,
      solve_time_ms: 2.5,
      surgical_schedule_assignments: [
        {
          program: 'POINTS',
          procedure_group: 'VSD Repair',
          recovery_unit: 'CVICU',
          day_of_week: 'Mon',
          baseline_cases: 4,
          optimized_cases: 2,
          expected_postop_los_days: 5.1,
          expected_unit_occupancy: 6.2,
          unit_capacity: 22,
        },
      ],
      des_evaluation: {
        use_case: 'surgical_scheduling',
        replications: 128,
        horizon_days: 180,
        overall_expert_gap_pct: 1.0,
        metrics: [],
      },
    });
    fixture.detectChanges();
    expect(
      (fixture.nativeElement as HTMLElement).querySelector(
        '[data-testid="table-surgical-schedule"]',
      ),
    ).toBeTruthy();

    // Switch to Use Case 3 solution
    mockStore.latestSolution.set({
      use_case: 'staffing_optimization',
      institution_id: 'stanford_childrens',
      solver_status: 'OPTIMAL',
      objective_value: 60,
      solve_time_ms: 2.1,
      staffing_assignments: [
        {
          unit: 'PCU 350',
          season_window: 'Winter Surge',
          scheduled_core_rns: 9.5,
          scheduled_float_rns: 2.0,
          scheduled_physicians: 3.0,
          unexpected_overtime_shifts: 1.0,
          administrative_a_days: 0.5,
          staffing_cost_per_patient_day: 980,
          net_margin_contribution: 1870,
        },
      ],
      des_evaluation: {
        use_case: 'staffing_optimization',
        replications: 128,
        horizon_days: 180,
        overall_expert_gap_pct: 0.8,
        metrics: [],
      },
    });
    fixture.detectChanges();
    expect(
      (fixture.nativeElement as HTMLElement).querySelector(
        '[data-testid="table-staffing-assignments"]',
      ),
    ).toBeTruthy();

    // Exercise assignment table outputs and compendium/federated/LiteRT panel triggers
    const tableDebug = fixture.debugElement.query(By.css('app-optimization-assignment-table'));
    tableDebug.triggerEventHandler('resetConstraints', undefined);
    expect(mockStore.resetActiveConstraints).toHaveBeenCalled();
    tableDebug.triggerEventHandler('exportScheduleCsv', 'col1,col2\n1,2');
    fixture.detectChanges();
    expect(
      (fixture.nativeElement as HTMLElement).querySelector(
        '[data-testid="optimization-export-status"]',
      ),
    ).toBeTruthy();

    const qaDebug = fixture.debugElement.query(By.css('app-optimization-quick-actions-bar'));
    qaDebug.triggerEventHandler('uploadCensusCsv', {
      hospitalName: 'Pilot',
      csvText: 'unit,service,patient_days,licensed_beds\nU,S,10,5',
    });
    expect(mockStore.uploadCustomCensusCsv).toHaveBeenCalledWith(
      'Pilot',
      'unit,service,patient_days,licensed_beds\nU,S,10,5',
    );

    // Toggle Compendium panel (loads on first open when modelComparison is null, skips reload when populated)
    fixture.debugElement
      .query(By.css('[data-testid="btn-toggle-compendium"]'))
      .triggerEventHandler('click', new Event('click'));
    fixture.detectChanges();
    expect(mockStore.loadCompendiumAndFederation).toHaveBeenCalledTimes(1);

    const compDebug = fixture.debugElement.query(By.css('app-optimization-model-comparison'));
    compDebug.triggerEventHandler('exportComparisonJson', '{"models":[]}');
    compDebug.triggerEventHandler('runFederated', undefined);
    compDebug.triggerEventHandler('verifyChromeLitert', undefined);
    expect(mockStore.runFederatedRound).toHaveBeenCalled();
    expect(mockStore.verifyChromeLitertBundle).toHaveBeenCalled();

    // Close and reopen when modelComparison is already populated
    mockStore.modelComparison.set({
      scenario_count: 5,
      models: [],
      fine_tuned_mean_composite_pct: 95,
      out_of_box_mean_composite_pct: 80,
      fine_tuned_gain_pct: 15,
      maxtext_tpu_summary: 'MaxText',
      reference_hospital_footprint: {
        licensed_beds: 700,
        annual_discrete_data_points: 2555000,
        under_three_million_points_target: true,
        estimated_tfrc_spot_hours_per_year: 18,
        estimated_annual_gcp_storage_compute_usd: 55,
      },
    });
    component.toggleCompendiumPanel();
    component.toggleCompendiumPanel();
    expect(mockStore.loadCompendiumAndFederation).toHaveBeenCalledTimes(1);

    // Verify WAI-ARIA tab keyboard navigation (ArrowRight, ArrowLeft, Home, End, and unhandled key)
    const hostEl = fixture.nativeElement as HTMLElement;
    document.body.appendChild(hostEl);
    try {
      const tab1 = hostEl.querySelector('#tab-service_unit') as HTMLButtonElement;
      expect(tab1.getAttribute('tabindex')).toBe('0');
      tab1.dispatchEvent(
        new KeyboardEvent('keydown', { key: 'ArrowRight', bubbles: true, cancelable: true }),
      );
      expect(mockStore.selectUseCase).toHaveBeenCalledWith('surgical_scheduling');
      mockStore.selectedUseCase.set('surgical_scheduling');
      fixture.detectChanges();
      expect(document.activeElement?.id).toBe('tab-surgical_scheduling');

      const tab2 = hostEl.querySelector('#tab-surgical_scheduling') as HTMLButtonElement;
      expect(tab2.getAttribute('tabindex')).toBe('0');
      expect(tab1.getAttribute('tabindex')).toBe('-1');
      tab2.dispatchEvent(
        new KeyboardEvent('keydown', { key: 'ArrowLeft', bubbles: true, cancelable: true }),
      );
      expect(mockStore.selectUseCase).toHaveBeenCalledWith('service_unit');

      tab1.dispatchEvent(
        new KeyboardEvent('keydown', { key: 'End', bubbles: true, cancelable: true }),
      );
      expect(mockStore.selectUseCase).toHaveBeenCalledWith('staffing_optimization');
      mockStore.selectedUseCase.set('staffing_optimization');
      fixture.detectChanges();

      const tab3 = hostEl.querySelector('#tab-staffing_optimization') as HTMLButtonElement;
      expect(tab3.getAttribute('tabindex')).toBe('0');
      tab3.dispatchEvent(
        new KeyboardEvent('keydown', { key: 'Home', bubbles: true, cancelable: true }),
      );
      expect(mockStore.selectUseCase).toHaveBeenCalledWith('service_unit');

      const enterEvt = new KeyboardEvent('keydown', { key: 'Enter', cancelable: true });
      component.onUseCaseTabKeydown(enterEvt, 'service_unit');
      expect(enterEvt.defaultPrevented).toBe(false);
    } finally {
      hostEl.remove();
    }

    // Detached host branch where document.getElementById returns null
    const detachedEvt = new KeyboardEvent('keydown', { key: 'ArrowRight', cancelable: true });
    component.onUseCaseTabKeydown(detachedEvt, 'service_unit');
    expect(detachedEvt.defaultPrevented).toBe(true);
  });
});

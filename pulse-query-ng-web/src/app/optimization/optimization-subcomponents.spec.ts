/**
 * @fileoverview Unit and DOM tests for the 5 decomposed optimization subcomponents:
 * `OptimizationQuickActionsBarComponent`, `OptimizationSessionSidebarComponent`,
 * `OptimizationSurveyFormComponent`, `OptimizationDesComparisonCardComponent`,
 * and `OptimizationAssignmentTableComponent`.
 */

import { TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { describe, expect, it } from 'vitest';
import { OptimizationSessionResponse, OptimizationSolutionPayload } from '../api-client';
import { OptimizationAssignmentTableComponent } from './optimization-assignment-table.component';
import { OptimizationDesComparisonCardComponent } from './optimization-des-comparison-card.component';
import { OptimizationQuickActionsBarComponent } from './optimization-quick-actions-bar.component';
import { OptimizationSessionSidebarComponent } from './optimization-session-sidebar.component';
import { OptimizationSurveyFormComponent } from './optimization-survey-form.component';

describe('Optimization decomposed subcomponents', () => {
  it('OptimizationQuickActionsBarComponent renders actions, validates Signal Form, and emits events', () => {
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
  });
});

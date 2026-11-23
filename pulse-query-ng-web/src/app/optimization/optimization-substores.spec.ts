/**
 * @fileoverview Direct behavioral unit tests for `OptimizationSessionStore`,
 * `OptimizationFederationStore`, and `optimization.types`.
 */

import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';

import { OptimizationService, OptimizationSolutionPayload } from '../api-client';
import { OptimizationFederationStore } from './optimization-federation.store';
import { OptimizationSessionStore } from './optimization-session.store';
import {
  isInstitutionId,
  isOptimizationModelId,
  isOptimizationUseCase,
  LITERT_MAGIC_BYTES,
  toInstitutionId,
  toOptimizationModelId,
  verifyLitertHeaderBytes,
} from './optimization.types';

const MOCK_SOLUTION: OptimizationSolutionPayload = {
  use_case: 'service_unit',
  institution_id: 'stanford_childrens',
  solver_status: 'OPTIMAL',
  objective_value: 10,
  solve_time_ms: 5,
  service_unit_assignments: [],
  surgical_schedule_assignments: [],
  staffing_assignments: [],
  des_evaluation: {
    use_case: 'service_unit',
    replications: 64,
    horizon_days: 90,
    overall_expert_gap_pct: 1.2,
    metrics: [],
  },
  clarifying_questions: ['Which unit should remain capped?'],
};

describe('optimization.types & Optimization sub-stores', () => {
  let sessionStore: OptimizationSessionStore;
  let federationStore: OptimizationFederationStore;
  let mockApi: {
    solveOptimizationStatelessApiV1OptimizationSolvePost: ReturnType<typeof vi.fn>;
    runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost: ReturnType<typeof vi.fn>;
  };

  beforeEach(() => {
    mockApi = {
      solveOptimizationStatelessApiV1OptimizationSolvePost: vi
        .fn()
        .mockReturnValue(of(MOCK_SOLUTION)),
      runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost: vi.fn().mockReturnValue(
        of({
          round_id: 'r-1',
          participating_institutions: ['stanford_childrens'],
          dp_epsilon: 1.5,
          dp_delta: 1e-5,
          global_objective_improvement_pct: 12.5,
          aggregated_lora_norm: 0.42,
        }),
      ),
    };

    TestBed.configureTestingModule({
      providers: [{ provide: OptimizationService, useValue: mockApi }],
    });

    sessionStore = TestBed.inject(OptimizationSessionStore);
    federationStore = TestBed.inject(OptimizationFederationStore);
  });

  it('validates institution, model, use-case guards, and LiteRT headers', () => {
    expect(isInstitutionId('chop')).toBe(true);
    expect(isInstitutionId('unknown')).toBe(false);
    expect(toInstitutionId(' CHOP ')).toBe('chop');
    expect(toInstitutionId('invalid')).toBe('stanford_childrens');

    expect(isOptimizationModelId('gemini-2.5-pro')).toBe(true);
    expect(isOptimizationModelId('ollama:gemma4')).toBe(true);
    expect(isOptimizationModelId('openai/gpt-4o')).toBe(true);
    expect(isOptimizationModelId('unknown')).toBe(false);
    expect(toOptimizationModelId('invalid')).toBe('gemini-2.5-pro');

    expect(isOptimizationUseCase('surgical_scheduling')).toBe(true);
    expect(isOptimizationUseCase(undefined)).toBe(false);

    const validHeader = new Uint8Array([...LITERT_MAGIC_BYTES, 1, 2, 3, 4, 5, 6]);
    expect(verifyLitertHeaderBytes(validHeader).valid).toBe(true);
    expect(verifyLitertHeaderBytes(new Uint8Array([1, 2])).valid).toBe(false);
  });

  it('updates sessionStore solution and clarifyingQuestions on stateless solve', () => {
    const loadingStates: boolean[] = [];
    sessionStore.runStatelessSolve(
      {
        useCase: 'service_unit',
        institutionId: 'stanford_childrens',
        modelId: 'gemini-2.5-pro',
        setLoading: (b) => loadingStates.push(b),
        setError: vi.fn(),
      },
      'Cap PCU 350 at 24 beds',
    );

    expect(sessionStore.latestSolution()).toEqual(MOCK_SOLUTION);
    expect(sessionStore.clarifyingQuestions()).toEqual(['Which unit should remain capped?']);
    expect(loadingStates).toEqual([true, false]);
  });

  it('executes federated DP rounds and LiteRT bundle checks in OptimizationFederationStore', () => {
    federationStore.runFederatedRound(1.5, { setLoading: vi.fn(), setError: vi.fn() });
    expect(federationStore.federatedStatus()?.dp_epsilon).toBe(1.5);

    let selectedModel = '';
    federationStore.verifyChromeLitertBundle(
      undefined,
      (m) => {
        selectedModel = m;
      },
      vi.fn(),
    );
    expect(selectedModel).toBe('litert-medgemma-4b-int4');
    expect(federationStore.chromeLitertStatus()).toContain('litert-medgemma-4b-int4');
  });
});

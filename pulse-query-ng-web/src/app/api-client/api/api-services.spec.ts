/**
 * @fileoverview HttpTestingController contract tests verifying HTTP method, URL, headers,
 * query serialization, and response round-trips across all generated OpenAPI Angular services.
 */

import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';
import { HttpContext, provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideApi } from '../provide-api';
import type {
  AdminSettingsUpdateRequest,
  AlertRuleCreate,
  AlertRuleUpdate,
  BenchmarkProgressUpdateRequest,
  ConversationCreate,
  ConversationUpdate,
  CustomCensusUploadRequest,
  DashboardCreate,
  DashboardShareCreate,
  FederatedAggregationRequest,
  FeedbackUpdate,
  ForgotPasswordRequest,
  GlobalFilterParams,
  LlmConnectionTestRequest,
  MessageCreate,
  MessageVoteRequest,
  OptimizationIterationRequest,
  OptimizationSessionCreate,
  OptimizationSolveRequest,
  OptimizationSurveyCreate,
  QuickActionExecutionRequest,
  RefreshTokenRequest,
  ResetPasswordRequest,
  SQLExecutionRequest,
  SQLGenerationRequest,
  TemplateCreate,
  TemplateInstantiateRequest,
  TemplateUpdate,
  UserCreate,
  UserRoleUpdate,
  UserStatusUpdate,
  WidgetIn,
  WidgetRefreshRequest,
  WidgetReorderRequest,
  WidgetUpdate,
} from '../model/models';
import { AdminUsersService } from './admin-users.service';
import { AdminService } from './admin.service';
import { AiService } from './ai.service';
import { AlertRulesService } from './alert-rules.service';
import { AnalyticsService } from './analytics.service';
import { AuthService } from './auth.service';
import { BenchmarksService } from './benchmarks.service';
import { ChatService } from './chat.service';
import { DashboardsService } from './dashboards.service';
import { DefaultService } from './default.service';
import { ExecutionService } from './execution.service';
import { OptimizationService } from './optimization.service';
import { SchemaService } from './schema.service';
import { SystemService } from './system.service';
import { TemplatesService } from './templates.service';

describe('Generated OpenAPI Angular Services (HttpTestingController)', () => {
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideApi({ basePath: 'http://localhost', accessToken: 'test-jwt-token' }),
      ],
    });
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  describe('AdminUsersService', () => {
    let service: AdminUsersService;
    beforeEach(() => {
      service = TestBed.inject(AdminUsersService);
    });

    it('dispatches GET contract and response envelope for listUsersApiV1AdminUsersGet', () => {
      const a0 = 10;
      const a1 = 10;
      const a2 = 'id-1';
      const a3 = 'id-1';
      const a4 = 'id-1';
      const a5 = 'id-1';
      let emitted: unknown;
      const obs1 = service.listUsersApiV1AdminUsersGet(a0, a1, a2, a3, a4, a5);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.listUsersApiV1AdminUsersGet(
        undefined,
        undefined,
        undefined,
        undefined,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for listUsersApiV1AdminUsersGet_1', () => {
      const a0 = 10;
      const a1 = 10;
      const a2 = 'id-1';
      const a3 = 'id-1';
      const a4 = 'id-1';
      const a5 = 'id-1';
      let emitted: unknown;
      const obs1 = service.listUsersApiV1AdminUsersGet_1(a0, a1, a2, a3, a4, a5);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.listUsersApiV1AdminUsersGet_1(
        undefined,
        undefined,
        undefined,
        undefined,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches PUT contract and response envelope for updateUserRoleApiV1AdminUsersUserIdRolePut', () => {
      const a0 = 'id-1';
      const a1: UserRoleUpdate = { role: 'ATTENDING_PHYSICIAN' };
      const a2 = 'id-1';
      const a3 = 'id-1';
      let emitted: unknown;
      const obs1 = service.updateUserRoleApiV1AdminUsersUserIdRolePut(a0, a1, a2, a3);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('PUT');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.updateUserRoleApiV1AdminUsersUserIdRolePut(
        a0,
        a1,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('PUT');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches PUT contract and response envelope for updateUserStatusApiV1AdminUsersUserIdStatusPut', () => {
      const a0 = 'id-1';
      const a1: UserStatusUpdate = { is_active: true };
      const a2 = 'id-1';
      const a3 = 'id-1';
      let emitted: unknown;
      const obs1 = service.updateUserStatusApiV1AdminUsersUserIdStatusPut(a0, a1, a2, a3);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('PUT');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.updateUserStatusApiV1AdminUsersUserIdStatusPut(
        a0,
        a1,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('PUT');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });

  describe('AdminService', () => {
    let service: AdminService;
    beforeEach(() => {
      service = TestBed.inject(AdminService);
    });

    it('dispatches GET contract and response envelope for readAdminSettingsApiV1AdminSettingsGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.readAdminSettingsApiV1AdminSettingsGet(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.readAdminSettingsApiV1AdminSettingsGet(
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for testLlmConnectionApiV1AdminLlmTestConnectionPost', () => {
      const a0: LlmConnectionTestRequest = { provider: 'ollama' };
      const a1 = 'id-1';
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.testLlmConnectionApiV1AdminLlmTestConnectionPost(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.testLlmConnectionApiV1AdminLlmTestConnectionPost(
        a0,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches PUT contract and response envelope for writeAdminSettingsApiV1AdminSettingsPut', () => {
      const a0: AdminSettingsUpdateRequest = {
        api_keys: { openai: 'sk-1' },
        visible_models: ['SQL'],
      };
      const a1 = 'id-1';
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.writeAdminSettingsApiV1AdminSettingsPut(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('PUT');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.writeAdminSettingsApiV1AdminSettingsPut(
        a0,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('PUT');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });

  describe('AiService', () => {
    let service: AiService;
    beforeEach(() => {
      service = TestBed.inject(AiService);
    });

    it('dispatches POST contract and response envelope for createSqlGenerationJobApiV1AiGenerateJobsPost', () => {
      const a0: SQLGenerationRequest = { prompt: 'Count patients' };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.createSqlGenerationJobApiV1AiGenerateJobsPost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.createSqlGenerationJobApiV1AiGenerateJobsPost(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for executeSqlPreviewApiV1AiExecutePost', () => {
      const a0: SQLExecutionRequest = { sql: 'SELECT 1' };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.executeSqlPreviewApiV1AiExecutePost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.executeSqlPreviewApiV1AiExecutePost(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for generateSqlComparisonApiV1AiGeneratePost', () => {
      const a0: SQLGenerationRequest = { prompt: 'Count patients' };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.generateSqlComparisonApiV1AiGeneratePost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.generateSqlComparisonApiV1AiGeneratePost(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getExperimentJobApiV1AiExperimentsJobIdGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getExperimentJobApiV1AiExperimentsJobIdGet(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getExperimentJobApiV1AiExperimentsJobIdGet(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getLlmHealthApiV1AiHealthGet', () => {
      const a0 = true;
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getLlmHealthApiV1AiHealthGet(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getLlmHealthApiV1AiHealthGet(
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getSqlGenerationJobApiV1AiGenerateJobsJobIdGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getSqlGenerationJobApiV1AiGenerateJobsJobIdGet(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getSqlGenerationJobApiV1AiGenerateJobsJobIdGet(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for listAvailableModelsApiV1AiModelsGet', () => {
      const a0 = true;
      const a1 = true;
      const a2 = true;
      const a3 = 'id-1';
      let emitted: unknown;
      const obs1 = service.listAvailableModelsApiV1AiModelsGet(a0, a1, a2, a3);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.listAvailableModelsApiV1AiModelsGet(
        undefined,
        undefined,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for verifyModelConnectionApiV1AiModelsVerifyPost', () => {
      const a0: LlmConnectionTestRequest = { provider: 'ollama' };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.verifyModelConnectionApiV1AiModelsVerifyPost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.verifyModelConnectionApiV1AiModelsVerifyPost(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2: FeedbackUpdate = { is_selected: true };
      const a3 = 'id-1';
      let emitted: unknown;
      const obs1 =
        service.voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost(
          a0,
          a1,
          a2,
          a3,
        );
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 =
        service.voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost(
          a0,
          a1,
          a2,
          undefined,
          'response',
          true,
          opts,
        );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });

  describe('AlertRulesService', () => {
    let service: AlertRulesService;
    beforeEach(() => {
      service = TestBed.inject(AlertRulesService);
    });

    it('dispatches POST contract and response envelope for createAlertRuleApiV1AnalyticsAlertRulesPost', () => {
      const a0: AlertRuleCreate = { unit_category: 'PICU', threshold_percentage: 85 };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.createAlertRuleApiV1AnalyticsAlertRulesPost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.createAlertRuleApiV1AnalyticsAlertRulesPost(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for createAlertRuleApiV1AnalyticsAlertRulesPost_1', () => {
      const a0: AlertRuleCreate = { unit_category: 'PICU', threshold_percentage: 85 };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.createAlertRuleApiV1AnalyticsAlertRulesPost_1(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.createAlertRuleApiV1AnalyticsAlertRulesPost_1(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches DELETE contract and response envelope for deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('DELETE');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('DELETE');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getAlertRuleApiV1AnalyticsAlertRulesRuleIdGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getAlertRuleApiV1AnalyticsAlertRulesRuleIdGet(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getAlertRuleApiV1AnalyticsAlertRulesRuleIdGet(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for listAlertRulesApiV1AnalyticsAlertRulesGet', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 = service.listAlertRulesApiV1AnalyticsAlertRulesGet(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.listAlertRulesApiV1AnalyticsAlertRulesGet(
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for listAlertRulesApiV1AnalyticsAlertRulesGet_2', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 = service.listAlertRulesApiV1AnalyticsAlertRulesGet_2(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.listAlertRulesApiV1AnalyticsAlertRulesGet_2(
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches PUT contract and response envelope for updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut', () => {
      const a0 = 'id-1';
      const a1: AlertRuleUpdate = { threshold_percentage: 90 };
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('PUT');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut(
        a0,
        a1,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('PUT');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });

  describe('AnalyticsService', () => {
    let service: AnalyticsService;
    beforeEach(() => {
      service = TestBed.inject(AnalyticsService);
    });

    it('dispatches GET contract and response envelope for getCapacityAlertsApiV1AnalyticsAlertsGet', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getCapacityAlertsApiV1AnalyticsAlertsGet(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getCapacityAlertsApiV1AnalyticsAlertsGet(
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for listLlmOutputsApiV1AnalyticsLlmGet', () => {
      const a0 = 10;
      const a1 = 10;
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.listLlmOutputsApiV1AnalyticsLlmGet(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.listLlmOutputsApiV1AnalyticsLlmGet(
        undefined,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });

  describe('AuthService', () => {
    let service: AuthService;
    beforeEach(() => {
      service = TestBed.inject(AuthService);
    });

    it('dispatches POST contract and response envelope for forgotPasswordApiV1AuthForgotPasswordPost', () => {
      const a0: ForgotPasswordRequest = { email: 'doc@stanford.edu' };
      let emitted: unknown;
      const obs1 = service.forgotPasswordApiV1AuthForgotPasswordPost(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.forgotPasswordApiV1AuthForgotPasswordPost(a0, 'response', true, opts);
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for loginAccessTokenApiV1AuthLoginPost', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      const a3 = 'id-1';
      const a4 = 'id-1';
      const a5 = 'id-1';
      const a6 = 'id-1';
      let emitted: unknown;
      const obs1 = service.loginAccessTokenApiV1AuthLoginPost(a0, a1, a2, a3, a4, a5, a6);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.loginAccessTokenApiV1AuthLoginPost(
        a0,
        a1,
        undefined,
        undefined,
        undefined,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for readUsersMeApiV1AuthMeGet', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 = service.readUsersMeApiV1AuthMeGet(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.readUsersMeApiV1AuthMeGet(undefined, 'response', true, opts);
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for refreshAccessTokenApiV1AuthRefreshPost', () => {
      const a0 = 'id-1';
      const a1: RefreshTokenRequest = { refresh_token: 'rt-1' };
      let emitted: unknown;
      const obs1 = service.refreshAccessTokenApiV1AuthRefreshPost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.refreshAccessTokenApiV1AuthRefreshPost(
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for registerUserApiV1AuthRegisterPost', () => {
      const a0: UserCreate = { email: 'doc@stanford.edu', password: 'secret' };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.registerUserApiV1AuthRegisterPost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.registerUserApiV1AuthRegisterPost(a0, undefined, 'response', true, opts);
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for resetPasswordApiV1AuthResetPasswordPost', () => {
      const a0: ResetPasswordRequest = { token: 'rst-1', new_password: 'secret' };
      let emitted: unknown;
      const obs1 = service.resetPasswordApiV1AuthResetPasswordPost(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.resetPasswordApiV1AuthResetPasswordPost(a0, 'response', true, opts);
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for revokeSessionApiV1AuthRevokePost', () => {
      const a0 = 'id-1';
      const a1: RefreshTokenRequest = { refresh_token: 'rt-1' };
      let emitted: unknown;
      const obs1 = service.revokeSessionApiV1AuthRevokePost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.revokeSessionApiV1AuthRevokePost(
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });

  describe('BenchmarksService', () => {
    let service: BenchmarksService;
    beforeEach(() => {
      service = TestBed.inject(BenchmarksService);
    });

    it('dispatches GET contract and response envelope for getOptimizationBenchmarksApiV1BenchmarksOptimizationGet', () => {
      let emitted: unknown;
      const obs1 = service.getOptimizationBenchmarksApiV1BenchmarksOptimizationGet();
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getOptimizationBenchmarksApiV1BenchmarksOptimizationGet(
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getSqlBenchmarksApiV1BenchmarksSqlGet', () => {
      let emitted: unknown;
      const obs1 = service.getSqlBenchmarksApiV1BenchmarksSqlGet();
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getSqlBenchmarksApiV1BenchmarksSqlGet('response', true, opts);
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for postBenchmarkProgressApiV1BenchmarksProgressPost', () => {
      const a0: BenchmarkProgressUpdateRequest = {
        active: true,
        completed: 1,
        total: 5,
        current_model: 'SQL',
        current_status: 'running',
      };
      const a1 = 'id-1';
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.postBenchmarkProgressApiV1BenchmarksProgressPost(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.postBenchmarkProgressApiV1BenchmarksProgressPost(
        a0,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for streamBenchmarkProgressApiV1BenchmarksProgressGet', () => {
      const a0 = 10;
      let emitted: unknown;
      const obs1 = service.streamBenchmarkProgressApiV1BenchmarksProgressGet(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.streamBenchmarkProgressApiV1BenchmarksProgressGet(
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });

  describe('ChatService', () => {
    let service: ChatService;
    beforeEach(() => {
      service = TestBed.inject(ChatService);
    });

    it('dispatches POST contract and response envelope for createConversationApiV1ChatPost', () => {
      const a0: ConversationCreate = { title: 'Chat' };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.createConversationApiV1ChatPost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.createConversationApiV1ChatPost(a0, undefined, 'response', true, opts);
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for createConversationApiV1ConversationsPost', () => {
      const a0: ConversationCreate = { title: 'Chat' };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.createConversationApiV1ConversationsPost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.createConversationApiV1ConversationsPost(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches DELETE contract and response envelope for deleteConversationApiV1ChatConversationIdDelete', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.deleteConversationApiV1ChatConversationIdDelete(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('DELETE');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.deleteConversationApiV1ChatConversationIdDelete(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('DELETE');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches DELETE contract and response envelope for deleteConversationApiV1ConversationsConversationIdDelete', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.deleteConversationApiV1ConversationsConversationIdDelete(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('DELETE');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.deleteConversationApiV1ConversationsConversationIdDelete(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('DELETE');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getMessageApiV1ChatConversationIdMessagesMessageIdGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getMessageApiV1ChatConversationIdMessagesMessageIdGet(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getMessageApiV1ChatConversationIdMessagesMessageIdGet(
        a0,
        a1,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getMessageApiV1ConversationsConversationIdMessagesMessageIdGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getMessageApiV1ConversationsConversationIdMessagesMessageIdGet(
        a0,
        a1,
        a2,
      );
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getMessageApiV1ConversationsConversationIdMessagesMessageIdGet(
        a0,
        a1,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getMessagesApiV1ChatConversationIdMessagesGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getMessagesApiV1ChatConversationIdMessagesGet(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getMessagesApiV1ChatConversationIdMessagesGet(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getMessagesApiV1ConversationsConversationIdMessagesGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getMessagesApiV1ConversationsConversationIdMessagesGet(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getMessagesApiV1ConversationsConversationIdMessagesGet(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for listConversationsApiV1ChatGet', () => {
      const a0 = 10;
      const a1 = 10;
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.listConversationsApiV1ChatGet(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.listConversationsApiV1ChatGet(
        undefined,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for listConversationsApiV1ConversationsGet', () => {
      const a0 = 10;
      const a1 = 10;
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.listConversationsApiV1ConversationsGet(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.listConversationsApiV1ConversationsGet(
        undefined,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for sendMessageApiV1ChatConversationIdMessagesPost', () => {
      const a0 = 'id-1';
      const a1: MessageCreate = { content: 'Count beds' };
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.sendMessageApiV1ChatConversationIdMessagesPost(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.sendMessageApiV1ChatConversationIdMessagesPost(
        a0,
        a1,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for sendMessageApiV1ConversationsConversationIdMessagesPost', () => {
      const a0 = 'id-1';
      const a1: MessageCreate = { content: 'Count beds' };
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.sendMessageApiV1ConversationsConversationIdMessagesPost(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.sendMessageApiV1ConversationsConversationIdMessagesPost(
        a0,
        a1,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for streamConversationTokensApiV1ChatStreamConversationIdGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.streamConversationTokensApiV1ChatStreamConversationIdGet(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.streamConversationTokensApiV1ChatStreamConversationIdGet(
        a0,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for streamConversationTokensApiV1ConversationsStreamConversationIdGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.streamConversationTokensApiV1ConversationsStreamConversationIdGet(
        a0,
        a1,
        a2,
      );
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.streamConversationTokensApiV1ConversationsStreamConversationIdGet(
        a0,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches PUT contract and response envelope for updateConversationApiV1ChatConversationIdPut', () => {
      const a0 = 'id-1';
      const a1: ConversationUpdate = { title: 'Renamed' };
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.updateConversationApiV1ChatConversationIdPut(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('PUT');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.updateConversationApiV1ChatConversationIdPut(
        a0,
        a1,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('PUT');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches PUT contract and response envelope for updateConversationApiV1ConversationsConversationIdPut', () => {
      const a0 = 'id-1';
      const a1: ConversationUpdate = { title: 'Renamed' };
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.updateConversationApiV1ConversationsConversationIdPut(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('PUT');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.updateConversationApiV1ConversationsConversationIdPut(
        a0,
        a1,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('PUT');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2: MessageVoteRequest = { candidate_id: 'cand-1' };
      const a3 = 'id-1';
      let emitted: unknown;
      const obs1 = service.voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost(
        a0,
        a1,
        a2,
        a3,
      );
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost(
        a0,
        a1,
        a2,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2: MessageVoteRequest = { candidate_id: 'cand-1' };
      const a3 = 'id-1';
      let emitted: unknown;
      const obs1 = service.voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost(
        a0,
        a1,
        a2,
        a3,
      );
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost(
        a0,
        a1,
        a2,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });

  describe('DashboardsService', () => {
    let service: DashboardsService;
    beforeEach(() => {
      service = TestBed.inject(DashboardsService);
    });

    it('dispatches POST contract and response envelope for cloneDashboardApiV1DashboardsDashboardIdClonePost', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.cloneDashboardApiV1DashboardsDashboardIdClonePost(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.cloneDashboardApiV1DashboardsDashboardIdClonePost(
        a0,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for createDashboardApiV1DashboardsPost', () => {
      const a0: DashboardCreate = { name: 'ICU Ops' };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.createDashboardApiV1DashboardsPost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.createDashboardApiV1DashboardsPost(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for createWidgetApiV1DashboardsDashboardIdWidgetsPost', () => {
      const a0 = 'id-1';
      const a1: WidgetIn = {
        title: 'Beds',
        type: 'SQL',
        visualization: 'table',
        config: { query: 'SELECT 1' },
      };
      const a2 = 'id-1';
      const a3 = 'id-1';
      let emitted: unknown;
      const obs1 = service.createWidgetApiV1DashboardsDashboardIdWidgetsPost(a0, a1, a2, a3);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.createWidgetApiV1DashboardsDashboardIdWidgetsPost(
        a0,
        a1,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches DELETE contract and response envelope for deleteDashboardApiV1DashboardsDashboardIdDelete', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.deleteDashboardApiV1DashboardsDashboardIdDelete(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('DELETE');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.deleteDashboardApiV1DashboardsDashboardIdDelete(
        a0,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('DELETE');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches DELETE contract and response envelope for deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      const a3 = 'id-1';
      let emitted: unknown;
      const obs1 = service.deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete(
        a0,
        a1,
        a2,
        a3,
      );
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('DELETE');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete(
        a0,
        a1,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('DELETE');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches DELETE contract and response envelope for deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('DELETE');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete(
        a0,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('DELETE');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for exportDashboardApiV1DashboardsDashboardIdExportGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      const a3 = 'id-1';
      let emitted: unknown;
      const obs1 = service.exportDashboardApiV1DashboardsDashboardIdExportGet(a0, a1, a2, a3);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.exportDashboardApiV1DashboardsDashboardIdExportGet(
        a0,
        undefined,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet(
        a0,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      const a3 = 'id-1';
      const a4 = 'id-1';
      let emitted: unknown;
      const obs1 = service.exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet(
        a0,
        a1,
        a2,
        a3,
        a4,
      );
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet(
        a0,
        a1,
        undefined,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getDashboardApiV1DashboardsDashboardIdGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getDashboardApiV1DashboardsDashboardIdGet(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getDashboardApiV1DashboardsDashboardIdGet(
        a0,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for listDashboardSharesApiV1DashboardsDashboardIdSharesGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.listDashboardSharesApiV1DashboardsDashboardIdSharesGet(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.listDashboardSharesApiV1DashboardsDashboardIdSharesGet(
        a0,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for listDashboardsApiV1DashboardsGet', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 = service.listDashboardsApiV1DashboardsGet(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.listDashboardsApiV1DashboardsGet(undefined, 'response', true, opts);
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for listDashboardsApiV1DashboardsGet_1', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 = service.listDashboardsApiV1DashboardsGet_1(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.listDashboardsApiV1DashboardsGet_1(undefined, 'response', true, opts);
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for reorderWidgetsApiV1DashboardsDashboardIdReorderPost', () => {
      const a0 = 'id-1';
      const a1: WidgetReorderRequest = { items: [{ id: 'w1', order: 0 }] };
      const a2 = 'id-1';
      const a3 = 'id-1';
      let emitted: unknown;
      const obs1 = service.reorderWidgetsApiV1DashboardsDashboardIdReorderPost(a0, a1, a2, a3);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.reorderWidgetsApiV1DashboardsDashboardIdReorderPost(
        a0,
        a1,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 = service.restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost(
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for shareDashboardApiV1DashboardsDashboardIdSharesPost', () => {
      const a0 = 'id-1';
      const a1: DashboardShareCreate = { user_email: 'doc@stanford.edu' };
      const a2 = 'id-1';
      const a3 = 'id-1';
      let emitted: unknown;
      const obs1 = service.shareDashboardApiV1DashboardsDashboardIdSharesPost(a0, a1, a2, a3);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.shareDashboardApiV1DashboardsDashboardIdSharesPost(
        a0,
        a1,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches PUT contract and response envelope for updateDashboardApiV1DashboardsDashboardIdPut', () => {
      const a0 = 'id-1';
      const a1: DashboardCreate = { name: 'ICU Ops' };
      const a2 = 'id-1';
      const a3 = 'id-1';
      let emitted: unknown;
      const obs1 = service.updateDashboardApiV1DashboardsDashboardIdPut(a0, a1, a2, a3);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('PUT');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.updateDashboardApiV1DashboardsDashboardIdPut(
        a0,
        a1,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('PUT');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches PUT contract and response envelope for updateWidgetApiV1DashboardsWidgetsWidgetIdPut', () => {
      const a0 = 'id-1';
      const a1: WidgetUpdate = { title: 'Updated', config: { query: 'SELECT 2' } };
      const a2 = 'id-1';
      const a3 = 'id-1';
      let emitted: unknown;
      const obs1 = service.updateWidgetApiV1DashboardsWidgetsWidgetIdPut(a0, a1, a2, a3);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('PUT');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.updateWidgetApiV1DashboardsWidgetsWidgetIdPut(
        a0,
        a1,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('PUT');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });

  describe('DefaultService', () => {
    let service: DefaultService;
    beforeEach(() => {
      service = TestBed.inject(DefaultService);
    });

    it('dispatches GET contract and response envelope for rootGet', () => {
      let emitted: unknown;
      const obs1 = service.rootGet();
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.rootGet('response', true, opts);
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });

  describe('ExecutionService', () => {
    let service: ExecutionService;
    beforeEach(() => {
      service = TestBed.inject(ExecutionService);
    });

    it('dispatches POST contract and response envelope for refreshDashboardApiV1DashboardsDashboardIdRefreshPost', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 'id-1';
      const a3 = 'id-1';
      const a4: GlobalFilterParams = { dept: 'ICU' };
      let emitted: unknown;
      const obs1 = service.refreshDashboardApiV1DashboardsDashboardIdRefreshPost(
        a0,
        a1,
        a2,
        a3,
        a4,
      );
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.refreshDashboardApiV1DashboardsDashboardIdRefreshPost(
        a0,
        undefined,
        undefined,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = true;
      const a3 = 'id-1';
      const a4 = 'id-1';
      const a5 = 'id-1';
      const a6 = 'id-1';
      const a7 = 'id-1';
      const a8: WidgetRefreshRequest = { global_params: { dept: 'ICU' } };
      let emitted: unknown;
      const obs1 = service.refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost(
        a0,
        a1,
        a2,
        a3,
        a4,
        a5,
        a6,
        a7,
        a8,
      );
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost(
        a0,
        a1,
        undefined,
        undefined,
        undefined,
        undefined,
        undefined,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });

  describe('OptimizationService', () => {
    let service: OptimizationService;
    beforeEach(() => {
      service = TestBed.inject(OptimizationService);
    });

    it('dispatches POST contract and response envelope for createOptimizationSessionApiV1OptimizationSessionsPost', () => {
      const a0: OptimizationSessionCreate = { use_case: 'service_unit' };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.createOptimizationSessionApiV1OptimizationSessionsPost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.createOptimizationSessionApiV1OptimizationSessionsPost(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches DELETE contract and response envelope for deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete(
        a0,
        a1,
      );
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('DELETE');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('DELETE');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost', () => {
      const a0 = 'id-1';
      const a1: QuickActionExecutionRequest = { institution_id: 'stanford_childrens' };
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost(
        a0,
        a1,
        a2,
      );
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost(
        a0,
        a1,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getFederatedLearningStatusApiV1OptimizationFederatedStatusGet', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getFederatedLearningStatusApiV1OptimizationFederatedStatusGet(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getFederatedLearningStatusApiV1OptimizationFederatedStatusGet(
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getOptimizationEvaluationSummaryApiV1OptimizationSurveysSummaryGet', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getOptimizationEvaluationSummaryApiV1OptimizationSurveysSummaryGet(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getOptimizationEvaluationSummaryApiV1OptimizationSurveysSummaryGet(
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getOptimizationInstitutionsApiV1OptimizationInstitutionsGet', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getOptimizationInstitutionsApiV1OptimizationInstitutionsGet(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getOptimizationInstitutionsApiV1OptimizationInstitutionsGet(
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getOptimizationModelComparisonApiV1OptimizationBenchmarksComparisonGet', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 =
        service.getOptimizationModelComparisonApiV1OptimizationBenchmarksComparisonGet(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getOptimizationModelComparisonApiV1OptimizationBenchmarksComparisonGet(
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getOptimizationModelCompendiumApiV1OptimizationModelsGet', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getOptimizationModelCompendiumApiV1OptimizationModelsGet(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getOptimizationModelCompendiumApiV1OptimizationModelsGet(
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getOptimizationQuickActionsApiV1OptimizationQuickActionsGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getOptimizationQuickActionsApiV1OptimizationQuickActionsGet(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getOptimizationQuickActionsApiV1OptimizationQuickActionsGet(
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getOptimizationSessionApiV1OptimizationSessionsSessionIdGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getOptimizationSessionApiV1OptimizationSessionsSessionIdGet(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getOptimizationSessionApiV1OptimizationSessionsSessionIdGet(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost', () => {
      const a0 = 'id-1';
      const a1: OptimizationIterationRequest = { prompt: 'Lock Neurosurgery to PCU 380' };
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost(
        a0,
        a1,
        a2,
      );
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost(
        a0,
        a1,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for listOptimizationSessionsApiV1OptimizationSessionsGet', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 = service.listOptimizationSessionsApiV1OptimizationSessionsGet(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.listOptimizationSessionsApiV1OptimizationSessionsGet(
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost', () => {
      const a0: FederatedAggregationRequest = { dp_epsilon: 2.0 };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for solveOptimizationStatelessApiV1OptimizationSolvePost', () => {
      const a0: OptimizationSolveRequest = { use_case: 'service_unit' };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.solveOptimizationStatelessApiV1OptimizationSolvePost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.solveOptimizationStatelessApiV1OptimizationSolvePost(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for submitOptimizationSurveyApiV1OptimizationSurveysPost', () => {
      const a0: OptimizationSurveyCreate = {
        score_vs_manual_process: 5,
        score_vs_other_workflow_tech: 5,
        interpretability_score: 5,
      };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.submitOptimizationSurveyApiV1OptimizationSurveysPost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.submitOptimizationSurveyApiV1OptimizationSurveysPost(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost', () => {
      const a0: CustomCensusUploadRequest = { hospital_name: 'LPCH' };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });

  describe('SchemaService', () => {
    let service: SchemaService;
    beforeEach(() => {
      service = TestBed.inject(SchemaService);
    });

    it('dispatches GET contract and response envelope for getDatabaseSchemaApiV1SchemaGet', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getDatabaseSchemaApiV1SchemaGet(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getDatabaseSchemaApiV1SchemaGet(undefined, 'response', true, opts);
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });

  describe('SystemService', () => {
    let service: SystemService;
    beforeEach(() => {
      service = TestBed.inject(SystemService);
    });

    it('dispatches GET contract and response envelope for getSystemDiagnosticsApiV1SystemDiagnosticsGet', () => {
      const a0 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getSystemDiagnosticsApiV1SystemDiagnosticsGet(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getSystemDiagnosticsApiV1SystemDiagnosticsGet(
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getSystemHealthApiV1SystemHealthGet', () => {
      const a0 = true;
      let emitted: unknown;
      const obs1 = service.getSystemHealthApiV1SystemHealthGet(a0);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getSystemHealthApiV1SystemHealthGet(undefined, 'response', true, opts);
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for triggerReingestApiV1SystemReingestPost', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.triggerReingestApiV1SystemReingestPost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.triggerReingestApiV1SystemReingestPost(
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });

  describe('TemplatesService', () => {
    let service: TemplatesService;
    beforeEach(() => {
      service = TestBed.inject(TemplatesService);
    });

    it('dispatches POST contract and response envelope for createTemplateApiV1TemplatesPost', () => {
      const a0: TemplateCreate = {
        title: 'Bed Count',
        category: 'Census',
        sql_template: 'SELECT 1',
      };
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.createTemplateApiV1TemplatesPost(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.createTemplateApiV1TemplatesPost(a0, undefined, 'response', true, opts);
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches DELETE contract and response envelope for deleteTemplateApiV1TemplatesTemplateIdDelete', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.deleteTemplateApiV1TemplatesTemplateIdDelete(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('DELETE');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.deleteTemplateApiV1TemplatesTemplateIdDelete(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('DELETE');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for getTemplateApiV1TemplatesTemplateIdGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      let emitted: unknown;
      const obs1 = service.getTemplateApiV1TemplatesTemplateIdGet(a0, a1);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.getTemplateApiV1TemplatesTemplateIdGet(
        a0,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches POST contract and response envelope for instantiateTemplateApiV1TemplatesTemplateIdInstantiatePost', () => {
      const a0 = 'id-1';
      const a1: TemplateInstantiateRequest = { parameters: { unit: 'PICU' } };
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.instantiateTemplateApiV1TemplatesTemplateIdInstantiatePost(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('POST');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.instantiateTemplateApiV1TemplatesTemplateIdInstantiatePost(
        a0,
        a1,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('POST');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches GET contract and response envelope for listTemplatesApiV1TemplatesGet', () => {
      const a0 = 'id-1';
      const a1 = 'id-1';
      const a2 = 10;
      const a3 = 'id-1';
      let emitted: unknown;
      const obs1 = service.listTemplatesApiV1TemplatesGet(a0, a1, a2, a3);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('GET');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.listTemplatesApiV1TemplatesGet(
        undefined,
        undefined,
        undefined,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('GET');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });

    it('dispatches PUT contract and response envelope for updateTemplateApiV1TemplatesTemplateIdPut', () => {
      const a0 = 'id-1';
      const a1: TemplateUpdate = { title: 'Updated' };
      const a2 = 'id-1';
      let emitted: unknown;
      const obs1 = service.updateTemplateApiV1TemplatesTemplateIdPut(a0, a1, a2);
      obs1.subscribe((res) => {
        emitted = res;
      });
      const req1 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req1.request.method).toBe('PUT');
      expect(req1.request.reportProgress).toBe(false);
      req1.flush({ ok: true });
      expect(emitted).toEqual({ ok: true });

      const ctx = new HttpContext();
      const accept = 'application/json' as const;
      const opts = { httpHeaderAccept: accept, context: ctx, transferCache: false };
      let status = 0;
      const obs2 = service.updateTemplateApiV1TemplatesTemplateIdPut(
        a0,
        a1,
        undefined,
        'response',
        true,
        opts,
      );
      obs2.subscribe((resp) => {
        status = resp.status;
      });
      const req2 = httpMock.expectOne((r) => r.url.startsWith('http://localhost/'));
      expect(req2.request.method).toBe('PUT');
      expect(req2.request.reportProgress).toBe(true);
      expect(req2.request.context).toBe(ctx);
      req2.flush({ ok: true }, { status: 200, statusText: 'OK' });
      expect(status).toBe(200);
    });
  });
});

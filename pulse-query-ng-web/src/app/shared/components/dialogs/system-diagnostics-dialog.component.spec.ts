/**
 * @fileoverview Unit tests for SystemDiagnosticsDialogComponent.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { of, Subject, throwError } from 'rxjs';
import { MatDialogRef } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { SystemDiagnosticsDialogComponent } from './system-diagnostics-dialog.component';
import {
  ConnectionStatusService,
  SystemHealthResponse,
  SystemDiagnosticsResponse,
  ReingestResponse,
} from '../../../core/health/connection-status.service';

describe('SystemDiagnosticsDialogComponent', () => {
  let fixture: ComponentFixture<SystemDiagnosticsDialogComponent>;
  let component: SystemDiagnosticsDialogComponent;
  let mockSnackBar: { open: ReturnType<typeof vi.fn> };
  let mockDialogRef: { close: ReturnType<typeof vi.fn> };

  const mockHealthData: SystemHealthResponse = {
    overall_status: 'degraded',
    timestamp: '2026-09-06T00:00:00Z',
    postgres: {
      status: 'connected',
      latency_ms: 2.1,
      details: 'OK',
      error: null,
    },
    duckdb: {
      status: 'ready',
      path: 'data.duckdb',
      tables: { hospital_data: 1200 },
      total_tables: 1,
      error: null,
    },
    data: {
      has_default_data: false,
      fallback_generated: true,
      missing_files: ['hospital_data.csv'],
      row_counts: { hospital_data: 1000 },
    },
    templates: {
      templates_loaded: 5,
      has_templates: true,
      missing_file: false,
    },
    llm: {
      providers_count: 0,
      mock_mode: true,
      models: [],
    },
    warnings: [
      {
        code: 'MISSING_DATA',
        message: 'Sample data active',
        severity: 'warning',
        remediation: 'Ingest data',
        timestamp: '2026-09-06T00:00:00Z',
      },
    ],
  };

  const mockDiagnosticsResponse: SystemDiagnosticsResponse = {
    health: mockHealthData,
    environment_checks: {},
    troubleshooting_guides: [
      {
        title: 'Start Postgres',
        command: 'docker compose up -d postgres',
        description: 'Starts DB container',
      },
    ],
  };

  const mockService = {
    healthData: signal<SystemHealthResponse | null>(mockHealthData),
    overallStatus: signal<'healthy' | 'degraded' | 'critical' | 'unreachable'>('degraded'),
    activeWarnings: signal(mockHealthData.warnings),
    checkHealth: vi.fn().mockReturnValue(of(mockHealthData)),
    getDiagnostics: vi.fn().mockReturnValue(of(mockDiagnosticsResponse)),
    triggerReingest: vi
      .fn()
      .mockReturnValue(of({ success: true, message: 'Ingested', tables: {} } as ReingestResponse)),
  };

  beforeEach(async () => {
    mockSnackBar = { open: vi.fn() };
    mockDialogRef = { close: vi.fn() };
    mockService.healthData.set(mockHealthData);
    mockService.overallStatus.set('degraded');
    mockService.activeWarnings.set(mockHealthData.warnings);
    mockService.checkHealth.mockReset().mockReturnValue(of(mockHealthData));
    mockService.getDiagnostics.mockReset().mockReturnValue(of(mockDiagnosticsResponse));
    mockService.triggerReingest
      .mockReset()
      .mockReturnValue(of({ success: true, message: 'Ingested', tables: {} } as ReingestResponse));

    await TestBed.configureTestingModule({
      imports: [SystemDiagnosticsDialogComponent],
      providers: [
        { provide: ConnectionStatusService, useValue: mockService },
        { provide: MatDialogRef, useValue: mockDialogRef },
        { provide: MatSnackBar, useValue: mockSnackBar },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(SystemDiagnosticsDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should initialize and load troubleshooting guides', () => {
    expect(mockService.getDiagnostics).toHaveBeenCalled();
    expect(component.troubleshootingGuides().length).toBe(1);
    expect(component.pgStatus()).toBe('connected');
    expect(component.duckStatus()).toBe('ready');
    expect(component.hasDefaultData()).toBe(false);
    expect(component.isMockLlm()).toBe(true);
  });

  it('should refresh health status on demand', () => {
    component.refresh();
    expect(mockService.checkHealth).toHaveBeenCalled();
    expect(mockSnackBar.open).toHaveBeenCalledWith('Health status refreshed.', 'Dismiss', {
      duration: 2500,
    });
  });

  it('should handle reingest success', () => {
    component.reingestData();
    expect(mockService.triggerReingest).toHaveBeenCalled();
    expect(mockSnackBar.open).toHaveBeenCalledWith('Ingested', 'OK', { duration: 3000 });
  });

  it('should handle reingest error', () => {
    mockService.triggerReingest.mockReturnValueOnce(throwError(() => new Error('Failed')));
    component.reingestData();
    expect(mockSnackBar.open).toHaveBeenCalledWith('Dataset re-ingestion failed.', 'Dismiss', {
      duration: 3000,
    });
  });

  it('should copy command to clipboard', () => {
    const writeTextMock = vi.fn().mockResolvedValue(undefined);
    Object.defineProperty(navigator, 'clipboard', {
      value: {
        writeText: writeTextMock,
      },
      configurable: true,
    });

    component.copyCommand('docker compose up -d');
    expect(writeTextMock).toHaveBeenCalledWith('docker compose up -d');
  });

  it('should evaluate status descriptions correctly for all states', () => {
    mockService.overallStatus.set('healthy');
    expect(component.getStatusDescription()).toContain('operational');

    mockService.overallStatus.set('degraded');
    expect(component.getStatusDescription()).toContain('non-fatal warnings');

    mockService.overallStatus.set('unreachable');
    expect(component.getStatusDescription()).toContain('not responding');

    mockService.overallStatus.set('critical');
    expect(component.getStatusDescription()).toContain('Critical database');
  });

  it('should test status helpers with null and present health values', () => {
    expect(component.pgStatus()).toBe('connected');
    expect(component.duckStatus()).toBe('ready');
    expect(component.hasDefaultData()).toBe(false);
    expect(component.isMockLlm()).toBe(true);

    const partialHealth: SystemHealthResponse = {
      ...mockHealthData,
      data: { ...mockHealthData.data, has_default_data: false },
      llm: { ...mockHealthData.llm, mock_mode: false },
    };
    Reflect.set(partialHealth, 'postgres', null);
    Reflect.set(partialHealth, 'duckdb', null);
    mockService.healthData.set(partialHealth);
    expect(component.pgStatus()).toBe('unknown');
    expect(component.duckStatus()).toBe('unknown');
    expect(component.hasDefaultData()).toBe(false);
    expect(component.isMockLlm()).toBe(false);

    mockService.healthData.set(null);
    expect(component.pgStatus()).toBe('unknown');
    expect(component.duckStatus()).toBe('unknown');
    expect(component.hasDefaultData()).toBe(true);
    expect(component.isMockLlm()).toBe(true);
  });

  it('should handle fetchDiagnostics with no troubleshooting guides', () => {
    mockService.getDiagnostics.mockReturnValueOnce(of({}));
    component.fetchDiagnostics();
    expect(mockService.getDiagnostics).toHaveBeenCalled();
    expect(component.troubleshootingGuides()).toEqual([]);
  });

  it('should handle reingest success with empty message fallback', () => {
    mockService.triggerReingest.mockReturnValueOnce(of({ message: '' }));
    component.reingestData();
    expect(mockSnackBar.open).toHaveBeenCalledWith('Dataset re-ingestion completed.', 'OK', {
      duration: 3000,
    });
  });

  it('should handle clipboard copy callback', async () => {
    const writeTextMock = vi.fn().mockResolvedValue(undefined);
    Object.defineProperty(navigator, 'clipboard', {
      value: { writeText: writeTextMock },
      configurable: true,
    });
    component.copyCommand('test-cmd');
    await Promise.resolve();
    expect(mockSnackBar.open).toHaveBeenCalledWith('Command copied to clipboard!', undefined, {
      duration: 2000,
    });

    // When clipboard is undefined
    Object.defineProperty(navigator, 'clipboard', { value: undefined, configurable: true });
    component.copyCommand('no-clipboard-cmd');
  });

  it('should click refresh button in DOM, render spinner while refreshing, and render all banner states', () => {
    const rootEl = fixture.nativeElement as HTMLElement;
    const health$ = new Subject<SystemHealthResponse>();
    mockService.checkHealth.mockReturnValueOnce(health$);

    const refreshBtn = rootEl.querySelector<HTMLButtonElement>('.status-banner button');
    expect(refreshBtn).toBeTruthy();
    expect(rootEl.querySelector('.status-banner mat-spinner')).toBeNull();

    refreshBtn?.click();
    fixture.detectChanges();
    expect(component.isRefreshing()).toBe(true);
    expect(rootEl.querySelector('.status-banner mat-spinner')).toBeTruthy();

    health$.next(mockHealthData);
    health$.complete();
    fixture.detectChanges();
    expect(component.isRefreshing()).toBe(false);
    expect(rootEl.querySelector('.status-banner mat-spinner')).toBeNull();

    mockService.overallStatus.set('healthy');
    fixture.detectChanges();
    expect(rootEl.querySelector('.banner-healthy')).toBeTruthy();

    mockService.overallStatus.set('critical');
    fixture.detectChanges();
    expect(rootEl.querySelector('.banner-critical')).toBeTruthy();

    mockService.overallStatus.set('unreachable');
    fixture.detectChanges();
    expect(rootEl.querySelector('.banner-critical')).toBeTruthy();
  });

  it('should render PostgreSQL and DuckDB latency and error branches and Cloud LLM mode in DOM', () => {
    const rootEl = fixture.nativeElement as HTMLElement;
    expect(rootEl.textContent).toContain('2.1 ms');
    expect(rootEl.textContent).toContain('Mock AI Mode');
    expect(rootEl.querySelector('.info-msg')).toBeTruthy();

    mockService.healthData.set({
      ...mockHealthData,
      postgres: {
        status: 'disconnected',
        latency_ms: null,
        details: 'Down',
        error: 'PG connection refused',
      },
      duckdb: {
        status: 'error',
        path: 'data.duckdb',
        tables: {},
        total_tables: 0,
        error: 'DuckDB file locked',
      },
      data: {
        has_default_data: true,
        fallback_generated: false,
        missing_files: [],
        row_counts: { hospital_data: 1200 },
      },
      llm: {
        providers_count: 2,
        mock_mode: false,
        models: ['gemini-2.5-pro'],
      },
    });
    fixture.detectChanges();

    expect(rootEl.textContent).not.toContain('2.1 ms');
    expect(rootEl.textContent).toContain('PG connection refused');
    expect(rootEl.textContent).toContain('DuckDB file locked');
    expect(rootEl.textContent).toContain('Default CSV Loaded');
    expect(rootEl.textContent).toContain('Cloud LLM Ready');
    expect(rootEl.querySelector('.info-msg')).toBeNull();
  });

  it('should click reingestData button in DOM and display Ingesting state while pending', () => {
    const rootEl = fixture.nativeElement as HTMLElement;
    const reingest$ = new Subject<ReingestResponse>();
    mockService.triggerReingest.mockReturnValueOnce(reingest$);

    const cards = rootEl.querySelectorAll('.subsystem-card');
    const reingestBtn = cards[2]?.querySelector<HTMLButtonElement>('button');
    expect(reingestBtn).toBeTruthy();
    expect(reingestBtn?.textContent).toContain('Reload CSVs');

    reingestBtn?.click();
    fixture.detectChanges();
    expect(component.isReingesting()).toBe(true);
    expect(reingestBtn?.textContent).toContain('Ingesting...');

    reingest$.next({ success: true, message: 'Reingested OK', tables: {} });
    reingest$.complete();
    fixture.detectChanges();
    expect(component.isReingesting()).toBe(false);
    expect(reingestBtn?.textContent).toContain('Reload CSVs');
  });

  it('should render warnings with truthy and falsy remediation as well as empty warnings list', () => {
    const rootEl = fixture.nativeElement as HTMLElement;
    mockService.activeWarnings.set([
      {
        code: 'WARN_WITH_REM',
        message: 'Needs action',
        severity: 'warning',
        remediation: 'Run migration',
        timestamp: '2026-09-06T00:00:00Z',
      },
      {
        code: 'WARN_NO_REM',
        message: 'Informational warning',
        severity: 'warning',
        remediation: '',
        timestamp: '2026-09-06T00:00:00Z',
      },
    ]);
    fixture.detectChanges();

    expect(rootEl.querySelectorAll('.warning-item').length).toBe(2);
    expect(rootEl.querySelectorAll('.remediation').length).toBe(1);
    expect(rootEl.querySelector('.remediation')?.textContent).toContain('Run migration');

    mockService.activeWarnings.set([]);
    fixture.detectChanges();
    expect(rootEl.querySelector('.warning-list')).toBeNull();
  });

  it('should render troubleshooting steps with truthy and empty commands and click copy button', () => {
    const writeTextMock = vi.fn().mockResolvedValue(undefined);
    Object.defineProperty(navigator, 'clipboard', {
      value: { writeText: writeTextMock },
      configurable: true,
    });

    component.troubleshootingGuides.set([
      {
        title: 'Start Postgres',
        command: 'docker compose up -d postgres',
        description: 'Starts DB container',
      },
      {
        title: 'Inspect Network',
        command: '',
        description: 'Verify local port availability',
      },
    ]);
    fixture.detectChanges();

    const rootEl = fixture.nativeElement as HTMLElement;
    const guideItems = rootEl.querySelectorAll('.guide-item');
    expect(guideItems.length).toBe(2);
    expect(rootEl.querySelectorAll('.command-box').length).toBe(1);

    const copyBtn = guideItems[0]?.querySelector<HTMLButtonElement>('button');
    expect(copyBtn).toBeTruthy();
    expect(guideItems[1]?.querySelector('button')).toBeNull();

    copyBtn?.click();
    expect(writeTextMock).toHaveBeenCalledWith('docker compose up -d postgres');
  });
});

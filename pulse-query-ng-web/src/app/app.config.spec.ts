/**
 * @fileoverview Unit tests for Application Configuration.
 * Verifies that critical providers (API, Auth, Error Handling) are correctly registered.
 */

import { TestBed } from '@angular/core/testing';
import {
  appConfig,
  initializeAuth,
  apiConfigFactory,
  createLocalizedPaginatorIntl,
} from './app.config';
import { BASE_PATH, Configuration } from './api-client';
import { environment } from '../environments/environment';
import { AuthService } from './core/auth/auth.service';
import { ApplicationInitStatus, ErrorHandler } from '@angular/core';
import { TitleStrategy } from '@angular/router';
import { MatPaginatorIntl } from '@angular/material/paginator';
import { GlobalErrorHandler } from './core/error/global-error.handler';
import { A11yTitleStrategy } from './core/accessibility/a11y-title-strategy';
import { vi } from 'vitest';

describe('AppConfig', () => {
  /**
   * Mock AuthService to verify APP_INITIALIZER integration.
   */
  let mockAuthService: { initialize: ReturnType<typeof vi.fn<() => Promise<void>>> };

  beforeEach(() => {
    mockAuthService = {
      initialize: vi.fn<() => Promise<void>>().mockResolvedValue(undefined),
    };

    TestBed.configureTestingModule({
      providers: [...appConfig.providers, { provide: AuthService, useValue: mockAuthService }],
    });
  });

  it('should provide the correct BASE_PATH and TitleStrategy from appConfig', () => {
    const expectedUrl = environment.apiUrl;
    const basePath = TestBed.inject(BASE_PATH);
    expect(basePath).toBe(expectedUrl);

    const titleStrategy = TestBed.inject(TitleStrategy);
    expect(titleStrategy).toBeInstanceOf(A11yTitleStrategy);

    const paginatorIntl = TestBed.inject(MatPaginatorIntl);
    expect(paginatorIntl.itemsPerPageLabel).toBe('Items per page:');
  });

  it('should provide a configured API Configuration class via factory', () => {
    // Test the factory function directly
    const configInstance = apiConfigFactory();
    expect(configInstance).toBeInstanceOf(Configuration);
    expect(configInstance.basePath).toBe(environment.apiUrl);
    expect(configInstance.withCredentials).toBe(true);

    // Test the injected instance via Module
    const injectedConfig = TestBed.inject(Configuration);
    expect(injectedConfig).toBeInstanceOf(Configuration);
    expect(injectedConfig.basePath).toBe(environment.apiUrl);
  });

  it('should register GlobalErrorHandler', () => {
    const handler = TestBed.inject(ErrorHandler);
    expect(handler).toBeInstanceOf(GlobalErrorHandler);
  });

  it('should execute Auth initialization via provideAppInitializer', async () => {
    const initStatus = TestBed.inject(ApplicationInitStatus);
    await initStatus.donePromise;
    expect(mockAuthService.initialize).toHaveBeenCalled();

    const initFn = initializeAuth(mockAuthService);
    await initFn();
    expect(mockAuthService.initialize).toHaveBeenCalledTimes(2);
  });

  it('should include BASE_PATH provider in appConfig', () => {
    const hasBasePath = appConfig.providers.some(
      (provider) =>
        typeof provider === 'object' &&
        provider !== null &&
        'provide' in provider &&
        provider.provide === BASE_PATH,
    );
    expect(hasBasePath).toBe(true);
  });

  it('should create localized MatPaginatorIntl with range formatting', () => {
    const intl = createLocalizedPaginatorIntl();
    expect(intl.itemsPerPageLabel).toBe('Items per page:');
    expect(intl.getRangeLabel(0, 10, 0)).toBe('0 of 0');
    expect(intl.getRangeLabel(0, 0, 10)).toBe('0 of 10');
    expect(intl.getRangeLabel(0, 10, 25)).toBe('1 – 10 of 25');
    expect(intl.getRangeLabel(2, 10, 25)).toBe('21 – 25 of 25');
    expect(intl.getRangeLabel(3, 10, 25)).toBe('31 – 40 of 25');
  });
});

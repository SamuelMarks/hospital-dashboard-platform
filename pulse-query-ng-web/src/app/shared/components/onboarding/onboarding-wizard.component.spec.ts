/**
 * @fileoverview Unit tests for OnboardingWizardComponent.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideRouter, Router } from '@angular/router';
import { PLATFORM_ID, signal } from '@angular/core';
import { vi } from 'vitest';
import { OnboardingWizardComponent } from './onboarding-wizard.component';
import { OnboardingService, ONBOARDING_STEPS } from './onboarding.service';

describe('OnboardingWizardComponent', () => {
  let component: OnboardingWizardComponent;
  let fixture: ComponentFixture<OnboardingWizardComponent>;
  let hostEl: HTMLElement;
  let router: Router;

  const currentStepIndexSig = signal(0);
  const hasNextSig = signal(true);
  const hasPrevSig = signal(false);
  const progressSig = signal(20);
  const totalStepsSig = signal(ONBOARDING_STEPS.length);
  const currentStepSig = signal(ONBOARDING_STEPS[0]);

  const mockOnboarding = {
    isVisible: signal(true),
    isComplete: signal(false),
    currentStepIndex: currentStepIndexSig,
    currentStep: currentStepSig,
    totalSteps: totalStepsSig,
    hasNext: hasNextSig,
    hasPrev: hasPrevSig,
    progress: progressSig,
    next: vi.fn(),
    prev: vi.fn(),
    skip: vi.fn(),
    complete: vi.fn(),
    start: vi.fn(),
    goToStep: vi.fn(),
    reset: vi.fn(),
  };

  beforeEach(async () => {
    currentStepIndexSig.set(0);
    currentStepSig.set(ONBOARDING_STEPS[0]);
    hasPrevSig.set(false);
    hasNextSig.set(true);
    progressSig.set(20);
    vi.clearAllMocks();

    await TestBed.configureTestingModule({
      imports: [OnboardingWizardComponent],
      providers: [
        { provide: OnboardingService, useValue: mockOnboarding },
        { provide: PLATFORM_ID, useValue: 'browser' },
        provideRouter([]),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(OnboardingWizardComponent);
    component = fixture.componentInstance;
    hostEl = fixture.nativeElement as HTMLElement;
    router = TestBed.inject(Router);
    fixture.detectChanges();
  });

  it('should instantiate with new', () => {
    const inst = TestBed.runInInjectionContext(() => new OnboardingWizardComponent());
    expect(inst).toBeInstanceOf(OnboardingWizardComponent);
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render the wizard card', () => {
    expect(hostEl.querySelector('[data-testid="onboarding-wizard"]')).toBeTruthy();
  });

  it('should display the current step title', () => {
    const title = hostEl.querySelector('.step-title');
    expect(title?.textContent?.trim()).toBe(ONBOARDING_STEPS[0]?.title);
  });

  it('should display the current step description', () => {
    const desc = hostEl.querySelector('.step-description');
    expect(desc?.textContent?.trim()).toBe(ONBOARDING_STEPS[0]?.description);
  });

  it('should display the step counter', () => {
    const counter = hostEl.querySelector('.step-counter');
    expect(counter?.textContent).toContain('1');
    expect(counter?.textContent).toContain(ONBOARDING_STEPS.length.toString());
  });

  it('should render one dot per step', () => {
    const dots = hostEl.querySelectorAll('.dot');
    expect(dots.length).toBe(ONBOARDING_STEPS.length);
  });

  it('should mark the active dot', () => {
    expect(hostEl.querySelector('.dot.active')).toBeTruthy();
  });

  it('should call onboarding.next() when Next button clicked', () => {
    (hostEl.querySelector('[data-testid="next-button"]') as HTMLButtonElement | null)?.click();
    expect(mockOnboarding.next).toHaveBeenCalledTimes(1);
  });

  it('should call onboarding.prev() when Back button clicked', () => {
    hasPrevSig.set(true);
    fixture.detectChanges();
    (hostEl.querySelector('[data-testid="prev-button"]') as HTMLButtonElement | null)?.click();
    expect(mockOnboarding.prev).toHaveBeenCalledTimes(1);
  });

  it('should disable Back button on first step', () => {
    hasPrevSig.set(false);
    fixture.detectChanges();
    const btn = hostEl.querySelector('[data-testid="prev-button"]') as HTMLButtonElement | null;
    expect(btn?.disabled).toBe(true);
  });

  it('should call onboarding.skip() when skip button clicked', () => {
    (hostEl.querySelector('[data-testid="skip-button"]') as HTMLButtonElement | null)?.click();
    expect(mockOnboarding.skip).toHaveBeenCalledTimes(1);
  });

  it('should call onboarding.goToStep(1) when dot 1 is clicked', () => {
    (hostEl.querySelector('[data-testid="step-dot-1"]') as HTMLElement | null)?.click();
    expect(mockOnboarding.goToStep).toHaveBeenCalledWith(1);
  });

  it('should show "Get Started" on last step', () => {
    hasNextSig.set(false);
    fixture.detectChanges();
    const btn = hostEl.querySelector('[data-testid="next-button"]');
    expect(btn?.textContent).toContain('Get Started');
  });

  it('should show "Next" when not on last step', () => {
    hasNextSig.set(true);
    fixture.detectChanges();
    const btn = hostEl.querySelector('[data-testid="next-button"]');
    expect(btn?.textContent).toContain('Next');
  });

  it('should show action button for a step with actionLabel and actionRoute', () => {
    const stepWithAction = ONBOARDING_STEPS.find((s) => s.actionLabel && s.actionRoute);
    if (stepWithAction) {
      currentStepSig.set(stepWithAction);
      fixture.detectChanges();
      const btn = hostEl.querySelector('[data-testid="action-button"]');
      expect(btn).toBeTruthy();
      expect(btn?.textContent?.trim()).toBe(stepWithAction.actionLabel);
    }
  });

  it('should not show action button for a step without actionLabel', () => {
    const stepWithoutAction = ONBOARDING_STEPS.find((s) => !s.actionLabel);
    if (stepWithoutAction) {
      currentStepSig.set(stepWithoutAction);
      fixture.detectChanges();
      expect(hostEl.querySelector('[data-testid="action-button"]')).toBeNull();
    }
  });

  it('clicking action-button in DOM calls complete() and navigates to actionRoute', async () => {
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const stepWithAction = ONBOARDING_STEPS.find((s) => s.actionLabel && s.actionRoute);
    if (!stepWithAction) {
      throw new Error('Missing step with actionLabel and actionRoute');
    }
    currentStepSig.set(stepWithAction);
    fixture.detectChanges();

    const actionBtn = hostEl.querySelector(
      '[data-testid="action-button"]',
    ) as HTMLButtonElement | null;
    expect(actionBtn).toBeTruthy();
    actionBtn?.click();
    await fixture.whenStable();

    expect(mockOnboarding.complete).toHaveBeenCalledTimes(1);
    expect(navigateSpy).toHaveBeenCalledWith([stepWithAction.actionRoute]);
  });

  it('navigateToAction() does nothing when no actionRoute', () => {
    const stepWithLabel = ONBOARDING_STEPS.find((s) => s.actionLabel) ?? ONBOARDING_STEPS[0];
    if (stepWithLabel) {
      currentStepSig.set({ ...stepWithLabel, actionRoute: undefined });
    }
    fixture.detectChanges();
    expect(hostEl.querySelector('[data-testid="action-button"]')).toBeNull();
    component.navigateToAction();
    expect(mockOnboarding.complete).not.toHaveBeenCalled();
  });

  it('should call skip() on overlay escape output and keydown.escape event', () => {
    const overlayDebug = fixture.debugElement.query(By.css('.overlay'));
    expect(overlayDebug).toBeTruthy();

    overlayDebug.triggerEventHandler('escape', undefined);
    expect(mockOnboarding.skip).toHaveBeenCalledTimes(1);

    const overlayEl = overlayDebug.nativeElement as HTMLElement;
    overlayEl.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    expect(mockOnboarding.skip).toHaveBeenCalledTimes(3);
  });

  it('should have role="dialog" on overlay', () => {
    expect(hostEl.querySelector('.overlay')?.getAttribute('role')).toBe('dialog');
  });

  it('should have aria-modal="true" on overlay', () => {
    expect(hostEl.querySelector('.overlay')?.getAttribute('aria-modal')).toBe('true');
  });

  it('should have aria-label on skip button', () => {
    const btn = hostEl.querySelector('[data-testid="skip-button"]');
    expect(btn?.getAttribute('aria-label')).toBe('Skip onboarding');
  });

  it('steps property equals ONBOARDING_STEPS', () => {
    expect(component.steps).toBe(ONBOARDING_STEPS);
  });

  it('should dismiss wizard when clicking overlay backdrop but not when clicking inside card', () => {
    const overlay = hostEl.querySelector('.overlay') as HTMLElement;
    const card = hostEl.querySelector('.wizard-card') as HTMLElement;

    const cardClick = new MouseEvent('click', { bubbles: true });
    Object.defineProperty(cardClick, 'target', { value: card });
    Object.defineProperty(cardClick, 'currentTarget', { value: overlay });
    component.onOverlayClick(cardClick);
    expect(mockOnboarding.skip).not.toHaveBeenCalled();

    const backdropClick = new MouseEvent('click', { bubbles: true });
    Object.defineProperty(backdropClick, 'target', { value: overlay });
    Object.defineProperty(backdropClick, 'currentTarget', { value: overlay });
    component.onOverlayClick(backdropClick);
    expect(mockOnboarding.skip).toHaveBeenCalledTimes(1);
  });
});

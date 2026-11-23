/**
 * @fileoverview Onboarding Service.
 * Manages the onboarding wizard state and completion tracking.
 * Persists completion status to safeStorage so the wizard only shows once.
 */

import { safeStorage } from '../../../core/storage.utils';

import { Service, inject, PLATFORM_ID, signal, computed, Signal, DestroyRef } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';

/** Storage key for onboarding completion flag. */
const STORAGE_KEY = 'pulse_onboarding_complete';

/** Storage key for tracking which steps have been seen. */
const STEPS_KEY = 'pulse_onboarding_steps_seen';

/**
 * Onboarding step definition.
 */
export interface OnboardingStep {
  /** Unique step identifier. */
  id: string;
  /** Step title. */
  title: string;
  /** Step description. */
  description: string;
  /** Material icon name for the step. */
  icon: string;
  /** Optional action label for a CTA button. */
  actionLabel?: string;
  /** Optional route to navigate to when action is triggered. */
  actionRoute?: string;
}

/** All onboarding steps in order. */
export const ONBOARDING_STEPS: [OnboardingStep, ...OnboardingStep[]] = [
  {
    id: 'welcome',
    title: $localize`:@@msg_welcome_to_pulse_query_0e9463:Welcome to Pulse Query`,
    description: $localize`:@@msg_your_hospital_analytics_platform_for_0f9f97:Your hospital analytics platform for real-time operational insights, capacity planning, and AI-assisted data exploration.`,
    icon: 'local_hospital',
  },
  {
    id: 'dashboards',
    title: $localize`:@@msg_dynamic_dashboards_3edcda:Dynamic Dashboards`,
    description: $localize`:@@msg_build_responsive_dashboards_with_drag_c1ab27:Build responsive dashboards with drag-and-drop widgets. Each widget can display SQL query results, charts, metrics, or external data.`,
    icon: 'dashboard',
    actionLabel: $localize`:@@msg_create_dashboard_4d195f:Create Dashboard`,
    actionRoute: '/',
  },
  {
    id: 'ai-assistant',
    title: $localize`:@@msg_ai_assistant_470052:AI Assistant`,
    description: $localize`:@@msg_ask_questions_in_plain_english_08e99e:Ask questions in plain English and let the AI generate SQL queries for you. Compare multiple model outputs and select the best one.`,
    icon: 'smart_toy',
    actionLabel: $localize`:@@msg_try_ask_ai_a0c232:Try Ask AI`,
    actionRoute: '/chat',
  },
  {
    id: 'simulation',
    title: $localize`:@@msg_simulation_optimization_b41b41:Simulation & Optimization`,
    description: $localize`:@@msg_run_what_if_scenarios_to_256075:Run what-if scenarios to optimize bed allocation, staffing levels, and resource distribution using mathematical solvers.`,
    icon: 'science',
    actionLabel: $localize`:@@msg_open_optimization_34a86b:Open Optimization`,
    actionRoute: '/optimization',
  },
  {
    id: 'shortcuts',
    title: $localize`:@@msg_keyboard_shortcuts_a9eacd:Keyboard Shortcuts`,
    description: $localize`:@@msg_power_users_can_navigate_quickly_4723c6:Power users can navigate quickly with keyboard shortcuts. Press ? at any time to see all available shortcuts.`,
    icon: 'keyboard',
  },
];

/**
 * Onboarding Service.
 *
 * Controls the onboarding wizard lifecycle:
 * - Shows the wizard to new users on first visit
 * - Tracks which steps have been completed
 * - Persists completion state across sessions
 */
@Service()
export class OnboardingService {
  /** Injected PLATFORM_ID. */ private readonly platformId = inject(PLATFORM_ID);
  /** Destroy reference for cancelling pending onboarding timers on teardown. */
  private readonly destroyRef = inject(DestroyRef);
  /** Active onboarding visibility timer handle, if scheduled. */
  private showTimerId: ReturnType<typeof setTimeout> | null = null;

  /** Is visible. */ private readonly _isVisible = signal(false);
  /** Current step index. */ private readonly _currentStepIndex = signal(0);
  /** Is complete signal. */ private readonly _isComplete = signal(false);

  /**
   * Whether the onboarding wizard is currently visible.
   */
  readonly isVisible: Signal<boolean> = this._isVisible.asReadonly();

  /**
   * The index of the currently displayed step.
   */
  readonly currentStepIndex: Signal<number> = this._currentStepIndex.asReadonly();

  /**
   * Whether onboarding has been completed.
   */
  readonly isComplete: Signal<boolean> = this._isComplete.asReadonly();

  /**
   * The current step object.
   */

  readonly currentStep: Signal<OnboardingStep> = computed(() => {
    const [matched] = ONBOARDING_STEPS.slice(
      this._currentStepIndex(),
      this._currentStepIndex() + 1,
    );
    return matched ? matched : ONBOARDING_STEPS[0];
  });

  /**
   * Total number of onboarding steps.
   */

  readonly totalSteps: Signal<number> = computed(() => ONBOARDING_STEPS.length);

  /**
   * Whether there is a next step.
   */

  readonly hasNext: Signal<boolean> = computed(
    () => this._currentStepIndex() < ONBOARDING_STEPS.length - 1,
  );

  /**
   * Whether there is a previous step.
   */

  readonly hasPrev: Signal<boolean> = computed(() => this._currentStepIndex() > 0);

  /**
   * Progress percentage (0-100).
   */

  readonly progress: Signal<number> = computed(() =>
    Math.round(((this._currentStepIndex() + 1) / ONBOARDING_STEPS.length) * 100),
  );

  /**
   * Checks persisted onboarding completion state and schedules the first-run onboarding wizard when running in a browser.
   */
  constructor() {
    if (isPlatformBrowser(this.platformId)) {
      this.checkAndShowOnboarding();
    }
  }

  /**
   * Starts the onboarding wizard from the beginning.
   */
  start(): void {
    this._currentStepIndex.set(0);
    this._isVisible.set(true);
  }

  /**
   * Advances to the next step.
   */
  next(): void {
    if (this.hasNext()) {
      this._currentStepIndex.update((i) => i + 1);
    } else {
      this.complete();
    }
  }

  /**
   * Goes back to the previous step.
   */
  prev(): void {
    if (this.hasPrev()) {
      this._currentStepIndex.update((i) => i - 1);
    }
  }

  /**
   * Jumps to a specific step by index.
   *
   * @param index - Zero-based step index.
   */
  goToStep(index: number): void {
    if (index >= 0 && index < ONBOARDING_STEPS.length) {
      this._currentStepIndex.set(index);
    }
  }

  /**
   * Marks onboarding as complete and hides the wizard.
   */
  complete(): void {
    this._isComplete.set(true);
    this._isVisible.set(false);

    if (isPlatformBrowser(this.platformId)) {
      safeStorage.setItem(STORAGE_KEY, 'true');
    }
  }

  /**
   * Skips onboarding without marking individual steps as complete.
   */
  skip(): void {
    this.complete();
  }

  /**
   * Resets onboarding state (for testing or re-triggering).
   */
  reset(): void {
    this._isComplete.set(false);
    this._currentStepIndex.set(0);
    this._isVisible.set(false);

    if (isPlatformBrowser(this.platformId)) {
      safeStorage.removeItem(STORAGE_KEY);
      safeStorage.removeItem(STEPS_KEY);
    }
  }

  /**
   * Checks whether onboarding should be shown and triggers it if needed.
   */
  private checkAndShowOnboarding(): void {
    const isComplete = safeStorage.getItem(STORAGE_KEY) === 'true';

    if (!isComplete) {
      // Small delay to let the app fully render before showing the wizard
      this.showTimerId = setTimeout(() => {
        this.showTimerId = null;
        if (!this._isComplete() && safeStorage.getItem(STORAGE_KEY) !== 'true') {
          this._isVisible.set(true);
        }
      }, 500);
      this.destroyRef.onDestroy(() => {
        if (this.showTimerId !== null) {
          clearTimeout(this.showTimerId);
          this.showTimerId = null;
        }
      });
    } else {
      this._isComplete.set(true);
    }
  }
}

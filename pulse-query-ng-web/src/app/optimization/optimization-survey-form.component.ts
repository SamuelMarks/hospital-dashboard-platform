/**
 * @fileoverview Qualitative & workflow comparison survey card powered by Angular v22 Signal Forms.
 */

import { Component, input, model, output } from '@angular/core';
import { FormField, FormRoot, form, required } from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { OptimizationSurveyFormModel } from './optimization.component';

/**
 * Standalone UX evaluation survey form comparing LLM+MPAX against manual and legacy workflows.
 */
@Component({
  selector: 'app-optimization-survey-form',
  imports: [
    FormRoot,
    FormField,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
  ],
  template: `
    <mat-card
      class="survey-card"
      role="region"
      i18n-aria-label
      aria-label="Clinical User Experience Evaluation Survey"
      data-testid="survey-panel"
    >
      <h2 i18n class="section-title">Qualitative &amp; Workflow Comparison Survey</h2>
      <p i18n class="section-subtitle">
        Help us evaluate this self-service LLM-MPAX interface against (A) the manual
        graduate-student email process and (B) existing hospital workflow technology.
      </p>

      <form [formRoot]="surveyForm" (submit)="submitSurvey.emit()">
        <div class="survey-grid">
          <mat-form-field appearance="outline" subscriptSizing="dynamic">
            <mat-label i18n>Clinical / Operational Role</mat-label>
            <mat-select [formField]="surveyForm.roleCategory" data-testid="select-survey-role">
              <mat-option value="Physician" i18n>Physician / Surgeon</mat-option>
              <mat-option value="Nurse Leader" i18n>Nurse Manager / Staffing Leader</mat-option>
              <mat-option value="Operations Executive" i18n
                >Hospital Operations Executive</mat-option
              >
            </mat-select>
          </mat-form-field>

          <mat-form-field appearance="outline" subscriptSizing="dynamic">
            <mat-label i18n>Vs. Manual Graduate-Student Email Process (1-5)</mat-label>
            <mat-select [formField]="surveyForm.scoreManual" data-testid="select-score-manual">
              @for (score of ratingOptions; track score) {
                <mat-option [value]="score">{{ score }} / 5</mat-option>
              }
            </mat-select>
          </mat-form-field>

          <mat-form-field appearance="outline" subscriptSizing="dynamic">
            <mat-label i18n>Vs. Existing Hospital Workflow Tech (1-5)</mat-label>
            <mat-select [formField]="surveyForm.scoreTech" data-testid="select-score-tech">
              @for (score of ratingOptions; track score) {
                <mat-option [value]="score">{{ score }} / 5</mat-option>
              }
            </mat-select>
          </mat-form-field>

          <mat-form-field appearance="outline" subscriptSizing="dynamic">
            <mat-label i18n>Result Transparency &amp; Interpretability (1-5)</mat-label>
            <mat-select
              [formField]="surveyForm.scoreInterpretability"
              data-testid="select-score-interp"
            >
              @for (score of ratingOptions; track score) {
                <mat-option [value]="score">{{ score }} / 5</mat-option>
              }
            </mat-select>
          </mat-form-field>
        </div>

        <mat-form-field
          appearance="outline"
          class="survey-feedback-field"
          subscriptSizing="dynamic"
        >
          <mat-label i18n>Qualitative Feedback</mat-label>
          <input
            matInput
            [formField]="surveyForm.qualitativeFeedback"
            placeholder="How did iterative constraint refinement compare to emailing graduate students?"
            i18n-placeholder
            data-testid="input-survey-feedback"
          />
        </mat-form-field>

        <div class="survey-actions">
          <button
            i18n
            type="submit"
            mat-flat-button
            [disabled]="isSubmitting() || surveyForm().invalid()"
            data-testid="btn-submit-survey"
          >
            Submit Evaluation Survey
          </button>
          @if (successMessage(); as msg) {
            <span
              class="survey-success"
              role="status"
              aria-live="polite"
              data-testid="survey-success-msg"
            >
              {{ msg }}
            </span>
          }
        </div>
      </form>
    </mat-card>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .survey-card {
        background: var(--sys-surface);
        border: 1px solid var(--sys-surface-border);
        border-radius: 12px;
        padding: 20px;
      }
      .section-title {
        margin: 0;
        font-size: 17px;
        font-weight: 600;
      }
      .section-subtitle {
        margin: 4px 0 12px;
        color: var(--sys-text-secondary);
        font-size: 13px;
      }
      .survey-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
        gap: 12px;
        margin-bottom: 12px;
      }
      .survey-feedback-field {
        width: 100%;
        margin-bottom: 12px;
      }
      .survey-actions {
        display: flex;
        flex-wrap: wrap;
        align-items: center;
        gap: 10px;
      }
    `,
  ],
})
export class OptimizationSurveyFormComponent {
  /** Likert 1-5 score options rendered in descending order. */
  readonly ratingOptions: readonly number[] = [5, 4, 3, 2, 1];

  /** Two-way bound survey Signal Form model (`[(surveyModel)]`). */
  readonly surveyModel = model.required<OptimizationSurveyFormModel>();
  /** Whether a survey submission HTTP call is currently in flight. */
  readonly isSubmitting = input<boolean>(false);
  /** Confirmation message displayed after successful survey submission. */
  readonly successMessage = input<string | null>(null);

  /** Emits when the survey form is submitted. */
  readonly submitSurvey = output<void>();

  /** Signal Form validating survey fields against `surveyModel`. */
  readonly surveyForm = form(this.surveyModel, (s) => {
    required(s.roleCategory);
  });
}

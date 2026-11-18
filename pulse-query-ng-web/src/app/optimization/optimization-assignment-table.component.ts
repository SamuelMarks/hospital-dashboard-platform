/**
 * @fileoverview Solved MPAX assignment tables across Use Case 1 (Service-Unit Allocations),
 * Use Case 2 (BEDS & POINTS Surgical Schedule), and Use Case 3 (Nurse & Physician Staffing).
 */

import { Component, computed, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { OptimizationSolutionPayload } from '../api-client';

/**
 * Serializes a solved `OptimizationSolutionPayload` into an implementable CSV schedule string.
 *
 * @param sol - Solved MPAX payload across Use Cases 1, 2, or 3.
 * @returns RFC-4180 compatible CSV string.
 */
export function formatSolutionScheduleCsv(sol: OptimizationSolutionPayload): string {
  if (sol.use_case === 'service_unit') {
    const header = 'service,unit,is_home_unit,optimized_patient_days,allocated_beds,delta_days';
    const lines = (sol.service_unit_assignments ?? []).map(
      (r) =>
        `${r.service},${r.unit},${r.is_home_unit},${r.optimized_patient_days},${r.allocated_beds},${r.delta_patient_days}`,
    );
    return [header, ...lines].join('\n');
  }
  if (sol.use_case === 'surgical_scheduling') {
    const header = 'program,procedure_group,recovery_unit,day_of_week,optimized_cases,postop_los';
    const lines = (sol.surgical_schedule_assignments ?? []).map(
      (r) =>
        `${r.program},${r.procedure_group},${r.recovery_unit},${r.day_of_week},${r.optimized_cases},${r.expected_postop_los_days}`,
    );
    return [header, ...lines].join('\n');
  }
  const header =
    'unit,season_window,core_rns,float_rns,physicians,overtime_shifts,a_days,cost_per_patient_day';
  const lines = (sol.staffing_assignments ?? []).map(
    (r) =>
      `${r.unit},${r.season_window},${r.scheduled_core_rns},${r.scheduled_float_rns},${r.scheduled_physicians},${r.unexpected_overtime_shifts},${r.administrative_a_days},${r.staffing_cost_per_patient_day}`,
  );
  return [header, ...lines].join('\n');
}

/**
 * Renders the solved tabular assignment schedule corresponding to `solution().use_case`.
 */
@Component({
  selector: 'app-optimization-assignment-table',
  imports: [MatButtonModule, MatCardModule],
  template: `
    @let sol = solution();

    <div class="schedule-toolbar" data-testid="schedule-review-toolbar">
      <span class="constraint-summary" i18n>
        Active MPAX Constraints: <strong>{{ activeConstraintCount() }}</strong>
      </span>
      <div class="toolbar-actions">
        @if (activeConstraintCount() > 0) {
          <button
            i18n
            type="button"
            mat-stroked-button
            (click)="resetConstraints.emit()"
            data-testid="btn-reset-constraints"
          >
            Reset Constraints
          </button>
        }
        <button
          i18n
          type="button"
          mat-stroked-button
          (click)="handleExportCsv(sol)"
          data-testid="btn-export-schedule-csv"
        >
          Export Approved Schedule CSV
        </button>
      </div>
    </div>

    @if (
      sol.use_case === 'service_unit' &&
      sol.service_unit_assignments &&
      sol.service_unit_assignments.length > 0
    ) {
      <mat-card class="results-card" data-testid="table-service-unit-assignments">
        <h3 i18n class="section-title">Solved Service × Unit Bed Allocations</h3>
        <div class="table-scroll">
          <table class="data-table">
            <thead>
              <tr>
                <th scope="col" i18n>Clinical Service</th>
                <th scope="col" i18n>Hospital Unit</th>
                <th scope="col" i18n>Placement Type</th>
                <th scope="col" i18n>Historical Days</th>
                <th scope="col" i18n>Expert Baseline Days</th>
                <th scope="col" i18n>MPAX Optimized Days</th>
                <th scope="col" i18n>Allocated Beds</th>
                <th scope="col" i18n>Delta Days</th>
              </tr>
            </thead>
            <tbody>
              @for (row of sol.service_unit_assignments; track row.service + row.unit) {
                <tr>
                  <td>
                    <strong>{{ row.service }}</strong>
                  </td>
                  <td>{{ row.unit }}</td>
                  <td>
                    @if (row.is_home_unit) {
                      <span i18n class="badge-on-service">On-Service Home Unit</span>
                    } @else {
                      <span i18n class="badge-off-service">Off-Service</span>
                    }
                  </td>
                  <td>{{ row.baseline_patient_days }}</td>
                  <td>{{ row.expert_baseline_patient_days }}</td>
                  <td>
                    <strong>{{ row.optimized_patient_days }}</strong>
                  </td>
                  <td>{{ row.allocated_beds }}</td>
                  <td>{{ row.delta_patient_days > 0 ? '+' : '' }}{{ row.delta_patient_days }}</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </mat-card>
    }

    @if (
      sol.use_case === 'surgical_scheduling' &&
      sol.surgical_schedule_assignments &&
      sol.surgical_schedule_assignments.length > 0
    ) {
      <mat-card class="results-card" data-testid="table-surgical-schedule">
        <h3 i18n class="section-title">Solved BEDS &amp; POINTS Master Surgical Schedule</h3>
        <div class="table-scroll">
          <table class="data-table">
            <thead>
              <tr>
                <th scope="col" i18n>Program</th>
                <th scope="col" i18n>Surgical Procedure Cohort</th>
                <th scope="col" i18n>Recovery Unit</th>
                <th scope="col" i18n>Operating Day</th>
                <th scope="col" i18n>Historical Cases</th>
                <th scope="col" i18n>Smoothed Cases</th>
                <th scope="col" i18n>Expected Post-Op LOS (Days)</th>
                <th scope="col" i18n>Expected Recovery Occupancy</th>
              </tr>
            </thead>
            <tbody>
              @for (
                row of sol.surgical_schedule_assignments;
                track row.procedure_group + row.day_of_week
              ) {
                <tr>
                  <td>
                    <span class="badge-on-service">{{ row.program }}</span>
                  </td>
                  <td>
                    <strong>{{ row.procedure_group }}</strong>
                  </td>
                  <td>{{ row.recovery_unit }}</td>
                  <td>{{ row.day_of_week }}</td>
                  <td>{{ row.baseline_cases }}</td>
                  <td>
                    <strong>{{ row.optimized_cases }}</strong>
                  </td>
                  <td>{{ row.expected_postop_los_days }}</td>
                  <td i18n>{{ row.expected_unit_occupancy }} / {{ row.unit_capacity }} beds</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </mat-card>
    }

    @if (
      sol.use_case === 'staffing_optimization' &&
      sol.staffing_assignments &&
      sol.staffing_assignments.length > 0
    ) {
      <mat-card class="results-card" data-testid="table-staffing-assignments">
        <h3 i18n class="section-title">
          Solved Cross-Unit Physician &amp; Nurse Seasonal Schedule
        </h3>
        <div class="table-scroll">
          <table class="data-table">
            <thead>
              <tr>
                <th scope="col" i18n>Unit</th>
                <th scope="col" i18n>Seasonal Volume Window</th>
                <th scope="col" i18n>Core RNs / Day</th>
                <th scope="col" i18n>Float Pool RNs</th>
                <th scope="col" i18n>Physicians</th>
                <th scope="col" i18n>Unexpected Overtime (Shifts/Wk)</th>
                <th scope="col" i18n>Admin A-Days (Shifts/Wk)</th>
                <th scope="col" i18n>RN Cost / Patient-Day</th>
              </tr>
            </thead>
            <tbody>
              @for (row of sol.staffing_assignments; track row.unit + row.season_window) {
                <tr>
                  <td>
                    <strong>{{ row.unit }}</strong>
                  </td>
                  <td>{{ row.season_window }}</td>
                  <td>{{ row.scheduled_core_rns }}</td>
                  <td>{{ row.scheduled_float_rns }}</td>
                  <td>{{ row.scheduled_physicians }}</td>
                  <td>{{ row.unexpected_overtime_shifts }}</td>
                  <td>{{ row.administrative_a_days }}</td>
                  <td>
                    <strong>\${{ row.staffing_cost_per_patient_day }}</strong>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </mat-card>
    }
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .results-card {
        background: var(--sys-surface);
        border: 1px solid var(--sys-surface-border);
        border-radius: 12px;
        padding: 20px;
      }
      .section-title {
        margin: 0 0 12px;
        font-size: 17px;
        font-weight: 600;
      }
      .table-scroll {
        overflow-x: auto;
      }
      .data-table {
        width: 100%;
        border-collapse: collapse;
        font-size: 13px;
      }
      .data-table th,
      .data-table td {
        text-align: left;
        padding: 10px 12px;
        border-bottom: 1px solid var(--sys-surface-border);
      }
      .badge-on-service,
      .badge-off-service {
        padding: 4px 10px;
        border-radius: 999px;
        font-size: 12px;
        font-weight: 600;
      }
      .badge-on-service {
        background: var(--sys-primary-container);
        color: var(--sys-on-primary-container);
      }
      .badge-off-service {
        background: var(--sys-error-container);
        color: var(--sys-on-error-container);
      }
      .schedule-toolbar {
        display: flex;
        flex-wrap: wrap;
        justify-content: space-between;
        align-items: center;
        gap: 10px;
        margin-bottom: 12px;
      }
      .toolbar-actions {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
      }
      .constraint-summary {
        font-size: 13px;
        color: var(--sys-text-secondary);
      }
    `,
  ],
})
export class OptimizationAssignmentTableComponent {
  /** Solved optimization payload whose `use_case` determines which assignment table renders. */
  readonly solution = input.required<OptimizationSolutionPayload>();

  /** Emits when the clinician resets active constraints back to the hospital baseline. */
  readonly resetConstraints = output<void>();
  /** Emits serialized CSV schedule text when exported for clinical implementation. */
  readonly exportScheduleCsv = output<string>();

  /** Total count of active constraints applied across all three clinical use cases. */
  readonly activeConstraintCount = computed<number>(() => {
    const s = this.solution();
    return (
      (s.applied_service_constraints?.length ?? 0) +
      (s.applied_surgical_constraints?.length ?? 0) +
      (s.applied_staffing_constraints?.length ?? 0)
    );
  });

  /**
   * Formats `sol` as CSV and emits via `exportScheduleCsv`.
   *
   * @param sol - Active `OptimizationSolutionPayload`.
   */
  handleExportCsv(sol: OptimizationSolutionPayload): void {
    this.exportScheduleCsv.emit(formatSolutionScheduleCsv(sol));
  }
}

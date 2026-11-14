/**
 * @fileoverview Solved MPAX assignment tables across Use Case 1 (Service-Unit Allocations),
 * Use Case 2 (BEDS & POINTS Surgical Schedule), and Use Case 3 (Nurse & Physician Staffing).
 */

import { Component, input } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { OptimizationSolutionPayload } from '../api-client';

/**
 * Renders the solved tabular assignment schedule corresponding to `solution().use_case`.
 */
@Component({
  selector: 'app-optimization-assignment-table',
  imports: [MatCardModule],
  template: `
    @let sol = solution();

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
    `,
  ],
})
export class OptimizationAssignmentTableComponent {
  /** Solved optimization payload whose `use_case` determines which assignment table renders. */
  readonly solution = input.required<OptimizationSolutionPayload>();
}

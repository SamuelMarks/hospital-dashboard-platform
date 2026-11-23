/**
 * @fileoverview User Administration Component.
 * Enables platform administrators to view, filter, elevate roles,
 * and activate or suspend hospital user accounts.
 */

import { Component, OnInit, inject, signal, viewChild, effect } from '@angular/core';
import { FormRoot, FormField, form } from '@angular/forms/signals';
import { RouterLink } from '@angular/router';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatChipsModule } from '@angular/material/chips';
import { MatTooltipModule } from '@angular/material/tooltip';

import { AdminUsersService } from '../../api-client/api/admin-users.service';
import { UserResponse } from '../../api-client/model/user-response';
import { extractEventInputValue } from '../../shared/utils/dom-event.utils';

/**
 * Component for administering platform users and RBAC roles.
 */
@Component({
  selector: 'app-user-management',
  imports: [
    FormRoot,
    FormField,
    RouterLink,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatSortModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSlideToggleModule,
    MatProgressBarModule,
    MatChipsModule,
    MatTooltipModule,
  ],
  templateUrl: './user-management.component.html',
  styles: [
    `
      :host {
        display: block;
        padding: 24px;
      }
      .page {
        max-width: 1400px;
        margin: 0 auto;
        display: flex;
        flex-direction: column;
        gap: 20px;
      }
      .header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
      .title h1 {
        margin: 0;
        font-size: 28px;
        font-weight: 400;
      }
      .title p {
        margin: 4px 0 0;
        color: var(--sys-text-secondary, #666);
      }
      .filters-card {
        padding: 16px 20px;
        border: 1px solid var(--sys-surface-border, #e0e0e0);
        background: var(--sys-surface, #fff);
      }
      .filters-row {
        display: flex;
        gap: 16px;
        align-items: center;
        flex-wrap: wrap;
      }
      .table-card {
        overflow: hidden;
        border: 1px solid var(--sys-surface-border, #e0e0e0);
      }
      table {
        width: 100%;
      }
      .role-chip {
        font-size: 11px;
        font-weight: 600;
      }
      .role-admin {
        background-color: #fee2e2 !important;
        color: #991b1b !important;
      }
      .role-clinical {
        background-color: #e0f2fe !important;
        color: #0369a1 !important;
      }
      .role-analyst {
        background-color: #f3e8ff !important;
        color: #6b21a8 !important;
      }
    `,
  ],
})
export class UserManagementComponent implements OnInit {
  /** Admin users backend API client service. */
  private readonly adminUsersService = inject(AdminUsersService);

  /** Signal containing list of fetched user profiles. */
  readonly users = signal<UserResponse[]>([]);

  /** Material table data source synchronized with `users()` and `MatSort`. */
  readonly dataSource = new MatTableDataSource<UserResponse>([]);

  /** Reference to the Material sort directive on the users table. */
  readonly sort = viewChild<MatSort>('tableSort');

  /** Signal indicating asynchronous loading state. */
  readonly isLoading = signal<boolean>(false);

  /** Signal holding any active error notification message. */
  readonly errorMessage = signal<string | null>(null);

  /** Search query signal for filtering users by email. */
  readonly searchQuery = signal<string>('');

  /** Signal Form binding the user email search field. */
  readonly searchForm = form(this.searchQuery);

  /** Role filter signal for isolating specific clinical roles. */
  readonly roleFilter = signal<string>('');

  /** Displayed columns in the users Material table. */
  readonly displayedColumns: string[] = [
    'email',
    'role',
    'is_admin',
    'is_active',
    'language_preference',
  ];

  /** Permitted clinical roles for assignment. */
  readonly availableRoles: string[] = [
    'SUPER_ADMIN',
    'CHIEF_MEDICAL_OFFICER',
    'DEPARTMENT_CHAIR',
    'ATTENDING_PHYSICIAN',
    'CHARGE_NURSE',
    'DATA_ANALYST',
  ];

  /** Reactive effect synchronizing `dataSource` with `users()` and `sort()`. */
  private readonly syncDataSourceEffect = effect(() => {
    this.dataSource.data = this.users();
    this.dataSource.sort = this.sort() ?? null;
  });

  /**
   * Initializes component and triggers initial user list fetch.
   */
  ngOnInit(): void {
    this.fetchUsers();
  }

  /**
   * Updates the search query signal from the input element event.
   *
   * @param event - DOM input event from the search input.
   */
  onSearchInput(event: Event): void {
    this.searchQuery.set(extractEventInputValue(event));
  }

  /**
   * Updates the role filter signal and reloads the user list.
   *
   * @param role - Selected clinical role filter string.
   */
  onRoleFilterChange(role: string): void {
    this.roleFilter.set(role);
    this.fetchUsers();
  }

  /**
   * Fetches user accounts from the administrative API applying active filters.
   */
  fetchUsers(): void {
    this.isLoading.set(true);
    this.errorMessage.set(null);

    const searchVal = this.searchQuery().trim() || undefined;
    const roleVal = this.roleFilter() || undefined;

    this.adminUsersService.listUsersApiV1AdminUsersGet(50, 0, roleVal, searchVal).subscribe({
      next: (userList) => {
        this.users.set(userList);
        this.isLoading.set(false);
      },
      error: () => {
        this.errorMessage.set(
          $localize`:@@msg_failed_to_load_user_list_58c1b9:Failed to load user list.`,
        );
        this.isLoading.set(false);
      },
    });
  }

  /**
   * Updates the clinical role assignment for a specific user.
   *
   * @param user Target user profile.
   * @param newRole Newly selected clinical role string.
   */
  changeUserRole(user: UserResponse, newRole: string): void {
    if (user.role === newRole) return;

    this.adminUsersService
      .updateUserRoleApiV1AdminUsersUserIdRolePut(user.id, { role: newRole })
      .subscribe({
        next: () => this.fetchUsers(),
        error: () =>
          this.errorMessage.set(
            $localize`:@@msg_failed_to_update_role_for_2c48ee:Failed to update role for ${user.email}.`,
          ),
      });
  }

  /**
   * Toggles active account status (activate/suspend) for a user.
   *
   * @param user Target user profile.
   */
  toggleUserStatus(user: UserResponse): void {
    const updatedStatus = !user.is_active;

    this.adminUsersService
      .updateUserStatusApiV1AdminUsersUserIdStatusPut(user.id, { is_active: updatedStatus })
      .subscribe({
        next: () => this.fetchUsers(),
        error: (err: { error?: { detail?: string } }) => {
          const detail =
            err?.error?.detail ||
            $localize`:@@msg_failed_to_update_user_status_2d3aac:Failed to update user status.`;
          this.errorMessage.set(detail);
        },
      });
  }

  /**
   * Computes CSS class for role badges.
   *
   * @param role User clinical role string.
   * @returns CSS styling class name.
   */
  getRoleBadgeClass(role?: string): string {
    if (role === 'SUPER_ADMIN') return 'role-admin';
    if (role === 'DATA_ANALYST') return 'role-analyst';
    return 'role-clinical';
  }
}

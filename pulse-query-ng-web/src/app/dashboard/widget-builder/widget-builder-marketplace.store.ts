/**
 * @fileoverview Domain sub-store (`WidgetBuilderMarketplaceStore`) managing template marketplace
 * category filtering, debounced search queries, and template list loading for `WidgetBuilderStore`.
 */

import { DestroyRef, inject, Service, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable } from '@angular/core/rxjs-interop';
import { merge, Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, finalize, skip } from 'rxjs/operators';

import { TemplateResponse, TemplatesService } from '../../api-client';

/**
 * Signal-based domain sub-store managing Marketplace Template discovery and filtering.
 */
@Service()
export class WidgetBuilderMarketplaceStore {
  /** DestroyRef used for declarative RxJS stream teardown. */
  private readonly destroyRef = inject(DestroyRef);
  /** Template marketplace API client. */
  private readonly templatesApi = inject(TemplatesService);

  /** List of available templates returned by `/api/v1/templates`. */
  readonly templates = signal<TemplateResponse[]>([]);
  /** Whether a template list request is currently in flight. */
  readonly loadingTemplates = signal(false);
  /** Filter categories displayed in the marketplace step. */
  readonly categories = signal<string[]>([
    'Operational',
    'Clinical',
    'Capacity',
    'Financial',
    'Flow',
  ]);
  /** Currently active category filter, or `null` when showing all categories. */
  readonly selectedCategory = signal<string | null>(null);
  /** Debounced template search query signal. */
  readonly searchQuery = signal<string>('');
  /** Synchronous search input stream merged with `toObservable(searchQuery)`. */
  private readonly searchInput$ = new Subject<string>();

  /**
   * Initializes the reactive `searchQuery` signal pipeline with 300ms debounce and `takeUntilDestroyed`.
   */
  constructor() {
    merge(toObservable(this.searchQuery).pipe(skip(1)), this.searchInput$)
      .pipe(debounceTime(300), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe((q) => this.loadTemplates(q));
  }

  /**
   * Loads widget templates from the backend API filtered by `selectedCategory` and `search`.
   *
   * @param search - Optional search query string.
   */
  loadTemplates(search?: string): void {
    this.loadingTemplates.set(true);
    this.templatesApi
      .listTemplatesApiV1TemplatesGet(this.selectedCategory() || undefined, search)
      .pipe(
        finalize(() => this.loadingTemplates.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((t) => this.templates.set(t));
  }

  /**
   * Updates `searchQuery` and emits onto `searchInput$` to trigger a debounced template fetch.
   *
   * @param query - Search query string.
   */
  setSearchQuery(query: string): void {
    this.searchQuery.set(query);
    this.searchInput$.next(query);
  }

  /**
   * Toggles the active template category filter and reloads templates.
   *
   * @param cat - Category name to toggle.
   */
  toggleCategory(cat: string): void {
    this.selectedCategory.update((c) => (c === cat ? null : cat));
    this.loadTemplates();
  }
}

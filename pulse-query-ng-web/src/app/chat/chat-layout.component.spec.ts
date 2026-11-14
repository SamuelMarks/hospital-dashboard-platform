/**
 * @fileoverview Unit tests for ChatLayoutComponent.
 */

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ChatLayoutComponent } from './chat-layout.component';
import { ChatStore } from './chat.store';
import { BreakpointObserver } from '@angular/cdk/layout';
import { BehaviorSubject, of } from 'rxjs';
import { signal, WritableSignal } from '@angular/core';
import { ConversationComponent } from './conversation/conversation.component';
import { By } from '@angular/platform-browser';
import { createMockConversation } from '../../test-utils/mock-factories';
import { ConversationResponse, DashboardsService } from '../api-client';
import { QueryCartService } from '../global/query-cart.service';
import { MatDialog } from '@angular/material/dialog';
import { MatMenuTrigger } from '@angular/material/menu';
import { MatSidenav } from '@angular/material/sidenav';
import { MatSnackBar } from '@angular/material/snack-bar';
import { provideRouter } from '@angular/router';
import { ArenaSqlService } from './arena-sql.service';
import { AskDataService } from '../global/ask-data.service';
import { PromptDialogComponent } from '../shared/components/dialogs/prompt-dialog.component';
import { ConfirmDialogComponent } from '../shared/components/dialogs/confirm-dialog.component';

describe('ChatLayoutComponent', () => {
  let component: ChatLayoutComponent,
    fixture: ComponentFixture<ChatLayoutComponent>,
    mockStore: {
      conversations: WritableSignal<ConversationResponse[] | null>;
      activeConversationId: WritableSignal<string | null>;
      isDataLoading: WritableSignal<boolean>;
      messages: WritableSignal<never[]>;
      loadHistory: ReturnType<typeof vi.fn>;
      selectConversation: ReturnType<typeof vi.fn>;
      createNewChat: ReturnType<typeof vi.fn>;
      deleteConversation: ReturnType<typeof vi.fn>;
      renameConversation: ReturnType<typeof vi.fn>;
    },
    mockCartService: { count: WritableSignal<number>; items: WritableSignal<never[]> },
    mockDialog: { open: ReturnType<typeof vi.fn> };
  let handsetState$: BehaviorSubject<{ matches: boolean }>;

  beforeEach(async () => {
    mockStore = {
      conversations: signal<ConversationResponse[] | null>([
        createMockConversation({
          id: 'c1',
          title: 'C1',
          updated_at: new Date('2024-01-01T00:00:00Z').toISOString(),
        }),
      ]),
      activeConversationId: signal(null),
      isDataLoading: signal(false),
      messages: signal([]),
      loadHistory: vi.fn(),
      selectConversation: vi.fn(),
      createNewChat: vi.fn(),
      deleteConversation: vi.fn(),
      renameConversation: vi.fn(),
    };
    mockCartService = { count: signal(5), items: signal([]) };
    mockDialog = { open: vi.fn() };

    handsetState$ = new BehaviorSubject<{ matches: boolean }>({ matches: false });

    await TestBed.configureTestingModule({
      imports: [ChatLayoutComponent],
      providers: [
        provideRouter([]),
        { provide: BreakpointObserver, useValue: { observe: () => handsetState$.asObservable() } },
        { provide: QueryCartService, useValue: mockCartService },
        {
          provide: DashboardsService,
          useValue: { listDashboardsApiV1DashboardsGet: () => of([]) },
        },
        { provide: MatDialog, useValue: mockDialog },
        { provide: AskDataService, useValue: { open: vi.fn(), openWithSql: vi.fn() } },
        { provide: ArenaSqlService, useValue: { execute: vi.fn() } },
        { provide: MatSnackBar, useValue: { open: vi.fn() } },
      ],
    })
      .overrideProvider(ChatStore, { useValue: mockStore })
      .overrideComponent(ConversationComponent, { set: { template: '', imports: [] } })
      .compileComponents();

    fixture = TestBed.createComponent(ChatLayoutComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should load history on init', () => {
    expect(mockStore.loadHistory).toHaveBeenCalled();
  });

  it('should show tabs with cart count', () => {
    const tabs = fixture.debugElement.queryAll(By.css('.mat-mdc-tab'));
    expect(tabs.length).toBe(2);
    expect((tabs[1]?.nativeElement as HTMLElement | undefined)?.textContent).toContain('5');
  });

  it('should trigger delete via dialog', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });
    const chatObj = createMockConversation({ id: 'c1', title: 'C1', updated_at: '' });

    component.deleteChat(chatObj);
    expect(mockDialog.open).toHaveBeenCalledWith(ConfirmDialogComponent, {
      data: {
        title: 'Delete Chat',
        message: 'Permanently delete "C1"?',
        isDestructive: true,
        confirmJson: 'Delete',
      },
    });
    expect(mockStore.deleteConversation).toHaveBeenCalledWith('c1');
  });

  it('should trigger rename via dialog', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of('New Name') });
    const chatObj = createMockConversation({ id: 'c1', title: 'C1', updated_at: '' });

    component.renameChat(chatObj);
    expect(mockDialog.open).toHaveBeenCalledWith(PromptDialogComponent, {
      data: {
        title: 'Rename Conversation',
        value: 'C1',
        label: 'Topic Title',
      },
    });
    expect(mockStore.renameConversation).toHaveBeenCalledWith('c1', 'New Name');
  });

  it('should toggle sidebar', () => {
    const initial = component.sidebarOpen();
    component.toggleSidebar();
    expect(component.sidebarOpen()).toBe(!initial);
  });

  it('should handle handset mode toolbar', async () => {
    handsetState$.next({ matches: true });
    await fixture.whenStable();
    fixture.detectChanges();
    const toolbar = fixture.debugElement.query(By.css('mat-toolbar'));
    expect(toolbar).toBeTruthy();
  });

  it('should group today chats in Today and older chats in Previous', () => {
    const todayDate = new Date();
    const oldDate = new Date('2024-01-01T00:00:00Z');
    oldDate.setDate(oldDate.getDate() - 5);
    mockStore.conversations.set([
      createMockConversation({ id: 'c0', title: 'C0', updated_at: todayDate.toISOString() }),
      createMockConversation({ id: 'c1', title: 'C1', updated_at: oldDate.toISOString() }),
    ]);
    const groups = component.groupedHistory();
    expect(groups.length).toBe(2);
    expect(groups[0]?.label).toBe('Today');
    expect(groups[1]?.label).toBe('Previous');
  });

  it('should return empty group if list is null', () => {
    mockStore.conversations.set(null);
    expect(component.groupedHistory()).toEqual([]);
  });

  it('should ignore rename if same or cancelled', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of('C1') });
    component.renameChat(createMockConversation({ id: 'c1', title: 'C1', updated_at: '' }));
    expect(mockStore.renameConversation).not.toHaveBeenCalled();

    mockDialog.open.mockReturnValue({ afterClosed: () => of(null) });
    component.renameChat(createMockConversation({ id: 'c1', title: '', updated_at: '' }));
    expect(mockStore.renameConversation).not.toHaveBeenCalled();
  });

  it('should not delete if dialog cancelled', () => {
    mockDialog.open.mockReturnValue({ afterClosed: () => of(false) });
    component.deleteChat(createMockConversation({ id: 'c1', title: 'C1', updated_at: '' }));
    expect(mockStore.deleteConversation).not.toHaveBeenCalled();
  });

  it('should select chat and close drawer if over', () => {
    const closeOver = vi.fn();
    vi.spyOn(component, 'drawer').mockReturnValue({
      mode: 'over',
      close: closeOver,
    });
    component.selectChat('c2');
    expect(mockStore.selectConversation).toHaveBeenCalledWith('c2');
    expect(closeOver).toHaveBeenCalled();

    const closeSide = vi.fn();
    vi.spyOn(component, 'drawer').mockReturnValue({
      mode: 'side',
      close: closeSide,
    });
    component.selectChat('c2');
    expect(closeSide).not.toHaveBeenCalled();
  });

  it('should new chat and close drawer if over', () => {
    const closeOver = vi.fn();
    vi.spyOn(component, 'drawer').mockReturnValue({
      mode: 'over',
      close: closeOver,
    });
    component.newChat();
    expect(mockStore.createNewChat).toHaveBeenCalled();
    expect(closeOver).toHaveBeenCalled();
  });

  it('should trigger newChat when clicking New Chat button in DOM', () => {
    const rootEl = fixture.nativeElement as HTMLElement;
    const newChatBtn = rootEl.querySelector<HTMLButtonElement>('.history-header button');
    expect(newChatBtn).toBeTruthy();
    newChatBtn?.click();
    expect(mockStore.createNewChat).toHaveBeenCalledTimes(1);
  });

  it('should render mat-spinner when store.isDataLoading is true', () => {
    mockStore.isDataLoading.set(true);
    fixture.detectChanges();
    expect(fixture.debugElement.query(By.css('mat-spinner'))).toBeTruthy();
  });

  it('should bind aria-current on active conversation and select chat on nav button click', () => {
    mockStore.conversations.set([
      createMockConversation({
        id: 'c1',
        title: 'First Chat',
        updated_at: new Date('2024-01-01T00:00:00Z').toISOString(),
      }),
      createMockConversation({
        id: 'c2',
        title: 'Second Chat',
        updated_at: new Date('2024-01-01T00:00:00Z').toISOString(),
      }),
    ]);
    mockStore.activeConversationId.set('c1');
    fixture.detectChanges();

    const rootEl = fixture.nativeElement as HTMLElement;
    const navButtons = rootEl.querySelectorAll<HTMLButtonElement>('.nav-content');
    expect(navButtons.length).toBe(2);
    expect(navButtons[0]?.getAttribute('aria-current')).toBe('page');
    expect(navButtons[1]?.getAttribute('aria-current')).toBeNull();

    navButtons[1]?.click();
    expect(mockStore.selectConversation).toHaveBeenCalledWith('c2');
  });

  it('should stop propagation on action-btn click and handle rename and delete menu items', () => {
    const rootEl = fixture.nativeElement as HTMLElement;
    const actionBtn = rootEl.querySelector<HTMLButtonElement>('.action-btn');
    expect(actionBtn).toBeTruthy();

    const clickEvent = new MouseEvent('click', { bubbles: true });
    const stopPropagationSpy = vi.spyOn(clickEvent, 'stopPropagation');
    actionBtn?.dispatchEvent(clickEvent);
    expect(stopPropagationSpy).toHaveBeenCalledTimes(1);
    expect(mockStore.selectConversation).not.toHaveBeenCalled();

    const menuTriggerDe = fixture.debugElement.query(By.directive(MatMenuTrigger));
    const menuTrigger = menuTriggerDe.injector.get(MatMenuTrigger);

    mockDialog.open.mockReturnValue({ afterClosed: () => of('Updated Title') });
    menuTrigger.openMenu();
    fixture.detectChanges();

    const renameItems = document.body.querySelectorAll<HTMLButtonElement>(
      '[mat-menu-item], .mat-mdc-menu-item',
    );
    expect(renameItems.length).toBe(2);
    renameItems[0]?.click();
    fixture.detectChanges();
    expect(mockStore.renameConversation).toHaveBeenCalledWith('c1', 'Updated Title');

    mockDialog.open.mockReturnValue({ afterClosed: () => of(true) });
    menuTrigger.openMenu();
    fixture.detectChanges();

    const deleteItems = document.body.querySelectorAll<HTMLButtonElement>(
      '[mat-menu-item], .mat-mdc-menu-item',
    );
    deleteItems[1]?.click();
    fixture.detectChanges();
    expect(mockStore.deleteConversation).toHaveBeenCalledWith('c1');
  });

  it('should hide cart badge when count is 0 and show badge when count > 0', () => {
    const rootEl = fixture.nativeElement as HTMLElement;
    expect(rootEl.querySelector('.badgex')?.textContent).toBe('5');

    mockCartService.count.set(0);
    fixture.detectChanges();
    expect(rootEl.querySelector('.badgex')).toBeNull();

    mockCartService.count.set(3);
    fixture.detectChanges();
    expect(rootEl.querySelector('.badgex')?.textContent).toBe('3');
  });

  it('should toggle drawer when clicking menu button in handset mode', async () => {
    handsetState$.next({ matches: true });
    await fixture.whenStable();
    fixture.detectChanges();

    const sidenavDe = fixture.debugElement.query(By.directive(MatSidenav));
    const sidenav = sidenavDe.injector.get(MatSidenav);
    const toggleSpy = vi.spyOn(sidenav, 'toggle');

    const rootEl = fixture.nativeElement as HTMLElement;
    const menuBtn = rootEl.querySelector<HTMLButtonElement>('mat-toolbar button');
    expect(menuBtn).toBeTruthy();
    menuBtn?.click();
    fixture.detectChanges();

    expect(toggleSpy).toHaveBeenCalledTimes(1);
  });

  it('should toggle desktop sidebar and switch chevron icon when clicked', () => {
    const rootEl = fixture.nativeElement as HTMLElement;
    const toggleBtn = rootEl.querySelector<HTMLButtonElement>('mat-sidenav-content > button');
    expect(toggleBtn).toBeTruthy();
    expect(toggleBtn?.textContent?.trim()).toBe('chevron_left');

    toggleBtn?.click();
    fixture.detectChanges();
    expect(component.sidebarOpen()).toBe(false);
    expect(toggleBtn?.textContent?.trim()).toBe('chevron_right');
  });
});

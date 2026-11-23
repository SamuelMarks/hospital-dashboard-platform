/**
 * @fileoverview Real-Time WebSocket Collaboration Service.
 * Manages bi-directional WebSocket communication between collaborators on a shared dashboard,
 * facilitating presence indicators, remote layout updates, and live widget refresh synchronization.
 */

import { Service, InjectionToken, inject, signal, OnDestroy, PLATFORM_ID } from '@angular/core';
import { DOCUMENT, isPlatformBrowser } from '@angular/common';
import { Subject, Subscription, timer } from 'rxjs';
import { AuthService } from '../auth/auth.service';

/**
 * Minimal browser location interface used to construct WebSocket URLs without direct `window` coupling.
 */
export interface BrowserLocationLike {
  /** URL protocol (e.g., `'http:'` or `'https:'`). */
  readonly protocol: string;
  /** Hostname without port (e.g., `'localhost'` or `'pulse.hospital.org'`). */
  readonly hostname: string;
  /** Host including port if non-default (e.g., `'localhost:4200'`). */
  readonly host: string;
}

/** Default fallback location used during Server-Side Rendering when `defaultView` is absent. */
export const SSR_FALLBACK_LOCATION: BrowserLocationLike = {
  protocol: 'http:',
  hostname: 'localhost',
  host: 'localhost',
};

/**
 * Resolves `BrowserLocationLike` safely from an Angular `Document` reference.
 *
 * @param doc - Injected DOM `Document` instance.
 * @returns Active `window.location` in browsers, or `SSR_FALLBACK_LOCATION` on the server.
 */
export function resolveBrowserLocation(doc: Document): BrowserLocationLike {
  return doc.defaultView ? doc.defaultView.location : SSR_FALLBACK_LOCATION;
}

/**
 * Injection token providing the current browser location for WebSocket URL resolution.
 */
export const BROWSER_LOCATION = new InjectionToken<BrowserLocationLike>('BROWSER_LOCATION', {
  providedIn: 'root',
  factory: (): BrowserLocationLike => resolveBrowserLocation(inject(DOCUMENT)),
});

/**
 * Collaborator metadata profile broadcast over WebSockets.
 */
export interface CollaboratorProfile {
  /** Identifier of the collaborator user. */
  user_id: string;
  /** Collaborator email address. */
  email: string;
  /** Clinical or administrative role. */
  role: string;
  /** Timestamp when user joined the session. */
  connected_at: string;
}

/**
 * Outbound heartbeat ping event sent over a dashboard collaboration WebSocket.
 */
export interface CollaborationPingEvent {
  /** Discriminator identifying a WebSocket keep-alive ping. */
  readonly type: 'PING';
}

/**
 * Outbound widget refresh notification broadcast to peers viewing the same dashboard.
 */
export interface CollaborationRefreshRequestEvent {
  /** Discriminator identifying a widget refresh broadcast. */
  readonly type: 'REFRESH_REQUEST';
  /** Identifier of the refreshed dashboard widget. */
  readonly widget_id: string;
}

/**
 * Outbound collaborator cursor coordinate broadcast event.
 */
export interface CollaborationCursorMoveEvent {
  /** Discriminator identifying a cursor movement update. */
  readonly type: 'CURSOR_MOVE';
  /** Normalized horizontal coordinate (`0..1`). */
  readonly x: number;
  /** Normalized vertical coordinate (`0..1`). */
  readonly y: number;
}

/**
 * Outbound widget editing lock or unlock event broadcast to peers.
 */
export interface CollaborationWidgetLockEvent {
  /** Discriminator identifying a widget lock state transition. */
  readonly type: 'WIDGET_LOCK' | 'WIDGET_UNLOCK';
  /** Target widget UUID. */
  readonly widget_id: string;
}

/**
 * Outbound dashboard grid layout synchronization broadcast event.
 */
export interface CollaborationLayoutSyncEvent {
  /** Discriminator identifying a layout synchronization broadcast. */
  readonly type: 'LAYOUT_SYNC';
  /** Dashboard UUID whose layout changed. */
  readonly dashboard_id: string;
}

/**
 * Strongly typed discriminated union of all outbound WebSocket events sent by `DashboardCollaborationService.send`.
 */
export type CollaborationClientEvent =
  | CollaborationPingEvent
  | CollaborationRefreshRequestEvent
  | CollaborationCursorMoveEvent
  | CollaborationWidgetLockEvent
  | CollaborationLayoutSyncEvent;

/**
 * Inbound collaboration WebSocket message structure.
 */
export interface CollaborationMessage {
  /** Event action type string. */
  type: string;
  /** Individual collaborator profile payload. */
  user?: CollaboratorProfile;
  /** List of all active collaborator profiles currently online. */
  active_users?: CollaboratorProfile[];
  /** Optional widget identifier targeted by update event. */
  widget_id?: string;
  /** Arbitrary supplementary properties. */
  [key: string]: unknown;
}

/**
 * Runtime type guard verifying that a parsed JSON payload is a valid `CollaborationMessage`.
 *
 * @param val - Parsed JSON value to inspect.
 * @returns True if `val` is a non-null object containing a string `type` property.
 */
export function isCollaborationMessage(val: unknown): val is CollaborationMessage {
  return typeof val === 'object' && val !== null && 'type' in val && typeof val.type === 'string';
}

/**
 * Resolves the target WebSocket `host:port` authority from the current browser location.
 *
 * Maps standard local development origins (`:4200` or portless loopback) to `:8000`,
 * isolated E2E test origins (`:4217`) to `:8017`, and preserves `loc.host` for all other origins.
 *
 * @param loc - Browser location descriptor.
 * @returns Target `host[:port]` authority string for WebSocket connection.
 */
export function resolveWebSocketHost(loc: BrowserLocationLike): string {
  if (loc.hostname === 'localhost' || loc.hostname === '127.0.0.1') {
    const port = loc.host.endsWith(':4217') ? '8017' : '8000';
    return `${loc.hostname}:${port}`;
  }
  return loc.host;
}

/**
 * Service managing real-time WebSocket connection to a specific dashboard.
 */
@Service()
export class DashboardCollaborationService implements OnDestroy {
  /** Authentication service dependency. */
  private readonly authService = inject(AuthService);
  /** Angular platform ID. */
  private readonly platformId = inject(PLATFORM_ID);
  /** Injected browser location provider. */
  private readonly browserLocation = inject(BROWSER_LOCATION);

  /** Active WebSocket connection instance. */
  private socket: WebSocket | null = null;
  /** Identifier of the currently connected dashboard. */
  private currentDashboardId: string | null = null;
  /** Active RxJS timer subscription for exponential-backoff reconnection. */
  private reconnectSubscription: Subscription | null = null;
  /** Count of failed reconnection attempts. */
  private reconnectAttempts = 0;
  /** Maximum number of reconnection attempts before giving up. */
  private readonly MAX_RECONNECT_ATTEMPTS = 5;

  /** Signal containing list of currently connected collaborator profiles. */
  readonly activeCollaborators = signal<CollaboratorProfile[]>([]);

  /** Signal indicating whether the WebSocket is currently open and connected. */
  readonly isConnected = signal<boolean>(false);

  /** Subject emitting raw parsed messages from the WebSocket channel. */
  readonly message$ = new Subject<CollaborationMessage>();

  /** Subject emitting IDs of widgets that peers have requested a refresh on. */
  readonly remoteWidgetUpdates$ = new Subject<string>();

  /**
   * Connects to the real-time WebSocket channel for the given dashboard ID.
   *
   * @param dashboardId UUID of the target dashboard.
   */
  connect(dashboardId: string): void {
    if (!isPlatformBrowser(this.platformId)) {
      return;
    }

    if (
      this.currentDashboardId === dashboardId &&
      this.socket &&
      this.socket.readyState === WebSocket.OPEN
    ) {
      return;
    }

    this.disconnect();
    this.currentDashboardId = dashboardId;
    this.initSocket();
  }

  /**
   * Closes active WebSocket connection and resets collaboration state.
   */
  disconnect(): void {
    if (this.reconnectSubscription) {
      this.reconnectSubscription.unsubscribe();
      this.reconnectSubscription = null;
    }
    this.reconnectAttempts = 0;

    if (this.socket) {
      this.socket.onopen = null;
      this.socket.onmessage = null;
      this.socket.onerror = null;
      this.socket.onclose = null;
      this.socket.close();
      this.socket = null;
    }

    this.currentDashboardId = null;
    this.isConnected.set(false);
    this.activeCollaborators.set([]);
  }

  /**
   * Broadcasts a strongly typed collaboration event payload to other connected collaborators.
   *
   * @param message - Discriminated `CollaborationClientEvent` payload to send across the socket.
   */
  send(message: CollaborationClientEvent): void {
    if (this.socket && this.socket.readyState === WebSocket.OPEN) {
      this.socket.send(JSON.stringify(message));
    }
  }

  /**
   * Cleans up connections on service destruction.
   */
  ngOnDestroy(): void {
    this.disconnect();
    this.message$.complete();
    this.remoteWidgetUpdates$.complete();
  }

  /**
   * Initializes the WebSocket connection with auth token and dashboard URL.
   */
  private initSocket(): void {
    const token = this.authService.getToken();
    if (!token || !this.currentDashboardId) {
      return;
    }

    const loc = this.browserLocation;
    const protocol = loc.protocol === 'https:' ? 'wss:' : 'ws:';
    const host = resolveWebSocketHost(loc);
    const url = `${protocol}//${host}/api/v1/ws/dashboards/${this.currentDashboardId}?token=${encodeURIComponent(token)}`;

    try {
      this.socket = new WebSocket(url);

      this.socket.onopen = () => {
        this.isConnected.set(true);
        this.reconnectAttempts = 0;
      };

      this.socket.onmessage = (event: MessageEvent) => {
        this.handleMessage(String(event.data));
      };

      this.socket.onerror = () => {
        this.isConnected.set(false);
      };

      this.socket.onclose = (event: CloseEvent) => {
        this.isConnected.set(false);
        this.socket = null;
        if (event.code !== 1000 && event.code !== 4401 && event.code !== 4403) {
          this.scheduleReconnect();
        }
      };
    } catch {
      this.scheduleReconnect();
    }
  }

  /**
   * Processes inbound WebSocket messages and dispatches state updates.
   *
   * @param rawData Serialized JSON payload string from WebSocket.
   */
  private handleMessage(rawData: string): void {
    try {
      const parsed: unknown = JSON.parse(rawData);
      if (!isCollaborationMessage(parsed)) {
        return;
      }
      this.message$.next(parsed);

      if (parsed.type === 'USER_JOINED' || parsed.type === 'USER_LEFT') {
        if (Array.isArray(parsed.active_users)) {
          this.activeCollaborators.set(parsed.active_users);
        }
      } else if (parsed.type === 'WIDGET_UPDATED' && typeof parsed.widget_id === 'string') {
        this.remoteWidgetUpdates$.next(parsed.widget_id);
      }
    } catch {
      // Ignore unparseable frames
    }
  }

  /**
   * Schedules a delayed reconnect attempt with exponential backoff via RxJS `timer`.
   */
  private scheduleReconnect(): void {
    if (this.reconnectAttempts >= this.MAX_RECONNECT_ATTEMPTS || !this.currentDashboardId) {
      return;
    }

    const backoffMs = Math.min(1000 * Math.pow(2, this.reconnectAttempts), 10000);
    this.reconnectAttempts++;

    this.reconnectSubscription = timer(backoffMs).subscribe(() => {
      this.reconnectSubscription = null;
      this.initSocket();
    });
  }
}

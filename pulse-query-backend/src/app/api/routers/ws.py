"""
WebSocket Collaboration Router for Real-Time Dashboard updates.

Supports bi-directional WebSocket messaging between dashboard collaborators,
broadcasting layout updates, active presence, and live widget refresh events
through typed `AppResult` boundary helpers.
"""

from __future__ import annotations

import logging
from typing import Annotated, Literal, TYPE_CHECKING
from uuid import UUID

from fastapi import APIRouter, Depends, Query, WebSocket, WebSocketDisconnect
from pydantic import BaseModel, ConfigDict, TypeAdapter, ValidationError
from sqlalchemy.exc import SQLAlchemyError
from sqlalchemy.ext.asyncio import AsyncSession

from app.api import deps
from app.core.result import AppError, AppResult, Err, ErrorCode, Ok
from app.database.postgres import get_db
from app.schemas.json_types import JsonObject, JsonValue
from app.services.dashboard_service import dashboard_service
from app.services.ws_manager import CollaboratorMetadataDict, ws_manager

if TYPE_CHECKING:
  from app.models.user import User
  from collections.abc import Mapping

logger = logging.getLogger(__name__)
router = APIRouter()


class WsLayoutUpdatedMessage(BaseModel):
  """
  WebSocket client message broadcasting a dashboard grid layout change.

  Attributes:
      type (Literal["LAYOUT_UPDATED"]): Discriminator event type literal.
      items (list[JsonObject]): Updated widget layout coordinate payloads.
  """

  model_config = ConfigDict(extra="allow")

  type: Literal["LAYOUT_UPDATED"]
  items: list[JsonObject] = []


class WsWidgetUpdatedMessage(BaseModel):
  """
  WebSocket client message broadcasting a widget create, update, reload, or delete event.

  Attributes:
      type (Literal["WIDGET_UPDATED", "WIDGET_RELOAD", "WIDGET_CREATED", "WIDGET_DELETED"]): Discriminator event type literal.
      widget_id (str | None): Optional target widget UUID string.
  """

  model_config = ConfigDict(extra="allow")

  type: Literal["WIDGET_UPDATED", "WIDGET_RELOAD", "WIDGET_CREATED", "WIDGET_DELETED"]
  widget_id: str | None = None


class WsCursorMovedMessage(BaseModel):
  """
  WebSocket client message broadcasting a collaborator cursor position update.

  Attributes:
      type (Literal["CURSOR_MOVED"]): Discriminator event type literal.
      x (float): Normalized horizontal cursor coordinate.
      y (float): Normalized vertical cursor coordinate.
  """

  model_config = ConfigDict(extra="allow")

  type: Literal["CURSOR_MOVED"]
  x: float = 0.0
  y: float = 0.0


class WsPingMessage(BaseModel):
  """
  WebSocket client heartbeat or generic typed collaboration event message.

  Attributes:
      type (str): Collaboration message type identifier.
      event (str | None): Optional secondary event sub-type label.
  """

  model_config = ConfigDict(extra="allow")

  type: str
  event: str | None = None


type WsClientMessage = WsLayoutUpdatedMessage | WsWidgetUpdatedMessage | WsCursorMovedMessage | WsPingMessage
"""Discriminated union of validated incoming WebSocket client messages."""

_WS_MESSAGE_ADAPTER: TypeAdapter[WsClientMessage] = TypeAdapter(WsClientMessage)


def _validate_normalized_ws_dict_result(normalized: JsonObject) -> AppResult[JsonObject]:
  """
  Validates a normalized dictionary against `_WS_MESSAGE_ADAPTER` and returns `AppResult[JsonObject]`.

  Args:
      normalized (JsonObject): Normalized incoming WebSocket payload dictionary.

  Returns:
      AppResult[JsonObject]: `Ok(dumped)` when valid, or `Err(AppError)` on Pydantic validation error.
  """
  try:
    validated = _WS_MESSAGE_ADAPTER.validate_python(normalized)
    dumped: JsonObject = validated.model_dump(exclude_none=True)
    return Ok(dumped)
  except ValidationError as exc:
    return Err(
      AppError(
        code=ErrorCode.VALIDATION_ERROR,
        message=f"Invalid WebSocket message schema: {exc}",
        status_code=400,
      )
    )


def validate_ws_client_message_result(raw_data: JsonValue) -> AppResult[JsonObject]:
  """
  Validates an incoming WebSocket JSON payload against `WsClientMessage` or `event`-keyed collaboration messages.

  Args:
      raw_data (JsonValue): Parsed JSON value from `websocket.receive_json()`.

  Returns:
      AppResult[JsonObject]: `Ok(validated_dict)` or `Err(AppError)` if malformed.
  """
  if not isinstance(raw_data, dict):
    return Err(
      AppError(
        code=ErrorCode.VALIDATION_ERROR,
        message="WebSocket message must be a JSON object.",
        status_code=400,
      )
    )
  if "type" not in raw_data and "event" in raw_data and isinstance(raw_data["event"], str):
    normalized = dict(raw_data)
    normalized["type"] = str(raw_data["event"])
  else:
    normalized = dict(raw_data)

  return _validate_normalized_ws_dict_result(normalized)


async def authorize_ws_session_result(
  token: str | None,
  dashboard_id: UUID,
  db: AsyncSession,
) -> AppResult[User]:
  """
  Authenticates the WebSocket query token and verifies `VIEW` access to `dashboard_id`,

  returning `Ok(user)` or `Err(AppError)` carrying `ws_close_code` and `ws_reason` in `details`.

  Args:
      token (str | None): JWT access token provided via query parameter.
      dashboard_id (UUID): Target dashboard UUID.
      db (AsyncSession): Active PostgreSQL async session.

  Returns:
      AppResult[User]: `Ok(User)` if authorized, or `Err(AppError)` with WebSocket close metadata.
  """
  if not token:
    return Err(
      AppError(
        code=ErrorCode.AUTHENTICATION_ERROR,
        message="Missing authentication token",
        status_code=401,
        details={"ws_close_code": 4401, "ws_reason": "Unauthorized: Missing authentication token"},
      )
    )

  auth_res = await deps.authenticate_bearer_token(token, db)
  if isinstance(auth_res, Err):
    raw_reason = auth_res.error.details.get("ws_reason", "Unauthorized: Could not validate credentials")
    ws_reason = str(raw_reason) if raw_reason is not None else "Unauthorized: Could not validate credentials"
    return Err(
      AppError(
        code=auth_res.error.code,
        message=auth_res.error.message,
        status_code=401,
        details={"ws_close_code": 4401, "ws_reason": ws_reason},
      )
    )

  user = auth_res.value
  try:
    access_res = await dashboard_service.access_policy.get_dashboard_with_access_result(
      dashboard_id=dashboard_id,
      current_user=user,
      db=db,
      required_level="VIEW",
    )
  except (SQLAlchemyError, ValueError, RuntimeError) as exc:
    logger.warning(f"WebSocket access check failed ({type(exc).__name__}): {exc}")
    return Err(
      AppError(
        code=ErrorCode.AUTHORIZATION_ERROR,
        message="Access denied to dashboard",
        status_code=403,
        details={"ws_close_code": 4403, "ws_reason": "Forbidden: Access denied to dashboard"},
      )
    )

  if isinstance(access_res, Err):
    return Err(
      AppError(
        code=access_res.error.code,
        message=access_res.error.message,
        status_code=403,
        details={"ws_close_code": 4403, "ws_reason": f"Forbidden: {access_res.error.message}"},
      )
    )

  return Ok(user)


async def receive_ws_frame_result(websocket: WebSocket) -> AppResult[JsonValue]:
  """
  Receives a single JSON frame from `websocket` wrapped in `AppResult[JsonValue]`.

  Args:
      websocket (WebSocket): Active client WebSocket connection.

  Returns:
      AppResult[JsonValue]: `Ok(payload)` when a JSON frame arrives, or `Err(AppError)` on disconnect/transport error.
  """
  try:
    payload: JsonValue = await websocket.receive_json()
    return Ok(payload)
  except (WebSocketDisconnect, SQLAlchemyError, ValueError, RuntimeError) as exc:
    return Err(
      AppError(
        code=ErrorCode.DATABASE_UNAVAILABLE,
        message=f"WebSocket closed or transport error: {exc}",
        status_code=499,
      )
    )


async def broadcast_ws_message_result(
  dash_key: str,
  payload: Mapping[str, JsonValue | CollaboratorMetadataDict | list[CollaboratorMetadataDict]],
  sender: WebSocket | None = None,
) -> AppResult[None]:
  """
  Broadcasts a validated collaboration or presence message to peers on `dash_key` wrapped in `AppResult`.

  Args:
      dash_key (str): Stringified dashboard UUID channel key.
      payload (Mapping[str, JsonValue | CollaboratorMetadataDict | list[CollaboratorMetadataDict]]):
          Validated JSON or collaborator presence payload dictionary.
      sender (WebSocket | None): Optional originating client socket excluded from echo.

  Returns:
      AppResult[None]: `Ok(None)` when broadcast completes, or `Err(AppError)` on unexpected failure.
  """
  try:
    await ws_manager.broadcast(dash_key, payload, sender=sender)
    return Ok(None)
  except (RuntimeError, ValueError, OSError) as exc:
    logger.warning(f"WebSocket broadcast failed on {dash_key}: {exc}")
    return Err(
      AppError(
        code=ErrorCode.INTERNAL_ERROR,
        message=f"Broadcast failure: {exc}",
        status_code=500,
      )
    )


async def broadcast_presence_disconnect_result(dash_key: str, websocket: WebSocket) -> AppResult[bool]:
  """
  Disconnects `websocket` from `dash_key` and broadcasts `USER_LEFT` presence state wrapped in `AppResult[bool]`.

  Args:
      dash_key (str): Stringified dashboard UUID key.
      websocket (WebSocket): Disconnecting client WebSocket instance.

  Returns:
      AppResult[bool]: `Ok(True)` if user presence was tracked and broadcast, `Ok(False)` if untracked, or `Err`.
  """
  user_meta = ws_manager.disconnect(dash_key, websocket)
  if not user_meta:
    return Ok(False)

  bcast_res = await broadcast_ws_message_result(
    dash_key,
    {
      "type": "USER_LEFT",
      "user": user_meta,
      "active_users": ws_manager.get_active_users(dash_key),
    },
  )
  if isinstance(bcast_res, Err):
    return bcast_res
  return Ok(True)


async def _disconnect_and_broadcast_user_left(dash_key: str, websocket: WebSocket) -> None:
  """
  Compatibility wrapper delegating disconnect + `USER_LEFT` broadcast to `broadcast_presence_disconnect_result`.

  Args:
      dash_key (str): Stringified dashboard UUID key.
      websocket (WebSocket): Disconnecting client WebSocket instance.
  """
  _ = await broadcast_presence_disconnect_result(dash_key, websocket)


@router.websocket("/dashboards/{dashboard_id}")
async def dashboard_websocket_endpoint(
  websocket: WebSocket,
  dashboard_id: UUID,
  db: Annotated[AsyncSession, Depends(get_db)],
  token: Annotated[str | None, Query()] = None,
) -> None:
  """
  WebSocket endpoint facilitating real-time collaborator presence and widget events.

  Requires an active JWT token query parameter and VIEW permissions to the dashboard.

  Args:
      websocket (WebSocket): Incoming client WebSocket connection.
      dashboard_id (UUID): ID of the dashboard being observed or edited.
      db (AsyncSession): PostgreSQL async database session.
      token (str | None): JWT access token provided as a query parameter.
  """
  session_res = await authorize_ws_session_result(token=token, dashboard_id=dashboard_id, db=db)
  if isinstance(session_res, Err):
    raw_code = session_res.error.details.get("ws_close_code", 4401)
    close_code = int(raw_code) if isinstance(raw_code, int) else 4401
    raw_reason = session_res.error.details.get("ws_reason", session_res.error.message)
    close_reason = str(raw_reason) if raw_reason is not None else "Unauthorized"
    await websocket.close(code=close_code, reason=close_reason)
    return

  user = session_res.value
  dash_key = str(dashboard_id)
  await ws_manager.connect(
    dash_key,
    websocket,
    user_id=str(user.id),
    email=user.email,
    role=user.role,
  )

  while True:
    frame_res = await receive_ws_frame_result(websocket)
    if isinstance(frame_res, Err):
      await broadcast_presence_disconnect_result(dash_key, websocket)
      break

    validated_msg = validate_ws_client_message_result(frame_res.value)
    if isinstance(validated_msg, Ok):
      await broadcast_ws_message_result(dash_key, validated_msg.value, sender=websocket)
    else:
      logger.warning(f"Dropped invalid WebSocket payload on {dash_key}: {validated_msg.error.message}")

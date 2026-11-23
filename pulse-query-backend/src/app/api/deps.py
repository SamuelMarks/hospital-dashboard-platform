"""
API Dependencies Module.

This module defines reusable dependencies for FastAPI path operations.
Primarily, it handles authentication logic: extracting the bearer token,
decoding the JWT, validating the payload, and retrieving the corresponding
user from the database.
"""

from collections.abc import Awaitable, Callable
from typing import Annotated
from uuid import UUID

from fastapi import Depends, Query, status
from fastapi.security import OAuth2PasswordBearer
from jose import JWTError, jwt
from pydantic import ValidationError
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession
from starlette.requests import HTTPConnection

from app.core.config import settings
from app.core.i18n import get_translated_message
from app.core.result import AppError, AppResult, Err, ErrorCode, Ok, unwrap_or_raise_http
from app.database.postgres import get_db
from app.models.dashboard import Dashboard
from app.models.user import User
from app.schemas.token import TokenPayload
from app.services.dashboard_collaborators import PermissionLevel
from app.services.dashboard_service import dashboard_service

# 1. Define the OAuth2 Schemes
oauth2_scheme = OAuth2PasswordBearer(tokenUrl=f"{settings.API_V1_STR}/auth/login", auto_error=False)
oauth2_scheme_optional = oauth2_scheme


async def resolve_user_from_token_result(token: str, db: AsyncSession) -> AppResult[User]:
  """
  Validates a JWT token string, verifies active status, and returns an `AppResult[User]`.

  Args:
      token (str): Raw JWT token string.
      db (AsyncSession): Active asynchronous database session.

  Returns:
      AppResult[User]: `Ok(user)` if valid and active, or `Err(AppError)` with reason details.
  """
  cred_err_msg = get_translated_message(None, "error.credentials_validation_failed", "Could not validate credentials")
  try:
    payload = jwt.decode(token, settings.SECRET_KEY, algorithms=[settings.ALGORITHM])
    raw_sub = payload.get("sub")
    user_id_str: str | None = raw_sub if isinstance(raw_sub, str) else None
    if user_id_str is None:
      return Err(
        AppError(
          code=ErrorCode.AUTHENTICATION_ERROR,
          message=cred_err_msg,
          status_code=status.HTTP_401_UNAUTHORIZED,
          details={"ws_reason": "Unauthorized: Invalid token payload"},
        )
      )

    token_data = TokenPayload(sub=UUID(user_id_str))
  except (JWTError, ValidationError, ValueError):
    return Err(
      AppError(
        code=ErrorCode.AUTHENTICATION_ERROR,
        message=cred_err_msg,
        status_code=status.HTTP_401_UNAUTHORIZED,
        details={"ws_reason": "Unauthorized: Could not validate credentials"},
      )
    )

  result = await db.execute(select(User).where(User.id == token_data.sub))
  user = result.scalars().first()

  if user is None:
    return Err(
      AppError(
        code=ErrorCode.AUTHENTICATION_ERROR,
        message=cred_err_msg,
        status_code=status.HTTP_401_UNAUTHORIZED,
        details={"ws_reason": "Unauthorized: Inactive or non-existent user"},
      )
    )

  if not user.is_active:
    return Err(
      AppError(
        code=ErrorCode.AUTH_INACTIVE_USER,
        message=get_translated_message(None, "error.inactive_user", "Inactive user"),
        status_code=status.HTTP_400_BAD_REQUEST,
        details={"ws_reason": "Unauthorized: Inactive or non-existent user"},
      )
    )

  return Ok(user)


authenticate_bearer_token = resolve_user_from_token_result


async def _resolve_user_from_token(token: str, db: AsyncSession) -> User:
  """
  Validates a JWT token string, verifies active status, and resolves the User record.

  Args:
      token (str): Raw JWT token string.
      db (AsyncSession): Active asynchronous database session.

  Returns:
      User: Verified SQLAlchemy User model instance.

  Raises:
      HTTPException: 401 Unauthorized on invalid/expired token, 400 on inactive user.
  """
  res = await resolve_user_from_token_result(token, db)
  headers = (
    {"WWW-Authenticate": "Bearer"}
    if isinstance(res, Err) and res.error.status_code == status.HTTP_401_UNAUTHORIZED
    else None
  )
  return unwrap_or_raise_http(res, headers=headers)


_QUERY_TOKEN_ALLOWED_SUFFIXES: tuple[str, ...] = (
  "/stream",
  "/export",
  "/export/pdf",
)


def _get_http_connection(connection: HTTPConnection) -> HTTPConnection:
  """
  FastAPI sub-dependency returning the active Starlette `HTTPConnection` (HTTP `Request` or `WebSocket`).

  Args:
      connection (HTTPConnection): Injected Starlette HTTP or WebSocket connection.

  Returns:
      HTTPConnection: Active Starlette connection instance.
  """
  return connection


def _is_query_token_permitted(connection: HTTPConnection | None) -> bool:
  """
  Checks whether a `?token=` query-string credential is permitted for `connection`.

  Query-string bearer tokens are restricted strictly to SSE stream endpoints, WebSocket
  upgrades (`/ws/`), and direct browser file exports (`/export/pdf`) to prevent token
  leakage in standard REST URL logs and `Referer` headers.

  Args:
      connection (HTTPConnection | None): Active Starlette HTTP/WebSocket connection, or `None` in direct unit calls.

  Returns:
      bool: `True` if query-string token authentication is allowed on this route.
  """
  if connection is None:
    return True
  path = connection.url.path
  return "/ws/" in path or path.endswith(_QUERY_TOKEN_ALLOWED_SUFFIXES)


async def get_current_user(
  db: Annotated[AsyncSession, Depends(get_db)],
  header_token: Annotated[str | None, Depends(oauth2_scheme)] = None,
  token: Annotated[str | None, Query(description="JWT token query parameter for stream/export upgrades")] = None,
  connection: Annotated[HTTPConnection | None, Depends(_get_http_connection)] = None,
) -> User:
  """
  Dependency that resolves the current authenticated user from a JWT token.

  Accepts Authorization Bearer header on all routes, and restricts `?token=` query tokens
  strictly to WebSocket, SSE streaming, and direct browser export endpoints.

  Args:
      db (AsyncSession): The database session dependency.
      header_token (str | None): The OAuth2 access token extracted from the request header.
      token (str | None): Optional JWT token supplied via URL query string.
      connection (HTTPConnection | None): Active HTTP or WebSocket connection context.

  Returns:
      User: The SQLAlchemy model instance of the authenticated user.

  Raises:
      HTTPException: 401 Unauthorized if token missing/disallowed/invalid, 400 if user inactive.
  """
  allowed_query_token = token if _is_query_token_permitted(connection) else None
  active_token = header_token or allowed_query_token
  if not active_token:
    accept_lang = connection.headers.get("accept-language") if connection is not None else None
    cred_err_msg = get_translated_message(
      accept_lang, "error.credentials_validation_failed", "Could not validate credentials"
    )
    missing_res: AppResult[User] = Err(
      AppError(
        code=ErrorCode.AUTHENTICATION_ERROR,
        message=cred_err_msg,
        status_code=status.HTTP_401_UNAUTHORIZED,
      )
    )
    return unwrap_or_raise_http(missing_res, headers={"WWW-Authenticate": "Bearer"})
  return await _resolve_user_from_token(active_token, db)


get_current_user_from_header_or_query = get_current_user


async def get_optional_current_user(
  db: Annotated[AsyncSession, Depends(get_db)],
  header_token: Annotated[str | None, Depends(oauth2_scheme)] = None,
  token: Annotated[str | None, Query(description="JWT token query parameter for stream/export upgrades")] = None,
  connection: Annotated[HTTPConnection | None, Depends(_get_http_connection)] = None,
) -> User | None:
  """
  Dependency that resolves the current authenticated user if a permitted token is provided,

  or returns `None` when no credentials are supplied.

  Args:
      db (AsyncSession): The database session dependency.
      header_token (str | None): Optional OAuth2 access token extracted from the request header.
      token (str | None): Optional JWT token supplied via URL query string.
      connection (HTTPConnection | None): Active HTTP or WebSocket connection context.

  Returns:
      User | None: Authenticated `User` model instance if a valid token is present, otherwise `None`.
  """
  allowed_query_token = token if _is_query_token_permitted(connection) else None
  active_token = header_token or allowed_query_token
  if not active_token:
    return None
  return await _resolve_user_from_token(active_token, db)


def check_user_role_result(current_user: User, allowed_roles: tuple[str, ...]) -> AppResult[User]:
  """
  Validates that `current_user` holds one of `allowed_roles` or super-admin privileges.

  Args:
      current_user (User): Authenticated user entity.
      allowed_roles (tuple[str, ...]): Permitted role names.

  Returns:
      AppResult[User]: `Ok(current_user)` if authorized, else `Err(AppError)` with `AUTH_INSUFFICIENT_ROLE`.
  """
  if current_user.is_admin or current_user.role == "SUPER_ADMIN":
    return Ok(current_user)

  if current_user.role not in allowed_roles:
    return Err(
      AppError(
        code=ErrorCode.AUTH_INSUFFICIENT_ROLE,
        message="Insufficient role permissions for this hospital operation",
        status_code=status.HTTP_403_FORBIDDEN,
      )
    )
  return Ok(current_user)


def require_role(*allowed_roles: str) -> Callable[..., Awaitable[User]]:
  """
  Factory returning a dependency that enforces granular hospital RBAC roles.

  Super administrators bypass role restrictions.

  Args:
      *allowed_roles (str): Role names permitted to access the path operation.

  Returns:
      Callable[..., Awaitable[User]]: Async dependency function accepting current_user and returning User.
  """

  async def role_checker(
    current_user: Annotated[User, Depends(get_current_user)],
  ) -> User:
    """
    Validates that the current user has one of the allowed roles or is super admin.

    Args:
        current_user (User): Authenticated user.

    Returns:
        User: Verified user instance.

    Raises:
        HTTPException: 403 Forbidden if user lacks required role.
    """
    return unwrap_or_raise_http(check_user_role_result(current_user, allowed_roles))

  return role_checker


async def get_dashboard_with_access_result(
  dashboard_id: UUID,
  current_user: User,
  db: AsyncSession,
  required_level: PermissionLevel = "VIEW",
  accept_language: str | None = None,
) -> AppResult[tuple[Dashboard, str]]:
  """
  Verifies that the user has the required access level to the dashboard, returning an explicit `AppResult`.

  Args:
      dashboard_id (UUID): Target dashboard ID.
      current_user (User): Requesting user.
      db (AsyncSession): Database session.
      required_level (PermissionLevel): Minimum required permission ('VIEW', 'EDIT', 'OWNER').
      accept_language (str | None): Language preference.

  Returns:
      AppResult[tuple[Dashboard, str]]: `Ok((dashboard, permission_level))` or `Err(AppError)`.
  """
  return await dashboard_service.access_policy.get_dashboard_with_access_result(
    dashboard_id=dashboard_id,
    current_user=current_user,
    db=db,
    required_level=required_level,
    accept_language=accept_language,
  )


async def get_dashboard_with_access(
  dashboard_id: UUID,
  current_user: User,
  db: AsyncSession,
  required_level: PermissionLevel = "VIEW",
  accept_language: str | None = None,
) -> tuple[Dashboard, str]:
  """
  Verifies that the user has the required access level to the dashboard.

  Args:
      dashboard_id (UUID): Target dashboard ID.
      current_user (User): Requesting user.
      db (AsyncSession): Database session.
      required_level (PermissionLevel): Minimum required permission ('VIEW', 'EDIT', 'OWNER').
      accept_language (str | None): Language preference.

  Returns:
      tuple[Dashboard, str]: The dashboard and the resolved permission level ('OWNER', 'EDIT', 'VIEW').
  """
  res = await get_dashboard_with_access_result(
    dashboard_id=dashboard_id,
    current_user=current_user,
    db=db,
    required_level=required_level,
    accept_language=accept_language,
  )
  return unwrap_or_raise_http(res)

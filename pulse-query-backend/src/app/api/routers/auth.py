"""
Authentication API Router.

Handles user registration, login, `HttpOnly; Secure; SameSite=Strict` refresh-cookie
rotation, session revocation, password reset flows, and profile management by
delegating domain logic to `AuthService`.
"""

from typing import Annotated

from fastapi import APIRouter, Body, Cookie, Depends, Header, Response, status
from fastapi.security import OAuth2PasswordRequestForm
from sqlalchemy.ext.asyncio import AsyncSession

from app.api import deps
from app.core.result import unwrap_or_raise_http
from app.database.postgres import get_db
from app.models.user import User
from app.schemas.token import (
  ForgotPasswordRequest,
  PasswordResetResponse,
  RefreshTokenRequest,
  ResetPasswordRequest,
  Token,
)
from app.schemas.user import UserCreate, UserResponse
from app.services.auth_service import auth_service
from app.services.email import EmailNotificationService, get_email_service

router = APIRouter()

REFRESH_COOKIE_NAME = "pulse_refresh_token"
REFRESH_COOKIE_PATH = "/api/v1/auth"
REFRESH_COOKIE_MAX_AGE_SECONDS = 7 * 24 * 60 * 60


def _set_refresh_token_cookie(response: Response, refresh_token: str | None) -> None:
  """
  Attaches a hardened `HttpOnly; Secure; SameSite=Strict` refresh token cookie to `response`.

  Args:
      response (Response): Outgoing FastAPI HTTP response.
      refresh_token (str | None): Issued or rotated refresh token JWT string.
  """
  if refresh_token:
    response.set_cookie(
      key=REFRESH_COOKIE_NAME,
      value=refresh_token,
      httponly=True,
      secure=True,
      samesite="strict",
      max_age=REFRESH_COOKIE_MAX_AGE_SECONDS,
      path=REFRESH_COOKIE_PATH,
    )


def _clear_refresh_token_cookie(response: Response) -> None:
  """
  Expires the `HttpOnly; Secure; SameSite=Strict` refresh token cookie on `response`.

  Args:
      response (Response): Outgoing FastAPI HTTP response.
  """
  response.delete_cookie(
    key=REFRESH_COOKIE_NAME,
    path=REFRESH_COOKIE_PATH,
    httponly=True,
    secure=True,
    samesite="strict",
  )


@router.post("/register", response_model=UserResponse)
async def register_user(
  user_in: UserCreate,
  db: Annotated[AsyncSession, Depends(get_db)],
  accept_language: str | None = Header(None, alias="Accept-Language"),
) -> User:
  """
  Registers a new user in the system and provisions their default dashboard.

  Args:
      user_in (UserCreate): The payload containing email and password.
      db (AsyncSession): Database session.
      accept_language (str | None): Optional HTTP `Accept-Language` header for localized error messages.

  Returns:
      User: The newly created user object.
  """
  res = await auth_service.register_user_result(user_in, db, accept_language=accept_language)
  return unwrap_or_raise_http(res)


@router.post("/login", response_model=Token)
async def login_access_token(
  response: Response,
  form_data: Annotated[OAuth2PasswordRequestForm, Depends()],
  db: Annotated[AsyncSession, Depends(get_db)],
  accept_language: str | None = Header(None, alias="Accept-Language"),
) -> Token:
  """
  OAuth2 compatible token login issuing an access token and setting an `HttpOnly; Secure; SameSite=Strict` refresh cookie.

  Args:
      response (Response): Outgoing FastAPI HTTP response for setting the `HttpOnly` refresh cookie.
      form_data (OAuth2PasswordRequestForm): Login credentials (`username=email`).
      db (AsyncSession): Database session.
      accept_language (str | None): Optional HTTP `Accept-Language` header for localized error messages.

  Returns:
      Token: Access and refresh tokens.
  """
  res = await auth_service.login_access_token_result(
    username=form_data.username,
    password=form_data.password,
    db=db,
    accept_language=accept_language,
  )
  token = unwrap_or_raise_http(res)
  _set_refresh_token_cookie(response, token.refresh_token)
  return token


@router.post("/refresh", response_model=Token)
async def refresh_access_token(
  response: Response,
  db: Annotated[AsyncSession, Depends(get_db)],
  payload: Annotated[RefreshTokenRequest | None, Body()] = None,
  refresh_cookie: Annotated[str | None, Cookie(alias=REFRESH_COOKIE_NAME)] = None,
) -> Token:
  """
  Rotates an active refresh token supplied via `HttpOnly` cookie (or native client JSON body)

  and issues a new access token and rotated `HttpOnly; Secure; SameSite=Strict` refresh cookie.

  Args:
      response (Response): Outgoing FastAPI HTTP response for rotating the `HttpOnly` refresh cookie.
      db (AsyncSession): PostgreSQL async database session.
      payload (RefreshTokenRequest | None): Optional JSON refresh token body for native mobile/desktop clients.
      refresh_cookie (str | None): `HttpOnly` refresh token cookie sent by browser clients.

  Returns:
      Token: New rotated access and refresh tokens.
  """
  effective_token = (payload.refresh_token if payload and payload.refresh_token else None) or refresh_cookie
  res = await auth_service.refresh_access_token_result(
    RefreshTokenRequest(refresh_token=effective_token),
    db,
  )
  rotated = unwrap_or_raise_http(res)
  _set_refresh_token_cookie(response, rotated.refresh_token)
  return rotated


@router.post("/revoke", status_code=status.HTTP_204_NO_CONTENT)
async def revoke_session(
  response: Response,
  db: Annotated[AsyncSession, Depends(get_db)],
  payload: Annotated[RefreshTokenRequest | None, Body()] = None,
  refresh_cookie: Annotated[str | None, Cookie(alias=REFRESH_COOKIE_NAME)] = None,
) -> None:
  """
  Revokes an active refresh token session from cookie or JSON body and clears the `HttpOnly` cookie.

  Args:
      response (Response): Outgoing FastAPI HTTP response for expiring the `HttpOnly` refresh cookie.
      db (AsyncSession): PostgreSQL async database session.
      payload (RefreshTokenRequest | None): Optional JSON refresh token body for native clients.
      refresh_cookie (str | None): `HttpOnly` refresh token cookie sent by browser clients.
  """
  effective_token = (payload.refresh_token if payload and payload.refresh_token else None) or refresh_cookie
  await auth_service.revoke_session_result(RefreshTokenRequest(refresh_token=effective_token), db)
  _clear_refresh_token_cookie(response)


@router.post("/forgot-password", response_model=PasswordResetResponse)
async def forgot_password(
  payload: ForgotPasswordRequest,
  db: Annotated[AsyncSession, Depends(get_db)],
  email_service: Annotated[EmailNotificationService, Depends(get_email_service)],
) -> PasswordResetResponse:
  """
  Generates a secure password reset token and dispatches reset instructions.

  Args:
      payload (ForgotPasswordRequest): Email address of requesting user.
      db (AsyncSession): PostgreSQL async database session.
      email_service (EmailNotificationService): Transactional email service dependency.

  Returns:
      PasswordResetResponse: Confirmation message (reset token omitted from response).
  """
  res = await auth_service.forgot_password_result(payload, db, email_service)
  return unwrap_or_raise_http(res)


@router.post("/reset-password", response_model=PasswordResetResponse)
async def reset_password(
  payload: ResetPasswordRequest,
  db: Annotated[AsyncSession, Depends(get_db)],
) -> PasswordResetResponse:
  """
  Resets user account password and revokes existing sessions.

  Args:
      payload (ResetPasswordRequest): Reset token and new password.
      db (AsyncSession): PostgreSQL async database session.

  Returns:
      PasswordResetResponse: Success confirmation message.
  """
  res = await auth_service.reset_password_result(payload, db)
  return unwrap_or_raise_http(res)


@router.get("/me", response_model=UserResponse)
async def read_users_me(current_user: Annotated[User, Depends(deps.get_current_user)]) -> User:
  """
  Fetches the current logged in user profile.

  Args:
      current_user (User): Authenticated user.

  Returns:
      User: Current user model instance.
  """
  return current_user

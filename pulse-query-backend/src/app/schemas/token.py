"""Token schemas for authentication payloads."""

from uuid import UUID

from pydantic import BaseModel, Field


class Token(BaseModel):
  """OAuth2 access and refresh token response payload."""

  access_token: str
  token_type: str = "bearer"
  refresh_token: str | None = None
  expires_in: int = 3600


class TokenPayload(BaseModel):
  """Decoded JWT payload used by auth dependencies."""

  sub: UUID | None = None


class RefreshTokenRequest(BaseModel):
  """Payload requesting rotation or revocation of an active refresh token (optional when sent via HttpOnly cookie)."""

  refresh_token: str | None = None


class ForgotPasswordRequest(BaseModel):
  """Payload requesting a time-bound password reset token."""

  email: str


class ResetPasswordRequest(BaseModel):
  """Payload supplying reset token and the replacement password."""

  token: str
  new_password: str = Field(min_length=1, max_length=128)


class PasswordResetResponse(BaseModel):
  """Status confirmation after password reset or email dispatch."""

  message: str
  reset_token: str | None = None

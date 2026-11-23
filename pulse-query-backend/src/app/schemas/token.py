"""Token schemas for authentication payloads."""

from uuid import UUID

from pydantic import BaseModel, Field


class Token(BaseModel):
  """
  OAuth2 access and refresh token response payload.

  Attributes:
      access_token (str): Signed JWT bearer access token.
      token_type (str): OAuth2 token scheme (`'bearer'`).
      refresh_token (str | None): Optional rotating refresh token.
      expires_in (int): Access token lifetime in seconds.
  """

  access_token: str = Field(..., description="Signed JWT bearer access token.")
  token_type: str = Field(default="bearer", description="OAuth2 token scheme ('bearer').")
  refresh_token: str | None = Field(default=None, description="Optional rotating refresh token.")
  expires_in: int = Field(default=3600, description="Access token lifetime in seconds.")


class TokenPayload(BaseModel):
  """
  Decoded JWT payload used by authentication dependencies.

  Attributes:
      sub (UUID | None): Subject user UUID encoded in the JWT `'sub'` claim.
  """

  sub: UUID | None = Field(default=None, description="Subject user UUID encoded in the JWT 'sub' claim.")


class RefreshTokenRequest(BaseModel):
  """
  Payload requesting rotation or revocation of an active refresh token.

  Attributes:
      refresh_token (str | None): Optional refresh token string (omitted when sent via HttpOnly cookie).
  """

  refresh_token: str | None = Field(
    default=None,
    description="Optional refresh token string when not supplied via HttpOnly cookie.",
  )


class ForgotPasswordRequest(BaseModel):
  """
  Payload requesting a time-bound password reset token.

  Attributes:
      email (str): Account email address requesting password recovery.
  """

  email: str = Field(..., description="Account email address requesting password recovery.")


class ResetPasswordRequest(BaseModel):
  """
  Payload supplying a password reset token and replacement password.

  Attributes:
      token (str): Signed time-bound password reset token.
      new_password (str): Replacement plaintext password (`1`-`128` chars) to hash and store.
  """

  token: str = Field(..., description="Signed time-bound password reset token.")
  new_password: str = Field(..., min_length=1, max_length=128, description="Replacement password (1-128 characters).")


class PasswordResetResponse(BaseModel):
  """
  Status confirmation after password reset or recovery email dispatch.

  Attributes:
      message (str): Localized status confirmation message.
      reset_token (str | None): Optional development/test reset token when SMTP is unconfigured.
  """

  message: str = Field(..., description="Localized status confirmation message.")
  reset_token: str | None = Field(
    default=None,
    description="Optional development/test reset token when SMTP is unconfigured.",
  )

"""User-related API schemas."""

from uuid import UUID

from pydantic import BaseModel, ConfigDict, EmailStr, Field


class UserCreate(BaseModel):
  """
  Payload for registering a new user account.

  Attributes:
      email (EmailStr): Unique email address for login and notifications.
      password (str): Plaintext account password (`1`-`128` chars) hashed prior to storage.
      language_preference (str): Preferred ISO language code (`'en'`, `'es'`, or `'fr'`).
  """

  email: EmailStr = Field(..., description="Unique email address for login and notifications.")
  password: str = Field(..., min_length=1, max_length=128, description="Account password (1-128 characters).")
  language_preference: str = Field(
    default="en",
    description="Preferred UI and API locale ('en', 'es', or 'fr').",
  )


class UserResponse(BaseModel):
  """
  Public representation of a registered user returned by the API.

  Attributes:
      id (UUID): Unique user UUID.
      email (EmailStr): Registered user email address.
      is_active (bool): True when the account is active and permitted to authenticate.
      is_admin (bool): True when the user holds administrative privileges.
      role (str): Assigned clinical/administrative RBAC role identifier.
      language_preference (str): Preferred ISO language code (`'en'`, `'es'`, or `'fr'`).
  """

  id: UUID = Field(..., description="Unique database UUID of the user.")
  email: EmailStr = Field(..., description="Registered email address of the user.")
  is_active: bool = Field(..., description="True when the user account is active.")
  is_admin: bool = Field(..., description="True when the user holds administrative privileges.")
  role: str = Field(default="DATA_ANALYST", description="Assigned clinical or administrative RBAC role.")
  language_preference: str = Field(
    default="en",
    description="Preferred UI and API locale ('en', 'es', or 'fr').",
  )

  model_config = ConfigDict(from_attributes=True)


class UserRoleUpdate(BaseModel):
  """
  Payload for updating a user's clinical/administrative RBAC role.

  Attributes:
      role (str): Target RBAC `Role` identifier (e.g., `'ATTENDING_PHYSICIAN'`, `'SUPER_ADMIN'`).
  """

  role: str = Field(..., description="Target clinical or administrative RBAC role identifier.")


class UserStatusUpdate(BaseModel):
  """
  Payload for activating or deactivating a user account.

  Attributes:
      is_active (bool): Target active account status flag.
  """

  is_active: bool = Field(..., description="Target active account status flag.")

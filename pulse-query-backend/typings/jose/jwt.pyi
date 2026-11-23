"""Type stubs for `jose.jwt`."""

from collections.abc import Mapping, Sequence

ClaimValue = str | int | float | bool | Sequence[str] | Mapping[str, object] | object | None

def encode(
  claims: Mapping[str, ClaimValue],
  key: str | bytes,
  algorithm: str = "HS256",
  headers: Mapping[str, ClaimValue] | None = None,
  access_token: str | None = None,
) -> str:
  """Encodes `claims` into a signed JWT string."""

def decode(
  token: str | bytes,
  key: str | bytes,
  algorithms: Sequence[str] | str | None = None,
  options: Mapping[str, bool | int] | None = None,
  audience: str | None = None,
  issuer: str | Sequence[str] | None = None,
  subject: str | None = None,
  access_token: str | None = None,
) -> dict[str, ClaimValue]:
  """Decodes and verifies a signed JWT string into a claims dictionary."""

def get_unverified_claims(token: str | bytes) -> dict[str, ClaimValue]:
  """Extracts claims from a JWT without verifying the cryptographic signature."""

def get_unverified_header(token: str | bytes) -> dict[str, str]:
  """Extracts header fields from a JWT without verifying the signature."""

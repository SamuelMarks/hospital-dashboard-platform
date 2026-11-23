"""Type stubs for `python-jose` (`jose`)."""

from jose import jwt as jwt

class JOSEError(Exception):
  """Base exception raised by `python-jose` operations."""

class JWTError(JOSEError):
  """Exception raised when JWT encoding, decoding, or signature verification fails."""

class ExpiredSignatureError(JWTError):
  """Exception raised when a JWT `exp` claim has expired."""

class JWTClaimsError(JWTError):
  """Exception raised when a JWT claim fails validation."""

__all__ = ["ExpiredSignatureError", "JOSEError", "JWTClaimsError", "JWTError", "jwt"]

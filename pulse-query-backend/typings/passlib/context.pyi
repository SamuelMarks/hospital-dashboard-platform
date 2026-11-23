"""Type stubs for `passlib.context`."""

from collections.abc import Sequence

class CryptContext:
  """Password hashing and verification context manager."""

  def __init__(
    self,
    schemes: Sequence[str] | str | None = None,
    deprecated: Sequence[str] | str | None = None,
  ) -> None:
    """Initializes a `CryptContext` with the specified hashing `schemes`."""

  def hash(self, secret: str | bytes) -> str:
    """Hashes `secret` using the default configured scheme."""

  def verify(self, secret: str | bytes, hash: str | bytes | None) -> bool:
    """Verifies `secret` against a stored cryptographic `hash`."""

__all__ = ["CryptContext"]

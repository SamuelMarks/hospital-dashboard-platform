"""Admin configuration settings."""

import uuid

from sqlalchemy import String
from sqlalchemy.dialects.postgresql import JSONB, UUID
from sqlalchemy.orm import Mapped, mapped_column

from app.database.postgres import Base
from app.schemas.json_types import JsonValue


class AdminSetting(Base):
  """
  SQLAlchemy model representing a system-wide setting.

  Attributes:
      id (uuid.UUID): Primary-key UUID of the persisted setting row.
      setting_key (str): Unique configuration key name.
      setting_value (JsonValue): JSONB-encoded configuration value.
  """

  __tablename__ = "admin_settings"

  id: Mapped[uuid.UUID] = mapped_column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
  setting_key: Mapped[str] = mapped_column(String, unique=True, index=True, nullable=False)
  setting_value: Mapped[JsonValue] = mapped_column(JSONB, nullable=True)

  def __repr__(self) -> str:
    """
    Return distinct string representation.

    Returns:
        str: Formatted `AdminSetting` debug representation.
    """
    return f"<AdminSetting {self.setting_key}>"

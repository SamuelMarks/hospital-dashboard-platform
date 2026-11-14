"""
Alembic migration ensuring the `status` column exists on the `messages` table

for existing deployments upgraded from revision `014`.

Revision ID: 015
Revises: 014
"""

from collections.abc import Sequence

from alembic import op
import sqlalchemy as sa

revision: str = "015"
down_revision: str | Sequence[str] | None = "014"
branch_labels: str | Sequence[str] | None = None
depends_on: str | Sequence[str] | None = None


def upgrade() -> None:
  """
  Idempotently add the `status` column (`VARCHAR(32) NOT NULL DEFAULT 'complete'`)

  to the `messages` table if it does not already exist.
  """
  bind = op.get_bind()
  inspector = sa.inspect(bind)
  existing_cols = {col["name"] for col in inspector.get_columns("messages")}
  if "status" not in existing_cols:
    op.add_column(
      "messages",
      sa.Column("status", sa.String(length=32), server_default="complete", nullable=False),
    )


def downgrade() -> None:
  """Remove the `status` column from the `messages` table."""
  op.drop_column("messages", "status")

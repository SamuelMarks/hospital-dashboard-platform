"""
Alembic migration creating the `experiment_jobs` table for multi-worker Arena SQL job persistence.

Revision ID: 016
Revises: 015
"""

from collections.abc import Sequence

from alembic import op
import sqlalchemy as sa
from sqlalchemy.dialects import postgresql

revision: str = "016"
down_revision: str | Sequence[str] | None = "015"
branch_labels: str | Sequence[str] | None = None
depends_on: str | Sequence[str] | None = None


def upgrade() -> None:
  """Create the `experiment_jobs` table and supporting indexes for cross-worker Arena job polling."""
  op.create_table(
    "experiment_jobs",
    sa.Column("id", postgresql.UUID(as_uuid=True), primary_key=True, nullable=False),
    sa.Column("user_id", postgresql.UUID(as_uuid=True), sa.ForeignKey("users.id"), nullable=False),
    sa.Column("status", sa.String(length=32), server_default="pending", nullable=False),
    sa.Column("prompt_text", sa.Text(), nullable=False),
    sa.Column("prompt_strategy", sa.String(length=64), nullable=True),
    sa.Column(
      "experiment_id",
      postgresql.UUID(as_uuid=True),
      sa.ForeignKey("experiment_logs.id", ondelete="SET NULL"),
      nullable=True,
    ),
    sa.Column("error_message", sa.Text(), nullable=True),
    sa.Column("created_at", sa.DateTime(timezone=True), server_default=sa.func.now(), nullable=False),
    sa.Column("updated_at", sa.DateTime(timezone=True), server_default=sa.func.now(), nullable=False),
  )
  op.create_index("ix_experiment_jobs_user_id", "experiment_jobs", ["user_id"])
  op.create_index("ix_experiment_jobs_status", "experiment_jobs", ["status"])


def downgrade() -> None:
  """Drop the `experiment_jobs` table and its indexes."""
  op.drop_index("ix_experiment_jobs_status", table_name="experiment_jobs")
  op.drop_index("ix_experiment_jobs_user_id", table_name="experiment_jobs")
  op.drop_table("experiment_jobs")

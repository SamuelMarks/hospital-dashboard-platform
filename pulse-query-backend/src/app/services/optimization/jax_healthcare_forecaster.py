r"""
Deterministic JAX Harmonic Healthcare Operational Forecaster & LiteRT INT4 Engine.

Implements the operational forecasting and systems components for hospital capacity planning:
1. Pure-JAX multi-scale 3-tap smoothing and sinusoidal-attention seasonal/post-op prior
   (`smooth_harmonic_seasonal_prior`, `forecast_seasonal_volume_multipliers`, and
   backward-compatible alias `forecast_postop_occupancy_unet_transformer`) for surgical
   recovery trajectories and seasonal hospital demand.
2. Google Cloud TFRC TPU operational data-point & annual cost estimator
   (`estimate_hospital_operational_footprint`: `beds * 365 * 10` discrete points/year).
3. On-Device ML (ODML) LiteRT `.litertlm` INT4 AWQ binary header validation and JAX
   dequantized LoRA forward-pass scoring (`score_litert_int4_prompt`).
"""

from __future__ import annotations

from pathlib import Path
import json
import struct

import jax
import jax.numpy as jnp

from app.core.result import AppError, AppResult, Err, ErrorCode, Ok
from app.schemas.optimization import TpuOperationalCostEstimate

LITERT_MAGIC_HEADER: bytes = b"LITERTLM\x00\x01"
DEFAULT_LITERT_ARTIFACT_PATH: Path = Path(__file__).resolve().parents[4] / "data" / "medgemma_4b_mpax_int4.litertlm"


def _conv1d_same_3(signal: jax.Array, kernel: jax.Array) -> jax.Array:
  """
  Applies a length-3 1D convolution with edge-replicated padding in JAX.

  Args:
      signal (jax.Array): 1D float array of shape `(T,)`.
      kernel (jax.Array): 1D convolution filter of shape `(3,)`.

  Returns:
      jax.Array: Convolved 1D array of shape `(T,)`.
  """
  padded = jnp.pad(signal, (1, 1), mode="edge")
  return jnp.convolve(padded, kernel, mode="valid")


def _self_attention_1d(hidden: jax.Array) -> jax.Array:
  r"""
  Applies scaled dot-product self-attention with sinusoidal positional encodings over a 1D sequence.

  Args:
      hidden (jax.Array): Bottleneck feature sequence of shape `(L,)`.

  Returns:
      jax.Array: Context-enriched bottleneck sequence of shape `(L,)`.
  """
  seq_len = hidden.shape[0]
  positions = jnp.linspace(0.0, 1.0, seq_len, dtype=jnp.float64)
  queries = jnp.stack([hidden, jnp.sin(jnp.pi * positions)], axis=-1)
  keys = jnp.stack([hidden, jnp.cos(jnp.pi * positions)], axis=-1)
  logits = (queries @ keys.T) / jnp.sqrt(2.0)
  weights = jax.nn.softmax(logits, axis=-1)
  return 0.65 * hidden + 0.35 * (weights @ hidden)


def smooth_harmonic_seasonal_prior(input_curve: jax.Array) -> jax.Array:
  """
  Applies symmetric 3-tap multi-resolution smoothing with sinusoidal self-attention refinement.

  Downsamples by factor 2 after local 3-tap symmetric smoothing, applies positional self-attention
  across temporal tokens, upsamples back to input resolution, and fuses the residual skip curve
  with softplus positivity projection.

  Args:
      input_curve (jax.Array): Even-length 1D operational demand or survival curve of shape `(2*K,)`.

  Returns:
      jax.Array: Positive smoothed forecast curve of shape `(2*K,)`.
  """
  with jax.enable_x64(True):
    enc_kernel = jnp.asarray([0.22, 0.56, 0.22], dtype=jnp.float64)
    dec_kernel = jnp.asarray([0.25, 0.50, 0.25], dtype=jnp.float64)

    skip_feat = jax.nn.silu(_conv1d_same_3(input_curve, enc_kernel))
    pooled = 0.5 * (skip_feat[0::2] + skip_feat[1::2])
    attended = _self_attention_1d(pooled)
    upsampled = jnp.repeat(attended, 2)
    decoded = _conv1d_same_3(upsampled, dec_kernel)
    fused = 0.60 * input_curve + 0.25 * skip_feat + 0.15 * decoded
    return jax.nn.softplus(fused)


def forecast_postop_occupancy_unet_transformer(
  median_los_days: float,
  tail_sigma: float,
) -> tuple[float, list[float]]:
  r"""
  Forecasts expected post-operative Length of Stay (LOS) and normalized 5-day carryover weights

  combining log-normal long-tail survival priors with `smooth_harmonic_seasonal_prior`.

  Args:
      median_los_days (float): Median post-operative stay in days (> 0).
      tail_sigma (float): Log-normal tail dispersion parameter $\sigma \ge 0$.

  Returns:
      tuple[float, list[float]]: `(expected_mean_los_days, five_day_carryover_kernel)`.
  """
  with jax.enable_x64(True):
    med = jnp.maximum(jnp.asarray(median_los_days, dtype=jnp.float64), 0.25)
    sig = jnp.maximum(jnp.asarray(tail_sigma, dtype=jnp.float64), 0.0)
    expected_los = float(med * jnp.exp(0.5 * jnp.square(sig)))

    lag_grid = jnp.arange(6, dtype=jnp.float64)
    raw_survival = jnp.exp(-lag_grid / jnp.maximum(expected_los * 0.68, 0.5))
    refined = smooth_harmonic_seasonal_prior(raw_survival)[:5]
    normalized = refined / jnp.sum(refined)
    return round(expected_los, 2), [round(float(w), 4) for w in normalized.tolist()]


def forecast_seasonal_volume_multipliers(
  hospital_type: str = "pediatric",
  base_surge_multiplier: float = 1.0,
) -> tuple[float, float, float]:
  """
  Forecasts `(winter_surge, spring_fall_baseline, summer_trough)` inpatient demand multipliers

  using the JAX harmonic monthly seasonality prior (`smooth_harmonic_seasonal_prior`).

  Args:
      hospital_type (str): `'pediatric'` (stronger RSV/bronchiolitis winter peak) or `'adult'`.
      base_surge_multiplier (float): User-configured surge multiplier scaling winter demand.

  Returns:
      tuple[float, float, float]: `(winter_multiplier, spring_fall_multiplier, summer_multiplier)`.
  """
  with jax.enable_x64(True):
    months = jnp.arange(12, dtype=jnp.float64)
    amp = 0.19 if hospital_type == "pediatric" else 0.12
    monthly_prior = 1.0 + amp * jnp.cos((2.0 * jnp.pi * months) / 12.0)
    smoothed = smooth_harmonic_seasonal_prior(monthly_prior)
    centered = smoothed / jnp.mean(smoothed)

    winter = float(jnp.mean(jnp.asarray([centered[11], centered[0], centered[1]]))) * base_surge_multiplier
    spring_fall = float(jnp.mean(jnp.asarray([centered[2], centered[3], centered[8], centered[9]])))
    summer = float(jnp.mean(jnp.asarray([centered[5], centered[6], centered[7]])))
    return round(winter, 3), round(spring_fall, 3), round(summer, 3)


def estimate_hospital_operational_footprint(licensed_beds: int) -> TpuOperationalCostEstimate:
  """
  Computes annual discrete operational data points and TFRC TPU spot compute cost estimates

  using the `MPAX_PROJECT_PLAN_ADDENDUM.md` formula (`beds * 365 days * 10 points/bed/day`).

  Args:
      licensed_beds (int): Number of licensed inpatient beds at the institution.

  Returns:
      TpuOperationalCostEstimate: Structured footprint and annual cloud cost summary.
  """
  safe_beds = max(int(licensed_beds), 1)
  annual_points = safe_beds * 365 * 10
  spot_hours = round(max(4.0, (float(annual_points) / 2_555_000.0) * 18.5), 2)
  annual_usd = round(spot_hours * 1.45 + (float(annual_points) / 1_000_000.0) * 12.0, 2)
  three_million_points_cap = 3_000_000
  return TpuOperationalCostEstimate(
    licensed_beds=safe_beds,
    annual_discrete_data_points=annual_points,
    under_three_million_points_target=annual_points < three_million_points_cap,
    estimated_tfrc_spot_hours_per_year=spot_hours,
    estimated_annual_gcp_storage_compute_usd=annual_usd,
  )


def _unpack_int4_awq_bytes(packed_bytes: bytes, scale: float, count: int) -> jax.Array:
  """
  Unpacks `count` signed 4-bit two's-complement AWQ weights from `packed_bytes` in JAX.

  Args:
      packed_bytes (bytes): Packed two-nibbles-per-byte INT4 payload.
      scale (float): Symmetric quantization scale factor.
      count (int): Number of scalar parameters to reconstruct.

  Returns:
      jax.Array: Dequantized 1D float64 weight array of shape `(count,)`.
  """
  raw = jnp.frombuffer(packed_bytes, dtype=jnp.uint8)
  hi_u = ((raw >> 4) & 0x0F).astype(jnp.int32)
  lo_u = (raw & 0x0F).astype(jnp.int32)
  int4_sign_bit = 8
  hi_s = jnp.where(hi_u >= int4_sign_bit, hi_u - 16, hi_u).astype(jnp.float64)
  lo_s = jnp.where(lo_u >= int4_sign_bit, lo_u - 16, lo_u).astype(jnp.float64)
  interleaved = jnp.ravel(jnp.column_stack([hi_s, lo_s]))[:count]
  return interleaved * max(float(scale), 1e-8)


def score_litert_int4_prompt(
  prompt: str,
  artifact_path: Path | None = None,
) -> AppResult[list[float]]:
  r"""
  Validates a `.litertlm` INT4 AWQ artifact and computes a 3-class use-case affinity vector in JAX.

  Reads the `LITERTLM\x00\x01` magic header, JSON metadata header, and packed 4-bit LoRA
  weights produced by `scripts/train_tpu_optimization_llm.py`, dequantizes them in JAX, and
  projects hashed token features of `prompt` onto `[service_unit, surgical_scheduling, staffing]`.

  Args:
      prompt (str): Natural-language clinical optimization prompt.
      artifact_path (Path | None): Optional `.litertlm` path (defaults to `DEFAULT_LITERT_ARTIFACT_PATH`).

  Returns:
      AppResult[list[float]]: `Ok([p_service, p_surgical, p_staffing])` or `Err(AppError)` if corrupt/missing.
  """
  target = artifact_path if artifact_path is not None else DEFAULT_LITERT_ARTIFACT_PATH
  if not target.exists():
    return Err(
      AppError(
        code=ErrorCode.RESOURCE_NOT_FOUND,
        message=f"LiteRT INT4 artifact not found at '{target}'.",
        status_code=404,
      )
    )

  raw_bytes = target.read_bytes()
  min_header_bytes = 16
  if len(raw_bytes) < min_header_bytes or not raw_bytes.startswith(LITERT_MAGIC_HEADER):
    return Err(
      AppError(
        code=ErrorCode.VALIDATION_ERROR,
        message="Invalid LiteRT '.litertlm' magic header or truncated payload.",
        status_code=400,
      )
    )

  (meta_len,) = struct.unpack(">I", raw_bytes[10:14])
  meta_end = 14 + int(meta_len)
  if meta_len == 0 or len(raw_bytes) <= meta_end:
    return Err(
      AppError(
        code=ErrorCode.VALIDATION_ERROR,
        message="LiteRT '.litertlm' metadata header length exceeds file bounds.",
        status_code=400,
      )
    )

  try:
    meta = json.loads(raw_bytes[14:meta_end].decode("utf-8"))
    shape_a = [int(x) for x in meta["lora_a_shape"]]
    shape_b = [int(x) for x in meta["lora_b_shape"]]
    scale_a = float(meta["scale_a"])
    scale_b = float(meta["scale_b"])
  except (UnicodeDecodeError, json.JSONDecodeError, KeyError, TypeError, ValueError) as exc:
    return Err(
      AppError(
        code=ErrorCode.VALIDATION_ERROR,
        message=f"Malformed LiteRT '.litertlm' JSON metadata: {exc}",
        status_code=400,
      )
    )

  count_a = shape_a[0] * shape_a[1]
  count_b = shape_b[0] * shape_b[1]
  bytes_a = (count_a + 1) // 2
  bytes_b = (count_b + 1) // 2
  tensor_payload = raw_bytes[meta_end:]
  if len(tensor_payload) < bytes_a + bytes_b:
    return Err(
      AppError(
        code=ErrorCode.VALIDATION_ERROR,
        message="LiteRT INT4 packed weight buffer is shorter than declared shapes.",
        status_code=400,
      )
    )

  with jax.enable_x64(True):
    lora_a = _unpack_int4_awq_bytes(tensor_payload[:bytes_a], scale_a, count_a).reshape((shape_a[0], shape_a[1]))
    lora_b = _unpack_int4_awq_bytes(tensor_payload[bytes_a : bytes_a + bytes_b], scale_b, count_b).reshape(
      (shape_b[0], shape_b[1])
    )

    d_in = shape_a[0]
    buckets = [0.0] * d_in
    for tok in prompt.lower().split():
      slot = sum(ord(ch) for ch in tok) % d_in
      buckets[slot] += 1.0
    feat = jnp.asarray(buckets, dtype=jnp.float64)
    norm = jnp.maximum(jnp.linalg.norm(feat), 1.0)
    logits = ((feat / norm) @ lora_a) @ lora_b
    probs = jax.nn.softmax(logits[:3])
    return Ok([round(float(p), 4) for p in probs.tolist()])


__all__ = [
  "DEFAULT_LITERT_ARTIFACT_PATH",
  "LITERT_MAGIC_HEADER",
  "estimate_hospital_operational_footprint",
  "forecast_postop_occupancy_unet_transformer",
  "forecast_seasonal_volume_multipliers",
  "score_litert_int4_prompt",
  "smooth_harmonic_seasonal_prior",
]

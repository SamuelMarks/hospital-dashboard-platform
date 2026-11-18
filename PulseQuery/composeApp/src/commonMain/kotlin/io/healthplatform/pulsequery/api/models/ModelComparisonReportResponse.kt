/**
 * Generated OpenAPI model for reproducible comparative model evaluation reports.
 */
package io.healthplatform.pulsequery.api.models

import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Reproducible comparative model evaluation report and chart dataset (`MPAX_PROJECT_PLAN_ADDENDUM.md`).
 *
 * @property scenarioCount Number of benchmark scenarios evaluated across Use Cases 1, 2, and 3.
 * @property models Ranked model comparison entries for reproducible graphing.
 * @property fineTunedMeanCompositePct Mean composite score across JAX/TPU fine-tuned healthcare models.
 * @property outOfBoxMeanCompositePct Mean composite score across out-of-the-box comparator models.
 * @property fineTunedGainPct Absolute percentage-point gain of fine-tuned models over out-of-the-box baselines.
 * @property maxtextTpuSummary Summary of the JAX MaxText TPU training & Keras compendium configuration.
 * @property referenceHospitalFootprint Reference ~700-bed Stanford Health Care footprint.
 * @property kaggleExportReady True indicating non-PHI benchmark & adapter artifacts are ready for open release.
 */
@Serializable
data class ModelComparisonReportResponse(
    @SerialName(value = "scenario_count") @Required val scenarioCount: kotlin.Int,
    @SerialName(value = "models") @Required val models: kotlin.collections.List<ModelBenchmarkSummaryItem>,
    @SerialName(value = "fine_tuned_mean_composite_pct") @Required val fineTunedMeanCompositePct: kotlin.Double,
    @SerialName(value = "out_of_box_mean_composite_pct") @Required val outOfBoxMeanCompositePct: kotlin.Double,
    @SerialName(value = "fine_tuned_gain_pct") @Required val fineTunedGainPct: kotlin.Double,
    @SerialName(value = "maxtext_tpu_summary") @Required val maxtextTpuSummary: kotlin.String,
    @SerialName(value = "reference_hospital_footprint") @Required val referenceHospitalFootprint: TpuOperationalCostEstimate,
    @SerialName(value = "kaggle_export_ready") val kaggleExportReady: kotlin.Boolean? = true
)

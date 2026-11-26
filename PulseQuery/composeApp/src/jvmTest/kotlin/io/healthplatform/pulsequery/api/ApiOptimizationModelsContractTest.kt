/**
 * Domain-grouped OpenAPI JSON contract tests for MPAX solver constraints, DES simulation, federated DP rounds, and surveys.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.DesEvaluationSummary
import io.healthplatform.pulsequery.api.models.ExpertBaselineMetricItem
import io.healthplatform.pulsequery.api.models.FederatedAggregationRequest
import io.healthplatform.pulsequery.api.models.FederatedAggregationResponse
import io.healthplatform.pulsequery.api.models.FederatedNodeContributionSchema
import io.healthplatform.pulsequery.api.models.InstitutionProfileSchema
import io.healthplatform.pulsequery.api.models.ModelBenchmarkSummaryItem
import io.healthplatform.pulsequery.api.models.ModelComparisonReportResponse
import io.healthplatform.pulsequery.api.models.ModelCompendiumEntrySchema
import io.healthplatform.pulsequery.api.models.OptimizationEvaluationSummaryResponse
import io.healthplatform.pulsequery.api.models.OptimizationIterationRequest
import io.healthplatform.pulsequery.api.models.OptimizationIterationResponse
import io.healthplatform.pulsequery.api.models.OptimizationSessionCreate
import io.healthplatform.pulsequery.api.models.OptimizationSessionResponse
import io.healthplatform.pulsequery.api.models.OptimizationSolutionPayload
import io.healthplatform.pulsequery.api.models.OptimizationSolveRequest
import io.healthplatform.pulsequery.api.models.OptimizationSurveyCreate
import io.healthplatform.pulsequery.api.models.OptimizationSurveyResponse
import io.healthplatform.pulsequery.api.models.OptimizationUseCase
import io.healthplatform.pulsequery.api.models.PropensityLosImpactSchema
import io.healthplatform.pulsequery.api.models.QuickActionDefinitionSchema
import io.healthplatform.pulsequery.api.models.QuickActionExecutionRequest
import io.healthplatform.pulsequery.api.models.QuickActionExecutionResponse
import io.healthplatform.pulsequery.api.models.QuickActionType
import io.healthplatform.pulsequery.api.models.ServiceDemandEntrySchema
import io.healthplatform.pulsequery.api.models.ServiceUnitAssignmentRow
import io.healthplatform.pulsequery.api.models.ServiceUnitConstraint
import io.healthplatform.pulsequery.api.models.StaffingConstraint
import io.healthplatform.pulsequery.api.models.StaffingShiftAssignmentRow
import io.healthplatform.pulsequery.api.models.SurgicalBlockAssignmentRow
import io.healthplatform.pulsequery.api.models.SurgicalScheduleConstraint
import io.healthplatform.pulsequery.api.models.TpuOperationalCostEstimate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * Verifies `@SerialName` wire keys, distinct minimal vs full payloads, and serialization round-trips for MPAX solver constraints, DES simulation, federated DP rounds, and surveys.
 */
class ApiOptimizationModelsContractTest {
    /** JSON instance configured with `encodeDefaults = true` to exercise default-encoding branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [DesEvaluationSummary]. */
    @Test
    fun testDesEvaluationSummaryContract() {
        val minVal = DesEvaluationSummary(useCase = OptimizationUseCase.service_unit, overallExpertGapPct = 12.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "req-str", label = "req-str", unitLabel = "req-str", manualHistoricalValue = 12.5, expertBaselineValue = 12.5, llmMpaxValue = 12.5, improvementVsManualPct = 12.5, expertAttainmentPct = 12.5)))
        val fullVal = DesEvaluationSummary(useCase = OptimizationUseCase.service_unit, overallExpertGapPct = 12.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "req-str", label = "req-str", unitLabel = "req-str", manualHistoricalValue = 12.5, expertBaselineValue = 12.5, llmMpaxValue = 12.5, improvementVsManualPct = 12.5, expertAttainmentPct = 12.5)), replications = 42, horizonDays = 42, propensityLosImpact = PropensityLosImpactSchema(baselineMeanLosDays = 12.5, optimizedMeanLosDays = 12.5, estimatedPatientDaysSaved = 12.5, offServiceLosPenaltyDays = 12.5), postopMeanToMedianRatio = 42.5)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(DesEvaluationSummary.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(DesEvaluationSummary.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(DesEvaluationSummary.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(DesEvaluationSummary.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("use_case" in defObj)
        assertTrue("overall_expert_gap_pct" in defObj)
        assertTrue("metrics" in defObj)
        assertTrue("use_case" in fullObj)
        assertTrue("overall_expert_gap_pct" in fullObj)
        assertTrue("metrics" in fullObj)
        assertTrue("replications" in fullObj)
        assertTrue("horizon_days" in fullObj)
        assertTrue("propensity_los_impact" in fullObj)
        assertTrue("postop_mean_to_median_ratio" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(DesEvaluationSummary.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(DesEvaluationSummary.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.useCase, decFull.useCase)
        assertEquals(fullVal.overallExpertGapPct, decFull.overallExpertGapPct)
        assertEquals(fullVal.metrics, decFull.metrics)
        assertEquals(fullVal.replications, decFull.replications)
        assertEquals(fullVal.horizonDays, decFull.horizonDays)
        assertEquals(fullVal.propensityLosImpact, decFull.propensityLosImpact)
        assertEquals(fullVal.postopMeanToMedianRatio, decFull.postopMeanToMedianRatio)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(DesEvaluationSummary.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ExpertBaselineMetricItem]. */
    @Test
    fun testExpertBaselineMetricItemContract() {
        val minVal = ExpertBaselineMetricItem(metricKey = "req-str", label = "req-str", unitLabel = "req-str", manualHistoricalValue = 12.5, expertBaselineValue = 12.5, llmMpaxValue = 12.5, improvementVsManualPct = 12.5, expertAttainmentPct = 12.5)
        val fullVal = ExpertBaselineMetricItem(metricKey = "req-str", label = "req-str", unitLabel = "req-str", manualHistoricalValue = 12.5, expertBaselineValue = 12.5, llmMpaxValue = 12.5, improvementVsManualPct = 12.5, expertAttainmentPct = 12.5, lowerIsBetter = false)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ExpertBaselineMetricItem.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ExpertBaselineMetricItem.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ExpertBaselineMetricItem.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ExpertBaselineMetricItem.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("metric_key" in defObj)
        assertTrue("label" in defObj)
        assertTrue("unit_label" in defObj)
        assertTrue("manual_historical_value" in defObj)
        assertTrue("expert_baseline_value" in defObj)
        assertTrue("llm_mpax_value" in defObj)
        assertTrue("improvement_vs_manual_pct" in defObj)
        assertTrue("expert_attainment_pct" in defObj)
        assertTrue("metric_key" in fullObj)
        assertTrue("label" in fullObj)
        assertTrue("unit_label" in fullObj)
        assertTrue("manual_historical_value" in fullObj)
        assertTrue("expert_baseline_value" in fullObj)
        assertTrue("llm_mpax_value" in fullObj)
        assertTrue("improvement_vs_manual_pct" in fullObj)
        assertTrue("expert_attainment_pct" in fullObj)
        assertTrue("lower_is_better" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ExpertBaselineMetricItem.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ExpertBaselineMetricItem.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.metricKey, decFull.metricKey)
        assertEquals(fullVal.label, decFull.label)
        assertEquals(fullVal.unitLabel, decFull.unitLabel)
        assertEquals(fullVal.manualHistoricalValue, decFull.manualHistoricalValue)
        assertEquals(fullVal.expertBaselineValue, decFull.expertBaselineValue)
        assertEquals(fullVal.llmMpaxValue, decFull.llmMpaxValue)
        assertEquals(fullVal.improvementVsManualPct, decFull.improvementVsManualPct)
        assertEquals(fullVal.expertAttainmentPct, decFull.expertAttainmentPct)
        assertEquals(fullVal.lowerIsBetter, decFull.lowerIsBetter)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ExpertBaselineMetricItem.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [FederatedAggregationRequest]. */
    @Test
    fun testFederatedAggregationRequestContract() {
        val minVal = FederatedAggregationRequest()
        val fullVal = FederatedAggregationRequest(institutionIds = listOf("alt-str"), dpEpsilon = 42.5, dpDelta = 42.5, clipNorm = 42.5)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(FederatedAggregationRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(FederatedAggregationRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(FederatedAggregationRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(FederatedAggregationRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("institution_ids" in fullObj)
        assertTrue("dp_epsilon" in fullObj)
        assertTrue("dp_delta" in fullObj)
        assertTrue("clip_norm" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(FederatedAggregationRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(FederatedAggregationRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.institutionIds, decFull.institutionIds)
        assertEquals(fullVal.dpEpsilon, decFull.dpEpsilon)
        assertEquals(fullVal.dpDelta, decFull.dpDelta)
        assertEquals(fullVal.clipNorm, decFull.clipNorm)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(FederatedAggregationRequest.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [FederatedAggregationResponse]. */
    @Test
    fun testFederatedAggregationResponseContract() {
        val minVal = FederatedAggregationResponse(participatingInstitutions = listOf("req-str"), totalHospitalBedsCovered = 7, dpEpsilon = 12.5, dpDelta = 12.5, noiseSigma = 12.5, aggregatedLosPriorsDays = listOf(12.5), aggregatedSeasonalMultipliers = listOf(12.5), nodeContributions = listOf(FederatedNodeContributionSchema(institutionId = "req-str", shortName = "req-str", licensedBeds = 7, sampleWeight = 12.5, clippedL2Norm = 12.5)))
        val fullVal = FederatedAggregationResponse(participatingInstitutions = listOf("req-str"), totalHospitalBedsCovered = 7, dpEpsilon = 12.5, dpDelta = 12.5, noiseSigma = 12.5, aggregatedLosPriorsDays = listOf(12.5), aggregatedSeasonalMultipliers = listOf(12.5), nodeContributions = listOf(FederatedNodeContributionSchema(institutionId = "req-str", shortName = "req-str", licensedBeds = 7, sampleWeight = 12.5, clippedL2Norm = 12.5)), zeroPhiVerified = false)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(FederatedAggregationResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(FederatedAggregationResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(FederatedAggregationResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(FederatedAggregationResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("participating_institutions" in defObj)
        assertTrue("total_hospital_beds_covered" in defObj)
        assertTrue("dp_epsilon" in defObj)
        assertTrue("dp_delta" in defObj)
        assertTrue("noise_sigma" in defObj)
        assertTrue("aggregated_los_priors_days" in defObj)
        assertTrue("aggregated_seasonal_multipliers" in defObj)
        assertTrue("node_contributions" in defObj)
        assertTrue("participating_institutions" in fullObj)
        assertTrue("total_hospital_beds_covered" in fullObj)
        assertTrue("dp_epsilon" in fullObj)
        assertTrue("dp_delta" in fullObj)
        assertTrue("noise_sigma" in fullObj)
        assertTrue("aggregated_los_priors_days" in fullObj)
        assertTrue("aggregated_seasonal_multipliers" in fullObj)
        assertTrue("node_contributions" in fullObj)
        assertTrue("zero_phi_verified" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(FederatedAggregationResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(FederatedAggregationResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.participatingInstitutions, decFull.participatingInstitutions)
        assertEquals(fullVal.totalHospitalBedsCovered, decFull.totalHospitalBedsCovered)
        assertEquals(fullVal.dpEpsilon, decFull.dpEpsilon)
        assertEquals(fullVal.dpDelta, decFull.dpDelta)
        assertEquals(fullVal.noiseSigma, decFull.noiseSigma)
        assertEquals(fullVal.aggregatedLosPriorsDays, decFull.aggregatedLosPriorsDays)
        assertEquals(fullVal.aggregatedSeasonalMultipliers, decFull.aggregatedSeasonalMultipliers)
        assertEquals(fullVal.nodeContributions, decFull.nodeContributions)
        assertEquals(fullVal.zeroPhiVerified, decFull.zeroPhiVerified)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(FederatedAggregationResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [FederatedNodeContributionSchema]. */
    @Test
    fun testFederatedNodeContributionSchemaContract() {
        val minVal = FederatedNodeContributionSchema(institutionId = "req-str", shortName = "req-str", licensedBeds = 7, sampleWeight = 12.5, clippedL2Norm = 12.5)
        val fullVal = FederatedNodeContributionSchema(institutionId = "req-str", shortName = "req-str", licensedBeds = 7, sampleWeight = 12.5, clippedL2Norm = 12.5)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(FederatedNodeContributionSchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(FederatedNodeContributionSchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(FederatedNodeContributionSchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(FederatedNodeContributionSchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("institution_id" in defObj)
        assertTrue("short_name" in defObj)
        assertTrue("licensed_beds" in defObj)
        assertTrue("sample_weight" in defObj)
        assertTrue("clipped_l2_norm" in defObj)
        assertTrue("institution_id" in fullObj)
        assertTrue("short_name" in fullObj)
        assertTrue("licensed_beds" in fullObj)
        assertTrue("sample_weight" in fullObj)
        assertTrue("clipped_l2_norm" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(FederatedNodeContributionSchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(FederatedNodeContributionSchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.institutionId, decFull.institutionId)
        assertEquals(fullVal.shortName, decFull.shortName)
        assertEquals(fullVal.licensedBeds, decFull.licensedBeds)
        assertEquals(fullVal.sampleWeight, decFull.sampleWeight)
        assertEquals(fullVal.clippedL2Norm, decFull.clippedL2Norm)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(FederatedNodeContributionSchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [InstitutionProfileSchema]. */
    @Test
    fun testInstitutionProfileSchemaContract() {
        val minVal = InstitutionProfileSchema(institutionId = "req-str", name = "req-str", shortName = "req-str", hospitalType = InstitutionProfileSchema.HospitalType.pediatric, totalLicensedBeds = 7, unitCapacities = mapOf("k1" to 7), clinicalServices = listOf("req-str"), homeUnitMap = mapOf("k1" to listOf("req-str")), surgicalPrograms = listOf("req-str"))
        val fullVal = InstitutionProfileSchema(institutionId = "req-str", name = "req-str", shortName = "req-str", hospitalType = InstitutionProfileSchema.HospitalType.pediatric, totalLicensedBeds = 7, unitCapacities = mapOf("k1" to 7), clinicalServices = listOf("req-str"), homeUnitMap = mapOf("k1" to listOf("req-str")), surgicalPrograms = listOf("req-str"), federatedNodeEnabled = false)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(InstitutionProfileSchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(InstitutionProfileSchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(InstitutionProfileSchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(InstitutionProfileSchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("institution_id" in defObj)
        assertTrue("name" in defObj)
        assertTrue("short_name" in defObj)
        assertTrue("hospital_type" in defObj)
        assertTrue("total_licensed_beds" in defObj)
        assertTrue("unit_capacities" in defObj)
        assertTrue("clinical_services" in defObj)
        assertTrue("home_unit_map" in defObj)
        assertTrue("surgical_programs" in defObj)
        assertTrue("institution_id" in fullObj)
        assertTrue("name" in fullObj)
        assertTrue("short_name" in fullObj)
        assertTrue("hospital_type" in fullObj)
        assertTrue("total_licensed_beds" in fullObj)
        assertTrue("unit_capacities" in fullObj)
        assertTrue("clinical_services" in fullObj)
        assertTrue("home_unit_map" in fullObj)
        assertTrue("surgical_programs" in fullObj)
        assertTrue("federated_node_enabled" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(InstitutionProfileSchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(InstitutionProfileSchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.institutionId, decFull.institutionId)
        assertEquals(fullVal.name, decFull.name)
        assertEquals(fullVal.shortName, decFull.shortName)
        assertEquals(fullVal.hospitalType, decFull.hospitalType)
        assertEquals(fullVal.totalLicensedBeds, decFull.totalLicensedBeds)
        assertEquals(fullVal.unitCapacities, decFull.unitCapacities)
        assertEquals(fullVal.clinicalServices, decFull.clinicalServices)
        assertEquals(fullVal.homeUnitMap, decFull.homeUnitMap)
        assertEquals(fullVal.surgicalPrograms, decFull.surgicalPrograms)
        assertEquals(fullVal.federatedNodeEnabled, decFull.federatedNodeEnabled)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(InstitutionProfileSchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ModelComparisonReportResponse]. */
    @Test
    fun testModelComparisonReportResponseContract() {
        val minVal = ModelComparisonReportResponse(scenarioCount = 7, models = listOf(ModelBenchmarkSummaryItem(modelId = "req-str", displayName = "req-str", family = "req-str", isFineTuned = true, supportsDifferentialPrivacy = true, supportsHotLoading = true, meanConstraintF1Score = 12.5, meanExpertAttainmentPct = 12.5, meanExplanationFaithfulnessScore = 12.5, meanCompositeScore = 12.5, meanLatencyMs = 12.5)), fineTunedMeanCompositePct = 12.5, outOfBoxMeanCompositePct = 12.5, fineTunedGainPct = 12.5, maxtextTpuSummary = "req-str", referenceHospitalFootprint = TpuOperationalCostEstimate(licensedBeds = 7, annualDiscreteDataPoints = 7, underThreeMillionPointsTarget = true, estimatedTfrcSpotHoursPerYear = 12.5, estimatedAnnualGcpStorageComputeUsd = 12.5))
        val fullVal = ModelComparisonReportResponse(scenarioCount = 7, models = listOf(ModelBenchmarkSummaryItem(modelId = "req-str", displayName = "req-str", family = "req-str", isFineTuned = true, supportsDifferentialPrivacy = true, supportsHotLoading = true, meanConstraintF1Score = 12.5, meanExpertAttainmentPct = 12.5, meanExplanationFaithfulnessScore = 12.5, meanCompositeScore = 12.5, meanLatencyMs = 12.5)), fineTunedMeanCompositePct = 12.5, outOfBoxMeanCompositePct = 12.5, fineTunedGainPct = 12.5, maxtextTpuSummary = "req-str", referenceHospitalFootprint = TpuOperationalCostEstimate(licensedBeds = 7, annualDiscreteDataPoints = 7, underThreeMillionPointsTarget = true, estimatedTfrcSpotHoursPerYear = 12.5, estimatedAnnualGcpStorageComputeUsd = 12.5), kaggleExportReady = false)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ModelComparisonReportResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ModelComparisonReportResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ModelComparisonReportResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ModelComparisonReportResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("scenario_count" in defObj)
        assertTrue("models" in defObj)
        assertTrue("fine_tuned_mean_composite_pct" in defObj)
        assertTrue("out_of_box_mean_composite_pct" in defObj)
        assertTrue("fine_tuned_gain_pct" in defObj)
        assertTrue("maxtext_tpu_summary" in defObj)
        assertTrue("reference_hospital_footprint" in defObj)
        assertTrue("scenario_count" in fullObj)
        assertTrue("models" in fullObj)
        assertTrue("fine_tuned_mean_composite_pct" in fullObj)
        assertTrue("out_of_box_mean_composite_pct" in fullObj)
        assertTrue("fine_tuned_gain_pct" in fullObj)
        assertTrue("maxtext_tpu_summary" in fullObj)
        assertTrue("reference_hospital_footprint" in fullObj)
        assertTrue("kaggle_export_ready" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ModelComparisonReportResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ModelComparisonReportResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.scenarioCount, decFull.scenarioCount)
        assertEquals(fullVal.models, decFull.models)
        assertEquals(fullVal.fineTunedMeanCompositePct, decFull.fineTunedMeanCompositePct)
        assertEquals(fullVal.outOfBoxMeanCompositePct, decFull.outOfBoxMeanCompositePct)
        assertEquals(fullVal.fineTunedGainPct, decFull.fineTunedGainPct)
        assertEquals(fullVal.maxtextTpuSummary, decFull.maxtextTpuSummary)
        assertEquals(fullVal.referenceHospitalFootprint, decFull.referenceHospitalFootprint)
        assertEquals(fullVal.kaggleExportReady, decFull.kaggleExportReady)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ModelComparisonReportResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ModelCompendiumEntrySchema]. */
    @Test
    fun testModelCompendiumEntrySchemaContract() {
        val minVal = ModelCompendiumEntrySchema(modelId = "req-str", displayName = "req-str", family = ModelCompendiumEntrySchema.Family.gemini, deploymentTarget = ModelCompendiumEntrySchema.DeploymentTarget.gcp_cloud)
        val fullVal = ModelCompendiumEntrySchema(modelId = "req-str", displayName = "req-str", family = ModelCompendiumEntrySchema.Family.gemini, deploymentTarget = ModelCompendiumEntrySchema.DeploymentTarget.gcp_cloud, isFineTuned = true, supportsDifferentialPrivacy = true, supportsHotLoading = true)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ModelCompendiumEntrySchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ModelCompendiumEntrySchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ModelCompendiumEntrySchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ModelCompendiumEntrySchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("model_id" in defObj)
        assertTrue("display_name" in defObj)
        assertTrue("family" in defObj)
        assertTrue("deployment_target" in defObj)
        assertTrue("model_id" in fullObj)
        assertTrue("display_name" in fullObj)
        assertTrue("family" in fullObj)
        assertTrue("deployment_target" in fullObj)
        assertTrue("is_fine_tuned" in fullObj)
        assertTrue("supports_differential_privacy" in fullObj)
        assertTrue("supports_hot_loading" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ModelCompendiumEntrySchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ModelCompendiumEntrySchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.modelId, decFull.modelId)
        assertEquals(fullVal.displayName, decFull.displayName)
        assertEquals(fullVal.family, decFull.family)
        assertEquals(fullVal.deploymentTarget, decFull.deploymentTarget)
        assertEquals(fullVal.isFineTuned, decFull.isFineTuned)
        assertEquals(fullVal.supportsDifferentialPrivacy, decFull.supportsDifferentialPrivacy)
        assertEquals(fullVal.supportsHotLoading, decFull.supportsHotLoading)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ModelCompendiumEntrySchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [OptimizationEvaluationSummaryResponse]. */
    @Test
    fun testOptimizationEvaluationSummaryResponseContract() {
        val minVal = OptimizationEvaluationSummaryResponse(totalSessions = 7, totalIterations = 7, meanExpertBaselineGapPct = 12.5, surveyCount = 7, meanScoreVsManualProcess = 12.5, meanScoreVsOtherWorkflowTech = 12.5, meanInterpretabilityScore = 12.5)
        val fullVal = OptimizationEvaluationSummaryResponse(totalSessions = 7, totalIterations = 7, meanExpertBaselineGapPct = 12.5, surveyCount = 7, meanScoreVsManualProcess = 12.5, meanScoreVsOtherWorkflowTech = 12.5, meanInterpretabilityScore = 12.5, recentSurveys = listOf(OptimizationSurveyResponse(id = "req-str", userId = "req-str", useCase = OptimizationUseCase.service_unit, roleCategory = "req-str", scoreVsManualProcess = 7, scoreVsOtherWorkflowTech = 7, interpretabilityScore = 7, qualitativeFeedback = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"))))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(OptimizationEvaluationSummaryResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(OptimizationEvaluationSummaryResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(OptimizationEvaluationSummaryResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(OptimizationEvaluationSummaryResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("total_sessions" in defObj)
        assertTrue("total_iterations" in defObj)
        assertTrue("mean_expert_baseline_gap_pct" in defObj)
        assertTrue("survey_count" in defObj)
        assertTrue("mean_score_vs_manual_process" in defObj)
        assertTrue("mean_score_vs_other_workflow_tech" in defObj)
        assertTrue("mean_interpretability_score" in defObj)
        assertTrue("total_sessions" in fullObj)
        assertTrue("total_iterations" in fullObj)
        assertTrue("mean_expert_baseline_gap_pct" in fullObj)
        assertTrue("survey_count" in fullObj)
        assertTrue("mean_score_vs_manual_process" in fullObj)
        assertTrue("mean_score_vs_other_workflow_tech" in fullObj)
        assertTrue("mean_interpretability_score" in fullObj)
        assertTrue("recent_surveys" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationEvaluationSummaryResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationEvaluationSummaryResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.totalSessions, decFull.totalSessions)
        assertEquals(fullVal.totalIterations, decFull.totalIterations)
        assertEquals(fullVal.meanExpertBaselineGapPct, decFull.meanExpertBaselineGapPct)
        assertEquals(fullVal.surveyCount, decFull.surveyCount)
        assertEquals(fullVal.meanScoreVsManualProcess, decFull.meanScoreVsManualProcess)
        assertEquals(fullVal.meanScoreVsOtherWorkflowTech, decFull.meanScoreVsOtherWorkflowTech)
        assertEquals(fullVal.meanInterpretabilityScore, decFull.meanInterpretabilityScore)
        assertEquals(fullVal.recentSurveys, decFull.recentSurveys)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(OptimizationEvaluationSummaryResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [OptimizationIterationRequest]. */
    @Test
    fun testOptimizationIterationRequestContract() {
        val minVal = OptimizationIterationRequest(prompt = "req-str")
        val fullVal = OptimizationIterationRequest(prompt = "req-str", quickActionId = QuickActionType.patient_days_by_unit, modelId = "alt-str", serviceConstraints = listOf(ServiceUnitConstraint(constraintType = ServiceUnitConstraint.ConstraintType.lock_service_to_unit)), surgicalConstraints = listOf(SurgicalScheduleConstraint(constraintType = SurgicalScheduleConstraint.ConstraintType.max_daily_postop_admits)), staffingConstraints = listOf(StaffingConstraint(constraintType = StaffingConstraint.ConstraintType.max_overtime_shifts)), resetConstraints = true)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(OptimizationIterationRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(OptimizationIterationRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(OptimizationIterationRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(OptimizationIterationRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("prompt" in defObj)
        assertTrue("prompt" in fullObj)
        assertTrue("quick_action_id" in fullObj)
        assertTrue("model_id" in fullObj)
        assertTrue("service_constraints" in fullObj)
        assertTrue("surgical_constraints" in fullObj)
        assertTrue("staffing_constraints" in fullObj)
        assertTrue("reset_constraints" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationIterationRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationIterationRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.prompt, decFull.prompt)
        assertEquals(fullVal.quickActionId, decFull.quickActionId)
        assertEquals(fullVal.modelId, decFull.modelId)
        assertEquals(fullVal.serviceConstraints, decFull.serviceConstraints)
        assertEquals(fullVal.surgicalConstraints, decFull.surgicalConstraints)
        assertEquals(fullVal.staffingConstraints, decFull.staffingConstraints)
        assertEquals(fullVal.resetConstraints, decFull.resetConstraints)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(OptimizationIterationRequest.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [OptimizationIterationResponse]. */
    @Test
    fun testOptimizationIterationResponseContract() {
        val minVal = OptimizationIterationResponse(id = "req-str", sessionId = "req-str", turnIndex = 7, userPrompt = "req-str", modelId = "req-str", assistantExplanation = "req-str", solution = OptimizationSolutionPayload(useCase = OptimizationUseCase.service_unit, objectiveValue = 12.5, solveTimeMs = 12.5, desEvaluation = DesEvaluationSummary(useCase = OptimizationUseCase.service_unit, overallExpertGapPct = 12.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "req-str", label = "req-str", unitLabel = "req-str", manualHistoricalValue = 12.5, expertBaselineValue = 12.5, llmMpaxValue = 12.5, improvementVsManualPct = 12.5, expertAttainmentPct = 12.5)))), latencyMs = 7, createdAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullVal = OptimizationIterationResponse(id = "req-str", sessionId = "req-str", turnIndex = 7, userPrompt = "req-str", modelId = "req-str", assistantExplanation = "req-str", solution = OptimizationSolutionPayload(useCase = OptimizationUseCase.service_unit, objectiveValue = 12.5, solveTimeMs = 12.5, desEvaluation = DesEvaluationSummary(useCase = OptimizationUseCase.service_unit, overallExpertGapPct = 12.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "req-str", label = "req-str", unitLabel = "req-str", manualHistoricalValue = 12.5, expertBaselineValue = 12.5, llmMpaxValue = 12.5, improvementVsManualPct = 12.5, expertAttainmentPct = 12.5)))), latencyMs = 7, createdAt = Instant.parse("2026-11-14T12:00:00Z"), quickActionId = "alt-str", followUpSuggestions = listOf("alt-str"), clarifyingQuestions = listOf("alt-str"))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(OptimizationIterationResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(OptimizationIterationResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(OptimizationIterationResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(OptimizationIterationResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("id" in defObj)
        assertTrue("session_id" in defObj)
        assertTrue("turn_index" in defObj)
        assertTrue("user_prompt" in defObj)
        assertTrue("model_id" in defObj)
        assertTrue("assistant_explanation" in defObj)
        assertTrue("solution" in defObj)
        assertTrue("latency_ms" in defObj)
        assertTrue("created_at" in defObj)
        assertTrue("id" in fullObj)
        assertTrue("session_id" in fullObj)
        assertTrue("turn_index" in fullObj)
        assertTrue("user_prompt" in fullObj)
        assertTrue("model_id" in fullObj)
        assertTrue("assistant_explanation" in fullObj)
        assertTrue("solution" in fullObj)
        assertTrue("latency_ms" in fullObj)
        assertTrue("created_at" in fullObj)
        assertTrue("quick_action_id" in fullObj)
        assertTrue("follow_up_suggestions" in fullObj)
        assertTrue("clarifying_questions" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationIterationResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationIterationResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.sessionId, decFull.sessionId)
        assertEquals(fullVal.turnIndex, decFull.turnIndex)
        assertEquals(fullVal.userPrompt, decFull.userPrompt)
        assertEquals(fullVal.modelId, decFull.modelId)
        assertEquals(fullVal.assistantExplanation, decFull.assistantExplanation)
        assertEquals(fullVal.solution, decFull.solution)
        assertEquals(fullVal.latencyMs, decFull.latencyMs)
        assertEquals(fullVal.createdAt, decFull.createdAt)
        assertEquals(fullVal.quickActionId, decFull.quickActionId)
        assertEquals(fullVal.followUpSuggestions, decFull.followUpSuggestions)
        assertEquals(fullVal.clarifyingQuestions, decFull.clarifyingQuestions)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(OptimizationIterationResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [OptimizationSessionCreate]. */
    @Test
    fun testOptimizationSessionCreateContract() {
        val minVal = OptimizationSessionCreate()
        val fullVal = OptimizationSessionCreate(useCase = OptimizationUseCase.service_unit, institutionId = "alt-str", title = "alt-str", initialPrompt = "alt-str", modelId = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSessionCreate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(OptimizationSessionCreate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSessionCreate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(OptimizationSessionCreate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("use_case" in fullObj)
        assertTrue("institution_id" in fullObj)
        assertTrue("title" in fullObj)
        assertTrue("initial_prompt" in fullObj)
        assertTrue("model_id" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSessionCreate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSessionCreate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.useCase, decFull.useCase)
        assertEquals(fullVal.institutionId, decFull.institutionId)
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.initialPrompt, decFull.initialPrompt)
        assertEquals(fullVal.modelId, decFull.modelId)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSessionCreate.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [OptimizationSessionResponse]. */
    @Test
    fun testOptimizationSessionResponseContract() {
        val minVal = OptimizationSessionResponse(id = "req-str", userId = "req-str", useCase = OptimizationUseCase.service_unit, institutionId = "req-str", title = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"), updatedAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullVal = OptimizationSessionResponse(id = "req-str", userId = "req-str", useCase = OptimizationUseCase.service_unit, institutionId = "req-str", title = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"), updatedAt = Instant.parse("2026-11-14T12:00:00Z"), latestSolution = OptimizationSolutionPayload(useCase = OptimizationUseCase.service_unit, objectiveValue = 12.5, solveTimeMs = 12.5, desEvaluation = DesEvaluationSummary(useCase = OptimizationUseCase.service_unit, overallExpertGapPct = 12.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "req-str", label = "req-str", unitLabel = "req-str", manualHistoricalValue = 12.5, expertBaselineValue = 12.5, llmMpaxValue = 12.5, improvementVsManualPct = 12.5, expertAttainmentPct = 12.5)))), iterations = listOf(OptimizationIterationResponse(id = "req-str", sessionId = "req-str", turnIndex = 7, userPrompt = "req-str", modelId = "req-str", assistantExplanation = "req-str", solution = OptimizationSolutionPayload(useCase = OptimizationUseCase.service_unit, objectiveValue = 12.5, solveTimeMs = 12.5, desEvaluation = DesEvaluationSummary(useCase = OptimizationUseCase.service_unit, overallExpertGapPct = 12.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "req-str", label = "req-str", unitLabel = "req-str", manualHistoricalValue = 12.5, expertBaselineValue = 12.5, llmMpaxValue = 12.5, improvementVsManualPct = 12.5, expertAttainmentPct = 12.5)))), latencyMs = 7, createdAt = Instant.parse("2026-11-14T12:00:00Z"))))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSessionResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(OptimizationSessionResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSessionResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(OptimizationSessionResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("id" in defObj)
        assertTrue("user_id" in defObj)
        assertTrue("use_case" in defObj)
        assertTrue("institution_id" in defObj)
        assertTrue("title" in defObj)
        assertTrue("created_at" in defObj)
        assertTrue("updated_at" in defObj)
        assertTrue("id" in fullObj)
        assertTrue("user_id" in fullObj)
        assertTrue("use_case" in fullObj)
        assertTrue("institution_id" in fullObj)
        assertTrue("title" in fullObj)
        assertTrue("created_at" in fullObj)
        assertTrue("updated_at" in fullObj)
        assertTrue("latest_solution" in fullObj)
        assertTrue("iterations" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSessionResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSessionResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.userId, decFull.userId)
        assertEquals(fullVal.useCase, decFull.useCase)
        assertEquals(fullVal.institutionId, decFull.institutionId)
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.createdAt, decFull.createdAt)
        assertEquals(fullVal.updatedAt, decFull.updatedAt)
        assertEquals(fullVal.latestSolution, decFull.latestSolution)
        assertEquals(fullVal.iterations, decFull.iterations)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSessionResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [OptimizationSolutionPayload]. */
    @Test
    fun testOptimizationSolutionPayloadContract() {
        val minVal = OptimizationSolutionPayload(useCase = OptimizationUseCase.service_unit, objectiveValue = 12.5, solveTimeMs = 12.5, desEvaluation = DesEvaluationSummary(useCase = OptimizationUseCase.service_unit, overallExpertGapPct = 12.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "req-str", label = "req-str", unitLabel = "req-str", manualHistoricalValue = 12.5, expertBaselineValue = 12.5, llmMpaxValue = 12.5, improvementVsManualPct = 12.5, expertAttainmentPct = 12.5))))
        val fullVal = OptimizationSolutionPayload(useCase = OptimizationUseCase.service_unit, objectiveValue = 12.5, solveTimeMs = 12.5, desEvaluation = DesEvaluationSummary(useCase = OptimizationUseCase.service_unit, overallExpertGapPct = 12.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "req-str", label = "req-str", unitLabel = "req-str", manualHistoricalValue = 12.5, expertBaselineValue = 12.5, llmMpaxValue = 12.5, improvementVsManualPct = 12.5, expertAttainmentPct = 12.5))), institutionId = "alt-str", solverStatus = OptimizationSolutionPayload.SolverStatus.FEASIBLE, solverMode = OptimizationSolutionPayload.SolverMode.llm_structured_json, serviceUnitAssignments = listOf(ServiceUnitAssignmentRow(service = "req-str", unit = "req-str", isHomeUnit = true, baselinePatientDays = 12.5, expertBaselinePatientDays = 12.5, optimizedPatientDays = 12.5, allocatedBeds = 7, deltaPatientDays = 12.5)), surgicalScheduleAssignments = listOf(SurgicalBlockAssignmentRow(program = SurgicalBlockAssignmentRow.Program.BEDS, procedureGroup = "req-str", recoveryUnit = "req-str", dayOfWeek = SurgicalBlockAssignmentRow.DayOfWeek.Mon, baselineCases = 12.5, optimizedCases = 12.5, expectedPostopLosDays = 12.5, expectedUnitOccupancy = 12.5, unitCapacity = 7)), staffingAssignments = listOf(StaffingShiftAssignmentRow(unit = "req-str", seasonWindow = "req-str", scheduledCoreRns = 12.5, scheduledFloatRns = 12.5, scheduledPhysicians = 12.5, unexpectedOvertimeShifts = 12.5, administrativeADays = 12.5, staffingCostPerPatientDay = 12.5, netMarginContribution = 12.5)), appliedServiceConstraints = listOf(ServiceUnitConstraint(constraintType = ServiceUnitConstraint.ConstraintType.lock_service_to_unit)), appliedSurgicalConstraints = listOf(SurgicalScheduleConstraint(constraintType = SurgicalScheduleConstraint.ConstraintType.max_daily_postop_admits)), appliedStaffingConstraints = listOf(StaffingConstraint(constraintType = StaffingConstraint.ConstraintType.max_overtime_shifts)), clarifyingQuestions = listOf("alt-str"))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSolutionPayload.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(OptimizationSolutionPayload.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSolutionPayload.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(OptimizationSolutionPayload.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("use_case" in defObj)
        assertTrue("objective_value" in defObj)
        assertTrue("solve_time_ms" in defObj)
        assertTrue("des_evaluation" in defObj)
        assertTrue("use_case" in fullObj)
        assertTrue("objective_value" in fullObj)
        assertTrue("solve_time_ms" in fullObj)
        assertTrue("des_evaluation" in fullObj)
        assertTrue("institution_id" in fullObj)
        assertTrue("solver_status" in fullObj)
        assertTrue("solver_mode" in fullObj)
        assertTrue("service_unit_assignments" in fullObj)
        assertTrue("surgical_schedule_assignments" in fullObj)
        assertTrue("staffing_assignments" in fullObj)
        assertTrue("applied_service_constraints" in fullObj)
        assertTrue("applied_surgical_constraints" in fullObj)
        assertTrue("applied_staffing_constraints" in fullObj)
        assertTrue("clarifying_questions" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSolutionPayload.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSolutionPayload.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.useCase, decFull.useCase)
        assertEquals(fullVal.objectiveValue, decFull.objectiveValue)
        assertEquals(fullVal.solveTimeMs, decFull.solveTimeMs)
        assertEquals(fullVal.desEvaluation, decFull.desEvaluation)
        assertEquals(fullVal.institutionId, decFull.institutionId)
        assertEquals(fullVal.solverStatus, decFull.solverStatus)
        assertEquals(fullVal.solverMode, decFull.solverMode)
        assertEquals(fullVal.serviceUnitAssignments, decFull.serviceUnitAssignments)
        assertEquals(fullVal.surgicalScheduleAssignments, decFull.surgicalScheduleAssignments)
        assertEquals(fullVal.staffingAssignments, decFull.staffingAssignments)
        assertEquals(fullVal.appliedServiceConstraints, decFull.appliedServiceConstraints)
        assertEquals(fullVal.appliedSurgicalConstraints, decFull.appliedSurgicalConstraints)
        assertEquals(fullVal.appliedStaffingConstraints, decFull.appliedStaffingConstraints)
        assertEquals(fullVal.clarifyingQuestions, decFull.clarifyingQuestions)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSolutionPayload.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [OptimizationSolveRequest]. */
    @Test
    fun testOptimizationSolveRequestContract() {
        val minVal = OptimizationSolveRequest()
        val fullVal = OptimizationSolveRequest(useCase = OptimizationUseCase.service_unit, institutionId = "alt-str", prompt = "alt-str", modelId = "alt-str", serviceConstraints = listOf(ServiceUnitConstraint(constraintType = ServiceUnitConstraint.ConstraintType.lock_service_to_unit)), surgicalConstraints = listOf(SurgicalScheduleConstraint(constraintType = SurgicalScheduleConstraint.ConstraintType.max_daily_postop_admits)), staffingConstraints = listOf(StaffingConstraint(constraintType = StaffingConstraint.ConstraintType.max_overtime_shifts)))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSolveRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(OptimizationSolveRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSolveRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(OptimizationSolveRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("use_case" in fullObj)
        assertTrue("institution_id" in fullObj)
        assertTrue("prompt" in fullObj)
        assertTrue("model_id" in fullObj)
        assertTrue("service_constraints" in fullObj)
        assertTrue("surgical_constraints" in fullObj)
        assertTrue("staffing_constraints" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSolveRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSolveRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.useCase, decFull.useCase)
        assertEquals(fullVal.institutionId, decFull.institutionId)
        assertEquals(fullVal.prompt, decFull.prompt)
        assertEquals(fullVal.modelId, decFull.modelId)
        assertEquals(fullVal.serviceConstraints, decFull.serviceConstraints)
        assertEquals(fullVal.surgicalConstraints, decFull.surgicalConstraints)
        assertEquals(fullVal.staffingConstraints, decFull.staffingConstraints)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSolveRequest.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [OptimizationSurveyCreate]. */
    @Test
    fun testOptimizationSurveyCreateContract() {
        val minVal = OptimizationSurveyCreate(scoreVsManualProcess = 7, scoreVsOtherWorkflowTech = 7, interpretabilityScore = 7)
        val fullVal = OptimizationSurveyCreate(scoreVsManualProcess = 7, scoreVsOtherWorkflowTech = 7, interpretabilityScore = 7, sessionId = "alt-str", useCase = OptimizationUseCase.service_unit, roleCategory = "alt-str", qualitativeFeedback = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSurveyCreate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(OptimizationSurveyCreate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSurveyCreate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(OptimizationSurveyCreate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("score_vs_manual_process" in defObj)
        assertTrue("score_vs_other_workflow_tech" in defObj)
        assertTrue("interpretability_score" in defObj)
        assertTrue("score_vs_manual_process" in fullObj)
        assertTrue("score_vs_other_workflow_tech" in fullObj)
        assertTrue("interpretability_score" in fullObj)
        assertTrue("session_id" in fullObj)
        assertTrue("use_case" in fullObj)
        assertTrue("role_category" in fullObj)
        assertTrue("qualitative_feedback" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSurveyCreate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSurveyCreate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.scoreVsManualProcess, decFull.scoreVsManualProcess)
        assertEquals(fullVal.scoreVsOtherWorkflowTech, decFull.scoreVsOtherWorkflowTech)
        assertEquals(fullVal.interpretabilityScore, decFull.interpretabilityScore)
        assertEquals(fullVal.sessionId, decFull.sessionId)
        assertEquals(fullVal.useCase, decFull.useCase)
        assertEquals(fullVal.roleCategory, decFull.roleCategory)
        assertEquals(fullVal.qualitativeFeedback, decFull.qualitativeFeedback)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSurveyCreate.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [OptimizationSurveyResponse]. */
    @Test
    fun testOptimizationSurveyResponseContract() {
        val minVal = OptimizationSurveyResponse(id = "req-str", userId = "req-str", useCase = OptimizationUseCase.service_unit, roleCategory = "req-str", scoreVsManualProcess = 7, scoreVsOtherWorkflowTech = 7, interpretabilityScore = 7, qualitativeFeedback = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullVal = OptimizationSurveyResponse(id = "req-str", userId = "req-str", useCase = OptimizationUseCase.service_unit, roleCategory = "req-str", scoreVsManualProcess = 7, scoreVsOtherWorkflowTech = 7, interpretabilityScore = 7, qualitativeFeedback = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"), sessionId = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSurveyResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(OptimizationSurveyResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(OptimizationSurveyResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(OptimizationSurveyResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("id" in defObj)
        assertTrue("user_id" in defObj)
        assertTrue("use_case" in defObj)
        assertTrue("role_category" in defObj)
        assertTrue("score_vs_manual_process" in defObj)
        assertTrue("score_vs_other_workflow_tech" in defObj)
        assertTrue("interpretability_score" in defObj)
        assertTrue("qualitative_feedback" in defObj)
        assertTrue("created_at" in defObj)
        assertTrue("id" in fullObj)
        assertTrue("user_id" in fullObj)
        assertTrue("use_case" in fullObj)
        assertTrue("role_category" in fullObj)
        assertTrue("score_vs_manual_process" in fullObj)
        assertTrue("score_vs_other_workflow_tech" in fullObj)
        assertTrue("interpretability_score" in fullObj)
        assertTrue("qualitative_feedback" in fullObj)
        assertTrue("created_at" in fullObj)
        assertTrue("session_id" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSurveyResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSurveyResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.userId, decFull.userId)
        assertEquals(fullVal.useCase, decFull.useCase)
        assertEquals(fullVal.roleCategory, decFull.roleCategory)
        assertEquals(fullVal.scoreVsManualProcess, decFull.scoreVsManualProcess)
        assertEquals(fullVal.scoreVsOtherWorkflowTech, decFull.scoreVsOtherWorkflowTech)
        assertEquals(fullVal.interpretabilityScore, decFull.interpretabilityScore)
        assertEquals(fullVal.qualitativeFeedback, decFull.qualitativeFeedback)
        assertEquals(fullVal.createdAt, decFull.createdAt)
        assertEquals(fullVal.sessionId, decFull.sessionId)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(OptimizationSurveyResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [QuickActionDefinitionSchema]. */
    @Test
    fun testQuickActionDefinitionSchemaContract() {
        val minVal = QuickActionDefinitionSchema(actionId = QuickActionType.patient_days_by_unit, label = "req-str", icon = "req-str", description = "req-str", useCase = OptimizationUseCase.service_unit, defaultPrompt = "req-str")
        val fullVal = QuickActionDefinitionSchema(actionId = QuickActionType.patient_days_by_unit, label = "req-str", icon = "req-str", description = "req-str", useCase = OptimizationUseCase.service_unit, defaultPrompt = "req-str")
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(QuickActionDefinitionSchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(QuickActionDefinitionSchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(QuickActionDefinitionSchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(QuickActionDefinitionSchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("action_id" in defObj)
        assertTrue("label" in defObj)
        assertTrue("icon" in defObj)
        assertTrue("description" in defObj)
        assertTrue("use_case" in defObj)
        assertTrue("default_prompt" in defObj)
        assertTrue("action_id" in fullObj)
        assertTrue("label" in fullObj)
        assertTrue("icon" in fullObj)
        assertTrue("description" in fullObj)
        assertTrue("use_case" in fullObj)
        assertTrue("default_prompt" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(QuickActionDefinitionSchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(QuickActionDefinitionSchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.actionId, decFull.actionId)
        assertEquals(fullVal.label, decFull.label)
        assertEquals(fullVal.icon, decFull.icon)
        assertEquals(fullVal.description, decFull.description)
        assertEquals(fullVal.useCase, decFull.useCase)
        assertEquals(fullVal.defaultPrompt, decFull.defaultPrompt)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(QuickActionDefinitionSchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [QuickActionExecutionRequest]. */
    @Test
    fun testQuickActionExecutionRequestContract() {
        val minVal = QuickActionExecutionRequest()
        val fullVal = QuickActionExecutionRequest(institutionId = "alt-str", useCase = OptimizationUseCase.service_unit, unitFilter = "alt-str", serviceFilter = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(QuickActionExecutionRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(QuickActionExecutionRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(QuickActionExecutionRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(QuickActionExecutionRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("institution_id" in fullObj)
        assertTrue("use_case" in fullObj)
        assertTrue("unit_filter" in fullObj)
        assertTrue("service_filter" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(QuickActionExecutionRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(QuickActionExecutionRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.institutionId, decFull.institutionId)
        assertEquals(fullVal.useCase, decFull.useCase)
        assertEquals(fullVal.unitFilter, decFull.unitFilter)
        assertEquals(fullVal.serviceFilter, decFull.serviceFilter)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(QuickActionExecutionRequest.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [QuickActionExecutionResponse]. */
    @Test
    fun testQuickActionExecutionResponseContract() {
        val minVal = QuickActionExecutionResponse(actionId = QuickActionType.patient_days_by_unit, title = "req-str", summaryMarkdown = "req-str", columns = listOf("req-str"), rows = listOf(mapOf("k1" to JsonPrimitive("cell-1"))))
        val fullVal = QuickActionExecutionResponse(actionId = QuickActionType.patient_days_by_unit, title = "req-str", summaryMarkdown = "req-str", columns = listOf("req-str"), rows = listOf(mapOf("k1" to JsonPrimitive("cell-1"))), optimizationSolution = OptimizationSolutionPayload(useCase = OptimizationUseCase.service_unit, objectiveValue = 12.5, solveTimeMs = 12.5, desEvaluation = DesEvaluationSummary(useCase = OptimizationUseCase.service_unit, overallExpertGapPct = 12.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "req-str", label = "req-str", unitLabel = "req-str", manualHistoricalValue = 12.5, expertBaselineValue = 12.5, llmMpaxValue = 12.5, improvementVsManualPct = 12.5, expertAttainmentPct = 12.5)))))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(QuickActionExecutionResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(QuickActionExecutionResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(QuickActionExecutionResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(QuickActionExecutionResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("action_id" in defObj)
        assertTrue("title" in defObj)
        assertTrue("summary_markdown" in defObj)
        assertTrue("columns" in defObj)
        assertTrue("rows" in defObj)
        assertTrue("action_id" in fullObj)
        assertTrue("title" in fullObj)
        assertTrue("summary_markdown" in fullObj)
        assertTrue("columns" in fullObj)
        assertTrue("rows" in fullObj)
        assertTrue("optimization_solution" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(QuickActionExecutionResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(QuickActionExecutionResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.actionId, decFull.actionId)
        assertEquals(fullVal.title, decFull.title)
        assertEquals(fullVal.summaryMarkdown, decFull.summaryMarkdown)
        assertEquals(fullVal.columns, decFull.columns)
        assertEquals(fullVal.rows, decFull.rows)
        assertEquals(fullVal.optimizationSolution, decFull.optimizationSolution)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(QuickActionExecutionResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ServiceDemandEntrySchema]. */
    @Test
    fun testServiceDemandEntrySchemaContract() {
        val minVal = ServiceDemandEntrySchema(service = "req-str")
        val fullVal = ServiceDemandEntrySchema(service = "req-str", patientDays = 42.5, homeUnit = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ServiceDemandEntrySchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ServiceDemandEntrySchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ServiceDemandEntrySchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ServiceDemandEntrySchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("service" in defObj)
        assertTrue("service" in fullObj)
        assertTrue("patient_days" in fullObj)
        assertTrue("home_unit" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ServiceDemandEntrySchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ServiceDemandEntrySchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.service, decFull.service)
        assertEquals(fullVal.patientDays, decFull.patientDays)
        assertEquals(fullVal.homeUnit, decFull.homeUnit)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ServiceDemandEntrySchema.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ServiceUnitAssignmentRow]. */
    @Test
    fun testServiceUnitAssignmentRowContract() {
        val minVal = ServiceUnitAssignmentRow(service = "req-str", unit = "req-str", isHomeUnit = true, baselinePatientDays = 12.5, expertBaselinePatientDays = 12.5, optimizedPatientDays = 12.5, allocatedBeds = 7, deltaPatientDays = 12.5)
        val fullVal = ServiceUnitAssignmentRow(service = "req-str", unit = "req-str", isHomeUnit = true, baselinePatientDays = 12.5, expertBaselinePatientDays = 12.5, optimizedPatientDays = 12.5, allocatedBeds = 7, deltaPatientDays = 12.5)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ServiceUnitAssignmentRow.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ServiceUnitAssignmentRow.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ServiceUnitAssignmentRow.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ServiceUnitAssignmentRow.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("service" in defObj)
        assertTrue("unit" in defObj)
        assertTrue("is_home_unit" in defObj)
        assertTrue("baseline_patient_days" in defObj)
        assertTrue("expert_baseline_patient_days" in defObj)
        assertTrue("optimized_patient_days" in defObj)
        assertTrue("allocated_beds" in defObj)
        assertTrue("delta_patient_days" in defObj)
        assertTrue("service" in fullObj)
        assertTrue("unit" in fullObj)
        assertTrue("is_home_unit" in fullObj)
        assertTrue("baseline_patient_days" in fullObj)
        assertTrue("expert_baseline_patient_days" in fullObj)
        assertTrue("optimized_patient_days" in fullObj)
        assertTrue("allocated_beds" in fullObj)
        assertTrue("delta_patient_days" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ServiceUnitAssignmentRow.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ServiceUnitAssignmentRow.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.service, decFull.service)
        assertEquals(fullVal.unit, decFull.unit)
        assertEquals(fullVal.isHomeUnit, decFull.isHomeUnit)
        assertEquals(fullVal.baselinePatientDays, decFull.baselinePatientDays)
        assertEquals(fullVal.expertBaselinePatientDays, decFull.expertBaselinePatientDays)
        assertEquals(fullVal.optimizedPatientDays, decFull.optimizedPatientDays)
        assertEquals(fullVal.allocatedBeds, decFull.allocatedBeds)
        assertEquals(fullVal.deltaPatientDays, decFull.deltaPatientDays)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ServiceUnitAssignmentRow.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ServiceUnitConstraint]. */
    @Test
    fun testServiceUnitConstraintContract() {
        val minVal = ServiceUnitConstraint(constraintType = ServiceUnitConstraint.ConstraintType.lock_service_to_unit)
        val fullVal = ServiceUnitConstraint(constraintType = ServiceUnitConstraint.ConstraintType.lock_service_to_unit, service = "alt-str", unit = "alt-str", `value` = 42.5, rationale = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ServiceUnitConstraint.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ServiceUnitConstraint.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ServiceUnitConstraint.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ServiceUnitConstraint.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("constraint_type" in defObj)
        assertTrue("constraint_type" in fullObj)
        assertTrue("service" in fullObj)
        assertTrue("unit" in fullObj)
        assertTrue("value" in fullObj)
        assertTrue("rationale" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ServiceUnitConstraint.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ServiceUnitConstraint.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.constraintType, decFull.constraintType)
        assertEquals(fullVal.service, decFull.service)
        assertEquals(fullVal.unit, decFull.unit)
        assertEquals(fullVal.`value`, decFull.`value`)
        assertEquals(fullVal.rationale, decFull.rationale)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ServiceUnitConstraint.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [StaffingConstraint]. */
    @Test
    fun testStaffingConstraintContract() {
        val minVal = StaffingConstraint(constraintType = StaffingConstraint.ConstraintType.max_overtime_shifts)
        val fullVal = StaffingConstraint(constraintType = StaffingConstraint.ConstraintType.max_overtime_shifts, unit = "alt-str", providerRole = StaffingConstraint.ProviderRole.MD, `value` = 42.5, rationale = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(StaffingConstraint.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(StaffingConstraint.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(StaffingConstraint.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(StaffingConstraint.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("constraint_type" in defObj)
        assertTrue("constraint_type" in fullObj)
        assertTrue("unit" in fullObj)
        assertTrue("provider_role" in fullObj)
        assertTrue("value" in fullObj)
        assertTrue("rationale" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(StaffingConstraint.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(StaffingConstraint.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.constraintType, decFull.constraintType)
        assertEquals(fullVal.unit, decFull.unit)
        assertEquals(fullVal.providerRole, decFull.providerRole)
        assertEquals(fullVal.`value`, decFull.`value`)
        assertEquals(fullVal.rationale, decFull.rationale)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(StaffingConstraint.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [StaffingShiftAssignmentRow]. */
    @Test
    fun testStaffingShiftAssignmentRowContract() {
        val minVal = StaffingShiftAssignmentRow(unit = "req-str", seasonWindow = "req-str", scheduledCoreRns = 12.5, scheduledFloatRns = 12.5, scheduledPhysicians = 12.5, unexpectedOvertimeShifts = 12.5, administrativeADays = 12.5, staffingCostPerPatientDay = 12.5, netMarginContribution = 12.5)
        val fullVal = StaffingShiftAssignmentRow(unit = "req-str", seasonWindow = "req-str", scheduledCoreRns = 12.5, scheduledFloatRns = 12.5, scheduledPhysicians = 12.5, unexpectedOvertimeShifts = 12.5, administrativeADays = 12.5, staffingCostPerPatientDay = 12.5, netMarginContribution = 12.5)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(StaffingShiftAssignmentRow.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(StaffingShiftAssignmentRow.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(StaffingShiftAssignmentRow.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(StaffingShiftAssignmentRow.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("unit" in defObj)
        assertTrue("season_window" in defObj)
        assertTrue("scheduled_core_rns" in defObj)
        assertTrue("scheduled_float_rns" in defObj)
        assertTrue("scheduled_physicians" in defObj)
        assertTrue("unexpected_overtime_shifts" in defObj)
        assertTrue("administrative_a_days" in defObj)
        assertTrue("staffing_cost_per_patient_day" in defObj)
        assertTrue("net_margin_contribution" in defObj)
        assertTrue("unit" in fullObj)
        assertTrue("season_window" in fullObj)
        assertTrue("scheduled_core_rns" in fullObj)
        assertTrue("scheduled_float_rns" in fullObj)
        assertTrue("scheduled_physicians" in fullObj)
        assertTrue("unexpected_overtime_shifts" in fullObj)
        assertTrue("administrative_a_days" in fullObj)
        assertTrue("staffing_cost_per_patient_day" in fullObj)
        assertTrue("net_margin_contribution" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(StaffingShiftAssignmentRow.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(StaffingShiftAssignmentRow.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.unit, decFull.unit)
        assertEquals(fullVal.seasonWindow, decFull.seasonWindow)
        assertEquals(fullVal.scheduledCoreRns, decFull.scheduledCoreRns)
        assertEquals(fullVal.scheduledFloatRns, decFull.scheduledFloatRns)
        assertEquals(fullVal.scheduledPhysicians, decFull.scheduledPhysicians)
        assertEquals(fullVal.unexpectedOvertimeShifts, decFull.unexpectedOvertimeShifts)
        assertEquals(fullVal.administrativeADays, decFull.administrativeADays)
        assertEquals(fullVal.staffingCostPerPatientDay, decFull.staffingCostPerPatientDay)
        assertEquals(fullVal.netMarginContribution, decFull.netMarginContribution)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(StaffingShiftAssignmentRow.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [SurgicalBlockAssignmentRow]. */
    @Test
    fun testSurgicalBlockAssignmentRowContract() {
        val minVal = SurgicalBlockAssignmentRow(program = SurgicalBlockAssignmentRow.Program.BEDS, procedureGroup = "req-str", recoveryUnit = "req-str", dayOfWeek = SurgicalBlockAssignmentRow.DayOfWeek.Mon, baselineCases = 12.5, optimizedCases = 12.5, expectedPostopLosDays = 12.5, expectedUnitOccupancy = 12.5, unitCapacity = 7)
        val fullVal = SurgicalBlockAssignmentRow(program = SurgicalBlockAssignmentRow.Program.BEDS, procedureGroup = "req-str", recoveryUnit = "req-str", dayOfWeek = SurgicalBlockAssignmentRow.DayOfWeek.Mon, baselineCases = 12.5, optimizedCases = 12.5, expectedPostopLosDays = 12.5, expectedUnitOccupancy = 12.5, unitCapacity = 7)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(SurgicalBlockAssignmentRow.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(SurgicalBlockAssignmentRow.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(SurgicalBlockAssignmentRow.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(SurgicalBlockAssignmentRow.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("program" in defObj)
        assertTrue("procedure_group" in defObj)
        assertTrue("recovery_unit" in defObj)
        assertTrue("day_of_week" in defObj)
        assertTrue("baseline_cases" in defObj)
        assertTrue("optimized_cases" in defObj)
        assertTrue("expected_postop_los_days" in defObj)
        assertTrue("expected_unit_occupancy" in defObj)
        assertTrue("unit_capacity" in defObj)
        assertTrue("program" in fullObj)
        assertTrue("procedure_group" in fullObj)
        assertTrue("recovery_unit" in fullObj)
        assertTrue("day_of_week" in fullObj)
        assertTrue("baseline_cases" in fullObj)
        assertTrue("optimized_cases" in fullObj)
        assertTrue("expected_postop_los_days" in fullObj)
        assertTrue("expected_unit_occupancy" in fullObj)
        assertTrue("unit_capacity" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(SurgicalBlockAssignmentRow.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(SurgicalBlockAssignmentRow.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.program, decFull.program)
        assertEquals(fullVal.procedureGroup, decFull.procedureGroup)
        assertEquals(fullVal.recoveryUnit, decFull.recoveryUnit)
        assertEquals(fullVal.dayOfWeek, decFull.dayOfWeek)
        assertEquals(fullVal.baselineCases, decFull.baselineCases)
        assertEquals(fullVal.optimizedCases, decFull.optimizedCases)
        assertEquals(fullVal.expectedPostopLosDays, decFull.expectedPostopLosDays)
        assertEquals(fullVal.expectedUnitOccupancy, decFull.expectedUnitOccupancy)
        assertEquals(fullVal.unitCapacity, decFull.unitCapacity)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SurgicalBlockAssignmentRow.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [SurgicalScheduleConstraint]. */
    @Test
    fun testSurgicalScheduleConstraintContract() {
        val minVal = SurgicalScheduleConstraint(constraintType = SurgicalScheduleConstraint.ConstraintType.max_daily_postop_admits)
        val fullVal = SurgicalScheduleConstraint(constraintType = SurgicalScheduleConstraint.ConstraintType.max_daily_postop_admits, program = SurgicalScheduleConstraint.Program.BEDS, procedureGroup = "alt-str", recoveryUnit = "alt-str", dayOfWeek = SurgicalScheduleConstraint.DayOfWeek.Mon, `value` = 42.5, rationale = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(SurgicalScheduleConstraint.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(SurgicalScheduleConstraint.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(SurgicalScheduleConstraint.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(SurgicalScheduleConstraint.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("constraint_type" in defObj)
        assertTrue("constraint_type" in fullObj)
        assertTrue("program" in fullObj)
        assertTrue("procedure_group" in fullObj)
        assertTrue("recovery_unit" in fullObj)
        assertTrue("day_of_week" in fullObj)
        assertTrue("value" in fullObj)
        assertTrue("rationale" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(SurgicalScheduleConstraint.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(SurgicalScheduleConstraint.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.constraintType, decFull.constraintType)
        assertEquals(fullVal.program, decFull.program)
        assertEquals(fullVal.procedureGroup, decFull.procedureGroup)
        assertEquals(fullVal.recoveryUnit, decFull.recoveryUnit)
        assertEquals(fullVal.dayOfWeek, decFull.dayOfWeek)
        assertEquals(fullVal.`value`, decFull.`value`)
        assertEquals(fullVal.rationale, decFull.rationale)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SurgicalScheduleConstraint.serializer(), "{}") }.isFailure)
    }
}

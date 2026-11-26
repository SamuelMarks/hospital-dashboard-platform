/**
 * Domain-grouped OpenAPI JSON contract tests for bed-capacity alert rules, KPI metrics, anomalies, and benchmarking.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.AlertRuleCreate
import io.healthplatform.pulsequery.api.models.AlertRuleResponse
import io.healthplatform.pulsequery.api.models.AlertRuleUpdate
import io.healthplatform.pulsequery.api.models.AlertSeverity
import io.healthplatform.pulsequery.api.models.BedCapacityAlert
import io.healthplatform.pulsequery.api.models.BenchmarkProgressUpdateRequest
import io.healthplatform.pulsequery.api.models.BenchmarkScenarioSchema
import io.healthplatform.pulsequery.api.models.BenchmarkTelemetryStateDict
import io.healthplatform.pulsequery.api.models.CustomCensusCalibrationResponse
import io.healthplatform.pulsequery.api.models.CustomCensusRowInput
import io.healthplatform.pulsequery.api.models.CustomCensusUploadRequest
import io.healthplatform.pulsequery.api.models.DesEvaluationSummary
import io.healthplatform.pulsequery.api.models.ExpectedConstraintsPayload
import io.healthplatform.pulsequery.api.models.ExpertBaselineMetricItem
import io.healthplatform.pulsequery.api.models.InstitutionProfileSchema
import io.healthplatform.pulsequery.api.models.LlmOutputAnalyticsRow
import io.healthplatform.pulsequery.api.models.OptimizationSolutionPayload
import io.healthplatform.pulsequery.api.models.OptimizationUseCase
import io.healthplatform.pulsequery.api.models.ServiceDemandEntrySchema
import io.healthplatform.pulsequery.api.models.ServiceUnitConstraint
import io.healthplatform.pulsequery.api.models.StaffingConstraint
import io.healthplatform.pulsequery.api.models.SurgicalScheduleConstraint
import io.healthplatform.pulsequery.api.models.TpuOperationalCostEstimate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * Verifies `@SerialName` wire keys, distinct minimal vs full payloads, and serialization round-trips for bed-capacity alert rules, KPI metrics, anomalies, and benchmarking.
 */
class ApiAnalyticsAndAlertModelsContractTest {
    /** JSON instance configured with `encodeDefaults = true` to exercise default-encoding branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [AlertRuleCreate]. */
    @Test
    fun testAlertRuleCreateContract() {
        val minVal = AlertRuleCreate(unitCategory = "req-str", thresholdPercentage = 12.5)
        val fullVal = AlertRuleCreate(unitCategory = "req-str", thresholdPercentage = 12.5, severity = AlertSeverity.INFO, isActive = false)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(AlertRuleCreate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(AlertRuleCreate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(AlertRuleCreate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(AlertRuleCreate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("unit_category" in defObj)
        assertTrue("threshold_percentage" in defObj)
        assertTrue("unit_category" in fullObj)
        assertTrue("threshold_percentage" in fullObj)
        assertTrue("severity" in fullObj)
        assertTrue("is_active" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleCreate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleCreate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.unitCategory, decFull.unitCategory)
        assertEquals(fullVal.thresholdPercentage, decFull.thresholdPercentage)
        assertEquals(fullVal.severity, decFull.severity)
        assertEquals(fullVal.isActive, decFull.isActive)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleCreate.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [AlertRuleResponse]. */
    @Test
    fun testAlertRuleResponseContract() {
        val minVal = AlertRuleResponse(unitCategory = "req-str", thresholdPercentage = 12.5, id = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullVal = AlertRuleResponse(unitCategory = "req-str", thresholdPercentage = 12.5, id = "req-str", createdAt = Instant.parse("2026-11-14T12:00:00Z"), severity = AlertSeverity.INFO, isActive = false)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(AlertRuleResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(AlertRuleResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(AlertRuleResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(AlertRuleResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("unit_category" in defObj)
        assertTrue("threshold_percentage" in defObj)
        assertTrue("id" in defObj)
        assertTrue("created_at" in defObj)
        assertTrue("unit_category" in fullObj)
        assertTrue("threshold_percentage" in fullObj)
        assertTrue("id" in fullObj)
        assertTrue("created_at" in fullObj)
        assertTrue("severity" in fullObj)
        assertTrue("is_active" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.unitCategory, decFull.unitCategory)
        assertEquals(fullVal.thresholdPercentage, decFull.thresholdPercentage)
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.createdAt, decFull.createdAt)
        assertEquals(fullVal.severity, decFull.severity)
        assertEquals(fullVal.isActive, decFull.isActive)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [AlertRuleUpdate]. */
    @Test
    fun testAlertRuleUpdateContract() {
        val minVal = AlertRuleUpdate()
        val fullVal = AlertRuleUpdate(unitCategory = "alt-str", thresholdPercentage = 42.5, severity = AlertSeverity.INFO, isActive = true)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(AlertRuleUpdate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(AlertRuleUpdate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(AlertRuleUpdate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(AlertRuleUpdate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("unit_category" in fullObj)
        assertTrue("threshold_percentage" in fullObj)
        assertTrue("severity" in fullObj)
        assertTrue("is_active" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleUpdate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleUpdate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.unitCategory, decFull.unitCategory)
        assertEquals(fullVal.thresholdPercentage, decFull.thresholdPercentage)
        assertEquals(fullVal.severity, decFull.severity)
        assertEquals(fullVal.isActive, decFull.isActive)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(AlertRuleUpdate.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [BedCapacityAlert]. */
    @Test
    fun testBedCapacityAlertContract() {
        val minVal = BedCapacityAlert(unitCategory = "req-str", currentCensus = 7, maxCapacity = 7, occupancyPercentage = 12.5, thresholdPercentage = 12.5, severity = BedCapacityAlert.Severity.INFO, message = "req-str", timestamp = Instant.parse("2026-11-14T12:00:00Z"))
        val fullVal = BedCapacityAlert(unitCategory = "req-str", currentCensus = 7, maxCapacity = 7, occupancyPercentage = 12.5, thresholdPercentage = 12.5, severity = BedCapacityAlert.Severity.INFO, message = "req-str", timestamp = Instant.parse("2026-11-14T12:00:00Z"))
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(BedCapacityAlert.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(BedCapacityAlert.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(BedCapacityAlert.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(BedCapacityAlert.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("unit_category" in defObj)
        assertTrue("current_census" in defObj)
        assertTrue("max_capacity" in defObj)
        assertTrue("occupancy_percentage" in defObj)
        assertTrue("threshold_percentage" in defObj)
        assertTrue("severity" in defObj)
        assertTrue("message" in defObj)
        assertTrue("timestamp" in defObj)
        assertTrue("unit_category" in fullObj)
        assertTrue("current_census" in fullObj)
        assertTrue("max_capacity" in fullObj)
        assertTrue("occupancy_percentage" in fullObj)
        assertTrue("threshold_percentage" in fullObj)
        assertTrue("severity" in fullObj)
        assertTrue("message" in fullObj)
        assertTrue("timestamp" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(BedCapacityAlert.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(BedCapacityAlert.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.unitCategory, decFull.unitCategory)
        assertEquals(fullVal.currentCensus, decFull.currentCensus)
        assertEquals(fullVal.maxCapacity, decFull.maxCapacity)
        assertEquals(fullVal.occupancyPercentage, decFull.occupancyPercentage)
        assertEquals(fullVal.thresholdPercentage, decFull.thresholdPercentage)
        assertEquals(fullVal.severity, decFull.severity)
        assertEquals(fullVal.message, decFull.message)
        assertEquals(fullVal.timestamp, decFull.timestamp)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(BedCapacityAlert.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [BenchmarkProgressUpdateRequest]. */
    @Test
    fun testBenchmarkProgressUpdateRequestContract() {
        val minVal = BenchmarkProgressUpdateRequest(active = true, completed = 7, total = 7, currentModel = "req-str", currentStatus = "req-str")
        val fullVal = BenchmarkProgressUpdateRequest(active = true, completed = 7, total = 7, currentModel = "req-str", currentStatus = "req-str", etaSeconds = 42)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(BenchmarkProgressUpdateRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(BenchmarkProgressUpdateRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(BenchmarkProgressUpdateRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(BenchmarkProgressUpdateRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("active" in defObj)
        assertTrue("completed" in defObj)
        assertTrue("total" in defObj)
        assertTrue("current_model" in defObj)
        assertTrue("current_status" in defObj)
        assertTrue("active" in fullObj)
        assertTrue("completed" in fullObj)
        assertTrue("total" in fullObj)
        assertTrue("current_model" in fullObj)
        assertTrue("current_status" in fullObj)
        assertTrue("eta_seconds" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(BenchmarkProgressUpdateRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(BenchmarkProgressUpdateRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.active, decFull.active)
        assertEquals(fullVal.completed, decFull.completed)
        assertEquals(fullVal.total, decFull.total)
        assertEquals(fullVal.currentModel, decFull.currentModel)
        assertEquals(fullVal.currentStatus, decFull.currentStatus)
        assertEquals(fullVal.etaSeconds, decFull.etaSeconds)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(BenchmarkProgressUpdateRequest.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [BenchmarkScenarioSchema]. */
    @Test
    fun testBenchmarkScenarioSchemaContract() {
        val minVal = BenchmarkScenarioSchema()
        val fullVal = BenchmarkScenarioSchema(id = "alt-str", useCase = "alt-str", institutionId = "alt-str", theme = "alt-str", question = "alt-str", goldSql = "alt-str", complexity = "alt-str", prompt = "alt-str", scenario = "alt-str", expectedConstraintsJson = ExpectedConstraintsPayload(), expertBaselineMetrics = mapOf("k1" to 42.5), demandData = listOf(ServiceDemandEntrySchema(service = "req-str")), baseCapacity = mapOf("k1" to 42.5), expectedMetrics = mapOf("k1" to 42.5))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(BenchmarkScenarioSchema.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(BenchmarkScenarioSchema.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(BenchmarkScenarioSchema.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(BenchmarkScenarioSchema.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("id" in fullObj)
        assertTrue("use_case" in fullObj)
        assertTrue("institution_id" in fullObj)
        assertTrue("theme" in fullObj)
        assertTrue("question" in fullObj)
        assertTrue("gold_sql" in fullObj)
        assertTrue("complexity" in fullObj)
        assertTrue("prompt" in fullObj)
        assertTrue("scenario" in fullObj)
        assertTrue("expected_constraints_json" in fullObj)
        assertTrue("expert_baseline_metrics" in fullObj)
        assertTrue("demand_data" in fullObj)
        assertTrue("base_capacity" in fullObj)
        assertTrue("expected_metrics" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(BenchmarkScenarioSchema.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(BenchmarkScenarioSchema.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.useCase, decFull.useCase)
        assertEquals(fullVal.institutionId, decFull.institutionId)
        assertEquals(fullVal.theme, decFull.theme)
        assertEquals(fullVal.question, decFull.question)
        assertEquals(fullVal.goldSql, decFull.goldSql)
        assertEquals(fullVal.complexity, decFull.complexity)
        assertEquals(fullVal.prompt, decFull.prompt)
        assertEquals(fullVal.scenario, decFull.scenario)
        assertEquals(fullVal.expectedConstraintsJson, decFull.expectedConstraintsJson)
        assertEquals(fullVal.expertBaselineMetrics, decFull.expertBaselineMetrics)
        assertEquals(fullVal.demandData, decFull.demandData)
        assertEquals(fullVal.baseCapacity, decFull.baseCapacity)
        assertEquals(fullVal.expectedMetrics, decFull.expectedMetrics)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(BenchmarkScenarioSchema.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [BenchmarkTelemetryStateDict]. */
    @Test
    fun testBenchmarkTelemetryStateDictContract() {
        val minVal = BenchmarkTelemetryStateDict(active = true, completed = 7, total = 7, currentModel = "req-str", status = "req-str", etaSeconds = 7)
        val fullVal = BenchmarkTelemetryStateDict(active = true, completed = 7, total = 7, currentModel = "req-str", status = "req-str", etaSeconds = 7)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(BenchmarkTelemetryStateDict.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(BenchmarkTelemetryStateDict.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(BenchmarkTelemetryStateDict.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(BenchmarkTelemetryStateDict.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("active" in defObj)
        assertTrue("completed" in defObj)
        assertTrue("total" in defObj)
        assertTrue("current_model" in defObj)
        assertTrue("status" in defObj)
        assertTrue("eta_seconds" in defObj)
        assertTrue("active" in fullObj)
        assertTrue("completed" in fullObj)
        assertTrue("total" in fullObj)
        assertTrue("current_model" in fullObj)
        assertTrue("status" in fullObj)
        assertTrue("eta_seconds" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(BenchmarkTelemetryStateDict.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(BenchmarkTelemetryStateDict.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.active, decFull.active)
        assertEquals(fullVal.completed, decFull.completed)
        assertEquals(fullVal.total, decFull.total)
        assertEquals(fullVal.currentModel, decFull.currentModel)
        assertEquals(fullVal.status, decFull.status)
        assertEquals(fullVal.etaSeconds, decFull.etaSeconds)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(BenchmarkTelemetryStateDict.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [CustomCensusCalibrationResponse]. */
    @Test
    fun testCustomCensusCalibrationResponseContract() {
        val minVal = CustomCensusCalibrationResponse(hospitalName = "req-str", derivedProfile = InstitutionProfileSchema(institutionId = "req-str", name = "req-str", shortName = "req-str", hospitalType = InstitutionProfileSchema.HospitalType.pediatric, totalLicensedBeds = 7, unitCapacities = mapOf("k1" to 7), clinicalServices = listOf("req-str"), homeUnitMap = mapOf("k1" to listOf("req-str")), surgicalPrograms = listOf("req-str")), loraAdapterNorm = 12.5, footprintEstimate = TpuOperationalCostEstimate(licensedBeds = 7, annualDiscreteDataPoints = 7, underThreeMillionPointsTarget = true, estimatedTfrcSpotHoursPerYear = 12.5, estimatedAnnualGcpStorageComputeUsd = 12.5), solution = OptimizationSolutionPayload(useCase = OptimizationUseCase.service_unit, objectiveValue = 12.5, solveTimeMs = 12.5, desEvaluation = DesEvaluationSummary(useCase = OptimizationUseCase.service_unit, overallExpertGapPct = 12.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "req-str", label = "req-str", unitLabel = "req-str", manualHistoricalValue = 12.5, expertBaselineValue = 12.5, llmMpaxValue = 12.5, improvementVsManualPct = 12.5, expertAttainmentPct = 12.5)))))
        val fullVal = CustomCensusCalibrationResponse(hospitalName = "req-str", derivedProfile = InstitutionProfileSchema(institutionId = "req-str", name = "req-str", shortName = "req-str", hospitalType = InstitutionProfileSchema.HospitalType.pediatric, totalLicensedBeds = 7, unitCapacities = mapOf("k1" to 7), clinicalServices = listOf("req-str"), homeUnitMap = mapOf("k1" to listOf("req-str")), surgicalPrograms = listOf("req-str")), loraAdapterNorm = 12.5, footprintEstimate = TpuOperationalCostEstimate(licensedBeds = 7, annualDiscreteDataPoints = 7, underThreeMillionPointsTarget = true, estimatedTfrcSpotHoursPerYear = 12.5, estimatedAnnualGcpStorageComputeUsd = 12.5), solution = OptimizationSolutionPayload(useCase = OptimizationUseCase.service_unit, objectiveValue = 12.5, solveTimeMs = 12.5, desEvaluation = DesEvaluationSummary(useCase = OptimizationUseCase.service_unit, overallExpertGapPct = 12.5, metrics = listOf(ExpertBaselineMetricItem(metricKey = "req-str", label = "req-str", unitLabel = "req-str", manualHistoricalValue = 12.5, expertBaselineValue = 12.5, llmMpaxValue = 12.5, improvementVsManualPct = 12.5, expertAttainmentPct = 12.5)))), zeroPhiScreenPassed = false)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(CustomCensusCalibrationResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(CustomCensusCalibrationResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(CustomCensusCalibrationResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(CustomCensusCalibrationResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("hospital_name" in defObj)
        assertTrue("derived_profile" in defObj)
        assertTrue("lora_adapter_norm" in defObj)
        assertTrue("footprint_estimate" in defObj)
        assertTrue("solution" in defObj)
        assertTrue("hospital_name" in fullObj)
        assertTrue("derived_profile" in fullObj)
        assertTrue("lora_adapter_norm" in fullObj)
        assertTrue("footprint_estimate" in fullObj)
        assertTrue("solution" in fullObj)
        assertTrue("zero_phi_screen_passed" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(CustomCensusCalibrationResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(CustomCensusCalibrationResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.hospitalName, decFull.hospitalName)
        assertEquals(fullVal.derivedProfile, decFull.derivedProfile)
        assertEquals(fullVal.loraAdapterNorm, decFull.loraAdapterNorm)
        assertEquals(fullVal.footprintEstimate, decFull.footprintEstimate)
        assertEquals(fullVal.solution, decFull.solution)
        assertEquals(fullVal.zeroPhiScreenPassed, decFull.zeroPhiScreenPassed)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(CustomCensusCalibrationResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [CustomCensusRowInput]. */
    @Test
    fun testCustomCensusRowInputContract() {
        val minVal = CustomCensusRowInput(unit = "req-str", service = "req-str", patientDays = 12.5, licensedBeds = 7)
        val fullVal = CustomCensusRowInput(unit = "req-str", service = "req-str", patientDays = 12.5, licensedBeds = 7, isHomeUnit = false)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(CustomCensusRowInput.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(CustomCensusRowInput.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(CustomCensusRowInput.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(CustomCensusRowInput.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("unit" in defObj)
        assertTrue("service" in defObj)
        assertTrue("patient_days" in defObj)
        assertTrue("licensed_beds" in defObj)
        assertTrue("unit" in fullObj)
        assertTrue("service" in fullObj)
        assertTrue("patient_days" in fullObj)
        assertTrue("licensed_beds" in fullObj)
        assertTrue("is_home_unit" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(CustomCensusRowInput.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(CustomCensusRowInput.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.unit, decFull.unit)
        assertEquals(fullVal.service, decFull.service)
        assertEquals(fullVal.patientDays, decFull.patientDays)
        assertEquals(fullVal.licensedBeds, decFull.licensedBeds)
        assertEquals(fullVal.isHomeUnit, decFull.isHomeUnit)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(CustomCensusRowInput.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [CustomCensusUploadRequest]. */
    @Test
    fun testCustomCensusUploadRequestContract() {
        val minVal = CustomCensusUploadRequest()
        val fullVal = CustomCensusUploadRequest(hospitalName = "alt-str", csvText = "alt-str", rows = listOf(CustomCensusRowInput(unit = "req-str", service = "req-str", patientDays = 12.5, licensedBeds = 7)), prompt = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(CustomCensusUploadRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(CustomCensusUploadRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(CustomCensusUploadRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(CustomCensusUploadRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("hospital_name" in fullObj)
        assertTrue("csv_text" in fullObj)
        assertTrue("rows" in fullObj)
        assertTrue("prompt" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(CustomCensusUploadRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(CustomCensusUploadRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.hospitalName, decFull.hospitalName)
        assertEquals(fullVal.csvText, decFull.csvText)
        assertEquals(fullVal.rows, decFull.rows)
        assertEquals(fullVal.prompt, decFull.prompt)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(CustomCensusUploadRequest.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ExpectedConstraintsPayload]. */
    @Test
    fun testExpectedConstraintsPayloadContract() {
        val minVal = ExpectedConstraintsPayload()
        val fullVal = ExpectedConstraintsPayload(serviceConstraints = listOf(ServiceUnitConstraint(constraintType = ServiceUnitConstraint.ConstraintType.lock_service_to_unit)), surgicalConstraints = listOf(SurgicalScheduleConstraint(constraintType = SurgicalScheduleConstraint.ConstraintType.max_daily_postop_admits)), staffingConstraints = listOf(StaffingConstraint(constraintType = StaffingConstraint.ConstraintType.max_overtime_shifts)))
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ExpectedConstraintsPayload.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ExpectedConstraintsPayload.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ExpectedConstraintsPayload.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ExpectedConstraintsPayload.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("service_constraints" in fullObj)
        assertTrue("surgical_constraints" in fullObj)
        assertTrue("staffing_constraints" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ExpectedConstraintsPayload.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ExpectedConstraintsPayload.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.serviceConstraints, decFull.serviceConstraints)
        assertEquals(fullVal.surgicalConstraints, decFull.surgicalConstraints)
        assertEquals(fullVal.staffingConstraints, decFull.staffingConstraints)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(ExpectedConstraintsPayload.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [LlmOutputAnalyticsRow]. */
    @Test
    fun testLlmOutputAnalyticsRowContract() {
        val minVal = LlmOutputAnalyticsRow(source = LlmOutputAnalyticsRow.Source.chat, candidateId = "req-str", userId = "req-str", userEmail = "req-str", llm = "req-str", isSelected = true, createdAt = Instant.parse("2026-11-14T12:00:00Z"))
        val fullVal = LlmOutputAnalyticsRow(source = LlmOutputAnalyticsRow.Source.chat, candidateId = "req-str", userId = "req-str", userEmail = "req-str", llm = "req-str", isSelected = true, createdAt = Instant.parse("2026-11-14T12:00:00Z"), assistantMessageId = "alt-str", conversationId = "alt-str", conversationTitle = "alt-str", queryText = "alt-str", promptStrategy = "alt-str", sqlSnippet = "alt-str", sqlHash = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(LlmOutputAnalyticsRow.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(LlmOutputAnalyticsRow.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(LlmOutputAnalyticsRow.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(LlmOutputAnalyticsRow.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("source" in defObj)
        assertTrue("candidate_id" in defObj)
        assertTrue("user_id" in defObj)
        assertTrue("user_email" in defObj)
        assertTrue("llm" in defObj)
        assertTrue("is_selected" in defObj)
        assertTrue("created_at" in defObj)
        assertTrue("source" in fullObj)
        assertTrue("candidate_id" in fullObj)
        assertTrue("user_id" in fullObj)
        assertTrue("user_email" in fullObj)
        assertTrue("llm" in fullObj)
        assertTrue("is_selected" in fullObj)
        assertTrue("created_at" in fullObj)
        assertTrue("assistant_message_id" in fullObj)
        assertTrue("conversation_id" in fullObj)
        assertTrue("conversation_title" in fullObj)
        assertTrue("query_text" in fullObj)
        assertTrue("prompt_strategy" in fullObj)
        assertTrue("sql_snippet" in fullObj)
        assertTrue("sql_hash" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(LlmOutputAnalyticsRow.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(LlmOutputAnalyticsRow.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.source, decFull.source)
        assertEquals(fullVal.candidateId, decFull.candidateId)
        assertEquals(fullVal.userId, decFull.userId)
        assertEquals(fullVal.userEmail, decFull.userEmail)
        assertEquals(fullVal.llm, decFull.llm)
        assertEquals(fullVal.isSelected, decFull.isSelected)
        assertEquals(fullVal.createdAt, decFull.createdAt)
        assertEquals(fullVal.assistantMessageId, decFull.assistantMessageId)
        assertEquals(fullVal.conversationId, decFull.conversationId)
        assertEquals(fullVal.conversationTitle, decFull.conversationTitle)
        assertEquals(fullVal.queryText, decFull.queryText)
        assertEquals(fullVal.promptStrategy, decFull.promptStrategy)
        assertEquals(fullVal.sqlSnippet, decFull.sqlSnippet)
        assertEquals(fullVal.sqlHash, decFull.sqlHash)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(LlmOutputAnalyticsRow.serializer(), "{}") }.isFailure)
    }
}

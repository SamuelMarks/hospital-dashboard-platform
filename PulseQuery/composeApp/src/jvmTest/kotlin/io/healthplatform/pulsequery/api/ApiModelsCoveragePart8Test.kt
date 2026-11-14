/**
 * Unit tests verifying kotlinx.serialization round-trips, default values, and getters
 * for OpenAPI model batch 8.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.ServiceUnitAssignmentRow
import io.healthplatform.pulsequery.api.models.ServiceUnitConstraint
import io.healthplatform.pulsequery.api.models.SqlConfig
import io.healthplatform.pulsequery.api.models.SqlPreviewPayload
import io.healthplatform.pulsequery.api.models.StaffingConstraint
import io.healthplatform.pulsequery.api.models.StaffingShiftAssignmentRow
import io.healthplatform.pulsequery.api.models.SurgicalBlockAssignmentRow
import io.healthplatform.pulsequery.api.models.SurgicalScheduleConstraint
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Serialization and property verification suite for OpenAPI model batch 8.
 */
class ApiModelsCoveragePart8Test {
    /** JSON format encoding explicit defaults for `shouldEncodeElementDefault` branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies JSON round-trips, defaults, and missing-field guards for ServiceUnitAssignmentRowAndServiceUnitConstraint. */
    @Test
    fun testServiceUnitAssignmentRowAndServiceUnitConstraint() {
        val minServiceUnitAssignmentRow = ServiceUnitAssignmentRow(service = "v1", unit = "v1", isHomeUnit = true, baselinePatientDays = 42.5, expertBaselinePatientDays = 42.5, optimizedPatientDays = 42.5, allocatedBeds = 42, deltaPatientDays = 42.5)
        val fullServiceUnitAssignmentRow = ServiceUnitAssignmentRow(service = "v1", unit = "v1", isHomeUnit = true, baselinePatientDays = 42.5, expertBaselinePatientDays = 42.5, optimizedPatientDays = 42.5, allocatedBeds = 42, deltaPatientDays = 42.5)
        val encMinServiceUnitAssignmentRow = ApiClient.JSON_DEFAULT.encodeToString(ServiceUnitAssignmentRow.serializer(), minServiceUnitAssignmentRow)
        val encDefServiceUnitAssignmentRow = jsonEncodeDefaults.encodeToString(ServiceUnitAssignmentRow.serializer(), minServiceUnitAssignmentRow)
        val encFullServiceUnitAssignmentRow = ApiClient.JSON_DEFAULT.encodeToString(ServiceUnitAssignmentRow.serializer(), fullServiceUnitAssignmentRow)
        assertEquals(minServiceUnitAssignmentRow, ApiClient.JSON_DEFAULT.decodeFromString(ServiceUnitAssignmentRow.serializer(), encMinServiceUnitAssignmentRow))
        assertTrue(encDefServiceUnitAssignmentRow.startsWith("{"))
        val decServiceUnitAssignmentRow = ApiClient.JSON_DEFAULT.decodeFromString(ServiceUnitAssignmentRow.serializer(), encFullServiceUnitAssignmentRow)
        assertEquals(fullServiceUnitAssignmentRow.service, decServiceUnitAssignmentRow.service)
        assertEquals(fullServiceUnitAssignmentRow.unit, decServiceUnitAssignmentRow.unit)
        assertEquals(fullServiceUnitAssignmentRow.isHomeUnit, decServiceUnitAssignmentRow.isHomeUnit)
        assertEquals(fullServiceUnitAssignmentRow.baselinePatientDays, decServiceUnitAssignmentRow.baselinePatientDays)
        assertEquals(fullServiceUnitAssignmentRow.expertBaselinePatientDays, decServiceUnitAssignmentRow.expertBaselinePatientDays)
        assertEquals(fullServiceUnitAssignmentRow.optimizedPatientDays, decServiceUnitAssignmentRow.optimizedPatientDays)
        assertEquals(fullServiceUnitAssignmentRow.allocatedBeds, decServiceUnitAssignmentRow.allocatedBeds)
        assertEquals(fullServiceUnitAssignmentRow.deltaPatientDays, decServiceUnitAssignmentRow.deltaPatientDays)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ServiceUnitAssignmentRow.serializer(), "{}") }.isFailure)
        val minServiceUnitConstraint = ServiceUnitConstraint(constraintType = ServiceUnitConstraint.ConstraintType.max_service_beds)
        val fullServiceUnitConstraint = ServiceUnitConstraint(constraintType = ServiceUnitConstraint.ConstraintType.max_service_beds, service = "v1", unit = "v1", value = 42.5, rationale = "v1")
        val encMinServiceUnitConstraint = ApiClient.JSON_DEFAULT.encodeToString(ServiceUnitConstraint.serializer(), minServiceUnitConstraint)
        val encDefServiceUnitConstraint = jsonEncodeDefaults.encodeToString(ServiceUnitConstraint.serializer(), minServiceUnitConstraint)
        val encFullServiceUnitConstraint = ApiClient.JSON_DEFAULT.encodeToString(ServiceUnitConstraint.serializer(), fullServiceUnitConstraint)
        assertEquals(minServiceUnitConstraint, ApiClient.JSON_DEFAULT.decodeFromString(ServiceUnitConstraint.serializer(), encMinServiceUnitConstraint))
        assertTrue(encDefServiceUnitConstraint.startsWith("{"))
        val decServiceUnitConstraint = ApiClient.JSON_DEFAULT.decodeFromString(ServiceUnitConstraint.serializer(), encFullServiceUnitConstraint)
        assertEquals(fullServiceUnitConstraint.constraintType, decServiceUnitConstraint.constraintType)
        assertEquals(fullServiceUnitConstraint.service, decServiceUnitConstraint.service)
        assertEquals(fullServiceUnitConstraint.unit, decServiceUnitConstraint.unit)
        assertEquals(fullServiceUnitConstraint.value, decServiceUnitConstraint.value)
        assertEquals(fullServiceUnitConstraint.rationale, decServiceUnitConstraint.rationale)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ServiceUnitConstraint.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for SqlConfigAndSqlPreviewPayload. */
    @Test
    fun testSqlConfigAndSqlPreviewPayload() {
        val minSqlConfig = SqlConfig()
        val fullSqlConfig = SqlConfig(query = "v1", x = 42, y = 42, w = 42, h = 42, xKey = "v1", yKey = "v1", allowNaturalText = true, processor = "v1", naturalTextPrompt = "v1", placeholderText = "v1", subtitle = "v1", description = "v1")
        val encMinSqlConfig = ApiClient.JSON_DEFAULT.encodeToString(SqlConfig.serializer(), minSqlConfig)
        val encDefSqlConfig = jsonEncodeDefaults.encodeToString(SqlConfig.serializer(), minSqlConfig)
        val encFullSqlConfig = ApiClient.JSON_DEFAULT.encodeToString(SqlConfig.serializer(), fullSqlConfig)
        assertEquals(minSqlConfig, ApiClient.JSON_DEFAULT.decodeFromString(SqlConfig.serializer(), encMinSqlConfig))
        assertTrue(encDefSqlConfig.startsWith("{"))
        val decSqlConfig = ApiClient.JSON_DEFAULT.decodeFromString(SqlConfig.serializer(), encFullSqlConfig)
        assertEquals(fullSqlConfig.query, decSqlConfig.query)
        assertEquals(fullSqlConfig.x, decSqlConfig.x)
        assertEquals(fullSqlConfig.y, decSqlConfig.y)
        assertEquals(fullSqlConfig.w, decSqlConfig.w)
        assertEquals(fullSqlConfig.h, decSqlConfig.h)
        assertEquals(fullSqlConfig.xKey, decSqlConfig.xKey)
        assertEquals(fullSqlConfig.yKey, decSqlConfig.yKey)
        assertEquals(fullSqlConfig.allowNaturalText, decSqlConfig.allowNaturalText)
        assertEquals(fullSqlConfig.processor, decSqlConfig.processor)
        assertEquals(fullSqlConfig.naturalTextPrompt, decSqlConfig.naturalTextPrompt)
        assertEquals(fullSqlConfig.placeholderText, decSqlConfig.placeholderText)
        assertEquals(fullSqlConfig.subtitle, decSqlConfig.subtitle)
        assertEquals(fullSqlConfig.description, decSqlConfig.description)
        val minSqlPreviewPayload = SqlPreviewPayload()
        val fullSqlPreviewPayload = SqlPreviewPayload(columns = listOf("v1"), data = listOf(buildJsonObject { put("k", "v") }), rowCount = 42, executionMs = 42, error = "v1")
        val encMinSqlPreviewPayload = ApiClient.JSON_DEFAULT.encodeToString(SqlPreviewPayload.serializer(), minSqlPreviewPayload)
        val encDefSqlPreviewPayload = jsonEncodeDefaults.encodeToString(SqlPreviewPayload.serializer(), minSqlPreviewPayload)
        val encFullSqlPreviewPayload = ApiClient.JSON_DEFAULT.encodeToString(SqlPreviewPayload.serializer(), fullSqlPreviewPayload)
        assertEquals(minSqlPreviewPayload, ApiClient.JSON_DEFAULT.decodeFromString(SqlPreviewPayload.serializer(), encMinSqlPreviewPayload))
        assertTrue(encDefSqlPreviewPayload.startsWith("{"))
        val decSqlPreviewPayload = ApiClient.JSON_DEFAULT.decodeFromString(SqlPreviewPayload.serializer(), encFullSqlPreviewPayload)
        assertEquals(fullSqlPreviewPayload.columns, decSqlPreviewPayload.columns)
        assertEquals(fullSqlPreviewPayload.data, decSqlPreviewPayload.data)
        assertEquals(fullSqlPreviewPayload.rowCount, decSqlPreviewPayload.rowCount)
        assertEquals(fullSqlPreviewPayload.executionMs, decSqlPreviewPayload.executionMs)
        assertEquals(fullSqlPreviewPayload.error, decSqlPreviewPayload.error)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for StaffingConstraintAndStaffingShiftAssignmentRow. */
    @Test
    fun testStaffingConstraintAndStaffingShiftAssignmentRow() {
        val minStaffingConstraint = StaffingConstraint(constraintType = StaffingConstraint.ConstraintType.seasonality_surge_multiplier)
        val fullStaffingConstraint = StaffingConstraint(constraintType = StaffingConstraint.ConstraintType.seasonality_surge_multiplier, unit = "v1", providerRole = StaffingConstraint.ProviderRole.FLOAT_RN, value = 42.5, rationale = "v1")
        val encMinStaffingConstraint = ApiClient.JSON_DEFAULT.encodeToString(StaffingConstraint.serializer(), minStaffingConstraint)
        val encDefStaffingConstraint = jsonEncodeDefaults.encodeToString(StaffingConstraint.serializer(), minStaffingConstraint)
        val encFullStaffingConstraint = ApiClient.JSON_DEFAULT.encodeToString(StaffingConstraint.serializer(), fullStaffingConstraint)
        assertEquals(minStaffingConstraint, ApiClient.JSON_DEFAULT.decodeFromString(StaffingConstraint.serializer(), encMinStaffingConstraint))
        assertTrue(encDefStaffingConstraint.startsWith("{"))
        val decStaffingConstraint = ApiClient.JSON_DEFAULT.decodeFromString(StaffingConstraint.serializer(), encFullStaffingConstraint)
        assertEquals(fullStaffingConstraint.constraintType, decStaffingConstraint.constraintType)
        assertEquals(fullStaffingConstraint.unit, decStaffingConstraint.unit)
        assertEquals(fullStaffingConstraint.providerRole, decStaffingConstraint.providerRole)
        assertEquals(fullStaffingConstraint.value, decStaffingConstraint.value)
        assertEquals(fullStaffingConstraint.rationale, decStaffingConstraint.rationale)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(StaffingConstraint.serializer(), "{}") }.isFailure)
        val minStaffingShiftAssignmentRow = StaffingShiftAssignmentRow(unit = "v1", seasonWindow = "v1", scheduledCoreRns = 42.5, scheduledFloatRns = 42.5, scheduledPhysicians = 42.5, unexpectedOvertimeShifts = 42.5, administrativeADays = 42.5, staffingCostPerPatientDay = 42.5, netMarginContribution = 42.5)
        val fullStaffingShiftAssignmentRow = StaffingShiftAssignmentRow(unit = "v1", seasonWindow = "v1", scheduledCoreRns = 42.5, scheduledFloatRns = 42.5, scheduledPhysicians = 42.5, unexpectedOvertimeShifts = 42.5, administrativeADays = 42.5, staffingCostPerPatientDay = 42.5, netMarginContribution = 42.5)
        val encMinStaffingShiftAssignmentRow = ApiClient.JSON_DEFAULT.encodeToString(StaffingShiftAssignmentRow.serializer(), minStaffingShiftAssignmentRow)
        val encDefStaffingShiftAssignmentRow = jsonEncodeDefaults.encodeToString(StaffingShiftAssignmentRow.serializer(), minStaffingShiftAssignmentRow)
        val encFullStaffingShiftAssignmentRow = ApiClient.JSON_DEFAULT.encodeToString(StaffingShiftAssignmentRow.serializer(), fullStaffingShiftAssignmentRow)
        assertEquals(minStaffingShiftAssignmentRow, ApiClient.JSON_DEFAULT.decodeFromString(StaffingShiftAssignmentRow.serializer(), encMinStaffingShiftAssignmentRow))
        assertTrue(encDefStaffingShiftAssignmentRow.startsWith("{"))
        val decStaffingShiftAssignmentRow = ApiClient.JSON_DEFAULT.decodeFromString(StaffingShiftAssignmentRow.serializer(), encFullStaffingShiftAssignmentRow)
        assertEquals(fullStaffingShiftAssignmentRow.unit, decStaffingShiftAssignmentRow.unit)
        assertEquals(fullStaffingShiftAssignmentRow.seasonWindow, decStaffingShiftAssignmentRow.seasonWindow)
        assertEquals(fullStaffingShiftAssignmentRow.scheduledCoreRns, decStaffingShiftAssignmentRow.scheduledCoreRns)
        assertEquals(fullStaffingShiftAssignmentRow.scheduledFloatRns, decStaffingShiftAssignmentRow.scheduledFloatRns)
        assertEquals(fullStaffingShiftAssignmentRow.scheduledPhysicians, decStaffingShiftAssignmentRow.scheduledPhysicians)
        assertEquals(fullStaffingShiftAssignmentRow.unexpectedOvertimeShifts, decStaffingShiftAssignmentRow.unexpectedOvertimeShifts)
        assertEquals(fullStaffingShiftAssignmentRow.administrativeADays, decStaffingShiftAssignmentRow.administrativeADays)
        assertEquals(fullStaffingShiftAssignmentRow.staffingCostPerPatientDay, decStaffingShiftAssignmentRow.staffingCostPerPatientDay)
        assertEquals(fullStaffingShiftAssignmentRow.netMarginContribution, decStaffingShiftAssignmentRow.netMarginContribution)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(StaffingShiftAssignmentRow.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for SurgicalBlockAssignmentRowAndSurgicalScheduleConstraint. */
    @Test
    fun testSurgicalBlockAssignmentRowAndSurgicalScheduleConstraint() {
        val minSurgicalBlockAssignmentRow = SurgicalBlockAssignmentRow(program = SurgicalBlockAssignmentRow.Program.POINTS, procedureGroup = "v1", recoveryUnit = "v1", dayOfWeek = SurgicalBlockAssignmentRow.DayOfWeek.Fri, baselineCases = 42.5, optimizedCases = 42.5, expectedPostopLosDays = 42.5, expectedUnitOccupancy = 42.5, unitCapacity = 42)
        val fullSurgicalBlockAssignmentRow = SurgicalBlockAssignmentRow(program = SurgicalBlockAssignmentRow.Program.POINTS, procedureGroup = "v1", recoveryUnit = "v1", dayOfWeek = SurgicalBlockAssignmentRow.DayOfWeek.Fri, baselineCases = 42.5, optimizedCases = 42.5, expectedPostopLosDays = 42.5, expectedUnitOccupancy = 42.5, unitCapacity = 42)
        val encMinSurgicalBlockAssignmentRow = ApiClient.JSON_DEFAULT.encodeToString(SurgicalBlockAssignmentRow.serializer(), minSurgicalBlockAssignmentRow)
        val encDefSurgicalBlockAssignmentRow = jsonEncodeDefaults.encodeToString(SurgicalBlockAssignmentRow.serializer(), minSurgicalBlockAssignmentRow)
        val encFullSurgicalBlockAssignmentRow = ApiClient.JSON_DEFAULT.encodeToString(SurgicalBlockAssignmentRow.serializer(), fullSurgicalBlockAssignmentRow)
        assertEquals(minSurgicalBlockAssignmentRow, ApiClient.JSON_DEFAULT.decodeFromString(SurgicalBlockAssignmentRow.serializer(), encMinSurgicalBlockAssignmentRow))
        assertTrue(encDefSurgicalBlockAssignmentRow.startsWith("{"))
        val decSurgicalBlockAssignmentRow = ApiClient.JSON_DEFAULT.decodeFromString(SurgicalBlockAssignmentRow.serializer(), encFullSurgicalBlockAssignmentRow)
        assertEquals(fullSurgicalBlockAssignmentRow.program, decSurgicalBlockAssignmentRow.program)
        assertEquals(fullSurgicalBlockAssignmentRow.procedureGroup, decSurgicalBlockAssignmentRow.procedureGroup)
        assertEquals(fullSurgicalBlockAssignmentRow.recoveryUnit, decSurgicalBlockAssignmentRow.recoveryUnit)
        assertEquals(fullSurgicalBlockAssignmentRow.dayOfWeek, decSurgicalBlockAssignmentRow.dayOfWeek)
        assertEquals(fullSurgicalBlockAssignmentRow.baselineCases, decSurgicalBlockAssignmentRow.baselineCases)
        assertEquals(fullSurgicalBlockAssignmentRow.optimizedCases, decSurgicalBlockAssignmentRow.optimizedCases)
        assertEquals(fullSurgicalBlockAssignmentRow.expectedPostopLosDays, decSurgicalBlockAssignmentRow.expectedPostopLosDays)
        assertEquals(fullSurgicalBlockAssignmentRow.expectedUnitOccupancy, decSurgicalBlockAssignmentRow.expectedUnitOccupancy)
        assertEquals(fullSurgicalBlockAssignmentRow.unitCapacity, decSurgicalBlockAssignmentRow.unitCapacity)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SurgicalBlockAssignmentRow.serializer(), "{}") }.isFailure)
        val minSurgicalScheduleConstraint = SurgicalScheduleConstraint(constraintType = SurgicalScheduleConstraint.ConstraintType.surgeon_block_cap)
        val fullSurgicalScheduleConstraint = SurgicalScheduleConstraint(constraintType = SurgicalScheduleConstraint.ConstraintType.surgeon_block_cap, program = SurgicalScheduleConstraint.Program.BEDS, procedureGroup = "v1", recoveryUnit = "v1", dayOfWeek = SurgicalScheduleConstraint.DayOfWeek.Fri, value = 42.5, rationale = "v1")
        val encMinSurgicalScheduleConstraint = ApiClient.JSON_DEFAULT.encodeToString(SurgicalScheduleConstraint.serializer(), minSurgicalScheduleConstraint)
        val encDefSurgicalScheduleConstraint = jsonEncodeDefaults.encodeToString(SurgicalScheduleConstraint.serializer(), minSurgicalScheduleConstraint)
        val encFullSurgicalScheduleConstraint = ApiClient.JSON_DEFAULT.encodeToString(SurgicalScheduleConstraint.serializer(), fullSurgicalScheduleConstraint)
        assertEquals(minSurgicalScheduleConstraint, ApiClient.JSON_DEFAULT.decodeFromString(SurgicalScheduleConstraint.serializer(), encMinSurgicalScheduleConstraint))
        assertTrue(encDefSurgicalScheduleConstraint.startsWith("{"))
        val decSurgicalScheduleConstraint = ApiClient.JSON_DEFAULT.decodeFromString(SurgicalScheduleConstraint.serializer(), encFullSurgicalScheduleConstraint)
        assertEquals(fullSurgicalScheduleConstraint.constraintType, decSurgicalScheduleConstraint.constraintType)
        assertEquals(fullSurgicalScheduleConstraint.program, decSurgicalScheduleConstraint.program)
        assertEquals(fullSurgicalScheduleConstraint.procedureGroup, decSurgicalScheduleConstraint.procedureGroup)
        assertEquals(fullSurgicalScheduleConstraint.recoveryUnit, decSurgicalScheduleConstraint.recoveryUnit)
        assertEquals(fullSurgicalScheduleConstraint.dayOfWeek, decSurgicalScheduleConstraint.dayOfWeek)
        assertEquals(fullSurgicalScheduleConstraint.value, decSurgicalScheduleConstraint.value)
        assertEquals(fullSurgicalScheduleConstraint.rationale, decSurgicalScheduleConstraint.rationale)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SurgicalScheduleConstraint.serializer(), "{}") }.isFailure)
    }
}

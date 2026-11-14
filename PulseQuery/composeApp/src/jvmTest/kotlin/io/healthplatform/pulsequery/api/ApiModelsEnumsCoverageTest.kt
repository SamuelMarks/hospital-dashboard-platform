/**
 * Unit tests verifying kotlinx.serialization round-trips, default values, and getters
 * for OpenAPI model enumerations.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.AlertSeverity
import io.healthplatform.pulsequery.api.models.BedCapacityAlert
import io.healthplatform.pulsequery.api.models.DesEvaluationSummary
import io.healthplatform.pulsequery.api.models.DuckDbHealthSchema
import io.healthplatform.pulsequery.api.models.HttpConfig
import io.healthplatform.pulsequery.api.models.InstitutionProfileSchema
import io.healthplatform.pulsequery.api.models.LlmOutputAnalyticsRow
import io.healthplatform.pulsequery.api.models.ModelCompendiumEntrySchema
import io.healthplatform.pulsequery.api.models.OptimizationIterationRequest
import io.healthplatform.pulsequery.api.models.OptimizationSessionCreate
import io.healthplatform.pulsequery.api.models.OptimizationSessionResponse
import io.healthplatform.pulsequery.api.models.OptimizationSolutionPayload
import io.healthplatform.pulsequery.api.models.OptimizationSolveRequest
import io.healthplatform.pulsequery.api.models.OptimizationSurveyCreate
import io.healthplatform.pulsequery.api.models.OptimizationSurveyResponse
import io.healthplatform.pulsequery.api.models.QuickActionDefinitionSchema
import io.healthplatform.pulsequery.api.models.QuickActionExecutionRequest
import io.healthplatform.pulsequery.api.models.QuickActionExecutionResponse
import io.healthplatform.pulsequery.api.models.ServiceUnitConstraint
import io.healthplatform.pulsequery.api.models.SqlConfig
import io.healthplatform.pulsequery.api.models.StaffingConstraint
import io.healthplatform.pulsequery.api.models.SurgicalBlockAssignmentRow
import io.healthplatform.pulsequery.api.models.SurgicalScheduleConstraint
import io.healthplatform.pulsequery.api.models.TextConfig
import io.healthplatform.pulsequery.api.models.Token
import io.healthplatform.pulsequery.api.models.ValidationErrorLocInner
import io.healthplatform.pulsequery.api.models.WidgetCreateHttp
import io.healthplatform.pulsequery.api.models.WidgetCreateSql
import io.healthplatform.pulsequery.api.models.WidgetCreateText
import io.healthplatform.pulsequery.api.models.WidgetExecutionPayload
import io.healthplatform.pulsequery.api.models.WidgetIn
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Verification suite for all generated OpenAPI enum wire values and codecs.
 */
class ApiModelsEnumsCoverageTest {
    /** Verifies OpenAPI enum wire values and codecs (part 1). */
    @Test
    fun testOpenApiEnumsPart1() {
        val locInner = ValidationErrorLocInner()
        val locJson = ApiClient.JSON_DEFAULT.encodeToString(ValidationErrorLocInner.serializer(), locInner)
        assertNotNull(ApiClient.JSON_DEFAULT.decodeFromString(ValidationErrorLocInner.serializer(), locJson))
        assertEquals("INFO", AlertSeverity.INFO.value)
        assertEquals("WARNING", AlertSeverity.WARNING.value)
        assertEquals("CRITICAL", AlertSeverity.CRITICAL.value)
        assertEquals("INFO", AlertSeverity.INFO.toString())
        assertEquals("INFO", AlertSeverity.encode(AlertSeverity.INFO))
        assertNull(AlertSeverity.encode(null))
        assertEquals(AlertSeverity.INFO, AlertSeverity.decode("INFO"))
        assertEquals(AlertSeverity.INFO, AlertSeverity.decode("info"))
        assertNull(AlertSeverity.decode("__invalid__"))
        assertNull(AlertSeverity.decode(null))
        assertEquals("INFO", BedCapacityAlert.Severity.INFO.value)
        assertEquals("WARNING", BedCapacityAlert.Severity.WARNING.value)
        assertEquals("CRITICAL", BedCapacityAlert.Severity.CRITICAL.value)
        assertEquals("service_unit", DesEvaluationSummary.UseCase.service_unit.value)
        assertEquals("surgical_scheduling", DesEvaluationSummary.UseCase.surgical_scheduling.value)
        assertEquals("staffing_optimization", DesEvaluationSummary.UseCase.staffing_optimization.value)
        assertEquals("GET", HttpConfig.Method.GET.value)
        assertEquals("POST", HttpConfig.Method.POST.value)
        assertEquals("PUT", HttpConfig.Method.PUT.value)
        assertEquals("DELETE", HttpConfig.Method.DELETE.value)
        assertEquals("PATCH", HttpConfig.Method.PATCH.value)
        assertEquals("pediatric", InstitutionProfileSchema.HospitalType.pediatric.value)
        assertEquals("adult", InstitutionProfileSchema.HospitalType.adult.value)
        assertEquals("chat", LlmOutputAnalyticsRow.Source.chat.value)
        assertEquals("ai", LlmOutputAnalyticsRow.Source.ai.value)
        assertEquals("optimization", LlmOutputAnalyticsRow.Source.optimization.value)
        assertEquals("gemini", ModelCompendiumEntrySchema.Family.gemini.value)
        assertEquals("gemma", ModelCompendiumEntrySchema.Family.gemma.value)
        assertEquals("medgemma", ModelCompendiumEntrySchema.Family.medgemma.value)
        assertEquals("vaultgemma", ModelCompendiumEntrySchema.Family.vaultgemma.value)
        assertEquals("deepseek", ModelCompendiumEntrySchema.Family.deepseek.value)
        assertEquals("llama", ModelCompendiumEntrySchema.Family.llama.value)
        assertEquals("litert_odml", ModelCompendiumEntrySchema.Family.litert_odml.value)
        assertEquals("gcp_cloud", ModelCompendiumEntrySchema.DeploymentTarget.gcp_cloud.value)
        assertEquals("tpu_fine_tuned", ModelCompendiumEntrySchema.DeploymentTarget.tpu_fine_tuned.value)
        assertEquals("local_ollama", ModelCompendiumEntrySchema.DeploymentTarget.local_ollama.value)
        assertEquals("litert_on_device", ModelCompendiumEntrySchema.DeploymentTarget.litert_on_device.value)
        assertEquals("patient_days_by_unit", OptimizationIterationRequest.QuickActionId.patient_days_by_unit.value)
        assertEquals("patient_days_by_service", OptimizationIterationRequest.QuickActionId.patient_days_by_service.value)
        assertEquals("combined_analysis", OptimizationIterationRequest.QuickActionId.combined_analysis.value)
        assertEquals("summary_statistics", OptimizationIterationRequest.QuickActionId.summary_statistics.value)
        assertEquals("optimize_service_units", OptimizationIterationRequest.QuickActionId.optimize_service_units.value)
        assertEquals("smooth_surgical_schedule", OptimizationIterationRequest.QuickActionId.smooth_surgical_schedule.value)
        assertEquals("optimize_nurse_staffing", OptimizationIterationRequest.QuickActionId.optimize_nurse_staffing.value)
        assertEquals("service_unit", OptimizationSessionCreate.UseCase.service_unit.value)
        assertEquals("surgical_scheduling", OptimizationSessionCreate.UseCase.surgical_scheduling.value)
        assertEquals("staffing_optimization", OptimizationSessionCreate.UseCase.staffing_optimization.value)
        assertEquals("service_unit", OptimizationSessionResponse.UseCase.service_unit.value)
        assertEquals("surgical_scheduling", OptimizationSessionResponse.UseCase.surgical_scheduling.value)
        assertEquals("staffing_optimization", OptimizationSessionResponse.UseCase.staffing_optimization.value)
        assertEquals("service_unit", OptimizationSolutionPayload.UseCase.service_unit.value)
        assertEquals("surgical_scheduling", OptimizationSolutionPayload.UseCase.surgical_scheduling.value)
        assertEquals("staffing_optimization", OptimizationSolutionPayload.UseCase.staffing_optimization.value)
        assertEquals("OPTIMAL", OptimizationSolutionPayload.SolverStatus.OPTIMAL.value)
        assertEquals("FEASIBLE", OptimizationSolutionPayload.SolverStatus.FEASIBLE.value)
        assertEquals("INFEASIBLE", OptimizationSolutionPayload.SolverStatus.INFEASIBLE.value)
        assertEquals("service_unit", OptimizationSolveRequest.UseCase.service_unit.value)
        assertEquals("surgical_scheduling", OptimizationSolveRequest.UseCase.surgical_scheduling.value)
        assertEquals("staffing_optimization", OptimizationSolveRequest.UseCase.staffing_optimization.value)
        assertEquals("service_unit", OptimizationSurveyCreate.UseCase.service_unit.value)
    }

    /** Verifies OpenAPI enum wire values and codecs (part 2). */
    @Test
    fun testOpenApiEnumsPart2() {
        assertEquals("surgical_scheduling", OptimizationSurveyCreate.UseCase.surgical_scheduling.value)
        assertEquals("staffing_optimization", OptimizationSurveyCreate.UseCase.staffing_optimization.value)
        assertEquals("service_unit", OptimizationSurveyResponse.UseCase.service_unit.value)
        assertEquals("surgical_scheduling", OptimizationSurveyResponse.UseCase.surgical_scheduling.value)
        assertEquals("staffing_optimization", OptimizationSurveyResponse.UseCase.staffing_optimization.value)
        assertEquals("patient_days_by_unit", QuickActionDefinitionSchema.ActionId.patient_days_by_unit.value)
        assertEquals("patient_days_by_service", QuickActionDefinitionSchema.ActionId.patient_days_by_service.value)
        assertEquals("combined_analysis", QuickActionDefinitionSchema.ActionId.combined_analysis.value)
        assertEquals("summary_statistics", QuickActionDefinitionSchema.ActionId.summary_statistics.value)
        assertEquals("optimize_service_units", QuickActionDefinitionSchema.ActionId.optimize_service_units.value)
        assertEquals("smooth_surgical_schedule", QuickActionDefinitionSchema.ActionId.smooth_surgical_schedule.value)
        assertEquals("optimize_nurse_staffing", QuickActionDefinitionSchema.ActionId.optimize_nurse_staffing.value)
        assertEquals("service_unit", QuickActionDefinitionSchema.UseCase.service_unit.value)
        assertEquals("surgical_scheduling", QuickActionDefinitionSchema.UseCase.surgical_scheduling.value)
        assertEquals("staffing_optimization", QuickActionDefinitionSchema.UseCase.staffing_optimization.value)
        assertEquals("service_unit", QuickActionExecutionRequest.UseCase.service_unit.value)
        assertEquals("surgical_scheduling", QuickActionExecutionRequest.UseCase.surgical_scheduling.value)
        assertEquals("staffing_optimization", QuickActionExecutionRequest.UseCase.staffing_optimization.value)
        assertEquals("patient_days_by_unit", QuickActionExecutionResponse.ActionId.patient_days_by_unit.value)
        assertEquals("patient_days_by_service", QuickActionExecutionResponse.ActionId.patient_days_by_service.value)
        assertEquals("combined_analysis", QuickActionExecutionResponse.ActionId.combined_analysis.value)
        assertEquals("summary_statistics", QuickActionExecutionResponse.ActionId.summary_statistics.value)
        assertEquals("optimize_service_units", QuickActionExecutionResponse.ActionId.optimize_service_units.value)
        assertEquals("smooth_surgical_schedule", QuickActionExecutionResponse.ActionId.smooth_surgical_schedule.value)
        assertEquals("optimize_nurse_staffing", QuickActionExecutionResponse.ActionId.optimize_nurse_staffing.value)
        assertEquals("lock_service_to_unit", ServiceUnitConstraint.ConstraintType.lock_service_to_unit.value)
        assertEquals("prohibit_service_on_unit", ServiceUnitConstraint.ConstraintType.prohibit_service_on_unit.value)
        assertEquals("unit_capacity_delta", ServiceUnitConstraint.ConstraintType.unit_capacity_delta.value)
        assertEquals("unit_capacity_override", ServiceUnitConstraint.ConstraintType.unit_capacity_override.value)
        assertEquals("min_service_beds", ServiceUnitConstraint.ConstraintType.min_service_beds.value)
        assertEquals("max_service_beds", ServiceUnitConstraint.ConstraintType.max_service_beds.value)
        assertEquals("max_overtime_shifts", StaffingConstraint.ConstraintType.max_overtime_shifts.value)
        assertEquals("max_a_days", StaffingConstraint.ConstraintType.max_a_days.value)
        assertEquals("min_nurse_to_patient_ratio", StaffingConstraint.ConstraintType.min_nurse_to_patient_ratio.value)
        assertEquals("float_pool_cap", StaffingConstraint.ConstraintType.float_pool_cap.value)
        assertEquals("seasonality_surge_multiplier", StaffingConstraint.ConstraintType.seasonality_surge_multiplier.value)
        assertEquals("RN", StaffingConstraint.ProviderRole.RN.value)
        assertEquals("MD", StaffingConstraint.ProviderRole.MD.value)
        assertEquals("NP_PA", StaffingConstraint.ProviderRole.NP_PA.value)
        assertEquals("FLOAT_RN", StaffingConstraint.ProviderRole.FLOAT_RN.value)
        assertEquals("BEDS", SurgicalBlockAssignmentRow.Program.BEDS.value)
        assertEquals("POINTS", SurgicalBlockAssignmentRow.Program.POINTS.value)
        assertEquals("Mon", SurgicalBlockAssignmentRow.DayOfWeek.Mon.value)
        assertEquals("Tue", SurgicalBlockAssignmentRow.DayOfWeek.Tue.value)
        assertEquals("Wed", SurgicalBlockAssignmentRow.DayOfWeek.Wed.value)
        assertEquals("Thu", SurgicalBlockAssignmentRow.DayOfWeek.Thu.value)
        assertEquals("Fri", SurgicalBlockAssignmentRow.DayOfWeek.Fri.value)
        assertEquals("max_daily_postop_admits", SurgicalScheduleConstraint.ConstraintType.max_daily_postop_admits.value)
        assertEquals("lock_procedure_day", SurgicalScheduleConstraint.ConstraintType.lock_procedure_day.value)
        assertEquals("prohibit_procedure_day", SurgicalScheduleConstraint.ConstraintType.prohibit_procedure_day.value)
        assertEquals("reserve_emergency_beds", SurgicalScheduleConstraint.ConstraintType.reserve_emergency_beds.value)
        assertEquals("surgeon_block_cap", SurgicalScheduleConstraint.ConstraintType.surgeon_block_cap.value)
        assertEquals("BEDS", SurgicalScheduleConstraint.Program.BEDS.value)
        assertEquals("POINTS", SurgicalScheduleConstraint.Program.POINTS.value)
        assertEquals("ALL", SurgicalScheduleConstraint.Program.ALL.value)
        assertEquals("Mon", SurgicalScheduleConstraint.DayOfWeek.Mon.value)
        assertEquals("Tue", SurgicalScheduleConstraint.DayOfWeek.Tue.value)
        assertEquals("Wed", SurgicalScheduleConstraint.DayOfWeek.Wed.value)
        assertEquals("Thu", SurgicalScheduleConstraint.DayOfWeek.Thu.value)
        assertEquals("Fri", SurgicalScheduleConstraint.DayOfWeek.Fri.value)
        assertEquals("HTTP", WidgetCreateHttp.Type.HTTP.value)
        assertEquals("SQL", WidgetCreateSql.Type.SQL.value)
        assertEquals("TEXT", WidgetCreateText.Type.TEXT.value)
        assertEquals("markdown", WidgetCreateText.Visualization.markdown.value)
    }

    /** Verifies [WidgetExecutionPayload] and [WidgetIn] polymorphic sealed hierarchies and [WidgetInSerializer]. */
    @Test
    fun testWidgetExecutionPayloadAndWidgetInPolymorphism() {
        val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }
        val sqlPay = WidgetExecutionPayload.SqlExecutionPayload(
            data = listOf(mapOf("c" to JsonPrimitive(1))),
            columns = listOf("c"),
            error = "warn",
            generatedSql = "SELECT 1",
            processorUsed = "SQL",
            naturalText = "count"
        )
        val httpPay = WidgetExecutionPayload.HttpExecutionPayload(data = JsonPrimitive("ok"), status = 201, error = "timeout")
        val txtPay = WidgetExecutionPayload.TextExecutionPayload(status = "custom", data = JsonPrimitive("md"), error = "warn")
        val errPayMin = WidgetExecutionPayload.ErrorExecutionPayload(error = "fail_min")
        val errPay = WidgetExecutionPayload.ErrorExecutionPayload(
            error = "fail",
            data = JsonPrimitive("raw"),
            columns = listOf("c"),
            generatedSql = "SELECT 0",
            processorUsed = "SQL",
            naturalText = "bad"
        )
        assertEquals(sqlPay.columns, listOf("c"))
        assertEquals(201, httpPay.status)
        assertEquals("custom", txtPay.status)
        assertEquals("fail", errPay.error)
        assertNull(errPayMin.columns)
        assertTrue(runCatching {
            ApiClient.JSON_DEFAULT.decodeFromString(WidgetExecutionPayload.ErrorExecutionPayload.serializer(), "{}")
        }.isFailure)
        assertEquals(
            WidgetExecutionPayload.ErrorExecutionPayload(error = "boom"),
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetExecutionPayload.serializer(),
                """{"type":"error","error":"boom"}"""
            )
        )

        for (p in listOf<WidgetExecutionPayload>(
            WidgetExecutionPayload.SqlExecutionPayload(),
            sqlPay,
            WidgetExecutionPayload.HttpExecutionPayload(),
            httpPay,
            WidgetExecutionPayload.TextExecutionPayload(),
            txtPay,
            errPayMin,
            errPay
        )) {
            val enc = ApiClient.JSON_DEFAULT.encodeToString(WidgetExecutionPayload.serializer(), p)
            assertEquals(p, ApiClient.JSON_DEFAULT.decodeFromString(WidgetExecutionPayload.serializer(), enc))
            val encDef = jsonEncodeDefaults.encodeToString(WidgetExecutionPayload.serializer(), p)
            assertEquals(p, ApiClient.JSON_DEFAULT.decodeFromString(WidgetExecutionPayload.serializer(), encDef))
        }

        val wSqlMin = WidgetIn.Sql(title = "S", config = SqlConfig())
        val wSqlFull = WidgetIn.Sql(title = "S", subtitle = "sub", type = "SQL_CUSTOM", visualization = "bar_chart", config = SqlConfig(query = "SELECT 1", x = null, y = null, w = null, h = null))
        val wTxtMin = WidgetIn.Text(title = "T", config = TextConfig(content = "hi", x = null, y = null, w = null, h = null))
        val wTxtFull = WidgetIn.Text(title = "T", subtitle = "sub", type = "TEXT_CUSTOM", visualization = "custom_md", config = TextConfig(content = "hi"))
        val wHttpMin = WidgetIn.Http(title = "H", config = HttpConfig(url = "https://h.org", x = null, y = null, w = null, h = null, method = null, metaForwardAuth = null))
        val wHttpFull = WidgetIn.Http(title = "H", subtitle = "sub", type = "HTTP_CUSTOM", visualization = "metric", config = HttpConfig(url = "https://h.org"))

        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetIn.Sql.serializer(), "{}") }.isFailure)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetIn.Text.serializer(), "{}") }.isFailure)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetIn.Http.serializer(), "{}") }.isFailure)
        assertEquals(
            wSqlMin,
            ApiClient.JSON_DEFAULT.decodeFromString(WidgetIn.Sql.serializer(), """{"title":"S","config":{}}""")
        )
        assertEquals(
            WidgetIn.Text(title = "T", config = TextConfig(content = "hi")),
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetIn.Text.serializer(),
                """{"title":"T","config":{"content":"hi"}}"""
            )
        )
        assertEquals(
            WidgetIn.Http(title = "H", config = HttpConfig(url = "https://h.org")),
            ApiClient.JSON_DEFAULT.decodeFromString(
                WidgetIn.Http.serializer(),
                """{"title":"H","config":{"url":"https://h.org"}}"""
            )
        )

        for (s in listOf(wSqlMin, wSqlFull)) {
            val e1 = ApiClient.JSON_DEFAULT.encodeToString(WidgetIn.Sql.serializer(), s)
            val e2 = jsonEncodeDefaults.encodeToString(WidgetIn.Sql.serializer(), s)
            assertEquals(s, ApiClient.JSON_DEFAULT.decodeFromString(WidgetIn.Sql.serializer(), e1))
            assertEquals(s, ApiClient.JSON_DEFAULT.decodeFromString(WidgetIn.Sql.serializer(), e2))
        }
        for (t in listOf(wTxtMin, wTxtFull)) {
            val e1 = ApiClient.JSON_DEFAULT.encodeToString(WidgetIn.Text.serializer(), t)
            val e2 = jsonEncodeDefaults.encodeToString(WidgetIn.Text.serializer(), t)
            assertEquals(t, ApiClient.JSON_DEFAULT.decodeFromString(WidgetIn.Text.serializer(), e1))
            assertEquals(t, ApiClient.JSON_DEFAULT.decodeFromString(WidgetIn.Text.serializer(), e2))
        }
        for (h in listOf(wHttpMin, wHttpFull)) {
            val e1 = ApiClient.JSON_DEFAULT.encodeToString(WidgetIn.Http.serializer(), h)
            val e2 = jsonEncodeDefaults.encodeToString(WidgetIn.Http.serializer(), h)
            assertEquals(h, ApiClient.JSON_DEFAULT.decodeFromString(WidgetIn.Http.serializer(), e1))
            assertEquals(h, ApiClient.JSON_DEFAULT.decodeFromString(WidgetIn.Http.serializer(), e2))
        }
        for (w in listOf<WidgetIn>(wSqlMin, wTxtMin, wHttpMin)) {
            val enc = ApiClient.JSON_DEFAULT.encodeToString(WidgetIn.serializer(), w)
            val dec = ApiClient.JSON_DEFAULT.decodeFromString(WidgetIn.serializer(), enc)
            assertEquals(w.title, dec.title)
            assertEquals(w.type, dec.type)
            assertEquals(w.visualization, dec.visualization)
        }
        val missingType = ApiClient.JSON_DEFAULT.decodeFromString(
            WidgetIn.serializer(),
            """{"title":"NoType","visualization":"table","config":{"query":"SELECT 1"}}"""
        )
        assertTrue(missingType is WidgetIn.Sql)

        val tokNulls = Token(accessToken = "jwt", tokenType = null, refreshToken = null, expiresIn = null)
        assertEquals(tokNulls, ApiClient.JSON_DEFAULT.decodeFromString(Token.serializer(), ApiClient.JSON_DEFAULT.encodeToString(Token.serializer(), tokNulls)))
        val desNulls = DesEvaluationSummary(
            useCase = DesEvaluationSummary.UseCase.service_unit,
            overallExpertGapPct = 1.5,
            metrics = emptyList(),
            replications = null,
            horizonDays = null
        )
        assertEquals(desNulls, ApiClient.JSON_DEFAULT.decodeFromString(DesEvaluationSummary.serializer(), ApiClient.JSON_DEFAULT.encodeToString(DesEvaluationSummary.serializer(), desNulls)))
        val duckNulls = DuckDbHealthSchema(status = "ready", totalTables = null)
        assertEquals(duckNulls, ApiClient.JSON_DEFAULT.decodeFromString(DuckDbHealthSchema.serializer(), ApiClient.JSON_DEFAULT.encodeToString(DuckDbHealthSchema.serializer(), duckNulls)))
        val wctNullVis = WidgetCreateText(title = "T", type = WidgetCreateText.Type.TEXT, config = TextConfig(content = "c"), visualization = null)
        assertEquals(wctNullVis, ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateText.serializer(), ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateText.serializer(), wctNullVis)))
    }
}

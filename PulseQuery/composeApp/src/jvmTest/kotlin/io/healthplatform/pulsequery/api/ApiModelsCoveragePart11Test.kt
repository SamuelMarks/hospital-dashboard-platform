/**
 * Unit tests verifying kotlinx.serialization round-trips, default values, and getters
 * for OpenAPI model batch 11.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.FederatedAggregationRequest
import io.healthplatform.pulsequery.api.models.FederatedAggregationResponse
import io.healthplatform.pulsequery.api.models.FederatedNodeContributionSchema
import io.healthplatform.pulsequery.api.models.ModelBenchmarkSummaryItem
import io.healthplatform.pulsequery.api.models.ModelComparisonReportResponse
import io.healthplatform.pulsequery.api.models.SqlConfig
import io.healthplatform.pulsequery.api.models.TextConfig
import io.healthplatform.pulsequery.api.models.TpuOperationalCostEstimate
import io.healthplatform.pulsequery.api.models.WidgetCreateSql
import io.healthplatform.pulsequery.api.models.WidgetCreateText
import io.healthplatform.pulsequery.api.models.WidgetRefreshRequest
import io.healthplatform.pulsequery.api.models.WidgetReorderItem
import io.healthplatform.pulsequery.api.models.WidgetReorderRequest
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.api.models.WidgetUpdate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Serialization and property verification suite for OpenAPI model batch 11.
 */
class ApiModelsCoveragePart11Test {
    /** JSON format encoding explicit defaults for `shouldEncodeElementDefault` branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies JSON round-trips, defaults, and missing-field guards for WidgetCreateSqlAndWidgetCreateText. */
    @Test
    fun testWidgetCreateSqlAndWidgetCreateText() {
        val minWidgetCreateSql = WidgetCreateSql(title = "v1", type = WidgetCreateSql.Type.SQL, visualization = "v1", config = SqlConfig())
        val fullWidgetCreateSql = WidgetCreateSql(title = "v1", type = WidgetCreateSql.Type.SQL, visualization = "v1", config = SqlConfig())
        val encMinWidgetCreateSql = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateSql.serializer(), minWidgetCreateSql)
        val encDefWidgetCreateSql = jsonEncodeDefaults.encodeToString(WidgetCreateSql.serializer(), minWidgetCreateSql)
        val encFullWidgetCreateSql = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateSql.serializer(), fullWidgetCreateSql)
        assertEquals(minWidgetCreateSql, ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateSql.serializer(), encMinWidgetCreateSql))
        assertTrue(encDefWidgetCreateSql.startsWith("{"))
        val decWidgetCreateSql = ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateSql.serializer(), encFullWidgetCreateSql)
        assertEquals(fullWidgetCreateSql.title, decWidgetCreateSql.title)
        assertEquals(fullWidgetCreateSql.type, decWidgetCreateSql.type)
        assertEquals(fullWidgetCreateSql.visualization, decWidgetCreateSql.visualization)
        assertEquals(fullWidgetCreateSql.config, decWidgetCreateSql.config)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateSql.serializer(), "{}") }.isFailure)
        val minWidgetCreateText = WidgetCreateText(title = "v1", type = WidgetCreateText.Type.TEXT, config = TextConfig(content = "v1"))
        val fullWidgetCreateText = WidgetCreateText(title = "v1", type = WidgetCreateText.Type.TEXT, config = TextConfig(content = "v1"), visualization = WidgetCreateText.Visualization.markdown)
        val encMinWidgetCreateText = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateText.serializer(), minWidgetCreateText)
        val encDefWidgetCreateText = jsonEncodeDefaults.encodeToString(WidgetCreateText.serializer(), minWidgetCreateText)
        val encFullWidgetCreateText = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateText.serializer(), fullWidgetCreateText)
        assertEquals(minWidgetCreateText, ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateText.serializer(), encMinWidgetCreateText))
        assertTrue(encDefWidgetCreateText.startsWith("{"))
        val decWidgetCreateText = ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateText.serializer(), encFullWidgetCreateText)
        assertEquals(fullWidgetCreateText.title, decWidgetCreateText.title)
        assertEquals(fullWidgetCreateText.type, decWidgetCreateText.type)
        assertEquals(fullWidgetCreateText.config, decWidgetCreateText.config)
        assertEquals(fullWidgetCreateText.visualization, decWidgetCreateText.visualization)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateText.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for WidgetRefreshRequestAndWidgetReorderItem. */
    @Test
    fun testWidgetRefreshRequestAndWidgetReorderItem() {
        val minWidgetRefreshRequest = WidgetRefreshRequest()
        val fullWidgetRefreshRequest = WidgetRefreshRequest(globalParams = mapOf("k" to JsonPrimitive("scalar")), naturalText = "v1", processor = "v1", dept = "v1", department = "v1", service = "v1", startDate = "v1", endDate = "v1", unit = "v1")
        val encMinWidgetRefreshRequest = ApiClient.JSON_DEFAULT.encodeToString(WidgetRefreshRequest.serializer(), minWidgetRefreshRequest)
        val encDefWidgetRefreshRequest = jsonEncodeDefaults.encodeToString(WidgetRefreshRequest.serializer(), minWidgetRefreshRequest)
        val encFullWidgetRefreshRequest = ApiClient.JSON_DEFAULT.encodeToString(WidgetRefreshRequest.serializer(), fullWidgetRefreshRequest)
        assertEquals(minWidgetRefreshRequest, ApiClient.JSON_DEFAULT.decodeFromString(WidgetRefreshRequest.serializer(), encMinWidgetRefreshRequest))
        assertTrue(encDefWidgetRefreshRequest.startsWith("{"))
        val decWidgetRefreshRequest = ApiClient.JSON_DEFAULT.decodeFromString(WidgetRefreshRequest.serializer(), encFullWidgetRefreshRequest)
        assertEquals(fullWidgetRefreshRequest.globalParams, decWidgetRefreshRequest.globalParams)
        assertEquals(fullWidgetRefreshRequest.naturalText, decWidgetRefreshRequest.naturalText)
        assertEquals(fullWidgetRefreshRequest.processor, decWidgetRefreshRequest.processor)
        assertEquals(fullWidgetRefreshRequest.dept, decWidgetRefreshRequest.dept)
        assertEquals(fullWidgetRefreshRequest.department, decWidgetRefreshRequest.department)
        assertEquals(fullWidgetRefreshRequest.service, decWidgetRefreshRequest.service)
        assertEquals(fullWidgetRefreshRequest.startDate, decWidgetRefreshRequest.startDate)
        assertEquals(fullWidgetRefreshRequest.endDate, decWidgetRefreshRequest.endDate)
        assertEquals(fullWidgetRefreshRequest.unit, decWidgetRefreshRequest.unit)
        val minWidgetReorderItem = WidgetReorderItem(id = "v1", order = 42)
        val fullWidgetReorderItem = WidgetReorderItem(id = "v1", order = 42, group = "v1")
        val encMinWidgetReorderItem = ApiClient.JSON_DEFAULT.encodeToString(WidgetReorderItem.serializer(), minWidgetReorderItem)
        val encDefWidgetReorderItem = jsonEncodeDefaults.encodeToString(WidgetReorderItem.serializer(), minWidgetReorderItem)
        val encFullWidgetReorderItem = ApiClient.JSON_DEFAULT.encodeToString(WidgetReorderItem.serializer(), fullWidgetReorderItem)
        assertEquals(minWidgetReorderItem, ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderItem.serializer(), encMinWidgetReorderItem))
        assertTrue(encDefWidgetReorderItem.startsWith("{"))
        val decWidgetReorderItem = ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderItem.serializer(), encFullWidgetReorderItem)
        assertEquals(fullWidgetReorderItem.id, decWidgetReorderItem.id)
        assertEquals(fullWidgetReorderItem.order, decWidgetReorderItem.order)
        assertEquals(fullWidgetReorderItem.group, decWidgetReorderItem.group)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderItem.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for WidgetReorderRequestAndWidgetResponse. */
    @Test
    fun testWidgetReorderRequestAndWidgetResponse() {
        val minWidgetReorderRequest = WidgetReorderRequest(items = listOf(WidgetReorderItem(id = "v1", order = 42)))
        val fullWidgetReorderRequest = WidgetReorderRequest(items = listOf(WidgetReorderItem(id = "v1", order = 42)))
        val encMinWidgetReorderRequest = ApiClient.JSON_DEFAULT.encodeToString(WidgetReorderRequest.serializer(), minWidgetReorderRequest)
        val encDefWidgetReorderRequest = jsonEncodeDefaults.encodeToString(WidgetReorderRequest.serializer(), minWidgetReorderRequest)
        val encFullWidgetReorderRequest = ApiClient.JSON_DEFAULT.encodeToString(WidgetReorderRequest.serializer(), fullWidgetReorderRequest)
        assertEquals(minWidgetReorderRequest, ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderRequest.serializer(), encMinWidgetReorderRequest))
        assertTrue(encDefWidgetReorderRequest.startsWith("{"))
        val decWidgetReorderRequest = ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderRequest.serializer(), encFullWidgetReorderRequest)
        assertEquals(fullWidgetReorderRequest.items, decWidgetReorderRequest.items)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetReorderRequest.serializer(), "{}") }.isFailure)
        val minWidgetResponse = WidgetResponse(title = "v1", type = "v1", visualization = "v1", config = buildJsonObject { put("k", "v") }, id = "v1", dashboardId = "v1")
        val fullWidgetResponse = WidgetResponse(title = "v1", type = "v1", visualization = "v1", config = buildJsonObject { put("k", "v") }, id = "v1", dashboardId = "v1", subtitle = "v1")
        val encMinWidgetResponse = ApiClient.JSON_DEFAULT.encodeToString(WidgetResponse.serializer(), minWidgetResponse)
        val encDefWidgetResponse = jsonEncodeDefaults.encodeToString(WidgetResponse.serializer(), minWidgetResponse)
        val encFullWidgetResponse = ApiClient.JSON_DEFAULT.encodeToString(WidgetResponse.serializer(), fullWidgetResponse)
        assertEquals(minWidgetResponse, ApiClient.JSON_DEFAULT.decodeFromString(WidgetResponse.serializer(), encMinWidgetResponse))
        assertTrue(encDefWidgetResponse.startsWith("{"))
        val decWidgetResponse = ApiClient.JSON_DEFAULT.decodeFromString(WidgetResponse.serializer(), encFullWidgetResponse)
        assertEquals(fullWidgetResponse.title, decWidgetResponse.title)
        assertEquals(fullWidgetResponse.type, decWidgetResponse.type)
        assertEquals(fullWidgetResponse.visualization, decWidgetResponse.visualization)
        assertEquals(fullWidgetResponse.config, decWidgetResponse.config)
        assertEquals(fullWidgetResponse.id, decWidgetResponse.id)
        assertEquals(fullWidgetResponse.dashboardId, decWidgetResponse.dashboardId)
        assertEquals(fullWidgetResponse.subtitle, decWidgetResponse.subtitle)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for WidgetUpdate. */
    @Test
    fun testWidgetUpdate() {
        val minWidgetUpdate = WidgetUpdate()
        val fullWidgetUpdate = WidgetUpdate(title = "v1", subtitle = "v1", visualization = "v1", config = buildJsonObject { put("k", "v") })
        val encMinWidgetUpdate = ApiClient.JSON_DEFAULT.encodeToString(WidgetUpdate.serializer(), minWidgetUpdate)
        val encDefWidgetUpdate = jsonEncodeDefaults.encodeToString(WidgetUpdate.serializer(), minWidgetUpdate)
        val encFullWidgetUpdate = ApiClient.JSON_DEFAULT.encodeToString(WidgetUpdate.serializer(), fullWidgetUpdate)
        assertEquals(minWidgetUpdate, ApiClient.JSON_DEFAULT.decodeFromString(WidgetUpdate.serializer(), encMinWidgetUpdate))
        assertTrue(encDefWidgetUpdate.startsWith("{"))
        val decWidgetUpdate = ApiClient.JSON_DEFAULT.decodeFromString(WidgetUpdate.serializer(), encFullWidgetUpdate)
        assertEquals(fullWidgetUpdate.title, decWidgetUpdate.title)
        assertEquals(fullWidgetUpdate.subtitle, decWidgetUpdate.subtitle)
        assertEquals(fullWidgetUpdate.visualization, decWidgetUpdate.visualization)
        assertEquals(fullWidgetUpdate.config, decWidgetUpdate.config)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for MPAX Federated and Model Comparison models. */
    @Test
    fun testMpaxFederatedAndModelComparisonModels() {
        val node = FederatedNodeContributionSchema("chop", "CHOP", 546, 0.5, 4.2)
        val encNode = ApiClient.JSON_DEFAULT.encodeToString(FederatedNodeContributionSchema.serializer(), node)
        val decNode = ApiClient.JSON_DEFAULT.decodeFromString(FederatedNodeContributionSchema.serializer(), encNode)
        assertEquals(node.institutionId, decNode.institutionId)
        assertEquals(node.shortName, decNode.shortName)
        assertEquals(node.licensedBeds, decNode.licensedBeds)
        assertEquals(node.sampleWeight, decNode.sampleWeight)
        assertEquals(node.clippedL2Norm, decNode.clippedL2Norm)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(FederatedNodeContributionSchema.serializer(), "{}") }.isFailure)

        val minFedReq = FederatedAggregationRequest(dpEpsilon = 2.0)
        val fullFedReq = FederatedAggregationRequest(dpEpsilon = 1.5, institutionIds = listOf("chop"), dpDelta = 1e-5, clipNorm = 8.0)
        val encMinFedReq = ApiClient.JSON_DEFAULT.encodeToString(FederatedAggregationRequest.serializer(), minFedReq)
        val encDefFedReq = jsonEncodeDefaults.encodeToString(FederatedAggregationRequest.serializer(), minFedReq)
        val encFullFedReq = ApiClient.JSON_DEFAULT.encodeToString(FederatedAggregationRequest.serializer(), fullFedReq)
        assertEquals(minFedReq, ApiClient.JSON_DEFAULT.decodeFromString(FederatedAggregationRequest.serializer(), encMinFedReq))
        assertTrue(encDefFedReq.startsWith("{"))
        val decFedReq = ApiClient.JSON_DEFAULT.decodeFromString(FederatedAggregationRequest.serializer(), encFullFedReq)
        assertEquals(fullFedReq.dpEpsilon, decFedReq.dpEpsilon)
        assertEquals(fullFedReq.institutionIds, decFedReq.institutionIds)
        assertEquals(fullFedReq.dpDelta, decFedReq.dpDelta)
        assertEquals(fullFedReq.clipNorm, decFedReq.clipNorm)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(FederatedAggregationRequest.serializer(), "{}") }.isFailure)

        val minFedRes = FederatedAggregationResponse(listOf("chop"), 546, 2.0, 1e-5, 0.1, listOf(3.4), listOf(1.1), listOf(node))
        val fullFedRes = FederatedAggregationResponse(listOf("chop"), 546, 2.0, 1e-5, 0.1, listOf(3.4), listOf(1.1), listOf(node), zeroPhiVerified = false)
        val encMinFedRes = ApiClient.JSON_DEFAULT.encodeToString(FederatedAggregationResponse.serializer(), minFedRes)
        val encDefFedRes = jsonEncodeDefaults.encodeToString(FederatedAggregationResponse.serializer(), minFedRes)
        val encFullFedRes = ApiClient.JSON_DEFAULT.encodeToString(FederatedAggregationResponse.serializer(), fullFedRes)
        assertEquals(minFedRes, ApiClient.JSON_DEFAULT.decodeFromString(FederatedAggregationResponse.serializer(), encMinFedRes))
        assertTrue(encDefFedRes.startsWith("{"))
        val decFedRes = ApiClient.JSON_DEFAULT.decodeFromString(FederatedAggregationResponse.serializer(), encFullFedRes)
        assertEquals(fullFedRes.participatingInstitutions, decFedRes.participatingInstitutions)
        assertEquals(fullFedRes.totalHospitalBedsCovered, decFedRes.totalHospitalBedsCovered)
        assertEquals(fullFedRes.dpEpsilon, decFedRes.dpEpsilon)
        assertEquals(fullFedRes.dpDelta, decFedRes.dpDelta)
        assertEquals(fullFedRes.noiseSigma, decFedRes.noiseSigma)
        assertEquals(fullFedRes.aggregatedLosPriorsDays, decFedRes.aggregatedLosPriorsDays)
        assertEquals(fullFedRes.aggregatedSeasonalMultipliers, decFedRes.aggregatedSeasonalMultipliers)
        assertEquals(fullFedRes.nodeContributions, decFedRes.nodeContributions)
        assertEquals(fullFedRes.zeroPhiVerified, decFedRes.zeroPhiVerified)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(FederatedAggregationResponse.serializer(), "{}") }.isFailure)

        val fp = TpuOperationalCostEstimate(700, 2555000, true, 18.5, 57.5)
        val encFp = ApiClient.JSON_DEFAULT.encodeToString(TpuOperationalCostEstimate.serializer(), fp)
        val decFp = ApiClient.JSON_DEFAULT.decodeFromString(TpuOperationalCostEstimate.serializer(), encFp)
        assertEquals(fp.licensedBeds, decFp.licensedBeds)
        assertEquals(fp.annualDiscreteDataPoints, decFp.annualDiscreteDataPoints)
        assertEquals(fp.underThreeMillionPointsTarget, decFp.underThreeMillionPointsTarget)
        assertEquals(fp.estimatedTfrcSpotHoursPerYear, decFp.estimatedTfrcSpotHoursPerYear)
        assertEquals(fp.estimatedAnnualGcpStorageComputeUsd, decFp.estimatedAnnualGcpStorageComputeUsd)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TpuOperationalCostEstimate.serializer(), "{}") }.isFailure)

        val item = ModelBenchmarkSummaryItem("m1", "M1", "medgemma", true, true, true, 98.0, 97.0, 100.0, 97.9, 45.0)
        val encItem = ApiClient.JSON_DEFAULT.encodeToString(ModelBenchmarkSummaryItem.serializer(), item)
        val decItem = ApiClient.JSON_DEFAULT.decodeFromString(ModelBenchmarkSummaryItem.serializer(), encItem)
        assertEquals(item.modelId, decItem.modelId)
        assertEquals(item.displayName, decItem.displayName)
        assertEquals(item.family, decItem.family)
        assertEquals(item.isFineTuned, decItem.isFineTuned)
        assertEquals(item.supportsDifferentialPrivacy, decItem.supportsDifferentialPrivacy)
        assertEquals(item.supportsHotLoading, decItem.supportsHotLoading)
        assertEquals(item.meanConstraintF1Score, decItem.meanConstraintF1Score)
        assertEquals(item.meanExpertAttainmentPct, decItem.meanExpertAttainmentPct)
        assertEquals(item.meanExplanationFaithfulnessScore, decItem.meanExplanationFaithfulnessScore)
        assertEquals(item.meanCompositeScore, decItem.meanCompositeScore)
        assertEquals(item.meanLatencyMs, decItem.meanLatencyMs)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ModelBenchmarkSummaryItem.serializer(), "{}") }.isFailure)

        val minRep = ModelComparisonReportResponse(15, listOf(item), 97.9, 80.2, 17.7, "MaxText", fp)
        val fullRep = ModelComparisonReportResponse(15, listOf(item), 97.9, 80.2, 17.7, "MaxText", fp, kaggleExportReady = false)
        val encMinRep = ApiClient.JSON_DEFAULT.encodeToString(ModelComparisonReportResponse.serializer(), minRep)
        val encDefRep = jsonEncodeDefaults.encodeToString(ModelComparisonReportResponse.serializer(), minRep)
        val encFullRep = ApiClient.JSON_DEFAULT.encodeToString(ModelComparisonReportResponse.serializer(), fullRep)
        assertEquals(minRep, ApiClient.JSON_DEFAULT.decodeFromString(ModelComparisonReportResponse.serializer(), encMinRep))
        assertTrue(encDefRep.startsWith("{"))
        val decRep = ApiClient.JSON_DEFAULT.decodeFromString(ModelComparisonReportResponse.serializer(), encFullRep)
        assertEquals(fullRep.scenarioCount, decRep.scenarioCount)
        assertEquals(fullRep.models, decRep.models)
        assertEquals(fullRep.fineTunedMeanCompositePct, decRep.fineTunedMeanCompositePct)
        assertEquals(fullRep.outOfBoxMeanCompositePct, decRep.outOfBoxMeanCompositePct)
        assertEquals(fullRep.fineTunedGainPct, decRep.fineTunedGainPct)
        assertEquals(fullRep.maxtextTpuSummary, decRep.maxtextTpuSummary)
        assertEquals(fullRep.referenceHospitalFootprint, decRep.referenceHospitalFootprint)
        assertEquals(fullRep.kaggleExportReady, decRep.kaggleExportReady)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ModelComparisonReportResponse.serializer(), "{}") }.isFailure)
    }
}

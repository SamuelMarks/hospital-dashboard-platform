/**
 * Ktor `MockEngine` request-builder contract tests across all generated OpenAPI `*Api` services.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.apis.AdminApi
import io.healthplatform.pulsequery.api.apis.AdminUsersApi
import io.healthplatform.pulsequery.api.apis.AiApi
import io.healthplatform.pulsequery.api.apis.AlertRulesApi
import io.healthplatform.pulsequery.api.apis.AnalyticsApi
import io.healthplatform.pulsequery.api.apis.AuthApi
import io.healthplatform.pulsequery.api.apis.BenchmarksApi
import io.healthplatform.pulsequery.api.apis.ChatApi
import io.healthplatform.pulsequery.api.apis.DashboardsApi
import io.healthplatform.pulsequery.api.apis.DefaultApi
import io.healthplatform.pulsequery.api.apis.ExecutionApi
import io.healthplatform.pulsequery.api.apis.OptimizationApi
import io.healthplatform.pulsequery.api.apis.SchemaApi
import io.healthplatform.pulsequery.api.apis.SystemApi
import io.healthplatform.pulsequery.api.apis.TemplatesApi
import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.AdminSettingsUpdateRequest
import io.healthplatform.pulsequery.api.models.AlertRuleCreate
import io.healthplatform.pulsequery.api.models.AlertRuleUpdate
import io.healthplatform.pulsequery.api.models.BenchmarkProgressUpdateRequest
import io.healthplatform.pulsequery.api.models.ConversationCreate
import io.healthplatform.pulsequery.api.models.ConversationUpdate
import io.healthplatform.pulsequery.api.models.CustomCensusUploadRequest
import io.healthplatform.pulsequery.api.models.DashboardCreate
import io.healthplatform.pulsequery.api.models.DashboardShareCreate
import io.healthplatform.pulsequery.api.models.FederatedAggregationRequest
import io.healthplatform.pulsequery.api.models.FeedbackUpdate
import io.healthplatform.pulsequery.api.models.ForgotPasswordRequest
import io.healthplatform.pulsequery.api.models.GlobalFilterParams
import io.healthplatform.pulsequery.api.models.LlmConnectionTestRequest
import io.healthplatform.pulsequery.api.models.MessageCreate
import io.healthplatform.pulsequery.api.models.MessageVoteRequest
import io.healthplatform.pulsequery.api.models.OptimizationIterationRequest
import io.healthplatform.pulsequery.api.models.OptimizationSessionCreate
import io.healthplatform.pulsequery.api.models.OptimizationSolveRequest
import io.healthplatform.pulsequery.api.models.OptimizationSurveyCreate
import io.healthplatform.pulsequery.api.models.QuickActionExecutionRequest
import io.healthplatform.pulsequery.api.models.RefreshTokenRequest
import io.healthplatform.pulsequery.api.models.ResetPasswordRequest
import io.healthplatform.pulsequery.api.models.SQLExecutionRequest
import io.healthplatform.pulsequery.api.models.SQLGenerationRequest
import io.healthplatform.pulsequery.api.models.SqlConfig
import io.healthplatform.pulsequery.api.models.TemplateCreate
import io.healthplatform.pulsequery.api.models.TemplateInstantiateRequest
import io.healthplatform.pulsequery.api.models.TemplateUpdate
import io.healthplatform.pulsequery.api.models.UserCreate
import io.healthplatform.pulsequery.api.models.UserRoleUpdate
import io.healthplatform.pulsequery.api.models.UserStatusUpdate
import io.healthplatform.pulsequery.api.models.WidgetIn
import io.healthplatform.pulsequery.api.models.WidgetRefreshRequest
import io.healthplatform.pulsequery.api.models.WidgetReorderItem
import io.healthplatform.pulsequery.api.models.WidgetReorderRequest
import io.healthplatform.pulsequery.api.models.WidgetUpdate
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Exercises both minimal (`null` optionals) and fully populated parameter branches on every OpenAPI Ktor service.
 */
class ApiAllEndpointsContractTest {
    /** Shared Ktor [HttpClient] returning HTTP 500 JSON responses after full request serialization. */
    private val client = HttpClient(
        MockEngine {
            respond(
                content = buildJsonObject { put("detail", JsonPrimitive("contract-probe")) }.toString(),
                status = HttpStatusCode.InternalServerError,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
    ) {
        install(ContentNegotiation) { json(ApiClient.JSON_DEFAULT) }
    }

    /** Verifies minimal and full parameter dispatch across all [AdminApi] endpoints. */
    @Test
    fun testAdminApiEndpointsContract() = runTest {
        val defaultInst = AdminApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = AdminApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.readAdminSettingsApiV1AdminSettingsGet().isFailure)
        assertTrue(api.readAdminSettingsApiV1AdminSettingsGet(token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.testLlmConnectionApiV1AdminLlmTestConnectionPost(llmConnectionTestRequest = LlmConnectionTestRequest(provider = "req-str")).isFailure)
        assertTrue(api.testLlmConnectionApiV1AdminLlmTestConnectionPost(llmConnectionTestRequest = LlmConnectionTestRequest(provider = "req-str"), token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.writeAdminSettingsApiV1AdminSettingsPut(adminSettingsUpdateRequest = AdminSettingsUpdateRequest()).isFailure)
        assertTrue(api.writeAdminSettingsApiV1AdminSettingsPut(adminSettingsUpdateRequest = AdminSettingsUpdateRequest(), token = "req-str", acceptLanguage = "req-str").isFailure)
    }

    /** Verifies minimal and full parameter dispatch across all [AdminUsersApi] endpoints. */
    @Test
    fun testAdminUsersApiEndpointsContract() = runTest {
        val defaultInst = AdminUsersApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = AdminUsersApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.listUsersApiV1AdminUsersGet().isFailure)
        assertTrue(api.listUsersApiV1AdminUsersGet(limit = null, offset = null, role = null, search = null, token = null, acceptLanguage = null).isFailure)
        assertTrue(api.listUsersApiV1AdminUsersGet(limit = 7, offset = 7, role = "req-str", search = "req-str", token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.listUsersApiV1AdminUsersGet_0().isFailure)
        assertTrue(api.listUsersApiV1AdminUsersGet_0(limit = null, offset = null, role = null, search = null, token = null, acceptLanguage = null).isFailure)
        assertTrue(api.listUsersApiV1AdminUsersGet_0(limit = 7, offset = 7, role = "req-str", search = "req-str", token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.updateUserRoleApiV1AdminUsersUserIdRolePut(userId = "req-str", userRoleUpdate = UserRoleUpdate(role = "req-str")).isFailure)
        assertTrue(api.updateUserRoleApiV1AdminUsersUserIdRolePut(userId = "req-str", userRoleUpdate = UserRoleUpdate(role = "req-str"), token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.updateUserStatusApiV1AdminUsersUserIdStatusPut(userId = "req-str", userStatusUpdate = UserStatusUpdate(isActive = true)).isFailure)
        assertTrue(api.updateUserStatusApiV1AdminUsersUserIdStatusPut(userId = "req-str", userStatusUpdate = UserStatusUpdate(isActive = true), token = "req-str", acceptLanguage = "req-str").isFailure)
    }

    /** Verifies minimal and full parameter dispatch across all [AiApi] endpoints. */
    @Test
    fun testAiApiEndpointsContract() = runTest {
        val defaultInst = AiApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = AiApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.createSqlGenerationJobApiV1AiGenerateJobsPost(sqLGenerationRequest = SQLGenerationRequest(prompt = "req-str")).isFailure)
        assertTrue(api.createSqlGenerationJobApiV1AiGenerateJobsPost(sqLGenerationRequest = SQLGenerationRequest(prompt = "req-str"), token = "req-str").isFailure)
        assertTrue(api.executeSqlPreviewApiV1AiExecutePost(sqLExecutionRequest = SQLExecutionRequest(sql = "req-str")).isFailure)
        assertTrue(api.executeSqlPreviewApiV1AiExecutePost(sqLExecutionRequest = SQLExecutionRequest(sql = "req-str"), token = "req-str").isFailure)
        assertTrue(api.generateSqlComparisonApiV1AiGeneratePost(sqLGenerationRequest = SQLGenerationRequest(prompt = "req-str")).isFailure)
        assertTrue(api.generateSqlComparisonApiV1AiGeneratePost(sqLGenerationRequest = SQLGenerationRequest(prompt = "req-str"), token = "req-str").isFailure)
        assertTrue(api.getExperimentJobApiV1AiExperimentsJobIdGet(jobId = "req-str").isFailure)
        assertTrue(api.getExperimentJobApiV1AiExperimentsJobIdGet(jobId = "req-str", token = "req-str").isFailure)
        assertTrue(api.getLlmHealthApiV1AiHealthGet().isFailure)
        assertTrue(api.getLlmHealthApiV1AiHealthGet(runSmokeTest = null, token = null).isFailure)
        assertTrue(api.getLlmHealthApiV1AiHealthGet(runSmokeTest = true, token = "req-str").isFailure)
        assertTrue(api.getSqlGenerationJobApiV1AiGenerateJobsJobIdGet(jobId = "req-str").isFailure)
        assertTrue(api.getSqlGenerationJobApiV1AiGenerateJobsJobIdGet(jobId = "req-str", token = "req-str").isFailure)
        assertTrue(api.listAvailableModelsApiV1AiModelsGet().isFailure)
        assertTrue(api.listAvailableModelsApiV1AiModelsGet(showAll = null, includeSql = null, discoverOllama = null, token = null).isFailure)
        assertTrue(api.listAvailableModelsApiV1AiModelsGet(showAll = true, includeSql = true, discoverOllama = true, token = "req-str").isFailure)
        assertTrue(api.verifyModelConnectionApiV1AiModelsVerifyPost(llmConnectionTestRequest = LlmConnectionTestRequest(provider = "req-str")).isFailure)
        assertTrue(api.verifyModelConnectionApiV1AiModelsVerifyPost(llmConnectionTestRequest = LlmConnectionTestRequest(provider = "req-str"), token = "req-str").isFailure)
        assertTrue(api.voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost(experimentId = "req-str", candidateId = "req-str", feedbackUpdate = FeedbackUpdate()).isFailure)
        assertTrue(api.voteExperimentCandidateApiV1AiExperimentsExperimentIdCandidatesCandidateIdVotePost(experimentId = "req-str", candidateId = "req-str", feedbackUpdate = FeedbackUpdate(), token = "req-str").isFailure)
    }

    /** Verifies minimal and full parameter dispatch across all [AlertRulesApi] endpoints. */
    @Test
    fun testAlertRulesApiEndpointsContract() = runTest {
        val defaultInst = AlertRulesApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = AlertRulesApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.createAlertRuleApiV1AnalyticsAlertRulesPost(alertRuleCreate = AlertRuleCreate(unitCategory = "req-str", thresholdPercentage = 12.5)).isFailure)
        assertTrue(api.createAlertRuleApiV1AnalyticsAlertRulesPost(alertRuleCreate = AlertRuleCreate(unitCategory = "req-str", thresholdPercentage = 12.5), token = "req-str").isFailure)
        assertTrue(api.createAlertRuleApiV1AnalyticsAlertRulesPost_0(alertRuleCreate = AlertRuleCreate(unitCategory = "req-str", thresholdPercentage = 12.5)).isFailure)
        assertTrue(api.createAlertRuleApiV1AnalyticsAlertRulesPost_0(alertRuleCreate = AlertRuleCreate(unitCategory = "req-str", thresholdPercentage = 12.5), token = "req-str").isFailure)
        assertTrue(api.deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete(ruleId = "req-str").isFailure)
        assertTrue(api.deleteAlertRuleApiV1AnalyticsAlertRulesRuleIdDelete(ruleId = "req-str", token = "req-str").isFailure)
        assertTrue(api.getAlertRuleApiV1AnalyticsAlertRulesRuleIdGet(ruleId = "req-str").isFailure)
        assertTrue(api.getAlertRuleApiV1AnalyticsAlertRulesRuleIdGet(ruleId = "req-str", token = "req-str").isFailure)
        assertTrue(api.listAlertRulesApiV1AnalyticsAlertRulesGet().isFailure)
        assertTrue(api.listAlertRulesApiV1AnalyticsAlertRulesGet(token = "req-str").isFailure)
        assertTrue(api.listAlertRulesApiV1AnalyticsAlertRulesGet_0().isFailure)
        assertTrue(api.listAlertRulesApiV1AnalyticsAlertRulesGet_0(token = "req-str").isFailure)
        assertTrue(api.updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut(ruleId = "req-str", alertRuleUpdate = AlertRuleUpdate()).isFailure)
        assertTrue(api.updateAlertRuleApiV1AnalyticsAlertRulesRuleIdPut(ruleId = "req-str", alertRuleUpdate = AlertRuleUpdate(), token = "req-str").isFailure)
    }

    /** Verifies minimal and full parameter dispatch across all [AnalyticsApi] endpoints. */
    @Test
    fun testAnalyticsApiEndpointsContract() = runTest {
        val defaultInst = AnalyticsApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = AnalyticsApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.getCapacityAlertsApiV1AnalyticsAlertsGet().isFailure)
        assertTrue(api.getCapacityAlertsApiV1AnalyticsAlertsGet(token = "req-str").isFailure)
        assertTrue(api.listLlmOutputsApiV1AnalyticsLlmGet().isFailure)
        assertTrue(api.listLlmOutputsApiV1AnalyticsLlmGet(limit = null, offset = null, token = null).isFailure)
        assertTrue(api.listLlmOutputsApiV1AnalyticsLlmGet(limit = 7, offset = 7, token = "req-str").isFailure)
    }

    /** Verifies minimal and full parameter dispatch across all [AuthApi] endpoints. */
    @Test
    fun testAuthApiEndpointsContract() = runTest {
        val defaultInst = AuthApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = AuthApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.forgotPasswordApiV1AuthForgotPasswordPost(forgotPasswordRequest = ForgotPasswordRequest(email = "req-str")).isFailure)
        assertTrue(api.loginAccessTokenApiV1AuthLoginPost(username = "req-str", password = "req-str").isFailure)
        assertTrue(api.loginAccessTokenApiV1AuthLoginPost(username = "req-str", password = "req-str", acceptLanguage = null, grantType = null, scope = null, clientId = null, clientSecret = null).isFailure)
        assertTrue(api.loginAccessTokenApiV1AuthLoginPost(username = "req-str", password = "req-str", acceptLanguage = "req-str", grantType = "req-str", scope = "req-str", clientId = "req-str", clientSecret = "req-str").isFailure)
        assertTrue(api.readUsersMeApiV1AuthMeGet().isFailure)
        assertTrue(api.readUsersMeApiV1AuthMeGet(token = "req-str").isFailure)
        assertTrue(api.refreshAccessTokenApiV1AuthRefreshPost().isFailure)
        assertTrue(api.refreshAccessTokenApiV1AuthRefreshPost(pulseRefreshToken = "req-str", refreshTokenRequest = RefreshTokenRequest()).isFailure)
        assertTrue(api.registerUserApiV1AuthRegisterPost(userCreate = UserCreate(email = "req-str", password = "req-str")).isFailure)
        assertTrue(api.registerUserApiV1AuthRegisterPost(userCreate = UserCreate(email = "req-str", password = "req-str"), acceptLanguage = "req-str").isFailure)
        assertTrue(api.resetPasswordApiV1AuthResetPasswordPost(resetPasswordRequest = ResetPasswordRequest(token = "req-str", newPassword = "req-str")).isFailure)
        assertTrue(api.revokeSessionApiV1AuthRevokePost().isFailure)
        assertTrue(api.revokeSessionApiV1AuthRevokePost(pulseRefreshToken = "req-str", refreshTokenRequest = RefreshTokenRequest()).isFailure)
    }

    /** Verifies minimal and full parameter dispatch across all [BenchmarksApi] endpoints. */
    @Test
    fun testBenchmarksApiEndpointsContract() = runTest {
        val defaultInst = BenchmarksApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = BenchmarksApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.getOptimizationBenchmarksApiV1BenchmarksOptimizationGet().isFailure)
        assertTrue(api.getSqlBenchmarksApiV1BenchmarksSqlGet().isFailure)
        assertTrue(api.postBenchmarkProgressApiV1BenchmarksProgressPost(benchmarkProgressUpdateRequest = BenchmarkProgressUpdateRequest(active = true, completed = 7, total = 7, currentModel = "req-str", currentStatus = "req-str")).isFailure)
        assertTrue(api.postBenchmarkProgressApiV1BenchmarksProgressPost(benchmarkProgressUpdateRequest = BenchmarkProgressUpdateRequest(active = true, completed = 7, total = 7, currentModel = "req-str", currentStatus = "req-str"), token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.streamBenchmarkProgressApiV1BenchmarksProgressGet().isFailure)
        assertTrue(api.streamBenchmarkProgressApiV1BenchmarksProgressGet(pollIntervalSeconds = null).isFailure)
        assertTrue(api.streamBenchmarkProgressApiV1BenchmarksProgressGet(pollIntervalSeconds = 12.5).isFailure)
    }

    /** Verifies minimal and full parameter dispatch across all [ChatApi] endpoints. */
    @Test
    fun testChatApiEndpointsContract() = runTest {
        val defaultInst = ChatApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = ChatApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.createConversationApiV1ChatPost(conversationCreate = ConversationCreate()).isFailure)
        assertTrue(api.createConversationApiV1ChatPost(conversationCreate = ConversationCreate(), token = "req-str").isFailure)
        assertTrue(api.createConversationApiV1ConversationsPost(conversationCreate = ConversationCreate()).isFailure)
        assertTrue(api.createConversationApiV1ConversationsPost(conversationCreate = ConversationCreate(), token = "req-str").isFailure)
        assertTrue(api.deleteConversationApiV1ChatConversationIdDelete(conversationId = "req-str").isFailure)
        assertTrue(api.deleteConversationApiV1ChatConversationIdDelete(conversationId = "req-str", token = "req-str").isFailure)
        assertTrue(api.deleteConversationApiV1ConversationsConversationIdDelete(conversationId = "req-str").isFailure)
        assertTrue(api.deleteConversationApiV1ConversationsConversationIdDelete(conversationId = "req-str", token = "req-str").isFailure)
        assertTrue(api.getMessageApiV1ChatConversationIdMessagesMessageIdGet(conversationId = "req-str", messageId = "req-str").isFailure)
        assertTrue(api.getMessageApiV1ChatConversationIdMessagesMessageIdGet(conversationId = "req-str", messageId = "req-str", token = "req-str").isFailure)
        assertTrue(api.getMessageApiV1ConversationsConversationIdMessagesMessageIdGet(conversationId = "req-str", messageId = "req-str").isFailure)
        assertTrue(api.getMessageApiV1ConversationsConversationIdMessagesMessageIdGet(conversationId = "req-str", messageId = "req-str", token = "req-str").isFailure)
        assertTrue(api.getMessagesApiV1ChatConversationIdMessagesGet(conversationId = "req-str").isFailure)
        assertTrue(api.getMessagesApiV1ChatConversationIdMessagesGet(conversationId = "req-str", token = "req-str").isFailure)
        assertTrue(api.getMessagesApiV1ConversationsConversationIdMessagesGet(conversationId = "req-str").isFailure)
        assertTrue(api.getMessagesApiV1ConversationsConversationIdMessagesGet(conversationId = "req-str", token = "req-str").isFailure)
        assertTrue(api.listConversationsApiV1ChatGet().isFailure)
        assertTrue(api.listConversationsApiV1ChatGet(limit = null, offset = null, token = null).isFailure)
        assertTrue(api.listConversationsApiV1ChatGet(limit = 7, offset = 7, token = "req-str").isFailure)
        assertTrue(api.listConversationsApiV1ConversationsGet().isFailure)
        assertTrue(api.listConversationsApiV1ConversationsGet(limit = null, offset = null, token = null).isFailure)
        assertTrue(api.listConversationsApiV1ConversationsGet(limit = 7, offset = 7, token = "req-str").isFailure)
        assertTrue(api.sendMessageApiV1ChatConversationIdMessagesPost(conversationId = "req-str", messageCreate = MessageCreate(content = "req-str")).isFailure)
        assertTrue(api.sendMessageApiV1ChatConversationIdMessagesPost(conversationId = "req-str", messageCreate = MessageCreate(content = "req-str"), token = "req-str").isFailure)
        assertTrue(api.sendMessageApiV1ConversationsConversationIdMessagesPost(conversationId = "req-str", messageCreate = MessageCreate(content = "req-str")).isFailure)
        assertTrue(api.sendMessageApiV1ConversationsConversationIdMessagesPost(conversationId = "req-str", messageCreate = MessageCreate(content = "req-str"), token = "req-str").isFailure)
        assertTrue(api.streamConversationTokensApiV1ChatStreamConversationIdGet(conversationId = "req-str").isFailure)
        assertTrue(api.streamConversationTokensApiV1ChatStreamConversationIdGet(conversationId = "req-str", modelId = "req-str", token = "req-str").isFailure)
        assertTrue(api.streamConversationTokensApiV1ConversationsStreamConversationIdGet(conversationId = "req-str").isFailure)
        assertTrue(api.streamConversationTokensApiV1ConversationsStreamConversationIdGet(conversationId = "req-str", modelId = "req-str", token = "req-str").isFailure)
        assertTrue(api.updateConversationApiV1ChatConversationIdPut(conversationId = "req-str", conversationUpdate = ConversationUpdate(title = "req-str")).isFailure)
        assertTrue(api.updateConversationApiV1ChatConversationIdPut(conversationId = "req-str", conversationUpdate = ConversationUpdate(title = "req-str"), token = "req-str").isFailure)
        assertTrue(api.updateConversationApiV1ConversationsConversationIdPut(conversationId = "req-str", conversationUpdate = ConversationUpdate(title = "req-str")).isFailure)
        assertTrue(api.updateConversationApiV1ConversationsConversationIdPut(conversationId = "req-str", conversationUpdate = ConversationUpdate(title = "req-str"), token = "req-str").isFailure)
        assertTrue(api.voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost(conversationId = "req-str", messageId = "req-str", messageVoteRequest = MessageVoteRequest(candidateId = "req-str")).isFailure)
        assertTrue(api.voteCandidateApiV1ChatConversationIdMessagesMessageIdVotePost(conversationId = "req-str", messageId = "req-str", messageVoteRequest = MessageVoteRequest(candidateId = "req-str"), token = "req-str").isFailure)
        assertTrue(api.voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost(conversationId = "req-str", messageId = "req-str", messageVoteRequest = MessageVoteRequest(candidateId = "req-str")).isFailure)
        assertTrue(api.voteCandidateApiV1ConversationsConversationIdMessagesMessageIdVotePost(conversationId = "req-str", messageId = "req-str", messageVoteRequest = MessageVoteRequest(candidateId = "req-str"), token = "req-str").isFailure)
    }

    /** Verifies minimal and full parameter dispatch across all [DashboardsApi] endpoints. */
    @Test
    fun testDashboardsApiEndpointsContract() = runTest {
        val defaultInst = DashboardsApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = DashboardsApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.cloneDashboardApiV1DashboardsDashboardIdClonePost(dashboardId = "req-str").isFailure)
        assertTrue(api.cloneDashboardApiV1DashboardsDashboardIdClonePost(dashboardId = "req-str", token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.createDashboardApiV1DashboardsPost(dashboardCreate = DashboardCreate(name = "req-str")).isFailure)
        assertTrue(api.createDashboardApiV1DashboardsPost(dashboardCreate = DashboardCreate(name = "req-str"), token = "req-str").isFailure)
        assertTrue(api.createWidgetApiV1DashboardsDashboardIdWidgetsPost(dashboardId = "req-str", widgetIn = WidgetIn.Sql(title = "T", visualization = "table", config = SqlConfig(query = "SELECT 1"))).isFailure)
        assertTrue(api.createWidgetApiV1DashboardsDashboardIdWidgetsPost(dashboardId = "req-str", widgetIn = WidgetIn.Sql(title = "T", visualization = "table", config = SqlConfig(query = "SELECT 1")), token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.deleteDashboardApiV1DashboardsDashboardIdDelete(dashboardId = "req-str").isFailure)
        assertTrue(api.deleteDashboardApiV1DashboardsDashboardIdDelete(dashboardId = "req-str", token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete(dashboardId = "req-str", shareId = "req-str").isFailure)
        assertTrue(api.deleteDashboardShareApiV1DashboardsDashboardIdSharesShareIdDelete(dashboardId = "req-str", shareId = "req-str", token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete(widgetId = "req-str").isFailure)
        assertTrue(api.deleteWidgetApiV1DashboardsWidgetsWidgetIdDelete(widgetId = "req-str", token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.exportDashboardApiV1DashboardsDashboardIdExportGet(dashboardId = "req-str").isFailure)
        assertTrue(api.exportDashboardApiV1DashboardsDashboardIdExportGet(dashboardId = "req-str", format = null, token = null, acceptLanguage = null).isFailure)
        assertTrue(api.exportDashboardApiV1DashboardsDashboardIdExportGet(dashboardId = "req-str", format = "req-str", token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet(dashboardId = "req-str").isFailure)
        assertTrue(api.exportDashboardPdfApiV1DashboardsDashboardIdExportPdfGet(dashboardId = "req-str", token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet(dashboardId = "req-str", widgetId = "req-str").isFailure)
        assertTrue(api.exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet(dashboardId = "req-str", widgetId = "req-str", format = null, token = null, acceptLanguage = null).isFailure)
        assertTrue(api.exportWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdExportGet(dashboardId = "req-str", widgetId = "req-str", format = "req-str", token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.getDashboardApiV1DashboardsDashboardIdGet(dashboardId = "req-str").isFailure)
        assertTrue(api.getDashboardApiV1DashboardsDashboardIdGet(dashboardId = "req-str", token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.listDashboardSharesApiV1DashboardsDashboardIdSharesGet(dashboardId = "req-str").isFailure)
        assertTrue(api.listDashboardSharesApiV1DashboardsDashboardIdSharesGet(dashboardId = "req-str", token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.listDashboardsApiV1DashboardsGet().isFailure)
        assertTrue(api.listDashboardsApiV1DashboardsGet(token = "req-str").isFailure)
        assertTrue(api.listDashboardsApiV1DashboardsGet_0().isFailure)
        assertTrue(api.listDashboardsApiV1DashboardsGet_0(token = "req-str").isFailure)
        assertTrue(api.reorderWidgetsApiV1DashboardsDashboardIdReorderPost(dashboardId = "req-str", widgetReorderRequest = WidgetReorderRequest(items = listOf(WidgetReorderItem(id = "req-str", order = 7)))).isFailure)
        assertTrue(api.reorderWidgetsApiV1DashboardsDashboardIdReorderPost(dashboardId = "req-str", widgetReorderRequest = WidgetReorderRequest(items = listOf(WidgetReorderItem(id = "req-str", order = 7))), token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost().isFailure)
        assertTrue(api.restoreDefaultDashboardApiV1DashboardsRestoreDefaultsPost(token = "req-str").isFailure)
        assertTrue(api.shareDashboardApiV1DashboardsDashboardIdSharesPost(dashboardId = "req-str", dashboardShareCreate = DashboardShareCreate(userEmail = "req-str")).isFailure)
        assertTrue(api.shareDashboardApiV1DashboardsDashboardIdSharesPost(dashboardId = "req-str", dashboardShareCreate = DashboardShareCreate(userEmail = "req-str"), token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.updateDashboardApiV1DashboardsDashboardIdPut(dashboardId = "req-str", dashboardCreate = DashboardCreate(name = "req-str")).isFailure)
        assertTrue(api.updateDashboardApiV1DashboardsDashboardIdPut(dashboardId = "req-str", dashboardCreate = DashboardCreate(name = "req-str"), token = "req-str", acceptLanguage = "req-str").isFailure)
        assertTrue(api.updateWidgetApiV1DashboardsWidgetsWidgetIdPut(widgetId = "req-str", widgetUpdate = WidgetUpdate()).isFailure)
        assertTrue(api.updateWidgetApiV1DashboardsWidgetsWidgetIdPut(widgetId = "req-str", widgetUpdate = WidgetUpdate(), token = "req-str", acceptLanguage = "req-str").isFailure)
    }

    /** Verifies minimal and full parameter dispatch across all [DefaultApi] endpoints. */
    @Test
    fun testDefaultApiEndpointsContract() = runTest {
        val defaultInst = DefaultApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = DefaultApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.rootGet().isFailure)
    }

    /** Verifies minimal and full parameter dispatch across all [ExecutionApi] endpoints. */
    @Test
    fun testExecutionApiEndpointsContract() = runTest {
        val defaultInst = ExecutionApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = ExecutionApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.refreshDashboardApiV1DashboardsDashboardIdRefreshPost(dashboardId = "req-str").isFailure)
        assertTrue(api.refreshDashboardApiV1DashboardsDashboardIdRefreshPost(dashboardId = "req-str", token = "req-str", authorization = "req-str", acceptLanguage = "req-str", globalFilterParams = GlobalFilterParams()).isFailure)
        assertTrue(api.refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost(dashboardId = "req-str", widgetId = "req-str").isFailure)
        assertTrue(api.refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost(dashboardId = "req-str", widgetId = "req-str", forceRefresh = null, naturalText = null, processor = null, token = null, authorization = null, acceptLanguage = null, widgetRefreshRequest = null).isFailure)
        assertTrue(api.refreshWidgetApiV1DashboardsDashboardIdWidgetsWidgetIdRefreshPost(dashboardId = "req-str", widgetId = "req-str", forceRefresh = true, naturalText = "req-str", processor = "req-str", token = "req-str", authorization = "req-str", acceptLanguage = "req-str", widgetRefreshRequest = WidgetRefreshRequest()).isFailure)
    }

    /** Verifies minimal and full parameter dispatch across all [OptimizationApi] endpoints. */
    @Test
    fun testOptimizationApiEndpointsContract() = runTest {
        val defaultInst = OptimizationApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = OptimizationApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.createOptimizationSessionApiV1OptimizationSessionsPost(optimizationSessionCreate = OptimizationSessionCreate()).isFailure)
        assertTrue(api.createOptimizationSessionApiV1OptimizationSessionsPost(optimizationSessionCreate = OptimizationSessionCreate(), token = "req-str").isFailure)
        assertTrue(api.deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete(sessionId = "req-str").isFailure)
        assertTrue(api.deleteOptimizationSessionApiV1OptimizationSessionsSessionIdDelete(sessionId = "req-str", token = "req-str").isFailure)
        assertTrue(api.executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost(actionId = "req-str", quickActionExecutionRequest = QuickActionExecutionRequest()).isFailure)
        assertTrue(api.executeOptimizationQuickActionApiV1OptimizationQuickActionsActionIdPost(actionId = "req-str", quickActionExecutionRequest = QuickActionExecutionRequest(), token = "req-str").isFailure)
        assertTrue(api.getFederatedLearningStatusApiV1OptimizationFederatedStatusGet().isFailure)
        assertTrue(api.getFederatedLearningStatusApiV1OptimizationFederatedStatusGet(token = "req-str").isFailure)
        assertTrue(api.getOptimizationEvaluationSummaryApiV1OptimizationSurveysSummaryGet().isFailure)
        assertTrue(api.getOptimizationEvaluationSummaryApiV1OptimizationSurveysSummaryGet(token = "req-str").isFailure)
        assertTrue(api.getOptimizationInstitutionsApiV1OptimizationInstitutionsGet().isFailure)
        assertTrue(api.getOptimizationInstitutionsApiV1OptimizationInstitutionsGet(token = "req-str").isFailure)
        assertTrue(api.getOptimizationModelComparisonApiV1OptimizationBenchmarksComparisonGet().isFailure)
        assertTrue(api.getOptimizationModelComparisonApiV1OptimizationBenchmarksComparisonGet(token = "req-str").isFailure)
        assertTrue(api.getOptimizationModelCompendiumApiV1OptimizationModelsGet().isFailure)
        assertTrue(api.getOptimizationModelCompendiumApiV1OptimizationModelsGet(token = "req-str").isFailure)
        assertTrue(api.getOptimizationQuickActionsApiV1OptimizationQuickActionsGet().isFailure)
        assertTrue(api.getOptimizationQuickActionsApiV1OptimizationQuickActionsGet(useCase = "req-str", token = "req-str").isFailure)
        assertTrue(api.getOptimizationSessionApiV1OptimizationSessionsSessionIdGet(sessionId = "req-str").isFailure)
        assertTrue(api.getOptimizationSessionApiV1OptimizationSessionsSessionIdGet(sessionId = "req-str", token = "req-str").isFailure)
        assertTrue(api.iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost(sessionId = "req-str", optimizationIterationRequest = OptimizationIterationRequest(prompt = "req-str")).isFailure)
        assertTrue(api.iterateOptimizationSessionApiV1OptimizationSessionsSessionIdIteratePost(sessionId = "req-str", optimizationIterationRequest = OptimizationIterationRequest(prompt = "req-str"), token = "req-str").isFailure)
        assertTrue(api.listOptimizationSessionsApiV1OptimizationSessionsGet().isFailure)
        assertTrue(api.listOptimizationSessionsApiV1OptimizationSessionsGet(token = "req-str").isFailure)
        assertTrue(api.runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost(federatedAggregationRequest = FederatedAggregationRequest()).isFailure)
        assertTrue(api.runFederatedLearningRoundApiV1OptimizationFederatedAggregatePost(federatedAggregationRequest = FederatedAggregationRequest(), token = "req-str").isFailure)
        assertTrue(api.solveOptimizationStatelessApiV1OptimizationSolvePost(optimizationSolveRequest = OptimizationSolveRequest()).isFailure)
        assertTrue(api.solveOptimizationStatelessApiV1OptimizationSolvePost(optimizationSolveRequest = OptimizationSolveRequest(), token = "req-str").isFailure)
        assertTrue(api.submitOptimizationSurveyApiV1OptimizationSurveysPost(optimizationSurveyCreate = OptimizationSurveyCreate(scoreVsManualProcess = 7, scoreVsOtherWorkflowTech = 7, interpretabilityScore = 7)).isFailure)
        assertTrue(api.submitOptimizationSurveyApiV1OptimizationSurveysPost(optimizationSurveyCreate = OptimizationSurveyCreate(scoreVsManualProcess = 7, scoreVsOtherWorkflowTech = 7, interpretabilityScore = 7), token = "req-str").isFailure)
        assertTrue(api.uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost(customCensusUploadRequest = CustomCensusUploadRequest()).isFailure)
        assertTrue(api.uploadAndSolveCustomCensusApiV1OptimizationCustomCensusPost(customCensusUploadRequest = CustomCensusUploadRequest(), token = "req-str").isFailure)
    }

    /** Verifies minimal and full parameter dispatch across all [SchemaApi] endpoints. */
    @Test
    fun testSchemaApiEndpointsContract() = runTest {
        val defaultInst = SchemaApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = SchemaApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.getDatabaseSchemaApiV1SchemaGet().isFailure)
        assertTrue(api.getDatabaseSchemaApiV1SchemaGet(token = "req-str").isFailure)
    }

    /** Verifies minimal and full parameter dispatch across all [SystemApi] endpoints. */
    @Test
    fun testSystemApiEndpointsContract() = runTest {
        val defaultInst = SystemApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = SystemApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.getSystemDiagnosticsApiV1SystemDiagnosticsGet().isFailure)
        assertTrue(api.getSystemDiagnosticsApiV1SystemDiagnosticsGet(token = "req-str").isFailure)
        assertTrue(api.getSystemHealthApiV1SystemHealthGet().isFailure)
        assertTrue(api.getSystemHealthApiV1SystemHealthGet(strict = null).isFailure)
        assertTrue(api.getSystemHealthApiV1SystemHealthGet(strict = false).isFailure)
        assertTrue(api.triggerReingestApiV1SystemReingestPost().isFailure)
        assertTrue(api.triggerReingestApiV1SystemReingestPost(token = "req-str", acceptLanguage = "req-str").isFailure)
    }

    /** Verifies minimal and full parameter dispatch across all [TemplatesApi] endpoints. */
    @Test
    fun testTemplatesApiEndpointsContract() = runTest {
        val defaultInst = TemplatesApi()
        assertTrue(defaultInst.baseUrl.isNotEmpty())
        val api = TemplatesApi(baseUrl = "http://localhost:8000", httpClient = client)
        assertTrue(api.createTemplateApiV1TemplatesPost(templateCreate = TemplateCreate(title = "req-str", sqlTemplate = "req-str", category = "req-str")).isFailure)
        assertTrue(api.createTemplateApiV1TemplatesPost(templateCreate = TemplateCreate(title = "req-str", sqlTemplate = "req-str", category = "req-str"), token = "req-str").isFailure)
        assertTrue(api.deleteTemplateApiV1TemplatesTemplateIdDelete(templateId = "req-str").isFailure)
        assertTrue(api.deleteTemplateApiV1TemplatesTemplateIdDelete(templateId = "req-str", token = "req-str").isFailure)
        assertTrue(api.getTemplateApiV1TemplatesTemplateIdGet(templateId = "req-str").isFailure)
        assertTrue(api.getTemplateApiV1TemplatesTemplateIdGet(templateId = "req-str", token = "req-str").isFailure)
        assertTrue(api.instantiateTemplateApiV1TemplatesTemplateIdInstantiatePost(templateId = "req-str", templateInstantiateRequest = TemplateInstantiateRequest()).isFailure)
        assertTrue(api.instantiateTemplateApiV1TemplatesTemplateIdInstantiatePost(templateId = "req-str", templateInstantiateRequest = TemplateInstantiateRequest(), token = "req-str").isFailure)
        assertTrue(api.listTemplatesApiV1TemplatesGet().isFailure)
        assertTrue(api.listTemplatesApiV1TemplatesGet(category = null, search = null, limit = null, token = null).isFailure)
        assertTrue(api.listTemplatesApiV1TemplatesGet(category = "req-str", search = "req-str", limit = 7, token = "req-str").isFailure)
        assertTrue(api.updateTemplateApiV1TemplatesTemplateIdPut(templateId = "req-str", templateUpdate = TemplateUpdate()).isFailure)
        assertTrue(api.updateTemplateApiV1TemplatesTemplateIdPut(templateId = "req-str", templateUpdate = TemplateUpdate(), token = "req-str").isFailure)
    }
}

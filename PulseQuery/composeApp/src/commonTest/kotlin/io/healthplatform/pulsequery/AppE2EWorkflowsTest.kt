/**
 * End-to-end multi-feature workflow test verifying authentication, dashboards, analytics,
 * conversational AI, templates, and schema discovery against the mock HTTP client.
 */
package io.healthplatform.pulsequery

import io.healthplatform.pulsequery.api.models.ConversationCreate
import io.healthplatform.pulsequery.api.models.MessageCreate
import io.healthplatform.pulsequery.api.models.UserCreate
import io.healthplatform.pulsequery.di.AppContainer
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Validates the complete clinician user journey across all primary backend API services.
 */
class AppE2EWorkflowsTest {

    /**
     * Exercises registration, login, profile lookup, dashboard listing, LLM analytics,
     * conversation creation, message sending, template browsing, and schema inspection.
     */
    @Test
    fun testAllCommonWorkflows() = runTest {
        AppContainer.currentBaseUrl = "http://localhost:8000"
        AppContainer.setHttpClientForTest(createMockClient())

        val email = "e2e_${io.ktor.util.date.getTimeMillis()}@example.com"
        val password = "StrongPassword123!"

        val registerResponse = AppContainer.authApi.registerUserApiV1AuthRegisterPost(
            UserCreate(email = email, password = password)
        )
        assertTrue(registerResponse.isSuccess, "Registration failed")

        val loginResponse = AppContainer.authApi.loginAccessTokenApiV1AuthLoginPost(
            username = email,
            password = password,
            grantType = "password"
        )
        assertTrue(loginResponse.isSuccess, "Login failed")
        AppContainer.currentToken = assertNotNull(loginResponse.getOrNull()).accessToken

        val meResponse = AppContainer.authApi.readUsersMeApiV1AuthMeGet()
        assertTrue(meResponse.isSuccess, "Fetch Me failed")
        assertNotNull(assertNotNull(meResponse.getOrNull()).id)

        val dashResponse = AppContainer.dashboardsApi.listDashboardsApiV1DashboardsGet()
        assertTrue(dashResponse.isSuccess, "Dashboards failed")
        assertTrue(assertNotNull(dashResponse.getOrNull()).isNotEmpty(), "Expected seeded mock dashboards")

        val analyticsResponse = AppContainer.analyticsApi.listLlmOutputsApiV1AnalyticsLlmGet()
        assertTrue(analyticsResponse.isSuccess, "Analytics failed")
        assertTrue(assertNotNull(analyticsResponse.getOrNull()).isNotEmpty(), "Expected analytics records")

        val convResponse = AppContainer.chatApi.createConversationApiV1ConversationsPost(
            ConversationCreate(title = "Test E2E")
        )
        assertTrue(convResponse.isSuccess, "Conversation create failed")
        val convId = assertNotNull(convResponse.getOrNull()).id

        val msgResponse = AppContainer.chatApi.sendMessageApiV1ConversationsConversationIdMessagesPost(
            conversationId = convId,
            messageCreate = MessageCreate(content = "Hello AI")
        )
        assertTrue(msgResponse.isSuccess, "Send Message failed")
        assertEquals("user", assertNotNull(msgResponse.getOrNull()).role)

        val templatesResponse = AppContainer.templatesApi.listTemplatesApiV1TemplatesGet()
        assertTrue(templatesResponse.isSuccess, "Templates failed")
        assertTrue(assertNotNull(templatesResponse.getOrNull()).isNotEmpty(), "Expected widget templates")

        val schemaResponse = AppContainer.schemaApi.getDatabaseSchemaApiV1SchemaGet()
        assertTrue(schemaResponse.isSuccess, "Schema failed")
        assertTrue(assertNotNull(schemaResponse.getOrNull()).isNotEmpty(), "Expected database schema tables")
        AppContainer.resetForTest()
    }
}

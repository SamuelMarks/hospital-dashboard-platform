/**
 * End-to-end authentication flow integration tests for PulseQuery client.
 */
package io.healthplatform.pulsequery

import io.healthplatform.pulsequery.api.models.UserCreate
import io.healthplatform.pulsequery.di.AppContainer
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Verifies user registration, OAuth2 password login, and authenticated profile retrieval.
 */
class AuthApiE2ETest {

    /**
     * Verifies that user registration, credential login, and `/api/v1/auth/me` verification succeed cleanly.
     */
    @Test
    fun testLoginAndFetchMe() = runTest {
        AppContainer.currentBaseUrl = "http://localhost:8000"
        AppContainer.setHttpClientForTest(createMockClient())

        val email = "test_e2e_${io.ktor.util.date.getTimeMillis()}@example.com"
        val password = "StrongPassword123!"

        val registerResponse = AppContainer.authApi.registerUserApiV1AuthRegisterPost(
            UserCreate(email = email, password = password)
        )
        assertTrue(registerResponse.isSuccess, "Registration failed: ${registerResponse.exceptionOrNull()?.message}")

        val loginResponse = AppContainer.authApi.loginAccessTokenApiV1AuthLoginPost(
            username = email,
            password = password,
            grantType = "password"
        )
        assertTrue(loginResponse.isSuccess, "Login failed: ${loginResponse.exceptionOrNull()?.message}")

        val token = assertNotNull(loginResponse.getOrNull()).accessToken
        assertNotNull(token)
        AppContainer.currentToken = token

        val meResponse = AppContainer.authApi.readUsersMeApiV1AuthMeGet()
        assertTrue(meResponse.isSuccess, "Fetch Me failed: ${meResponse.exceptionOrNull()?.message}")
        assertEquals(email, assertNotNull(meResponse.getOrNull()).email)
        AppContainer.resetForTest()
    }
}

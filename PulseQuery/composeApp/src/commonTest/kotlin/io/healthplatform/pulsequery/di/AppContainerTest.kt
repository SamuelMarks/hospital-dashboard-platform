/**
 * Unit tests verifying [AppContainer] dependency registry, base URL hot-reloading, and token refresh flows.
 */
package io.healthplatform.pulsequery.di

import io.healthplatform.pulsequery.api.models.UserResponse
import io.healthplatform.pulsequery.core.error.PulseQueryError
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.result.launchResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.serialization.kotlinx.json.json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Test suite for [AppContainer] service registry and session management.
 */
class AppContainerTest {

    /** Resets session state before each test. */
    @BeforeTest
    fun setUp() {
        AppContainer.logout()
    }

    /** Restores default base URL and logs out after each test. */
    @AfterTest
    fun tearDown() {
        AppContainer.resetForTest()
        AppContainer.currentBaseUrl = "http://localhost:8080"
    }

    /** Verifies token and user state mutations, [AuthSessionState.isAuthenticated], and logout cleanup. */
    @Test
    fun testAuthAndLogout() {
        assertNull(AppContainer.currentToken)
        assertNull(AppContainer.currentUser)
        kotlin.test.assertFalse(AppContainer.sessionState.value.isAuthenticated)
        assertTrue(AuthSessionState(accessToken = "   ").isAuthenticated.not())

        AppContainer.currentToken = "test-token"
        AppContainer.refreshToken = "in-mem-refresh"
        assertEquals("in-mem-refresh", AppContainer.refreshToken)
        val sessionCfg = AppContainer.currentSessionConfig()
        assertEquals(AppContainer.currentBaseUrl, sessionCfg.baseUrl)
        assertEquals("test-token", sessionCfg.accessToken)
        assertEquals("test-token", sessionCfg.copy(baseUrl = "http://custom").accessToken)
        assertNotNull(PulseSessionConfig(baseUrl = "http://localhost").toString())
        AppContainer.refreshToken = null
        assertNull(AppContainer.refreshToken)
        assertTrue(AppContainer.sessionState.value.isAuthenticated)
        val testUser = UserResponse(
            id = "1",
            email = "test@example.com",
            isActive = true,
            isAdmin = true,
            languagePreference = "en"
        )
        AppContainer.currentUser = testUser

        assertEquals("test-token", AppContainer.currentToken)
        assertEquals(testUser, AppContainer.currentUser)
        assertEquals(testUser, AppContainer.sessionState.value.user)

        val copiedState = AppContainer.sessionState.value.copy(refreshToken = "r-tok")
        assertEquals("r-tok", copiedState.refreshToken)

        val storage = io.healthplatform.pulsequery.database.KeyValueStorage()
        AppContainer.keyValueStorage = storage
        AppContainer.currentToken = "stored-access"
        AppContainer.refreshToken = "stored-refresh"
        AppContainer.currentToken = null
        AppContainer.refreshToken = null
        assertNull(storage.getResult(AppContainer.KEY_AUTH_TOKEN).getOrNull())
        assertNull(storage.getResult(AppContainer.KEY_REFRESH_TOKEN).getOrNull())

        AppContainer.logout()

        assertNull(AppContainer.currentToken)
        assertNull(AppContainer.currentUser)
        kotlin.test.assertFalse(AppContainer.sessionState.value.isAuthenticated)
    }

    /** Verifies updating [AppContainer.currentBaseUrl] recreates distinct API service instances. */
    @Test
    fun testBaseUrlUpdateRecreatesClients() {
        val initialAuthApi = AppContainer.authApi
        val initialDashboardsApi = AppContainer.dashboardsApi
        val initialChatApi = AppContainer.chatApi
        val initialOptApi = AppContainer.optimizationApi
        assertNotNull(initialAuthApi)

        AppContainer.currentBaseUrl = "https://example.com/api"

        assertNotSame(initialAuthApi, AppContainer.authApi)
        assertNotSame(initialDashboardsApi, AppContainer.dashboardsApi)
        assertNotSame(initialChatApi, AppContainer.chatApi)
        assertNotSame(initialOptApi, AppContainer.optimizationApi)
        assertSame(AppContainer.dashboardsApi, AppContainer.dashboardsApi)
    }

    /** Verifies lazy initialization. */
    @Test
    fun testLazyInitialization() {
        val client = AppContainer.httpClient
        assertNotNull(client)
        val client2 = AppContainer.httpClient // Hit branch `if (_httpClient == null)` when false
        assertEquals(client, client2)

        val dashboards = AppContainer.dashboardsApi
        assertNotNull(dashboards)
        assertEquals(dashboards, AppContainer.dashboardsApi)

        val chat = AppContainer.chatApi
        assertNotNull(chat)
        assertEquals(chat, AppContainer.chatApi)

        val analytics = AppContainer.analyticsApi
        assertNotNull(analytics)
        assertEquals(analytics, AppContainer.analyticsApi)

        val optimization = AppContainer.optimizationApi
        assertNotNull(optimization)
        assertEquals(optimization, AppContainer.optimizationApi)

        val admin = AppContainer.adminApi
        assertNotNull(admin)
        assertEquals(admin, AppContainer.adminApi)

        val ai = AppContainer.aiApi
        assertNotNull(ai)
        assertEquals(ai, AppContainer.aiApi)

        val schema = AppContainer.schemaApi
        assertNotNull(schema)
        assertEquals(schema, AppContainer.schemaApi)

        val templates = AppContainer.templatesApi
        assertNotNull(templates)
        assertEquals(templates, AppContainer.templatesApi)

        val execution = AppContainer.executionApi
        assertNotNull(execution)
        assertEquals(execution, AppContainer.executionApi)

        val system = AppContainer.systemApi
        assertNotNull(system)
        assertEquals(system, AppContainer.systemApi)

        val benchmarks = AppContainer.benchmarksApi
        assertNotNull(benchmarks)
        assertEquals(benchmarks, AppContainer.benchmarksApi)

        val liteRt = AppContainer.liteRtModelManager
        assertNotNull(liteRt)
        assertEquals(liteRt, AppContainer.liteRtModelManager)

        val alertRules = AppContainer.alertRulesApi
        assertNotNull(alertRules)
        assertEquals(alertRules, AppContainer.alertRulesApi)

        val healthRepo = AppContainer.networkHealthRepository
        assertNotNull(healthRepo)
        assertEquals(healthRepo, AppContainer.networkHealthRepository)

        val adminUsers = AppContainer.adminUsersApi
        assertNotNull(adminUsers)
        assertEquals(adminUsers, AppContainer.adminUsersApi)

        val wsRepo = AppContainer.dashboardWebSocketRepository
        assertNotNull(wsRepo)
        assertEquals(wsRepo, AppContainer.dashboardWebSocketRepository)

        val chatStreaming = AppContainer.chatStreamingRepository
        assertNotNull(chatStreaming)
        assertEquals(chatStreaming, AppContainer.chatStreamingRepository)
        client.close()
    }

    /** Verifies set http client for test. */
    @Test
    fun testSetHttpClientForTest() {
        val mockClient = HttpClient(MockEngine) {
            engine {
                addHandler { request ->
                    respond("OK")
                }
            }
        }
        AppContainer.currentBaseUrl = "http://localhost:8080" // Clear state
        AppContainer.setHttpClientForTest(mockClient)

        assertEquals(mockClient, AppContainer.httpClient)
    }

    /** Verifies refresh session no token. */
    @Test
    fun testRefreshSessionNoToken() = kotlinx.coroutines.test.runTest {
        AppContainer.refreshToken = null
        val result = AppContainer.refreshSession()
        kotlin.test.assertTrue(result.isFailure)
    }

    /** Verifies refresh session success. */
    @Test
    fun testRefreshSessionSuccess() = kotlinx.coroutines.test.runTest {
        val mockClient = HttpClient(MockEngine) {
            engine {
                addHandler { request ->
                    respond(
                        content = """{"access_token":"new-access-token","token_type":"bearer","refresh_token":"new-refresh-token"}""",
                        status = io.ktor.http.HttpStatusCode.OK,
                        headers = io.ktor.http.headersOf(io.ktor.http.HttpHeaders.ContentType, "application/json")
                    )
                }
            }
            install(io.ktor.client.plugins.contentnegotiation.ContentNegotiation) {
                json(kotlinx.serialization.json.Json { ignoreUnknownKeys = true })
            }
        }
        AppContainer.setHttpClientForTest(mockClient)
        AppContainer.refreshToken = "initial-refresh"

        val result = AppContainer.refreshSession()
        kotlin.test.assertTrue(result.isSuccess)
        assertEquals("new-access-token", AppContainer.currentToken)
        assertEquals("new-refresh-token", AppContainer.refreshToken)
    }

    /** Verifies refresh session without refresh token in response. */
    @Test
    fun testRefreshSessionWithoutRefreshTokenInResponse() = kotlinx.coroutines.test.runTest {
        val mockClient = HttpClient(MockEngine) {
            engine {
                addHandler { request ->
                    respond(
                        content = """{"access_token":"token-only","token_type":"bearer"}""",
                        status = io.ktor.http.HttpStatusCode.OK,
                        headers = io.ktor.http.headersOf(io.ktor.http.HttpHeaders.ContentType, "application/json")
                    )
                }
            }
            install(io.ktor.client.plugins.contentnegotiation.ContentNegotiation) {
                json(kotlinx.serialization.json.Json { ignoreUnknownKeys = true })
            }
        }
        AppContainer.setHttpClientForTest(mockClient)
        AppContainer.refreshToken = "initial-refresh"

        val result = AppContainer.refreshSession()
        kotlin.test.assertTrue(result.isSuccess)
        assertEquals("token-only", AppContainer.currentToken)
        assertEquals("initial-refresh", AppContainer.refreshToken)

        val failingDriverFactory = object : io.healthplatform.pulsequery.database.DatabaseDriverFactory {
            /** Test stub override implementation. */
            override fun createDriverResult(): Result<app.cash.sqldelight.db.SqlDriver> {
                return Result.failure(PulseQueryError.Storage.WriteFailure("pulsequery.db", "pulsequery.db"))
            }
        }
        val dbFailResult = AppContainer.initDatabase(failingDriverFactory)
        kotlin.test.assertTrue(dbFailResult.isFailure)

        // Verify launchResult extension on both success and failure
        var loadingCount = 0
        var successVal = 0
        var errorMsg: String? = null
        val jobOk = launchResult(
            onLoading = { loadingCount++ },
            operation = { Result.success(42) },
            onSuccess = { v: Int -> successVal = v },
            onError = { _: PulseQueryError, msg: String -> errorMsg = msg }
        )
        jobOk.join()
        assertEquals(1, loadingCount)
        assertEquals(42, successVal)
        assertNull(errorMsg)

        val jobFail = launchResult<Int>(
            defaultErrorKey = UiErrorKey.OPTIMIZATION_FAILED,
            operation = {
                Result.failure(
                    PulseQueryError.General("Unknown failure", RuntimeException(null as String?))
                )
            },
            onSuccess = { v: Int -> successVal = v },
            onError = { _: PulseQueryError, msg: String -> errorMsg = msg }
        )
        jobFail.join()
        assertEquals("Optimization failed", errorMsg)

        // Verify AuthSessionManager Result propagation & lastStorageError recording on failing vault storage
        val failingVault = object : io.healthplatform.pulsequery.database.PlatformVaultProvider {
            /** Simulates master key lookup failure. */
            override fun getOrCreateMasterKeyResult(): Result<ByteArray> =
                Result.failure(PulseQueryError.Storage.SerializationFailure("vault"))

            /** Simulates vault encryption failure. */
            override fun encryptValueResult(contextKey: String, plaintext: String): Result<String> =
                Result.failure(PulseQueryError.Storage.WriteFailure(contextKey, "vault write error"))

            /** Simulates vault decryption failure. */
            override fun decryptValueResult(contextKey: String, ciphertext: String): Result<String> =
                Result.failure(PulseQueryError.Storage.SerializationFailure(contextKey))
        }
        val failingKv = io.healthplatform.pulsequery.database.KeyValueStorage(null, failingVault)
        val mgr = AuthSessionManager()
        kotlin.test.assertTrue(mgr.updateAccessToken("tok", failingKv).isFailure)
        assertNotNull(mgr.sessionState.value.lastStorageError)
        kotlin.test.assertTrue(mgr.updateRefreshToken("ref", failingKv).isFailure)

        // Pre-seed raw corrupted value in memory-backed KV with decrypt-failing vault to trigger restoreFromStorage failure
        val corruptVault = object : io.healthplatform.pulsequery.database.PlatformVaultProvider {
            /** Returns dummy 32-byte key. */
            override fun getOrCreateMasterKeyResult(): Result<ByteArray> = Result.success(ByteArray(32))

            /** Stores encrypted prefix that fails on decrypt. */
            override fun encryptValueResult(contextKey: String, plaintext: String): Result<String> =
                Result.success("enc:v1:corrupt")

            /** Fails decryption to test restoreFromStorage error propagation. */
            override fun decryptValueResult(contextKey: String, ciphertext: String): Result<String> =
                Result.failure(PulseQueryError.Storage.SerializationFailure(contextKey))
        }
        val corruptKv = io.healthplatform.pulsequery.database.KeyValueStorage(null, corruptVault)
        kotlin.test.assertTrue(corruptKv.saveResult(AppContainer.KEY_AUTH_TOKEN, "x").isSuccess)
        val mgrRestore = AuthSessionManager()
        kotlin.test.assertTrue(mgrRestore.restoreFromStorage(corruptKv).isFailure)
        assertNotNull(mgrRestore.sessionState.value.lastStorageError)
        kotlin.test.assertTrue(mgrRestore.clear(corruptKv).isSuccess)
        kotlin.test.assertTrue(AppContainer.logoutResult().isSuccess)
    }
}

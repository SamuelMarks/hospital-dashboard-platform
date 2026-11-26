/**
 * Domain-grouped OpenAPI JSON contract tests for administrative settings, authentication tokens, and user RBAC.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.AdminSettingsResponse
import io.healthplatform.pulsequery.api.models.AdminSettingsUpdateRequest
import io.healthplatform.pulsequery.api.models.ForgotPasswordRequest
import io.healthplatform.pulsequery.api.models.RefreshTokenRequest
import io.healthplatform.pulsequery.api.models.ResetPasswordRequest
import io.healthplatform.pulsequery.api.models.Token
import io.healthplatform.pulsequery.api.models.UserCreate
import io.healthplatform.pulsequery.api.models.UserResponse
import io.healthplatform.pulsequery.api.models.UserRoleUpdate
import io.healthplatform.pulsequery.api.models.UserStatusUpdate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * Verifies `@SerialName` wire keys, distinct minimal vs full payloads, and serialization round-trips for administrative settings, authentication tokens, and user RBAC.
 */
class ApiAdminAndAuthModelsContractTest {
    /** JSON instance configured with `encodeDefaults = true` to exercise default-encoding branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [AdminSettingsResponse]. */
    @Test
    fun testAdminSettingsResponseContract() {
        val minVal = AdminSettingsResponse()
        val fullVal = AdminSettingsResponse(apiKeys = mapOf("k1" to "alt-str"), visibleModels = listOf("alt-str"), configuredModels = listOf("alt-str"), ollamaApiBase = "alt-str", gemma4SqlEnabled = false, gemma4SqlBackend = "alt-str", gemma4SqlModelName = "alt-str", gemma4SqlApiBase = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(AdminSettingsResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(AdminSettingsResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(AdminSettingsResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(AdminSettingsResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("api_keys" in fullObj)
        assertTrue("visible_models" in fullObj)
        assertTrue("configured_models" in fullObj)
        assertTrue("ollama_api_base" in fullObj)
        assertTrue("gemma4_sql_enabled" in fullObj)
        assertTrue("gemma4_sql_backend" in fullObj)
        assertTrue("gemma4_sql_model_name" in fullObj)
        assertTrue("gemma4_sql_api_base" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(AdminSettingsResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(AdminSettingsResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.apiKeys, decFull.apiKeys)
        assertEquals(fullVal.visibleModels, decFull.visibleModels)
        assertEquals(fullVal.configuredModels, decFull.configuredModels)
        assertEquals(fullVal.ollamaApiBase, decFull.ollamaApiBase)
        assertEquals(fullVal.gemma4SqlEnabled, decFull.gemma4SqlEnabled)
        assertEquals(fullVal.gemma4SqlBackend, decFull.gemma4SqlBackend)
        assertEquals(fullVal.gemma4SqlModelName, decFull.gemma4SqlModelName)
        assertEquals(fullVal.gemma4SqlApiBase, decFull.gemma4SqlApiBase)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(AdminSettingsResponse.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [AdminSettingsUpdateRequest]. */
    @Test
    fun testAdminSettingsUpdateRequestContract() {
        val minVal = AdminSettingsUpdateRequest()
        val fullVal = AdminSettingsUpdateRequest(apiKeys = mapOf("k1" to "alt-str"), visibleModels = listOf("alt-str"), configuredModels = listOf("alt-str"), ollamaApiBase = "alt-str", gemma4SqlEnabled = true, gemma4SqlBackend = "alt-str", gemma4SqlModelName = "alt-str", gemma4SqlApiBase = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(AdminSettingsUpdateRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(AdminSettingsUpdateRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(AdminSettingsUpdateRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(AdminSettingsUpdateRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("api_keys" in fullObj)
        assertTrue("visible_models" in fullObj)
        assertTrue("configured_models" in fullObj)
        assertTrue("ollama_api_base" in fullObj)
        assertTrue("gemma4_sql_enabled" in fullObj)
        assertTrue("gemma4_sql_backend" in fullObj)
        assertTrue("gemma4_sql_model_name" in fullObj)
        assertTrue("gemma4_sql_api_base" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(AdminSettingsUpdateRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(AdminSettingsUpdateRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.apiKeys, decFull.apiKeys)
        assertEquals(fullVal.visibleModels, decFull.visibleModels)
        assertEquals(fullVal.configuredModels, decFull.configuredModels)
        assertEquals(fullVal.ollamaApiBase, decFull.ollamaApiBase)
        assertEquals(fullVal.gemma4SqlEnabled, decFull.gemma4SqlEnabled)
        assertEquals(fullVal.gemma4SqlBackend, decFull.gemma4SqlBackend)
        assertEquals(fullVal.gemma4SqlModelName, decFull.gemma4SqlModelName)
        assertEquals(fullVal.gemma4SqlApiBase, decFull.gemma4SqlApiBase)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(AdminSettingsUpdateRequest.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ForgotPasswordRequest]. */
    @Test
    fun testForgotPasswordRequestContract() {
        val minVal = ForgotPasswordRequest(email = "req-str")
        val fullVal = ForgotPasswordRequest(email = "req-str")
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ForgotPasswordRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ForgotPasswordRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ForgotPasswordRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ForgotPasswordRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("email" in defObj)
        assertTrue("email" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ForgotPasswordRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ForgotPasswordRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.email, decFull.email)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ForgotPasswordRequest.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [RefreshTokenRequest]. */
    @Test
    fun testRefreshTokenRequestContract() {
        val minVal = RefreshTokenRequest()
        val fullVal = RefreshTokenRequest(refreshToken = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(RefreshTokenRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(RefreshTokenRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(RefreshTokenRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(RefreshTokenRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("refresh_token" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(RefreshTokenRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(RefreshTokenRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.refreshToken, decFull.refreshToken)
        assertEquals(minVal, ApiClient.JSON_DEFAULT.decodeFromString(RefreshTokenRequest.serializer(), "{}"))
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [ResetPasswordRequest]. */
    @Test
    fun testResetPasswordRequestContract() {
        val minVal = ResetPasswordRequest(token = "req-str", newPassword = "req-str")
        val fullVal = ResetPasswordRequest(token = "req-str", newPassword = "req-str")
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(ResetPasswordRequest.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(ResetPasswordRequest.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(ResetPasswordRequest.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(ResetPasswordRequest.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("token" in defObj)
        assertTrue("new_password" in defObj)
        assertTrue("token" in fullObj)
        assertTrue("new_password" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(ResetPasswordRequest.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(ResetPasswordRequest.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.token, decFull.token)
        assertEquals(fullVal.newPassword, decFull.newPassword)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ResetPasswordRequest.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [Token]. */
    @Test
    fun testTokenContract() {
        val minVal = Token(accessToken = "req-str")
        val fullVal = Token(accessToken = "req-str", tokenType = "alt-str", refreshToken = "alt-str", expiresIn = 42)
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(Token.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(Token.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(Token.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(Token.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("access_token" in defObj)
        assertTrue("access_token" in fullObj)
        assertTrue("token_type" in fullObj)
        assertTrue("refresh_token" in fullObj)
        assertTrue("expires_in" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(Token.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(Token.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.accessToken, decFull.accessToken)
        assertEquals(fullVal.tokenType, decFull.tokenType)
        assertEquals(fullVal.refreshToken, decFull.refreshToken)
        assertEquals(fullVal.expiresIn, decFull.expiresIn)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(Token.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [UserCreate]. */
    @Test
    fun testUserCreateContract() {
        val minVal = UserCreate(email = "req-str", password = "req-str")
        val fullVal = UserCreate(email = "req-str", password = "req-str", languagePreference = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(UserCreate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(UserCreate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(UserCreate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(UserCreate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("email" in defObj)
        assertTrue("password" in defObj)
        assertTrue("email" in fullObj)
        assertTrue("password" in fullObj)
        assertTrue("language_preference" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(UserCreate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(UserCreate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.email, decFull.email)
        assertEquals(fullVal.password, decFull.password)
        assertEquals(fullVal.languagePreference, decFull.languagePreference)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(UserCreate.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [UserResponse]. */
    @Test
    fun testUserResponseContract() {
        val minVal = UserResponse(id = "req-str", email = "req-str", isActive = true, isAdmin = true)
        val fullVal = UserResponse(id = "req-str", email = "req-str", isActive = true, isAdmin = true, role = "alt-str", languagePreference = "alt-str")
        assertNotEquals(minVal, fullVal)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(UserResponse.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(UserResponse.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(UserResponse.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(UserResponse.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("id" in defObj)
        assertTrue("email" in defObj)
        assertTrue("is_active" in defObj)
        assertTrue("is_admin" in defObj)
        assertTrue("id" in fullObj)
        assertTrue("email" in fullObj)
        assertTrue("is_active" in fullObj)
        assertTrue("is_admin" in fullObj)
        assertTrue("role" in fullObj)
        assertTrue("language_preference" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(UserResponse.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(UserResponse.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.id, decFull.id)
        assertEquals(fullVal.email, decFull.email)
        assertEquals(fullVal.isActive, decFull.isActive)
        assertEquals(fullVal.isAdmin, decFull.isAdmin)
        assertEquals(fullVal.role, decFull.role)
        assertEquals(fullVal.languagePreference, decFull.languagePreference)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(UserResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [UserRoleUpdate]. */
    @Test
    fun testUserRoleUpdateContract() {
        val minVal = UserRoleUpdate(role = "req-str")
        val fullVal = UserRoleUpdate(role = "req-str")
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(UserRoleUpdate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(UserRoleUpdate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(UserRoleUpdate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(UserRoleUpdate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("role" in defObj)
        assertTrue("role" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(UserRoleUpdate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(UserRoleUpdate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.role, decFull.role)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(UserRoleUpdate.serializer(), "{}") }.isFailure)
    }

    /** Verifies wire `@SerialName` AST keys, defaults, and serialization round-trips for [UserStatusUpdate]. */
    @Test
    fun testUserStatusUpdateContract() {
        val minVal = UserStatusUpdate(isActive = true)
        val fullVal = UserStatusUpdate(isActive = true)
        val encMin = ApiClient.JSON_DEFAULT.encodeToString(UserStatusUpdate.serializer(), minVal)
        val encDef = jsonEncodeDefaults.encodeToString(UserStatusUpdate.serializer(), minVal)
        val encFull = ApiClient.JSON_DEFAULT.encodeToString(UserStatusUpdate.serializer(), fullVal)
        val encFullDef = jsonEncodeDefaults.encodeToString(UserStatusUpdate.serializer(), fullVal)
        val defObj = Json.parseToJsonElement(encDef).jsonObject
        val fullObj = Json.parseToJsonElement(encFullDef).jsonObject
        assertTrue("is_active" in defObj)
        assertTrue("is_active" in fullObj)
        val decMin = ApiClient.JSON_DEFAULT.decodeFromString(UserStatusUpdate.serializer(), encMin)
        val decFull = ApiClient.JSON_DEFAULT.decodeFromString(UserStatusUpdate.serializer(), encFull)
        assertEquals(minVal, decMin)
        assertEquals(fullVal, decFull)
        assertEquals(fullVal.hashCode(), decFull.hashCode())
        assertTrue(fullVal.toString().isNotEmpty())
        assertEquals(fullVal.isActive, decFull.isActive)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(UserStatusUpdate.serializer(), "{}") }.isFailure)
    }
}

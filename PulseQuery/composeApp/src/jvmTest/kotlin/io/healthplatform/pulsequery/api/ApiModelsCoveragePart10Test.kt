/**
 * Unit tests verifying kotlinx.serialization round-trips, default values, and getters
 * for OpenAPI model batch 10.
 */
package io.healthplatform.pulsequery.api

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.models.HttpConfig
import io.healthplatform.pulsequery.api.models.Token
import io.healthplatform.pulsequery.api.models.TroubleshootingStep
import io.healthplatform.pulsequery.api.models.UserCreate
import io.healthplatform.pulsequery.api.models.UserResponse
import io.healthplatform.pulsequery.api.models.UserRoleUpdate
import io.healthplatform.pulsequery.api.models.UserStatusUpdate
import io.healthplatform.pulsequery.api.models.ValidationError
import io.healthplatform.pulsequery.api.models.ValidationErrorLocInner
import io.healthplatform.pulsequery.api.models.WidgetCreateHttp
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Serialization and property verification suite for OpenAPI model batch 10.
 */
class ApiModelsCoveragePart10Test {
    /** JSON format encoding explicit defaults for `shouldEncodeElementDefault` branches. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /** Verifies JSON round-trips, defaults, and missing-field guards for TokenAndTroubleshootingStep. */
    @Test
    fun testTokenAndTroubleshootingStep() {
        val minToken = Token(accessToken = "v1")
        val fullToken = Token(accessToken = "v1", tokenType = "v1", refreshToken = "v1", expiresIn = 42)
        val encMinToken = ApiClient.JSON_DEFAULT.encodeToString(Token.serializer(), minToken)
        val encDefToken = jsonEncodeDefaults.encodeToString(Token.serializer(), minToken)
        val encFullToken = ApiClient.JSON_DEFAULT.encodeToString(Token.serializer(), fullToken)
        assertEquals(minToken, ApiClient.JSON_DEFAULT.decodeFromString(Token.serializer(), encMinToken))
        assertTrue(encDefToken.startsWith("{"))
        val decToken = ApiClient.JSON_DEFAULT.decodeFromString(Token.serializer(), encFullToken)
        assertEquals(fullToken.accessToken, decToken.accessToken)
        assertEquals(fullToken.tokenType, decToken.tokenType)
        assertEquals(fullToken.refreshToken, decToken.refreshToken)
        assertEquals(fullToken.expiresIn, decToken.expiresIn)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(Token.serializer(), "{}") }.isFailure)
        val minTroubleshootingStep = TroubleshootingStep(title = "v1", description = "v1")
        val fullTroubleshootingStep = TroubleshootingStep(title = "v1", description = "v1", command = "v1")
        val encMinTroubleshootingStep = ApiClient.JSON_DEFAULT.encodeToString(TroubleshootingStep.serializer(), minTroubleshootingStep)
        val encDefTroubleshootingStep = jsonEncodeDefaults.encodeToString(TroubleshootingStep.serializer(), minTroubleshootingStep)
        val encFullTroubleshootingStep = ApiClient.JSON_DEFAULT.encodeToString(TroubleshootingStep.serializer(), fullTroubleshootingStep)
        assertEquals(minTroubleshootingStep, ApiClient.JSON_DEFAULT.decodeFromString(TroubleshootingStep.serializer(), encMinTroubleshootingStep))
        assertTrue(encDefTroubleshootingStep.startsWith("{"))
        val decTroubleshootingStep = ApiClient.JSON_DEFAULT.decodeFromString(TroubleshootingStep.serializer(), encFullTroubleshootingStep)
        assertEquals(fullTroubleshootingStep.title, decTroubleshootingStep.title)
        assertEquals(fullTroubleshootingStep.description, decTroubleshootingStep.description)
        assertEquals(fullTroubleshootingStep.command, decTroubleshootingStep.command)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(TroubleshootingStep.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for UserCreateAndUserResponse. */
    @Test
    fun testUserCreateAndUserResponse() {
        val minUserCreate = UserCreate(email = "v1", password = "v1")
        val fullUserCreate = UserCreate(email = "v1", password = "v1", languagePreference = "v1")
        val encMinUserCreate = ApiClient.JSON_DEFAULT.encodeToString(UserCreate.serializer(), minUserCreate)
        val encDefUserCreate = jsonEncodeDefaults.encodeToString(UserCreate.serializer(), minUserCreate)
        val encFullUserCreate = ApiClient.JSON_DEFAULT.encodeToString(UserCreate.serializer(), fullUserCreate)
        assertEquals(minUserCreate, ApiClient.JSON_DEFAULT.decodeFromString(UserCreate.serializer(), encMinUserCreate))
        assertTrue(encDefUserCreate.startsWith("{"))
        val decUserCreate = ApiClient.JSON_DEFAULT.decodeFromString(UserCreate.serializer(), encFullUserCreate)
        assertEquals(fullUserCreate.email, decUserCreate.email)
        assertEquals(fullUserCreate.password, decUserCreate.password)
        assertEquals(fullUserCreate.languagePreference, decUserCreate.languagePreference)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(UserCreate.serializer(), "{}") }.isFailure)
        val minUserResponse = UserResponse(id = "v1", email = "v1", isActive = true, isAdmin = true)
        val fullUserResponse = UserResponse(id = "v1", email = "v1", isActive = true, isAdmin = true, languagePreference = "v1", role = "v1")
        val encMinUserResponse = ApiClient.JSON_DEFAULT.encodeToString(UserResponse.serializer(), minUserResponse)
        val encDefUserResponse = jsonEncodeDefaults.encodeToString(UserResponse.serializer(), minUserResponse)
        val encFullUserResponse = ApiClient.JSON_DEFAULT.encodeToString(UserResponse.serializer(), fullUserResponse)
        assertEquals(minUserResponse, ApiClient.JSON_DEFAULT.decodeFromString(UserResponse.serializer(), encMinUserResponse))
        assertTrue(encDefUserResponse.startsWith("{"))
        val decUserResponse = ApiClient.JSON_DEFAULT.decodeFromString(UserResponse.serializer(), encFullUserResponse)
        assertEquals(fullUserResponse.id, decUserResponse.id)
        assertEquals(fullUserResponse.email, decUserResponse.email)
        assertEquals(fullUserResponse.isActive, decUserResponse.isActive)
        assertEquals(fullUserResponse.isAdmin, decUserResponse.isAdmin)
        assertEquals(fullUserResponse.languagePreference, decUserResponse.languagePreference)
        assertEquals(fullUserResponse.role, decUserResponse.role)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(UserResponse.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for UserRoleUpdateAndUserStatusUpdate. */
    @Test
    fun testUserRoleUpdateAndUserStatusUpdate() {
        val minUserRoleUpdate = UserRoleUpdate(role = "v1")
        val fullUserRoleUpdate = UserRoleUpdate(role = "v1")
        val encMinUserRoleUpdate = ApiClient.JSON_DEFAULT.encodeToString(UserRoleUpdate.serializer(), minUserRoleUpdate)
        val encDefUserRoleUpdate = jsonEncodeDefaults.encodeToString(UserRoleUpdate.serializer(), minUserRoleUpdate)
        val encFullUserRoleUpdate = ApiClient.JSON_DEFAULT.encodeToString(UserRoleUpdate.serializer(), fullUserRoleUpdate)
        assertEquals(minUserRoleUpdate, ApiClient.JSON_DEFAULT.decodeFromString(UserRoleUpdate.serializer(), encMinUserRoleUpdate))
        assertTrue(encDefUserRoleUpdate.startsWith("{"))
        val decUserRoleUpdate = ApiClient.JSON_DEFAULT.decodeFromString(UserRoleUpdate.serializer(), encFullUserRoleUpdate)
        assertEquals(fullUserRoleUpdate.role, decUserRoleUpdate.role)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(UserRoleUpdate.serializer(), "{}") }.isFailure)
        val minUserStatusUpdate = UserStatusUpdate(isActive = true)
        val fullUserStatusUpdate = UserStatusUpdate(isActive = true)
        val encMinUserStatusUpdate = ApiClient.JSON_DEFAULT.encodeToString(UserStatusUpdate.serializer(), minUserStatusUpdate)
        val encDefUserStatusUpdate = jsonEncodeDefaults.encodeToString(UserStatusUpdate.serializer(), minUserStatusUpdate)
        val encFullUserStatusUpdate = ApiClient.JSON_DEFAULT.encodeToString(UserStatusUpdate.serializer(), fullUserStatusUpdate)
        assertEquals(minUserStatusUpdate, ApiClient.JSON_DEFAULT.decodeFromString(UserStatusUpdate.serializer(), encMinUserStatusUpdate))
        assertTrue(encDefUserStatusUpdate.startsWith("{"))
        val decUserStatusUpdate = ApiClient.JSON_DEFAULT.decodeFromString(UserStatusUpdate.serializer(), encFullUserStatusUpdate)
        assertEquals(fullUserStatusUpdate.isActive, decUserStatusUpdate.isActive)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(UserStatusUpdate.serializer(), "{}") }.isFailure)
    }

    /** Verifies JSON round-trips, defaults, and missing-field guards for ValidationErrorAndWidgetCreateHttp. */
    @Test
    fun testValidationErrorAndWidgetCreateHttp() {
        val minValidationError = ValidationError(loc = listOf(ValidationErrorLocInner()), msg = "v1", type = "v1")
        val fullValidationError = ValidationError(loc = listOf(ValidationErrorLocInner()), msg = "v1", type = "v1")
        val encMinValidationError = ApiClient.JSON_DEFAULT.encodeToString(ValidationError.serializer(), minValidationError)
        val encDefValidationError = jsonEncodeDefaults.encodeToString(ValidationError.serializer(), minValidationError)
        val encFullValidationError = ApiClient.JSON_DEFAULT.encodeToString(ValidationError.serializer(), fullValidationError)
        val decMinValidationError = ApiClient.JSON_DEFAULT.decodeFromString(ValidationError.serializer(), encMinValidationError)
        assertEquals(minValidationError.loc.size, decMinValidationError.loc.size)
        assertTrue(encDefValidationError.startsWith("{"))
        val decValidationError = ApiClient.JSON_DEFAULT.decodeFromString(ValidationError.serializer(), encFullValidationError)
        assertEquals(fullValidationError.loc.size, decValidationError.loc.size)
        assertEquals(fullValidationError.msg, decValidationError.msg)
        assertEquals(fullValidationError.type, decValidationError.type)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ValidationError.serializer(), "{}") }.isFailure)
        val minWidgetCreateHttp = WidgetCreateHttp(title = "v1", type = WidgetCreateHttp.Type.HTTP, visualization = "v1", config = HttpConfig(url = "v1"))
        val fullWidgetCreateHttp = WidgetCreateHttp(title = "v1", type = WidgetCreateHttp.Type.HTTP, visualization = "v1", config = HttpConfig(url = "v1"))
        val encMinWidgetCreateHttp = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateHttp.serializer(), minWidgetCreateHttp)
        val encDefWidgetCreateHttp = jsonEncodeDefaults.encodeToString(WidgetCreateHttp.serializer(), minWidgetCreateHttp)
        val encFullWidgetCreateHttp = ApiClient.JSON_DEFAULT.encodeToString(WidgetCreateHttp.serializer(), fullWidgetCreateHttp)
        assertEquals(minWidgetCreateHttp, ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateHttp.serializer(), encMinWidgetCreateHttp))
        assertTrue(encDefWidgetCreateHttp.startsWith("{"))
        val decWidgetCreateHttp = ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateHttp.serializer(), encFullWidgetCreateHttp)
        assertEquals(fullWidgetCreateHttp.title, decWidgetCreateHttp.title)
        assertEquals(fullWidgetCreateHttp.type, decWidgetCreateHttp.type)
        assertEquals(fullWidgetCreateHttp.visualization, decWidgetCreateHttp.visualization)
        assertEquals(fullWidgetCreateHttp.config, decWidgetCreateHttp.config)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(WidgetCreateHttp.serializer(), "{}") }.isFailure)
    }
}

/**
 * Auto-generated Kotlin Multiplatform OpenAPI client returning idiomatic `Result<T>` for all endpoints.
 */
@file:Suppress(
    "REDUNDANT_CALL_OF_CONVERSION_METHOD",
    "UNNECESSARY_SAFE_CALL",
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport",
    "LargeClass",
    "FunctionNaming",
    "ktlint:standard:function-naming"
)

package io.healthplatform.pulsequery.api.apis

import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.api.infrastructure.RequestConfig
import io.healthplatform.pulsequery.api.infrastructure.RequestMethod
import io.healthplatform.pulsequery.api.models.TemplateCreate
import io.healthplatform.pulsequery.api.models.TemplateInstantiateRequest
import io.healthplatform.pulsequery.api.models.TemplateInstantiateResponse
import io.healthplatform.pulsequery.api.models.TemplateResponse
import io.healthplatform.pulsequery.api.models.TemplateUpdate
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import kotlinx.serialization.json.Json

/**
 * REST client for `TemplatesApi` endpoints returning `Result<T>` without throwing domain or network exceptions.
 */
open class TemplatesApi : ApiClient {

    /**
     * Constructs a [TemplatesApi] instance with an optional [HttpClientEngine] and [Json] serializer.
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClientEngine Optional Ktor engine for HTTP requests.
     * @param httpClientConfig Optional configuration block for the Ktor client.
     * @param jsonSerializer Custom kotlinx.serialization [Json] instance.
     */
    constructor(
        baseUrl: String = ApiClient.BASE_URL,
        httpClientEngine: HttpClientEngine? = null,
        httpClientConfig: ((HttpClientConfig<*>) -> Unit)? = null,
        jsonSerializer: Json = ApiClient.JSON_DEFAULT
    ) : super(baseUrl = baseUrl, httpClientEngine = httpClientEngine, httpClientConfig = httpClientConfig, jsonBlock = jsonSerializer)

    /**
     * Constructs a [TemplatesApi] instance backed by a pre-configured [HttpClient].
     *
     * @param baseUrl Base URL of the PulseQuery backend server.
     * @param httpClient Pre-configured Ktor [HttpClient] instance.
     */
    constructor(
        baseUrl: String,
        httpClient: HttpClient
    ) : super(baseUrl = baseUrl, httpClient = httpClient)

    /**
     * Create Template
     * Register a new analytics template in the system.  Args:     template_in (TemplateCreate): Validated template payload.     db (AsyncSession): Database session.     current_user (User): Authenticated user.  Returns:     WidgetTemplate: The persisted template object.
     * @param templateCreate Request parameter `templateCreate` (`TemplateCreate`) passed to [createTemplateApiV1TemplatesPost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<TemplateResponse>
     */
    open suspend fun createTemplateApiV1TemplatesPost(
        templateCreate: TemplateCreate,
        token: kotlin.String? = null
    ): Result<TemplateResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = templateCreate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/templates/",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Delete Template
     * Hard delete a template from the registry.  Args:     template_id (UUID): The unique ID of the template.     db (AsyncSession): Database session.     current_user (User): Authenticated user.  Raises:     HTTPException: 404 if not found.
     * @param templateId Request parameter `templateId` (`kotlin.String`) passed to [deleteTemplateApiV1TemplatesTemplateIdDelete].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<Unit>
     */
    open suspend fun deleteTemplateApiV1TemplatesTemplateIdDelete(templateId: kotlin.String, token: kotlin.String? = null): Result<Unit> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.DELETE,
            "/api/v1/templates/{template_id}".replace("{" + "template_id" + "}", "$templateId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Get Template
     * Retrieve details for a specific template.  Args:     template_id (UUID): The unique ID of the template.     db (AsyncSession): Database session.     current_user (User): Authenticated user.  Returns:     WidgetTemplate: The requested template.  Raises:     HTTPException: 404 if not found.
     * @param templateId Request parameter `templateId` (`kotlin.String`) passed to [getTemplateApiV1TemplatesTemplateIdGet].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<TemplateResponse>
     */
    open suspend fun getTemplateApiV1TemplatesTemplateIdGet(
        templateId: kotlin.String,
        token: kotlin.String? = null
    ): Result<TemplateResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/templates/{template_id}".replace("{" + "template_id" + "}", "$templateId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Instantiate Template
     * Instantiates a widget template on the backend by substituting schema defaults  and user-supplied parameter values into &#x60;sql_template&#x60;.  Args:     template_id (UUID): Unique identifier of the template to instantiate.     payload (TemplateInstantiateRequest): User-supplied parameter values.     db (AsyncSession): Database session.     current_user (User): Authenticated user session.  Returns:     TemplateInstantiateResponse: Rendered SQL query, title, and recommended visualization.  Raises:     HTTPException: 404 if the template does not exist.
     * @param templateId Request parameter `templateId` (`kotlin.String`) passed to [instantiateTemplateApiV1TemplatesTemplateIdInstantiatePost].
     * @param templateInstantiateRequest Request parameter `templateInstantiateRequest` (`TemplateInstantiateRequest`) passed to [instantiateTemplateApiV1TemplatesTemplateIdInstantiatePost].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<TemplateInstantiateResponse>
     */
    open suspend fun instantiateTemplateApiV1TemplatesTemplateIdInstantiatePost(
        templateId: kotlin.String,
        templateInstantiateRequest: TemplateInstantiateRequest,
        token: kotlin.String? = null
    ): Result<TemplateInstantiateResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = templateInstantiateRequest

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.POST,
            "/api/v1/templates/{template_id}/instantiate".replace("{" + "template_id" + "}", "$templateId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * List Templates
     * Retrieve a list of available widget templates with filtering and pagination.  Args:     db (AsyncSession): Database session dependency.     category (str | None): Filter templates by category name.     search (str | None): Case-insensitive search term for title or description.     limit (int): Maximum number of records to return.     current_user (User): Authenticated user dependency.  Returns:     list[WidgetTemplate]: Filtered list of templates.
     * @param category Filter templates by category (optional)
     * @param search Search title or description (optional)
     * @param limit Max records to return (optional, default to 30)
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<kotlin.collections.List<TemplateResponse>>
     */
    open suspend fun listTemplatesApiV1TemplatesGet(
        category: kotlin.String? = null,
        search: kotlin.String? = null,
        limit: kotlin.Int? = 30,
        token: kotlin.String? = null
    ): Result<kotlin.collections.List<TemplateResponse>> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = io.ktor.client.utils.EmptyContent

        val localVariableQuery = mutableMapOf<String, List<String>>()
        category?.apply { localVariableQuery["category"] = listOf("$category") }
        search?.apply { localVariableQuery["search"] = listOf("$search") }
        limit?.apply { localVariableQuery["limit"] = listOf("$limit") }
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.GET,
            "/api/v1/templates/",
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return requestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }

    /**
     * Update Template
     * Update an existing template&#39;s definition.  Args:     template_id (UUID): The unique ID of the template.     template_in (TemplateUpdate): Partial update payload.     db (AsyncSession): Database session.     current_user (User): Authenticated user.  Returns:     WidgetTemplate: The updated template.  Raises:     HTTPException: 404 if not found.
     * @param templateId Request parameter `templateId` (`kotlin.String`) passed to [updateTemplateApiV1TemplatesTemplateIdPut].
     * @param templateUpdate Request parameter `templateUpdate` (`TemplateUpdate`) passed to [updateTemplateApiV1TemplatesTemplateIdPut].
     * @param token JWT token query parameter for stream/export upgrades (optional)
     * @return Result<TemplateResponse>
     */
    open suspend fun updateTemplateApiV1TemplatesTemplateIdPut(
        templateId: kotlin.String,
        templateUpdate: TemplateUpdate,
        token: kotlin.String? = null
    ): Result<TemplateResponse> {
        val localVariableAuthNames = listOf<String>("OAuth2PasswordBearer")

        val localVariableBody = templateUpdate

        val localVariableQuery = mutableMapOf<String, List<String>>()
        token?.apply { localVariableQuery["token"] = listOf("$token") }
        val localVariableHeaders = mutableMapOf<String, String>()

        val localVariableConfig = RequestConfig<Unit>(
            RequestMethod.PUT,
            "/api/v1/templates/{template_id}".replace("{" + "template_id" + "}", "$templateId"),
            query = localVariableQuery,
            headers = localVariableHeaders,
            requiresAuthentication = true,
        )

        return jsonRequestResult(
            localVariableConfig,
            localVariableBody,
            localVariableAuthNames
        )
    }
}

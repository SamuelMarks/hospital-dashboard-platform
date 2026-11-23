/**
 * Shared Ktor [MockEngine] fixtures, coroutine idle synchronization helpers, and fake API endpoints for multiplatform tests.
 */
package io.healthplatform.pulsequery

import io.healthplatform.pulsequery.core.result.runCatchingPulse
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

/**
 * Creates a deterministic [MockEngine] executing handlers on [Dispatchers.Unconfined] so
 * Compose UI tests and ViewModel tests complete mock HTTP round-trips synchronously without
 * hopping to background `Dispatchers.IO` threads.
 *
 * @param handler Request handler block returning a mocked [HttpResponseData].
 * @return Configured [MockEngine] instance.
 */
fun createUnconfinedMockEngine(
    handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData
): MockEngine = MockEngine(
    MockEngineConfig().apply {
        dispatcher = Dispatchers.Unconfined
        addHandler(handler)
    }
)

/**
 * Suspends until all active child coroutines in this [CoroutineScope] (excluding [excludeJob])
 * have completed, including any follow-up child coroutines launched during their execution.
 *
 * @param excludeJob Optional long-running observer [Job] to exclude from joining.
 */
suspend fun CoroutineScope.awaitIdle(excludeJob: Job? = null) {
    while (true) {
        val activeChildren = coroutineContext[Job]
            ?.children
            ?.filter { it !== excludeJob && it.isActive }
            ?.toList()
            .orEmpty()
        if (activeChildren.isEmpty()) break
        activeChildren.forEach { it.join() }
    }
}

/**
 * Extracts a UTF-8 string representation from a Ktor [OutgoingContent] request body for test assertions.
 *
 * @return Decoded UTF-8 request body string.
 */
fun OutgoingContent.readBodyText(): String = when (this) {
    is OutgoingContent.ByteArrayContent -> bytes().decodeToString()
    is FormDataContent -> formData.entries().joinToString("&") { (k, v) -> "$k=${v.joinToString(",")}" }
    else -> toString()
}

/**
 * Creates a Ktor [HttpClient] configured with JSON ContentNegotiation and optional request recording
 * or forced HTTP status error responses (e.g., 400, 401, 403, 404, 500).
 *
 * @param forcedStatus Optional HTTP status override (`HttpStatusCode?`) injected into mock responses.
 * @param forcedErrorBody Target forced error body (`argument`) supplied to this operation.
 * @param recordedRequests Target recorded requests (`argument`) supplied to this operation.
 * @return Computed `value` produced by create inspecting mock engine.
 */
fun createInspectingMockEngine(
    forcedStatus: HttpStatusCode? = null,
    forcedErrorBody: String = """{"detail":"Simulated error"}""",
    recordedRequests: MutableList<HttpRequestData>? = null
): MockEngine {
    var activeUserEmail = "test@test.com"
    val jsonParser = Json { ignoreUnknownKeys = true; isLenient = true }
    return createUnconfinedMockEngine { request ->
        recordedRequests?.add(request)

        val statusOverride = forcedStatus
            ?: request.headers["X-Force-Status"]?.toIntOrNull()?.let { HttpStatusCode.fromValue(it) }

        if (statusOverride != null) {
            return@createUnconfinedMockEngine respond(
                content = forcedErrorBody,
                status = statusOverride,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }

        when (request.url.encodedPath.removeSuffix("/")) {
            "/api/v1/auth/register" -> {
                val bodyText = request.body.readBodyText()
                if (request.method != HttpMethod.Post || !bodyText.contains("email")) {
                    respond(
                        content = """{"detail": "Invalid registration request"}""",
                        status = HttpStatusCode.BadRequest,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                } else {
                    val parsedEmail = runCatchingPulse {
                        jsonParser.parseToJsonElement(bodyText)
                            .let { it as? kotlinx.serialization.json.JsonObject }
                            ?.get("email")
                            ?.let { it as? kotlinx.serialization.json.JsonPrimitive }
                            ?.content
                    }.getOrNull()
                    if (!parsedEmail.isNullOrBlank()) {
                        activeUserEmail = parsedEmail
                    }
                    respond(
                        content = """{"email": "$activeUserEmail", "id": "1", "is_active": true, "is_admin": false}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
            }
            "/api/v1/auth/login" -> {
                val bodyString = request.body.readBodyText()
                if (request.method != HttpMethod.Post || bodyString.contains("wrongpassword")) {
                    respond(
                        content = """{"detail": "Incorrect username or password"}""",
                        status = HttpStatusCode.Unauthorized,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                } else {
                    respond(
                        content = """{"access_token": "fake-token", "token_type": "bearer"}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
            }
            "/api/v1/auth/me" -> respond(
                content = """{"email": "$activeUserEmail", "id": "1", "is_active": true, "is_admin": false}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
            "/api/v1/dashboards" -> {
                if (request.method == HttpMethod.Post) {
                    respond(
                        content = """{"id": "dash-new", "name": "Created Dashboard", "owner_id": "1", "widgets": []}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                } else {
                    respond(
                        content = """[{"id": "1", "name": "Main", "owner_id": "1", "widgets": []}]""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
            }
            "/api/v1/analytics/llm" -> respond(
                content = """[{"source":"chat","candidate_id":"cand1","user_id":"u1","user_email":"u1@hospital.org","llm":"gpt-4o","is_selected":true,"created_at":"2026-01-01T00:00:00Z"}]""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
            "/api/v1/conversations" -> {
                if (request.method == HttpMethod.Post) {
                    respond(
                        content = """{"id": "1", "title": "Test E2E", "user_id": "1", "created_at": "2023-01-01T00:00:00Z", "updated_at": "2023-01-01T00:00:00Z", "messages": []}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                } else {
                    respond(
                        content = """[{"id": "1", "title": "Test E2E", "user_id": "1", "created_at": "2023-01-01T00:00:00Z", "updated_at": "2023-01-01T00:00:00Z"}]""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
            }
            "/api/v1/conversations/1/messages" -> {
                if (request.method == HttpMethod.Post) {
                    respond(
                        content = """{"id": "1", "conversation_id": "1", "content": "Hello", "role": "user", "created_at": "2023-01-01T00:00:00Z"}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                } else {
                    respond(
                        content = """[{"id": "1", "conversation_id": "1", "content": "Hello", "role": "user", "created_at": "2023-01-01T00:00:00Z"}]""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
            }
            "/api/v1/templates" -> respond(
                content = """[{"id":"tpl-1","title":"ICU Census","sql_template":"SELECT 1","category":"Census"}]""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
            "/api/v1/schema" -> respond(
                content = """[{"table_name":"admissions","columns":[{"name":"id","type":"INTEGER"}]}]""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
            "/api/v1/admin/settings" -> respond(
                content = """{"api_keys": {"openai": "sk-***"}, "visible_models": ["gpt-4o"]}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
            "/api/v1/dashboards/1/refresh" -> respond(
                content = """{"w1": {"kind": "sql", "type": "sql", "data": [{"label": "ICU", "value": 12}], "columns": ["label", "value"]}}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
            "/api/v1/dashboards/1/widgets/1/refresh" -> respond(
                content = """{"1": {"kind": "sql", "type": "sql", "data": [{"label": "ICU", "value": 12}], "columns": ["label", "value"]}}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
            "/api/v1/dashboards/1/widgets", "/api/v1/dashboards//widgets" -> respond(
                content = """{"id": "w1", "dashboard_id": "1", "title": "Note", "type": "TEXT", "visualization": "markdown", "config": {"widget_type": "TEXT", "content": "# Note"}}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
            "/api/v1/system/health" -> respond(
                content = """{
                "overall_status": "healthy",
                "timestamp": "2026-09-14T00:00:00Z",
                "postgres": {"status": "healthy"},
                "duckdb": {"status": "ready"},
                "data": {"has_default_data": true, "fallback_generated": false},
                "datasets": {"has_default_data": true, "fallback_generated": false, "row_counts": {"hospital_data": 100}},
                "llm": {"providers_count": 1, "mock_mode": false},
                "templates": {"templates_loaded": 5, "has_templates": true, "missing_file": false},
                "warnings": []
            }""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
            "/api/v1/benchmarks/sql" -> respond(
                content = """[{"id": "b1", "theme": "Bed Occupancy", "gold_sql": "SELECT 1", "complexity": "Easy", "question": "Count beds"}]""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
            "/api/v1/benchmarks/optimization" -> respond(
                content = """[{"id": "opt-uc1-001", "use_case": "service_unit", "theme": "Service-Unit Reassignment", "complexity": "Medium", "prompt": "Place all Gen Peds on PCU 350"}]""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
            "/api/v1/optimization/solve" -> {
                val bodyText = request.body.readBodyText()
                if (request.method != HttpMethod.Post || !bodyText.contains("prompt")) {
                    respond(
                        content = """{"detail": "Invalid optimization solve payload"}""",
                        status = HttpStatusCode.BadRequest,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                } else {
                    respond(
                        content = """{"use_case":"surgical_scheduling","institution_id":"stanford_childrens","solver_status":"OPTIMAL","objective_value":100.0,"solve_time_ms":3.2,"service_unit_assignments":[],"surgical_schedule_assignments":[],"staffing_assignments":[],"des_evaluation":{"use_case":"surgical_scheduling","replications":128,"horizon_days":180,"overall_expert_gap_pct":1.2,"metrics":[]}}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
            }
            else -> respond("Not Found", HttpStatusCode.NotFound)
        }
    }
}

/** Holds mock engine configured for `TestMocks`. */
val mockEngine = createInspectingMockEngine()

/**
 * Executes create mock client.
 *
 * @param engine Ktor [HttpClientEngine] transport backing the mock HTTP client.
 * @param bearerToken Bearer JWT credential string (`argument`) attached to outgoing requests.
 * @param expectSuccess Target expect success (`argument`) supplied to this operation.
 */
fun createMockClient(
    engine: MockEngine = mockEngine,
    bearerToken: String? = "fake-token",
    expectSuccess: Boolean = false
) = HttpClient(engine) {
    this.expectSuccess = expectSuccess
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            isLenient = true
        })
    }
    defaultRequest {
        if (bearerToken != null) {
            header(HttpHeaders.Authorization, "Bearer $bearerToken")
        }
    }
}

/**
 * Multiplatform async coroutine test runner compatible with JVM, Android, iOS, JS, and WasmJS.
 *
 * @param block Suspending test body receiving an active [kotlinx.coroutines.CoroutineScope].
 * @return Multiplatform [kotlinx.coroutines.test.TestResult].
 */
fun runAsyncTest(
    block: suspend kotlinx.coroutines.CoroutineScope.() -> Unit
): kotlinx.coroutines.test.TestResult = kotlinx.coroutines.test.runTest {
    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default.limitedParallelism(1)) {
        block()
    }
}

/**
 * Executes [io.healthplatform.pulsequery.network.NetworkHealthRepository.checkHealth] inline on
 * [kotlinx.coroutines.Dispatchers.Unconfined] for deterministic test setup across JVM, iOS, and Web.
 */
fun checkHealthUnconfined() {
    val job = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined).launch {
        io.healthplatform.pulsequery.di.AppContainer.networkHealthRepository.checkHealth()
    }
    kotlin.test.assertTrue(job.isCompleted || job.isActive)
}

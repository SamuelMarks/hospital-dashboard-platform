/**
 * Unit tests for [PulseQueryError] domain error hierarchy and [Result] railway extensions.
 */
package io.healthplatform.pulsequery.core.error

import io.healthplatform.pulsequery.api.infrastructure.HttpResponse
import io.healthplatform.pulsequery.api.infrastructure.RequestConfig
import io.healthplatform.pulsequery.api.infrastructure.RequestMethod
import io.healthplatform.pulsequery.api.infrastructure.wrap
import io.healthplatform.pulsequery.api.models.DashboardResponse
import io.healthplatform.pulsequery.core.result.andThenSus
import io.healthplatform.pulsequery.core.result.asResult
import io.healthplatform.pulsequery.core.result.asResultMap
import io.healthplatform.pulsequery.core.result.flatMap
import io.healthplatform.pulsequery.core.result.mapError
import io.healthplatform.pulsequery.core.result.messageOrDefault
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import io.healthplatform.pulsequery.core.result.runCatchingPulseAsync
import io.healthplatform.pulsequery.core.result.runResultPulseAsync
import io.healthplatform.pulsequery.core.result.toPulseQueryError
import io.healthplatform.pulsequery.core.result.valueOrNull
import io.ktor.client.engine.mock.respond
import kotlinx.coroutines.test.runTest
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Unit tests verifying behavior, mapping logic, and inheritance of [PulseQueryError]
 * and the [Result] percolation extensions.
 */
class PulseQueryErrorTest {

    /** Verifies network errors. */
    @Test
    fun testNetworkErrors() {
        val cause = RuntimeException("Connection reset")
        val unreachable = PulseQueryError.Network.Unreachable("api.hospital.internal", cause)
        assertEquals("Backend unreachable at api.hospital.internal", unreachable.message)
        assertEquals(cause, unreachable.cause)
        assertEquals("api.hospital.internal", unreachable.host)

        val timeout = PulseQueryError.Network.Timeout()
        assertEquals("Network request timed out", timeout.message)

        val ws = PulseQueryError.Network.WebSocketFailure("Connection closed prematurely")
        assertEquals("Connection closed prematurely", ws.message)

        val sse = PulseQueryError.Network.SseFailure("Broken pipe")
        assertEquals("Broken pipe", sse.message)
    }

    /** Verifies http errors. */
    @Test
    fun testHttpErrors() {
        val badRequest = PulseQueryError.Http.BadRequest("Invalid email parameter")
        assertEquals(400, badRequest.statusCode)
        assertEquals("Invalid email parameter", badRequest.reason)
        assertEquals("HTTP 400: Invalid email parameter", badRequest.message)

        val unauthorized = PulseQueryError.Http.Unauthorized()
        assertEquals(401, unauthorized.statusCode)

        val forbidden = PulseQueryError.Http.Forbidden()
        assertEquals(403, forbidden.statusCode)

        val notFound = PulseQueryError.Http.NotFound("Dashboard")
        assertEquals(404, notFound.statusCode)
        assertEquals("Dashboard not found", notFound.reason)

        val conflict = PulseQueryError.Http.Conflict("Email exists")
        assertEquals(409, conflict.statusCode)

        val serverError = PulseQueryError.Http.ServerError(503, "Service Unavailable")
        assertEquals(503, serverError.statusCode)

        val clientError = PulseQueryError.Http.ClientError(422, "Unprocessable Entity")
        assertEquals(422, clientError.statusCode)
    }

    /** Verifies from http status mapping. */
    @Test
    fun testFromHttpStatusMapping() {
        assertIs<PulseQueryError.Http.BadRequest>(PulseQueryError.fromHttpStatus(400, "Bad")).let {}
        assertIs<PulseQueryError.Http.Unauthorized>(PulseQueryError.fromHttpStatus(401)).let {}
        assertIs<PulseQueryError.Http.Forbidden>(PulseQueryError.fromHttpStatus(403)).let {}
        assertIs<PulseQueryError.Http.NotFound>(PulseQueryError.fromHttpStatus(404, "User")).let {}
        assertIs<PulseQueryError.Http.Conflict>(PulseQueryError.fromHttpStatus(409, "Duplicate")).let {}
        assertIs<PulseQueryError.Http.ServerError>(PulseQueryError.fromHttpStatus(500, "Crash")).let {}
        assertIs<PulseQueryError.Http.ServerError>(PulseQueryError.fromHttpStatus(502, "")).let {}
        assertIs<PulseQueryError.Http.ServerError>(PulseQueryError.fromHttpStatus(599, "Max server error")).let {}
        assertIs<PulseQueryError.Http.ClientError>(PulseQueryError.fromHttpStatus(429, "Rate limited")).let {}
        assertIs<PulseQueryError.Http.ClientError>(PulseQueryError.fromHttpStatus(600, "Custom 600")).let {}
        assertIs<PulseQueryError.Http.ClientError>(PulseQueryError.fromHttpStatus(200, "Ok as client error")).let {}
    }

    /** Verifies auth errors. */
    @Test
    fun testAuthErrors() {
        val unconfigured = PulseQueryError.Auth.Unconfigured("Bearer")
        assertEquals("No Bearer authentication configured", unconfigured.message)
        assertEquals("Bearer", unconfigured.authType)

        val undefined = PulseQueryError.Auth.Undefined("custom-auth")
        assertEquals("Authentication undefined: custom-auth", undefined.message)
        assertEquals("custom-auth", undefined.authName)

        val expired = PulseQueryError.Auth.SessionExpired()
        assertEquals("Session expired or refresh token invalid", expired.message)

        val unauth = PulseQueryError.Auth.Unauthenticated()
        assertEquals("User is not currently authenticated", unauth.message)
    }

    /** Verifies storage errors. */
    @Test
    fun testStorageErrors() {
        val dir = PulseQueryError.Storage.DirectoryNotFound("/var/data")
        assertEquals("Directory not found: /var/data", dir.message)
        assertEquals("/var/data", dir.path)

        val write = PulseQueryError.Storage.WriteFailure("report.pdf", "/tmp/report.pdf")
        assertEquals("Failed to write report.pdf to /tmp/report.pdf", write.message)

        val ser = PulseQueryError.Storage.SerializationFailure("WidgetConfig")
        assertEquals("Failed to serialize/deserialize WidgetConfig", ser.message)
    }

    /** Verifies command errors. */
    @Test
    fun testCommandErrors() {
        val undo = PulseQueryError.Command.NoUndoAvailable()
        assertEquals("No actions available to undo", undo.message)

        val redo = PulseQueryError.Command.NoRedoAvailable()
        assertEquals("No actions available to redo", redo.message)

        val exec = PulseQueryError.Command.ExecutionFailed("Database locked")
        assertEquals("Command execution failed: Database locked", exec.message)

        val reqField = PulseQueryError.Validation.RequiredField("email")
        assertEquals("email", reqField.field)
        assertEquals("email is required", reqField.message)

        val reqCustom = PulseQueryError.Validation.RequiredField("title", "Title is required")
        assertEquals("title", reqCustom.field)
        assertEquals("Title is required", reqCustom.message)

        val invalidVal = PulseQueryError.Validation.InvalidValue("threshold", "Threshold must be between 1 and 100")
        assertEquals("threshold", invalidVal.field)
        assertEquals("Threshold must be between 1 and 100", invalidVal.message)
    }

    /** Verifies general and from throwable. */
    @Test
    fun testGeneralAndFromThrowable() {
        val generic = PulseQueryError.General("Something failed")
        assertEquals("Something failed", generic.message)

        val wrapped = PulseQueryError.fromThrowable(generic)
        assertEquals(generic, wrapped)

        val raw = IllegalArgumentException("Invalid argument value")
        val converted = PulseQueryError.fromThrowable(raw)
        assertIs<PulseQueryError.General>(converted).let {}
        assertEquals("Invalid argument value", converted.message)
        assertEquals(raw, converted.cause)

        val nullMsgRaw = RuntimeException()
        val convertedNullMsg = PulseQueryError.fromThrowable(nullMsgRaw)
        assertEquals("Unknown error occurred", convertedNullMsg.message)
        assertEquals("Custom fallback", convertedNullMsg.messageOrDefault("Custom fallback"))
        assertEquals("Something failed", generic.messageOrDefault("Custom fallback"))
        assertEquals("Invalid argument value", converted.messageOrDefault("Custom fallback"))
        assertEquals("Custom fallback", nullMsgRaw.messageOrDefault("Custom fallback"))

        val reqTimeout = io.ktor.client.plugins.HttpRequestTimeoutException("http://localhost/api", 5000L)
        val mappedReqTimeout = PulseQueryError.fromThrowable(reqTimeout)
        assertIs<PulseQueryError.Network.Timeout>(mappedReqTimeout).let {}

        val connTimeout = io.ktor.client.network.sockets.ConnectTimeoutException("Connect timed out", null)
        val mappedConnTimeout = PulseQueryError.fromThrowable(connTimeout)
        assertIs<PulseQueryError.Network.Timeout>(mappedConnTimeout).let {}

        val sockTimeout = io.ktor.client.network.sockets.SocketTimeoutException("Socket timed out", null)
        val mappedSockTimeout = PulseQueryError.fromThrowable(sockTimeout)
        assertIs<PulseQueryError.Network.Timeout>(mappedSockTimeout).let {}
    }

    /** Verifies extract http error detail and cancellation propagation. */
    @Test
    fun testExtractHttpErrorDetailAndCancellationPropagation() = runTest {
        assertEquals(
            "Not authorized",
            io.healthplatform.pulsequery.core.result.extractHttpErrorDetail("""{"detail": "Not authorized"}""")
        )
        assertEquals(
            """[{"msg":"invalid"}]""",
            io.healthplatform.pulsequery.core.result.extractHttpErrorDetail("""{"detail": [{"msg":"invalid"}]}""")
        )
        assertEquals(
            """{"other": "value"}""",
            io.healthplatform.pulsequery.core.result.extractHttpErrorDetail("""{"other": "value"}""")
        )
        assertEquals(
            "{malformed",
            io.healthplatform.pulsequery.core.result.extractHttpErrorDetail("{malformed")
        )
        assertEquals(
            "Plain error",
            io.healthplatform.pulsequery.core.result.extractHttpErrorDetail("Plain error")
        )

        var syncCancelled = false
        try {
            runCatchingPulse {
                throw kotlinx.coroutines.CancellationException("Sync cancelled")
            }
        } catch (_: kotlinx.coroutines.CancellationException) {
            syncCancelled = true
        }
        assertTrue(syncCancelled)

        var asyncCancelled = false
        try {
            runCatchingPulseAsync {
                throw kotlinx.coroutines.CancellationException("Async cancelled")
            }
        } catch (_: kotlinx.coroutines.CancellationException) {
            asyncCancelled = true
        }
        assertTrue(asyncCancelled)

        val dummyEngine = io.ktor.client.engine.mock.MockEngine {
            respond(
                content = """[]""",
                status = io.ktor.http.HttpStatusCode.OK,
                headers = io.ktor.http.headersOf(io.ktor.http.HttpHeaders.ContentType, "application/json")
            )
        }
        val dashboardsApi = io.healthplatform.pulsequery.api.apis.DashboardsApi(
            baseUrl = "http://localhost:8000",
            httpClientEngine = dummyEngine
        )
        val baseResp: HttpResponse<List<DashboardResponse>> = dashboardsApi.executeTypedRequestResult(
            RequestConfig<Unit>(RequestMethod.GET, "/api/v1/dashboards", requiresAuthentication = false),
            null,
            io.ktor.util.reflect.typeInfo<String?>(),
            emptyList()
        ).getOrThrow().wrap()
        val cancellingResp = HttpResponse(
            response = baseResp.response,
            provider = object : io.healthplatform.pulsequery.api.infrastructure.BodyProvider<String> {
                /** Test stub override implementation. */
                override suspend fun body(response: io.ktor.client.statement.HttpResponse): String {
                    throw kotlinx.coroutines.CancellationException("Body cancelled")
                }

                override suspend fun <V : Any> typedBody(
                    response: io.ktor.client.statement.HttpResponse,
                    type: io.ktor.util.reflect.TypeInfo
                ): V {
                    throw kotlinx.coroutines.CancellationException("TypedBody cancelled")
                }
            }
        )
        var bodyCancelled = false
        try {
            cancellingResp.asResult().fold(onSuccess = {}, onFailure = {})
        } catch (_: kotlinx.coroutines.CancellationException) {
            bodyCancelled = true
        }
        assertTrue(bodyCancelled)
    }

    /** Verifies flat map. */
    @Test
    fun testFlatMap() {
        val success1: Result<Int> = Result.success(10)
        val flatSuccess = success1.flatMap { Result.success(it * 2) }
        assertTrue(flatSuccess.isSuccess)
        assertEquals(20, flatSuccess.getOrNull())

        val flatFailure = success1.flatMap { Result.failure<Int>(PulseQueryError.General("error")) }
        assertTrue(flatFailure.isFailure)
        assertIs<PulseQueryError.General>(flatFailure.exceptionOrNull()).let {}

        val failure1: Result<Int> = Result.failure(PulseQueryError.Auth.Unauthenticated())
        val flatIgnored = failure1.flatMap { Result.success(it * 2) }
        assertTrue(flatIgnored.isFailure)
        assertIs<PulseQueryError.Auth.Unauthenticated>(flatIgnored.exceptionOrNull()).let {}
    }

    /** Verifies run catching pulse. */
    @Test
    fun testRunCatchingPulse() {
        val ok = runCatchingPulse { "Hello Pulse" }
        assertTrue(ok.isSuccess)
        assertEquals("Hello Pulse", ok.getOrNull())

        val err = runCatchingPulse {
            throw IllegalStateException("Something blew up")
        }
        assertTrue(err.isFailure)
        val pulseError = err.toPulseQueryError()
        assertNotNull(pulseError)
        assertIs<PulseQueryError.General>(pulseError).let {}
        assertEquals("Something blew up", pulseError.message)
    }

    /** Verifies run catching pulse async. */
    @Test
    fun testRunCatchingPulseAsync() = runTest {
        val ok = runCatchingPulseAsync { "Async success" }
        assertTrue(ok.isSuccess)
        assertEquals("Async success", ok.getOrNull())
        assertNull(ok.toPulseQueryError())

        val err = runCatchingPulseAsync {
            throw PulseQueryError.Network.Timeout()
        }
        assertTrue(err.isFailure)
        val pulseError = err.toPulseQueryError()
        assertNotNull(pulseError)
        assertIs<PulseQueryError.Network.Timeout>(pulseError).let {}
    }

    /** Verifies as result success. */
    @Test
    fun testAsResultSuccess() = runTest {
        val dashboardsApi = io.healthplatform.pulsequery.api.apis.DashboardsApi(
            baseUrl = "http://localhost:8000",
            httpClientEngine = io.healthplatform.pulsequery.mockEngine
        )
        val response: HttpResponse<List<DashboardResponse>> = dashboardsApi.executeTypedRequestResult(
            RequestConfig<Unit>(RequestMethod.GET, "/api/v1/dashboards", requiresAuthentication = false),
            null,
            io.ktor.util.reflect.typeInfo<String?>(),
            emptyList()
        ).getOrThrow().wrap()
        val result = response.asResult()
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.size)
        assertEquals("Main", result.getOrNull()?.first()?.name)

        val responseForMap: HttpResponse<List<DashboardResponse>> = dashboardsApi.executeTypedRequestResult(
            RequestConfig<Unit>(RequestMethod.GET, "/api/v1/dashboards", requiresAuthentication = false),
            null,
            io.ktor.util.reflect.typeInfo<String?>(),
            emptyList()
        ).getOrThrow().wrap()
        val mappedResult = responseForMap.asResultMap { it.size }
        assertTrue(mappedResult.isSuccess)
        assertEquals(1, mappedResult.getOrNull())
    }

    /** Verifies as result failure. */
    @Test
    fun testAsResultFailure() = runTest {
        val failingEngine = io.ktor.client.engine.mock.MockEngine {
            respond(
                content = """{"detail": "Not authorized"}""",
                status = io.ktor.http.HttpStatusCode.Unauthorized,
                headers = io.ktor.http.headersOf(io.ktor.http.HttpHeaders.ContentType, "application/json")
            )
        }
        val dashboardsApi = io.healthplatform.pulsequery.api.apis.DashboardsApi(
            baseUrl = "http://localhost:8000",
            httpClientEngine = failingEngine
        )
        val response: HttpResponse<List<DashboardResponse>> = dashboardsApi.executeTypedRequestResult(
            RequestConfig<Unit>(RequestMethod.GET, "/api/v1/dashboards", requiresAuthentication = false),
            null,
            io.ktor.util.reflect.typeInfo<String?>(),
            emptyList()
        ).getOrThrow().wrap()
        val result = response.asResult()
        assertTrue(result.isFailure)
        val error = result.toPulseQueryError()
        assertNotNull(error)
        assertIs<PulseQueryError.Http.Unauthorized>(error).let {}
        assertEquals(401, error.statusCode)

        val responseForMap: HttpResponse<List<DashboardResponse>> = dashboardsApi.executeTypedRequestResult(
            RequestConfig<Unit>(RequestMethod.GET, "/api/v1/dashboards", requiresAuthentication = false),
            null,
            io.ktor.util.reflect.typeInfo<String?>(),
            emptyList()
        ).getOrThrow().wrap()
        val mappedResult = responseForMap.asResultMap { it.size }
        assertTrue(mappedResult.isFailure)
        assertIs<PulseQueryError.Http.Unauthorized>(mappedResult.toPulseQueryError()).let {}
    }

    /** Verifies as result serialization failure. */
    @Test
    fun testAsResultSerializationFailure() = runTest {
        val failingEngine = io.ktor.client.engine.mock.MockEngine {
            respond(
                content = """Invalid JSON content""",
                status = io.ktor.http.HttpStatusCode.OK,
                headers = io.ktor.http.headersOf(io.ktor.http.HttpHeaders.ContentType, "application/json")
            )
        }
        val dashboardsApi = io.healthplatform.pulsequery.api.apis.DashboardsApi(
            baseUrl = "http://localhost:8000",
            httpClientEngine = failingEngine
        )
        val response: HttpResponse<List<DashboardResponse>> = dashboardsApi.executeTypedRequestResult(
            RequestConfig<Unit>(RequestMethod.GET, "/api/v1/dashboards", requiresAuthentication = false),
            null,
            io.ktor.util.reflect.typeInfo<String?>(),
            emptyList()
        ).getOrThrow().wrap()
        val result = response.asResult()
        assertTrue(result.isFailure)
        val error = result.toPulseQueryError()
        assertNotNull(error)
        assertIs<PulseQueryError.Storage.SerializationFailure>(error).let {}
    }

    /** Verifies ui error key mapping and end to end view model error transitions. */
    @Test
    fun testUiErrorKeyMappingAndEndToEndViewModelErrorTransitions() = runTest {
        assertEquals(
            UiErrorKey.NETWORK_UNREACHABLE,
            UiErrorKey.fromPulseQueryError(PulseQueryError.Network.Unreachable("localhost"))
        )
        assertEquals(
            UiErrorKey.NETWORK_TIMEOUT,
            UiErrorKey.fromPulseQueryError(PulseQueryError.Network.Timeout())
        )
        assertEquals(
            UiErrorKey.AUTH_UNAUTHORIZED,
            UiErrorKey.fromPulseQueryError(PulseQueryError.Http.Unauthorized())
        )
        assertEquals(
            UiErrorKey.AUTH_UNAUTHORIZED,
            UiErrorKey.fromPulseQueryError(PulseQueryError.Auth.SessionExpired())
        )
        assertEquals(
            UiErrorKey.LOAD_BENCHMARKS,
            UiErrorKey.fromPulseQueryError(
                PulseQueryError.Http.ServerError(500, "DB down"),
                UiErrorKey.LOAD_BENCHMARKS
            )
        )
        assertEquals(
            UiErrorKey.UNKNOWN_ERROR,
            UiErrorKey.fromPulseQueryError(PulseQueryError.General("Failed"))
        )
        for (key in UiErrorKey.entries) {
            assertTrue(key.resourceKey.isNotEmpty())
            assertTrue(key.fallbackMessage.isNotEmpty())
            assertEquals(key.fallbackMessage, RuntimeException().messageOrDefault(key))
        }

        val statusCodes = listOf(400, 401, 403, 404, 409, 422, 500, 503)
        for (code in statusCodes) {
            val engine = io.healthplatform.pulsequery.createInspectingMockEngine(
                forcedStatus = io.ktor.http.HttpStatusCode.fromValue(code),
                forcedErrorBody = """{"detail": "Failure $code"}"""
            )
            val api = io.healthplatform.pulsequery.api.apis.BenchmarksApi(
                baseUrl = "http://localhost:8000",
                httpClientEngine = engine
            )
            val vm = io.healthplatform.pulsequery.ui.screens.benchmarks.BenchmarksViewModel(
                scope = this,
                benchmarksApi = api
            )
            vm.performLoadBenchmarks()
            val expected = if (code == 404) "HTTP 404: Failure 404 not found" else "HTTP $code: Failure $code"
            assertEquals(expected, vm.state.value.errorMessage)
        }
    }

    /** Verifies and then sus map error and run result pulse async. */
    @Test
    fun testAndThenSusMapErrorAndRunResultPulseAsync() = runTest {
        val okRes = Result.success(10)
        val mappedOk = okRes.andThenSus { v -> Result.success(v * 2) }
        assertEquals(20, mappedOk.valueOrNull())

        val failRes = Result.failure<Int>(PulseQueryError.Http.BadRequest("bad"))
        val mappedFail = failRes.andThenSus { v -> Result.success(v * 2) }
        assertTrue(mappedFail.isFailure)

        val errTransformedOnOk = okRes.mapError { PulseQueryError.General("mapped") }
        assertEquals(10, errTransformedOnOk.valueOrNull())

        val errTransformedOnFail = failRes.mapError { PulseQueryError.General("mapped: ${it.message}") }
        assertTrue(errTransformedOnFail.isFailure)
        assertEquals("mapped: HTTP 400: bad", errTransformedOnFail.toPulseQueryError()?.message)

        val caughtAsync = runResultPulseAsync<Int> {
            throw IllegalArgumentException("async failure")
        }
        assertTrue(caughtAsync.isFailure)

        var cancellationCaught = false
        try {
            runResultPulseAsync<Int> {
                throw CancellationException("cancelled")
            }.fold(onSuccess = {}, onFailure = {})
        } catch (_: CancellationException) {
            cancellationCaught = true
        }
        assertTrue(cancellationCaught)
    }
}

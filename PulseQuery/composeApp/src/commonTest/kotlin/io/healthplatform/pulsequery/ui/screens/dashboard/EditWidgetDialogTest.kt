/**
 * Unit and Compose UI tests for [EditWidgetDialog] and its pure helper functions.
 */
package io.healthplatform.pulsequery.ui.screens.dashboard

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import io.healthplatform.pulsequery.api.apis.AiApi
import io.healthplatform.pulsequery.api.apis.DashboardsApi
import io.healthplatform.pulsequery.api.models.HttpWidgetConfig
import io.healthplatform.pulsequery.api.models.ModelInfo
import io.healthplatform.pulsequery.api.models.SqlWidgetConfig
import io.healthplatform.pulsequery.api.models.TextWidgetConfig
import io.healthplatform.pulsequery.api.models.WidgetResponse
import io.healthplatform.pulsequery.core.model.ProcessorId
import io.healthplatform.pulsequery.core.model.ProcessorSelectionOption
import io.healthplatform.pulsequery.core.model.TypedWidgetConfig
import io.healthplatform.pulsequery.createUnconfinedMockEngine
import io.healthplatform.pulsequery.di.AppContainer
import io.healthplatform.pulsequery.testing.BaseComposeTest
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Validates [EditWidgetDialog] helper functions, payload construction, and interactive Compose UI flows.
 */
@OptIn(ExperimentalTestApi::class)
class EditWidgetDialogTest : BaseComposeTest() {

    /** Initializes isolated test state and mock dependencies before each `EditWidgetDialogTest` case. */
    @BeforeTest
    fun setUp() {
        AppContainer.resetForTest()
        AppContainer.currentBaseUrl = "http://localhost"
    }

    /** Verifies helper functions and payload builders. */
    @Test
    fun testHelperFunctionsAndPayloadBuilders() {
        assertEquals(7, AVAILABLE_VISUALIZATIONS.size)
        assertTrue(AVAILABLE_VISUALIZATIONS.contains("table"))

        val defaultUiState = EditWidgetUiState()
        assertEquals("", defaultUiState.title)
        assertEquals("", defaultUiState.subtitle)
        assertEquals("table", defaultUiState.selectedViz)
        assertFalse(defaultUiState.showVizDropdown)
        assertFalse(defaultUiState.allowNaturalText)
        assertEquals(ProcessorId.SQL_NO_MODEL, defaultUiState.selectedProcessor)
        assertEquals("", defaultUiState.naturalTextPrompt)
        assertFalse(defaultUiState.showProcessorDropdown)
        assertEquals(1, defaultUiState.availableProcessors.size)
        assertEquals("", defaultUiState.queryOrContent)
        assertFalse(defaultUiState.isLoading)
        assertNull(defaultUiState.errorMessage)

        val sqlWidget = WidgetResponse(
            id = "w-sql",
            dashboardId = "d-1",
            title = "ICU Census",
            subtitle = "Hourly",
            type = "SQL",
            visualization = "table",
            config = SqlWidgetConfig(query = "SELECT 1")
        )
        val textWidget = WidgetResponse(
            id = "w-txt",
            dashboardId = "d-1",
            title = "Notes",
            type = "TEXT",
            visualization = "markdown",
            config = TextWidgetConfig(content = "# Header")
        )
        val httpWidget = WidgetResponse(
            id = "w-http",
            dashboardId = "d-1",
            title = "Webhook",
            type = "HTTP",
            visualization = "metric",
            config = HttpWidgetConfig(
                url = "https://api.example.com/status",
                method = "GET",
                subtitle = "Old Subtitle"
            )
        )

        assertEquals("SELECT 1", extractInitialWidgetContent(sqlWidget))
        assertEquals("# Header", extractInitialWidgetContent(textWidget))
        assertEquals("https://api.example.com/status", extractInitialWidgetContent(httpWidget))

        val vmWithSubtitle = EditWidgetViewModel(
            widget = sqlWidget,
            scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined),
            dashboardsApi = AppContainer.dashboardsApi,
            aiApi = AppContainer.aiApi
        )
        assertEquals("Hourly", vmWithSubtitle.state.value.subtitle)

        assertEquals("Markdown Content", resolveWidgetContentLabel("text"))
        assertEquals("HTTP Endpoint URL", resolveWidgetContentLabel("http"))
        assertEquals("SQL Query", resolveWidgetContentLabel("sql"))

        val modelsWithoutDefault = listOf(
            ModelInfo(id = "gemini-2.5-pro", name = "Gemini 2.5 Pro", provider = "google", isLocal = false)
        )
        val resolvedWithPrepended = resolveAvailableProcessors(modelsWithoutDefault)
        assertEquals(ProcessorId.SQL_NO_MODEL, resolvedWithPrepended.first().id)
        assertEquals(2, resolvedWithPrepended.size)

        val modelsWithDefault = listOf(
            ModelInfo(id = "SQL", name = "SQL [no model]", provider = "sql", isLocal = true),
            ModelInfo(id = "gemini-2.5-pro", name = "Gemini 2.5 Pro", provider = "google", isLocal = false)
        )
        val resolvedAlreadyHasDefault = resolveAvailableProcessors(modelsWithDefault)
        assertEquals(2, resolvedAlreadyHasDefault.size)

        assertEquals(
            "SQL [no model]",
            resolveProcessorDisplayName(listOf(ProcessorSelectionOption.SQL_DEFAULT), ProcessorId.SQL_NO_MODEL)
        )
        assertEquals(
            "custom-proc",
            resolveProcessorDisplayName(listOf(ProcessorSelectionOption.SQL_DEFAULT), ProcessorId("custom-proc"))
        )

        // Build payloads across all branches
        val textUpdate = buildWidgetUpdatePayload(
            widget = textWidget,
            title = "Updated Notes",
            subtitle = "  New Sub  ",
            selectedViz = "markdown",
            sqlConfig = TypedWidgetConfig.Sql(query = "## Updated")
        )
        assertEquals("Updated Notes", textUpdate.title)
        assertEquals("New Sub", textUpdate.subtitle)
        val textCfg = assertIs<TextWidgetConfig>(textUpdate.config)
        assertEquals("## Updated", textCfg.content)
        assertEquals("New Sub", textCfg.subtitle)

        val httpUpdate = buildWidgetUpdatePayload(
            widget = httpWidget,
            title = "Updated Webhook",
            subtitle = "   ",
            selectedViz = "metric",
            sqlConfig = TypedWidgetConfig.Sql(query = "https://api.example.com/v2")
        )
        assertNull(httpUpdate.subtitle)
        val httpCfg = assertIs<HttpWidgetConfig>(httpUpdate.config)
        assertNull(httpCfg.subtitle)
        assertEquals("https://api.example.com/v2", httpCfg.url)

        // SQL without natural text or custom processor or existing key
        val sqlPlainUpdate = buildWidgetUpdatePayload(
            widget = sqlWidget,
            title = "Plain SQL",
            subtitle = "",
            selectedViz = "barchart",
            sqlConfig = TypedWidgetConfig.Sql(query = "SELECT 2")
        )
        val sqlPlainCfg = assertIs<SqlWidgetConfig>(sqlPlainUpdate.config)
        assertEquals("SELECT 2", sqlPlainCfg.query)
        assertFalse(sqlPlainCfg.allowNaturalText)

        // SQL with allowNaturalText=true and non-blank prompt
        val sqlNaturalUpdate = buildWidgetUpdatePayload(
            widget = sqlWidget,
            title = "NL SQL",
            subtitle = "Sub",
            selectedViz = "table",
            sqlConfig = TypedWidgetConfig.Sql(
                query = "SELECT 3",
                allowNaturalText = true,
                processor = ProcessorId("gemini-2.5-pro"),
                naturalTextPrompt = "  Count active beds  "
            )
        )
        val sqlNaturalCfg = assertIs<SqlWidgetConfig>(sqlNaturalUpdate.config)
        assertTrue(sqlNaturalCfg.allowNaturalText)
        assertEquals("gemini-2.5-pro", sqlNaturalCfg.processor)
        assertEquals("Count active beds", sqlNaturalCfg.naturalTextPrompt)

        // SQL with allowNaturalText=false but custom processor and blank prompt
        val sqlCustomProcUpdate = buildWidgetUpdatePayload(
            widget = sqlWidget,
            title = "Custom Proc SQL",
            subtitle = "",
            selectedViz = "table",
            sqlConfig = TypedWidgetConfig.Sql(
                query = "SELECT 4",
                allowNaturalText = false,
                processor = ProcessorId("gemini-2.5-pro"),
                naturalTextPrompt = "   "
            )
        )
        val sqlCustomProcCfg = assertIs<SqlWidgetConfig>(sqlCustomProcUpdate.config)
        assertFalse(sqlCustomProcCfg.allowNaturalText)
        assertNull(sqlCustomProcCfg.naturalTextPrompt)

        // SQL with existing allow_natural_text key in config when both allowNaturalText=false and SQL_NO_MODEL
        val sqlWithExistingKey = sqlWidget.copy(
            config = SqlWidgetConfig(
                query = "SELECT 1",
                allowNaturalText = true
            )
        )
        val sqlExistingKeyUpdate = buildWidgetUpdatePayload(
            widget = sqlWithExistingKey,
            title = "Existing Key SQL",
            subtitle = "",
            selectedViz = "table",
            sqlConfig = TypedWidgetConfig.Sql(query = "SELECT 5")
        )
        val sqlExistingKeyCfg = assertIs<SqlWidgetConfig>(sqlExistingKeyUpdate.config)
        assertFalse(sqlExistingKeyCfg.allowNaturalText)
    }

    /** Verifies edit widget dialog ui interactions and save. */
    @Test
    fun testEditWidgetDialogUiInteractionsAndSave() = runComposeUiTest {
        val mockEngine = createUnconfinedMockEngine { request ->
            val path = request.url.encodedPath
            when {
                path.contains("/ai/models") -> respond(
                    content = """[{"id":"gemini-2.5-pro","name":"Gemini 2.5 Pro","provider":"google","is_local":false}]""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                path.contains("/dashboards/widgets/w-1") -> respond(
                    content = """{"id":"w-1","dashboard_id":"d-1","title":"Updated ICU Title","subtitle":"Updated Sub","type":"SQL","visualization":"barchart","config":{"query":"SELECT count(*) FROM beds"}}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
                else -> respond("Error", HttpStatusCode.InternalServerError)
            }
        }
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
        AppContainer.setHttpClientForTest(client)
        val aiApi = AiApi(baseUrl = "http://localhost", httpClient = client)
        val dashboardsApi = DashboardsApi(baseUrl = "http://localhost", httpClient = client)

        val widget = WidgetResponse(
            id = "w-1",
            dashboardId = "d-1",
            title = "Initial ICU Title",
            type = "SQL",
            visualization = "table",
            config = SqlWidgetConfig(query = "SELECT * FROM beds")
        )

        var updatedWidget: WidgetResponse? = null
        var dismissed = false

        setContent {
            MaterialTheme {
                EditWidgetDialog(
                    widget = widget,
                    onDismiss = { dismissed = true },
                    onWidgetUpdated = { updatedWidget = it },
                    dashboardsApi = dashboardsApi,
                    aiApi = aiApi
                )
            }
        }

        // Verify blank title validation error
        onNodeWithText("Initial ICU Title").performTextReplacement("")
        onNodeWithText("Save Changes").performClick()
        onNodeWithText("Widget title cannot be blank").assertIsDisplayed()

        // Fill valid title, subtitle, toggle natural text, change query
        onNodeWithText("Widget Title").performTextReplacement("Updated ICU Title")
        onNodeWithText("Subtitle / Caption").performTextReplacement("Updated Sub")

        // Open Visualization dropdown and select Barchart
        onNodeWithText("table").performClick()
        onNodeWithText("Barchart").performClick()

        // Open Processor dropdown and select Gemini 2.5 Pro
        onNodeWithContentDescription("Select query processor model or SQL").performScrollTo().performClick()
        waitForIdle()
        onNodeWithText("Gemini 2.5 Pro", substring = true).performClick()

        onNodeWithContentDescription("Allow user natural text input").performScrollTo().performClick()
        onNodeWithText("Default Natural Text Prompt").performScrollTo().performTextReplacement("Show active ICU beds")
        onNodeWithText("SELECT * FROM beds").performScrollTo().performTextReplacement("SELECT count(*) FROM beds")

        // Save Changes
        onNodeWithText("Save Changes").performClick()
        waitUntil(timeoutMillis = 15000) {
            onAllNodesWithText("Save Changes", substring = true).fetchSemanticsNodes()
            updatedWidget != null
        }
        assertEquals("Updated ICU Title", updatedWidget?.title)

        // Dismiss button
        onNodeWithText("Cancel").performClick()
        assertTrue(dismissed)
    }

    /** Verifies edit widget dialog save error and default api. */
    @Test
    fun testEditWidgetDialogSaveErrorAndDefaultApi() = runComposeUiTest {
        val failEngine = createUnconfinedMockEngine {
            respond(
                content = """{"detail":"Database write rejected"}""",
                status = HttpStatusCode.InternalServerError,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }
        val client = HttpClient(failEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
        AppContainer.setHttpClientForTest(client)

        val textWidget = WidgetResponse(
            id = "w-err",
            dashboardId = "d-1",
            title = "Markdown Card",
            type = "TEXT",
            visualization = "markdown",
            config = TextWidgetConfig(content = "Hello")
        )

        setContent {
            MaterialTheme {
                EditWidgetDialog(
                    widget = textWidget,
                    onDismiss = {},
                    onWidgetUpdated = {}
                )
            }
        }

        onNodeWithText("Save Changes").performClick()
        waitUntil(timeoutMillis = 15000) {
            onAllNodesWithText("Database write rejected", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        onNodeWithText("Database write rejected", substring = true).assertIsDisplayed()

        val httpFromSqlCfg = buildWidgetUpdatePayload(
            widget = WidgetResponse(
                id = "w-h",
                dashboardId = "d-1",
                title = "HTTP",
                type = "HTTP",
                visualization = "table",
                config = SqlWidgetConfig(x = 1, y = 2, w = 6, h = 4)
            ),
            title = "HTTP Updated",
            subtitle = "Sub",
            selectedViz = "table",
            sqlConfig = io.healthplatform.pulsequery.core.model.TypedWidgetConfig.Sql(query = "https://api.h.org")
        )
        assertEquals("HTTP Updated", httpFromSqlCfg.title)

        val sqlFromTextCfg = buildWidgetUpdatePayload(
            widget = WidgetResponse(
                id = "w-s",
                dashboardId = "d-1",
                title = "SQL",
                type = "SQL",
                visualization = "table",
                config = TextWidgetConfig(x = 1, y = 2, w = 6, h = 4)
            ),
            title = "SQL Updated",
            subtitle = "",
            selectedViz = "table",
            sqlConfig = io.healthplatform.pulsequery.core.model.TypedWidgetConfig.Sql(query = "SELECT 1")
        )
        assertEquals("SQL Updated", sqlFromTextCfg.title)
    }
}

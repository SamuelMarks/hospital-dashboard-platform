/**
 * Unit tests verifying SQLDelight schema/query mappers (`AppConfig`, `CachedWidget`,
 * `PulseQueryDatabase.Schema`) using an in-memory `JdbcSqliteDriver` and `@Serializable`
 * domain/network/ML model serialization round-trips.
 */
package io.healthplatform.pulsequery.database

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import io.healthplatform.pulsequery.api.infrastructure.ApiClient
import io.healthplatform.pulsequery.core.model.ChartDataPoint
import io.healthplatform.pulsequery.core.model.ProcessorCategory
import io.healthplatform.pulsequery.core.model.ProcessorId
import io.healthplatform.pulsequery.core.model.ProcessorSelectionOption
import io.healthplatform.pulsequery.core.model.SqlCellValue
import io.healthplatform.pulsequery.ml.LiteRtModelDescriptor
import io.healthplatform.pulsequery.network.CollaborationEvent
import io.healthplatform.pulsequery.network.CollaboratorPresence
import io.healthplatform.pulsequery.network.SsePacket
import io.healthplatform.pulsequery.network.StagedQuery
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.encoding.AbstractDecoder
import kotlinx.serialization.encoding.AbstractEncoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.modules.EmptySerializersModule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Verifies 100% of SQLDelight generated queries/models and `@Serializable` domain/network/ML models.
 */
class SqlDelightAndSerializableDomainCoverageTest {

    /** JSON serializer configured to emit default property values. */
    private val jsonEncodeDefaults = Json(ApiClient.JSON_DEFAULT) { encodeDefaults = true }

    /**
     * Verifies [AppConfig], [CachedWidget], [PulseQueryDatabase.Schema.migrate], and custom SQLDelight mappers.
     */
    @Test
    fun testSqlDelightEntitiesSchemaMigrationAndCustomMappers() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        PulseQueryDatabase.Schema.create(driver)
        assertEquals(1L, PulseQueryDatabase.Schema.version)
        assertEquals(
            app.cash.sqldelight.db.QueryResult.Unit,
            PulseQueryDatabase.Schema.migrate(driver, 0L, 1L)
        )

        val appCfg = AppConfig(key = "theme", value_ = "dark")
        assertEquals("theme", appCfg.key)
        assertEquals("dark", appCfg.value_)

        val db = PulseQueryDatabase(driver)
        db.appDatabaseQueries.insertConfig("k1", "v1")
        assertEquals("v1", db.appDatabaseQueries.getConfig("k1").executeAsOne())

        db.appDatabaseQueries.insertCachedWidget("w1", "d1", """{"ok":1}""", 100L)
        val customMapped = db.appDatabaseQueries.getCachedWidgetsForDashboard("d1") { wid, did, json, ts ->
            "$wid|$did|$json|$ts"
        }.executeAsOne()
        assertEquals("""w1|d1|{"ok":1}|100""", customMapped)
        driver.close()
    }

    /**
     * Verifies `@Serializable` constructors, defaults, and `encodeDefaults` branches across domain,
     * network, and LiteRT model descriptors.
     */
    @Test
    fun testSerializableDomainNetworkAndLiteRtModels() {
        val pt = ChartDataPoint(label = "ICU", value = 14.5f)
        val ptJson = ApiClient.JSON_DEFAULT.encodeToString(ChartDataPoint.serializer(), pt)
        assertEquals(pt, ApiClient.JSON_DEFAULT.decodeFromString(ChartDataPoint.serializer(), ptJson))
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ChartDataPoint.serializer(), "{}") }.isFailure)

        val opt = ProcessorSelectionOption(
            id = ProcessorId("ollama:llama3"),
            displayName = "Llama 3",
            provider = "ollama",
            category = ProcessorCategory.OLLAMA,
            isLocal = true
        )
        val optJson = ApiClient.JSON_DEFAULT.encodeToString(ProcessorSelectionOption.serializer(), opt)
        assertEquals(opt, ApiClient.JSON_DEFAULT.decodeFromString(ProcessorSelectionOption.serializer(), optJson))
        assertTrue(
            runCatching { ApiClient.JSON_DEFAULT.decodeFromString(ProcessorSelectionOption.serializer(), "{}") }.isFailure
        )

        val textCell = SqlCellValue.TextCell("A")
        val numCell = SqlCellValue.NumberCell(3.5)
        val boolCell = SqlCellValue.BooleanCell(true)
        assertEquals(
            textCell,
            ApiClient.JSON_DEFAULT.decodeFromString(
                SqlCellValue.TextCell.serializer(),
                ApiClient.JSON_DEFAULT.encodeToString(SqlCellValue.TextCell.serializer(), textCell)
            )
        )
        assertEquals(
            numCell,
            ApiClient.JSON_DEFAULT.decodeFromString(
                SqlCellValue.NumberCell.serializer(),
                ApiClient.JSON_DEFAULT.encodeToString(SqlCellValue.NumberCell.serializer(), numCell)
            )
        )
        assertEquals(
            boolCell,
            ApiClient.JSON_DEFAULT.decodeFromString(
                SqlCellValue.BooleanCell.serializer(),
                ApiClient.JSON_DEFAULT.encodeToString(SqlCellValue.BooleanCell.serializer(), boolCell)
            )
        )
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SqlCellValue.TextCell.serializer(), "{}") }.isFailure)
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SqlCellValue.NumberCell.serializer(), "{}") }.isFailure)
        assertTrue(
            runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SqlCellValue.BooleanCell.serializer(), "{}") }.isFailure
        )
        assertEquals(
            SqlCellValue.NullCell,
            ApiClient.JSON_DEFAULT.decodeFromString(
                SqlCellValue.serializer(),
                ApiClient.JSON_DEFAULT.encodeToString(SqlCellValue.serializer(), SqlCellValue.NullCell)
            )
        )

        val minCollab = CollaboratorPresence()
        val fullCollab = CollaboratorPresence(
            userId = "u2",
            email = "c@d.org",
            role = "PHYSICIAN",
            connectedAt = "2026-11-14T00:00:00Z"
        )
        assertEquals(
            minCollab,
            ApiClient.JSON_DEFAULT.decodeFromString(
                CollaboratorPresence.serializer(),
                ApiClient.JSON_DEFAULT.encodeToString(CollaboratorPresence.serializer(), minCollab)
            )
        )
        assertTrue(jsonEncodeDefaults.encodeToString(CollaboratorPresence.serializer(), minCollab).startsWith("{"))
        assertEquals(
            fullCollab,
            ApiClient.JSON_DEFAULT.decodeFromString(
                CollaboratorPresence.serializer(),
                ApiClient.JSON_DEFAULT.encodeToString(CollaboratorPresence.serializer(), fullCollab)
            )
        )

        val minEvt = CollaborationEvent(type = "WIDGET_UPDATED")
        val fullEvt = CollaborationEvent(
            type = "PRESENCE_SNAPSHOT",
            user = fullCollab,
            activeUsers = listOf(minCollab),
            widgetId = "w-9"
        )
        assertEquals(
            minEvt,
            ApiClient.JSON_DEFAULT.decodeFromString(
                CollaborationEvent.serializer(),
                ApiClient.JSON_DEFAULT.encodeToString(CollaborationEvent.serializer(), minEvt)
            )
        )
        assertTrue(jsonEncodeDefaults.encodeToString(CollaborationEvent.serializer(), minEvt).startsWith("{"))
        assertEquals(
            fullEvt,
            ApiClient.JSON_DEFAULT.decodeFromString(
                CollaborationEvent.serializer(),
                ApiClient.JSON_DEFAULT.encodeToString(CollaborationEvent.serializer(), fullEvt)
            )
        )
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(CollaborationEvent.serializer(), "{}") }.isFailure)

        val minSse = SsePacket(event = "start")
        val fullSse = SsePacket(
            event = "done",
            conversationId = "c1",
            token = "SELECT",
            messageId = "m1",
            content = "Done",
            sqlSnippet = "SELECT 1",
            error = "err"
        )
        assertEquals(
            minSse,
            ApiClient.JSON_DEFAULT.decodeFromString(
                SsePacket.serializer(),
                ApiClient.JSON_DEFAULT.encodeToString(SsePacket.serializer(), minSse)
            )
        )
        assertTrue(jsonEncodeDefaults.encodeToString(SsePacket.serializer(), minSse).startsWith("{"))
        assertEquals(
            fullSse,
            ApiClient.JSON_DEFAULT.decodeFromString(
                SsePacket.serializer(),
                ApiClient.JSON_DEFAULT.encodeToString(SsePacket.serializer(), fullSse)
            )
        )
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(SsePacket.serializer(), "{}") }.isFailure)

        val minStaged = StagedQuery(id = "q1", title = "T", sql = "SELECT 1")
        val fullStaged = StagedQuery(
            id = "q2",
            title = "T2",
            sql = "SELECT 2",
            visualization = "bar_chart",
            addedAt = 999L
        )
        assertEquals(
            minStaged,
            ApiClient.JSON_DEFAULT.decodeFromString(
                StagedQuery.serializer(),
                ApiClient.JSON_DEFAULT.encodeToString(StagedQuery.serializer(), minStaged)
            )
        )
        assertTrue(jsonEncodeDefaults.encodeToString(StagedQuery.serializer(), minStaged).startsWith("{"))
        assertEquals(
            fullStaged,
            ApiClient.JSON_DEFAULT.decodeFromString(
                StagedQuery.serializer(),
                ApiClient.JSON_DEFAULT.encodeToString(StagedQuery.serializer(), fullStaged)
            )
        )
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(StagedQuery.serializer(), "{}") }.isFailure)

        val desc = LiteRtModelDescriptor(
            modelId = "m1",
            displayName = "MedGemma",
            quantization = "int4",
            artifactFilename = "m1.litertlm",
            sha256Checksum = "a".repeat(64),
            targetPlatforms = listOf("android", "ios")
        )
        assertEquals(
            desc,
            ApiClient.JSON_DEFAULT.decodeFromString(
                LiteRtModelDescriptor.serializer(),
                ApiClient.JSON_DEFAULT.encodeToString(LiteRtModelDescriptor.serializer(), desc)
            )
        )
        assertTrue(jsonEncodeDefaults.encodeToString(LiteRtModelDescriptor.serializer(), desc).startsWith("{"))
        assertTrue(runCatching { ApiClient.JSON_DEFAULT.decodeFromString(LiteRtModelDescriptor.serializer(), "{}") }.isFailure)
        verifyNonJsonFormatCodecFallback()
    }

    /**
     * Verifies [io.healthplatform.pulsequery.api.infrastructure.JsonObjectSerializer] descriptor
     * and non-[kotlinx.serialization.json.JsonDecoder] / non-[kotlinx.serialization.json.JsonEncoder] branches.
     */
    @OptIn(ExperimentalSerializationApi::class)
    private fun verifyNonJsonFormatCodecFallback() {
        assertEquals(
            "io.healthplatform.pulsequery.network.CollaboratorPresence",
            CollaboratorPresence.Codec.descriptor.serialName
        )
        var captured: JsonElement? = null
        val customEncoder = object : AbstractEncoder() {
            override val serializersModule = EmptySerializersModule()
            override fun <T> encodeSerializableValue(serializer: SerializationStrategy<T>, value: T) {
                captured = ApiClient.JSON_DEFAULT.encodeToJsonElement(serializer, value)
            }
        }
        CollaboratorPresence.Codec.serialize(customEncoder, CollaboratorPresence(userId = "u1"))
        val encodedObj = captured
        assertTrue(encodedObj is JsonObject)

        val customDecoder = object : AbstractDecoder() {
            override val serializersModule = EmptySerializersModule()
            override fun decodeElementIndex(descriptor: kotlinx.serialization.descriptors.SerialDescriptor): Int = -1
            override fun <T> decodeSerializableValue(deserializer: DeserializationStrategy<T>): T =
                ApiClient.JSON_DEFAULT.decodeFromJsonElement(deserializer, encodedObj)
        }
        assertEquals("u1", CollaboratorPresence.Codec.deserialize(customDecoder).userId)
    }
}

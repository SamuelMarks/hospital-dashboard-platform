/**
 * Generated OpenAPI Multiplatform model definitions for PulseQuery.
 */
@file:Suppress(
    "REDUNDANT_CALL_OF_CONVERSION_METHOD",
    "UNNECESSARY_SAFE_CALL",
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport",
    "EnumNaming"
)

package io.healthplatform.pulsequery.api.models

import io.healthplatform.pulsequery.api.infrastructure.JsonObjectSerializer
import io.healthplatform.pulsequery.api.infrastructure.JsonObjectWriter
import io.healthplatform.pulsequery.api.infrastructure.optField
import io.healthplatform.pulsequery.api.infrastructure.reqField
import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Schema for aggregated system health response.
 * @property overallStatus Overall health status: healthy, degraded, unhealthy, or critical.
 * @property timestamp ISO timestamp of health assessment.
 * @property postgres Relational database health.
 * @property duckdb OLAP analytics database health.
 * @property `data` Data readiness and ingestion health.
 * @property datasets Clinical datasets readiness and row count health.
 * @property templates Template registry health.
 * @property llm LLM provider configuration health.
 * @property status Overall health status: healthy, degraded, unhealthy, or critical.
 * @property database Boolean connectivity summary for PostgreSQL and DuckDB.
 * @property warnings Active diagnostic warnings.
 */
@Serializable(with = SystemHealthResponse.Codec::class)
data class SystemHealthResponse(
    /** Overall health status: healthy, degraded, unhealthy, or critical. */
    @SerialName(value = "overall_status") @Required val overallStatus: kotlin.String,
    /** ISO timestamp of health assessment. */
    @SerialName(value = "timestamp") @Required val timestamp: kotlin.String,
    /** Relational database health. */
    @SerialName(value = "postgres") @Required val postgres: PostgresHealthSchema,
    /** OLAP analytics database health. */
    @SerialName(value = "duckdb") @Required val duckdb: DuckDbHealthSchema,
    /** Data readiness and ingestion health. */
    @SerialName(value = "data") @Required val `data`: DataHealthSchema,
    /** Clinical datasets readiness and row count health. */
    @SerialName(value = "datasets") @Required val datasets: DataHealthSchema,
    /** Template registry health. */
    @SerialName(value = "templates") @Required val templates: TemplateHealthSchema,
    /** LLM provider configuration health. */
    @SerialName(value = "llm") @Required val llm: LlmHealthSchema,
    /** Overall health status: healthy, degraded, unhealthy, or critical. */
    @SerialName(value = "status") val status: kotlin.String? = "healthy",
    /** Boolean connectivity summary for PostgreSQL and DuckDB. */
    @SerialName(value = "database") val database: DatabaseSummarySchema? = null,
    /** Active diagnostic warnings. */
    @SerialName(value = "warnings") val warnings: kotlin.collections.List<DiagnosticWarningSchema>? = null
) {
    /** JSON object codec for [SystemHealthResponse] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<SystemHealthResponse>(
        "io.healthplatform.pulsequery.api.models.SystemHealthResponse"
    ) {
        /** Serializer for `overall_status`. */
        private val f0_overallStatusSer = String.serializer()
        /** Serializer for `timestamp`. */
        private val f1_timestampSer = String.serializer()
        /** Serializer for `postgres`. */
        private val f2_postgresSer = PostgresHealthSchema.serializer()
        /** Serializer for `duckdb`. */
        private val f3_duckdbSer = DuckDbHealthSchema.serializer()
        /** Serializer for `data`. */
        private val f4_dataSer = DataHealthSchema.serializer()
        /** Serializer for `datasets`. */
        private val f5_datasetsSer = DataHealthSchema.serializer()
        /** Serializer for `templates`. */
        private val f6_templatesSer = TemplateHealthSchema.serializer()
        /** Serializer for `llm`. */
        private val f7_llmSer = LlmHealthSchema.serializer()
        /** Serializer for `status`. */
        private val f8_statusSer = String.serializer().nullable
        /** Serializer for `database`. */
        private val f9_databaseSer = DatabaseSummarySchema.serializer().nullable
        /** Serializer for `warnings`. */
        private val f10_warningsSer = ListSerializer(DiagnosticWarningSchema.serializer()).nullable

        /**
         * Decodes a [SystemHealthResponse] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [SystemHealthResponse] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): SystemHealthResponse =
            SystemHealthResponse(
                overallStatus = obj.reqField(json, "overall_status", f0_overallStatusSer),
                timestamp = obj.reqField(json, "timestamp", f1_timestampSer),
                postgres = obj.reqField(json, "postgres", f2_postgresSer),
                duckdb = obj.reqField(json, "duckdb", f3_duckdbSer),
                `data` = obj.reqField(json, "data", f4_dataSer),
                datasets = obj.reqField(json, "datasets", f5_datasetsSer),
                templates = obj.reqField(json, "templates", f6_templatesSer),
                llm = obj.reqField(json, "llm", f7_llmSer),
                status = obj.optField(json, "status", f8_statusSer, "healthy"),
                database = obj.optField(json, "database", f9_databaseSer, null),
                warnings = obj.optField(json, "warnings", f10_warningsSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [SystemHealthResponse] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: SystemHealthResponse) {
            writer.putReq("overall_status", f0_overallStatusSer, value.overallStatus)
            writer.putReq("timestamp", f1_timestampSer, value.timestamp)
            writer.putReq("postgres", f2_postgresSer, value.postgres)
            writer.putReq("duckdb", f3_duckdbSer, value.duckdb)
            writer.putReq("data", f4_dataSer, value.`data`)
            writer.putReq("datasets", f5_datasetsSer, value.datasets)
            writer.putReq("templates", f6_templatesSer, value.templates)
            writer.putReq("llm", f7_llmSer, value.llm)
            writer.put("status", f8_statusSer, value.status, "healthy")
            writer.put("database", f9_databaseSer, value.database, null)
            writer.put("warnings", f10_warningsSer, value.warnings, null)
        }
    }
}

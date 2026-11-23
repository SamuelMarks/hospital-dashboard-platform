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
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * Strongly typed runtime database, filesystem, and LLM environment diagnostic checks.
 * @property postgresServer Configured PostgreSQL server hostname.
 * @property postgresPort Configured PostgreSQL TCP port.
 * @property postgresDatabase Configured PostgreSQL database name.
 * @property postgresUser Configured PostgreSQL username.
 * @property duckdbPath Resolved filesystem path to the primary DuckDB analytics file.
 * @property jaebDuckdbPath Optional filesystem path to the read-only Jaeb T1D DuckDB file.
 * @property jaebAttached True when the Jaeb T1D DuckDB file is attached in read-only mode.
 * @property dataDirectory Resolved filesystem path to the clinical CSV data directory.
 * @property dataDirectoryExists True when data_directory exists on disk.
 * @property detectedCsvFiles Discovered CSV filenames available for DuckDB ingestion.
 * @property secretKeyIsDefault True when SECRET_KEY still matches the insecure development placeholder.
 * @property configuredLlmProviders Active LLM provider identifiers configured in LLM_SWARM.
 */
@Serializable(with = EnvironmentChecksSchema.Codec::class)
data class EnvironmentChecksSchema(
    /** Configured PostgreSQL server hostname. */
    @SerialName(value = "postgres_server") val postgresServer: kotlin.String? = "",
    /** Configured PostgreSQL TCP port. */
    @SerialName(value = "postgres_port") val postgresPort: kotlin.Int? = Codec.DEFAULT_POSTGRES_PORT,
    /** Configured PostgreSQL database name. */
    @SerialName(value = "postgres_database") val postgresDatabase: kotlin.String? = "",
    /** Configured PostgreSQL username. */
    @SerialName(value = "postgres_user") val postgresUser: kotlin.String? = "",
    /** Resolved filesystem path to the primary DuckDB analytics file. */
    @SerialName(value = "duckdb_path") val duckdbPath: kotlin.String? = "",
    /** Optional filesystem path to the read-only Jaeb T1D DuckDB file. */
    @SerialName(value = "jaeb_duckdb_path") val jaebDuckdbPath: kotlin.String? = null,
    /** True when the Jaeb T1D DuckDB file is attached in read-only mode. */
    @SerialName(value = "jaeb_attached") val jaebAttached: kotlin.Boolean? = false,
    /** Resolved filesystem path to the clinical CSV data directory. */
    @SerialName(value = "data_directory") val dataDirectory: kotlin.String? = "",
    /** True when data_directory exists on disk. */
    @SerialName(value = "data_directory_exists") val dataDirectoryExists: kotlin.Boolean? = false,
    /** Discovered CSV filenames available for DuckDB ingestion. */
    @SerialName(value = "detected_csv_files") val detectedCsvFiles: kotlin.collections.List<kotlin.String>? = null,
    /** True when SECRET_KEY still matches the insecure development placeholder. */
    @SerialName(value = "secret_key_is_default") val secretKeyIsDefault: kotlin.Boolean? = false,
    /** Active LLM provider identifiers configured in LLM_SWARM. */
    @SerialName(value = "configured_llm_providers") val configuredLlmProviders: kotlin.collections.List<kotlin.String>? = null
) {
    /** JSON object codec for [EnvironmentChecksSchema] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<EnvironmentChecksSchema>(
        "io.healthplatform.pulsequery.api.models.EnvironmentChecksSchema"
    ) {
        /** Default value for `postgres_port`. */
        const val DEFAULT_POSTGRES_PORT = 5432
        /** Serializer for `postgres_server`. */
        private val f0_postgresServerSer = String.serializer().nullable
        /** Serializer for `postgres_port`. */
        private val f1_postgresPortSer = Int.serializer().nullable
        /** Serializer for `postgres_database`. */
        private val f2_postgresDatabaseSer = String.serializer().nullable
        /** Serializer for `postgres_user`. */
        private val f3_postgresUserSer = String.serializer().nullable
        /** Serializer for `duckdb_path`. */
        private val f4_duckdbPathSer = String.serializer().nullable
        /** Serializer for `jaeb_duckdb_path`. */
        private val f5_jaebDuckdbPathSer = String.serializer().nullable
        /** Serializer for `jaeb_attached`. */
        private val f6_jaebAttachedSer = Boolean.serializer().nullable
        /** Serializer for `data_directory`. */
        private val f7_dataDirectorySer = String.serializer().nullable
        /** Serializer for `data_directory_exists`. */
        private val f8_dataDirectoryExistsSer = Boolean.serializer().nullable
        /** Serializer for `detected_csv_files`. */
        private val f9_detectedCsvFilesSer = ListSerializer(String.serializer()).nullable
        /** Serializer for `secret_key_is_default`. */
        private val f10_secretKeyIsDefaultSer = Boolean.serializer().nullable
        /** Serializer for `configured_llm_providers`. */
        private val f11_configuredLlmProvidersSer = ListSerializer(String.serializer()).nullable

        /**
         * Decodes a [EnvironmentChecksSchema] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [EnvironmentChecksSchema] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): EnvironmentChecksSchema =
            EnvironmentChecksSchema(
                postgresServer = obj.optField(json, "postgres_server", f0_postgresServerSer, ""),
                postgresPort = obj.optField(json, "postgres_port", f1_postgresPortSer, DEFAULT_POSTGRES_PORT),
                postgresDatabase = obj.optField(json, "postgres_database", f2_postgresDatabaseSer, ""),
                postgresUser = obj.optField(json, "postgres_user", f3_postgresUserSer, ""),
                duckdbPath = obj.optField(json, "duckdb_path", f4_duckdbPathSer, ""),
                jaebDuckdbPath = obj.optField(json, "jaeb_duckdb_path", f5_jaebDuckdbPathSer, null),
                jaebAttached = obj.optField(json, "jaeb_attached", f6_jaebAttachedSer, false),
                dataDirectory = obj.optField(json, "data_directory", f7_dataDirectorySer, ""),
                dataDirectoryExists = obj.optField(json, "data_directory_exists", f8_dataDirectoryExistsSer, false),
                detectedCsvFiles = obj.optField(json, "detected_csv_files", f9_detectedCsvFilesSer, null),
                secretKeyIsDefault = obj.optField(json, "secret_key_is_default", f10_secretKeyIsDefaultSer, false),
                configuredLlmProviders = obj.optField(json, "configured_llm_providers", f11_configuredLlmProvidersSer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [EnvironmentChecksSchema] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: EnvironmentChecksSchema) {
            writer.put("postgres_server", f0_postgresServerSer, value.postgresServer, "")
            writer.put("postgres_port", f1_postgresPortSer, value.postgresPort, DEFAULT_POSTGRES_PORT)
            writer.put("postgres_database", f2_postgresDatabaseSer, value.postgresDatabase, "")
            writer.put("postgres_user", f3_postgresUserSer, value.postgresUser, "")
            writer.put("duckdb_path", f4_duckdbPathSer, value.duckdbPath, "")
            writer.put("jaeb_duckdb_path", f5_jaebDuckdbPathSer, value.jaebDuckdbPath, null)
            writer.put("jaeb_attached", f6_jaebAttachedSer, value.jaebAttached, false)
            writer.put("data_directory", f7_dataDirectorySer, value.dataDirectory, "")
            writer.put("data_directory_exists", f8_dataDirectoryExistsSer, value.dataDirectoryExists, false)
            writer.put("detected_csv_files", f9_detectedCsvFilesSer, value.detectedCsvFiles, null)
            writer.put("secret_key_is_default", f10_secretKeyIsDefaultSer, value.secretKeyIsDefault, false)
            writer.put("configured_llm_providers", f11_configuredLlmProvidersSer, value.configuredLlmProviders, null)
        }
    }
}

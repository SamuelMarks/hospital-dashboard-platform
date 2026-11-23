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

import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Metadata for an analytical DuckDB table and its columns.
 * @property tableName Unqualified or catalog-qualified DuckDB table name.
 * @property columns Ordered column metadata definitions.
 */
@Serializable
data class TableInfo(
    /** Unqualified or catalog-qualified DuckDB table name. */
    @SerialName(value = "table_name") @Required val tableName: kotlin.String,
    /** Ordered column metadata definitions. */
    @SerialName(value = "columns") @Required val columns: kotlin.collections.List<ColumnInfo>
)

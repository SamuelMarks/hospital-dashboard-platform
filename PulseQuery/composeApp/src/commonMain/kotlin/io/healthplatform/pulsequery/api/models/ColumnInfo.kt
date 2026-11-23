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
 * Metadata for a single DuckDB analytical column.
 * @property name Column identifier in the DuckDB table.
 * @property type DuckDB SQL data type name (e.g., 'VARCHAR', 'BIGINT').
 */
@Serializable
data class ColumnInfo(
    /** Column identifier in the DuckDB table. */
    @SerialName(value = "name") @Required val name: kotlin.String,
    /** DuckDB SQL data type name (e.g., 'VARCHAR', 'BIGINT'). */
    @SerialName(value = "type") @Required val type: kotlin.String
)

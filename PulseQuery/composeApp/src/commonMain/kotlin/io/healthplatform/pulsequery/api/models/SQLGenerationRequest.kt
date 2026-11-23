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
 * Request model for generating SQL from natural language.
 * @property prompt Natural-language clinical question to translate into DuckDB SQL.
 */
@Serializable
data class SQLGenerationRequest(
    /** Natural-language clinical question to translate into DuckDB SQL. */
    @SerialName(value = "prompt") @Required val prompt: kotlin.String
)

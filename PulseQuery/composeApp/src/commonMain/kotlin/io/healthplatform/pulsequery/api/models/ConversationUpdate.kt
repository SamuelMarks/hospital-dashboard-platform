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
 * Payload for updating conversation metadata (e.g., renaming).
 * @property title Updated human-readable conversation title.
 */
@Serializable
data class ConversationUpdate(
    /** Updated human-readable conversation title. */
    @SerialName(value = "title") @Required val title: kotlin.String
)

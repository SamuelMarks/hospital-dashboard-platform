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
 * Bulk update payload for persisting drag-and-drop widget ordering.
 * @property items Ordered widget position updates.
 */
@Serializable
data class WidgetReorderRequest(
    /** Ordered widget position updates. */
    @SerialName(value = "items") @Required val items: kotlin.collections.List<WidgetReorderItem>
)

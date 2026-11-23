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
 * Response payload containing the instantiated SQL query and metadata for widget creation.
 * @property templateId Unique identifier of the source widget template.
 * @property title Display title of the instantiated template.
 * @property visualization Recommended visualization renderer type.
 * @property query Interpolated SQL query string ready for execution.
 */
@Serializable
data class TemplateInstantiateResponse(
    /** Unique identifier of the source widget template. */
    @SerialName(value = "template_id") @Required val templateId: kotlin.String,
    /** Display title of the instantiated template. */
    @SerialName(value = "title") @Required val title: kotlin.String,
    /** Recommended visualization renderer type. */
    @SerialName(value = "visualization") @Required val visualization: kotlin.String,
    /** Interpolated SQL query string ready for execution. */
    @SerialName(value = "query") @Required val query: kotlin.String
)

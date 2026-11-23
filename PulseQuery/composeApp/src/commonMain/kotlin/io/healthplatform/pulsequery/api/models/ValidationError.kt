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
 * Generated OpenAPI data transfer model [ValidationError].
 * @property loc Wire `loc` attribute defined by the [ValidationError] OpenAPI schema.
 * @property msg Wire `msg` attribute defined by the [ValidationError] OpenAPI schema.
 * @property type Wire `type` attribute defined by the [ValidationError] OpenAPI schema.
 */
@Serializable
data class ValidationError(
    /** Wire `loc` attribute defined by the [ValidationError] OpenAPI schema. */
    @SerialName(value = "loc") @Required val loc: kotlin.collections.List<ValidationErrorLocInner>,
    /** Wire `msg` attribute defined by the [ValidationError] OpenAPI schema. */
    @SerialName(value = "msg") @Required val msg: kotlin.String,
    /** Wire `type` attribute defined by the [ValidationError] OpenAPI schema. */
    @SerialName(value = "type") @Required val type: kotlin.String
)

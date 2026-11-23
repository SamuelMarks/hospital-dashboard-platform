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
 * Payload requesting a time-bound password reset token.
 * @property email Account email address requesting password recovery.
 */
@Serializable
data class ForgotPasswordRequest(
    /** Account email address requesting password recovery. */
    @SerialName(value = "email") @Required val email: kotlin.String
)

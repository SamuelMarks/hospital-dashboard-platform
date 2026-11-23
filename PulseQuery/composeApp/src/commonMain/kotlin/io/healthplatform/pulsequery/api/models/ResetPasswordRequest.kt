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
 * Payload supplying a password reset token and replacement password.
 * @property token Signed time-bound password reset token.
 * @property newPassword Replacement password (1-128 characters).
 */
@Serializable
data class ResetPasswordRequest(
    /** Signed time-bound password reset token. */
    @SerialName(value = "token") @Required val token: kotlin.String,
    /** Replacement password (1-128 characters). */
    @SerialName(value = "new_password") @Required val newPassword: kotlin.String
)

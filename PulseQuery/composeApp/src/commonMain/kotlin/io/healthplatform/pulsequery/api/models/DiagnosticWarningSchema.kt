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
 * Schema for diagnostic warning items.
 * @property code Unique code identifying the warning category.
 * @property message Human-readable warning message.
 * @property severity Severity classification (e.g., info, warning, critical).
 * @property remediation Recommended troubleshooting action.
 * @property timestamp ISO timestamp when warning was recorded.
 */
@Serializable
data class DiagnosticWarningSchema(
    /** Unique code identifying the warning category. */
    @SerialName(value = "code") @Required val code: kotlin.String,
    /** Human-readable warning message. */
    @SerialName(value = "message") @Required val message: kotlin.String,
    /** Severity classification (e.g., info, warning, critical). */
    @SerialName(value = "severity") @Required val severity: kotlin.String,
    /** Recommended troubleshooting action. */
    @SerialName(value = "remediation") @Required val remediation: kotlin.String,
    /** ISO timestamp when warning was recorded. */
    @SerialName(value = "timestamp") @Required val timestamp: kotlin.String
)

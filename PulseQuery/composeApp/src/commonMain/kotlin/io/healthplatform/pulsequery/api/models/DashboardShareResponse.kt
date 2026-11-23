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
 * API Response model for an active dashboard share grant.
 * @property id Unique database UUID of the share grant.
 * @property dashboardId UUID of the shared dashboard.
 * @property userId UUID of the recipient collaborator user.
 * @property userEmail Email address of the recipient collaborator.
 * @property permissionLevel Granted access level ('VIEW' or 'EDIT').
 */
@Serializable
data class DashboardShareResponse(
    /** Unique database UUID of the share grant. */
    @SerialName(value = "id") @Required val id: kotlin.String,
    /** UUID of the shared dashboard. */
    @SerialName(value = "dashboard_id") @Required val dashboardId: kotlin.String,
    /** UUID of the recipient collaborator user. */
    @SerialName(value = "user_id") @Required val userId: kotlin.String,
    /** Email address of the recipient collaborator. */
    @SerialName(value = "user_email") @Required val userEmail: kotlin.String,
    /** Granted access level ('VIEW' or 'EDIT'). */
    @SerialName(value = "permission_level") @Required val permissionLevel: kotlin.String
)

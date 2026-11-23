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
 * Payload for updating a user's clinical/administrative RBAC role.
 * @property role Target clinical or administrative RBAC role identifier.
 */
@Serializable
data class UserRoleUpdate(
    /** Target clinical or administrative RBAC role identifier. */
    @SerialName(value = "role") @Required val role: kotlin.String
)

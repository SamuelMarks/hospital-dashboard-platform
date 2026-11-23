/**
 * Compose Multiplatform localization bridge resolving [UiMessage] and [UiErrorKey] instances
 * via `stringResource(Res.string.*)` across English, Spanish, and French locales.
 */
package io.healthplatform.pulsequery.ui.components

import androidx.compose.runtime.Composable
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.error.UiMessage
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.admin_load_settings_prefix
import pulsequery.composeapp.generated.resources.admin_save_settings_prefix
import pulsequery.composeapp.generated.resources.admin_save_settings_success
import pulsequery.composeapp.generated.resources.alert_rule_threshold_range
import pulsequery.composeapp.generated.resources.alert_rule_unit_required
import pulsequery.composeapp.generated.resources.auth_all_fields_required
import pulsequery.composeapp.generated.resources.auth_email_already_registered
import pulsequery.composeapp.generated.resources.auth_email_exists
import pulsequery.composeapp.generated.resources.auth_invalid_credentials
import pulsequery.composeapp.generated.resources.auth_network_timeout
import pulsequery.composeapp.generated.resources.auth_password_too_short
import pulsequery.composeapp.generated.resources.auth_passwords_do_not_match
import pulsequery.composeapp.generated.resources.auth_register_success
import pulsequery.composeapp.generated.resources.authentication_failed
import pulsequery.composeapp.generated.resources.backend_inaccessible
import pulsequery.composeapp.generated.resources.cart_deploy_failed
import pulsequery.composeapp.generated.resources.chat_delete_conversation_prefix
import pulsequery.composeapp.generated.resources.chat_load_conversations_prefix
import pulsequery.composeapp.generated.resources.chat_load_messages_prefix
import pulsequery.composeapp.generated.resources.chat_refresh_models_failed
import pulsequery.composeapp.generated.resources.chat_send_message_prefix
import pulsequery.composeapp.generated.resources.chat_stream_failed
import pulsequery.composeapp.generated.resources.chat_stream_http_error
import pulsequery.composeapp.generated.resources.chat_stream_network_error
import pulsequery.composeapp.generated.resources.edit_widget_update_failed
import pulsequery.composeapp.generated.resources.error_create_alert_rule
import pulsequery.composeapp.generated.resources.error_create_widget
import pulsequery.composeapp.generated.resources.error_delete_alert_rule
import pulsequery.composeapp.generated.resources.error_execute_sql_prefix
import pulsequery.composeapp.generated.resources.error_load_alert_rules
import pulsequery.composeapp.generated.resources.error_load_analytics
import pulsequery.composeapp.generated.resources.error_load_benchmarks
import pulsequery.composeapp.generated.resources.error_load_templates
import pulsequery.composeapp.generated.resources.error_load_tv_dashboard
import pulsequery.composeapp.generated.resources.error_load_users
import pulsequery.composeapp.generated.resources.error_load_wear_alerts
import pulsequery.composeapp.generated.resources.error_record_vote
import pulsequery.composeapp.generated.resources.error_timeout
import pulsequery.composeapp.generated.resources.error_toggle_user_status
import pulsequery.composeapp.generated.resources.error_update_alert_rule
import pulsequery.composeapp.generated.resources.error_update_role
import pulsequery.composeapp.generated.resources.execute_natural_text_failed
import pulsequery.composeapp.generated.resources.export_csv_failed
import pulsequery.composeapp.generated.resources.export_json_failed
import pulsequery.composeapp.generated.resources.export_pdf_failed
import pulsequery.composeapp.generated.resources.failed_to_load_data
import pulsequery.composeapp.generated.resources.invite_collaborator_failed
import pulsequery.composeapp.generated.resources.litert_checksum_invalid
import pulsequery.composeapp.generated.resources.litert_checksum_mismatch
import pulsequery.composeapp.generated.resources.litert_descriptor_invalid
import pulsequery.composeapp.generated.resources.litert_hot_load_failed
import pulsequery.composeapp.generated.resources.litert_model_not_found
import pulsequery.composeapp.generated.resources.load_collaborators_failed
import pulsequery.composeapp.generated.resources.optimization_failed
import pulsequery.composeapp.generated.resources.quick_action_failed
import pulsequery.composeapp.generated.resources.registration_failed
import pulsequery.composeapp.generated.resources.revoke_collaborator_failed
import pulsequery.composeapp.generated.resources.save_query_failed
import pulsequery.composeapp.generated.resources.survey_submission_failed
import pulsequery.composeapp.generated.resources.template_registered_success
import pulsequery.composeapp.generated.resources.unknown_error
import pulsequery.composeapp.generated.resources.widget_saved_to_dashboard_success
import pulsequery.composeapp.generated.resources.wizard_title_required

/** Tracks core and auth error resources (`Map<UiErrorKey, StringResource>`) for `UiMessageStrings`. */
private val CORE_AND_AUTH_ERROR_RESOURCES: Map<UiErrorKey, StringResource> = mapOf(
    UiErrorKey.UNKNOWN_ERROR to Res.string.unknown_error,
    UiErrorKey.NETWORK_UNREACHABLE to Res.string.backend_inaccessible,
    UiErrorKey.NETWORK_TIMEOUT to Res.string.error_timeout,
    UiErrorKey.AUTH_UNAUTHORIZED to Res.string.authentication_failed,
    UiErrorKey.REGISTRATION_FAILED to Res.string.registration_failed,
    UiErrorKey.AUTH_ALL_FIELDS_REQUIRED to Res.string.auth_all_fields_required,
    UiErrorKey.AUTH_PASSWORDS_DO_NOT_MATCH to Res.string.auth_passwords_do_not_match,
    UiErrorKey.AUTH_PASSWORD_TOO_SHORT to Res.string.auth_password_too_short,
    UiErrorKey.AUTH_REGISTER_SUCCESS to Res.string.auth_register_success,
    UiErrorKey.AUTH_EMAIL_EXISTS to Res.string.auth_email_exists,
    UiErrorKey.AUTH_EMAIL_ALREADY_REGISTERED to Res.string.auth_email_already_registered,
    UiErrorKey.AUTH_INVALID_CREDENTIALS to Res.string.auth_invalid_credentials,
    UiErrorKey.AUTH_NETWORK_TIMEOUT to Res.string.auth_network_timeout
)

/** Tracks dashboard and editor error resources (`Map<UiErrorKey, StringResource>`) for `UiMessageStrings`. */
private val DASHBOARD_AND_EDITOR_ERROR_RESOURCES: Map<UiErrorKey, StringResource> = mapOf(
    UiErrorKey.LOAD_WIDGET_DATA to Res.string.failed_to_load_data,
    UiErrorKey.EXECUTE_NATURAL_TEXT to Res.string.execute_natural_text_failed,
    UiErrorKey.LOAD_TEMPLATES to Res.string.error_load_templates,
    UiErrorKey.CREATE_WIDGET to Res.string.error_create_widget,
    UiErrorKey.WIDGET_SAVED_SUCCESS to Res.string.widget_saved_to_dashboard_success,
    UiErrorKey.TEMPLATE_REGISTERED_SUCCESS to Res.string.template_registered_success,
    UiErrorKey.WIZARD_TITLE_REQUIRED to Res.string.wizard_title_required,
    UiErrorKey.CART_DEPLOY_FAILED to Res.string.cart_deploy_failed,
    UiErrorKey.SAVE_QUERY_FAILED to Res.string.save_query_failed,
    UiErrorKey.UPDATE_WIDGET_FAILED to Res.string.edit_widget_update_failed,
    UiErrorKey.LOAD_COLLABORATORS to Res.string.load_collaborators_failed,
    UiErrorKey.INVITE_COLLABORATOR to Res.string.invite_collaborator_failed,
    UiErrorKey.REVOKE_COLLABORATOR to Res.string.revoke_collaborator_failed,
    UiErrorKey.EXPORT_CSV_FAILED to Res.string.export_csv_failed,
    UiErrorKey.EXPORT_PDF_FAILED to Res.string.export_pdf_failed,
    UiErrorKey.EXPORT_JSON_FAILED to Res.string.export_json_failed,
    UiErrorKey.LOAD_TV_DASHBOARD to Res.string.error_load_tv_dashboard,
    UiErrorKey.LOAD_WEAR_ALERTS to Res.string.error_load_wear_alerts,
    UiErrorKey.EDITOR_EXECUTE_SQL_PREFIX to Res.string.error_execute_sql_prefix
)

/** Tracks chat and admin error resources (`Map<UiErrorKey, StringResource>`) for `UiMessageStrings`. */
private val CHAT_AND_ADMIN_ERROR_RESOURCES: Map<UiErrorKey, StringResource> = mapOf(
    UiErrorKey.RECORD_VOTE to Res.string.error_record_vote,
    UiErrorKey.CHAT_STREAM_NETWORK_ERROR to Res.string.chat_stream_network_error,
    UiErrorKey.CHAT_STREAM_HTTP_ERROR to Res.string.chat_stream_http_error,
    UiErrorKey.CHAT_STREAM_FAILED to Res.string.chat_stream_failed,
    UiErrorKey.CHAT_REFRESH_MODELS_FAILED to Res.string.chat_refresh_models_failed,
    UiErrorKey.CHAT_LOAD_CONVERSATIONS_PREFIX to Res.string.chat_load_conversations_prefix,
    UiErrorKey.CHAT_LOAD_MESSAGES_PREFIX to Res.string.chat_load_messages_prefix,
    UiErrorKey.CHAT_DELETE_CONVERSATION_PREFIX to Res.string.chat_delete_conversation_prefix,
    UiErrorKey.CHAT_SEND_MESSAGE_PREFIX to Res.string.chat_send_message_prefix,
    UiErrorKey.ADMIN_LOAD_SETTINGS_PREFIX to Res.string.admin_load_settings_prefix,
    UiErrorKey.ADMIN_SAVE_SETTINGS_SUCCESS to Res.string.admin_save_settings_success,
    UiErrorKey.ADMIN_SAVE_SETTINGS_PREFIX to Res.string.admin_save_settings_prefix,
    UiErrorKey.LOAD_USERS to Res.string.error_load_users,
    UiErrorKey.UPDATE_USER_ROLE to Res.string.error_update_role,
    UiErrorKey.TOGGLE_USER_STATUS to Res.string.error_toggle_user_status
)

/** Tracks analytics and ml error resources (`Map<UiErrorKey, StringResource>`) for `UiMessageStrings`. */
private val ANALYTICS_AND_ML_ERROR_RESOURCES: Map<UiErrorKey, StringResource> = mapOf(
    UiErrorKey.LOAD_ANALYTICS to Res.string.error_load_analytics,
    UiErrorKey.LOAD_BENCHMARKS to Res.string.error_load_benchmarks,
    UiErrorKey.LOAD_ALERT_RULES to Res.string.error_load_alert_rules,
    UiErrorKey.DELETE_ALERT_RULE to Res.string.error_delete_alert_rule,
    UiErrorKey.CREATE_ALERT_RULE to Res.string.error_create_alert_rule,
    UiErrorKey.UPDATE_ALERT_RULE to Res.string.error_update_alert_rule,
    UiErrorKey.ALERT_RULE_UNIT_REQUIRED to Res.string.alert_rule_unit_required,
    UiErrorKey.ALERT_RULE_THRESHOLD_RANGE to Res.string.alert_rule_threshold_range,
    UiErrorKey.OPTIMIZATION_FAILED to Res.string.optimization_failed,
    UiErrorKey.QUICK_ACTION_FAILED to Res.string.quick_action_failed,
    UiErrorKey.SURVEY_SUBMISSION_FAILED to Res.string.survey_submission_failed,
    UiErrorKey.LITERT_HOT_LOAD_FAILED to Res.string.litert_hot_load_failed,
    UiErrorKey.LITERT_MODEL_NOT_FOUND to Res.string.litert_model_not_found,
    UiErrorKey.LITERT_CHECKSUM_INVALID to Res.string.litert_checksum_invalid,
    UiErrorKey.LITERT_CHECKSUM_MISMATCH to Res.string.litert_checksum_mismatch,
    UiErrorKey.LITERT_DESCRIPTOR_INVALID to Res.string.litert_descriptor_invalid
)

/** Internal state field managed within `UiMessageStrings`. */
private val UI_ERROR_KEY_RESOURCES: Map<UiErrorKey, StringResource> =
    CORE_AND_AUTH_ERROR_RESOURCES +
        DASHBOARD_AND_EDITOR_ERROR_RESOURCES +
        CHAT_AND_ADMIN_ERROR_RESOURCES +
        ANALYTICS_AND_ML_ERROR_RESOURCES

/**
 * Maps every [UiErrorKey] constant to its generated Compose Multiplatform [StringResource].
 *
 * @return Corresponding [StringResource] in `Res.string.*`.
 */
fun UiErrorKey.toStringResource(): StringResource =
    UI_ERROR_KEY_RESOURCES.getValue(this)

/**
 * Formats a resolved base localized string for a [UiMessage] without requiring a Compose runtime
 * or vararg array spread allocations.
 *
 * @param resolvedBase Localized string retrieved from Compose resources.
 * @param message Target [UiMessage] instance.
 * @return Formatted localized user-facing string.
 */
fun formatResolvedUiMessage(resolvedBase: String, message: UiMessage): String =
    when (message) {
        is UiMessage.Resource ->
            message.args.foldIndexed(resolvedBase) { idx, acc, arg ->
                acc.replace("%${idx + 1}\$s", arg)
            }
        is UiMessage.ServerDetail -> {
            val cleanPrefix = resolvedBase.trimEnd().removeSuffix(":").trimEnd()
            "$cleanPrefix: ${message.detail}"
        }
    }

/**
 * Resolves a [UiMessage] into a localized user-facing string within a `@Composable` context
 * using `stringResource(...)`.
 *
 * @return Localized message string for the active user locale (`en`, `es`, or `fr`).
 */
@Composable
fun UiMessage.asComposeString(): String =
    formatResolvedUiMessage(stringResource(key.toStringResource()), this)

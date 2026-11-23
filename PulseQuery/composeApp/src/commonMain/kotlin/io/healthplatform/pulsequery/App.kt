/**
 * Root application navigation routes and Compose entry point for PulseQuery.
 */
package io.healthplatform.pulsequery

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.healthplatform.pulsequery.di.LocalAppDependencies
import io.healthplatform.pulsequery.ui.components.BackendOfflineBanner
import io.healthplatform.pulsequery.ui.screens.AdminScreen
import io.healthplatform.pulsequery.ui.screens.AlertRulesScreen
import io.healthplatform.pulsequery.ui.screens.AnalyticsScreen
import io.healthplatform.pulsequery.ui.screens.BenchmarksScreen
import io.healthplatform.pulsequery.ui.screens.ChatScreen
import io.healthplatform.pulsequery.ui.screens.DashboardScreen
import io.healthplatform.pulsequery.ui.screens.EditorScreen
import io.healthplatform.pulsequery.ui.screens.LoginScreen
import io.healthplatform.pulsequery.ui.screens.OptimizationScreen
import io.healthplatform.pulsequery.ui.screens.RegisterScreen
import io.healthplatform.pulsequery.ui.screens.admin.UserManagementScreen
import io.healthplatform.pulsequery.ui.screens.wizard.WizardScreen
import io.healthplatform.pulsequery.ui.theme.PulseQueryTheme
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.nav_admin
import pulsequery.composeapp.generated.resources.nav_analytics
import pulsequery.composeapp.generated.resources.nav_chat
import pulsequery.composeapp.generated.resources.nav_dashboard
import pulsequery.composeapp.generated.resources.nav_editor
import pulsequery.composeapp.generated.resources.nav_optimization

/**
 * Strongly typed navigation routes for the PulseQuery Compose Multiplatform navigation graph.
 *
 * @property route Route pattern string registered in the `NavHost`.
 * @property showBottomBar Whether the primary bottom navigation bar should be displayed on this route.
 */
enum class AppRoute(
    val route: String,
    val showBottomBar: Boolean
) {
    /** Login authentication screen route. */
    LOGIN("login", false),

    /** New user registration screen route. */
    REGISTER("register", false),

    /** Primary hospital command center dashboard screen route. */
    DASHBOARD("dashboard", true),

    /** Parameterized widget creation wizard route for a specific dashboard. */
    WIZARD_WITH_DASHBOARD("wizard/{dashboardId}", false),

    /** Standalone widget creation wizard route. */
    WIZARD("wizard", false),

    /** Conversational AI assistant screen route. */
    CHAT("chat", true),

    /** LLM Arena analytics screen route. */
    ANALYTICS("analytics", true),

    /** Clinical bed occupancy alert rules screen route. */
    ALERT_RULES("alert_rules", true),

    /** Ad-hoc SQL editor screen route. */
    EDITOR("editor", true),

    /** LLM + JAX + MPAX Hospital Operations Optimization screen route. */
    OPTIMIZATION("optimization", true),

    /** Optimization screen route pre-populated with a benchmark prompt. */
    OPTIMIZATION_WITH_PROMPT("optimization?prompt={prompt}", true),

    /** Text-to-SQL and Hospital Optimization benchmark suite screen route. */
    BENCHMARKS("benchmarks", true),

    /** System administration configuration screen route. */
    ADMIN("admin", true),

    /** Privileged user directory and role management screen route. */
    ADMIN_USERS("admin/users", true),

    /** Passive 10-foot TV wallboard dashboard route. */
    TV_DASHBOARD("tv/dashboard", false),

    /** Compact smartwatch companion census route. */
    WEAR_CENSUS("wear/census", false);

    /**
     * Companion utilities for resolving and formatting [AppRoute] destination strings.
     */
    companion object {
        /**
         * Resolves an [AppRoute] matching a raw navigation destination route string.
         *
         * @param route Raw destination route string, or null.
         * @return Matching [AppRoute], or null if unrecognized.
         */
        fun fromRoute(route: String?): AppRoute? {
            if (route.isNullOrBlank()) return null
            return entries.firstOrNull { it.route == route }
        }

        /**
         * Determines whether the bottom navigation bar should be visible for [route].
         *
         * @param route Raw destination route string, or null.
         * @return `true` when the bottom navigation bar should be rendered.
         */
        fun shouldShowBottomBar(route: String?): Boolean {
            if (route == null) return true
            if (route.startsWith("wizard")) return false
            return fromRoute(route)?.showBottomBar ?: true
        }

        /**
         * Formats the wizard navigation destination path for a specific [dashboardId].
         *
         * @param dashboardId Target dashboard UUID string.
         * @return Formatted navigation path string.
         */
        fun wizardRoute(dashboardId: String): String =
            if (dashboardId.isBlank()) WIZARD.route else "wizard/$dashboardId"

        /**
         * Formats the Hospital Optimization navigation destination path with an optional [prompt].
         *
         * @param prompt Optional scenario prompt string.
         * @return Formatted navigation path string.
         */
        fun optimizationRoute(prompt: String): String =
            if (prompt.isBlank()) OPTIMIZATION.route else "optimization?prompt=$prompt"
    }
}

/**
 * Navigates to [targetRoute] while popping [popRoute] inclusively off the back stack.
 *
 * @param navController Active [NavHostController].
 * @param targetRoute Destination route string.
 * @param popRoute Route to pop inclusively.
 */
internal fun navigateAndPopInclusive(
    navController: NavHostController,
    targetRoute: String,
    popRoute: String
) {
    navController.navigate(targetRoute) {
        popUpTo(popRoute) { inclusive = true }
    }
}
/**
 * Checks whether [currentDestination] or any of its parent hierarchy nodes matches [route].
 *
 * @param currentDestination Active [NavDestination] or null.
 * @param route Target route string.
 * @return True if [route] is selected in the current hierarchy.
 */
internal fun isNavDestinationInRoute(currentDestination: NavDestination?, route: String): Boolean {
    val dest = currentDestination ?: return false
    return dest.hierarchy.any { it.route == route }
}

/**
 * Resolves the initial navigation destination route from an explicit override or active bearer token.
 *
 * @param explicitStartDestination Explicit destination route override, or `null` to infer from session state.
 * @param currentToken Restored or active JWT bearer token, or `null` when unauthenticated.
 * @return [explicitStartDestination] when provided, [AppRoute.DASHBOARD] route when [currentToken] is non-blank,
 *   or [AppRoute.LOGIN] route otherwise.
 */
internal fun resolveStartDestination(
    explicitStartDestination: String?,
    currentToken: String?
): String = explicitStartDestination
    ?: if (!currentToken.isNullOrBlank()) AppRoute.DASHBOARD.route else AppRoute.LOGIN.route

/**
 * Root Compose entry point handling Theme injection, [LocalAppDependencies] composition provisioning, and Jetpack Navigation routing.
 *
 * @param startDestination Optional explicit initial navigation destination route (inferred from session token when `null`).
 * @param externalNavController Optional externally-managed [NavHostController] for navigation testing.
 */
@Composable
fun App(
    startDestination: String? = null,
    externalNavController: NavHostController? = null
) {
    val dependencies = LocalAppDependencies.current
    val initialRoute = resolveStartDestination(startDestination, dependencies.currentToken)
    CompositionLocalProvider(LocalAppDependencies provides dependencies) {
        PulseQueryTheme {
            val navController = externalNavController ?: rememberNavController()
            val isOnline by dependencies.networkHealthRepository.isOnline.collectAsState()
            val isChecking by dependencies.networkHealthRepository.isChecking.collectAsState()

            LaunchedEffect(dependencies) {
                dependencies.networkHealthRepository.checkHealth()
            }

            Scaffold(
                topBar = {
                    if (!isOnline) {
                        BackendOfflineBanner(
                            onRetry = { dependencies.networkHealthRepository.refreshHealth() },
                            isRetrying = isChecking
                        )
                    }
                },
                bottomBar = {
                    AppBottomNavigationBar(navController = navController)
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = initialRoute,
                    modifier = Modifier.padding(innerPadding).imePadding().fillMaxSize()
                ) {
                    composable(AppRoute.LOGIN.route) {
                        LoginScreen(
                            onLoginSuccess = {
                                navigateAndPopInclusive(navController, AppRoute.DASHBOARD.route, AppRoute.LOGIN.route)
                            },
                            onNavigateToRegister = { navController.navigate(AppRoute.REGISTER.route) }
                        )
                    }
                    composable(AppRoute.REGISTER.route) {
                        RegisterScreen(
                            onRegisterSuccess = {
                                navigateAndPopInclusive(navController, AppRoute.LOGIN.route, AppRoute.REGISTER.route)
                            },
                            onNavigateToLogin = { navController.popBackStack() }
                        )
                    }
                    composable(AppRoute.DASHBOARD.route) {
                        DashboardScreen(onAddWidget = { navController.navigate(AppRoute.wizardRoute(it)) })
                    }
                    composable(AppRoute.WIZARD_WITH_DASHBOARD.route) { backStackEntry ->
                        val dashboardId = backStackEntry.savedStateHandle.get<String>("dashboardId").orEmpty()
                        WizardScreen(
                            dashboardId = dashboardId,
                            onComplete = { navController.popBackStack() },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(AppRoute.WIZARD.route) {
                        WizardScreen(
                            dashboardId = "",
                            onComplete = { navController.popBackStack() },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(AppRoute.CHAT.route) { ChatScreen(conversationId = null) }
                    composable(AppRoute.ANALYTICS.route) {
                        AnalyticsScreen(onNavigateToAlertRules = { navController.navigate(AppRoute.ALERT_RULES.route) })
                    }
                    composable(AppRoute.ALERT_RULES.route) { AlertRulesScreen() }
                    composable(AppRoute.EDITOR.route) { EditorScreen() }
                    composable(AppRoute.OPTIMIZATION.route) { OptimizationScreen() }
                    composable(AppRoute.OPTIMIZATION_WITH_PROMPT.route) { backStackEntry ->
                        OptimizationScreen(initialPrompt = backStackEntry.savedStateHandle.get<String>("prompt"))
                    }
                    composable(AppRoute.BENCHMARKS.route) {
                        BenchmarksScreen(onSimulateMpax = { navController.navigate(AppRoute.optimizationRoute(it)) })
                    }
                    composable(AppRoute.ADMIN.route) {
                        AdminScreen(onNavigateToUserManagement = { navController.navigate(AppRoute.ADMIN_USERS.route) })
                    }
                    composable(AppRoute.ADMIN_USERS.route) {
                        UserManagementScreen(onNavigateBack = { navController.popBackStack() })
                    }
                    composable(AppRoute.TV_DASHBOARD.route) {
                        io.healthplatform.pulsequery.ui.screens.tv.TvDashboardScreen(onExit = { navController.popBackStack() })
                    }
                    composable(AppRoute.WEAR_CENSUS.route) {
                        io.healthplatform.pulsequery.ui.screens.wear.WearCensusScreen(onExit = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}

/**
 * Renders the primary bottom navigation bar with localized resource labels when the active route displays top-level tabs.
 *
 * @param navController Active [NavHostController] managing tab navigation.
 */
@Composable
private fun AppBottomNavigationBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    if (!AppRoute.shouldShowBottomBar(currentDestination?.route)) return

    val items = listOf(
        Triple(AppRoute.DASHBOARD.route, stringResource(Res.string.nav_dashboard), Icons.Filled.Dashboard),
        Triple(AppRoute.CHAT.route, stringResource(Res.string.nav_chat), Icons.AutoMirrored.Filled.Chat),
        Triple(AppRoute.ANALYTICS.route, stringResource(Res.string.nav_analytics), Icons.Filled.Analytics),
        Triple(AppRoute.EDITOR.route, stringResource(Res.string.nav_editor), Icons.Filled.Edit),
        Triple(AppRoute.OPTIMIZATION.route, stringResource(Res.string.nav_optimization), Icons.Filled.Science),
        Triple(AppRoute.ADMIN.route, stringResource(Res.string.nav_admin), Icons.Filled.Settings)
    )
    NavigationBar {
        items.forEach { (route, labelText, icon) ->
            NavigationBarItem(
                icon = { Icon(icon, contentDescription = null) },
                label = { Text(labelText) },
                selected = isNavDestinationInRoute(currentDestination, route),
                onClick = {
                    navController.navigate(route) {
                        popUpTo(AppRoute.DASHBOARD.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

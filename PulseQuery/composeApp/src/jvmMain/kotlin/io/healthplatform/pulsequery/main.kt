/**
 * JVM Desktop application entry point module for PulseQuery.
 */
package io.healthplatform.pulsequery

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.healthplatform.pulsequery.database.DatabaseDriverFactory
import io.healthplatform.pulsequery.database.JvmDatabaseDriverFactory
import io.healthplatform.pulsequery.di.AppContainer
import org.jetbrains.compose.resources.stringResource
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.app_window_title
import java.awt.GraphicsEnvironment

/**
 * Initializes persistent SQLite storage for the JVM Desktop application via [AppContainer.initDatabase].
 *
 * @param driverFactory Factory creating the desktop SQLDelight JDBC driver.
 */
fun initializeDesktopApplication(
    driverFactory: DatabaseDriverFactory = JvmDatabaseDriverFactory()
) {
    AppContainer.initDatabase(driverFactory).let {}
}

/**
 * Determines whether the current JVM process is running in a headless test or server environment.
 *
 * @param headlessProperty Value of the `pulsequery.headless.test` system property.
 * @param awtHeadless Whether `GraphicsEnvironment.isHeadless()` is true.
 * @return `true` when window creation should be skipped.
 */
internal fun isHeadlessDesktopEnvironment(
    headlessProperty: String? = System.getProperty("pulsequery.headless.test"),
    awtHeadless: Boolean = GraphicsEnvironment.isHeadless()
): Boolean = headlessProperty == "true" || awtHeadless

/**
 * Holds the localized root Compose Desktop [Window] host content so it is directly testable
 * offscreen (`windowVisible = false`) without excluding any desktop code from Kover coverage.
 */
internal object DesktopWindowHost {
    /** Controls whether the desktop AWT frame is shown visibly (`false` during offscreen automated tests). */
    var windowVisible: Boolean = true

    /** Compose [ApplicationScope] window composition hosting the localized [App] root. */
    val content: @Composable ApplicationScope.() -> Unit = {
        Window(
            onCloseRequest = ::exitApplication,
            visible = windowVisible,
            title = stringResource(Res.string.app_window_title)
        ) {
            App()
        }
    }
}

/**
 * Initializes SQLite storage and launches the desktop window when not running in headless mode.
 *
 * @param headless Whether the current environment is headless.
 * @param driverFactory SQLDelight driver factory used to initialize [AppContainer].
 * @param windowLauncher Desktop window launcher delegate (defaults to Compose [application]).
 */
internal fun launchDesktopApplication(
    headless: Boolean = isHeadlessDesktopEnvironment(),
    driverFactory: DatabaseDriverFactory = JvmDatabaseDriverFactory(),
    windowLauncher: (Boolean, @Composable ApplicationScope.() -> Unit) -> Unit = ::application
) {
    initializeDesktopApplication(driverFactory)
    if (!headless) {
        windowLauncher(false, DesktopWindowHost.content)
    }
}

/**
 * Launches the desktop window hosting the root [App] composable and initializes SQLite storage.
 */
fun main() {
    launchDesktopApplication()
}

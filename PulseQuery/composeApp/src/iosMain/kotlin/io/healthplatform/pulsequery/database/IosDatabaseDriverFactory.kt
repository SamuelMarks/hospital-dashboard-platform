/**
 * iOS / Darwin SQLDelight native database driver factory implementation module with Keychain-backed
 * data protection (`NSFileProtectionCompleteUntilFirstUserAuthentication`).
 */
package io.healthplatform.pulsequery.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import io.healthplatform.pulsequery.core.result.flatMap
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileProtectionCompleteUntilFirstUserAuthentication
import platform.Foundation.NSFileProtectionKey
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask

/**
 * iOS / Darwin implementation of [DatabaseDriverFactory] provisioning Keychain master keys
 * and iOS Data Protection attributes (`NSFileProtectionCompleteUntilFirstUserAuthentication`)
 * alongside [NativeSqliteDriver].
 */
class IosDatabaseDriverFactory : DatabaseDriverFactory {
    /**
     * Safely creates and configures the native Darwin SQLite driver wrapped in [Result].
     *
     * @return [Result] containing initialized [SqlDriver] backed by Native SQLite,
     *   or [io.healthplatform.pulsequery.core.error.PulseQueryError].
     */
    @OptIn(ExperimentalForeignApi::class)
    override fun createDriverResult(): Result<SqlDriver> =
        getPlatformVault().getOrCreateMasterKeyResult().flatMap {
            runCatchingPulse {
                val fm = NSFileManager.defaultManager
                val appSupportUrl = fm.URLsForDirectory(
                    NSApplicationSupportDirectory,
                    NSUserDomainMask
                ).firstOrNull() as? NSURL
                val dbDirPath = appSupportUrl?.path?.let { "$it/databases" }
                if (dbDirPath != null) {
                    val attrs = mapOf<Any?, Any?>(
                        NSFileProtectionKey to NSFileProtectionCompleteUntilFirstUserAuthentication
                    )
                    fm.createDirectoryAtPath(
                        path = dbDirPath,
                        withIntermediateDirectories = true,
                        attributes = attrs,
                        error = null
                    )
                }
                NativeSqliteDriver(PulseQueryDatabase.Schema, "pulsequery.db")
            }
        }
}

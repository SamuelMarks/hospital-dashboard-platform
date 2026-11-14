/**
 * Android SQLDelight database driver factory implementation module with SQLCipher encryption.
 */
package io.healthplatform.pulsequery.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import io.healthplatform.pulsequery.core.error.PulseQueryError
import io.healthplatform.pulsequery.core.result.flatMap
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory

/**
 * Loads native SQLCipher JNI binaries and constructs an encrypted [AndroidSqliteDriver] backed by
 * [SupportFactory], converting missing-JNI [LinkageError] or initialization exceptions into a
 * typed [PulseQueryError.Storage] failure.
 *
 * @param context Android application context.
 * @param passphrase 32-byte master encryption key.
 * @param loader Native library loader function.
 * @return [Result] wrapping the encrypted [SqlDriver] or [PulseQueryError.Storage].
 */
internal fun openSqlCipherDriverResult(
    context: Context,
    passphrase: ByteArray,
    loader: (Context) -> Unit = { SQLiteDatabase.loadLibs(it) }
): Result<SqlDriver> =
    try {
        loader(context)
        val factory = SupportFactory(passphrase.copyOf())
        Result.success(
            AndroidSqliteDriver(
                schema = PulseQueryDatabase.Schema,
                context = context,
                name = "pulsequery.db",
                factory = factory
            )
        )
    } catch (err: LinkageError) {
        Result.failure(PulseQueryError.Storage.WriteFailure("sqlcipher", "jniLibs", err))
    }

/**
 * Android implementation of [DatabaseDriverFactory] using [AndroidSqliteDriver] encrypted with
 * SQLCipher [SupportFactory] when native SQLCipher libraries are available on device.
 *
 * @property context Android context used for SQLite database creation and file access.
 * @property sqlCipherOpener Strategy opening a SQLCipher-backed [SqlDriver] with a 32-byte passphrase.
 */
class AndroidDatabaseDriverFactory(
    private val context: Context,
    private val sqlCipherOpener: (Context, ByteArray) -> Result<SqlDriver> = { ctx, pass ->
        openSqlCipherDriverResult(ctx, pass)
    }
) : DatabaseDriverFactory {
    /**
     * Safely creates and configures the encrypted Android SQLite driver wrapped in [Result].
     *
     * @return [Result] containing initialized [SqlDriver] backed by SQLCipher / Android SQLite,
     *   or [PulseQueryError].
     */
    override fun createDriverResult(): Result<SqlDriver> =
        getPlatformVault().getOrCreateMasterKeyResult().flatMap { passphrase ->
            sqlCipherOpener(context, passphrase).fold(
                onSuccess = { Result.success(it) },
                onFailure = {
                    runCatchingPulse {
                        AndroidSqliteDriver(PulseQueryDatabase.Schema, context, "pulsequery.db")
                    }
                }
            )
        }
}

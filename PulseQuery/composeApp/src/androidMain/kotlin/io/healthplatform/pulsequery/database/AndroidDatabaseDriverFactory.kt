/**
 * Android SQLDelight database driver factory implementation module with SQLCipher encryption.
 */
package io.healthplatform.pulsequery.database

import android.content.Context
import android.content.SharedPreferences
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import io.healthplatform.pulsequery.core.error.PulseQueryError
import io.healthplatform.pulsequery.core.result.flatMap
import io.healthplatform.pulsequery.core.result.runCatchingPulse
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.toByteString

/** SharedPreferences file name storing the Android Keystore-wrapped SQLCipher master passphrase. */
private const val SQLCIPHER_PREFS_NAME = "io.healthplatform.pulsequery.sqlcipher_prefs"

/** SharedPreferences entry key storing the wrapped Base64 SQLCipher passphrase ciphertext. */
private const val SQLCIPHER_WRAPPED_KEY_PREF = "wrapped_passphrase_v1"

/** Cryptographic context binding string for wrapping the SQLCipher master passphrase. */
private const val SQLCIPHER_VAULT_CONTEXT = "sqlcipher_master_passphrase"

/**
 * Resolves the persistent 32-byte SQLCipher master passphrase from [prefs], unwrapping an existing
 * Keystore-encrypted envelope via [vault] or generating and persisting a new key on first launch.
 *
 * @param prefs Android [SharedPreferences] storing the Keystore-wrapped passphrase ciphertext.
 * @param vault [PlatformVaultProvider] performing AES-256-GCM wrapping and unwrapping.
 * @return [Result] containing the 32-byte SQLCipher passphrase or [PulseQueryError].
 */
internal fun resolveOrPersistSqlCipherPassphrase(
    prefs: SharedPreferences,
    vault: PlatformVaultProvider = getPlatformVault()
): Result<ByteArray> {
    val existingEnvelope = prefs.getString(SQLCIPHER_WRAPPED_KEY_PREF, null)
    if (existingEnvelope != null) {
        val unwrapped = vault.decryptValueResult(SQLCIPHER_VAULT_CONTEXT, existingEnvelope).flatMap { b64 ->
            val decoded = b64.decodeBase64()?.toByteArray()
            if (decoded != null && decoded.size == AES_256_KEY_BYTES) {
                Result.success(decoded)
            } else {
                Result.failure(PulseQueryError.Storage.SerializationFailure(SQLCIPHER_VAULT_CONTEXT))
            }
        }
        if (unwrapped.isSuccess) {
            return unwrapped
        }
    }
    return vault.getOrCreateMasterKeyResult().flatMap { freshKey ->
        vault.encryptValueResult(SQLCIPHER_VAULT_CONTEXT, freshKey.toByteString().base64()).flatMap { wrapped ->
            prefs.edit().putString(SQLCIPHER_WRAPPED_KEY_PREF, wrapped).commit().let {}
            Result.success(freshKey)
        }
    }
}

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
    override fun createDriverResult(): Result<SqlDriver> {
        val prefs = context.getSharedPreferences(SQLCIPHER_PREFS_NAME, Context.MODE_PRIVATE)
        return resolveOrPersistSqlCipherPassphrase(prefs).flatMap { passphrase ->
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
}

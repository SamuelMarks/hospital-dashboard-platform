/**
 * Encrypted Key-Value Storage module for Pulse Query configuration and JWT session tokens.
 */
package io.healthplatform.pulsequery.database

import io.healthplatform.pulsequery.core.result.flatMap
import io.healthplatform.pulsequery.core.result.runCatchingPulse

/**
 * Provides pure [Result]-returning encrypted key-value storage backed by [PlatformVaultProvider]
 * and SQLDelight (`pulsequery.db`), with encrypted in-memory fallback when SQLite is uninitialized.
 *
 * @property database Optional SQLDelight database connection instance.
 * @property vault Cryptographic [PlatformVaultProvider] encrypting values at rest.
 */
open class KeyValueStorage(
    private val database: PulseQueryDatabase? = null,
    private val vault: PlatformVaultProvider = getPlatformVault()
) {
    /** In-memory mutable lookup table storing memory storage. */
    private val memoryStorage: MutableMap<String, String> = mutableMapOf()

    /**
     * Encrypts and persists [value] for [key] wrapped in a [Result].
     *
     * @param key Unique key to associate with the value.
     * @param value Plaintext string value (such as JWT access/refresh token) to encrypt and persist.
     * @return [Result] containing [Unit] on success or [io.healthplatform.pulsequery.core.error.PulseQueryError] on failure.
     */
    open fun saveResult(key: String, value: String): Result<Unit> =
        vault.encryptValueResult(key, value).flatMap { encrypted ->
            runCatchingPulse {
                val db = database
                if (db != null) {
                    db.appDatabaseQueries.insertConfig(key, encrypted)
                } else {
                    memoryStorage[key] = encrypted
                }
                Unit
            }
        }

    /**
     * Retrieves and decrypts the string value associated with [key] wrapped in a [Result].
     *
     * @param key Key to look up.
     * @return [Result] containing decrypted string value (or null when absent),
     *   or [io.healthplatform.pulsequery.core.error.PulseQueryError] on failure.
     */
    open fun getResult(key: String): Result<String?> =
        runCatchingPulse {
            val db = database
            if (db != null) {
                db.appDatabaseQueries.getConfig(key).executeAsOneOrNull()
            } else {
                memoryStorage[key]
            }
        }.flatMap { stored ->
            if (stored == null) {
                Result.success(null)
            } else {
                vault.decryptValueResult(key, stored)
            }
        }

    /**
     * Safely removes [key] and its encrypted value from storage wrapped in a [Result].
     *
     * @param key Key to delete.
     * @return [Result] containing [Unit] on success or [io.healthplatform.pulsequery.core.error.PulseQueryError] on failure.
     */
    open fun removeResult(key: String): Result<Unit> =
        runCatchingPulse {
            val db = database
            if (db != null) {
                db.appDatabaseQueries.clearConfig(key)
            } else {
                memoryStorage.remove(key)
                Unit
            }
        }
}

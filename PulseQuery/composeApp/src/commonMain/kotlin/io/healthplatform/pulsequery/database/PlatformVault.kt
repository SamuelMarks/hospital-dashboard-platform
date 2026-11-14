/**
 * Cross-platform cryptographic vault abstraction (`PlatformVaultProvider` + `getPlatformVault()`)
 * backed by platform-native secure enclaves (Android Keystore, iOS Keychain
 * `kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly`, JVM OS preferences + AES-256-GCM,
 * and Web authenticated envelope storage).
 */
package io.healthplatform.pulsequery.database

/**
 * Contract for platform-native cryptographic vaults providing `Result`-based encryption,
 * decryption, and SQLCipher / SQLite database passphrase management without throwing exceptions.
 */
interface PlatformVaultProvider {
    /**
     * Retrieves or generates the 256-bit platform-protected master key for database and token encryption.
     *
     * @return [Result] containing the 32-byte master key.
     */
    fun getOrCreateMasterKeyResult(): Result<ByteArray>

    /**
     * Encrypts [plaintext] bound to [contextKey] using platform-native authenticated encryption.
     *
     * @param contextKey Logical key/domain context identifier.
     * @param plaintext Sensitive plaintext string (e.g., JWT token or cached clinical JSON).
     * @return [Result] containing authenticated ciphertext string.
     */
    fun encryptValueResult(contextKey: String, plaintext: String): Result<String>

    /**
     * Verifies and decrypts [ciphertext] bound to [contextKey].
     *
     * @param contextKey Logical key/domain context identifier.
     * @param ciphertext Authenticated ciphertext string previously produced by [encryptValueResult].
     * @return [Result] containing decrypted plaintext string.
     */
    fun decryptValueResult(contextKey: String, ciphertext: String): Result<String>
}

/**
 * Returns the singleton [PlatformVaultProvider] for the active compilation target.
 *
 * @return Active [PlatformVaultProvider].
 */
expect fun getPlatformVault(): PlatformVaultProvider

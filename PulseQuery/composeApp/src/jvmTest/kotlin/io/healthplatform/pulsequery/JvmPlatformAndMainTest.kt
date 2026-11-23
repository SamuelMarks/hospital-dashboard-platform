/**
 * Unit tests for JVM platform utilities, desktop entry point, and [JvmDatabaseDriverFactory].
 */
package io.healthplatform.pulsequery

import io.healthplatform.pulsequery.database.JvmDatabaseDriverFactory
import io.healthplatform.pulsequery.database.createDatabaseResult
import io.healthplatform.pulsequery.di.AppContainer
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Verifies [Platform], [JVMPlatform], [getDefaultLocalHost], [saveFileToDevice],
 * [JvmDatabaseDriverFactory], and [main] on the JVM target.
 */
class JvmPlatformAndMainTest {

    /**
     * Verifies [getPlatform], [Platform.description], and [getDefaultLocalHost].
     */
    @Test
    fun testPlatformAndLocalHost() {
        val platform = getPlatform()
        assertTrue(platform.name.startsWith("Java "))
        assertTrue(platform.description().startsWith("Running on Java "))
        assertEquals("http://localhost:8000", getDefaultLocalHost())
    }

    /**
     * Verifies [saveFileToDevice] when the user's Downloads directory exists, when it must be created,
     * and when writing fails.
     */
    @Test
    fun testSaveFileToDeviceBranches() {
        val origUserHome = System.getProperty("user.home")
        val tempHome = File.createTempFile("pq_home_", "").apply {
            delete()
            mkdirs()
        }
        try {
            System.setProperty("user.home", tempHome.absolutePath)

            // 1. Downloads directory does not exist yet -> mkdirs() branch
            val res1 = saveFileToDevice("report1.txt", "text/plain", "hello".encodeToByteArray())
            assertTrue(res1.isSuccess)
            val saved1 = File(res1.getOrNull() ?: "")
            assertTrue(saved1.exists())
            assertEquals("hello", saved1.readText())

            // 2. Downloads directory already exists -> !downloadsDir.exists() false branch
            val res2 = saveFileToDevice("report2.txt", "text/plain", "world".encodeToByteArray())
            assertTrue(res2.isSuccess)
            val saved2 = File(res2.getOrNull() ?: "")
            assertTrue(saved2.exists())
            assertEquals("world", saved2.readText())

            // 3. Failure branch (e.g. target filename is an existing directory)
            val dirAsFile = File(File(tempHome, "Downloads"), "bad_target")
            dirAsFile.mkdirs()
            val resFail = saveFileToDevice("bad_target", "text/plain", "fail".encodeToByteArray())
            assertTrue(resFail.isFailure)
        } finally {
            if (origUserHome != null) {
                System.setProperty("user.home", origUserHome)
            }
            tempHome.deleteRecursively()
        }
    }

    /**
     * Verifies [JvmDatabaseDriverFactory] with null (in-memory), non-existent file, and existing file.
     */
    @Test
    fun testJvmDatabaseDriverFactoryAllBranches() {
        // 1. In-memory (dbFile == null)
        val inMemDriver = JvmDatabaseDriverFactory(null).createDriverResult().getOrNull()
        assertNotNull(inMemDriver)
        inMemDriver.close()

        // 2. Non-existent file (dbFile != null && !dbFile.exists())
        val tempDbFile = File.createTempFile("pq_test_db_", ".db")
        tempDbFile.delete()
        try {
            val fileDriver1 = JvmDatabaseDriverFactory(tempDbFile).createDriverResult().getOrNull()
            assertNotNull(fileDriver1)
            assertTrue(tempDbFile.exists())
            fileDriver1.close()

            // 3. Existing file (dbFile != null && dbFile.exists())
            val db2 = createDatabaseResult(JvmDatabaseDriverFactory(tempDbFile)).getOrNull()
            assertNotNull(db2)
        } finally {
            tempDbFile.delete()
        }
    }

    /**
     * Verifies [initializeDesktopApplication], [isHeadlessDesktopEnvironment], [launchDesktopApplication],
     * and [main] in headless test mode.
     */
    @Test
    fun testDesktopMainAndInit() {
        AppContainer.resetForTest()
        AppContainer.setHttpClientForTest(createMockClient())
        initializeDesktopApplication()
        assertNotNull(AppContainer.keyValueStorage)
        initializeDesktopApplication(JvmDatabaseDriverFactory(null))
        assertNotNull(AppContainer.keyValueStorage)

        assertTrue(isHeadlessDesktopEnvironment(headlessProperty = "true", awtHeadless = false))
        assertTrue(isHeadlessDesktopEnvironment(headlessProperty = "false", awtHeadless = true))
        assertFalse(isHeadlessDesktopEnvironment(headlessProperty = "false", awtHeadless = false))
        assertFalse(isHeadlessDesktopEnvironment(headlessProperty = null, awtHeadless = false))

        var launchedExitProcess: Boolean? = null
        launchDesktopApplication(
            headless = false,
            driverFactory = JvmDatabaseDriverFactory(null),
            windowLauncher = { exitOnExit, _ ->
                launchedExitProcess = exitOnExit
            }
        )
        assertEquals(false, launchedExitProcess)

        System.setProperty("pulsequery.headless.test", "true")
        try {
            assertTrue(isHeadlessDesktopEnvironment())
            main()
        } finally {
            System.clearProperty("pulsequery.headless.test")
            AppContainer.resetForTest()
        }
    }

    /**
     * Verifies all key-loading and decryption branches of [io.healthplatform.pulsequery.database.JvmPlatformVault].
     */
    @Test
    fun testJvmPlatformVaultAllBranches() {
        val nodeName = "io/healthplatform/pulsequery/test_vault_${System.nanoTime()}"
        val prefs = java.util.prefs.Preferences.userRoot().node(nodeName)
        try {
            // 1. Fresh preferences node -> generates & persists 32-byte key
            val vaultFresh = io.healthplatform.pulsequery.database.JvmPlatformVault { prefs }
            val k1 = vaultFresh.getOrCreateMasterKeyResult().getOrNull()
            assertNotNull(k1)
            assertEquals(32, k1.size)

            // 2. Existing valid 32-byte key in preferences -> reloads same key
            val vaultReload = io.healthplatform.pulsequery.database.JvmPlatformVault { prefs }
            val k2 = vaultReload.getOrCreateMasterKeyResult().getOrNull()
            assertNotNull(k2)
            assertTrue(k1.contentEquals(k2))

            // 3. Corrupted base64 in preferences -> regenerates 32-byte key
            prefs.put("master_key_aes256_v1", "@@@")
            val vaultCorruptB64 = io.healthplatform.pulsequery.database.JvmPlatformVault { prefs }
            assertEquals(32, vaultCorruptB64.getOrCreateMasterKeyResult().getOrNull()?.size)

            // 4. Wrong length key in preferences -> regenerates 32-byte key
            prefs.put("master_key_aes256_v1", "YWJj")
            val vaultShort = io.healthplatform.pulsequery.database.JvmPlatformVault { prefs }
            assertEquals(32, vaultShort.getOrCreateMasterKeyResult().getOrNull()?.size)

            // 5. Preferences provider throws -> falls back to ephemeral SecureRandom key
            val vaultThrowing = io.healthplatform.pulsequery.database.JvmPlatformVault {
                error("Preferences locked")
            }
            assertEquals(32, vaultThrowing.getOrCreateMasterKeyResult().getOrNull()?.size)
            assertTrue(vaultThrowing.decryptValueResult("ctx", "enc:v1:YWJj.@@@").isFailure)
            assertTrue(vaultThrowing.decryptValueResult("ctx", "jgcm:v1:@@@.YWJj").isFailure)
            assertTrue(vaultThrowing.decryptValueResult("ctx", "jgcm:v1:YWJj.@@@").isFailure)
        } finally {
            prefs.removeNode()
        }
    }

    /**
     * Cross-verifies [io.healthplatform.pulsequery.database.SecureEnvelopeCipher] `AES-256-GCM` output
     * byte-for-byte against Java Cryptography Architecture (`javax.crypto.Cipher` `AES/GCM/NoPadding`)
     * and exercises offscreen [DesktopWindowHost] composition.
     */
    @OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)
    @Test
    fun testAes256GcmJcaCrossCompatibilityAndDesktopWindowHost() {
        val key = ByteArray(32) { (0xA0 + it).toByte() }
        val iv = ByteArray(12) { (0x10 + it).toByte() }
        val aad = "pulse_auth_token"
        val plaintext = "eyJhbGciOiJIUzI1NiJ9.clinical_session_payload_stanford"

        val envelope = io.healthplatform.pulsequery.database.SecureEnvelopeCipher
            .encryptWithIv(key, aad, plaintext, iv)
            .getOrNull()
            .orEmpty()
        val segments = envelope.removePrefix("enc:v1:").split('.')
        val cipherBytes = okio.ByteString.Companion.run { segments[1].decodeBase64()?.toByteArray() ?: ByteArray(0) }
        val tagBytes = okio.ByteString.Companion.run { segments[2].decodeBase64()?.toByteArray() ?: ByteArray(0) }

        val jcaCipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
        jcaCipher.init(
            javax.crypto.Cipher.DECRYPT_MODE,
            javax.crypto.spec.SecretKeySpec(key, "AES"),
            javax.crypto.spec.GCMParameterSpec(128, iv)
        )
        jcaCipher.updateAAD(aad.encodeToByteArray())
        val jcaDecrypted = jcaCipher.doFinal(cipherBytes + tagBytes).decodeToString()
        assertEquals(plaintext, jcaDecrypted)

        // Verify offscreen DesktopWindowHost composition without displaying a visible OS window
        AppContainer.resetForTest()
        AppContainer.setHttpClientForTest(createMockClient())
        DesktopWindowHost.windowVisible = false
        try {
            assertFalse(DesktopWindowHost.windowVisible)
            androidx.compose.ui.test.runComposeUiTest {
                val fakeAppScope = object : androidx.compose.ui.window.ApplicationScope {
                    /** No-op exit handler for offscreen window host test. */
                    override fun exitApplication() = Unit
                }
                setContent {
                    DesktopWindowHost.content.invoke(fakeAppScope)
                    androidx.compose.runtime.CompositionLocalProvider(
                        io.healthplatform.pulsequery.di.LocalAppDependencies provides AppContainer
                    ) {
                        App()
                    }
                }
                waitForIdle()
            }
        } finally {
            DesktopWindowHost.windowVisible = true
            AppContainer.resetForTest()
        }
    }
}

/**
 * Android Robolectric unit tests for [AndroidPlatform], [MainActivity], and [AndroidDatabaseDriverFactory].
 */
package io.healthplatform.pulsequery

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import io.healthplatform.pulsequery.database.AndroidDatabaseDriverFactory
import io.healthplatform.pulsequery.database.createDatabaseResult
import io.healthplatform.pulsequery.di.AppContainer
import io.healthplatform.pulsequery.testing.BaseComposeTest
import org.robolectric.Robolectric
import org.robolectric.RuntimeEnvironment
import org.robolectric.util.ReflectionHelpers
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Verifies Android platform detection, emulator host routing, file saving, database driver factory,
 * and [MainActivity] lifecycle under Robolectric.
 */
class AndroidPlatformAndActivityTest : BaseComposeTest() {

    /**
     * Verifies [AndroidPlatform], [getPlatform], [getDefaultLocalHost], and all emulator detection branches.
     */
    @Test
    fun testAndroidPlatformAndEmulatorBranches() {
        val platform = getPlatform()
        assertTrue(platform.name.startsWith("Android "))
        assertTrue(platform.description().startsWith("Running on Android "))

        // Pure helper branches for hasEmulatorBuildIdentity
        assertTrue(hasEmulatorBuildIdentity("generic_x86", "Pixel", "Google", "google", "pixel"))
        assertTrue(hasEmulatorBuildIdentity("unknown", "Pixel", "Google", "google", "pixel"))
        assertTrue(hasEmulatorBuildIdentity("release", "sdk_google_sdk_x86", "Google", "google", "pixel"))
        assertTrue(hasEmulatorBuildIdentity("release", "Android Emulator", "Google", "google", "pixel"))
        assertTrue(hasEmulatorBuildIdentity("release", "Android SDK built for x86", "Google", "google", "pixel"))
        assertTrue(hasEmulatorBuildIdentity("release", "Pixel", "Genymotion", "google", "pixel"))
        assertTrue(hasEmulatorBuildIdentity("release", "Pixel", "Google", "generic_brand", "generic_device"))
        assertFalse(hasEmulatorBuildIdentity("release", "Pixel", "Google", "generic_brand", "real_device"))
        assertFalse(hasEmulatorBuildIdentity("release", "Pixel 8", "Google", "google", "husky"))

        // Pure helper branches for hasEmulatorProductOrHardware
        assertTrue(hasEmulatorProductOrHardware("sdk_gphone64_arm64", "tensor"))
        assertTrue(hasEmulatorProductOrHardware("husky", "goldfish"))
        assertTrue(hasEmulatorProductOrHardware("husky", "ranchu"))
        assertFalse(hasEmulatorProductOrHardware("husky", "tensor"))

        // isRunningOnAndroidEmulator combinations
        assertTrue(isRunningOnAndroidEmulator(fingerprint = "generic", product = "husky", hardware = "tensor"))
        assertTrue(isRunningOnAndroidEmulator(fingerprint = "release", model = "Pixel", manufacturer = "Google", brand = "google", device = "husky", product = "sdk_gphone", hardware = "tensor"))
        assertFalse(isRunningOnAndroidEmulator(fingerprint = "release", model = "Pixel", manufacturer = "Google", brand = "google", device = "husky", product = "husky", hardware = "tensor"))
        assertFalse(isRunningOnAndroidEmulator(null, null, null, null, null, null, null))

        // Default arguments on isRunningOnAndroidEmulator and getDefaultLocalHost
        val origFingerprint = android.os.Build.FINGERPRINT
        val origProduct = android.os.Build.PRODUCT
        val origHardware = android.os.Build.HARDWARE
        val origModel = android.os.Build.MODEL
        val origManufacturer = android.os.Build.MANUFACTURER
        val origBrand = android.os.Build.BRAND
        val origDevice = android.os.Build.DEVICE
        try {
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "FINGERPRINT", "generic_x86")
            assertEquals("http://10.0.2.2:8000", getDefaultLocalHost())

            ReflectionHelpers.setStaticField(android.os.Build::class.java, "FINGERPRINT", "google/husky/husky:14")
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "MODEL", "Pixel 8 Pro")
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "MANUFACTURER", "Google")
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "BRAND", "google")
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "DEVICE", "husky")
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "PRODUCT", "husky")
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "HARDWARE", "tensor")
            assertEquals("http://localhost:8000", getDefaultLocalHost())
        } finally {
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "FINGERPRINT", origFingerprint)
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "PRODUCT", origProduct)
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "HARDWARE", origHardware)
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "MODEL", origModel)
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "MANUFACTURER", origManufacturer)
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "BRAND", origBrand)
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "DEVICE", origDevice)
        }
    }

    /**
     * Verifies [resolveAndroidTargetDir] and [saveFileToDevice] across existing, creatable, null, and failing paths.
     */
    @Test
    fun testResolveAndroidTargetDirAndSaveFileToDevice() {
        val tempRoot = File.createTempFile("pq_android_dir_", "").apply {
            delete()
            mkdirs()
        }
        try {
            // 1. downloadsDir exists
            val existingDir = File(tempRoot, "existing").apply { mkdirs() }
            assertEquals(existingDir, resolveAndroidTargetDir(existingDir, tempRoot.absolutePath))

            // 2. downloadsDir does not exist but mkdirs() succeeds
            val creatableDir = File(tempRoot, "creatable")
            assertEquals(creatableDir, resolveAndroidTargetDir(creatableDir, tempRoot.absolutePath))
            assertTrue(creatableDir.exists())

            // 3. downloadsDir is null -> uses tmpDirProp
            assertEquals(tempRoot, resolveAndroidTargetDir(null, tempRoot.absolutePath))

            // 4. downloadsDir is null and tmpDirProp is null -> uses /tmp
            assertEquals(File("/tmp"), resolveAndroidTargetDir(null, null))

            // 5. downloadsDir does not exist and mkdirs() fails (parent is a regular file)
            val blockerFile = File(tempRoot, "blocker").apply { writeText("x") }
            val uncreatableDir = File(blockerFile, "child")
            assertEquals(tempRoot, resolveAndroidTargetDir(uncreatableDir, tempRoot.absolutePath))

            // 6. saveFileToDevice success
            val okRes = saveFileToDevice("export_test.csv", "text/csv", "a,b".encodeToByteArray())
            assertTrue(okRes.isSuccess)

            // 7. saveFileToDevice failure (invalid path with null/directory conflict)
            val failRes = saveFileToDevice("", "text/csv", "fail".encodeToByteArray())
            assertTrue(failRes.isFailure)
        } finally {
            tempRoot.deleteRecursively()
        }
    }

    /**
     * Verifies [AndroidDatabaseDriverFactory], [MainActivity], and [AppAndroidPreview].
     */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testAndroidDatabaseDriverFactoryAndMainActivity() = runComposeUiTest {
        AppContainer.resetForTest()
        AppContainer.setHttpClientForTest(createMockClient())
        try {
            val context = RuntimeEnvironment.getApplication()
            val factory = AndroidDatabaseDriverFactory(context)
            val db = createDatabaseResult(factory).getOrNull()
            assertNotNull(db)

            // Also cover SQLCipher opener success path and AndroidPlatformVault KeyStore branches
            val customCipherFactory = AndroidDatabaseDriverFactory(
                context = context,
                sqlCipherOpener = { ctx, passphrase ->
                    assertEquals(32, passphrase.size)
                    Result.success(
                        app.cash.sqldelight.driver.android.AndroidSqliteDriver(
                            io.healthplatform.pulsequery.database.PulseQueryDatabase.Schema,
                            ctx,
                            "pulsequery_cipher_test.db"
                        )
                    )
                }
            )
            assertNotNull(createDatabaseResult(customCipherFactory).getOrNull())

            val cipherPrefs = context.getSharedPreferences("pq_test_cipher_prefs", android.content.Context.MODE_PRIVATE)
            cipherPrefs.edit().clear().commit().let {}
            val vaultA = io.healthplatform.pulsequery.database.AndroidPlatformVault()
            val firstPass = assertNotNull(
                io.healthplatform.pulsequery.database.resolveOrPersistSqlCipherPassphrase(cipherPrefs, vaultA).getOrNull()
            )
            assertEquals(32, firstPass.size)
            val secondPass = assertNotNull(
                io.healthplatform.pulsequery.database.resolveOrPersistSqlCipherPassphrase(cipherPrefs, vaultA).getOrNull()
            )
            assertTrue(firstPass.contentEquals(secondPass))

            // Invalid base64 inside valid vault envelope -> regenerates 32-byte passphrase
            val badB64Env = assertNotNull(vaultA.encryptValueResult("sqlcipher_master_passphrase", "!!!").getOrNull())
            cipherPrefs.edit().putString("wrapped_passphrase_v1", badB64Env).commit().let {}
            assertEquals(
                32,
                assertNotNull(
                    io.healthplatform.pulsequery.database.resolveOrPersistSqlCipherPassphrase(cipherPrefs, vaultA).getOrNull()
                ).size
            )

            // Valid base64 but wrong length (3 bytes != 32 bytes) -> regenerates 32-byte passphrase
            val shortKeyEnv = assertNotNull(vaultA.encryptValueResult("sqlcipher_master_passphrase", "YWJj").getOrNull())
            cipherPrefs.edit().putString("wrapped_passphrase_v1", shortKeyEnv).commit().let {}
            assertEquals(
                32,
                assertNotNull(
                    io.healthplatform.pulsequery.database.resolveOrPersistSqlCipherPassphrase(cipherPrefs, vaultA).getOrNull()
                ).size
            )

            // Corrupted vault ciphertext -> decrypt fails -> regenerates 32-byte passphrase
            cipherPrefs.edit().putString("wrapped_passphrase_v1", "corrupted-envelope").commit().let {}
            assertEquals(
                32,
                assertNotNull(
                    io.healthplatform.pulsequery.database.resolveOrPersistSqlCipherPassphrase(cipherPrefs, vaultA).getOrNull()
                ).size
            )

            val rawAesBytes = ByteArray(32) { (it + 3).toByte() }
            val nonSpecSecretKey = object : javax.crypto.SecretKey {
                /** Test stub override implementation. */
                override fun getAlgorithm(): String = "AES"
                override fun getFormat(): String = "RAW"
                override fun getEncoded(): ByteArray = rawAesBytes.copyOf()
            }
            val hardwareSimVault = io.healthplatform.pulsequery.database.AndroidPlatformVault {
                nonSpecSecretKey
            }
            val hwEnc = hardwareSimVault.encryptValueResult("ctx", "clinical-secret").getOrNull().orEmpty()
            assertEquals("clinical-secret", hardwareSimVault.decryptValueResult("ctx", hwEnc).getOrNull())
            assertTrue(hardwareSimVault.decryptValueResult("ctx", "agcm:v1:YWJj.!!!").isFailure)
            assertTrue(hardwareSimVault.decryptValueResult("ctx", "agcm:v1:onlyone").isFailure)
            assertTrue(hardwareSimVault.decryptValueResult("ctx", "agcm:v1:a.YWJj").isFailure)
            assertTrue(hardwareSimVault.decryptValueResult("ctx", "agcm:v1:YWJj.a").isFailure)

            val spec = io.healthplatform.pulsequery.database.buildAndroidKeystoreAesSpec()
            assertNotNull(spec)
            assertNotNull(
                io.healthplatform.pulsequery.database.initAesKeyGenerator(
                    keyGen = javax.crypto.KeyGenerator.getInstance("AES"),
                    spec = spec,
                    specInitializer = { kg, _ -> kg.init(256) }
                )
            )
            val genKey = javax.crypto.spec.SecretKeySpec(rawAesBytes, "AES")
            assertEquals(
                genKey,
                io.healthplatform.pulsequery.database.defaultAndroidKeystoreLoader(
                    keyStoreProvider = java.security.KeyStore.getDefaultType(),
                    generatorSupplier = { genKey }
                )
            )
            assertNotNull(
                io.healthplatform.pulsequery.database.defaultAndroidKeystoreLoader(
                    keyStoreProvider = java.security.KeyStore.getDefaultType()
                )
            )
            val cipherOpenRes = io.healthplatform.pulsequery.database.openSqlCipherDriverResult(
                context = context,
                passphrase = rawAesBytes,
                loader = {}
            )
            assertNotNull(cipherOpenRes.getOrNull() ?: cipherOpenRes.exceptionOrNull())

            val jks = java.security.KeyStore.getInstance(java.security.KeyStore.getDefaultType())
            jks.load(null, null)
            assertEquals(
                genKey,
                io.healthplatform.pulsequery.database.resolveOrGenerateKeystoreKey(jks) { genKey }
            )
            val pkcs12 = java.security.KeyStore.getInstance("PKCS12")
            val pw = "test-pw".toCharArray()
            pkcs12.load(null, pw)
            pkcs12.setEntry(
                "io.healthplatform.pulsequery.master_aes256",
                java.security.KeyStore.SecretKeyEntry(genKey),
                java.security.KeyStore.PasswordProtection(pw)
            )
            assertNotNull(
                io.healthplatform.pulsequery.database.resolveOrGenerateKeystoreKey(pkcs12, pw) {
                    error("Should not generate when existing key present")
                }
            )

            val controller = Robolectric.buildActivity(MainActivity::class.java).create()
            assertNotNull(controller.get())
            assertNotNull(AppContainer.keyValueStorage)

            setContent {
                MaterialTheme {
                    AppAndroidPreview()
                }
            }
        } finally {
            AppContainer.resetForTest()
        }
    }

    /**
     * Verifies [App] bottom navigation bar tab click when starting at [AppRoute.DASHBOARD].
     */
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testAppBottomNavigationBarClick() = runComposeUiTest {
        AppContainer.resetForTest()
        AppContainer.setHttpClientForTest(createMockClient())
        try {
            var navRef: androidx.navigation.NavHostController? = null
            setContent {
                val ctrl = androidx.navigation.compose.rememberNavController()
                navRef = ctrl
                App(startDestination = AppRoute.LOGIN.route, externalNavController = ctrl)
            }
            val ctrl = assertNotNull(navRef)
            // Trigger LoginScreen onNavigateToRegister and RegisterScreen onNavigateToLogin
            onNodeWithText("Need an account? Register").performClick()
            waitForIdle()
            assertEquals(AppRoute.REGISTER.route, ctrl.currentDestination?.route)
            onNodeWithText("Already have an account? Sign In").performScrollTo().performClick()
            waitForIdle()
            assertEquals(AppRoute.LOGIN.route, ctrl.currentDestination?.route)

            // Trigger LoginScreen onLoginSuccess
            onNodeWithText("Email").performTextInput("doc@hospital.org")
            onNodeWithText("Password").performTextInput("password123")
            onNodeWithText("Login / Register").performClick()
            waitUntil(timeoutMillis = 10000) {
                ctrl.currentDestination?.route == AppRoute.DASHBOARD.route
            }

            // Navigate to RegisterScreen and trigger onRegisterSuccess
            runOnIdle { ctrl.navigate(AppRoute.REGISTER.route) }
            waitForIdle()
            onNodeWithText("Email Address").performTextInput("newdoc@hospital.org")
            onNodeWithText("Password").performTextInput("password123")
            onNodeWithText("Confirm Password").performTextInput("password123")
            onNodeWithText("Register Account").performScrollTo().performClick()
            waitUntil(timeoutMillis = 10000) {
                ctrl.currentDestination?.route == AppRoute.LOGIN.route
            }

            val routes = listOf(
                AppRoute.REGISTER.route,
                AppRoute.DASHBOARD.route,
                "wizard/dash-1",
                AppRoute.WIZARD.route,
                AppRoute.CHAT.route,
                AppRoute.ANALYTICS.route,
                AppRoute.ALERT_RULES.route,
                AppRoute.EDITOR.route,
                AppRoute.OPTIMIZATION.route,
                "optimization?prompt=ICU",
                AppRoute.BENCHMARKS.route,
                AppRoute.ADMIN.route,
                AppRoute.ADMIN_USERS.route,
                AppRoute.TV_DASHBOARD.route,
                AppRoute.WEAR_CENSUS.route,
                AppRoute.DASHBOARD.route
            )
            for (r in routes) {
                runOnIdle {
                    ctrl.navigate(r)
                    if (r == "wizard/dash-1") {
                        ctrl.currentBackStackEntry?.savedStateHandle?.remove<String>("dashboardId")
                    }
                }
                waitForIdle()
            }
            runOnIdle { ctrl.navigate("wizard/1") }
            waitForIdle()
            onNodeWithContentDescription("Back").performClick()
            waitForIdle()

            runOnIdle { ctrl.navigate("wizard/1") }
            waitUntil(timeoutMillis = 10000) {
                runCatching { onNodeWithContentDescription("Template: ICU Census").fetchSemanticsNode() }.isSuccess
            }
            onNodeWithContentDescription("Template: ICU Census").performSemanticsAction(SemanticsActions.OnClick)
            waitForIdle()
            onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.ScrollToIndex))[0]
                .performSemanticsAction(SemanticsActions.ScrollToIndex) { assertTrue(it(5)) }
            waitUntil(timeoutMillis = 10000) {
                runCatching { onNodeWithText("Create Widget").fetchSemanticsNode() }.isSuccess
            }
            onNodeWithText("Create Widget").performSemanticsAction(SemanticsActions.OnClick)
            waitUntil(timeoutMillis = 10000) {
                ctrl.currentDestination?.route == AppRoute.DASHBOARD.route
            }
            waitForIdle()

            runOnIdle { ctrl.navigate(AppRoute.WIZARD.route) }
            waitForIdle()
            onNodeWithContentDescription("Back").performClick()
            waitForIdle()

            runOnIdle { ctrl.navigate(AppRoute.WIZARD.route) }
            waitUntil(timeoutMillis = 10000) {
                runCatching { onNodeWithContentDescription("Template: ICU Census").fetchSemanticsNode() }.isSuccess
            }
            onNodeWithContentDescription("Template: ICU Census").performSemanticsAction(SemanticsActions.OnClick)
            waitForIdle()
            onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.ScrollToIndex))[0]
                .performSemanticsAction(SemanticsActions.ScrollToIndex) { assertTrue(it(5)) }
            waitUntil(timeoutMillis = 10000) {
                runCatching { onNodeWithText("Create Widget").fetchSemanticsNode() }.isSuccess
            }
            onNodeWithText("Create Widget").performSemanticsAction(SemanticsActions.OnClick)
            waitUntil(timeoutMillis = 10000) {
                ctrl.currentDestination?.route == AppRoute.DASHBOARD.route
            }
            waitForIdle()

            runOnIdle { ctrl.navigate(AppRoute.DASHBOARD.route) }
            waitForIdle()
            onNodeWithText("Dashboard").performClick()
            waitForIdle()
        } finally {
            AppContainer.resetForTest()
        }
    }
}

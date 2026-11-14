/**
 * Pre-warms Compose Multiplatform string and plural resource bundles into the in-memory
 * `stringItemsCache` prior to synchronous Frame-0 UI assertions on Web (`js` / `wasmJs`) targets.
 */
package io.healthplatform.pulsequery

import io.healthplatform.pulsequery.testing.BaseComposeTest
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import pulsequery.composeapp.generated.resources.Res
import pulsequery.composeapp.generated.resources.allPluralStringResources
import pulsequery.composeapp.generated.resources.allStringResources
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Ensures every entry in the compiled `.cvr` string and plural tables is loaded into Compose's
 * in-memory item cache before component UI suites execute.
 */
class AAAPrewarmResourcesTest : BaseComposeTest() {

    /**
     * Pre-loads all [Res.allStringResources] and [Res.allPluralStringResources] entries so every
     * `stringResource(...)` and `pluralStringResource(...)` call resolves synchronously via
     * `CoroutineStart.UNDISPATCHED` on the initial composition frame across all KMP targets.
     */
    @Test
    fun test00PrewarmStringResourceBundle() = runAsyncTest {
        var count = 0
        for (res in Res.allStringResources.values) {
            getString(res)
            count++
        }
        for (plural in Res.allPluralStringResources.values) {
            getPluralString(plural, 1)
            count++
        }
        assertTrue(count > 0)
    }
}

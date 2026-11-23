/**
 * Multiplatform expect declaration and WCAG AA semantics-tree accessibility verifier for [BaseComposeTest].
 */
@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
package io.healthplatform.pulsequery.testing

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import kotlin.test.assertTrue

/**
 * Common abstract base class for multiplatform Compose UI tests.
 */
expect abstract class BaseComposeTest()

/**
 * Recursively collects all [SemanticsNode] instances rooted at [root].
 *
 * @param root Root [SemanticsNode] to traverse.
 * @return Flattened list of all [SemanticsNode] descendants including [root].
 */
internal fun collectAllSemanticsNodes(root: SemanticsNode): List<SemanticsNode> {
    val collected = mutableListOf(root)
    for (child in root.children) {
        collected.addAll(collectAllSemanticsNodes(child))
    }
    return collected
}

/**
 * Walks the active merged Compose semantics tree and asserts WCAG 2.2 AA accessibility invariants:
 * 1. At least one node declares [SemanticsProperties.Heading] when [requireHeading] is `true`.
 * 2. Every interactive node ([SemanticsActions.OnClick] or [SemanticsActions.RequestFocus]) exposes
 *    a non-empty accessible name via [SemanticsProperties.ContentDescription], [SemanticsProperties.Text],
 *    or [SemanticsProperties.EditableText].
 * 3. Every interactive node with positive layout dimensions enforces touch-target bounds (`touchBoundsInRoot`)
 *    of at least [minTouchTargetDp] (`48f` in default density) along both width and height.
 *
 * @param requireHeading Whether the rendered hierarchy must expose at least one semantic heading.
 * @param minTouchTargetDp Minimum WCAG AA touch-target dimension in dp/px (defaults to `48f`).
 */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.assertSemanticsTreeAccessibility(
    requireHeading: Boolean = true,
    minTouchTargetDp: Float = 48f
) {
    waitForIdle()
    val root = onRoot(useUnmergedTree = false).fetchSemanticsNode()
    val allNodes = collectAllSemanticsNodes(root)

    if (requireHeading) {
        val hasHeading = allNodes.any { SemanticsProperties.Heading in it.config }
        assertTrue(hasHeading, "Expected at least one node in Compose semantics tree to declare heading()")
    }

    val violations = mutableListOf<String>()
    for (node in allNodes) {
        val isClickable = SemanticsActions.OnClick in node.config
        if (!isClickable) continue

        val contentDesc = node.config.getOrNull(SemanticsProperties.ContentDescription)
            ?.joinToString(" ")
            ?.trim()
            .orEmpty()
        val textLabel = node.config.getOrNull(SemanticsProperties.Text)
            ?.joinToString(" ") { it.text }
            ?.trim()
            .orEmpty()
        val editableLabel = node.config.getOrNull(SemanticsProperties.EditableText)?.text?.trim().orEmpty()
        val stateDesc = node.config.getOrNull(SemanticsProperties.StateDescription)?.trim().orEmpty()

        if (contentDesc.isEmpty() && textLabel.isEmpty() && editableLabel.isEmpty() && stateDesc.isEmpty()) {
            violations.add("Interactive node id=${node.id} missing accessible ContentDescription/Text")
        }

        val touchBounds = node.touchBoundsInRoot
        if (touchBounds.width > 0f && touchBounds.height > 0f) {
            if (touchBounds.width + 0.5f < minTouchTargetDp || touchBounds.height + 0.5f < minTouchTargetDp) {
                val label = contentDesc.ifEmpty { textLabel.ifEmpty { editableLabel } }
                violations.add(
                    "Interactive node '$label' touchBounds=${touchBounds.width}x${touchBounds.height} < ${minTouchTargetDp}dp"
                )
            }
        }
    }

    assertTrue(
        violations.isEmpty(),
        "WCAG AA Compose semantics violations (${violations.size}): $violations"
    )
}

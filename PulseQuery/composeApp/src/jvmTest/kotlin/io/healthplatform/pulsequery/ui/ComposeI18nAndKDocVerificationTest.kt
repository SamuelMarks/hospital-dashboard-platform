/**
 * Verification tests enforcing Compose Multiplatform i18n resource bundle synchronization
 * (`values/strings.xml`, `values-es/strings.xml`, `values-fr/strings.xml`), `MODULE.md` package
 * documentation, and 100% KDoc declaration/`@param`/`@return` coverage across `*Main` and `*Test`.
 */
package io.healthplatform.pulsequery.ui

import io.github.detekt.parser.KtCompiler
import org.jetbrains.kotlin.psi.KtBlockExpression
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtImportDirective
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtSafeQualifiedExpression
import org.jetbrains.kotlin.psi.KtStringTemplateExpression
import org.jetbrains.kotlin.psi.KtThrowExpression
import org.jetbrains.kotlin.psi.KtTreeVisitorVoid
import org.jetbrains.kotlin.psi.KtWhenEntry
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Verifies i18n resource parity across locales, `MODULE.md` package coverage, and 100% KDoc
 * declaration, `@param`, and non-`Unit` `@return` coverage across all `*Main` and `*Test` source sets.
 */
class ComposeI18nAndKDocVerificationTest {

    /** Matches top-level or member type declarations (`class`, `interface`, `object`, `enum class`, `companion object`). */
    private val typeDeclRegex = Regex(
        """^(?:(?:public|internal|protected|private|actual|expect|open|abstract|sealed|data|value|inline|inner)\s+)*(?:companion\s+object(?![A-Za-z0-9_])|(?:class|interface|object|enum\s+class)\s+([A-Za-z0-9_]+))"""
    )

    /** Matches top-level or member function declarations (`fun`). */
    private val funDeclRegex = Regex(
        """^(?:(?:public|internal|protected|private|actual|expect|open|abstract|override|suspend|inline|operator|infix|tailrec|external)\s+)*fun\s+(?:<[^>]+>\s+)?(?:[A-Za-z0-9_.<>?]+\.)?([A-Za-z0-9_]+)\s*\("""
    )

    /** Matches top-level or member property declarations (`val`, `var`). */
    private val propDeclRegex = Regex(
        """^(?:(?:public|internal|protected|private|actual|expect|open|abstract|override|const|lateinit)\s+)*(val|var)\s+([A-Za-z0-9_]+)(?![A-Za-z0-9_])"""
    )

    /**
     * Extracts `<string>` and `<plurals>` resource names from an Android/Compose XML bundle.
     *
     * @param xmlFile XML string resource file to parse.
     * @return Set of qualified resource identifiers.
     */
    private fun extractStringKeys(xmlFile: File): Set<String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xmlFile)
        val strings = doc.getElementsByTagName("string")
        val plurals = doc.getElementsByTagName("plurals")
        val keys = mutableSetOf<String>()
        for (i in 0 until strings.length) {
            keys.add("string:" + strings.item(i).attributes.getNamedItem("name").nodeValue)
        }
        for (i in 0 until plurals.length) {
            keys.add("plurals:" + plurals.item(i).attributes.getNamedItem("name").nodeValue)
        }
        return keys
    }

    /**
     * Strips string literals (both standard `"..."` and triple-quoted `"""..."""`) and `//` comments
     * while updating multi-line triple-quote state.
     *
     * @param line Raw Kotlin source line.
     * @param inTripleQuote Initial multi-line `"""` state entering [line].
     * @return Pair of `(sanitizedLine, updatedInTripleQuote)`.
     */
    private fun sanitizeLineWithState(line: String, inTripleQuote: Boolean): Pair<String, Boolean> {
        val dbl = 34.toChar()
        val sgl = 39.toChar()
        val tripleStr = dbl.toString().repeat(3)
        val sb = StringBuilder()
        var inTriple = inTripleQuote
        var inSingleQuote = false
        var inCharLiteral = false
        var idx = 0
        while (idx < line.length) {
            if (inTriple) {
                if (line.startsWith(tripleStr, idx)) {
                    inTriple = false
                    idx += 3
                } else {
                    idx++
                }
                continue
            }
            if (inSingleQuote) {
                if (line[idx] == 92.toChar()) {
                    idx += 2
                } else {
                    if (line[idx] == dbl) inSingleQuote = false
                    idx++
                }
                continue
            }
            if (inCharLiteral) {
                if (line[idx] == 92.toChar()) {
                    idx += 2
                } else {
                    if (line[idx] == sgl) inCharLiteral = false
                    idx++
                }
                continue
            }
            if (line.startsWith("//", idx)) break
            if (line.startsWith(tripleStr, idx)) {
                inTriple = true
                sb.append("STR")
                idx += 3
            } else if (line[idx] == dbl) {
                inSingleQuote = true
                sb.append("STR")
                idx++
            } else if (line[idx] == sgl) {
                inCharLiteral = true
                sb.append("CH")
                idx++
            } else {
                sb.append(line[idx])
                idx++
            }
        }
        return sb.toString() to inTriple
    }

    /**
     * Parses parameter names and non-`Unit` return status from a Kotlin function signature starting at [startIdx].
     *
     * @param lines All lines of the Kotlin file.
     * @param startIdx Line index where `fun` begins.
     * @return Pair of `(parameterNames, hasNonUnitReturn)`.
     */
    private fun parseFunctionSignature(lines: List<String>, startIdx: Int): Pair<List<String>, Boolean> {
        val buf = mutableListOf<String>()
        var paren = 0
        var started = false
        var triple = false
        val limit = minOf(lines.size, startIdx + 30)
        for (j in startIdx until limit) {
            val (cl, nextTriple) = sanitizeLineWithState(lines[j], triple)
            triple = nextTriple
            buf.add(cl.trim())
            for (ch in cl) {
                if (ch == '(') {
                    paren++
                    started = true
                } else if (ch == ')') {
                    paren--
                }
            }
            if (started && paren <= 0) break
        }
        val joined = buf.joinToString(" ")
        val openIdx = joined.indexOf('(')
        if (openIdx < 0) return emptyList<String>() to false
        var depth = 0
        var closeIdx = -1
        for (idx in openIdx until joined.length) {
            when (joined[idx]) {
                '(' -> depth++
                ')' -> {
                    depth--
                    if (depth == 0) {
                        closeIdx = idx
                        break
                    }
                }
            }
        }
        if (closeIdx < 0) return emptyList<String>() to false
        val rawParams = joined.substring(openIdx + 1, closeIdx).trim()
        val tail = joined.substring(closeIdx + 1).trim()

        val paramNames = mutableListOf<String>()
        if (rawParams.isNotEmpty()) {
            val parts = splitTopLevelCommas(rawParams)
            val paramNameRe = Regex("""(?:(?<![A-Za-z0-9_])(?:val|var)\s+)?([A-Za-z0-9_`]+)\s*:""")
            for (p in parts) {
                val m = paramNameRe.find(p)
                if (m != null) {
                    paramNames.add(m.groupValues[1].trim('`'))
                }
            }
        }

        var hasNonUnitReturn = false
        val retMatch = Regex("""^:\s*([A-Za-z0-9_.<>?, *]+)""").find(tail)
        if (retMatch != null) {
            val retType = retMatch.groupValues[1].substringBefore('{').substringBefore('=').trim()
            if (retType.isNotEmpty() && retType != "Unit" && retType != "kotlin.Unit") {
                hasNonUnitReturn = true
            }
        }
        return paramNames to hasNonUnitReturn
    }

    /**
     * Splits a parameter list on commas outside nested parentheses and angle brackets.
     *
     * @param raw Parameter list substring.
     * @return Individual parameter declarations.
     */
    private fun splitTopLevelCommas(raw: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var angle = 0
        var paren = 0
        for (ch in raw) {
            when (ch) {
                '(' -> {
                    paren++
                    current.append(ch)
                }
                ')' -> {
                    paren--
                    current.append(ch)
                }
                '<' -> {
                    angle++
                    current.append(ch)
                }
                '>' -> {
                    angle--
                    current.append(ch)
                }
                ',' -> if (angle == 0 && paren == 0) {
                    result.add(current.toString().trim())
                    current.clear()
                } else {
                    current.append(ch)
                }
                else -> current.append(ch)
            }
        }
        if (current.isNotEmpty()) {
            result.add(current.toString().trim())
        }
        return result
    }

    /** Forbidden auto-generated mechanical KDoc stub patterns rejected across all Kotlin sources. */
    private val mechanicalStubPatterns: List<Pair<String, Regex>> = listOf(
        "echo-property-stub" to Regex("""/\*\*\s+[A-Z][^*\n]{0,60}\s+property\.\s+\*/"""),
        "at-property-value-stub" to Regex("""@property\s+\w+\s+`?\w+`?\s+property\s+value\."""),
        "executes-fn-stub" to Regex("""/\*\*\s+Executes\s+[a-z0-9_ ]+\.\s+\*/"""),
        "resulting-return-stub" to Regex("""@return\s+Resulting\s+[^\n]+\s+value\."""),
        "echo-param-input-stub" to Regex("""@param\s+\w+\s+[A-Z][A-Za-z0-9_ ]*\s+input\."""),
        "openapi-field-stub" to Regex("""(?:Serialized|Optional|Required)\s+`[^`]+`\s+field\s+of\s+\[""")
    )

    /**
     * Collects KDoc violations (missing file header, declaration KDoc, `@param`, non-`Unit` `@return`, or mechanical stub KDocs) for [file].
     *
     * @param file Kotlin source file under `*Main` or `*Test`.
     * @return List of violation descriptions.
     */
    private fun verifyKotlinFileKDoc(file: File): List<String> {
        val text = file.readText()
        val violations = mutableListOf<String>()
        if (!text.trimStart().startsWith("/**")) {
            violations.add("${file.path}:1 missing top-of-file KDoc header")
        }
        for ((ruleId, stubRx) in mechanicalStubPatterns) {
            val match = stubRx.find(text)
            if (match != null) {
                violations.add("${file.path} contains forbidden mechanical KDoc stub [$ruleId]: `${match.value}`")
            }
        }

        val lines = text.lines()
        var inBlockComment = false
        var inKDoc = false
        var inTripleQuote = false
        var lastKDoc = ""
        val kdocBuffer = mutableListOf<String>()
        var depth = 0
        var parenDepth = 0
        var awaitingTypeBody = false
        val classDepths = mutableListOf<Int>()

        for ((idx, raw) in lines.withIndex()) {
            val s = raw.trim()
            if (!inTripleQuote) {
                if (inBlockComment) {
                    if (inKDoc) kdocBuffer.add(s)
                    if (s.contains("*/")) {
                        inBlockComment = false
                        if (inKDoc) {
                            lastKDoc = kdocBuffer.joinToString(10.toChar().toString())
                            kdocBuffer.clear()
                            inKDoc = false
                        }
                    }
                    continue
                }
                if (s.startsWith("/**")) {
                    if (s.drop(3).contains("*/")) {
                        lastKDoc = s
                    } else {
                        inBlockComment = true
                        inKDoc = true
                        kdocBuffer.clear()
                        kdocBuffer.add(s)
                    }
                    continue
                }
                if (s.startsWith("/*")) {
                    if (!s.drop(2).contains("*/")) inBlockComment = true
                    continue
                }
                if (s.isEmpty() || s.startsWith("//")) continue
            }

            val wasInTriple = inTripleQuote
            val (cl, nextTriple) = sanitizeLineWithState(raw, inTripleQuote)
            inTripleQuote = nextTriple
            if (wasInTriple) {
                val opens = cl.count { it == '{' }
                val closes = cl.count { it == '}' }
                parenDepth += cl.count { it == '(' } - cl.count { it == ')' }
                depth += opens - closes
                while (classDepths.isNotEmpty() && depth < classDepths.last()) {
                    classDepths.removeAt(classDepths.lastIndex)
                }
                continue
            }

            val atDeclScope = !awaitingTypeBody && parenDepth == 0 &&
                (depth == 0 || (classDepths.isNotEmpty() && depth == classDepths.last()))
            val strippedAnn = s.replace(Regex("""^(?:@[A-Za-z0-9_.]+\s*(?:\([^)]*\))?\s*)+"""), "")

            if (atDeclScope && s.startsWith("@") && strippedAnn.isEmpty()) {
                parenDepth += cl.count { it == '(' } - cl.count { it == ')' }
                depth += cl.count { it == '{' } - cl.count { it == '}' }
                continue
            }

            val tMatch = if (atDeclScope) typeDeclRegex.find(strippedAnn) else null
            val fMatch = if (atDeclScope) funDeclRegex.find(strippedAnn) else null
            val pMatch = if (atDeclScope) propDeclRegex.find(strippedAnn) else null

            if (atDeclScope && (tMatch != null || fMatch != null || pMatch != null)) {
                if (lastKDoc.isEmpty()) {
                    violations.add("${file.path}:${idx + 1} missing KDoc on '${s.take(60)}'")
                } else if (fMatch != null && !strippedAnn.startsWith("override ")) {
                    val (params, hasRet) = parseFunctionSignature(lines, idx)
                    for (pName in params) {
                        if (!Regex("""@param\s+${Regex.escape(pName)}(?![A-Za-z0-9_])""").containsMatchIn(lastKDoc)) {
                            violations.add("${file.path}:${idx + 1} missing @param $pName on ${fMatch.groupValues[1]}")
                        }
                    }
                    if (hasRet && !lastKDoc.contains("@return")) {
                        violations.add("${file.path}:${idx + 1} missing @return on ${fMatch.groupValues[1]}")
                    }
                }
                lastKDoc = ""
            } else if (!s.startsWith("@") && parenDepth == 0) {
                lastKDoc = ""
            }

            val opens = cl.count { it == '{' }
            val closes = cl.count { it == '}' }
            parenDepth += cl.count { it == '(' } - cl.count { it == ')' }

            if (atDeclScope && tMatch != null) {
                if (opens > closes) {
                    classDepths.add(depth + opens - closes)
                } else if (parenDepth > 0) {
                    awaitingTypeBody = true
                }
            } else if (awaitingTypeBody && parenDepth == 0) {
                if (opens > closes) {
                    classDepths.add(depth + opens - closes)
                }
                awaitingTypeBody = false
            }

            depth += opens - closes
            while (classDepths.isNotEmpty() && depth < classDepths.last()) {
                classDepths.removeAt(classDepths.lastIndex)
            }
        }
        return violations
    }

    /** Verifies locale string bundles (`en`, `es`, `fr`) have complete key parity. */
    @Test
    fun testLocaleStringBundlesHaveCompleteKeyParity() {
        val resourcesDir = File("src/commonMain/composeResources")
        val enFile = File(resourcesDir, "values/strings.xml")
        val esFile = File(resourcesDir, "values-es/strings.xml")
        val frFile = File(resourcesDir, "values-fr/strings.xml")

        assertTrue(enFile.exists(), "Default English strings.xml must exist")
        assertTrue(esFile.exists(), "Spanish values-es/strings.xml must exist")
        assertTrue(frFile.exists(), "French values-fr/strings.xml must exist")

        val enKeys = extractStringKeys(enFile)
        val esKeys = extractStringKeys(esFile)
        assertEquals(enKeys, esKeys, "Spanish strings.xml keys must match default strings.xml keys")

        val frKeys = extractStringKeys(frFile)
        assertEquals(enKeys, frKeys, "French strings.xml keys must match default strings.xml keys")

        // Verify non-brand alphabetic strings are genuinely translated (not verbatim English copy-paste)
        val cognateAllowlist = setOf(
            "ok",
            "error",
            "delta_msg",
            "pulse_watch",
            "wear_occupancy_percent",
            "chat_model_status_fmt",
            "description_label",
            "a11y_heatmap_cell_fmt"
        )
        val extractMap: (File) -> Map<String, String> = { xmlFile ->
            val doc = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xmlFile)
            val nodes = doc.getElementsByTagName("string")
            (0 until nodes.length).associate { idx ->
                val el = nodes.item(idx) as org.w3c.dom.Element
                el.getAttribute("name") to el.textContent
            }
        }
        val placeholderRe = Regex("""%[0-9]+\$[sd]|%%""")
        val enMap = extractMap(enFile)
        val esUntranslated = extractMap(esFile).filter { (k, v) ->
            val stripped = placeholderRe.replace(v, "")
            k !in cognateAllowlist && v == enMap[k] && stripped.any { it.isLetter() }
        }.keys
        val frUntranslated = extractMap(frFile).filter { (k, v) ->
            val stripped = placeholderRe.replace(v, "")
            k !in cognateAllowlist && v == enMap[k] && stripped.any { it.isLetter() }
        }.keys
        assertTrue(esUntranslated.isEmpty(), "Untranslated Spanish strings: $esUntranslated")
        assertTrue(frUntranslated.isEmpty(), "Untranslated French strings: $frUntranslated")
    }

    /**
     * Verifies `MODULE.md` documents every package across all `*Main` source sets, bans hardcoded
     * `contentDescription = "..."` / `stateDescription = "..."` literals in `*Main` UI files, and
     * verifies 100% of `.kt` files across `*Main` and `*Test` document every declaration, `@param`, and `@return`.
     */
    @Test
    fun testAllKotlinMainAndTestDeclarationsAndModulePackagesDocumented() {
        val moduleMd = File("MODULE.md")
        assertTrue(moduleMd.exists(), "MODULE.md must exist in composeApp/")
        val documentedPackages = Regex("""^#\s+Package\s+(\S+)""", RegexOption.MULTILINE)
            .findAll(moduleMd.readText())
            .map { it.groupValues[1] }
            .toSet()

        val allMainPackages = File("src")
            .walkTopDown()
            .filter { it.isFile && it.extension == "kt" && it.path.contains("Main/") }
            .mapNotNull { kt ->
                Regex("""^package\s+(\S+)""", RegexOption.MULTILINE).find(kt.readText())?.groupValues?.get(1)
            }
            .toSet()
        val missingPackages = allMainPackages - documentedPackages
        assertTrue(missingPackages.isEmpty(), "Packages missing from MODULE.md: $missingPackages")

        val hardcodedA11yRe = Regex("""\b(contentDescription|stateDescription)\s*=\s*"[^"]*"""")
        val uiHardcodedViolations = File("src")
            .walkTopDown()
            .filter { it.isFile && it.extension == "kt" && it.path.contains("Main/") && it.path.contains("/ui/") }
            .flatMap { uiFile ->
                uiFile.readLines().mapIndexedNotNull { idx, line ->
                    if (hardcodedA11yRe.containsMatchIn(line)) "${uiFile.path}:${idx + 1}: $line" else null
                }
            }
            .toList()
        assertTrue(
            uiHardcodedViolations.isEmpty(),
            "Hardcoded a11y descriptions found in *Main UI files: $uiHardcodedViolations"
        )

        val sourceSetsDir = File("src")
        val allKtFiles = sourceSetsDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .sortedBy { it.path }
            .toList()
        assertTrue(allKtFiles.size >= 270, "Expected at least 270 Kotlin source and test files")

        val violations = allKtFiles.flatMap { verifyKotlinFileKDoc(it) }
        assertTrue(
            violations.isEmpty(),
            "Found ${violations.size} KDoc violations (showing up to 25): ${violations.take(25)}"
        )
    }

    /**
     * Parses every `*Main` Kotlin file into a real JetBrains Kotlin Compiler PSI AST (`KtFile`)
     * via `KtCompiler` and enforces:
     * 1. Zero `KtThrowExpression` nodes except `CancellationException` rethrows (`throw cancellation`).
     * 2. Zero forbidden exception/unwrap calls (`runCatching`, `getOrThrow`, `require`, `check`, `error`).
     * 3. Zero ignored `*Result(...)` calls via nullable `?.` safe-call statements.
     * 4. Zero `AppContainer` Service Locator imports or references in `ui/` ViewModels and Screens.
     * 5. Zero hardcoded `KtStringTemplateExpression` arguments to `Text(...)`, `contentDescription = ...`,
     *    or `stateDescription = ...` inside `@Composable` functions in `ui/`.
     */
    @Test
    fun testKotlinAstResultDiAndUiStringInvariants() {
        val compiler = KtCompiler()
        val basePath = File("src").toPath().toAbsolutePath()
        val mainFiles = File("src")
            .walkTopDown()
            .filter { it.isFile && it.extension == "kt" && it.path.contains("Main/") }
            .sortedBy { it.path }
            .toList()
        assertTrue(mainFiles.size >= 150, "Expected at least 150 *Main Kotlin files")

        val forbiddenCalls = setOf(
            "runCatching",
            "getOrThrow",
            "require",
            "requireNotNull",
            "check",
            "checkNotNull",
            "error"
        )
        val violations = mutableListOf<String>()

        for (file in mainFiles) {
            val ktFile = compiler.compile(basePath, file.toPath().toAbsolutePath())
            val isUiLayer = file.path.replace('\\', '/').contains("/ui/")

            ktFile.accept(object : KtTreeVisitorVoid() {
                /**
                 * Verifies only `CancellationException` rethrows occur in `*Main` Kotlin sources.
                 *
                 * @param expression Inspected [KtThrowExpression] PSI node.
                 */
                override fun visitThrowExpression(expression: KtThrowExpression) {
                    super.visitThrowExpression(expression)
                    val thrownText = expression.thrownExpression?.text?.trim().orEmpty()
                    val isCancellationRethrow =
                        (file.name == "CoreResult.kt" || file.name == "ResultExtensions.kt") &&
                            thrownText == "cancellation"
                    if (!isCancellationRethrow) {
                        violations.add("${file.path}: forbidden throw expression `${expression.text}`")
                    }
                }

                /**
                 * Verifies zero forbidden exception/unwrap helper calls occur in `*Main` Kotlin sources.
                 *
                 * @param expression Inspected [KtCallExpression] PSI node.
                 */
                override fun visitCallExpression(expression: KtCallExpression) {
                    super.visitCallExpression(expression)
                    val callee = expression.calleeExpression?.text?.trim().orEmpty()
                    if (callee in forbiddenCalls) {
                        violations.add("${file.path}: forbidden call `$callee(...)`")
                    }
                }

                /**
                 * Verifies `*Result(...)` return values are never silently discarded via `?.` safe-calls.
                 *
                 * @param expression Inspected [KtSafeQualifiedExpression] PSI node.
                 */
                override fun visitSafeQualifiedExpression(expression: KtSafeQualifiedExpression) {
                    super.visitSafeQualifiedExpression(expression)
                    val selectorCall = expression.selectorExpression as? KtCallExpression ?: return
                    val callee = selectorCall.calleeExpression?.text?.trim().orEmpty()
                    val parent = expression.parent
                    val isIgnoredStatement = parent is KtBlockExpression || parent is KtWhenEntry
                    if (isIgnoredStatement && callee.endsWith("Result")) {
                        violations.add(
                            "${file.path}: Result-returning call `$callee` ignored via `?.` safe-call statement"
                        )
                    }
                }

                /**
                 * Verifies UI and ViewModel files inject [io.healthplatform.pulsequery.di.AppDependencies] rather than importing `AppContainer`.
                 *
                 * @param importDirective Inspected [KtImportDirective] PSI node.
                 */
                override fun visitImportDirective(importDirective: KtImportDirective) {
                    super.visitImportDirective(importDirective)
                    val importedFqName = importDirective.importedFqName?.asString().orEmpty()
                    if (isUiLayer && importedFqName.endsWith(".AppContainer")) {
                        violations.add("${file.path}: UI/ViewModel file must inject AppDependencies rather than importing AppContainer")
                    }
                }

                /**
                 * Verifies `@Composable` UI functions never pass raw string literals or templates to `Text` or a11y descriptions.
                 *
                 * @param function Inspected [KtNamedFunction] PSI node.
                 */
                override fun visitNamedFunction(function: KtNamedFunction) {
                    super.visitNamedFunction(function)
                    val isComposable = function.annotationEntries.any { it.shortName?.asString() == "Composable" }
                    if (!isUiLayer || !isComposable) return

                    function.accept(object : KtTreeVisitorVoid() {
                        /**
                         * Inspects call arguments inside `@Composable` UI functions for unlocalized string literals.
                         *
                         * @param call Inspected [KtCallExpression] PSI node.
                         */
                        override fun visitCallExpression(call: KtCallExpression) {
                            super.visitCallExpression(call)
                            val callee = call.calleeExpression?.text?.trim().orEmpty()
                            for ((idx, arg) in call.valueArguments.withIndex()) {
                                val argName = arg.getArgumentName()?.asName?.asString()
                                val argExpr = arg.getArgumentExpression()
                                val isTextPrimaryArg = callee == "Text" && (argName == "text" || (argName == null && idx == 0))
                                val isA11yDescriptionArg = argName == "contentDescription" || argName == "stateDescription"
                                if ((isTextPrimaryArg || isA11yDescriptionArg) && argExpr is KtStringTemplateExpression) {
                                    violations.add(
                                        "${file.path}: hardcoded UI string `${argExpr.text}` in @Composable `${function.name}`"
                                    )
                                }
                            }
                        }
                    })
                }
            })
        }

        assertTrue(
            violations.isEmpty(),
            "Kotlin AST Result/DI/i18n invariant violations: $violations"
        )
    }
}

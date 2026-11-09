/**
 * Unit tests for [SqlSyntaxPalette], [highlightSqlResult], [buildSqlAnnotatedString], and [SqlVisualTransformation].
 */
package io.healthplatform.pulsequery.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Verifies SQL syntax highlighting token coverage and `Result`-safe execution.
 */
class SqlSyntaxHighlighterTest {

    /**
     * Verifies empty SQL handling and custom [SqlSyntaxPalette] properties.
     */
    @Test
    fun testEmptySqlAndPalette() {
        val customPalette = SqlSyntaxPalette(
            keyword = Color.Red,
            function = Color.Blue,
            stringLiteral = Color.Green,
            numberLiteral = Color.Yellow,
            comment = Color.Gray
        )
        assertEquals(Color.Red, customPalette.keyword)
        assertEquals(Color.Blue, customPalette.function)
        assertEquals(Color.Green, customPalette.stringLiteral)
        assertEquals(Color.Yellow, customPalette.numberLiteral)
        assertEquals(Color.Gray, customPalette.comment)

        val emptyRes = highlightSqlResult("", customPalette)
        assertTrue(emptyRes.isSuccess)
        assertEquals("", emptyRes.getOrNull()?.text)
    }

    /**
     * Verifies highlighting of comments, strings, numbers, keywords, and functions via [buildSqlAnnotatedString] and [SqlVisualTransformation].
     */
    @Test
    fun testHighlightSqlTokensAndVisualTransformation() {
        val sql = """
            -- Active LLM processor for this query: ollama:gemma:2b
            /* Block comment */
            SELECT 'gemma:2b' AS model, count(1), 42.5 FROM hospital_data;
        """.trimIndent()

        val annotated = buildSqlAnnotatedString(sql)
        assertEquals(sql, annotated.text)
        assertTrue(annotated.spanStyles.size >= 6)

        val defaultRes = highlightSqlResult(sql)
        assertTrue(defaultRes.isSuccess)

        val fallbackAnnotated = buildSqlAnnotatedString(
            sql = "SELECT 1",
            resultProvider = { _, _ -> Result.failure(IllegalStateException("fail")) }
        )
        assertEquals("SELECT 1", fallbackAnnotated.text)

        val visualTransformation = SqlVisualTransformation()
        val transformed = visualTransformation.filter(AnnotatedString(sql))
        assertEquals(sql, transformed.text.text)
        assertEquals(5, transformed.offsetMapping.originalToTransformed(5))
        assertEquals(5, transformed.offsetMapping.transformedToOriginal(5))
    }
}

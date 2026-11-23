/**
 * SQL syntax highlighting utilities for Compose Multiplatform (`ChatScreen` and `EditorScreen`).
 *
 * Uses `Result`-safe lexical scanning (`runCatchingPulse`) to highlight SQL comments, string
 * literals, numbers, keywords, and aggregate/scalar functions without throwing exceptions.
 */
package io.healthplatform.pulsequery.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import io.healthplatform.pulsequery.core.result.runCatchingPulse

/** Compile-time constant defining default keyword hex (`0xFFC678DD`). */
private const val DEFAULT_KEYWORD_HEX = 0xFFC678DD
/** Compile-time constant defining default function hex (`0xFF61AFEF`). */
private const val DEFAULT_FUNCTION_HEX = 0xFF61AFEF
/** Compile-time constant defining default string hex (`0xFF98C379`). */
private const val DEFAULT_STRING_HEX = 0xFF98C379
/** Compile-time constant defining default number hex (`0xFFD19A66`). */
private const val DEFAULT_NUMBER_HEX = 0xFFD19A66
/** Compile-time constant defining default comment hex (`0xFF9DA5B4`). */
private const val DEFAULT_COMMENT_HEX = 0xFF9DA5B4
/** Compile-time constant defining group comment (`1`). */
private const val GROUP_COMMENT = 1
/** Compile-time constant defining group string (`2`). */
private const val GROUP_STRING = 2
/** Compile-time constant defining group number (`3`). */
private const val GROUP_NUMBER = 3
/** Compile-time constant defining group keyword (`4`). */
private const val GROUP_KEYWORD = 4

/**
 * Color palette used to style SQL syntax tokens with WCAG AA contrast on dark/surface backgrounds.
 *
 * @property keyword Color applied to SQL reserved keywords (`SELECT`, `FROM`, `WHERE`, etc.).
 * @property function Color applied to SQL function names (`COUNT`, `AVG`, `COALESCE`, etc.).
 * @property stringLiteral Color applied to single-quoted SQL string literals (`'gemma:2b'`).
 * @property numberLiteral Color applied to numeric literals (`42`, `3.14`).
 * @property comment Color applied to single-line (`-- ...`) and C-style block comments.
 */
data class SqlSyntaxPalette(
    val keyword: Color = Color(DEFAULT_KEYWORD_HEX),
    val function: Color = Color(DEFAULT_FUNCTION_HEX),
    val stringLiteral: Color = Color(DEFAULT_STRING_HEX),
    val numberLiteral: Color = Color(DEFAULT_NUMBER_HEX),
    val comment: Color = Color(DEFAULT_COMMENT_HEX)
)

/** Compiled regular expression matching sql token regex. */
private val SQL_TOKEN_REGEX = Regex(
    pattern = "(--[^\\n]*|/\\*[\\s\\S]*?\\*/)|('(?:''|[^'])*')|\\b(\\d+(?:\\.\\d+)?)\\b|" +
        "\\b(SELECT|FROM|WHERE|GROUP|BY|ORDER|LIMIT|OFFSET|JOIN|LEFT|RIGHT|INNER|OUTER|FULL|CROSS|" +
        "ON|AND|OR|NOT|AS|WITH|CASE|WHEN|THEN|ELSE|END|DISTINCT|HAVING|UNION|ALL|INSERT|INTO|" +
        "VALUES|UPDATE|SET|DELETE|CREATE|TABLE|DROP|ALTER|VIEW|INDEX|EXPLAIN|PRAGMA|IN|IS|NULL|" +
        "LIKE|ILIKE|BETWEEN|EXISTS|ASC|DESC|OVER|PARTITION)\\b|" +
        "\\b(count|sum|avg|max|min|coalesce|round|cast|date_trunc|to_char|now)\\b",
    option = RegexOption.IGNORE_CASE
)

/**
 * Builds a syntax-highlighted [AnnotatedString] for [sql] wrapped in a Kotlin [Result].
 *
 * @param sql Raw SQL query string to highlight.
 * @param palette Color palette for SQL token categories.
 * @return [Result] containing the highlighted [AnnotatedString].
 */
fun highlightSqlResult(
    sql: String,
    palette: SqlSyntaxPalette = SqlSyntaxPalette()
): Result<AnnotatedString> = runCatchingPulse {
    if (sql.isEmpty()) {
        AnnotatedString("")
    } else {
        buildAnnotatedString {
            append(sql)
            SQL_TOKEN_REGEX.findAll(sql).forEach { match ->
                val range = match.range
                val groups = match.groups
                val style = when {
                    groups[GROUP_COMMENT] != null -> SpanStyle(
                        color = palette.comment,
                        fontStyle = FontStyle.Italic
                    )
                    groups[GROUP_STRING] != null -> SpanStyle(color = palette.stringLiteral)
                    groups[GROUP_NUMBER] != null -> SpanStyle(color = palette.numberLiteral)
                    groups[GROUP_KEYWORD] != null -> SpanStyle(
                        color = palette.keyword,
                        fontWeight = FontWeight.Bold
                    )
                    else -> SpanStyle(color = palette.function)
                }
                addStyle(style, start = range.first, end = range.last + 1)
            }
        }
    }
}

/**
 * Convenience helper returning a syntax-highlighted [AnnotatedString] for [sql].
 *
 * @param sql Raw SQL query string to highlight.
 * @param palette Color palette for SQL token categories.
 * @param resultProvider Optional result factory for testing failure fallback behavior.
 * @return Highlighted [AnnotatedString].
 */
fun buildSqlAnnotatedString(
    sql: String,
    palette: SqlSyntaxPalette = SqlSyntaxPalette(),
    resultProvider: (String, SqlSyntaxPalette) -> Result<AnnotatedString> = ::highlightSqlResult
): AnnotatedString = resultProvider(sql, palette).getOrElse { AnnotatedString(sql) }

/**
 * Compose [VisualTransformation] that applies non-destructive SQL syntax highlighting to an
 * editable `OutlinedTextField` in `EditorScreen`.
 *
 * @property palette Color palette for SQL token categories.
 */
class SqlVisualTransformation(
    private val palette: SqlSyntaxPalette = SqlSyntaxPalette()
) : VisualTransformation {
    /**
     * Applies non-destructive SQL token styling to [text] while preserving identity cursor offsets.
     *
     * @param text Input [AnnotatedString] from the editable SQL text field.
     * @return [TransformedText] containing syntax-highlighted SQL tokens and identity offset mapping.
     */
    override fun filter(text: AnnotatedString): TransformedText {
        val highlighted = buildSqlAnnotatedString(text.text, palette)
        return TransformedText(highlighted, OffsetMapping.Identity)
    }
}

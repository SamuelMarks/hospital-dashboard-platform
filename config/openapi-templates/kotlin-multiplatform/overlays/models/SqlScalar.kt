/**
 * Type aliases mapping OpenAPI JSON/SQL union types to [kotlinx.serialization.json.JsonPrimitive]
 * and [kotlinx.serialization.json.JsonElement].
 */
package io.healthplatform.pulsequery.api.models

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

/**
 * Scalar cell value (`String`, `Number`, `Boolean`, or `JsonNull`) returned from DuckDB analytical queries.
 */
typealias SqlScalar = JsonPrimitive

/**
 * Column cell value (`SqlScalar` or nested JSON structure) returned inside DuckDB result rows.
 */
typealias SqlRowValue = JsonElement

/**
 * Recursive JSON input value (`String`, `Number`, `Boolean`, `JsonNull`, `JsonArray`, or `JsonObject`).
 */
typealias JsonValueInput = JsonElement

/**
 * Recursive JSON output value (`String`, `Number`, `Boolean`, `JsonNull`, `JsonArray`, or `JsonObject`).
 */
typealias JsonValueOutput = JsonElement

/**
 * Path or index location segment (`String` or `Int`) inside a FastAPI HTTP 422 validation error.
 */
typealias ValidationErrorLocInner = JsonPrimitive

/**
 * HTTP status code (`Int` or `String`) returned by upstream HTTP widget execution.
 */
typealias Status = JsonPrimitive

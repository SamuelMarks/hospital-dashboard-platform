/**
 * Generated OpenAPI Multiplatform model definitions for PulseQuery.
 */
@file:Suppress(
    "REDUNDANT_CALL_OF_CONVERSION_METHOD",
    "UNNECESSARY_SAFE_CALL",
    "ArrayInDataClass",
    "EnumEntryName",
    "RemoveRedundantQualifierName",
    "UnusedImport",
    "EnumNaming"
)

package io.healthplatform.pulsequery.api.models

import io.healthplatform.pulsequery.api.infrastructure.JsonObjectSerializer
import io.healthplatform.pulsequery.api.infrastructure.JsonObjectWriter
import io.healthplatform.pulsequery.api.infrastructure.optField
import io.healthplatform.pulsequery.api.infrastructure.reqField
import kotlinx.serialization.Required
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/**
 * Strict creation configuration schema for HTTP-type widgets.
 * @property url Target HTTP/HTTPS endpoint URL.
 * @property x Horizontal grid X position (0-12).
 * @property y Vertical grid Y position.
 * @property w Widget width in 12-column grid units.
 * @property h Widget height in grid row units.
 * @property subtitle Wire `subtitle` attribute defined by the [HttpConfig] OpenAPI schema.
 * @property description Wire `description` attribute defined by the [HttpConfig] OpenAPI schema.
 * @property method HTTP request verb.
 * @property headers HTTP request headers dictionary.
 * @property params URL query string parameters dictionary.
 * @property body Optional JSON request body payload.
 * @property metaForwardAuth If true, forwards the caller's JWT Authorization header to the target endpoint.
 * @property xKey JSON path for X-Axis/Labels.
 * @property yKey JSON path for Y-Axis/Values.
 */
@Serializable(with = HttpConfig.Codec::class)
data class HttpConfig(
    /** Target HTTP/HTTPS endpoint URL. */
    @SerialName(value = "url") @Required val url: kotlin.String,
    /** Horizontal grid X position (0-12). */
    @SerialName(value = "x") val x: kotlin.Int? = 0,
    /** Vertical grid Y position. */
    @SerialName(value = "y") val y: kotlin.Int? = 0,
    /** Widget width in 12-column grid units. */
    @SerialName(value = "w") val w: kotlin.Int? = Codec.DEFAULT_W,
    /** Widget height in grid row units. */
    @SerialName(value = "h") val h: kotlin.Int? = Codec.DEFAULT_H,
    /** Wire `subtitle` attribute defined by the [HttpConfig] OpenAPI schema. */
    @SerialName(value = "subtitle") val subtitle: kotlin.String? = null,
    /** Wire `description` attribute defined by the [HttpConfig] OpenAPI schema. */
    @SerialName(value = "description") val description: kotlin.String? = null,
    /** HTTP request verb. */
    @SerialName(value = "method") val method: HttpConfig.Method? = Method.GET,
    /** HTTP request headers dictionary. */
    @SerialName(value = "headers") val headers: kotlin.collections.Map<kotlin.String, kotlin.String>? = null,
    /** URL query string parameters dictionary. */
    @SerialName(value = "params") val params: kotlin.collections.Map<kotlin.String, kotlin.String>? = null,
    /** Optional JSON request body payload. */
    @SerialName(value = "body") val body: JsonValueInput? = null,
    /** If true, forwards the caller's JWT Authorization header to the target endpoint. */
    @SerialName(value = "meta_forward_auth") val metaForwardAuth: kotlin.Boolean? = false,
    /** JSON path for X-Axis/Labels. */
    @SerialName(value = "xKey") val xKey: kotlin.String? = null,
    /** JSON path for Y-Axis/Values. */
    @SerialName(value = "yKey") val yKey: kotlin.String? = null
) {
    /** JSON object codec for [HttpConfig] eliminating synthetic constructor bitmask branches. */
    object Codec : JsonObjectSerializer<HttpConfig>(
        "io.healthplatform.pulsequery.api.models.HttpConfig"
    ) {
        /** Default value for `w`. */
        const val DEFAULT_W = 6
        /** Default value for `h`. */
        const val DEFAULT_H = 4
        /** Serializer for `url`. */
        private val f0_urlSer = String.serializer()
        /** Serializer for `x`. */
        private val f1_xSer = Int.serializer().nullable
        /** Serializer for `y`. */
        private val f2_ySer = Int.serializer().nullable
        /** Serializer for `w`. */
        private val f3_wSer = Int.serializer().nullable
        /** Serializer for `h`. */
        private val f4_hSer = Int.serializer().nullable
        /** Serializer for `subtitle`. */
        private val f5_subtitleSer = String.serializer().nullable
        /** Serializer for `description`. */
        private val f6_descriptionSer = String.serializer().nullable
        /** Serializer for `method`. */
        private val f7_methodSer = HttpConfig.Method.serializer().nullable
        /** Serializer for `headers`. */
        private val f8_headersSer = MapSerializer(String.serializer(), String.serializer()).nullable
        /** Serializer for `params`. */
        private val f9_paramsSer = MapSerializer(String.serializer(), String.serializer()).nullable
        /** Serializer for `body`. */
        private val f10_bodySer = JsonElement.serializer().nullable
        /** Serializer for `meta_forward_auth`. */
        private val f11_metaForwardAuthSer = Boolean.serializer().nullable
        /** Serializer for `xKey`. */
        private val f12_xKeySer = String.serializer().nullable
        /** Serializer for `yKey`. */
        private val f13_yKeySer = String.serializer().nullable

        /**
         * Decodes a [HttpConfig] instance from [obj] using [json].
         *
         * @param json Active [Json] configuration.
         * @param obj Parsed JSON object payload.
         * @return Decoded [HttpConfig] instance.
         */
        override fun fromJsonObject(json: Json, obj: JsonObject): HttpConfig =
            HttpConfig(
                url = obj.reqField(json, "url", f0_urlSer),
                x = obj.optField(json, "x", f1_xSer, 0),
                y = obj.optField(json, "y", f2_ySer, 0),
                w = obj.optField(json, "w", f3_wSer, DEFAULT_W),
                h = obj.optField(json, "h", f4_hSer, DEFAULT_H),
                subtitle = obj.optField(json, "subtitle", f5_subtitleSer, null),
                description = obj.optField(json, "description", f6_descriptionSer, null),
                method = obj.optField(json, "method", f7_methodSer, Method.GET),
                headers = obj.optField(json, "headers", f8_headersSer, null),
                params = obj.optField(json, "params", f9_paramsSer, null),
                body = obj.optField(json, "body", f10_bodySer, null),
                metaForwardAuth = obj.optField(json, "meta_forward_auth", f11_metaForwardAuthSer, false),
                xKey = obj.optField(json, "xKey", f12_xKeySer, null),
                yKey = obj.optField(json, "yKey", f13_yKeySer, null)
            )

        /**
         * Writes serialized properties of [value] into [writer].
         *
         * @param writer Target [JsonObjectWriter] accumulator.
         * @param value Source [HttpConfig] instance.
         */
        override fun writeFields(writer: JsonObjectWriter, value: HttpConfig) {
            writer.putReq("url", f0_urlSer, value.url)
            writer.put("x", f1_xSer, value.x, 0)
            writer.put("y", f2_ySer, value.y, 0)
            writer.put("w", f3_wSer, value.w, DEFAULT_W)
            writer.put("h", f4_hSer, value.h, DEFAULT_H)
            writer.put("subtitle", f5_subtitleSer, value.subtitle, null)
            writer.put("description", f6_descriptionSer, value.description, null)
            writer.put("method", f7_methodSer, value.method, Method.GET)
            writer.put("headers", f8_headersSer, value.headers, null)
            writer.put("params", f9_paramsSer, value.params, null)
            writer.put("body", f10_bodySer, value.body, null)
            writer.put("meta_forward_auth", f11_metaForwardAuthSer, value.metaForwardAuth, false)
            writer.put("xKey", f12_xKeySer, value.xKey, null)
            writer.put("yKey", f13_yKeySer, value.yKey, null)
        }
    }

    /**
     * HTTP request verb.
     *
     * @property value Wire string representation of [Method].
     */
    @Serializable
    enum class Method(/** Wire string representation of [Method]. */ val value: kotlin.String) {
        /** Serialized [Method] constant for `"GET"`. */
        @SerialName(value = "GET") GET("GET"),
        /** Serialized [Method] constant for `"POST"`. */
        @SerialName(value = "POST") POST("POST"),
        /** Serialized [Method] constant for `"PUT"`. */
        @SerialName(value = "PUT") PUT("PUT"),
        /** Serialized [Method] constant for `"DELETE"`. */
        @SerialName(value = "DELETE") DELETE("DELETE")
    }
}

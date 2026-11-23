/**
 * Reusable [KSerializer] base class and typed field helpers for all-optional JSON object DTOs.
 */
package io.healthplatform.pulsequery.api.infrastructure

import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonObject

/**
 * Mutable JSON object builder bundling the active [Json] codec and `encodeDefaults` flag.
 *
 * @property json Active [Json] codec instance.
 * @property encodeDefaults Whether default-valued properties should be emitted.
 */
class JsonObjectWriter(
    val json: Json,
    val encodeDefaults: Boolean
) {
    /** Underlying ordered map of serialized JSON properties. */
    private val entries = LinkedHashMap<String, JsonElement>()

    /**
     * Unconditionally writes [element] at [key].
     *
     * @param key Wire JSON property name.
     * @param element Serialized [JsonElement].
     */
    fun putRaw(key: String, element: JsonElement) {
        entries[key] = element
    }

    /**
     * Conditionally writes property [key] when [encodeDefaults] is `true` or [value] differs from [default].
     *
     * @param V Property value type.
     * @param key Wire JSON property name.
     * @param serializer Value [SerializationStrategy].
     * @param value Current property value on the DTO.
     * @param default Declared default property value on the DTO.
     */
    fun <V> put(
        key: String,
        serializer: SerializationStrategy<V>,
        value: V,
        default: V
    ) {
        if (encodeDefaults || value != default) {
            entries[key] = json.encodeToJsonElement(serializer, value)
        }
    }

    /**
     * Unconditionally encodes required property [key] with [serializer] and [value].
     *
     * @param V Property value type.
     * @param key Wire JSON property name.
     * @param serializer Value [SerializationStrategy].
     * @param value Required property value on the DTO.
     */
    fun <V> putReq(
        key: String,
        serializer: SerializationStrategy<V>,
        value: V
    ) {
        entries[key] = json.encodeToJsonElement(serializer, value)
    }

    /**
     * Builds the immutable [JsonObject] from accumulated entries.
     *
     * @return Constructed [JsonObject].
     */
    fun build(): JsonObject = JsonObject(entries)
}

/**
 * Strongly typed base [KSerializer] for DTOs whose properties all carry default values.
 *
 * Delegates wire encoding and decoding to [JsonObject] without generating unreachable
 * synthetic bitmask checks when zero fields are required.
 *
 * @param T Target DTO type.
 * @param serialName Unique serial descriptor name (matching `@SerialName` when polymorphic).
 */
@OptIn(ExperimentalSerializationApi::class)
abstract class JsonObjectSerializer<T>(serialName: String) : KSerializer<T> {
    /** Map-delegated serial descriptor supporting JSON object codecs. */
    override val descriptor: SerialDescriptor =
        SerialDescriptor(serialName, JsonObject.serializer().descriptor)

    /**
     * Reconstructs [T] from a parsed [JsonObject].
     *
     * @param json Active [Json] codec instance.
     * @param obj Parsed JSON object map.
     * @return Reconstructed [T] value.
     */
    protected abstract fun fromJsonObject(json: Json, obj: JsonObject): T

    /**
     * Writes properties of [value] into [writer].
     *
     * @param writer Active [JsonObjectWriter] target.
     * @param value Source [T] instance to serialize.
     */
    protected abstract fun writeFields(writer: JsonObjectWriter, value: T)

    /**
     * Deserializes [T] from [decoder].
     *
     * @param decoder Active kotlinx.serialization [Decoder].
     * @return Decoded [T] instance.
     */
    override fun deserialize(decoder: Decoder): T {
        val json = if (decoder is JsonDecoder) decoder.json else ApiClient.JSON_DEFAULT
        val obj = decoder.decodeSerializableValue(JsonObject.serializer())
        return fromJsonObject(json, obj)
    }

    /**
     * Serializes [value] into [encoder].
     *
     * @param encoder Active kotlinx.serialization [Encoder].
     * @param value Instance of [T] to encode.
     */
    override fun serialize(encoder: Encoder, value: T) {
        val json = if (encoder is JsonEncoder) encoder.json else ApiClient.JSON_DEFAULT
        val writer = JsonObjectWriter(json, json.configuration.encodeDefaults)
        writeFields(writer, value)
        encoder.encodeSerializableValue(JsonObject.serializer(), writer.build())
    }
}

/**
 * Decodes an optional property [key] from this [JsonObject], returning [default] when absent.
 *
 * @param V Property value type.
 * @param json Active [Json] codec instance.
 * @param key Wire JSON property name.
 * @param deserializer Value [DeserializationStrategy].
 * @param default Default value used when [key] is absent from the JSON object.
 * @return Decoded property value or [default].
 */
fun <V> JsonObject.optField(
    json: Json,
    key: String,
    deserializer: DeserializationStrategy<V>,
    default: V
): V {
    val raw = this[key] ?: return default
    return json.decodeFromJsonElement(deserializer, raw)
}

/**
 * Decodes a required property [key] from this [JsonObject], delegating to [json] decoding failure when absent.
 *
 * @param V Property value type.
 * @param json Active [Json] codec instance.
 * @param key Wire JSON property name.
 * @param deserializer Value [DeserializationStrategy].
 * @return Decoded required property value.
 */
fun <V> JsonObject.reqField(
    json: Json,
    key: String,
    deserializer: DeserializationStrategy<V>
): V {
    val raw = this[key]
    return if (raw != null) {
        json.decodeFromJsonElement(deserializer, raw)
    } else {
        json.decodeFromString(deserializer, "")
    }
}

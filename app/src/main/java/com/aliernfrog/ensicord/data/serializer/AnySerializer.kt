package com.aliernfrog.ensicord.data.serializer

import com.aliernfrog.ensicord.data.BufferWrapper
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

object AnySerializer : KSerializer<Any> {
    override val descriptor: SerialDescriptor = buildClassSerialDescriptor(
        "Any"
    )

    override fun serialize(encoder: Encoder, value: Any) {
        val jsonEncoder = encoder as? JsonEncoder
            ?: throw SerializationException("AnySerializer only supports JSON")

        val element = when (value) {
            is String -> JsonPrimitive(value)
            is Int -> JsonPrimitive(value)
            is BufferWrapper -> jsonEncoder.json.encodeToJsonElement(BufferWrapper.serializer(), value)
            else -> throw SerializationException("Unsupported type: ${value::class}")
        }

        jsonEncoder.encodeJsonElement(element)
    }

    override fun deserialize(decoder: Decoder): Any {
        val jsonDecoder = decoder as? JsonDecoder
            ?: throw SerializationException("AnySerializer only supports JSON")

        return when (val element = jsonDecoder.decodeJsonElement()) {
            is JsonPrimitive -> {
                if (element.isString) element.content
                else element.intOrNull
                    ?: throw SerializationException("Expected Int or String, got: ${element.content}")
            }
            is JsonObject -> jsonDecoder.json.decodeFromJsonElement(BufferWrapper.serializer(), element)
            else -> throw SerializationException("Unsupported JSON element: $element")
        }
    }
}
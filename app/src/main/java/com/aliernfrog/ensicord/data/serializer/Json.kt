package com.aliernfrog.ensicord.data.serializer

import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule

val json = Json {
    serializersModule = SerializersModule {
        contextual(Any::class, AnySerializer)
    }
}
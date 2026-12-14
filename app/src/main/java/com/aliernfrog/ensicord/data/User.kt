package com.aliernfrog.ensicord.data

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

@Serializable
@JsonIgnoreUnknownKeys
data class User(
    val id: String,
    val name: String,
    @Contextual val avatarModel: Any,
    val bot: Boolean = false
) {
    fun asJSObject() = """
        { name: "$name", bot: $bot }
    """.trimIndent()
}
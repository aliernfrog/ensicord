package com.aliernfrog.ensicord.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

@Serializable
@JsonIgnoreUnknownKeys
data class Message(
    val author: User,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun asJSObject() = """
        { author: ${author.asJSObject()}, content: "$content" }
    """.trimIndent()
}
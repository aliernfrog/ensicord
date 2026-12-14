package com.aliernfrog.ensicord.data

import androidx.compose.runtime.mutableStateListOf
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

@Serializable
@JsonIgnoreUnknownKeys
data class Channel(
    val name: String,
    val readOnly: Boolean = false,
    val draft: String = "",
    val messages: List<Message> = mutableStateListOf()
) {
    fun asJSObject() = """
        { name: "$name", readOnly: $readOnly }
    """.trimIndent()
}
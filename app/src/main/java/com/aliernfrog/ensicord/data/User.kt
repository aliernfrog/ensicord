package com.aliernfrog.ensicord.data

data class User(
    val id: String,
    val name: String,
    val avatarModel: Any,
    val bot: Boolean = false
) {
    fun asJSObject() = """
        { name: "$name", bot: $bot }
    """.trimIndent()
}

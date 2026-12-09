package com.aliernfrog.ensicord.data

data class Message(
    val author: User,
    val content: String
) {
    fun asJSObject() = """
        { author: ${author.asJSObject()}, content: "$content" }
    """.trimIndent()
}
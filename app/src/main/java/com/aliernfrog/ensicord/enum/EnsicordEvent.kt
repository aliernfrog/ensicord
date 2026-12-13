package com.aliernfrog.ensicord.enum

enum class EnsicordEvent(
    val dispatchToBots: Boolean = true
) {
    MessageSent
}
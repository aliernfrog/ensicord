package com.aliernfrog.ensicord.data

import kotlinx.serialization.Serializable

@Serializable
data class BufferWrapper(
    val data: List<Int>
)

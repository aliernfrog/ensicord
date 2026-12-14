package com.aliernfrog.ensicord.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

@Serializable
@JsonIgnoreUnknownKeys
data class BufferWrapper(
    val data: List<Int>
)

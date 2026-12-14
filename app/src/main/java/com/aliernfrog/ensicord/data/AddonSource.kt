package com.aliernfrog.ensicord.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

@Serializable
@JsonIgnoreUnknownKeys
data class AddonSource(
    val url: String,
    val repoURL: String
)

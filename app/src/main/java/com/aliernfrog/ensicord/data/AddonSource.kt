package com.aliernfrog.ensicord.data

import kotlinx.serialization.Serializable

@Serializable
data class AddonSource(
    val url: String,
    val repoURL: String
)

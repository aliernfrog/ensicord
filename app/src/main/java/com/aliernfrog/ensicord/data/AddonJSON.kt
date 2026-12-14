package com.aliernfrog.ensicord.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

@Serializable
@JsonIgnoreUnknownKeys
data class AddonJSON(
    val meta: AddonMetadata,
    val words: List<String>? = null,
    val verbs: List<String>? = null,
    val loader: String? = null,

    // 'source' is generated and used by Ensicord,
    // Addon repositories must NOT supply it.
    internal val source: AddonSource? = null
) {
    val thumbnailURL: String?
        get() = source?.repoURL?.let { repoURL ->
            meta.thumbnail.let {
                "$repoURL/$it"
            }
        }
}

@Serializable
@JsonIgnoreUnknownKeys
data class AddonMetadata(
    val id: String,
    val name: String,
    val description: String,
    val thumbnail: String? = null,
    val authors: List<String>? = null,
    val type: AddonType = AddonType.Dataset
)

@Serializable
enum class AddonType {
    Dataset,
    Behavior
}

fun AddonJSON.attachSource(repoURL: String): AddonJSON = this.copy(
    source = AddonSource(
        url = "$repoURL/${this.meta.id}",
        repoURL = repoURL
    )
)
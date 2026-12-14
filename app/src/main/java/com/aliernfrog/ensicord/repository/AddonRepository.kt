package com.aliernfrog.ensicord.repository

import android.util.Log
import com.aliernfrog.ensicord.TAG
import com.aliernfrog.ensicord.data.AddonJSON
import com.aliernfrog.ensicord.data.AddonMetadata
import com.aliernfrog.ensicord.data.attachSource
import com.aliernfrog.ensicord.data.serializer.json
import com.aliernfrog.ensicord.util.manager.PreferenceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.net.URL

class AddonRepository(
    private val prefs: PreferenceManager
) {
    val repos: List<String>
        get() = prefs.addonRepos.value.split(",")

    private val _repoAddons = MutableStateFlow(listOf<AddonJSON>())
    val repoAddons = _repoAddons.asStateFlow()

    private val _repoErrors = MutableStateFlow(mapOf<String, Exception>())
    val repoErrors = _repoErrors.asStateFlow()

    private val _fetching = MutableStateFlow(false)
    val fetching = _fetching.asStateFlow()

    suspend fun fetchAllRepos(): Pair<List<AddonJSON>, Map<String, Exception>> = withContext(Dispatchers.IO) {
        val allAddons = mutableListOf<AddonJSON>()
        val allErrors = mutableMapOf<String, Exception>()
        _fetching.value = true
        repos.forEach { repoURL ->
            try {
                val addons = fetchAddonListFromRepo(repoURL = repoURL)
                allAddons.addAll(addons)
            } catch (e: Exception) {
                Log.e(TAG, "AddonRepository/fetchAllRepos: Failed to fetch repo $repoURL", e)
                allErrors[repoURL] = e
            }
        }
        _repoAddons.value = allAddons
        _repoErrors.value = allErrors
        _fetching.value = false
        Pair(
            allAddons, allErrors
        )
    }

    suspend fun fetchFullAddon(url: String, repoURL: String): AddonJSON = withContext(Dispatchers.IO) {
        val response = URL(url).readText()
        json.decodeFromString<AddonJSON>(response)
            .attachSource(repoURL = repoURL)
    }

    private suspend fun fetchAddonListFromRepo(
        repoURL: String
    ): List<AddonJSON> = withContext(Dispatchers.IO) {
        val response = URL("$repoURL/all").readText()
        val allUrls = mutableListOf<String>()
        json.decodeFromString<List<AddonMetadata>>(response).map {
            val addon = AddonJSON(meta = it)
                .attachSource(repoURL = repoURL)
            allUrls.add(addon.source!!.url)
            addon
        }
    }
}
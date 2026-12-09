package com.aliernfrog.ensicord.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.aliernfrog.ensicord.R
import com.aliernfrog.ensicord.TAG
import com.aliernfrog.ensicord.data.AddonJSON
import com.aliernfrog.ensicord.data.AddonMetadataJSON
import com.aliernfrog.ensicord.data.AddonType
import com.aliernfrog.ensicord.domain.ChatState
import com.aliernfrog.ensicord.impl.Addon
import com.aliernfrog.ensicord.util.extension.showSuccessToast
import com.aliernfrog.ensicord.util.manager.PreferenceManager
import com.aliernfrog.toptoast.state.TopToastState
import com.google.gson.Gson
import io.github.aliernfrog.shared.impl.ContextUtils
import io.github.aliernfrog.shared.util.extension.showErrorToast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

class AddonsViewModel(
    private val gson: Gson,
    private val contextUtils: ContextUtils,
    private val chatState: ChatState,
    private val topToastState: TopToastState,
    prefs: PreferenceManager
) : ViewModel() {
    private val repos = prefs.addonRepos.value.split(",")

    var addons = mutableStateListOf<Addon>()
        private set

    var isFetching by mutableStateOf(false)
        private set

    suspend fun fetchAddons() {
        isFetching = true
        withContext(Dispatchers.IO) {
            val all = mutableListOf<Addon>()
            repos.forEach { repo ->
                try {
                    val content = URL("$repo/all").readText()
                    val jsons = gson.fromJson(content, Array<AddonMetadataJSON>::class.java)
                    jsons.forEach {
                        all.add(Addon(
                            data = AddonJSON(
                                meta = it.copy(repo = repo)
                            ),
                            isPartial = true
                        ))
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "fetchAddons: failed to fetch repo \"$repo\"", e)
                }
            }
            addons.clear()
            addons.addAll(all)
        }
        isFetching = false
    }

    suspend fun fetchFullAddon(url: String): Addon? {
        return withContext(Dispatchers.IO) {
            try {
                val content = URL(url).readText()
                val json = gson.fromJson(content, AddonJSON::class.java)
                Addon(json)
            } catch (e: Exception) {
                Log.e(TAG, "fetchFullAddon: failed to fetch full addon: $url", e)
                null
            }
        }
    }

    suspend fun applyAddon(addon: Addon) {
        if (addon.meta.type != AddonType.Behavior) return topToastState.showErrorToast(
            "${addon.meta.type.name} addons are not yet implemented"
        )

        val fullAddon = if (addon.isPartial) {
            topToastState.showToast(
                text = contextUtils.getString(R.string.settings_addons_fetching)
                    .format(addon.meta.name)
            )
            fetchFullAddon(addon.url)
                ?: return topToastState.showErrorToast(R.string.settings_addons_fetching_failed)
        } else addon

        chatState.applyAddon(fullAddon)
        topToastState.showSuccessToast(
            text = contextUtils.getString(R.string.settings_addons_applied)
                .format(fullAddon.meta.name)
        )
    }
}
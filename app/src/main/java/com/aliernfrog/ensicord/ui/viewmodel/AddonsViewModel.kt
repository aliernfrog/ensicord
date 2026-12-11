package com.aliernfrog.ensicord.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import com.aliernfrog.ensicord.R
import com.aliernfrog.ensicord.TAG
import com.aliernfrog.ensicord.data.AddonJSON
import com.aliernfrog.ensicord.domain.ChatState
import com.aliernfrog.ensicord.impl.Addon
import com.aliernfrog.ensicord.repository.AddonRepository
import com.aliernfrog.toptoast.state.TopToastState
import io.github.aliernfrog.shared.util.extension.showErrorToast

class AddonsViewModel(
    private val chatState: ChatState,
    private val topToastState: TopToastState,
    private val addonRepository: AddonRepository
) : ViewModel() {
    var addons = addonRepository.repoAddons
    var repoErrors = addonRepository.repoErrors
    var fetching = addonRepository.fetching

    suspend fun fetchAddons() {
        addonRepository.fetchAllRepos()
    }

    suspend fun fetchFullAddon(addon: AddonJSON): AddonJSON? {
        return try {
            addonRepository.fetchFullAddon(
                url = addon.source!!.url,
                repoURL = addon.source.repoURL
            )
        } catch (e: Exception) {
            Log.e(TAG, "fetchFullAddon: failed to fetch full addon from URL: ${addon.source?.url}", e)
            null
        }
    }

    suspend fun fetchAndApplyAddon(addon: AddonJSON) {
        val fullAddon = fetchFullAddon(addon) ?: return topToastState.showErrorToast(
            text = R.string.settings_addons_fetching_failed
        )
        chatState.applyAddon(Addon(fullAddon))
    }
}
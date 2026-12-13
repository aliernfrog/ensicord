package com.aliernfrog.ensicord.domain

import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Update
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aliernfrog.ensicord.R
import com.aliernfrog.ensicord.TAG
import com.aliernfrog.ensicord.data.AddonBridge
import com.aliernfrog.ensicord.data.AddonJSON
import com.aliernfrog.ensicord.data.AddonMetadata
import com.aliernfrog.ensicord.data.AddonType
import com.aliernfrog.ensicord.data.Channel
import com.aliernfrog.ensicord.data.Message
import com.aliernfrog.ensicord.data.User
import com.aliernfrog.ensicord.enum.EnsicordEvent
import com.aliernfrog.ensicord.impl.Addon
import com.aliernfrog.ensicord.util.extension.showSuccessToast
import com.aliernfrog.ensicord.util.manager.PreferenceManager
import com.aliernfrog.toptoast.state.TopToastState
import io.github.aliernfrog.shared.impl.ContextUtils
import io.github.aliernfrog.shared.util.extension.showErrorToast
import io.github.aliernfrog.shared.util.extension.showReportableErrorToast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

private val PLACEHOLDER_ADDON = Addon(AddonJSON(
    meta = AddonMetadata(
        id = "none",
        name = "None",
        description = "No behavior addon installed",
        type = AddonType.Behavior
    ),
    loader = """
        (ensicord) => {
            const message = "You do not have any behavior addons installed, install one from settings > addons";
            ensicord.showToast(message);
            ensicord.addEventListener("MessageSent", (msg) => {
                if (msg.author.bot) return;
                msg.channel.sendMessage("Hello " + msg.author.name + "! " + message);
            });
        }
    """.trimIndent()
))

class ChatState(
    private val contextUtils: ContextUtils,
    private val topToastState: TopToastState,
    private val prefs: PreferenceManager
) {
    lateinit var uiScope: CoroutineScope
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    var behaviorAddon: Addon = PLACEHOLDER_ADDON
        private set

    var ensi by mutableStateOf(User(
        id = "ensi",
        name = "Ensi",
        avatarModel = R.drawable.ensi,
        bot = true
    ))
    var user by mutableStateOf(User(
        id = "user",
        name = prefs.userName.value,
        avatarModel = R.drawable.user
    ))

    val channels = mutableStateListOf(
        Channel("general"),
        Channel("offtopic"),
        Channel("news", readOnly = true),
        Channel("starboard", readOnly = true)
    )

    val bridge = AddonBridge(
        ensi = AddonBridge.Companion.UserBridge(
            getName = { ensi.name },
            getAvatarModel = { ensi.avatarModel },
            setName = { ensi = ensi.copy(name = it) },
            setAvatarModel = { ensi = ensi.copy(avatarModel = it) }
        ),
        user = AddonBridge.Companion.UserBridge(
            getName = { user.name },
            getAvatarModel = {},
            setName = {},
            setAvatarModel = {}
        ),
        showToast = {
            topToastState.showToast(it)
        },
        sendMessage = { channelName, content ->
            sendMessage(
                message = content,
                author = ensi,
                channel = channels.find { it.name == channelName }!!
            )
        }
    )

    init {
        scope.launch {
            val appliedBehaviorAddonStr = prefs.appliedBehaviorAddon.value
            try {
                if (appliedBehaviorAddonStr.isNotEmpty()) {
                    val addonJson = Json.decodeFromString<AddonJSON>(appliedBehaviorAddonStr)
                    behaviorAddon = Addon(addonJson)
                }
                behaviorAddon.load(bridge)
                checkAddonUpdates()
            } catch (e: Exception) {
                Log.e(TAG, "ChatState/init: Failed to load behavior addon ${behaviorAddon.meta}, " +
                        "restored from $appliedBehaviorAddonStr", e)
                topToastState.showErrorToast(R.string.warning_behaviorAddonInitFail)
            }
        }
    }

    fun sendMessage(message: String, author: User, channel: Channel) = uiScope.launch {
        if (message.isBlank()) return@launch
        val message = Message(
            author = author,
            content = message
        )
        dispatchEvent(EnsicordEvent.MessageSent, message, channel)
    }

    suspend fun checkAddonUpdates() {
        val updatedJson = behaviorAddon.checkUpdates() ?: return
        topToastState.showToast(
            text = contextUtils.getString(R.string.addon_update)
                .format(behaviorAddon.meta.name),
            icon = Icons.Default.Update,
            duration = 15000,
            swipeToDismiss = true,
            onToastClick = { scope.launch {
                try {
                    topToastState.showToast(
                        text = R.string.addon_update_updating,
                        icon = Icons.Default.Update
                    )
                    applyAddon(Addon(updatedJson))
                    topToastState.showSuccessToast(
                        text = contextUtils.getString(R.string.addon_update_updated)
                            .format(updatedJson.meta.name)
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "checkAddonUpdates: Failed to update addon ${updatedJson.loader}", e)
                    topToastState.showErrorToast(
                        text = contextUtils.getString(R.string.addon_update_failed)
                            .format(updatedJson.meta.name)
                    )
                }
            } }
        )
    }

    suspend fun applyAddon(addon: Addon) {
        try {
            when (addon.meta.type) {
                AddonType.Dataset -> return topToastState.showErrorToast(
                    "Dataset addons are not yet implemented"
                )
                AddonType.Behavior -> {
                    behaviorAddon.unload()
                    behaviorAddon = addon
                    prefs.appliedBehaviorAddon.value = Json.encodeToString(addon.data)
                    behaviorAddon.load(bridge)
                }
            }
            topToastState.showSuccessToast(
                text = contextUtils.getString(R.string.settings_addons_apply_applied)
                    .format(addon.meta.name)
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to apply addon ${addon.meta}", e)
            topToastState.showErrorToast(R.string.settings_addons_apply_failed)
        }
    }

    private fun dispatchEvent(event: EnsicordEvent, vararg args: Any) {
        var responsibleUser: User?

        when (event) {
            EnsicordEvent.MessageSent -> {
                val message = args[0] as Message
                val channel = args[1] as Channel
                responsibleUser = message.author
                channel.messages.add(message)
            }
        }

        if (!event.dispatchToBots || responsibleUser.bot) return

        scope.launch {
            try {
                behaviorAddon.onEvent(event, *args)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to dispatch ${event.name} to addon ${behaviorAddon.data.source?.url}", e)
                topToastState.showReportableErrorToast(
                    text = contextUtils.getString(R.string.addon_event_failed)
                        .format(behaviorAddon.meta.name),
                    throwable = e,
                    duration = 15_000
                )
            }
        }
    }
}
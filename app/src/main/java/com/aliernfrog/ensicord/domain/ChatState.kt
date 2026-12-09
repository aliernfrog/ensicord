package com.aliernfrog.ensicord.domain

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aliernfrog.ensicord.R
import com.aliernfrog.ensicord.data.AddonBridge
import com.aliernfrog.ensicord.data.AddonJSON
import com.aliernfrog.ensicord.data.AddonMetadataJSON
import com.aliernfrog.ensicord.data.AddonType
import com.aliernfrog.ensicord.data.Channel
import com.aliernfrog.ensicord.data.Message
import com.aliernfrog.ensicord.data.User
import com.aliernfrog.ensicord.enum.EnsicordEvent
import com.aliernfrog.ensicord.impl.Addon
import com.aliernfrog.ensicord.util.manager.PreferenceManager
import com.aliernfrog.toptoast.state.TopToastState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

private val PLACEHOLDER_ADDON = Addon(AddonJSON(
    meta = AddonMetadataJSON(
        id = "none",
        name = "None",
        description = "No behavior addon installed",
        type = AddonType.Behavior,
        repo = "Built-in"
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
    private val topToastState: TopToastState,
    prefs: PreferenceManager
) {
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
            behaviorAddon.load(bridge)
        }
    }

    fun sendMessage(message: String, author: User, channel: Channel) {
        if (message.isBlank()) return
        val message = Message(
            author = author,
            content = message
        )
        dispatchEvent(EnsicordEvent.MessageSent, message, channel)
    }

    suspend fun applyAddon(addon: Addon) {
        behaviorAddon.unload()
        behaviorAddon = addon
        behaviorAddon.load(bridge)
    }

    private fun dispatchEvent(event: EnsicordEvent, vararg args: Any) {
        when (event) {
            EnsicordEvent.MessageSent -> {
                val message = args[0] as Message
                val channel = args[1] as Channel
                channel.messages.add(message)
            }
        }

        scope.launch {
            behaviorAddon.onEvent(event, *args)
        }
    }
}
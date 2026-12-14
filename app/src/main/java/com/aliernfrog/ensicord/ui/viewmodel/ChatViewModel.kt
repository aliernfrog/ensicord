package com.aliernfrog.ensicord.ui.viewmodel

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aliernfrog.ensicord.data.Channel
import com.aliernfrog.ensicord.domain.AppState
import com.aliernfrog.ensicord.domain.ChatState
import com.aliernfrog.ensicord.util.manager.PreferenceManager
import com.aliernfrog.toptoast.state.TopToastState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class ChatViewModel(
    private val appState: AppState,
    private val chatState: ChatState,
    val topToastState: TopToastState,
    val prefs: PreferenceManager
) : ViewModel() {
    var uiScope: CoroutineScope
        get() = chatState.uiScope
        set(value) { chatState.uiScope = value }

    val navigationBackStack
        get() = appState.navigationBackStack

    val lazyListState = LazyListState()
    val drawerState = DrawerState(initialValue = DrawerValue.Closed)
    val chatInputState = TextFieldState()
    var savedCurrentChannel by mutableStateOf(false)
    var currentChannelKey by mutableStateOf<String?>(null)
    private var oldChannelKey = currentChannelKey

    /**
     * This is stripped of [Channel.messages] to save performance.
     * Use [messages] to access messages, with the same key.
     */
    val channels
        get() = chatState.channels

    val messages
        get() = chatState.messages

    val currentMessages
        get() = chatState.messages[currentChannelKey]

    var user
        get() = chatState.user
        set(value) { chatState.user = value }

    /**
     * This is stripped of [Channel.messages] to save performance.
     * Use [currentMessages] to access messages of current channel.
     */
    var currentChannel: Channel?
        get() = currentChannelKey?.let {
            channels[it]
        }
        set(value) {
            currentChannelKey = value?.name
        }

    init {
        viewModelScope.launch {
            snapshotFlow { currentChannelKey }
                .distinctUntilChanged()
                .collect { key ->
                    oldChannelKey?.let { oldKey ->
                        if (channels.contains(oldKey)) chatState.saveChannel(oldKey)
                    }
                    oldChannelKey = key
                    savedCurrentChannel = false
                }
        }
    }

    fun sendMessageFromUserInput() {
        val channel = currentChannel
        if (channel == null || channel.readOnly) return
        val content = chatInputState.text.toString()
        chatState.sendMessage(
            message = content,
            author = chatState.user,
            channel = channel
        )
        chatInputState.clearText()
        savedCurrentChannel = false
    }

    fun saveCurrentChannel() = currentChannelKey?.let { key ->
        viewModelScope.launch {
            chatState.saveChannel(channelName = key)
            savedCurrentChannel = true
        }
    }
}
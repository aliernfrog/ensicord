package com.aliernfrog.ensicord.ui.viewmodel

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.aliernfrog.ensicord.data.Channel
import com.aliernfrog.ensicord.domain.AppState
import com.aliernfrog.ensicord.domain.ChatState
import com.aliernfrog.ensicord.util.manager.PreferenceManager
import com.aliernfrog.toptoast.state.TopToastState
import kotlinx.coroutines.CoroutineScope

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

    val channels
        get() = chatState.channels

    var user
        get() = chatState.user
        set(value) { chatState.user = value }

    var chosenChannelIndex by mutableIntStateOf(0)
    var chosenChannel: Channel
        get() = chatState.channels[chosenChannelIndex]
        set(value) {
            chosenChannelIndex = chatState.channels.indexOfFirst { it == value }
        }

    var lastMessageShownWithoutIME by mutableStateOf<Int?>(null)

    fun sendMessageFromUserInput() {
        if (chosenChannel.readOnly) return
        val content = chatInputState.text.toString()
        chatState.sendMessage(
            message = content,
            author = chatState.user,
            channel = chosenChannel
        )
        chatInputState.clearText()
    }
}
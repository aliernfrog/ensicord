package com.aliernfrog.ensicord.repository

import android.content.Context
import android.util.Log
import com.aliernfrog.ensicord.TAG
import com.aliernfrog.ensicord.data.Channel
import com.aliernfrog.ensicord.data.serializer.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import java.io.File

class ChannelRepository(
    context: Context
) {
    private val channelsPath = context.filesDir.path + "/channels"
    private var channelsFolder = File(channelsPath)

    private val _channels = MutableStateFlow(mapOf<String, Channel?>())
    private val _errors = MutableStateFlow(mapOf<String, Exception>())

    init {
        if (!channelsFolder.isDirectory) {
            channelsFolder.mkdirs()
            channelsFolder = File(channelsPath)
        }
    }

    suspend fun loadChannels(): Map<String, Channel?> = withContext(Dispatchers.IO) {
        val files = File(channelsPath).listFiles {
            it.isFile && it.name.endsWith(".json")
                    && (!_channels.value.contains(it.nameWithoutExtension))
        }
        val tempChannels = mutableMapOf<String, Channel?>()
        val tempErrors = mutableMapOf<String, Exception>()
        files?.forEach { file ->
            val id = file.nameWithoutExtension
            try {
                val content = file.readText()
                val channel = json.decodeFromString<Channel>(content)
                tempChannels[id] = channel
            } catch (e: Exception) {
                Log.e(TAG, "ChannelRepository/loadChannels: Failed to load channel $id", e)
                tempChannels[id] = null
                tempErrors[id] = e
            }
        }
        _channels.value = tempChannels
        _errors.value = tempErrors
        tempChannels
    }

    suspend fun saveChannel(channel: Channel) = withContext(Dispatchers.IO) {
        val file = File("$channelsPath/${channel.name}.json")
        val channelJson = json.encodeToString(channel)
        file.createNewFile()
        file.writeText(channelJson)
    }
}
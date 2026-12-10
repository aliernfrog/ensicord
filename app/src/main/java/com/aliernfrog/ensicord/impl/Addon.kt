package com.aliernfrog.ensicord.impl

import android.util.Log
import com.aliernfrog.ensicord.TAG
import com.aliernfrog.ensicord.data.AddonBridge
import com.aliernfrog.ensicord.data.AddonJSON
import com.aliernfrog.ensicord.data.AddonType
import com.aliernfrog.ensicord.data.Channel
import com.aliernfrog.ensicord.data.Message
import com.aliernfrog.ensicord.enum.EnsicordEvent
import com.dokar.quickjs.QuickJs
import com.dokar.quickjs.binding.define
import com.dokar.quickjs.binding.function
import com.google.gson.Gson
import io.github.aliernfrog.shared.di.getKoinInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

class Addon(
    val data: AddonJSON,
    var isPartial: Boolean = false
) {
    private lateinit var engine: QuickJs
    val meta = data.meta
    val url = "${meta.repo}/${meta.id}"

    val thumbnailURL = meta.thumbnail?.let { thumbnailPath ->
        "${meta.repo}/$thumbnailPath"
    }

    val generateLogMessage: (Any) -> String = {
        "[Addon] $url: $it"
    }

    suspend fun load(bridge: AddonBridge) {
        if (meta.type != AddonType.Behavior || data.loader.isNullOrBlank() || ::engine.isInitialized) return
        engine = QuickJs.create(Dispatchers.IO)

        engine.define("console") {
            function("log") { args ->
                Log.d(TAG, generateLogMessage(args.joinToString(" ")))
            }
            function("warn") { args ->
                Log.w(TAG, generateLogMessage(args.joinToString(" ")))
            }
            function("error") { args ->
                Log.e(TAG, generateLogMessage(args.joinToString(" ")))
            }
        }

        engine.define("ensicord") {
            define("ensi") {
                function("getName") { bridge.ensi.getName() }
                function("getAvatarModel") { bridge.ensi.getAvatarModel() }
                function("setName") { args ->
                    val name = args.getOrNull(0)
                    if (name is String) bridge.ensi.setName(name)
                    else throw IllegalArgumentException(generateLogMessage(
                        "Expected String in ensi.setName, received: ${
                            if (name != null) name::class.java.name else null
                        }"
                    ))
                }
                function("setAvatarModel") { args ->
                    val model = args.getOrNull(0) ?: throw NullPointerException(generateLogMessage(
                        "Passed null value to ensi.setAvatarModel"
                    ))
                    bridge.ensi.setAvatarModel(model)
                }
            }

            define("user") {
                function("getName") { bridge.user.getName() }
            }

            function("showToast") { args ->
                val text = args.getOrNull(0)
                if (text is String) bridge.showToast(text)
                else throw IllegalArgumentException(generateLogMessage(
                    "Expected String in showToast, received: ${
                        if (text != null) text::class.java.name else null
                    }"
                ))
            }
        }

        engine.function<Any?>("e__sendMessage") { args ->
            bridge.sendMessage(
                /*channelName =*/ args[0] as String,
                /*content =*/ args[1] as String
            )
        }

        engine.evaluate<Any?>("""
            let e__eventListeners = [];
            function e__channel(channel) {
                channel.sendMessage = (content) => e__sendMessage(channel.name, content);
                return channel;
            }
            ensicord.addEventListener = (eventName, callback) => {
                e__eventListeners.push([eventName, callback]);
            }
            ensicord.removeEventListener = (eventName) => {
                e__eventListeners = e__eventListeners.filter(([name]) => name != eventName);
            }
            
            (${data.loader})(ensicord);
        """.trimIndent())
    }

    suspend fun checkUpdates(): AddonJSON? = withContext(Dispatchers.IO) {
        try {
            val content = URL(url).readText()
            val json = getKoinInstance<Gson>().fromJson(content, AddonJSON::class.java)
            if (json.meta.type != meta.type) return@withContext null
            Log.d(TAG, "existing ${data.loader} - new ${json.loader}")
            when (json.meta.type) {
                AddonType.Dataset -> null // TODO
                AddonType.Behavior -> if (json.loader != data.loader) json else null
            }
        } catch (e: Exception) {
            Log.e(TAG, generateLogMessage("Failed to check for updates"), e)
            null
        }
    }

    suspend fun onEvent(event: EnsicordEvent, vararg args: Any) {
        if (!::engine.isInitialized) return

        val code = when (event) {
            EnsicordEvent.MessageSent -> {
                val message = args[0] as Message
                val channel = args[1] as Channel
                """
                    const message = ${message.asJSObject()};
                    message.channel = e__channel(${channel.asJSObject()});
                    e__eventListeners.filter(
                        ([eventName]) => eventName === "MessageSent"
                    ).forEach(([_, h]) => h(message));
                """.trimIndent()
            }
        }

        try {
            engine.evaluate<Any?>(
                "(() => { $code })()"
            )
        } catch (e: Exception) {
            Log.e(TAG, generateLogMessage(
                "${event.name} event listener caused an exception"
            ), e)
        }
    }

    fun unload() {
        engine.close()
    }
}
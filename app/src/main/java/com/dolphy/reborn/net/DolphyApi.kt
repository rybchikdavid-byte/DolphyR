package com.dolphy.reborn.net

import com.dolphy.reborn.data.ModConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class DolphyApi(private val config: () -> ModConfig) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    fun httpUrl(base: String): String {
        val trimmed = base.trim().trimEnd('/')
        if (trimmed.isEmpty()) return "https://api.dolphy.chat"
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun socketUrl(raw: String, base: String): String {
        val trimmed = raw.trim()
        if (trimmed.startsWith("ws://") || trimmed.startsWith("wss://")) return trimmed
        val http = if (trimmed.isEmpty()) httpUrl(base) else httpUrl(trimmed)
        return when {
            http.startsWith("https://") -> "wss://" + http.removePrefix("https://")
            http.startsWith("http://") -> "ws://" + http.removePrefix("http://")
            else -> http
        }
    }

    suspend fun ping(base: String = config().apiBaseUrl): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            val started = System.nanoTime()
            client.newCall(Request.Builder().url(httpUrl(base)).get().build()).execute().use { response ->
                if (!response.isSuccessful) error("HTTP ${response.code}")
                (System.nanoTime() - started) / 1_000_000
            }
        }
    }

    suspend fun probeSocket(url: String = config().wsUrl): Result<String> = runCatching {
        withTimeoutOrNull(8_000) { openSocket(url) } ?: error("Таймаут 8 с")
    }

    private suspend fun openSocket(url: String): String = suspendCancellableCoroutine { continuation ->
        val address = socketUrl(url, config().apiBaseUrl)
        val request = Request.Builder().url(address).build()
        val socket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (continuation.isActive) continuation.resume("соединение открыто")
                webSocket.close(1000, "probe")
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (continuation.isActive) continuation.resumeWithException(t)
            }
        })
        continuation.invokeOnCancellation { socket.cancel() }
    }
}

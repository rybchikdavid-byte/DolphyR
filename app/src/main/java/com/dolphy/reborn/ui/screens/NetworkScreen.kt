package com.dolphy.reborn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dolphy.reborn.DolphyApp
import com.dolphy.reborn.net.DolphyApi
import com.dolphy.reborn.ui.components.DolphyScreen
import com.dolphy.reborn.ui.components.SectionTitle
import com.dolphy.reborn.ui.theme.GlassCard
import kotlinx.coroutines.launch

@Composable
fun NetworkScreen(nav: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as DolphyApp
    val config by app.config.state.collectAsState()
    val scope = rememberCoroutineScope()

    var base by rememberSaveable(config.apiBaseUrl) { mutableStateOf(config.apiBaseUrl) }
    var socket by rememberSaveable(config.wsUrl) { mutableStateOf(config.wsUrl) }
    var busy by remember { mutableStateOf(false) }
    var status by rememberSaveable { mutableStateOf<String?>(null) }

    val api = remember { DolphyApi { app.config.state.value } }

    fun save() {
        val cleanBase = base.trim()
        val cleanSocket = socket.trim()
        if (cleanBase.isEmpty() || cleanSocket.isEmpty()) {
            status = "Оба адреса должны быть заполнены"
            return
        }
        app.config.update { it.copy(apiBaseUrl = cleanBase, wsUrl = cleanSocket) }
        base = cleanBase
        socket = cleanSocket
        status = "Сохранено. Новые запросы пойдут на этот сервер."
    }

    DolphyScreen(
        title = "Серверы",
        onBack = { nav.popBackStack() }
    ) {
        Text(
            text = "Адреса хранятся в конфиге и меняются без пересборки APK. " +
                "Можно указать свой revival-сервер Dolphy:R.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp, bottom = 10.dp)
        )

        SectionTitle("Подключение")
        GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            OutlinedTextField(
                value = base,
                onValueChange = { base = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("API Base URL") },
                placeholder = { Text("https://api.dolphy.chat") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
            )
            OutlinedTextField(
                value = socket,
                onValueChange = { socket = it },
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                label = { Text("WebSocket URL") },
                placeholder = { Text("wss://api.dolphy.chat/ws") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { save() }, enabled = !busy) {
                    Text("Сохранить")
                }
                OutlinedButton(
                    onClick = {
                        base = "https://api.dolphy.chat"
                        socket = "wss://api.dolphy.chat/ws"
                        status = "Поля вернулись к стандартным, нажмите «Сохранить»"
                    },
                    enabled = !busy
                ) {
                    Text("Сброс")
                }
            }
        }

        SectionTitle("Проверка")
        GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            busy = true
                            status = "Проверяю API…"
                            val result = api.ping(base)
                            status = result.fold(
                                onSuccess = { millis -> "API отвечает, ${millis} мс" },
                                onFailure = { error -> "API: ${error.message ?: "нет ответа"}" }
                            )
                            busy = false
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Проверить API")
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            busy = true
                            status = "Проверяю WebSocket…"
                            val result = api.probeSocket(socket)
                            status = result.fold(
                                onSuccess = { text -> "WebSocket: $text" },
                                onFailure = { error -> "WebSocket: ${error.message ?: "нет ответа"}" }
                            )
                            busy = false
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Проверить WS")
                }
            }
            if (busy) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                )
            }
            if (status != null) {
                Text(
                    text = status.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        SectionTitle("Сейчас в конфиге")
        GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 0.dp)) {
            Column {
                Text(
                    text = "API",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = config.apiBaseUrl,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "WebSocket",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    text = config.wsUrl,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        TextButton(
            onClick = {
                scope.launch {
                    app.config.update {
                        it.copy(
                            apiBaseUrl = "https://api.dolphy.chat",
                            wsUrl = "wss://api.dolphy.chat/ws"
                        )
                    }
                    base = "https://api.dolphy.chat"
                    socket = "wss://api.dolphy.chat/ws"
                    status = "Адреса сброшены"
                }
            },
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            Text("Вернуть стандартные адреса")
        }
    }
}

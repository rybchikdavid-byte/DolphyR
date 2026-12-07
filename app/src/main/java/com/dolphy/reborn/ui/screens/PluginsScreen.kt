package com.dolphy.reborn.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dolphy.reborn.DolphyApp
import com.dolphy.reborn.ui.components.DolphyScreen
import com.dolphy.reborn.ui.components.SectionTitle
import com.dolphy.reborn.ui.theme.GlassCard
import com.dolphy.reborn.ui.theme.LocalAccent
import kotlinx.coroutines.launch

@Composable
fun PluginsScreen(nav: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as DolphyApp
    val plugins by app.plugins.plugins.collectAsState()
    val logs by app.plugins.logs.collectAsState()
    val overrides by app.plugins.overrides.collectAsState()
    val scope = rememberCoroutineScope()
    val accent = LocalAccent.current
    var status by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }

    val importer = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            status = "Импортирую плагин…"
            app.plugins.importPlugin(uri)
                .onSuccess { id -> status = "Плагин «$id» добавлен и включён" }
                .onFailure { error -> status = "Ошибка: ${error.message}" }
        }
    }

    DolphyScreen(
        title = "Плагины",
        onBack = { nav.popBackStack() }
    ) {
        GlassCard(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Extension,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(
                        text = "Rhino JS-движок",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Плагины выполняются в песочнице без доступа к Java-классам.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Button(
                onClick = {
                    importer.launch(
                        arrayOf(
                            "application/javascript",
                            "text/javascript",
                            "text/plain",
                            "application/octet-stream"
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.UploadFile,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(8.dp))
                Text("Импортировать .js")
            }
        }

        if (status != null) {
            Text(
                text = status.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        SectionTitle("Установленные")
        if (plugins.isEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text(
                    text = "Пока пусто. Импортируйте .js — он появится здесь с тумблером и " +
                        "сможет менять акцент, радиус, прозрачность и баннер.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            plugins.forEach { plugin ->
                GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = plugin.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${plugin.id}.js · ${plugin.size} Б",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = plugin.enabled,
                            onCheckedChange = { enabled -> app.plugins.setEnabled(plugin.id, enabled) }
                        )
                        IconButton(onClick = { deleteId = plugin.id }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Удалить",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (overrides.banner != null) {
            SectionTitle("Баннер плагина")
            GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text(
                    text = overrides.banner.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Акцент: ${overrides.accent?.let { colourText(it) } ?: "без изменений"} · " +
                        "радиус: ${overrides.cornerRadius?.toInt() ?: "—"} · " +
                        "прозрачность: ${overrides.opacity?.let { "${(it * 100).toInt()}%" } ?: "—"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        SectionTitle("API плагина")
        GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Text(
                text = """
                    // Первая строка — имя плагина
                    dolphy.setAccent("#FF2D95");
                    dolphy.setCornerRadius(28);
                    dolphy.setOpacity(0.72);
                    dolphy.setBanner("Мой плагин активен");
                    dolphy.log("загружен");
                    dolphy.toast("Привет из плагина");
                """.trimIndent(),
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = MaterialTheme.typography.bodySmall.lineHeight
            )
            Text(
                text = "Значения применяются при включении и перезагрузке плагинов. " +
                    "Выключение возвращает настройки мода.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        SectionTitle("Журнал")
        GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 0.dp)) {
            if (logs.isEmpty()) {
                Text(
                    text = "Событий пока нет.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    logs.forEach { line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = if (line.contains("crash")) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
        Spacer(Modifier.size(20.dp))
        Text(
            text = "Каталог плагинов: files/plugins. Плагины не имеют доступа к сети по умолчанию — " +
                "только к API dolphy.*.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )
    }

    val pending = plugins.firstOrNull { it.id == deleteId }
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text("Удалить плагин?") },
            text = { Text("«${pending.name}» и его файл будут удалены.") },
            confirmButton = {
                TextButton(onClick = {
                    app.plugins.remove(pending.id)
                    deleteId = null
                    status = "Плагин удалён"
                }) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { deleteId = null }) { Text("Отмена") }
            }
        )
    }
}

private fun colourText(value: Long): String =
    "#" + (value and 0xFFFFFFFFL).toString(16).uppercase().padStart(8, '0')

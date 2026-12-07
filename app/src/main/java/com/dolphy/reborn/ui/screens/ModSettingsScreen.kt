package com.dolphy.reborn.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dolphy.reborn.DolphyApp
import com.dolphy.reborn.ui.components.DolphyScreen
import com.dolphy.reborn.ui.components.SectionTitle
import com.dolphy.reborn.ui.components.SettingRow
import com.dolphy.reborn.ui.theme.GlassCard
import com.dolphy.reborn.util.IconSwitcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ModSettingsScreen(nav: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as DolphyApp
    val config by app.config.state.collectAsState()
    val scope = rememberCoroutineScope()
    var status by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmReset by rememberSaveable { mutableStateOf(false) }

    fun toast(text: String) {
        status = text
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val payload = app.config.exportJson()
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        output.write(payload.toByteArray())
                    } ?: error("Нет доступа к файлу")
                }
            }
            result.onSuccess { toast("Конфиг сохранён в выбранный файл") }
                .onFailure { toast("Ошибка экспорта: ${it.message}") }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
            }
            if (text.isNullOrBlank()) {
                toast("Не удалось прочитать файл")
                return@launch
            }
            app.config.importJson(text)
                .onSuccess { imported ->
                    IconSwitcher.apply(context, imported.activeIcon)
                    toast("Конфиг импортирован")
                }
                .onFailure { toast("Ошибка импорта: ${it.message}") }
        }
    }

    DolphyScreen(
        title = "Dolphy:R Mod Settings",
        onBack = { nav.popBackStack() }
    ) {
        GlassCard(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Dolphy:R",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "reborn · mod build 1.0.0",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "M3",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "Всё ниже применяется сразу и сохраняется в JSON через DataStore. " +
                    "Настройки можно перенести одним файлом.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        SectionTitle("Внешний вид")
        SettingRow(
            title = "Стили и Liquid Glass",
            subtitle = "Тема, блюр, радиус, прозрачность, акцент",
            onClick = { nav.navigate("appearance") }
        )
        SettingRow(
            title = "Шрифты и типографика",
            subtitle = "Свой .ttf / .otf, размер, отступы",
            onClick = { nav.navigate("typography") }
        )
        SettingRow(
            title = "Иконка приложения",
            subtitle = "4 варианта через activity-alias",
            onClick = { nav.navigate("icons") }
        )

        SectionTitle("Сеть")
        SettingRow(
            title = "Серверы",
            subtitle = "API Base URL и WebSocket без пересборки",
            onClick = { nav.navigate("network") }
        )

        SectionTitle("Расширения")
        SettingRow(
            title = "Плагины .js",
            subtitle = "Rhino, включение, журнал, API",
            onClick = { nav.navigate("plugins") }
        )

        SectionTitle("Конфигурация")
        SettingRow(
            title = "Экспорт конфига",
            subtitle = "Один JSON-файл со всеми настройками",
            onClick = { exportLauncher.launch("dolphy-reborn-config.json") }
        )
        SettingRow(
            title = "Импорт конфига",
            subtitle = "Заменить настройки из JSON",
            onClick = {
                importLauncher.launch(
                    arrayOf("application/json", "text/plain", "application/octet-stream")
                )
            }
        )
        SettingRow(
            title = "Сбросить всё",
            subtitle = "Вернуть стандартные значения",
            onClick = { confirmReset = true }
        )

        if (status != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = status.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.RestartAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Тема: ${config.themeMode.name.lowercase()} · радиус ${config.cornerRadius.toInt()}dp · " +
                        "шрифт ${if (config.fontPath == null) "системный" else "свой"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 10.dp)
                )
            }
            Spacer(Modifier.size(6.dp))
            Text(
                text = "Dolphy:R — независимый open-source клиент. Не связан с официальным Dolphy.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Сбросить настройки?") },
            text = { Text("Тема, шрифт, серверы, иконка и плагины вернутся к значениям по умолчанию.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    scope.launch {
                        app.config.reset()
                        IconSwitcher.apply(context, "default")
                        toast("Настройки сброшены")
                    }
                }) { Text("Сбросить") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Отмена") }
            }
        )
    }
}

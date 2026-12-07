package com.dolphy.reborn.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.dolphy.reborn.ui.components.SliderRow
import com.dolphy.reborn.ui.theme.GlassCard
import com.dolphy.reborn.util.FontStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TypographyScreen(nav: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as DolphyApp
    val config by app.config.state.collectAsState()
    val scope = rememberCoroutineScope()
    var status by rememberSaveable { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            status = "Читаю шрифт…"
            val result = withContext(Dispatchers.IO) { FontStore.import(context, uri) }
            result.onSuccess { path ->
                app.config.update { it.copy(fontPath = path) }
                status = "Шрифт применён: ${path.substringAfterLast('/')}"
            }.onFailure { error ->
                status = "Не получилось: ${error.message}"
            }
        }
    }

    DolphyScreen(
        title = "Шрифты и типографика",
        onBack = { nav.popBackStack() }
    ) {
        GlassCard(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
            Text(
                text = "Свой шрифт",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = config.fontPath?.substringAfterLast('/') ?: "Сейчас используется системный шрифт",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = {
                    picker.launch(
                        arrayOf(
                            "font/ttf",
                            "font/otf",
                            "application/x-font-ttf",
                            "application/x-font-opentype",
                            "application/octet-stream"
                        )
                    )
                }) {
                    Text("Выбрать .ttf / .otf")
                }
                Spacer(Modifier.size(8.dp))
                TextButton(
                    onClick = {
                        app.config.update { it.copy(fontPath = null) }
                        status = "Возвращён системный шрифт"
                    },
                    enabled = config.fontPath != null
                ) {
                    Text("Системный")
                }
            }
            Text(
                text = "Файл копируется во внутреннее хранилище приложения и применяется без перезапуска.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        if (status != null) {
            Text(
                text = status.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        SectionTitle("Размер и ритм")
        GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            SliderRow(
                title = "Масштаб шрифта",
                value = config.fontScale,
                range = 0.8f..1.6f,
                valueLabel = "${(config.fontScale * 100).toInt()} %",
                onValueChange = { value -> app.config.update { it.copy(fontScale = value) } }
            )
            SliderRow(
                title = "Отступы по краям",
                value = config.contentPadding,
                range = 4f..32f,
                valueLabel = "${config.contentPadding.toInt()} dp",
                onValueChange = { value -> app.config.update { it.copy(contentPadding = value) } }
            )
        }

        SectionTitle("Предпросмотр")
        GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Text(
                text = "Dolphy:R",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Съешь ещё этих мягких французских булок, да выпей чаю. 0123456789",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                text = "The quick brown fox jumps over the lazy dog",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        Spacer(Modifier.size(20.dp))
    }
}

package com.dolphy.reborn.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dolphy.reborn.DolphyApp
import com.dolphy.reborn.data.ThemeMode
import com.dolphy.reborn.ui.components.ColourDot
import com.dolphy.reborn.ui.components.DolphyScreen
import com.dolphy.reborn.ui.components.PreviewBox
import com.dolphy.reborn.ui.components.SectionTitle
import com.dolphy.reborn.ui.components.SliderRow
import com.dolphy.reborn.ui.components.SwitchRow
import com.dolphy.reborn.ui.theme.GlassCard
import com.dolphy.reborn.ui.theme.LocalModConfig

private data class ThemeOption(
    val mode: ThemeMode,
    val title: String,
    val subtitle: String,
    val swatch: List<Color>
)

private val themeOptions = listOf(
    ThemeOption(
        ThemeMode.LIQUID_GLASS,
        "Liquid Glass",
        "Матовое стекло, блюр RenderEffect и градиентные блики",
        listOf(Color(0xFF1DE9B6), Color(0xFF7C4DFF))
    ),
    ThemeOption(
        ThemeMode.DYNAMIC,
        "Material You",
        "Палитра обоев на Android 12+",
        listOf(Color(0xFF6750A4), Color(0xFFD0BCFF))
    ),
    ThemeOption(
        ThemeMode.AMOLED,
        "AMOLED",
        "Чистый чёрный и максимальная контрастность",
        listOf(Color.Black, Color(0xFF39FF88))
    ),
    ThemeOption(
        ThemeMode.RETRO,
        "Retro",
        "Тёплая бумага и винтажные оттенки",
        listOf(Color(0xFFF3EEDC), Color(0xFF8D6E63))
    )
)

private val accents = listOf(
    0xFF39FF88,
    0xFF1DE9B6,
    0xFF7C4DFF,
    0xFFFF4081,
    0xFF00B0FF,
    0xFFFFB300,
    0xFFFF5252
)

@Composable
fun AppearanceScreen(nav: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as DolphyApp
    val config by app.config.state.collectAsState()
    val accent = LocalModConfig.current

    DolphyScreen(
        title = "Стиль и Liquid Glass",
        onBack = { nav.popBackStack() }
    ) {
        SectionTitle("Тема")
        themeOptions.forEach { option ->
            ThemeCard(
                option = option,
                selected = config.themeMode == option.mode,
                onClick = { app.config.update { it.copy(theme = option.mode.name) } }
            )
        }

        if (config.themeMode == ThemeMode.DYNAMIC) {
            SwitchRow(
                title = "Динамические цвета",
                subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    "Подхватывать палитру обоев"
                } else {
                    "Доступно с Android 12, сейчас используется стеклянная палитра"
                },
                checked = config.dynamicColor,
                onCheckedChange = { enabled ->
                    app.config.update { it.copy(dynamicColor = enabled) }
                }
            )
        }

        SectionTitle("Геометрия и материалы")
        GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            SliderRow(
                title = "Радиус скругления",
                value = config.cornerRadius,
                range = 0f..32f,
                valueLabel = "${config.cornerRadius.toInt()} dp",
                onValueChange = { value -> app.config.update { it.copy(cornerRadius = value) } }
            )
            SliderRow(
                title = "Прозрачность элементов",
                value = config.opacity,
                range = 0f..1f,
                valueLabel = "${(config.opacity * 100).toInt()} %",
                onValueChange = { value -> app.config.update { it.copy(opacity = value) } }
            )
            SliderRow(
                title = "Интенсивность блюра",
                value = config.blur,
                range = 0f..48f,
                valueLabel = "${config.blur.toInt()} dp",
                onValueChange = { value -> app.config.update { it.copy(blur = value) } }
            )
            Text(
                text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    "Настоящий блюр работает через RenderEffect, Android 12+."
                } else {
                    "На этой версии Android блюр заменён полупрозрачными градиентами."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SectionTitle("Акцент")
        GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ColourDot(
                    colour = MaterialTheme.colorScheme.primary,
                    selected = config.accentOverride == null,
                    onClick = { app.config.update { it.copy(accentOverride = null) } }
                )
                accents.forEach { value ->
                    ColourDot(
                        colour = Color(value),
                        selected = config.accentOverride == value,
                        onClick = { app.config.update { it.copy(accentOverride = value) } }
                    )
                }
            }
            Text(
                text = if (config.themeMode == ThemeMode.RETRO) {
                    "В ретро-теме акцент фиксированный, палитра сохранена для других тем."
                } else {
                    "Выбранный акцент применяется к кнопкам, иконкам и подсветке."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        SectionTitle("Предпросмотр")
        PreviewBox("Так выглядит карточка в ${accent.themeMode.name.lowercase()}")
        Spacer(Modifier.size(20.dp))
    }
}

@Composable
private fun ThemeCard(option: ThemeOption, selected: Boolean, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Brush.linearGradient(option.swatch))
            )
            Spacer(Modifier.size(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = option.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = option.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            RadioButton(selected = selected, onClick = onClick)
        }
    }
}

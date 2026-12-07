package com.dolphy.reborn.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dolphy.reborn.DolphyApp
import com.dolphy.reborn.R
import com.dolphy.reborn.ui.components.DolphyScreen
import com.dolphy.reborn.ui.components.SectionTitle
import com.dolphy.reborn.ui.theme.GlassCard
import com.dolphy.reborn.util.IconOption
import com.dolphy.reborn.util.IconSwitcher

private fun iconRes(id: String): Int = when (id) {
    "gta6" -> R.drawable.ic_launcher_gta6
    "retro" -> R.drawable.ic_launcher_retro
    "minimal" -> R.drawable.ic_launcher_minimal
    else -> R.drawable.ic_launcher_default
}

@Composable
fun IconsScreen(nav: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as DolphyApp
    val config by app.config.state.collectAsState()
    var status by rememberSaveable { mutableStateOf<String?>(null) }

    DolphyScreen(
        title = "Иконка приложения",
        onBack = { nav.popBackStack() }
    ) {
        Text(
            text = "В манифесте четыре activity-alias. Включён всегда ровно один, поэтому " +
                "второй ярлык не появляется. Переключение идёт через PackageManager.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
        )

        SectionTitle("Варианты")
        IconSwitcher.options.forEach { option ->
            IconCard(
                option = option,
                selected = config.activeIcon == option.id,
                onClick = {
                    IconSwitcher.apply(context, option.id)
                    app.config.update { it.copy(activeIcon = option.id) }
                    status = "Включена иконка «${option.title}». Если лаунчер не обновил ярлык, " +
                        "перезапустите его или добавьте виджет заново."
                }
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

        Spacer(Modifier.size(16.dp))
        Text(
            text = "Иконки — векторные XML (GTA 6-стиль использует aapt-градиенты). " +
                "После импорта конфига иконка применяется автоматически.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )
    }
}

@Composable
private fun IconCard(option: IconOption, selected: Boolean, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(iconRes(option.id)),
                contentDescription = option.title,
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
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

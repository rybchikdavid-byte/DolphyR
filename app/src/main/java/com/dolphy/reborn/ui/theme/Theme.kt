package com.dolphy.reborn.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.dolphy.reborn.data.ModConfig
import com.dolphy.reborn.data.ThemeMode
import java.io.File

val LocalModConfig = staticCompositionLocalOf { ModConfig() }
val LocalAccent = staticCompositionLocalOf { Color(0xFF39FF88) }
val LocalPluginBanner = staticCompositionLocalOf<String?> { null }

private fun glassScheme(accent: Color) = darkColorScheme(
    primary = accent,
    onPrimary = Color(0xFF04150D),
    primaryContainer = accent.copy(alpha = 0.22f),
    onPrimaryContainer = Color(0xFFD7FFE9),
    secondary = Color(0xFF7C4DFF),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2A1B4D),
    onSecondaryContainer = Color(0xFFE7DEFF),
    background = Color(0xFF060B09),
    onBackground = Color(0xFFE6F3EC),
    surface = Color(0xFF0C1411),
    onSurface = Color(0xFFE6F3EC),
    surfaceVariant = Color(0xFF16211C),
    onSurfaceVariant = Color(0xFFA9BDB2),
    outline = Color(0xFF2C3B34),
    error = Color(0xFFFF5252),
    onError = Color(0xFF1A0000)
)

private fun amoledScheme(accent: Color) = darkColorScheme(
    primary = accent,
    onPrimary = Color.Black,
    primaryContainer = accent.copy(alpha = 0.18f),
    onPrimaryContainer = accent,
    secondary = Color(0xFFB388FF),
    onSecondary = Color.Black,
    background = Color.Black,
    onBackground = Color(0xFFF2F2F2),
    surface = Color.Black,
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF0E0E0E),
    onSurfaceVariant = Color(0xFFBDBDBD),
    outline = Color(0xFF2A2A2A),
    error = Color(0xFFFF5252),
    onError = Color.Black
)

private fun retroScheme() = lightColorScheme(
    primary = Color(0xFF00695C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFDB),
    onPrimaryContainer = Color(0xFF00251F),
    secondary = Color(0xFF8D6E63),
    onSecondary = Color.White,
    background = Color(0xFFF3EEDC),
    onBackground = Color(0xFF2B2B2B),
    surface = Color(0xFFFFFBF0),
    onSurface = Color(0xFF2B2B2B),
    surfaceVariant = Color(0xFFE6DFC8),
    onSurfaceVariant = Color(0xFF4A4A4A),
    outline = Color(0xFF8C8570),
    error = Color(0xFFB71C1C),
    onError = Color.White
)

private fun Typography.withFamily(family: FontFamily) = Typography(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family)
)

private fun loadFontFamily(path: String?): FontFamily? {
    if (path.isNullOrBlank()) return null
    val file = File(path)
    if (!file.exists() || file.length() == 0L) return null
    return runCatching { FontFamily(Font(file)) }.getOrNull()
}

@Composable
fun DolphyTheme(config: ModConfig, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val accent = config.accentOverride?.let { Color(it) } ?: Color(0xFF39FF88)

    val scheme = when (config.themeMode) {
        ThemeMode.DYNAMIC ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && config.dynamicColor) {
                dynamicDarkColorScheme(context)
            } else {
                glassScheme(accent)
            }
        ThemeMode.AMOLED -> amoledScheme(accent)
        ThemeMode.RETRO -> retroScheme()
        ThemeMode.LIQUID_GLASS -> glassScheme(accent)
    }

    val family = remember(config.fontPath) { loadFontFamily(config.fontPath) }
    val typography = remember(family) {
        if (family == null) Typography() else Typography().withFamily(family)
    }

    val base = config.cornerRadius.dp
    val shapes = remember(base) {
        Shapes(
            extraSmall = RoundedCornerShape(base * 0.25f),
            small = RoundedCornerShape(base * 0.5f),
            medium = RoundedCornerShape(base * 0.75f),
            large = RoundedCornerShape(base),
            extraLarge = RoundedCornerShape(base * 1.25f)
        )
    }

    CompositionLocalProvider(
        LocalModConfig provides config,
        LocalAccent provides accent
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}

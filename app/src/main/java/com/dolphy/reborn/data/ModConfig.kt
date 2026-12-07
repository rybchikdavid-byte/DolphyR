package com.dolphy.reborn.data

import kotlinx.serialization.Serializable

enum class ThemeMode {
    LIQUID_GLASS,
    DYNAMIC,
    AMOLED,
    RETRO
}

@Serializable
data class ModConfig(
    val theme: String = ThemeMode.LIQUID_GLASS.name,
    val dynamicColor: Boolean = true,
    val cornerRadius: Float = 20f,
    val opacity: Float = 0.55f,
    val blur: Float = 24f,
    val fontScale: Float = 1f,
    val contentPadding: Float = 16f,
    val apiBaseUrl: String = "https://api.dolphy.chat",
    val wsUrl: String = "wss://api.dolphy.chat/ws",
    val activeIcon: String = "default",
    val fontPath: String? = null,
    val accentOverride: Long? = null,
    val reduceMotion: Boolean = false,
    val plugins: Map<String, Boolean> = emptyMap()
) {
    val themeMode: ThemeMode
        get() = runCatching { ThemeMode.valueOf(theme) }.getOrDefault(ThemeMode.LIQUID_GLASS)
}

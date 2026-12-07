package com.dolphy.reborn.plugins

import com.dolphy.reborn.data.ModConfig

data class PluginOverrides(
    val accent: Long? = null,
    val cornerRadius: Float? = null,
    val opacity: Float? = null,
    val banner: String? = null
)

fun ModConfig.withOverrides(overrides: PluginOverrides): ModConfig = copy(
    accentOverride = overrides.accent ?: accentOverride,
    cornerRadius = overrides.cornerRadius ?: cornerRadius,
    opacity = overrides.opacity ?: opacity
)

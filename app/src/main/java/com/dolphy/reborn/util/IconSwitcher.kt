package com.dolphy.reborn.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

data class IconOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val alias: String
)

object IconSwitcher {

    val options = listOf(
        IconOption("default", "Dolphy:R", "Стандартная неоновая «D»", "com.dolphy.reborn.AliasDefault"),
        IconOption("gta6", "Neon / GTA 6", "Розово-оранжевый градиент и неон", "com.dolphy.reborn.AliasGta6"),
        IconOption("retro", "Retro", "Пиксельная рамка и тёплые цвета", "com.dolphy.reborn.AliasRetro"),
        IconOption("minimal", "Minimal", "Тонкий контур на чёрном", "com.dolphy.reborn.AliasMinimal")
    )

    fun apply(context: Context, id: String) {
        val manager = context.packageManager
        options.forEach { option ->
            val state = if (option.id == id) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            runCatching {
                manager.setComponentEnabledSetting(
                    ComponentName(context.packageName, option.alias),
                    state,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
    }
}

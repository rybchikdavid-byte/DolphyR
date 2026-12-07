package com.dolphy.reborn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.dolphy.reborn.plugins.withOverrides
import com.dolphy.reborn.ui.DolphyNavHost
import com.dolphy.reborn.ui.theme.DolphyTheme
import com.dolphy.reborn.ui.theme.LocalPluginBanner

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as DolphyApp
        setContent {
            val config by app.config.state.collectAsState()
            val overrides by app.plugins.overrides.collectAsState()
            val effective = remember(config, overrides) { config.withOverrides(overrides) }
            DolphyTheme(effective) {
                val density = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(density.density, effective.fontScale),
                    LocalPluginBanner provides overrides.banner
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = Color.Transparent
                    ) {
                        DolphyNavHost()
                    }
                }
            }
        }
    }
}

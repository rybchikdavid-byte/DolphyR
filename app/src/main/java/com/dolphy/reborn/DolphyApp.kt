package com.dolphy.reborn

import android.app.Application
import com.dolphy.reborn.data.ConfigRepository
import com.dolphy.reborn.plugins.PluginEngine

class DolphyApp : Application() {

    lateinit var config: ConfigRepository
        private set

    lateinit var plugins: PluginEngine
        private set

    override fun onCreate() {
        super.onCreate()
        config = ConfigRepository(this)
        plugins = PluginEngine(this, config)
    }
}

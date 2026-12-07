package com.dolphy.reborn.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

private val Context.configStore: DataStore<Preferences> by preferencesDataStore(name = "dolphy_config")

class ConfigRepository(private val context: Context) {

    private val configKey = stringPreferencesKey("config_json")
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(ModConfig())
    val state: StateFlow<ModConfig> = _state.asStateFlow()

    private val stored: Flow<ModConfig> = context.configStore.data.map { prefs ->
        val raw = prefs[configKey]
        if (raw == null) {
            ModConfig()
        } else {
            runCatching { json.decodeFromString(ModConfig.serializer(), raw) }.getOrDefault(ModConfig())
        }
    }

    init {
        scope.launch {
            stored.collect { _state.value = it }
        }
    }

    fun update(block: (ModConfig) -> ModConfig) {
        val next = block(_state.value)
        _state.value = next
        scope.launch { persist(next) }
    }

    suspend fun save(config: ModConfig) {
        _state.value = config
        persist(config)
    }

    private suspend fun persist(config: ModConfig) {
        context.configStore.edit { prefs ->
            prefs[configKey] = json.encodeToString(ModConfig.serializer(), config)
        }
    }

    fun exportJson(): String = json.encodeToString(ModConfig.serializer(), _state.value)

    suspend fun importJson(text: String): Result<ModConfig> = runCatching {
        val parsed = json.decodeFromString(ModConfig.serializer(), text)
        save(parsed)
        parsed
    }

    suspend fun reset() {
        save(ModConfig())
    }
}

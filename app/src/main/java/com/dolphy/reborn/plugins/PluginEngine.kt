package com.dolphy.reborn.plugins

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.widget.Toast
import com.dolphy.reborn.data.ConfigRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.mozilla.javascript.BaseFunction
import org.mozilla.javascript.Scriptable
import org.mozilla.javascript.ScriptableObject
import org.mozilla.javascript.Undefined
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import org.mozilla.javascript.Context as RhinoContext

data class PluginInfo(
    val id: String,
    val name: String,
    val enabled: Boolean,
    val size: Long
)

class PluginEngine(
    private val context: Context,
    private val config: ConfigRepository
) {

    private val directory: File = File(context.filesDir, "plugins").apply { mkdirs() }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    private val _plugins = MutableStateFlow<List<PluginInfo>>(emptyList())
    val plugins: StateFlow<List<PluginInfo>> = _plugins.asStateFlow()

    private val _overrides = MutableStateFlow(PluginOverrides())
    val overrides: StateFlow<PluginOverrides> = _overrides.asStateFlow()

    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs: StateFlow<List<String>> = _logs.asStateFlow()

    private var lastEnabled: Map<String, Boolean>? = null

    init {
        refresh(config.state.value.plugins)
        scope.launch {
            config.state.collect { cfg ->
                refresh(cfg.plugins)
                if (cfg.plugins != lastEnabled) {
                    lastEnabled = cfg.plugins
                    reload()
                }
            }
        }
    }

    fun directory(): File = directory

    suspend fun importPlugin(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val display = queryName(uri) ?: "plugin.js"
            val source = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: error("Не удалось открыть файл")
            if (source.isBlank()) error("Файл плагина пуст")

            val base = display.substringBeforeLast('.').ifBlank { "plugin" }
                .replace(Regex("[^A-Za-z0-9_\\-]"), "_")
                .take(32)
                .ifBlank { "plugin" }
            var id = base
            var index = 2
            while (File(directory, "$id.js").exists()) {
                id = "${base}_$index"
                index++
            }

            File(directory, "$id.js").writeText(source)
            config.update { it.copy(plugins = it.plugins + (id to true)) }
            refresh(config.state.value.plugins)

            val line = "импорт: $id (${source.length} символов)"
            addLog(line)
            id
        }
    }

    fun setEnabled(id: String, enabled: Boolean) {
        config.update { it.copy(plugins = it.plugins + (id to enabled)) }
        refresh(config.state.value.plugins)
    }

    fun remove(id: String) {
        File(directory, "$id.js").delete()
        config.update { it.copy(plugins = it.plugins - id) }
        refresh(config.state.value.plugins)
        addLog("удалён: $id")
    }

    fun reload() {
        executor.execute {
            _overrides.value = PluginOverrides()
            val builder = OverrideBuilder()
            val enabled = _plugins.value.filter { it.enabled }
            if (enabled.isEmpty()) {
                addLog("активных плагинов нет")
                return@execute
            }
            for (plugin in enabled) {
                try {
                    runPlugin(plugin.id, builder)
                    addLog("ok: ${plugin.name}")
                } catch (t: Throwable) {
                    addLog("crash: ${plugin.name}: ${t.message ?: t.javaClass.simpleName}")
                }
            }
            _overrides.value = builder.build()
        }
    }

    private fun refresh(enabled: Map<String, Boolean>) {
        val files = directory.listFiles { file -> file.isFile && file.name.endsWith(".js") }
            ?.sortedBy { it.name.lowercase(Locale.US) }
            ?: emptyList()
        _plugins.value = files.map { file ->
            val id = file.nameWithoutExtension
            PluginInfo(
                id = id,
                name = displayName(file),
                enabled = enabled[id] == true,
                size = file.length()
            )
        }
    }

    private fun runPlugin(id: String, builder: OverrideBuilder) {
        val file = File(directory, "$id.js")
        if (!file.exists()) return
        val source = file.readText()
        val rhino = RhinoContext.enter()
        try {
            rhino.optimizationLevel = -1
            rhino.languageVersion = RhinoContext.VERSION_ES6
            val scope = rhino.initSafeStandardObjects()
            val api = ScriptableObject()
            api.setPrototype(ScriptableObject.getObjectPrototype(scope))
            api.defineProperty("version", "1.0.0", ScriptableObject.READONLY)
            api.defineProperty("setAccent", fn("setAccent") { args ->
                parseColour(args?.getOrNull(0))?.let { builder.accent = it }
                Undefined.instance
            }, ScriptableObject.READONLY)
            api.defineProperty("setCornerRadius", fn("setCornerRadius") { args ->
                val value = number(args?.getOrNull(0))
                if (!value.isNaN()) builder.cornerRadius = value.toFloat().coerceIn(0f, 32f)
                Undefined.instance
            }, ScriptableObject.READONLY)
            api.defineProperty("setOpacity", fn("setOpacity") { args ->
                val value = number(args?.getOrNull(0))
                if (!value.isNaN()) builder.opacity = value.toFloat().coerceIn(0f, 1f)
                Undefined.instance
            }, ScriptableObject.READONLY)
            api.defineProperty("setBanner", fn("setBanner") { args ->
                val text = RhinoContext.toString(args?.getOrNull(0)).trim().take(120)
                builder.banner = if (text.isBlank()) null else text
                Undefined.instance
            }, ScriptableObject.READONLY)
            api.defineProperty("log", fn("log") { args ->
                addLog("$id: ${RhinoContext.toString(args?.getOrNull(0))}")
                Undefined.instance
            }, ScriptableObject.READONLY)
            api.defineProperty("toast", fn("toast") { args ->
                val text = RhinoContext.toString(args?.getOrNull(0)).take(160)
                main.post { Toast.makeText(context, text, Toast.LENGTH_SHORT).show() }
                Undefined.instance
            }, ScriptableObject.READONLY)
            ScriptableObject.putProperty(scope, "dolphy", api)
            rhino.evaluateString(scope, source, id, 1, null)
        } finally {
            RhinoContext.exit()
        }
    }

    private fun fn(name: String, body: (Array<Any?>?) -> Any?): BaseFunction =
        object : BaseFunction() {
            override fun getFunctionName(): String = name

            override fun call(
                cx: RhinoContext?,
                scope: Scriptable?,
                thisObj: Scriptable?,
                args: Array<Any?>?
            ): Any? = body(args)
        }

    private fun number(value: Any?): Double = when (value) {
        null -> Double.NaN
        is Number -> value.toDouble()
        else -> RhinoContext.toNumber(value)
    }

    private fun parseColour(value: Any?): Long? {
        if (value == null) return null
        if (value is Number) return value.toLong() and 0xFFFFFFFFL
        val text = RhinoContext.toString(value).trim().removePrefix("#")
        if (text.isEmpty() || text.length > 8) return null
        val parsed = text.toLongOrNull(16) ?: return null
        return if (text.length <= 6) 0xFF000000L or parsed else parsed and 0xFFFFFFFFL
    }

    private fun queryName(uri: Uri): String? =
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }

    private fun displayName(file: File): String {
        val first = runCatching { file.bufferedReader().use { it.readLine() } }.getOrNull()
        val cleaned = first?.trim()
            ?.removePrefix("//")
            ?.trim()
            ?.removePrefix("@name")
            ?.trim()
            ?: ""
        return if (cleaned.isNotEmpty() && cleaned.length <= 40) cleaned else file.nameWithoutExtension
    }

    private fun addLog(line: String) {
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        _logs.update { current -> (listOf("[$stamp] $line") + current).take(40) }
    }

    private class OverrideBuilder {
        var accent: Long? = null
        var cornerRadius: Float? = null
        var opacity: Float? = null
        var banner: String? = null

        fun build() = PluginOverrides(
            accent = accent,
            cornerRadius = cornerRadius,
            opacity = opacity,
            banner = banner
        )
    }
}

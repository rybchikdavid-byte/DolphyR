package com.dolphy.reborn.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

object FontStore {

    fun import(context: Context, uri: Uri): Result<String> = runCatching {
        val directory = File(context.filesDir, "fonts").apply { mkdirs() }
        val display = queryName(context, uri) ?: "font.ttf"
        val extension = display.substringAfterLast('.', "ttf").lowercase()
        val safeExtension = if (extension == "otf") "otf" else "ttf"

        val target = File(directory, "font_${System.currentTimeMillis()}.$safeExtension")
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        } ?: error("Не удалось прочитать файл")

        try {
            if (target.length() < 4L) error("Файл слишком маленький")
            val header = ByteArray(4)
            val read = target.inputStream().use { it.read(header) }
            if (read < 4) error("Файл повреждён")
            val tag = String(header, Charsets.ISO_8859_1)
            val valid = tag == "OTTO" || tag == "true" || tag == "ttcf" ||
                (header[0] == 0.toByte() && header[1] == 1.toByte())
            if (!valid) error("Это не шрифт .ttf или .otf")
        } catch (t: Throwable) {
            target.delete()
            throw t
        }

        directory.listFiles { file -> file.isFile && file.name.startsWith("font_") && file != target }
            ?.forEach { it.delete() }

        target.absolutePath
    }

    private fun queryName(context: Context, uri: Uri): String? =
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
}

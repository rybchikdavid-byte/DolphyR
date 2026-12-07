package com.dolphy.reborn.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Chat(
    val id: String,
    val name: String,
    val last: String,
    val time: String,
    val colour: Long
)

data class Message(
    val id: Long,
    val text: String,
    val mine: Boolean,
    val time: String
)

object ChatStore {

    private val palette = listOf(
        0xFF1DE9B6,
        0xFF7C4DFF,
        0xFFFF4081,
        0xFF00B0FF,
        0xFFFFB300,
        0xFF00E676
    )

    val chats = mutableStateListOf(
        Chat("1", "Anna", "Сборка собралась, проверяй", "12:40", palette[0]),
        Chat("2", "Dolphy Devs", "Новый билд в релизах", "11:15", palette[1]),
        Chat("3", "Кирилл", "Скинь конфиг, который экспортировал", "10:02", palette[2]),
        Chat("4", "MargyT", "Плагин работает, спасибо", "Вчера", palette[3]),
        Chat("5", "Ретро-чат", "Стиль 2007-го включён", "Вчера", palette[4])
    )

    private val threads = mutableStateMapOf<String, SnapshotStateList<Message>>()
    private var counter = 1000L

    fun messages(chatId: String): SnapshotStateList<Message> = threads.getOrPut(chatId) {
        mutableStateListOf(
            Message(1, "Это локальный демо-диалог Dolphy:R.", false, "12:30"),
            Message(2, "Сообщения живут на телефоне и никуда не отправляются.", false, "12:31")
        )
    }

    fun send(chatId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        messages(chatId).add(Message(counter++, clean, true, now()))
        val index = chats.indexOfFirst { it.id == chatId }
        if (index >= 0) {
            chats[index] = chats[index].copy(last = clean, time = now())
        }
    }

    fun addChat(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val id = (chats.maxOfOrNull { it.id.toLongOrNull() ?: 0L } ?: 0L).plus(1).toString()
        chats.add(
            0,
            Chat(
                id = id,
                name = clean,
                last = "Новый диалог",
                time = now(),
                colour = palette[Math.floorMod(clean.hashCode(), palette.size)]
            )
        )
    }

    private fun now(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}

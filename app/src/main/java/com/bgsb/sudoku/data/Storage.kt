package com.bgsb.sudoku.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

class Storage(context: Context) {
    private val prefs = context.getSharedPreferences("bgsb.sudoku", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = false }

    private fun <T> read(key: String, serializer: KSerializer<T>): T? =
        prefs.getString(key, null)?.let { runCatching { json.decodeFromString(serializer, it) }.getOrNull() }

    private fun <T> write(key: String, serializer: KSerializer<T>, value: T?) = prefs.edit {
        if (value == null) remove(key) else putString(key, json.encodeToString(serializer, value))
    }

    fun settings(): Settings = read("settings", Settings.serializer()) ?: Settings()
    fun save(settings: Settings) = write("settings", Settings.serializer(), settings)

    fun stats(): Stats = read("stats", Stats.serializer()) ?: Stats()
    fun save(stats: Stats) = write("stats", Stats.serializer(), stats)

    fun game(): SavedGame? = read("game", SavedGame.serializer())
    fun save(game: SavedGame?) = write("game", SavedGame.serializer(), game)
}

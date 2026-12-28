package com.casanova.playhaven.data

import android.content.Context
import com.casanova.playhaven.model.ArcadeRecords
import com.casanova.playhaven.model.GameEntry

class PlayHavenStore(context: Context) {
    private val prefs = context.getSharedPreferences("playhaven_local_v2", Context.MODE_PRIVATE)

    fun loadGames(): List<GameEntry> =
        PlayHavenCodec.decodeGames(prefs.getString(KEY_GAMES, "") ?: "")

    fun saveGames(games: List<GameEntry>) {
        prefs.edit().putString(KEY_GAMES, PlayHavenCodec.encodeGames(games)).apply()
    }

    fun loadRecords(): ArcadeRecords =
        PlayHavenCodec.decodeRecords(prefs.getString(KEY_RECORDS, "") ?: "")

    fun saveRecords(records: ArcadeRecords) {
        prefs.edit().putString(KEY_RECORDS, PlayHavenCodec.encodeRecords(records)).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_GAMES = "games_v2"
        private const val KEY_RECORDS = "arcade_records_v2"
    }
}

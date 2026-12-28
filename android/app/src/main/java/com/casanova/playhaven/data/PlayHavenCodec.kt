package com.casanova.playhaven.data

import com.casanova.playhaven.model.ArcadeRecords
import com.casanova.playhaven.model.GameEntry
import com.casanova.playhaven.model.GamePlatform
import com.casanova.playhaven.model.GameStatus

object PlayHavenCodec {
    private const val FIELD_SEP = "\u001F"
    private const val ROW_SEP = "\u001E"

    private fun clean(value: String): String =
        value.replace(FIELD_SEP, " ").replace(ROW_SEP, " ")

    fun encodeGames(games: List<GameEntry>): String =
        games.joinToString(ROW_SEP) { g ->
            listOf(
                clean(g.id),
                clean(g.title),
                g.platform.name,
                clean(g.genre),
                g.status.name,
                g.rating.toString(),
                g.hoursPlayed.toString(),
                clean(g.notes),
                g.favorite.toString(),
                g.updatedAtEpochMs.toString()
            ).joinToString(FIELD_SEP)
        }

    fun decodeGames(raw: String): List<GameEntry> {
        if (raw.isBlank()) return emptyList()
        return raw.split(ROW_SEP).mapNotNull { row ->
            val p = row.split(FIELD_SEP)
            if (p.size < 10) return@mapNotNull null
            val platform = GamePlatform.entries.firstOrNull { it.name == p[2] } ?: GamePlatform.CONSOLE
            val status = GameStatus.entries.firstOrNull { it.name == p[4] } ?: GameStatus.BACKLOG
            GameEntry(
                id = p[0],
                title = p[1],
                platform = platform,
                genre = p[3],
                status = status,
                rating = p[5].toIntOrNull()?.coerceIn(0, 5) ?: 0,
                hoursPlayed = p[6].toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                notes = p[7],
                favorite = p[8].toBooleanStrictOrNull() ?: false,
                updatedAtEpochMs = p[9].toLongOrNull() ?: 0L
            )
        }
    }

    fun encodeRecords(records: ArcadeRecords): String =
        listOf(
            records.memoryBestMoves?.toString() ?: "",
            records.reflexBestScore.toString(),
            records.slideBestMoves?.toString() ?: "",
            records.sessionsPlayed.toString()
        ).joinToString(FIELD_SEP)

    fun decodeRecords(raw: String): ArcadeRecords {
        if (raw.isBlank()) return ArcadeRecords()
        val p = raw.split(FIELD_SEP)
        if (p.size < 4) return ArcadeRecords()
        return ArcadeRecords(
            memoryBestMoves = p[0].toIntOrNull(),
            reflexBestScore = p[1].toIntOrNull() ?: 0,
            slideBestMoves = p[2].toIntOrNull(),
            sessionsPlayed = p[3].toIntOrNull() ?: 0
        )
    }
}

package com.casanova.playhaven

import com.casanova.playhaven.data.PlayHavenCodec
import com.casanova.playhaven.model.ArcadeEngine
import com.casanova.playhaven.model.ArcadeRecords
import com.casanova.playhaven.model.GameEntry
import com.casanova.playhaven.model.GamePlatform
import com.casanova.playhaven.model.GameStatus
import com.casanova.playhaven.model.LibraryEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayHavenUnitTest {

    @Test
    fun emptyLibraryStatsAreZero() {
        val stats = LibraryEngine.computeStats(emptyList())
        assertEquals(0, stats.totalGames)
        assertEquals(0.0, stats.totalHours, 0.001)
        assertEquals(0.0, stats.averageRating, 0.001)
    }

    @Test
    fun filterGamesMatchesQueryStatusAndFavorites() {
        val list = listOf(
            GameEntry(id = "1", title = "Star Drift", platform = GamePlatform.PC, genre = "Racing", status = GameStatus.PLAYING, favorite = true),
            GameEntry(id = "2", title = "Iron Keep", platform = GamePlatform.CONSOLE, genre = "RPG", status = GameStatus.BACKLOG, favorite = false),
            GameEntry(id = "3", title = "Neon Chess", platform = GamePlatform.TABLETOP, genre = "Strategy", status = GameStatus.COMPLETED, favorite = true)
        )
        assertEquals(1, LibraryEngine.filterGames(list, "drift", null, null, false).size)
        assertEquals(1, LibraryEngine.filterGames(list, "", GameStatus.BACKLOG, null, false).size)
        assertEquals(2, LibraryEngine.filterGames(list, "", null, null, true).size)
        assertEquals(1, LibraryEngine.filterGames(list, "", null, GamePlatform.TABLETOP, false).size)
    }

    @Test
    fun logSessionAddsHoursAndMovesBacklogToPlaying() {
        val entry = GameEntry(id = "g1", title = "Peak Run", status = GameStatus.BACKLOG, hoursPlayed = 1.5)
        val updated = LibraryEngine.logSession(entry, minutes = 30, nowEpochMs = 1000L)
        assertEquals(2.0, updated.hoursPlayed, 0.001)
        assertEquals(GameStatus.PLAYING, updated.status)
        assertEquals(1000L, updated.updatedAtEpochMs)
    }

    @Test
    fun computeStatsCalculatesAverageOnlyFromRatedGames() {
        val list = listOf(
            GameEntry(title = "A", rating = 5, hoursPlayed = 10.0, status = GameStatus.COMPLETED),
            GameEntry(title = "B", rating = 3, hoursPlayed = 5.5, status = GameStatus.PLAYING),
            GameEntry(title = "C", rating = 0, hoursPlayed = 0.0, status = GameStatus.WISHLIST)
        )
        val stats = LibraryEngine.computeStats(list)
        assertEquals(3, stats.totalGames)
        assertEquals(15.5, stats.totalHours, 0.001)
        assertEquals(4.0, stats.averageRating, 0.001)
        assertEquals(1, stats.completedCount)
        assertEquals(1, stats.wishlistCount)
    }

    @Test
    fun codecRoundTripsGamesAndRecords() {
        val games = listOf(
            GameEntry(
                id = "id-42",
                title = "Chrono Vault",
                platform = GamePlatform.HANDHELD,
                genre = "Puzzle",
                status = GameStatus.COMPLETED,
                rating = 5,
                hoursPlayed = 12.5,
                notes = "Great soundtrack",
                favorite = true,
                updatedAtEpochMs = 99999L
            )
        )
        val decoded = PlayHavenCodec.decodeGames(PlayHavenCodec.encodeGames(games))
        assertEquals(games, decoded)

        val records = ArcadeRecords(memoryBestMoves = 11, reflexBestScore = 24, slideBestMoves = 18, sessionsPlayed = 7)
        assertEquals(records, PlayHavenCodec.decodeRecords(PlayHavenCodec.encodeRecords(records)))
    }

    @Test
    fun memoryDeckHasEightPairs() {
        val deck = ArcadeEngine.createMemoryDeck(seed = 42L)
        assertEquals(16, deck.size)
        val counts = deck.groupingBy { it }.eachCount()
        assertEquals(8, counts.size)
        assertTrue(counts.values.all { it == 2 })
    }

    @Test
    fun slideBoardShuffleIsSolvableAndMovesWork() {
        val shuffled = ArcadeEngine.shuffleSlideBoard(seed = 123L)
        assertTrue(ArcadeEngine.isSlideSolvable(shuffled))
        assertFalse(ArcadeEngine.isSlideSolved(shuffled))

        val solved = ArcadeEngine.createSolvedSlideBoard()
        assertTrue(ArcadeEngine.isSlideSolved(solved))
        val moved = ArcadeEngine.moveSlideTile(solved, 7)
        assertNotNull(moved)
        assertFalse(ArcadeEngine.isSlideSolved(moved!!))
        assertNull(ArcadeEngine.moveSlideTile(solved, 0))
    }
}

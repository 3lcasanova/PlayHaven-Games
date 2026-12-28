package com.casanova.playhaven.model

import java.util.UUID

enum class GameStatus(val label: String) {
    PLAYING("Playing"),
    BACKLOG("Backlog"),
    COMPLETED("Completed"),
    WISHLIST("Wishlist")
}

enum class GamePlatform(val label: String) {
    PC("PC"),
    CONSOLE("Console"),
    HANDHELD("Handheld"),
    MOBILE("Mobile"),
    TABLETOP("Tabletop")
}

data class GameEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val platform: GamePlatform = GamePlatform.CONSOLE,
    val genre: String = "Action",
    val status: GameStatus = GameStatus.BACKLOG,
    val rating: Int = 0,
    val hoursPlayed: Double = 0.0,
    val notes: String = "",
    val favorite: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

data class ArcadeRecords(
    val memoryBestMoves: Int? = null,
    val reflexBestScore: Int = 0,
    val slideBestMoves: Int? = null,
    val sessionsPlayed: Int = 0
)

data class LibraryStats(
    val totalGames: Int,
    val playingCount: Int,
    val backlogCount: Int,
    val completedCount: Int,
    val wishlistCount: Int,
    val totalHours: Double,
    val averageRating: Double,
    val platformCounts: Map<GamePlatform, Int>
)

object LibraryEngine {
    fun filterGames(
        games: List<GameEntry>,
        query: String,
        status: GameStatus?,
        platform: GamePlatform?,
        favoritesOnly: Boolean
    ): List<GameEntry> {
        val needle = query.trim().lowercase()
        return games
            .asSequence()
            .filter { status == null || it.status == status }
            .filter { platform == null || it.platform == platform }
            .filter { !favoritesOnly || it.favorite }
            .filter {
                needle.isEmpty() ||
                    it.title.lowercase().contains(needle) ||
                    it.genre.lowercase().contains(needle) ||
                    it.notes.lowercase().contains(needle) ||
                    it.platform.label.lowercase().contains(needle)
            }
            .sortedWith(compareByDescending<GameEntry> { it.favorite }.thenByDescending { it.updatedAtEpochMs })
            .toList()
    }

    fun computeStats(games: List<GameEntry>): LibraryStats {
        val rated = games.filter { it.rating in 1..5 }
        val avg = if (rated.isEmpty()) 0.0 else rated.map { it.rating }.average()
        val platformMap = GamePlatform.entries.associateWith { p -> games.count { it.platform == p } }
        return LibraryStats(
            totalGames = games.size,
            playingCount = games.count { it.status == GameStatus.PLAYING },
            backlogCount = games.count { it.status == GameStatus.BACKLOG },
            completedCount = games.count { it.status == GameStatus.COMPLETED },
            wishlistCount = games.count { it.status == GameStatus.WISHLIST },
            totalHours = games.sumOf { it.hoursPlayed.coerceAtLeast(0.0) },
            averageRating = avg,
            platformCounts = platformMap
        )
    }

    fun logSession(entry: GameEntry, minutes: Int, nowEpochMs: Long = System.currentTimeMillis()): GameEntry {
        val addedHours = (minutes.coerceAtLeast(0)) / 60.0
        val nextStatus = if (entry.status == GameStatus.BACKLOG || entry.status == GameStatus.WISHLIST) {
            GameStatus.PLAYING
        } else {
            entry.status
        }
        return entry.copy(
            hoursPlayed = ((entry.hoursPlayed + addedHours) * 100.0).toInt() / 100.0,
            status = nextStatus,
            updatedAtEpochMs = nowEpochMs
        )
    }
}

object ArcadeEngine {
    val memorySymbols = listOf("A", "B", "C", "D", "E", "F", "G", "H")

    fun createMemoryDeck(seed: Long = System.currentTimeMillis()): List<String> {
        val pairs = (memorySymbols + memorySymbols).toMutableList()
        pairs.shuffle(kotlin.random.Random(seed))
        return pairs
    }

    fun createSolvedSlideBoard(): List<Int> = listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)

    fun isSlideSolved(board: List<Int>): Boolean = board == createSolvedSlideBoard()

    fun isSlideSolvable(board: List<Int>): Boolean {
        if (board.size != 9) return false
        val nums = board.filter { it != 0 }
        var inversions = 0
        for (i in nums.indices) {
            for (j in i + 1 until nums.size) {
                if (nums[i] > nums[j]) inversions++
            }
        }
        return inversions % 2 == 0
    }

    fun moveSlideTile(board: List<Int>, index: Int): List<Int>? {
        if (index !in board.indices) return null
        val emptyIndex = board.indexOf(0)
        if (emptyIndex < 0) return null
        val row = index / 3
        val col = index % 3
        val emptyRow = emptyIndex / 3
        val emptyCol = emptyIndex % 3
        val adjacent = kotlin.math.abs(row - emptyRow) + kotlin.math.abs(col - emptyCol) == 1
        if (!adjacent) return null
        val copy = board.toMutableList()
        copy[emptyIndex] = copy[index]
        copy[index] = 0
        return copy
    }

    fun shuffleSlideBoard(seed: Long = System.currentTimeMillis()): List<Int> {
        val rng = kotlin.random.Random(seed)
        var board = createSolvedSlideBoard()
        repeat(45) {
            val empty = board.indexOf(0)
            val er = empty / 3
            val ec = empty % 3
            val neighbors = mutableListOf<Int>()
            if (er > 0) neighbors.add((er - 1) * 3 + ec)
            if (er < 2) neighbors.add((er + 1) * 3 + ec)
            if (ec > 0) neighbors.add(er * 3 + (ec - 1))
            if (ec < 2) neighbors.add(er * 3 + (ec + 1))
            val pick = neighbors[rng.nextInt(neighbors.size)]
            board = moveSlideTile(board, pick) ?: board
        }
        if (isSlideSolved(board)) {
            board = moveSlideTile(board, 7) ?: board
        }
        return board
    }
}

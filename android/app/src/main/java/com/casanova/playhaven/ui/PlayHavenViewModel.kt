package com.casanova.playhaven.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.casanova.playhaven.data.PlayHavenStore
import com.casanova.playhaven.model.ArcadeRecords
import com.casanova.playhaven.model.GameEntry
import com.casanova.playhaven.model.GamePlatform
import com.casanova.playhaven.model.GameStatus
import com.casanova.playhaven.model.LibraryEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PlayHavenUiState(
    val games: List<GameEntry> = emptyList(),
    val records: ArcadeRecords = ArcadeRecords(),
    val searchQuery: String = "",
    val selectedStatus: GameStatus? = null,
    val selectedPlatform: GamePlatform? = null,
    val favoritesOnly: Boolean = false
)

class PlayHavenViewModel(application: Application) : AndroidViewModel(application) {
    private val store = PlayHavenStore(application)

    private val _state = MutableStateFlow(
        PlayHavenUiState(
            games = store.loadGames(),
            records = store.loadRecords()
        )
    )
    val state: StateFlow<PlayHavenUiState> = _state.asStateFlow()

    fun setSearch(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun setStatusFilter(status: GameStatus?) {
        _state.update { it.copy(selectedStatus = status) }
    }

    fun setPlatformFilter(platform: GamePlatform?) {
        _state.update { it.copy(selectedPlatform = platform) }
    }

    fun toggleFavoritesOnly() {
        _state.update { it.copy(favoritesOnly = !it.favoritesOnly) }
    }

    fun saveGame(entry: GameEntry) {
        _state.update { current ->
            val exists = current.games.any { it.id == entry.id }
            val updated = if (exists) {
                current.games.map { if (it.id == entry.id) entry.copy(updatedAtEpochMs = System.currentTimeMillis()) else it }
            } else {
                listOf(entry.copy(updatedAtEpochMs = System.currentTimeMillis())) + current.games
            }
            store.saveGames(updated)
            current.copy(games = updated)
        }
    }

    fun deleteGame(id: String) {
        _state.update { current ->
            val updated = current.games.filterNot { it.id == id }
            store.saveGames(updated)
            current.copy(games = updated)
        }
    }

    fun toggleFavorite(id: String) {
        _state.update { current ->
            val updated = current.games.map {
                if (it.id == id) it.copy(favorite = !it.favorite, updatedAtEpochMs = System.currentTimeMillis()) else it
            }
            store.saveGames(updated)
            current.copy(games = updated)
        }
    }

    fun logSessionMinutes(id: String, minutes: Int) {
        _state.update { current ->
            val updated = current.games.map {
                if (it.id == id) LibraryEngine.logSession(it, minutes) else it
            }
            store.saveGames(updated)
            current.copy(games = updated)
        }
    }

    fun recordMemoryWin(moves: Int) {
        _state.update { current ->
            val best = current.records.memoryBestMoves
            val next = current.records.copy(
                memoryBestMoves = if (best == null || moves < best) moves else best,
                sessionsPlayed = current.records.sessionsPlayed + 1
            )
            store.saveRecords(next)
            current.copy(records = next)
        }
    }

    fun recordReflexScore(score: Int) {
        _state.update { current ->
            val next = current.records.copy(
                reflexBestScore = maxOf(current.records.reflexBestScore, score),
                sessionsPlayed = current.records.sessionsPlayed + 1
            )
            store.saveRecords(next)
            current.copy(records = next)
        }
    }

    fun recordSlideWin(moves: Int) {
        _state.update { current ->
            val best = current.records.slideBestMoves
            val next = current.records.copy(
                slideBestMoves = if (best == null || moves < best) moves else best,
                sessionsPlayed = current.records.sessionsPlayed + 1
            )
            store.saveRecords(next)
            current.copy(records = next)
        }
    }

    fun clearArcadeRecords() {
        _state.update { current ->
            val empty = ArcadeRecords()
            store.saveRecords(empty)
            current.copy(records = empty)
        }
    }

    fun clearLibrary() {
        _state.update { current ->
            store.saveGames(emptyList())
            current.copy(games = emptyList())
        }
    }
}

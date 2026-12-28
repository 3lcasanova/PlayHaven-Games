package com.casanova.playhaven.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.casanova.playhaven.BuildConfig
import com.casanova.playhaven.model.ArcadeEngine
import com.casanova.playhaven.model.GameEntry
import com.casanova.playhaven.model.GamePlatform
import com.casanova.playhaven.model.GameStatus
import com.casanova.playhaven.model.LibraryEngine
import com.casanova.playhaven.ui.theme.CasaAccent
import com.casanova.playhaven.ui.theme.CasaAmber
import com.casanova.playhaven.ui.theme.CasaBg
import com.casanova.playhaven.ui.theme.CasaBorder
import com.casanova.playhaven.ui.theme.CasaCard
import com.casanova.playhaven.ui.theme.CasaMint
import com.casanova.playhaven.ui.theme.CasaMuted
import com.casanova.playhaven.ui.theme.CasaRose
import com.casanova.playhaven.ui.theme.CasaSurface
import com.casanova.playhaven.ui.theme.CasaText
import kotlinx.coroutines.delay
import java.util.Locale

private enum class PlayHavenTab(val label: String) {
    LIBRARY("Library"),
    ARCADE("Arcade"),
    STATS("Stats"),
    SETTINGS("Settings")
}

@Composable
fun PlayHavenApp(vm: PlayHavenViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    var activeTab by remember { mutableStateOf(PlayHavenTab.LIBRARY) }
    var editingGame by remember { mutableStateOf<GameEntry?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = CasaBg,
        bottomBar = {
            NavigationBar(containerColor = CasaSurface) {
                NavigationBarItem(
                    selected = activeTab == PlayHavenTab.LIBRARY,
                    onClick = { activeTab = PlayHavenTab.LIBRARY },
                    icon = { Icon(Icons.Rounded.Games, contentDescription = "Library") },
                    label = { Text("Library") }
                )
                NavigationBarItem(
                    selected = activeTab == PlayHavenTab.ARCADE,
                    onClick = { activeTab = PlayHavenTab.ARCADE },
                    icon = { Icon(Icons.Rounded.Extension, contentDescription = "Arcade") },
                    label = { Text("Arcade") }
                )
                NavigationBarItem(
                    selected = activeTab == PlayHavenTab.STATS,
                    onClick = { activeTab = PlayHavenTab.STATS },
                    icon = { Icon(Icons.Rounded.BarChart, contentDescription = "Stats") },
                    label = { Text("Stats") }
                )
                NavigationBarItem(
                    selected = activeTab == PlayHavenTab.SETTINGS,
                    onClick = { activeTab = PlayHavenTab.SETTINGS },
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") }
                )
            }
        },
        floatingActionButton = {
            if (activeTab == PlayHavenTab.LIBRARY) {
                FloatingActionButton(
                    onClick = {
                        editingGame = null
                        showAddDialog = true
                    },
                    containerColor = CasaAccent,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add game")
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (activeTab) {
                PlayHavenTab.LIBRARY -> LibraryScreen(
                    state = state,
                    onSearchChange = vm::setSearch,
                    onStatusSelect = vm::setStatusFilter,
                    onFavoritesToggle = vm::toggleFavoritesOnly,
                    onAddClick = {
                        editingGame = null
                        showAddDialog = true
                    },
                    onEditClick = { entry ->
                        editingGame = entry
                        showAddDialog = true
                    },
                    onFavoriteClick = vm::toggleFavorite,
                    onLogSession = vm::logSessionMinutes,
                    onDeleteClick = vm::deleteGame
                )
                PlayHavenTab.ARCADE -> ArcadeScreen(
                    records = state.records,
                    onMemoryWin = vm::recordMemoryWin,
                    onReflexFinish = vm::recordReflexScore,
                    onSlideWin = vm::recordSlideWin
                )
                PlayHavenTab.STATS -> StatsScreen(state = state)
                PlayHavenTab.SETTINGS -> SettingsScreen(
                    gameCount = state.games.size,
                    sessionsPlayed = state.records.sessionsPlayed,
                    onClearRecords = vm::clearArcadeRecords,
                    onClearLibrary = vm::clearLibrary
                )
            }
        }
    }

    if (showAddDialog) {
        GameEditorDialog(
            initial = editingGame,
            onDismiss = { showAddDialog = false },
            onSave = { entry ->
                vm.saveGame(entry)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun LibraryScreen(
    state: PlayHavenUiState,
    onSearchChange: (String) -> Unit,
    onStatusSelect: (GameStatus?) -> Unit,
    onFavoritesToggle: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (GameEntry) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onLogSession: (String, Int) -> Unit,
    onDeleteClick: (String) -> Unit
) {
    val visible = remember(state.games, state.searchQuery, state.selectedStatus, state.selectedPlatform, state.favoritesOnly) {
        LibraryEngine.filterGames(
            games = state.games,
            query = state.searchQuery,
            status = state.selectedStatus,
            platform = state.selectedPlatform,
            favoritesOnly = state.favoritesOnly
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text(
            text = "PlayHaven Games",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = CasaText
        )
        Text(
            text = "Personal offline game vault & play tracker",
            style = MaterialTheme.typography.bodySmall,
            color = CasaMuted
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Search your games, genres, notes") },
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = state.selectedStatus == null && !state.favoritesOnly,
                    onClick = { onStatusSelect(null) },
                    label = { Text("All (" + state.games.size + ")") }
                )
            }
            item {
                FilterChip(
                    selected = state.favoritesOnly,
                    onClick = onFavoritesToggle,
                    label = { Text("Favorites") }
                )
            }
            items(GameStatus.entries) { status ->
                FilterChip(
                    selected = state.selectedStatus == status,
                    onClick = { onStatusSelect(if (state.selectedStatus == status) null else status) },
                    label = { Text(status.label) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (visible.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CasaCard),
                border = BorderStroke(1.dp, CasaBorder),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Games,
                        contentDescription = null,
                        tint = CasaAccent,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (state.games.isEmpty()) "Your game vault is empty" else "No matching games",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = CasaText
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (state.games.isEmpty()) {
                            "Add titles from your PC, console, handheld, or tabletop collection to track hours, status, and ratings offline."
                        } else {
                            "Try clearing your search or status filter."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CasaMuted
                    )
                    if (state.games.isEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onAddClick) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Add First Game")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                items(visible, key = { it.id }) { game ->
                    GameCard(
                        game = game,
                        onClick = { onEditClick(game) },
                        onFavorite = { onFavoriteClick(game.id) },
                        onQuickSession = { onLogSession(game.id, 30) },
                        onDelete = { onDeleteClick(game.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GameCard(
    game: GameEntry,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
    onQuickSession: () -> Unit,
    onDelete: () -> Unit
) {
    val badgeColor = when (game.status) {
        GameStatus.PLAYING -> CasaMint
        GameStatus.BACKLOG -> CasaAccent
        GameStatus.COMPLETED -> CasaAmber
        GameStatus.WISHLIST -> CasaRose
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = CasaCard),
        border = BorderStroke(1.dp, CasaBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CasaText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = game.platform.label + " • " + game.genre,
                        style = MaterialTheme.typography.bodySmall,
                        color = CasaMuted
                    )
                }
                IconButton(onClick = onFavorite) {
                    Icon(
                        imageVector = if (game.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (game.favorite) CasaRose else CasaMuted
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CasaMuted)
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = badgeColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = game.status.label,
                        color = badgeColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = String.format(Locale.US, "%.1f hrs", game.hoursPlayed),
                    style = MaterialTheme.typography.labelMedium,
                    color = CasaText
                )
                if (game.rating > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = CasaAmber,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(game.rating.toString() + "/5", style = MaterialTheme.typography.labelMedium, color = CasaAmber)
                    }
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(
                    onClick = onQuickSession,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("+30m", fontSize = 12.sp)
                }
            }

            if (game.notes.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = game.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = CasaMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GameEditorDialog(
    initial: GameEntry?,
    onDismiss: () -> Unit,
    onSave: (GameEntry) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var genre by remember { mutableStateOf(initial?.genre ?: "Action") }
    var platform by remember { mutableStateOf(initial?.platform ?: GamePlatform.CONSOLE) }
    var status by remember { mutableStateOf(initial?.status ?: GameStatus.BACKLOG) }
    var rating by remember { mutableIntStateOf(initial?.rating ?: 0) }
    var hoursText by remember { mutableStateOf(if (initial != null) initial.hoursPlayed.toString() else "0") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CasaSurface,
        title = {
            Text(
                text = if (initial == null) "Add Game" else "Edit Game",
                color = CasaText,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = genre,
                            onValueChange = { genre = it },
                            label = { Text("Genre") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = hoursText,
                            onValueChange = { hoursText = it },
                            label = { Text("Hours") },
                            singleLine = true,
                            modifier = Modifier.width(96.dp)
                        )
                    }
                }
                item {
                    Text("Platform", style = MaterialTheme.typography.labelMedium, color = CasaMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GamePlatform.entries.forEach { p ->
                            FilterChip(
                                selected = platform == p,
                                onClick = { platform = p },
                                label = { Text(p.label) }
                            )
                        }
                    }
                }
                item {
                    Text("Status", style = MaterialTheme.typography.labelMedium, color = CasaMuted)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GameStatus.entries.forEach { s ->
                            FilterChip(
                                selected = status == s,
                                onClick = { status = s },
                                label = { Text(s.label) }
                            )
                        }
                    }
                }
                item {
                    Text("Rating (" + rating + "/5)", style = MaterialTheme.typography.labelMedium, color = CasaMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = if (rating == star) 0 else star }) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = star.toString() + " stars",
                                    tint = if (star <= rating) CasaAmber else CasaBorder
                                )
                            }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.trim().isNotEmpty(),
                onClick = {
                    val hrs = hoursText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    val entry = (initial ?: GameEntry(title = title.trim())).copy(
                        title = title.trim(),
                        genre = genre.trim().ifEmpty { "Action" },
                        platform = platform,
                        status = status,
                        rating = rating,
                        hoursPlayed = hrs,
                        notes = notes.trim()
                    )
                    onSave(entry)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ArcadeScreen(
    records: com.casanova.playhaven.model.ArcadeRecords,
    onMemoryWin: (Int) -> Unit,
    onReflexFinish: (Int) -> Unit,
    onSlideWin: (Int) -> Unit
) {
    var selectedGame by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Mini Arcade",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = CasaText
        )
        Text(
            text = "Offline brain & reflex challenges",
            style = MaterialTheme.typography.bodySmall,
            color = CasaMuted
        )
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedGame == 0,
                onClick = { selectedGame = 0 },
                label = { Text("Memory Pulse") }
            )
            FilterChip(
                selected = selectedGame == 1,
                onClick = { selectedGame = 1 },
                label = { Text("Reflex Tap") }
            )
            FilterChip(
                selected = selectedGame == 2,
                onClick = { selectedGame = 2 },
                label = { Text("Tile Slide") }
            )
        }

        Spacer(Modifier.height(14.dp))

        when (selectedGame) {
            0 -> MemoryPulseGame(bestMoves = records.memoryBestMoves, onWin = onMemoryWin)
            1 -> ReflexTapGame(bestScore = records.reflexBestScore, onFinish = onReflexFinish)
            else -> TileSlideGame(bestMoves = records.slideBestMoves, onWin = onSlideWin)
        }
    }
}

@Composable
private fun MemoryPulseGame(bestMoves: Int?, onWin: (Int) -> Unit) {
    var deck by remember { mutableStateOf(ArcadeEngine.createMemoryDeck()) }
    var matched by remember { mutableStateOf(setOf<Int>()) }
    var flipped by remember { mutableStateOf(listOf<Int>()) }
    var moves by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf(false) }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            val (a, b) = flipped
            delay(500)
            if (deck[a] == deck[b]) {
                val nextMatched = matched + a + b
                matched = nextMatched
                if (nextMatched.size == deck.size && !solved) {
                    solved = true
                    onWin(moves)
                }
            }
            flipped = emptyList()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CasaCard),
        border = BorderStroke(1.dp, CasaBorder),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Moves: " + moves, color = CasaText, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(16.dp))
                Text(
                    text = "Best: " + (bestMoves?.toString() ?: "--"),
                    color = CasaMint,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {
                    deck = ArcadeEngine.createMemoryDeck()
                    matched = emptySet()
                    flipped = emptyList()
                    moves = 0
                    solved = false
                }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Restart", tint = CasaText)
                }
            }

            if (solved) {
                Text(
                    text = "Board cleared in " + moves + " moves!",
                    color = CasaMint,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Spacer(Modifier.height(6.dp))
            for (row in 0 until 4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (col in 0 until 4) {
                        val idx = row * 4 + col
                        val isOpen = idx in matched || idx in flipped
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        idx in matched -> CasaMint.copy(alpha = 0.22f)
                                        isOpen -> CasaAccent
                                        else -> CasaSurface
                                    }
                                )
                                .clickable(enabled = !isOpen && flipped.size < 2) {
                                    val next = flipped + idx
                                    flipped = next
                                    if (next.size == 2) moves++
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isOpen) deck[idx] else "?",
                                color = if (idx in matched) CasaMint else CasaText,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReflexTapGame(bestScore: Int, onFinish: (Int) -> Unit) {
    var running by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(15) }
    var score by remember { mutableIntStateOf(0) }
    var activeCell by remember { mutableIntStateOf(4) }

    LaunchedEffect(running) {
        if (running) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
            running = false
            onFinish(score)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CasaCard),
        border = BorderStroke(1.dp, CasaBorder),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Score: " + score, color = CasaText, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(14.dp))
                Text("Time: " + timeLeft + "s", color = CasaAmber, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(14.dp))
                Text("Best: " + bestScore, color = CasaMint, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        score = 0
                        timeLeft = 15
                        activeCell = (0..8).random()
                        running = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CasaAccent)
                ) {
                    Text(if (running) "Reset" else "Start")
                }
            }
            Spacer(Modifier.height(12.dp))
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        val isTarget = running && idx == activeCell
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(vertical = 5.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isTarget) CasaMint else CasaSurface)
                                .clickable(enabled = running) {
                                    if (idx == activeCell) {
                                        score++
                                        var next = (0..8).random()
                                        if (next == activeCell) next = (activeCell + 1) % 9
                                        activeCell = next
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isTarget) {
                                Text("TAP", color = Color(0xFF061611), fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TileSlideGame(bestMoves: Int?, onWin: (Int) -> Unit) {
    var board by remember { mutableStateOf(ArcadeEngine.shuffleSlideBoard()) }
    var moves by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CasaCard),
        border = BorderStroke(1.dp, CasaBorder),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Moves: " + moves, color = CasaText, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(16.dp))
                Text("Best: " + (bestMoves?.toString() ?: "--"), color = CasaMint, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {
                    board = ArcadeEngine.shuffleSlideBoard()
                    moves = 0
                    solved = false
                }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Shuffle", tint = CasaText)
                }
            }
            if (solved) {
                Text("Solved in " + moves + " moves!", color = CasaMint, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
            }
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        val value = board[idx]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(vertical = 5.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (value == 0) CasaBg else CasaAccent.copy(alpha = 0.24f))
                                .clickable(enabled = value != 0 && !solved) {
                                    val moved = ArcadeEngine.moveSlideTile(board, idx)
                                    if (moved != null) {
                                        board = moved
                                        moves++
                                        if (ArcadeEngine.isSlideSolved(moved)) {
                                            solved = true
                                            onWin(moves)
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (value != 0) {
                                Text(
                                    text = value.toString(),
                                    color = CasaText,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsScreen(state: PlayHavenUiState) {
    val stats = remember(state.games) { LibraryEngine.computeStats(state.games) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Text(
                text = "Collection Stats",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = CasaText
            )
            Text(
                text = "Live summary computed from your local vault",
                style = MaterialTheme.typography.bodySmall,
                color = CasaMuted
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMetricCard("Total Games", stats.totalGames.toString(), CasaAccent, Modifier.weight(1f))
                StatMetricCard(
                    "Hours Logged",
                    String.format(Locale.US, "%.1f", stats.totalHours),
                    CasaMint,
                    Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMetricCard("Completed", stats.completedCount.toString(), CasaAmber, Modifier.weight(1f))
                StatMetricCard(
                    "Avg Rating",
                    if (stats.averageRating == 0.0) "--" else String.format(Locale.US, "%.1f/5", stats.averageRating),
                    CasaRose,
                    Modifier.weight(1f)
                )
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CasaCard),
                border = BorderStroke(1.dp, CasaBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Status Breakdown", fontWeight = FontWeight.Bold, color = CasaText)
                    val total = stats.totalGames.coerceAtLeast(1).toFloat()
                    StatusBarRow("Playing", stats.playingCount, stats.playingCount / total, CasaMint)
                    StatusBarRow("Backlog", stats.backlogCount, stats.backlogCount / total, CasaAccent)
                    StatusBarRow("Completed", stats.completedCount, stats.completedCount / total, CasaAmber)
                    StatusBarRow("Wishlist", stats.wishlistCount, stats.wishlistCount / total, CasaRose)
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CasaCard),
                border = BorderStroke(1.dp, CasaBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Arcade Personal Bests", fontWeight = FontWeight.Bold, color = CasaText)
                    val memBest = state.records.memoryBestMoves?.let { it.toString() + " moves" } ?: "--"
                    val slideBest = state.records.slideBestMoves?.let { it.toString() + " moves" } ?: "--"
                    Text("Memory Pulse Best: " + memBest, color = CasaMuted)
                    Text("Reflex Tap High Score: " + state.records.reflexBestScore, color = CasaMuted)
                    Text("Tile Slide Best: " + slideBest, color = CasaMuted)
                    Text("Total Arcade Sessions: " + state.records.sessionsPlayed, color = CasaMuted)
                }
            }
        }
    }
}

@Composable
private fun StatMetricCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CasaCard),
        border = BorderStroke(1.dp, CasaBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = CasaMuted)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = accent)
        }
    }
}

@Composable
private fun StatusBarRow(label: String, count: Int, progress: Float, color: Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(label, color = CasaText, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.weight(1f))
            Text(count.toString(), color = CasaMuted, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = CasaSurface
        )
    }
}

@Composable
private fun SettingsScreen(
    gameCount: Int,
    sessionsPlayed: Int,
    onClearRecords: () -> Unit,
    onClearLibrary: () -> Unit
) {
    var confirmClearLibrary by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Settings & Privacy",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = CasaText
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CasaCard),
            border = BorderStroke(1.dp, CasaBorder),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("100% Offline Architecture", fontWeight = FontWeight.Bold, color = CasaMint)
                Text(
                    text = "PlayHaven Games requests zero network permissions and collects no personal data. Your game library (" + gameCount + " titles) and arcade records (" + sessionsPlayed + " sessions) are stored strictly on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CasaMuted
                )
                Text(
                    text = "Version " + BuildConfig.VERSION_NAME + " (Build " + BuildConfig.VERSION_CODE + ")",
                    style = MaterialTheme.typography.labelSmall,
                    color = CasaMuted
                )
            }
        }
        OutlinedButton(onClick = onClearRecords, modifier = Modifier.fillMaxWidth()) {
            Text("Reset Arcade Personal Bests")
        }
        OutlinedButton(
            onClick = { confirmClearLibrary = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Clear Game Library", color = CasaRose)
        }
    }

    if (confirmClearLibrary) {
        AlertDialog(
            onDismissRequest = { confirmClearLibrary = false },
            containerColor = CasaSurface,
            title = { Text("Clear game library?", color = CasaText) },
            text = { Text("This removes all saved games from this device.", color = CasaMuted) },
            confirmButton = {
                Button(onClick = {
                    onClearLibrary()
                    confirmClearLibrary = false
                }) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearLibrary = false }) { Text("Cancel") }
            }
        )
    }
}

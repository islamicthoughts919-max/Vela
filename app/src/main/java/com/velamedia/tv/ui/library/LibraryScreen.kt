package com.velamedia.tv.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.velamedia.tv.core.models.CustomCollection
import com.velamedia.tv.core.models.LibraryEntry
import com.velamedia.tv.core.models.MetaSummary
import com.velamedia.tv.core.models.UserSettings
import com.velamedia.tv.core.models.WatchProgress
import com.velamedia.tv.core.theme.VelaTheme
import com.velamedia.tv.ui.components.ContinueWatchingCard
import com.velamedia.tv.ui.components.GlassButton
import com.velamedia.tv.ui.components.GlassCard
import com.velamedia.tv.ui.components.GlassChip
import com.velamedia.tv.ui.components.GlassDialog
import com.velamedia.tv.ui.components.GlassEmptyState
import com.velamedia.tv.ui.components.GlassIconButton
import com.velamedia.tv.ui.components.GlassSearchField
import com.velamedia.tv.ui.components.MediaPosterCard

private enum class LibraryTab(val label: String) {
    CONTINUE("Continue Watching"),
    WATCHLIST("Watchlist"),
    FAVORITES("Favorites"),
    WATCHED("Watched"),
    RECENT("Recently Watched"),
    MOVIES("Movies"),
    SERIES("Series"),
    COLLECTIONS("Collections")
}

@Composable
fun LibraryScreen(
    libraryItems: List<LibraryEntry>,
    continueWatching: List<WatchProgress>,
    allProgress: List<WatchProgress>,
    collections: List<CustomCollection>,
    settings: UserSettings,
    onSelectMeta: (MetaSummary) -> Unit,
    onResumeProgress: (WatchProgress) -> Unit,
    onCreateCollection: (String) -> Unit,
    onDeleteCollection: (String) -> Unit
) {
    val tokens = VelaTheme.tokens
    var activeTab by remember { mutableStateOf(LibraryTab.WATCHLIST) }
    var filterQuery by remember { mutableStateOf("") }
    var sortByTitle by remember { mutableStateOf(false) }
    var showCreateCollection by remember { mutableStateOf(false) }
    var activeCollectionId by remember { mutableStateOf<String?>(null) }

    val filteredEntries = remember(libraryItems, activeTab, filterQuery, sortByTitle) {
        val base = when (activeTab) {
            LibraryTab.WATCHLIST -> libraryItems.filter { it.inWatchlist }
            LibraryTab.FAVORITES -> libraryItems.filter { it.isFavorite }
            LibraryTab.WATCHED -> libraryItems.filter { it.isWatched }
            LibraryTab.MOVIES -> libraryItems.filter { it.type.equals("movie", ignoreCase = true) }
            LibraryTab.SERIES -> libraryItems.filter {
                it.type.equals("series", ignoreCase = true) || it.type.equals("anime", ignoreCase = true)
            }
            else -> libraryItems
        }
        val qFiltered = if (filterQuery.isBlank()) base else base.filter {
            it.name.contains(filterQuery, ignoreCase = true)
        }
        if (sortByTitle) qFiltered.sortedBy { it.name.lowercase() } else qFiltered.sortedByDescending { it.updatedAt }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Library", style = MaterialTheme.typography.displayMedium, color = tokens.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                GlassSearchField(
                    value = filterQuery,
                    onValueChange = { filterQuery = it },
                    placeholder = "Filter library…",
                    leadingIcon = Icons.Rounded.Search,
                    modifier = Modifier.fillMaxWidth(0.36f)
                )
                GlassChip(
                    text = if (sortByTitle) "A–Z" else "Recent",
                    selected = sortByTitle,
                    onClick = { sortByTitle = !sortByTitle }
                )
                if (activeTab == LibraryTab.COLLECTIONS) {
                    GlassButton(
                        text = "New Collection",
                        icon = Icons.Rounded.Add,
                        primary = true,
                        onClick = { showCreateCollection = true },
                        modifier = Modifier.testTag("library_new_collection_button")
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(LibraryTab.entries) { tab ->
                GlassChip(
                    text = tab.label,
                    selected = activeTab == tab,
                    onClick = {
                        activeTab = tab
                        activeCollectionId = null
                    }
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        when (activeTab) {
            LibraryTab.CONTINUE -> {
                val list = continueWatching.filter {
                    filterQuery.isBlank() || it.title.contains(filterQuery, ignoreCase = true)
                }
                if (list.isEmpty()) {
                    EmptyLibraryBox("No unfinished playback", "Start watching a movie or episode to resume it here.")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 260.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        contentPadding = PaddingValues(bottom = 36.dp)
                    ) {
                        items(list, key = { "${it.contentId}_${it.episodeId ?: "main"}" }) { wp ->
                            ContinueWatchingCard(progress = wp, onClick = { onResumeProgress(wp) })
                        }
                    }
                }
            }
            LibraryTab.RECENT -> {
                val list = allProgress.filter {
                    filterQuery.isBlank() || it.title.contains(filterQuery, ignoreCase = true)
                }
                if (list.isEmpty()) {
                    EmptyLibraryBox("No watch history yet", "Recently played titles will appear here for this profile.")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 260.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        contentPadding = PaddingValues(bottom = 36.dp)
                    ) {
                        items(list, key = { "${it.contentId}_${it.episodeId ?: "main"}_${it.lastPlayedAt}" }) { wp ->
                            ContinueWatchingCard(progress = wp, onClick = { onResumeProgress(wp) })
                        }
                    }
                }
            }
            LibraryTab.COLLECTIONS -> {
                val activeCol = collections.firstOrNull { it.id == activeCollectionId }
                if (activeCol != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(activeCol.name, style = MaterialTheme.typography.headlineLarge, color = tokens.textPrimary)
                        GlassButton(text = "All Collections", onClick = { activeCollectionId = null })
                    }
                    if (activeCol.items.isEmpty()) {
                        EmptyLibraryBox("Collection is empty", "Open any title details page to add it to '${activeCol.name}'.")
                    } else {
                        LibraryPosterGrid(activeCol.items, settings, onSelectMeta)
                    }
                } else if (collections.isEmpty()) {
                    EmptyLibraryBox("No collections yet", "Create custom collections to group movies and series.")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 250.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 36.dp)
                    ) {
                        items(collections, key = { it.id }) { col ->
                            GlassCard(
                                onClick = { activeCollectionId = col.id },
                                contentPadding = PaddingValues(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(col.name, style = MaterialTheme.typography.headlineMedium, color = tokens.textPrimary)
                                        Text("${col.items.size} title(s)", style = MaterialTheme.typography.labelMedium, color = tokens.accentPrimary)
                                    }
                                    GlassIconButton(
                                        icon = Icons.Rounded.Delete,
                                        contentDescription = "Delete collection",
                                        danger = true,
                                        onClick = { onDeleteCollection(col.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                if (filteredEntries.isEmpty()) {
                    EmptyLibraryBox("Nothing here yet", "Add titles to your ${activeTab.label.lowercase()} from any details screen.")
                } else {
                    LibraryPosterGrid(filteredEntries, settings, onSelectMeta)
                }
            }
        }
    }

    if (showCreateCollection) {
        var colName by remember { mutableStateOf("") }
        GlassDialog(onDismiss = { showCreateCollection = false }, title = "Create Collection") {
            GlassSearchField(value = colName, onValueChange = { colName = it }, placeholder = "e.g., Weekend Sci-Fi")
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton(text = "Cancel", onClick = { showCreateCollection = false })
                GlassButton(
                    text = "Create",
                    primary = true,
                    enabled = colName.isNotBlank(),
                    onClick = {
                        onCreateCollection(colName)
                        showCreateCollection = false
                    }
                )
            }
        }
    }
}

@Composable
private fun LibraryPosterGrid(
    items: List<LibraryEntry>,
    settings: UserSettings,
    onSelectMeta: (MetaSummary) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = settings.posterSize.widthDp.dp),
        contentPadding = PaddingValues(bottom = 36.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        items(items, key = { "${it.type}:${it.contentId}" }) { entry ->
            MediaPosterCard(
                item = MetaSummary(
                    id = entry.contentId,
                    type = entry.type,
                    name = entry.name,
                    poster = entry.poster,
                    background = entry.background,
                    releaseInfo = entry.releaseInfo,
                    imdbRating = entry.rating
                ),
                width = settings.posterSize.widthDp.dp,
                watchedBadge = entry.isWatched,
                onClick = {
                    onSelectMeta(
                        MetaSummary(
                            id = entry.contentId,
                            type = entry.type,
                            name = entry.name,
                            poster = entry.poster,
                            background = entry.background,
                            releaseInfo = entry.releaseInfo,
                            imdbRating = entry.rating
                        )
                    )
                }
            )
        }
    }
}

@Composable
private fun EmptyLibraryBox(title: String, desc: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        GlassEmptyState(
            icon = Icons.Rounded.VideoLibrary,
            title = title,
            description = desc
        )
    }
}

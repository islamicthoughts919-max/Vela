package com.velamedia.tv.ui.home

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.velamedia.tv.core.models.CatalogRow
import com.velamedia.tv.core.models.HomeLayoutStyle
import com.velamedia.tv.core.models.InstalledAddon
import com.velamedia.tv.core.models.LibraryEntry
import com.velamedia.tv.core.models.MetaSummary
import com.velamedia.tv.core.models.UserSettings
import com.velamedia.tv.core.models.WatchProgress
import com.velamedia.tv.core.theme.VelaTheme
import com.velamedia.tv.ui.components.ContinueWatchingCard
import com.velamedia.tv.ui.components.GlassButton
import com.velamedia.tv.ui.components.GlassEmptyState
import com.velamedia.tv.ui.components.GlassErrorState
import com.velamedia.tv.ui.components.GlassIconButton
import com.velamedia.tv.ui.components.GlassLoadingState
import com.velamedia.tv.ui.components.MediaPosterCard
import com.velamedia.tv.ui.components.MetadataBadge
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    addons: List<InstalledAddon>,
    rows: List<CatalogRow>,
    continueWatching: List<WatchProgress>,
    libraryItems: List<LibraryEntry>,
    settings: UserSettings,
    isLoading: Boolean,
    error: String?,
    onRefresh: () -> Unit,
    onOpenAddons: () -> Unit,
    onSelectMeta: (MetaSummary) -> Unit,
    onWatchMeta: (MetaSummary) -> Unit,
    onToggleWatchlist: (MetaSummary) -> Unit,
    onResumeProgress: (WatchProgress) -> Unit
) {
    val tokens = VelaTheme.tokens
    val featuredPool = remember(rows) {
        rows.flatMap { it.items }
            .filter { !it.background.isNullOrBlank() || !it.poster.isNullOrBlank() }
            .distinctBy { "${it.type}:${it.id}" }
            .take(6)
    }
    var heroIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(featuredPool.size) {
        if (featuredPool.size > 1) {
            while (true) {
                delay(9_000)
                heroIndex = (heroIndex + 1) % featuredPool.size
            }
        }
    }

    val heroItem = featuredPool.getOrNull(heroIndex % featuredPool.size.coerceAtLeast(1))
    val libraryMap = remember(libraryItems) { libraryItems.associateBy { "${it.type}:${it.contentId}" } }
    val progressMap = remember(continueWatching) { continueWatching.associateBy { "${it.type}:${it.contentId}" } }

    if (addons.none { it.enabled }) {
        Box(
            modifier = Modifier.fillMaxSize().padding(40.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassEmptyState(
                icon = Icons.Rounded.Extension,
                title = "No add-ons installed yet",
                description = "Install a Stremio-compatible manifest URL to populate your Home rows with live catalogs, artwork, metadata, and streams.",
                actionLabel = "Open Add-ons",
                onAction = onOpenAddons,
                modifier = Modifier.testTag("home_empty_open_addons")
            )
        }
        return
    }

    if (isLoading && rows.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            GlassLoadingState("Loading live catalogs from installed add-ons…")
        }
        return
    }

    if (error != null && rows.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().padding(40.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassErrorState(
                icon = Icons.Rounded.Extension,
                title = "Couldn't load catalogs",
                message = error,
                onRetry = onRefresh
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(if (tokens.compactDensity) 20.dp else 28.dp)
    ) {
        if (heroItem != null && settings.homeLayout == HomeLayoutStyle.CINEMATIC) {
            item(key = "hero") {
                val inWatchlist = libraryMap["${heroItem.type}:${heroItem.id}"]?.inWatchlist == true
                HeroBanner(
                    item = heroItem,
                    featuredCount = featuredPool.size,
                    activeIndex = heroIndex,
                    inWatchlist = inWatchlist,
                    dimming = settings.backgroundDimming,
                    onWatch = { onWatchMeta(heroItem) },
                    onMoreInfo = { onSelectMeta(heroItem) },
                    onToggleLibrary = { onToggleWatchlist(heroItem) },
                    onRefresh = onRefresh
                )
            }
        } else {
            item(key = "compact_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 26.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Home", style = MaterialTheme.typography.displayMedium, color = tokens.textPrimary)
                    GlassIconButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = "Refresh catalogs",
                        onClick = onRefresh
                    )
                }
            }
        }

        if (continueWatching.isNotEmpty()) {
            item(key = "continue_watching") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Continue Watching",
                        style = MaterialTheme.typography.headlineMedium,
                        color = tokens.textPrimary,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(continueWatching, key = { "${it.contentId}_${it.episodeId ?: "main"}" }) { wp ->
                            ContinueWatchingCard(
                                progress = wp,
                                onClick = { onResumeProgress(wp) }
                            )
                        }
                    }
                }
            }
        }

        items(rows, key = { it.rowKey }) { row ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = row.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = tokens.textPrimary
                        )
                        Text(
                            text = row.addonName,
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.textMuted
                        )
                    }
                    MetadataBadge(text = row.type.uppercase())
                }

                if (row.items.isEmpty() && row.error != null) {
                    Text(
                        text = row.error,
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.danger,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (tokens.compactDensity) 12.dp else 16.dp)
                    ) {
                        items(row.items, key = { "${row.rowKey}_${it.type}_${it.id}" }) { item ->
                            val lib = libraryMap["${item.type}:${item.id}"]
                            val prog = progressMap["${item.type}:${item.id}"]
                            MediaPosterCard(
                                item = item,
                                width = settings.posterSize.widthDp.dp,
                                onClick = { onSelectMeta(item) },
                                progressFraction = prog?.fraction,
                                watchedBadge = lib?.isWatched == true
                            )
                        }
                    }
                }
            }
        }

        if (rows.isEmpty() && !isLoading) {
            item(key = "no_rows") {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlassEmptyState(
                        icon = Icons.Rounded.Extension,
                        title = "No browsable catalogs returned",
                        description = "Your enabled add-ons did not expose browsable home catalogs (or require configuration). Check Add-ons to refresh or configure them.",
                        actionLabel = "Manage Add-ons",
                        onAction = onOpenAddons
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(
    item: MetaSummary,
    featuredCount: Int,
    activeIndex: Int,
    inWatchlist: Boolean,
    dimming: Float,
    onWatch: () -> Unit,
    onMoreInfo: () -> Unit,
    onToggleLibrary: () -> Unit,
    onRefresh: () -> Unit
) {
    val tokens = VelaTheme.tokens
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(410.dp)
            .padding(top = 18.dp, start = 20.dp, end = 20.dp)
            .clip(RoundedCornerShape(26.dp))
    ) {
        Crossfade(targetState = item.background ?: item.poster, label = "heroArtwork") { artwork ->
            if (!artwork.isNullOrBlank()) {
                AsyncImage(
                    model = artwork,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(Color(0xFF152236), tokens.background)))
                )
            }
        }

        // Cinematic dark scrim preserving crisp legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            tokens.background.copy(alpha = (dimming + 0.36f).coerceAtMost(0.95f)),
                            tokens.background.copy(alpha = (dimming + 0.14f).coerceAtMost(0.82f)),
                            tokens.background.copy(alpha = 0.22f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, tokens.background.copy(alpha = 0.90f)),
                        startY = 220f
                    )
                )
        )

        // Top-right refresh button
        GlassIconButton(
            icon = Icons.Rounded.Refresh,
            contentDescription = "Refresh catalogs",
            onClick = onRefresh,
            modifier = Modifier.align(Alignment.TopEnd).padding(20.dp)
        )

        // Hero content panel
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(32.dp)
                .widthIn(max = 620.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetadataBadge(text = item.type.uppercase(), accent = true)
                item.releaseInfo?.take(4)?.let { MetadataBadge(text = it) }
                if (!item.imdbRating.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.10f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = tokens.warning, modifier = Modifier.size(14.dp))
                        Text(item.imdbRating, style = MaterialTheme.typography.labelSmall, color = tokens.textPrimary)
                    }
                }
                item.genres.take(2).forEach { MetadataBadge(text = it) }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = item.name,
                style = MaterialTheme.typography.displayLarge,
                color = tokens.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!item.description.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = tokens.textSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton(
                    text = "Watch Now",
                    icon = Icons.Rounded.PlayArrow,
                    primary = true,
                    onClick = onWatch,
                    modifier = Modifier.testTag("hero_watch_button")
                )
                GlassButton(
                    text = "More Info",
                    icon = Icons.Rounded.Info,
                    onClick = onMoreInfo,
                    modifier = Modifier.testTag("hero_info_button")
                )
                GlassButton(
                    text = if (inWatchlist) "In Library" else "Add to Library",
                    icon = if (inWatchlist) Icons.Rounded.Check else Icons.Rounded.Add,
                    onClick = onToggleLibrary,
                    modifier = Modifier.testTag("hero_library_button")
                )
            }
        }

        if (featuredCount > 1) {
            Row(
                modifier = Modifier.align(Alignment.BottomEnd).padding(28.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(featuredCount) { idx ->
                    Box(
                        modifier = Modifier
                            .height(5.dp)
                            .width(if (idx == activeIndex) 24.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (idx == activeIndex) tokens.accentPrimary else Color.White.copy(alpha = 0.25f)
                            )
                    )
                }
            }
        }
    }
}

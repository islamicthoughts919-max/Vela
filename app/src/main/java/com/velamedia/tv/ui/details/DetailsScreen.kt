package com.velamedia.tv.ui.details

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.velamedia.tv.core.models.CustomCollection
import com.velamedia.tv.core.models.LibraryEntry
import com.velamedia.tv.core.models.MetaDetail
import com.velamedia.tv.core.models.VideoEpisode
import com.velamedia.tv.core.models.WatchProgress
import com.velamedia.tv.core.theme.VelaTheme
import com.velamedia.tv.ui.components.GlassButton
import com.velamedia.tv.ui.components.GlassCard
import com.velamedia.tv.ui.components.GlassChip
import com.velamedia.tv.ui.components.GlassDialog
import com.velamedia.tv.ui.components.GlassErrorState
import com.velamedia.tv.ui.components.GlassIconButton
import com.velamedia.tv.ui.components.GlassLoadingState
import com.velamedia.tv.ui.components.GlassPanel
import com.velamedia.tv.ui.components.MetadataBadge

@Composable
fun DetailsScreen(
    meta: MetaDetail?,
    isLoading: Boolean,
    error: String?,
    libraryEntry: LibraryEntry?,
    progressList: List<WatchProgress>,
    collections: List<CustomCollection>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onWatch: (MetaDetail, VideoEpisode?) -> Unit,
    onToggleWatchlist: (MetaDetail) -> Unit,
    onToggleFavorite: (MetaDetail) -> Unit,
    onToggleWatched: (MetaDetail, Boolean) -> Unit,
    onAddToCollection: (String, MetaDetail) -> Unit
) {
    BackHandler(onBack = onBack)
    val tokens = VelaTheme.tokens

    if (isLoading && meta == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            GlassLoadingState("Loading title details…")
        }
        return
    }

    if (error != null && meta == null) {
        Box(modifier = Modifier.fillMaxSize().padding(40.dp), contentAlignment = Alignment.Center) {
            GlassErrorState(
                icon = Icons.Rounded.Info,
                title = "Metadata unavailable",
                message = error,
                onRetry = onRetry
            )
        }
        return
    }

    if (meta == null) return

    val seasons = remember(meta.videos) { meta.seasonNumbers }
    var selectedSeason by remember(meta.id) { mutableIntStateOf(seasons.firstOrNull { it > 0 } ?: seasons.firstOrNull() ?: 1) }
    var showCollectionPicker by remember { mutableStateOf(false) }

    val seasonEpisodes = remember(meta.videos, selectedSeason) {
        meta.videos.filter { it.season == selectedSeason }
    }
    val progressByEpisode = remember(progressList, meta.id) {
        progressList.filter { it.contentId == meta.id }.associateBy { it.episodeId ?: "main" }
    }
    val resumeProgress = progressList.firstOrNull { it.contentId == meta.id && !it.completed && it.positionMs > 3000L }

    Box(modifier = Modifier.fillMaxSize().background(tokens.background)) {
        // Full-bleed backdrop
        val backdrop = meta.background ?: meta.poster
        if (!backdrop.isNullOrBlank()) {
            AsyncImage(
                model = backdrop,
                contentDescription = meta.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            tokens.background.copy(alpha = 0.52f),
                            tokens.background.copy(alpha = 0.86f),
                            tokens.background.copy(alpha = 0.98f)
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 36.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            item(key = "top_bar") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack,
                        modifier = Modifier.testTag("details_back_button")
                    )
                    meta.sourceAddonName?.let {
                        MetadataBadge(text = "Source: $it")
                    }
                }
            }

            item(key = "hero_info") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Poster
                    if (!meta.poster.isNullOrBlank()) {
                        AsyncImage(
                            model = meta.poster,
                            contentDescription = meta.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(205.dp)
                                .aspectRatio(2f / 3f)
                                .clip(RoundedCornerShape(tokens.cardRadius))
                                .border(1.dp, tokens.glassBorder, RoundedCornerShape(tokens.cardRadius))
                        )
                    }

                    // Metadata frosted glass panel
                    GlassPanel(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(26.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MetadataBadge(text = meta.type.uppercase(), accent = true)
                            meta.releaseInfo?.let { MetadataBadge(text = it) }
                            meta.runtime?.let { MetadataBadge(text = it) }
                            meta.certification?.let { MetadataBadge(text = it) }
                            if (!meta.rating.isNullOrBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = tokens.warning, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = listOfNotNull(meta.rating, meta.ratingSource).joinToString(" "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.textPrimary
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text(text = meta.name, style = MaterialTheme.typography.displayMedium, color = tokens.textPrimary)
                        meta.originalTitle?.takeIf { it != meta.name }?.let {
                            Spacer(Modifier.height(4.dp))
                            Text(text = it, style = MaterialTheme.typography.titleMedium, color = tokens.textMuted)
                        }

                        if (meta.genres.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = meta.genres.joinToString("  ·  "),
                                style = MaterialTheme.typography.labelLarge,
                                color = tokens.accentSecondary
                            )
                        }

                        if (!meta.description.isNullOrBlank()) {
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = meta.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = tokens.textSecondary
                            )
                        }

                        if (meta.director.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Director: ${meta.director.joinToString(", ")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textSecondary
                            )
                        }
                        if (meta.cast.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Cast: ${meta.cast.take(8).joinToString(", ")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textMuted
                            )
                        }

                        Spacer(Modifier.height(22.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val targetEpisode = if (meta.isSeries) {
                                meta.videos.firstOrNull { it.id == resumeProgress?.episodeId }
                                    ?: meta.videos.firstOrNull()
                            } else null
                            GlassButton(
                                text = if (resumeProgress != null) "Resume" else "Watch / Select Source",
                                icon = Icons.Rounded.PlayArrow,
                                primary = true,
                                onClick = { onWatch(meta, targetEpisode) },
                                modifier = Modifier.testTag("details_watch_button")
                            )
                            GlassButton(
                                text = if (libraryEntry?.inWatchlist == true) "In Watchlist" else "Watchlist",
                                icon = if (libraryEntry?.inWatchlist == true) Icons.Rounded.Check else Icons.Rounded.Add,
                                onClick = { onToggleWatchlist(meta) },
                                modifier = Modifier.testTag("details_watchlist_button")
                            )
                            GlassIconButton(
                                icon = if (libraryEntry?.isFavorite == true) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Toggle Favorite",
                                active = libraryEntry?.isFavorite == true,
                                onClick = { onToggleFavorite(meta) }
                            )
                            GlassIconButton(
                                icon = if (libraryEntry?.isWatched == true) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = "Toggle Watched",
                                active = libraryEntry?.isWatched == true,
                                onClick = { onToggleWatched(meta, libraryEntry?.isWatched != true) }
                            )
                            if (collections.isNotEmpty()) {
                                GlassIconButton(
                                    icon = Icons.Rounded.CollectionsBookmark,
                                    contentDescription = "Add to Collection",
                                    onClick = { showCollectionPicker = true }
                                )
                            }
                        }
                    }
                }
            }

            if (meta.videos.isNotEmpty()) {
                item(key = "season_selector") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Episodes", style = MaterialTheme.typography.headlineLarge, color = tokens.textPrimary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(seasons) { s ->
                                GlassChip(
                                    text = if (s == 0) "Specials" else "Season $s",
                                    selected = selectedSeason == s,
                                    onClick = { selectedSeason = s }
                                )
                            }
                        }
                    }
                }

                items(seasonEpisodes, key = { it.id }) { ep ->
                    val epProgress = progressByEpisode[ep.id]
                    GlassCard(
                        onClick = { onWatch(meta, ep) },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(172.dp)
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(tokens.backgroundSecondary)
                            ) {
                                val thumb = ep.thumbnail ?: meta.background ?: meta.poster
                                if (!thumb.isNullOrBlank()) {
                                    AsyncImage(
                                        model = thumb,
                                        contentDescription = ep.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                if (epProgress != null && epProgress.fraction > 0.01f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .align(Alignment.BottomCenter)
                                            .background(Color.White.copy(alpha = 0.25f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(epProgress.fraction)
                                                .height(4.dp)
                                                .background(tokens.accentPrimary)
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MetadataBadge(text = ep.codeLabel, accent = true)
                                    ep.released?.let {
                                        Text(it, style = MaterialTheme.typography.labelMedium, color = tokens.textMuted)
                                    }
                                    if (epProgress?.completed == true) {
                                        MetadataBadge(text = "WATCHED")
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = ep.title,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = tokens.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!ep.overview.isNullOrBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = ep.overview,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = tokens.textSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play episode",
                                tint = tokens.accentPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCollectionPicker) {
        GlassDialog(onDismiss = { showCollectionPicker = false }, title = "Add to Collection") {
            collections.forEach { col ->
                GlassCard(
                    onClick = {
                        onAddToCollection(col.id, meta)
                        showCollectionPicker = false
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text(col.name, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                    Text("${col.items.size} items", style = MaterialTheme.typography.labelMedium, color = tokens.textMuted)
                }
            }
            Spacer(Modifier.height(14.dp))
            GlassButton(text = "Close", onClick = { showCollectionPicker = false })
        }
    }
}

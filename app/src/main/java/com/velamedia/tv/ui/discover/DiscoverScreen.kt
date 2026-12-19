package com.velamedia.tv.ui.discover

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
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.velamedia.tv.core.models.MetaSummary
import com.velamedia.tv.core.models.UserSettings
import com.velamedia.tv.core.theme.VelaTheme
import com.velamedia.tv.data.catalog.DiscoverCatalogOption
import com.velamedia.tv.ui.components.GlassButton
import com.velamedia.tv.ui.components.GlassChip
import com.velamedia.tv.ui.components.GlassEmptyState
import com.velamedia.tv.ui.components.GlassErrorState
import com.velamedia.tv.ui.components.GlassLoadingState
import com.velamedia.tv.ui.components.MediaPosterCard

@Composable
fun DiscoverScreen(
    options: List<DiscoverCatalogOption>,
    selectedOption: DiscoverCatalogOption?,
    selectedGenre: String?,
    selectedSort: String?,
    items: List<MetaSummary>,
    settings: UserSettings,
    isLoading: Boolean,
    error: String?,
    canLoadMore: Boolean,
    onSelectOption: (DiscoverCatalogOption) -> Unit,
    onSelectGenre: (String?) -> Unit,
    onSelectSort: (String?) -> Unit,
    onLoadMore: () -> Unit,
    onSelectMeta: (MetaSummary) -> Unit,
    onOpenAddons: () -> Unit
) {
    val tokens = VelaTheme.tokens
    val genres = remember(selectedOption) { selectedOption?.catalog?.genreOptions().orEmpty() }
    val sorts = remember(selectedOption) { selectedOption?.catalog?.sortOptions().orEmpty() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 22.dp)
    ) {
        Text("Discover", style = MaterialTheme.typography.displayMedium, color = tokens.textPrimary)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Filters adapt automatically to the extras declared by each add-on catalog.",
            style = MaterialTheme.typography.bodyMedium,
            color = tokens.textSecondary
        )

        if (options.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                GlassEmptyState(
                    icon = Icons.Rounded.Extension,
                    title = "No catalogs available",
                    description = "Install a Stremio-compatible add-on that declares catalogs to browse and filter titles here.",
                    actionLabel = "Open Add-ons",
                    onAction = onOpenAddons
                )
            }
            return
        }

        Spacer(Modifier.height(16.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(options, key = { it.key }) { opt ->
                GlassChip(
                    text = opt.label,
                    selected = opt.key == selectedOption?.key,
                    onClick = { onSelectOption(opt) }
                )
            }
        }

        if (genres.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    GlassChip(
                        text = "All Genres",
                        selected = selectedGenre == null,
                        onClick = { onSelectGenre(null) }
                    )
                }
                items(genres) { genre ->
                    GlassChip(
                        text = genre,
                        selected = selectedGenre == genre,
                        onClick = { onSelectGenre(genre) }
                    )
                }
            }
        }

        if (sorts.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    GlassChip(
                        text = "Default Order",
                        selected = selectedSort == null,
                        onClick = { onSelectSort(null) }
                    )
                }
                items(sorts) { sort ->
                    GlassChip(
                        text = sort,
                        selected = selectedSort == sort,
                        onClick = { onSelectSort(sort) }
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        when {
            isLoading && items.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    GlassLoadingState("Loading catalog…")
                }
            }
            error != null && items.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    GlassErrorState(
                        icon = Icons.Rounded.Explore,
                        title = "Catalog unavailable",
                        message = error,
                        onRetry = { selectedOption?.let(onSelectOption) }
                    )
                }
            }
            items.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    GlassEmptyState(
                        icon = Icons.Rounded.Explore,
                        title = "No titles in this view",
                        description = "Try switching genre filters or selecting another catalog."
                    )
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = settings.posterSize.widthDp.dp),
                    contentPadding = PaddingValues(bottom = 42.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    items(items, key = { "${it.type}:${it.id}" }) { item ->
                        MediaPosterCard(
                            item = item,
                            width = settings.posterSize.widthDp.dp,
                            onClick = { onSelectMeta(item) }
                        )
                    }
                    if (canLoadMore) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                GlassButton(
                                    text = if (isLoading) "Loading more…" else "Load More",
                                    loading = isLoading,
                                    onClick = onLoadMore
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

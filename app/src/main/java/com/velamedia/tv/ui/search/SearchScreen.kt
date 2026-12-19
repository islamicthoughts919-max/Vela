package com.velamedia.tv.ui.search

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.velamedia.tv.core.models.MetaSummary
import com.velamedia.tv.core.models.SearchHistoryEntry
import com.velamedia.tv.core.models.UserSettings
import com.velamedia.tv.core.theme.VelaTheme
import com.velamedia.tv.ui.components.GlassButton
import com.velamedia.tv.ui.components.GlassChip
import com.velamedia.tv.ui.components.GlassEmptyState
import com.velamedia.tv.ui.components.GlassIconButton
import com.velamedia.tv.ui.components.GlassLoadingState
import com.velamedia.tv.ui.components.GlassSearchField
import com.velamedia.tv.ui.components.MediaPosterCard

@Composable
fun SearchScreen(
    query: String,
    results: List<MetaSummary>,
    history: List<SearchHistoryEntry>,
    searchCapableAddonCount: Int,
    settings: UserSettings,
    isLoading: Boolean,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: (String) -> Unit,
    onClearHistory: () -> Unit,
    onSelectMeta: (MetaSummary) -> Unit,
    onOpenAddons: () -> Unit,
    onShowMessage: (String, Boolean) -> Unit
) {
    val tokens = VelaTheme.tokens
    val context = LocalContext.current
    var typeFilter by remember { mutableStateOf("all") }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                onSubmitQuery(spoken)
            }
        }
    }

    val startVoiceSearch = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Search movies and series")
        }
        if (intent.resolveActivity(context.packageManager) != null) {
            voiceLauncher.launch(intent)
        } else {
            onShowMessage("Voice search service is not available on this device.", true)
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceSearch()
        else onShowMessage("Microphone permission denied.", true)
    }

    val filtered = remember(results, typeFilter) {
        if (typeFilter == "all") results else results.filter { it.type.equals(typeFilter, ignoreCase = true) }
    }
    val availableTypes = remember(results) {
        listOf("all") + results.map { it.type.lowercase() }.distinct()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 22.dp)
    ) {
        Text("Search", style = MaterialTheme.typography.displayMedium, color = tokens.textPrimary)
        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassSearchField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = "Search movies, series, anime across installed add-ons…",
                leadingIcon = Icons.Rounded.Search,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmitQuery(query) }),
                trailing = {
                    if (query.isNotEmpty()) {
                        GlassIconButton(
                            icon = Icons.Rounded.Clear,
                            contentDescription = "Clear search",
                            onClick = { onQueryChange("") }
                        )
                    }
                },
                modifier = Modifier.weight(1f).testTag("search_input")
            )
            GlassIconButton(
                icon = Icons.Rounded.Mic,
                contentDescription = "Voice search",
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) startVoiceSearch() else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                modifier = Modifier.testTag("voice_search_button")
            )
            GlassButton(
                text = "Search",
                primary = true,
                onClick = { onSubmitQuery(query) },
                enabled = query.isNotBlank() && searchCapableAddonCount > 0,
                modifier = Modifier.testTag("search_submit_button")
            )
        }

        if (history.isNotEmpty() && query.isBlank()) {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent searches", style = MaterialTheme.typography.titleMedium, color = tokens.textSecondary)
                GlassIconButton(
                    icon = Icons.Rounded.DeleteSweep,
                    contentDescription = "Clear search history",
                    onClick = onClearHistory
                )
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(history, key = { it.id }) { entry ->
                    GlassChip(
                        text = entry.query,
                        selected = false,
                        onClick = { onSubmitQuery(entry.query) }
                    )
                }
            }
        }

        if (results.isNotEmpty() && availableTypes.size > 2) {
            Spacer(Modifier.height(14.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(availableTypes) { type ->
                    GlassChip(
                        text = if (type == "all") "All (${results.size})" else type.replaceFirstChar { it.uppercase() },
                        selected = typeFilter == type,
                        onClick = { typeFilter = type }
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        when {
            searchCapableAddonCount == 0 -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    GlassEmptyState(
                        icon = Icons.Rounded.Extension,
                        title = "No search-capable add-ons",
                        description = "Install an add-on that declares the 'search' catalog extra in its manifest to search live titles.",
                        actionLabel = "Open Add-ons",
                        onAction = onOpenAddons
                    )
                }
            }
            isLoading && results.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    GlassLoadingState("Searching $searchCapableAddonCount add-on(s)…")
                }
            }
            query.isNotBlank() && filtered.isEmpty() && !isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    GlassEmptyState(
                        icon = Icons.Rounded.Search,
                        title = "No matches found",
                        description = "No results were returned for \"$query\" from your enabled add-ons."
                    )
                }
            }
            filtered.isNotEmpty() -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = settings.posterSize.widthDp.dp),
                    contentPadding = PaddingValues(bottom = 40.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    items(filtered, key = { "${it.type}:${it.id}" }) { item ->
                        MediaPosterCard(
                            item = item,
                            width = settings.posterSize.widthDp.dp,
                            onClick = { onSelectMeta(item) }
                        )
                    }
                }
            }
            else -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    GlassEmptyState(
                        icon = Icons.Rounded.Search,
                        title = "Search your sources",
                        description = "Query $searchCapableAddonCount enabled add-on(s) progressively. Results are deduplicated automatically."
                    )
                }
            }
        }
    }
}

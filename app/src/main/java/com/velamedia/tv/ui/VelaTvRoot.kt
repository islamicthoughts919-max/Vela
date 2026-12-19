package com.velamedia.tv.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.velamedia.tv.core.models.MetaDetail
import com.velamedia.tv.core.models.MetaSummary
import com.velamedia.tv.core.models.UserProfile
import com.velamedia.tv.core.models.VideoEpisode
import com.velamedia.tv.core.theme.VelaTheme
import com.velamedia.tv.core.theme.VelaTvTheme
import com.velamedia.tv.ui.addons.AddonsScreen
import com.velamedia.tv.ui.components.GlassButton
import com.velamedia.tv.ui.components.GlassCard
import com.velamedia.tv.ui.components.GlassDialog
import com.velamedia.tv.ui.components.GlassNavigationRail
import com.velamedia.tv.ui.components.GlassSearchField
import com.velamedia.tv.ui.components.GlassToast
import com.velamedia.tv.ui.components.VelaAmbientBackground
import com.velamedia.tv.ui.components.VelaDestination
import com.velamedia.tv.ui.details.DetailsScreen
import com.velamedia.tv.ui.discover.DiscoverScreen
import com.velamedia.tv.ui.home.HomeScreen
import com.velamedia.tv.ui.library.LibraryScreen
import com.velamedia.tv.ui.onboarding.OnboardingScreen
import com.velamedia.tv.ui.player.PlayerScreen
import com.velamedia.tv.ui.search.SearchScreen
import com.velamedia.tv.ui.settings.SettingsScreen
import com.velamedia.tv.ui.streams.StreamsScreen
import kotlinx.coroutines.launch

private enum class OverlayRoute {
    NONE,
    DETAILS,
    STREAMS,
    PLAYER
}

@Composable
fun VelaTvRoot(viewModel: AppViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val addons by viewModel.addons.collectAsStateWithLifecycle()
    val homeRows by viewModel.homeRows.collectAsStateWithLifecycle()
    val homeLoading by viewModel.homeLoading.collectAsStateWithLifecycle()
    val homeError by viewModel.homeError.collectAsStateWithLifecycle()
    val continueWatching by viewModel.continueWatching.collectAsStateWithLifecycle()
    val allProgress by viewModel.allProgress.collectAsStateWithLifecycle()
    val libraryItems by viewModel.libraryItems.collectAsStateWithLifecycle()
    val collections by viewModel.collections.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val searchLoading by viewModel.searchLoading.collectAsStateWithLifecycle()
    val searchCapableCount by viewModel.searchCapableCount.collectAsStateWithLifecycle()
    val discoverOptions by viewModel.discoverOptions.collectAsStateWithLifecycle()
    val selectedDiscoverOpt by viewModel.selectedDiscoverOption.collectAsStateWithLifecycle()
    val selectedGenre by viewModel.selectedGenre.collectAsStateWithLifecycle()
    val selectedSort by viewModel.selectedSort.collectAsStateWithLifecycle()
    val discoverItems by viewModel.discoverItems.collectAsStateWithLifecycle()
    val discoverLoading by viewModel.discoverLoading.collectAsStateWithLifecycle()
    val discoverError by viewModel.discoverError.collectAsStateWithLifecycle()
    val discoverCanLoadMore by viewModel.discoverCanLoadMore.collectAsStateWithLifecycle()
    val currentMeta by viewModel.currentMeta.collectAsStateWithLifecycle()
    val metaLoading by viewModel.metaLoading.collectAsStateWithLifecycle()
    val metaError by viewModel.metaError.collectAsStateWithLifecycle()
    val streams by viewModel.streams.collectAsStateWithLifecycle()
    val streamErrors by viewModel.streamErrors.collectAsStateWithLifecycle()
    val subtitles by viewModel.subtitles.collectAsStateWithLifecycle()
    val streamsLoading by viewModel.streamsLoading.collectAsStateWithLifecycle()
    val activePlayback by viewModel.activePlayback.collectAsStateWithLifecycle()
    val pendingStreamMeta by viewModel.pendingStreamMeta.collectAsStateWithLifecycle()
    val addonLoading by viewModel.addonActionLoading.collectAsStateWithLifecycle()
    val addonInstallStatus by viewModel.addonInstallStatus.collectAsStateWithLifecycle()
    val addonInstallError by viewModel.addonInstallError.collectAsStateWithLifecycle()
    val metaCacheCount by viewModel.metaCacheCount.collectAsStateWithLifecycle()
    val toast by viewModel.toast.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    var currentDest by remember { mutableStateOf(VelaDestination.HOME) }
    var overlayRoute by remember { mutableStateOf(OverlayRoute.NONE) }
    var showProfileSwitcher by remember { mutableStateOf(false) }
    var pinChallengeProfile by remember { mutableStateOf<UserProfile?>(null) }
    var resumePositionMs by remember { mutableLongStateOf(0L) }

    val activeProfile = remember(profiles, settings.activeProfileId) {
        profiles.firstOrNull { it.id == settings.activeProfileId } ?: profiles.firstOrNull()
    }

    val openMeta: (MetaSummary) -> Unit = { summary ->
        viewModel.loadMeta(summary.type, summary.id, summary)
        overlayRoute = OverlayRoute.DETAILS
    }

    val openStreamsFor: (MetaDetail, VideoEpisode?) -> Unit = { meta, ep ->
        viewModel.resolveStreams(meta, ep)
        overlayRoute = OverlayRoute.STREAMS
    }

    val openPlaybackWithResume: () -> Unit = {
        val req = activePlayback
        if (req != null) {
            scope.launch {
                resumePositionMs = viewModel.getSavedPositionMs(req.contentId, req.episodeId)
                overlayRoute = OverlayRoute.PLAYER
            }
        }
    }

    LaunchedEffect(activePlayback?.stream?.url, activePlayback?.episodeId) {
        if (overlayRoute == OverlayRoute.STREAMS && activePlayback != null) {
            openPlaybackWithResume()
        }
    }

    VelaTvTheme(settings = settings) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!settings.onboardingCompleted) {
                OnboardingScreen(
                    profiles = profiles,
                    activeProfileId = settings.activeProfileId,
                    addonLoading = addonLoading,
                    addonInstallStatus = addonInstallStatus,
                    addonInstallError = addonInstallError,
                    onSelectProfile = { viewModel.selectProfile(it) },
                    onCreateProfile = { name, color, pin -> viewModel.createProfile(name, color, pin) },
                    onRenameProfile = { id, name -> viewModel.renameProfile(id, name) },
                    onDeleteProfile = { viewModel.deleteProfile(it) },
                    onInstallAddon = { viewModel.installAddon(it) },
                    onClearAddonFeedback = { viewModel.clearAddonInstallFeedback() },
                    onFinish = { mode -> viewModel.completeOnboarding(mode) }
                )
            } else {
                when (overlayRoute) {
                    OverlayRoute.PLAYER -> {
                        val req = activePlayback
                        if (req != null) {
                            PlayerScreen(
                                request = req,
                                settings = settings,
                                initialPositionMs = resumePositionMs,
                                onSaveProgress = { r, pos, dur -> viewModel.savePlaybackProgress(r, pos, dur) },
                                onSwitchStream = { stream -> viewModel.switchPlaybackStream(stream) },
                                onPlayEpisode = { nextEp ->
                                    val meta = pendingStreamMeta?.first ?: currentMeta
                                    if (meta != null) {
                                        viewModel.resolveStreams(meta, nextEp)
                                        overlayRoute = OverlayRoute.STREAMS
                                    }
                                },
                                onBack = { overlayRoute = OverlayRoute.STREAMS }
                            )
                        } else {
                            overlayRoute = OverlayRoute.NONE
                        }
                    }

                    OverlayRoute.STREAMS -> {
                        val pending = pendingStreamMeta
                        StreamsScreen(
                            meta = pending?.first ?: currentMeta,
                            episode = pending?.second,
                            streams = streams,
                            subtitles = subtitles,
                            errors = streamErrors,
                            isLoading = streamsLoading,
                            autoSelectStream = settings.autoSelectStream,
                            onBack = { overlayRoute = OverlayRoute.DETAILS },
                            onRetry = {
                                val meta = pending?.first ?: currentMeta
                                if (meta != null) viewModel.resolveStreams(meta, pending?.second)
                            },
                            onRetryExtended = {
                                val meta = pending?.first ?: currentMeta
                                if (meta != null) viewModel.resolveStreams(meta, pending?.second, timeoutOverrideSeconds = 90)
                            },
                            onSelectStream = { stream ->
                                viewModel.launchPlayback(stream)
                                scope.launch {
                                    val m = pending?.first ?: currentMeta
                                    resumePositionMs = if (m != null) {
                                        viewModel.getSavedPositionMs(m.id, pending?.second?.id)
                                    } else 0L
                                    overlayRoute = OverlayRoute.PLAYER
                                }
                            },
                            onShowMessage = { msg, err -> viewModel.showToast(msg, err) }
                        )
                    }

                    OverlayRoute.DETAILS -> {
                        val libEntry = libraryItems.firstOrNull {
                            it.contentId == currentMeta?.id && it.type == currentMeta?.type
                        }
                        DetailsScreen(
                            meta = currentMeta,
                            isLoading = metaLoading,
                            error = metaError,
                            libraryEntry = libEntry,
                            progressList = allProgress,
                            collections = collections,
                            onBack = { overlayRoute = OverlayRoute.NONE },
                            onRetry = {
                                currentMeta?.let { viewModel.loadMeta(it.type, it.id, forceRefresh = true) }
                            },
                            onWatch = { meta, ep -> openStreamsFor(meta, ep) },
                            onToggleWatchlist = { viewModel.toggleWatchlist(it) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onToggleWatched = { meta, w -> viewModel.setWatched(meta, w) },
                            onAddToCollection = { colId, meta -> viewModel.addToCollection(colId, meta) }
                        )
                    }

                    OverlayRoute.NONE -> {
                        VelaAmbientBackground {
                            Row(modifier = Modifier.fillMaxSize()) {
                                GlassNavigationRail(
                                    currentRoute = currentDest.route,
                                    activeProfile = activeProfile,
                                    sidebarBehavior = settings.sidebarBehavior,
                                    onNavigate = { currentDest = it },
                                    onSwitchProfileClick = { showProfileSwitcher = true }
                                )

                                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                    AnimatedContent(
                                        targetState = currentDest,
                                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                                        label = "mainDestination"
                                    ) { dest ->
                                        when (dest) {
                                            VelaDestination.HOME -> HomeScreen(
                                                addons = addons,
                                                rows = homeRows,
                                                continueWatching = continueWatching,
                                                libraryItems = libraryItems,
                                                settings = settings,
                                                isLoading = homeLoading,
                                                error = homeError,
                                                onRefresh = { viewModel.refreshHomeCatalogs() },
                                                onOpenAddons = { currentDest = VelaDestination.ADDONS },
                                                onSelectMeta = openMeta,
                                                onWatchMeta = { summary ->
                                                    val quickMeta = MetaDetail(
                                                        id = summary.id,
                                                        type = summary.type,
                                                        name = summary.name,
                                                        poster = summary.poster,
                                                        background = summary.background,
                                                        description = summary.description,
                                                        releaseInfo = summary.releaseInfo,
                                                        genres = summary.genres,
                                                        rating = summary.imdbRating
                                                    )
                                                    viewModel.loadMeta(summary.type, summary.id, summary)
                                                    openStreamsFor(quickMeta, null)
                                                },
                                                onToggleWatchlist = { summary ->
                                                    viewModel.toggleWatchlist(
                                                        MetaDetail(
                                                            id = summary.id,
                                                            type = summary.type,
                                                            name = summary.name,
                                                            poster = summary.poster,
                                                            background = summary.background,
                                                            releaseInfo = summary.releaseInfo,
                                                            rating = summary.imdbRating
                                                        )
                                                    )
                                                },
                                                onResumeProgress = { wp ->
                                                    viewModel.loadMeta(wp.type, wp.contentId)
                                                    val ep = wp.episodeId?.let {
                                                        VideoEpisode(id = it, title = wp.episodeLabel ?: "Episode", season = 1, episode = 1)
                                                    }
                                                    val quickMeta = MetaDetail(
                                                        id = wp.contentId,
                                                        type = wp.type,
                                                        name = wp.title,
                                                        poster = wp.poster,
                                                        background = wp.background
                                                    )
                                                    openStreamsFor(quickMeta, ep)
                                                }
                                            )

                                            VelaDestination.SEARCH -> SearchScreen(
                                                query = searchQuery,
                                                results = searchResults,
                                                history = searchHistory,
                                                searchCapableAddonCount = searchCapableCount,
                                                settings = settings,
                                                isLoading = searchLoading,
                                                onQueryChange = { viewModel.updateSearchQuery(it) },
                                                onSubmitQuery = { viewModel.submitSearch(it) },
                                                onClearHistory = { viewModel.clearSearchHistory() },
                                                onSelectMeta = openMeta,
                                                onOpenAddons = { currentDest = VelaDestination.ADDONS },
                                                onShowMessage = { msg, err -> viewModel.showToast(msg, err) }
                                            )

                                            VelaDestination.DISCOVER -> DiscoverScreen(
                                                options = discoverOptions,
                                                selectedOption = selectedDiscoverOpt,
                                                selectedGenre = selectedGenre,
                                                selectedSort = selectedSort,
                                                items = discoverItems,
                                                settings = settings,
                                                isLoading = discoverLoading,
                                                error = discoverError,
                                                canLoadMore = discoverCanLoadMore,
                                                onSelectOption = { viewModel.selectDiscoverOption(it) },
                                                onSelectGenre = { viewModel.selectDiscoverGenre(it) },
                                                onSelectSort = { viewModel.selectDiscoverSort(it) },
                                                onLoadMore = { viewModel.loadMoreDiscover() },
                                                onSelectMeta = openMeta,
                                                onOpenAddons = { currentDest = VelaDestination.ADDONS }
                                            )

                                            VelaDestination.LIBRARY -> LibraryScreen(
                                                libraryItems = libraryItems,
                                                continueWatching = continueWatching,
                                                allProgress = allProgress,
                                                collections = collections,
                                                settings = settings,
                                                onSelectMeta = openMeta,
                                                onResumeProgress = { wp ->
                                                    viewModel.loadMeta(wp.type, wp.contentId)
                                                    val ep = wp.episodeId?.let {
                                                        VideoEpisode(id = it, title = wp.episodeLabel ?: "Episode", season = 1, episode = 1)
                                                    }
                                                    openStreamsFor(
                                                        MetaDetail(
                                                            id = wp.contentId,
                                                            type = wp.type,
                                                            name = wp.title,
                                                            poster = wp.poster,
                                                            background = wp.background
                                                        ),
                                                        ep
                                                    )
                                                },
                                                onCreateCollection = { viewModel.createCollection(it) },
                                                onDeleteCollection = { viewModel.deleteCollection(it) }
                                            )

                                            VelaDestination.ADDONS -> AddonsScreen(
                                                addons = addons,
                                                loading = addonLoading,
                                                installStatus = addonInstallStatus,
                                                installError = addonInstallError,
                                                onInstallAddon = { viewModel.installAddon(it) },
                                                onRefreshAddon = { viewModel.refreshAddon(it) },
                                                onToggleEnabled = { url, en -> viewModel.toggleAddonEnabled(url, en) },
                                                onMoveAddon = { url, dir -> viewModel.moveAddon(url, dir) },
                                                onRemoveAddon = { viewModel.removeAddon(it) },
                                                onShowMessage = { msg, err -> viewModel.showToast(msg, err) }
                                            )

                                            VelaDestination.SETTINGS -> SettingsScreen(
                                                settings = settings,
                                                profiles = profiles,
                                                addons = addons,
                                                metaCacheCount = metaCacheCount,
                                                onUpdateSettings = { viewModel.updateSettings(it) },
                                                onSelectProfile = { profile ->
                                                    if (profile.hasPin && profile.id != settings.activeProfileId) {
                                                        pinChallengeProfile = profile
                                                    } else {
                                                        viewModel.selectProfile(profile)
                                                    }
                                                },
                                                onCreateProfile = { n, c, p -> viewModel.createProfile(n, c, p) },
                                                onUpdateProfilePin = { id, p -> viewModel.updateProfilePin(id, p) },
                                                onDeleteProfile = { viewModel.deleteProfile(it) },
                                                onOpenAddons = { currentDest = VelaDestination.ADDONS },
                                                onRefreshCatalogs = { viewModel.refreshHomeCatalogs() },
                                                onClearWatchHistory = { viewModel.clearWatchHistory() },
                                                onClearMetaCache = { viewModel.clearMetaCache() },
                                                onShowMessage = { msg, err -> viewModel.showToast(msg, err) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Profile switcher dialog
            if (showProfileSwitcher) {
                val tokens = VelaTheme.tokens
                GlassDialog(onDismiss = { showProfileSwitcher = false }, title = "Switch Profile") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        profiles.forEach { profile ->
                            GlassCard(
                                onClick = {
                                    showProfileSwitcher = false
                                    if (profile.hasPin && profile.id != settings.activeProfileId) {
                                        pinChallengeProfile = profile
                                    } else {
                                        viewModel.selectProfile(profile)
                                    }
                                },
                                selected = profile.id == settings.activeProfileId,
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color(profile.avatarColorHex)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                profile.avatarInitials,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = Color(0xFF07121A)
                                            )
                                        }
                                        Text(profile.name, style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                                    }
                                    if (profile.hasPin) {
                                        Icon(Icons.Rounded.Lock, contentDescription = "PIN protected", tint = tokens.accentPrimary)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        GlassButton(text = "Close", onClick = { showProfileSwitcher = false })
                    }
                }
            }

            // PIN challenge dialog
            pinChallengeProfile?.let { target ->
                var pinInput by remember { mutableStateOf("") }
                var errorText by remember { mutableStateOf<String?>(null) }
                val tokens = VelaTheme.tokens
                GlassDialog(onDismiss = { pinChallengeProfile = null }, title = "Enter PIN for ${target.name}") {
                    GlassSearchField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { pinInput = it; errorText = null } },
                        placeholder = "PIN",
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                    )
                    errorText?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = tokens.danger)
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GlassButton(text = "Cancel", onClick = { pinChallengeProfile = null })
                        GlassButton(
                            text = "Unlock",
                            primary = true,
                            onClick = {
                                scope.launch {
                                    if (viewModel.verifyProfilePin(target, pinInput)) {
                                        viewModel.selectProfile(target)
                                        pinChallengeProfile = null
                                    } else {
                                        errorText = "Incorrect PIN"
                                    }
                                }
                            }
                        )
                    }
                }
            }

            GlassToast(
                message = toast?.text,
                isError = toast?.isError == true,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

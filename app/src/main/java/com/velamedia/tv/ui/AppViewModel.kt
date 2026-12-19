package com.velamedia.tv.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.velamedia.tv.app.AppContainer
import com.velamedia.tv.core.models.CatalogRow
import com.velamedia.tv.core.models.CustomCollection
import com.velamedia.tv.core.models.ExperienceMode
import com.velamedia.tv.core.models.InstalledAddon
import com.velamedia.tv.core.models.LibraryEntry
import com.velamedia.tv.core.models.MetaDetail
import com.velamedia.tv.core.models.MetaSummary
import com.velamedia.tv.core.models.ResourceResult
import com.velamedia.tv.core.models.SearchHistoryEntry
import com.velamedia.tv.core.models.StreamItem
import com.velamedia.tv.core.models.SubtitleItem
import com.velamedia.tv.core.models.UserProfile
import com.velamedia.tv.core.models.UserSettings
import com.velamedia.tv.core.models.VideoEpisode
import com.velamedia.tv.core.models.WatchProgress
import com.velamedia.tv.data.catalog.DiscoverCatalogOption
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ToastMessage(
    val text: String,
    val isError: Boolean = false
)

data class PlaybackRequest(
    val contentId: String,
    val type: String,
    val title: String,
    val episodeId: String? = null,
    val episodeLabel: String? = null,
    val poster: String? = null,
    val background: String? = null,
    val stream: StreamItem,
    val allStreams: List<StreamItem> = listOf(stream),
    val subtitles: List<SubtitleItem> = emptyList(),
    val episodes: List<VideoEpisode> = emptyList(),
    val currentEpisodeIndex: Int = -1
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class AppViewModel(private val container: AppContainer) : ViewModel() {

    val settings: StateFlow<UserSettings> = container.settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    val profiles: StateFlow<List<UserProfile>> = container.profileRepository.profilesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val addons: StateFlow<List<InstalledAddon>> = container.addonRepository.addonsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeProfileId: StateFlow<String> = settings.map { it.activeProfileId }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, "default")

    val libraryItems: StateFlow<List<LibraryEntry>> = activeProfileId
        .flatMapLatest { container.libraryRepository.observeLibrary(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProgress: StateFlow<List<WatchProgress>> = activeProfileId
        .flatMapLatest { container.libraryRepository.observeProgress(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val continueWatching: StateFlow<List<WatchProgress>> = activeProfileId
        .flatMapLatest { container.libraryRepository.observeContinueWatching(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val collections: StateFlow<List<CustomCollection>> = activeProfileId
        .flatMapLatest { container.libraryRepository.observeCollections(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchHistory: StateFlow<List<SearchHistoryEntry>> = activeProfileId
        .flatMapLatest { container.libraryRepository.observeSearchHistory(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Home state
    private val _homeRows = MutableStateFlow<List<CatalogRow>>(emptyList())
    val homeRows: StateFlow<List<CatalogRow>> = _homeRows.asStateFlow()

    private val _homeLoading = MutableStateFlow(false)
    val homeLoading: StateFlow<Boolean> = _homeLoading.asStateFlow()

    private val _homeError = MutableStateFlow<String?>(null)
    val homeError: StateFlow<String?> = _homeError.asStateFlow()

    // Search state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<MetaSummary>>(emptyList())
    val searchResults: StateFlow<List<MetaSummary>> = _searchResults.asStateFlow()

    private val _searchLoading = MutableStateFlow(false)
    val searchLoading: StateFlow<Boolean> = _searchLoading.asStateFlow()

    private val _searchCapableCount = MutableStateFlow(0)
    val searchCapableCount: StateFlow<Int> = _searchCapableCount.asStateFlow()

    // Discover state
    private val _discoverOptions = MutableStateFlow<List<DiscoverCatalogOption>>(emptyList())
    val discoverOptions: StateFlow<List<DiscoverCatalogOption>> = _discoverOptions.asStateFlow()

    private val _selectedDiscoverOption = MutableStateFlow<DiscoverCatalogOption?>(null)
    val selectedDiscoverOption: StateFlow<DiscoverCatalogOption?> = _selectedDiscoverOption.asStateFlow()

    private val _selectedGenre = MutableStateFlow<String?>(null)
    val selectedGenre: StateFlow<String?> = _selectedGenre.asStateFlow()

    private val _selectedSort = MutableStateFlow<String?>(null)
    val selectedSort: StateFlow<String?> = _selectedSort.asStateFlow()

    private val _discoverItems = MutableStateFlow<List<MetaSummary>>(emptyList())
    val discoverItems: StateFlow<List<MetaSummary>> = _discoverItems.asStateFlow()

    private val _discoverLoading = MutableStateFlow(false)
    val discoverLoading: StateFlow<Boolean> = _discoverLoading.asStateFlow()

    private val _discoverError = MutableStateFlow<String?>(null)
    val discoverError: StateFlow<String?> = _discoverError.asStateFlow()

    private val _discoverCanLoadMore = MutableStateFlow(false)
    val discoverCanLoadMore: StateFlow<Boolean> = _discoverCanLoadMore.asStateFlow()

    // Details state
    private val _currentMeta = MutableStateFlow<MetaDetail?>(null)
    val currentMeta: StateFlow<MetaDetail?> = _currentMeta.asStateFlow()

    private val _metaLoading = MutableStateFlow(false)
    val metaLoading: StateFlow<Boolean> = _metaLoading.asStateFlow()

    private val _metaError = MutableStateFlow<String?>(null)
    val metaError: StateFlow<String?> = _metaError.asStateFlow()

    // Streams state
    private val _streams = MutableStateFlow<List<StreamItem>>(emptyList())
    val streams: StateFlow<List<StreamItem>> = _streams.asStateFlow()

    private val _streamErrors = MutableStateFlow<List<String>>(emptyList())
    val streamErrors: StateFlow<List<String>> = _streamErrors.asStateFlow()

    private val _subtitles = MutableStateFlow<List<SubtitleItem>>(emptyList())
    val subtitles: StateFlow<List<SubtitleItem>> = _subtitles.asStateFlow()

    private val _streamsLoading = MutableStateFlow(false)
    val streamsLoading: StateFlow<Boolean> = _streamsLoading.asStateFlow()

    private val _activeStreamContext = MutableStateFlow<PlaybackRequest?>(null)
    val activePlayback: StateFlow<PlaybackRequest?> = _activeStreamContext.asStateFlow()

    private val _pendingStreamMeta = MutableStateFlow<Triple<MetaDetail, VideoEpisode?, String>?>(null)
    val pendingStreamMeta: StateFlow<Triple<MetaDetail, VideoEpisode?, String>?> = _pendingStreamMeta.asStateFlow()

    // Add-on installation status
    private val _addonActionLoading = MutableStateFlow(false)
    val addonActionLoading: StateFlow<Boolean> = _addonActionLoading.asStateFlow()

    private val _addonInstallStatus = MutableStateFlow<String?>(null)
    val addonInstallStatus: StateFlow<String?> = _addonInstallStatus.asStateFlow()

    private val _addonInstallError = MutableStateFlow<String?>(null)
    val addonInstallError: StateFlow<String?> = _addonInstallError.asStateFlow()

    // Meta cache count for diagnostics
    private val _metaCacheCount = MutableStateFlow(0)
    val metaCacheCount: StateFlow<Int> = _metaCacheCount.asStateFlow()

    // Toast
    private val _toast = MutableStateFlow<ToastMessage?>(null)
    val toast: StateFlow<ToastMessage?> = _toast.asStateFlow()

    private var toastJob: Job? = null
    private var searchJob: Job? = null
    private var streamsJob: Job? = null
    private var discoverSkip: Int = 0

    init {
        viewModelScope.launch {
            container.profileRepository.ensureDefaultProfile()
            refreshDiagnostics()
        }
        viewModelScope.launch {
            addons
                .map { list -> list.filter { it.enabled }.map { "${it.manifestUrl}:${it.priority}" } }
                .distinctUntilChanged()
                .collect {
                    _searchCapableCount.value = container.catalogRepository.getSearchCapableAddonCount()
                    refreshHomeCatalogs()
                    refreshDiscoverOptions()
                }
        }
        viewModelScope.launch {
            _searchQuery
                .debounce(380)
                .distinctUntilChanged()
                .collect { query ->
                    performSearch(query)
                }
        }
    }

    fun showToast(text: String, isError: Boolean = false) {
        toastJob?.cancel()
        _toast.value = ToastMessage(text, isError)
        toastJob = viewModelScope.launch {
            kotlinx.coroutines.delay(3200)
            _toast.value = null
        }
    }

    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch {
            container.settingsStore.update(transform)
        }
    }

    fun completeOnboarding(mode: ExperienceMode) {
        updateSettings { it.copy(onboardingCompleted = true, experienceMode = mode) }
    }

    // Profiles
    fun selectProfile(profile: UserProfile) {
        updateSettings { it.copy(activeProfileId = profile.id) }
        showToast("Switched to ${profile.name}")
    }

    fun createProfile(name: String, colorHex: Long, pin: String?) {
        viewModelScope.launch {
            val created = container.profileRepository.createProfile(name, colorHex, pin)
            updateSettings { it.copy(activeProfileId = created.id) }
            showToast("Created profile '${created.name}'")
        }
    }

    fun renameProfile(id: String, name: String) {
        viewModelScope.launch {
            container.profileRepository.renameProfile(id, name)
            showToast("Profile updated")
        }
    }

    fun updateProfilePin(id: String, pin: String?) {
        viewModelScope.launch {
            container.profileRepository.updatePin(id, pin)
            showToast(if (pin.isNullOrBlank()) "PIN removed" else "PIN updated")
        }
    }

    suspend fun verifyProfilePin(profile: UserProfile, enteredPin: String): Boolean =
        container.profileRepository.verifyPin(profile, enteredPin)

    fun deleteProfile(id: String) {
        viewModelScope.launch {
            val deleted = container.profileRepository.deleteProfile(id)
            if (deleted) {
                val remaining = profiles.value.firstOrNull { it.id != id }
                if (remaining != null && activeProfileId.value == id) {
                    updateSettings { it.copy(activeProfileId = remaining.id) }
                }
                showToast("Profile deleted")
            } else {
                showToast("At least one profile is required", isError = true)
            }
        }
    }

    // Add-ons
    fun clearAddonInstallFeedback() {
        _addonInstallStatus.value = null
        _addonInstallError.value = null
    }

    fun installAddon(rawUrl: String) {
        viewModelScope.launch {
            _addonActionLoading.value = true
            _addonInstallStatus.value = null
            _addonInstallError.value = null
            val currentSettings = settings.value
            val res = container.addonRepository.installAddon(
                rawUrl = rawUrl,
                timeoutSeconds = currentSettings.networkTimeoutSeconds,
                allowLocalHttp = currentSettings.allowLocalHttpAddons
            )
            _addonActionLoading.value = false
            when (res) {
                is ResourceResult.Success -> {
                    val m = res.data.manifest
                    _addonInstallStatus.value = "Installed ${m.name} v${m.version} (${m.catalogs.size} catalogs)"
                    showToast("Installed ${m.name}")
                }
                is ResourceResult.Error -> {
                    _addonInstallError.value = res.message
                    showToast(res.message, isError = true)
                }
            }
        }
    }

    fun refreshAddon(manifestUrl: String) {
        viewModelScope.launch {
            _addonActionLoading.value = true
            when (val res = container.addonRepository.refreshAddon(manifestUrl, settings.value.networkTimeoutSeconds)) {
                is ResourceResult.Success -> {
                    showToast("Refreshed ${res.data.manifest.name}")
                    refreshHomeCatalogs()
                }
                is ResourceResult.Error -> showToast(res.message, isError = true)
            }
            _addonActionLoading.value = false
        }
    }

    fun toggleAddonEnabled(manifestUrl: String, enabled: Boolean) {
        viewModelScope.launch {
            container.addonRepository.setEnabled(manifestUrl, enabled)
        }
    }

    fun moveAddon(manifestUrl: String, direction: Int) {
        viewModelScope.launch {
            container.addonRepository.moveAddon(manifestUrl, direction)
        }
    }

    fun removeAddon(manifestUrl: String) {
        viewModelScope.launch {
            container.addonRepository.removeAddon(manifestUrl)
            showToast("Add-on removed")
        }
    }

    // Home
    fun refreshHomeCatalogs() {
        viewModelScope.launch {
            val enabled = addons.value.any { it.enabled }
            if (!enabled) {
                _homeRows.value = emptyList()
                _homeError.value = null
                _homeLoading.value = false
                return@launch
            }
            _homeLoading.value = true
            _homeError.value = null
            try {
                val rows = container.catalogRepository.loadHomeCatalogRows(settings.value.networkTimeoutSeconds)
                _homeRows.value = rows
            } catch (e: Exception) {
                _homeError.value = e.message ?: "Unable to load catalogs."
            } finally {
                _homeLoading.value = false
            }
        }
    }

    // Search
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun submitSearch(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            container.libraryRepository.recordSearchQuery(activeProfileId.value, query)
        }
        performSearch(query)
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            container.libraryRepository.clearSearchHistory(activeProfileId.value)
            showToast("Search history cleared")
        }
    }

    private fun performSearch(query: String) {
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            _searchResults.value = emptyList()
            _searchLoading.value = false
            return
        }
        searchJob = viewModelScope.launch {
            _searchLoading.value = true
            container.catalogRepository.searchProgressive(trimmed, settings.value.networkTimeoutSeconds)
                .collect { items ->
                    _searchResults.value = items
                }
            _searchLoading.value = false
        }
    }

    // Discover
    fun refreshDiscoverOptions() {
        viewModelScope.launch {
            val opts = container.catalogRepository.getDiscoverCatalogOptions()
            _discoverOptions.value = opts
            val currentKey = _selectedDiscoverOption.value?.key
            val picked = opts.firstOrNull { it.key == currentKey } ?: opts.firstOrNull()
            _selectedDiscoverOption.value = picked
            if (picked != null) {
                loadDiscover(picked, null, null, reset = true)
            } else {
                _discoverItems.value = emptyList()
                _discoverCanLoadMore.value = false
            }
        }
    }

    fun selectDiscoverOption(option: DiscoverCatalogOption) {
        _selectedDiscoverOption.value = option
        _selectedGenre.value = null
        _selectedSort.value = null
        loadDiscover(option, null, null, reset = true)
    }

    fun selectDiscoverGenre(genre: String?) {
        val option = _selectedDiscoverOption.value ?: return
        _selectedGenre.value = genre
        loadDiscover(option, genre, _selectedSort.value, reset = true)
    }

    fun selectDiscoverSort(sort: String?) {
        val option = _selectedDiscoverOption.value ?: return
        _selectedSort.value = sort
        loadDiscover(option, _selectedGenre.value, sort, reset = true)
    }

    fun loadMoreDiscover() {
        val option = _selectedDiscoverOption.value ?: return
        if (_discoverLoading.value || !_discoverCanLoadMore.value) return
        loadDiscover(option, _selectedGenre.value, _selectedSort.value, reset = false)
    }

    private fun loadDiscover(
        option: DiscoverCatalogOption,
        genre: String?,
        sort: String?,
        reset: Boolean
    ) {
        viewModelScope.launch {
            if (reset) {
                discoverSkip = 0
                _discoverItems.value = emptyList()
            }
            _discoverLoading.value = true
            _discoverError.value = null
            val res = container.catalogRepository.loadDiscoverPage(
                option = option,
                genre = genre,
                sort = sort,
                skip = discoverSkip,
                timeoutSeconds = settings.value.networkTimeoutSeconds
            )
            _discoverLoading.value = false
            when (res) {
                is ResourceResult.Success -> {
                    val existing = if (reset) emptyList() else _discoverItems.value
                    val merged = (existing + res.data).distinctBy { "${it.type}:${it.id}" }
                    _discoverItems.value = merged
                    discoverSkip = merged.size
                    _discoverCanLoadMore.value = option.catalog.supportsSkip() && res.data.isNotEmpty()
                }
                is ResourceResult.Error -> _discoverError.value = res.message
            }
        }
    }

    // Details
    fun loadMeta(type: String, id: String, fallbackSummary: MetaSummary? = null, forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _metaLoading.value = true
            _metaError.value = null
            if (fallbackSummary != null && _currentMeta.value?.id != id) {
                _currentMeta.value = MetaDetail(
                    id = fallbackSummary.id,
                    type = fallbackSummary.type,
                    name = fallbackSummary.name,
                    poster = fallbackSummary.poster,
                    background = fallbackSummary.background,
                    logo = fallbackSummary.logo,
                    description = fallbackSummary.description,
                    releaseInfo = fallbackSummary.releaseInfo,
                    genres = fallbackSummary.genres,
                    rating = fallbackSummary.imdbRating,
                    ratingSource = if (!fallbackSummary.imdbRating.isNullOrBlank()) "IMDb" else null,
                    sourceAddonName = fallbackSummary.addonName
                )
            }
            val res = container.catalogRepository.fetchMetaDetail(
                type = type,
                contentId = id,
                timeoutSeconds = settings.value.networkTimeoutSeconds,
                forceRefresh = forceRefresh
            )
            _metaLoading.value = false
            when (res) {
                is ResourceResult.Success -> {
                    _currentMeta.value = res.data
                    refreshDiagnostics()
                }
                is ResourceResult.Error -> {
                    if (_currentMeta.value?.id != id) {
                        _metaError.value = res.message
                    } else {
                        showToast("Showing catalog preview (${res.message})", isError = false)
                    }
                }
            }
        }
    }

    // Library mutations
    fun toggleWatchlist(meta: MetaDetail) {
        viewModelScope.launch {
            val added = container.libraryRepository.toggleWatchlist(activeProfileId.value, meta)
            showToast(if (added) "Added to Watchlist" else "Removed from Watchlist")
        }
    }

    fun toggleFavorite(meta: MetaDetail) {
        viewModelScope.launch {
            val added = container.libraryRepository.toggleFavorite(activeProfileId.value, meta)
            showToast(if (added) "Added to Favorites" else "Removed from Favorites")
        }
    }

    fun setWatched(meta: MetaDetail, watched: Boolean) {
        viewModelScope.launch {
            container.libraryRepository.setWatched(activeProfileId.value, meta, watched)
            showToast(if (watched) "Marked as Watched" else "Marked as Unwatched")
        }
    }

    fun removeFromLibrary(contentId: String, type: String) {
        viewModelScope.launch {
            container.libraryRepository.removeFromLibrary(activeProfileId.value, contentId, type)
            showToast("Removed from Library")
        }
    }

    fun createCollection(name: String) {
        viewModelScope.launch {
            container.libraryRepository.createCollection(activeProfileId.value, name)
            showToast("Collection created")
        }
    }

    fun addToCollection(collectionId: String, meta: MetaDetail) {
        viewModelScope.launch {
            container.libraryRepository.addToCollection(activeProfileId.value, collectionId, meta)
            showToast("Added to collection")
        }
    }

    fun deleteCollection(collectionId: String) {
        viewModelScope.launch {
            container.libraryRepository.deleteCollection(collectionId)
            showToast("Collection deleted")
        }
    }

    fun clearWatchHistory() {
        viewModelScope.launch {
            container.libraryRepository.clearWatchHistory(activeProfileId.value)
            showToast("Watch history cleared")
        }
    }

    // Streams & playback
    fun resolveStreams(
        meta: MetaDetail,
        episode: VideoEpisode? = null,
        timeoutOverrideSeconds: Int? = null
    ) {
        val videoId = episode?.id ?: meta.id
        _pendingStreamMeta.value = Triple(meta, episode, videoId)
        streamsJob?.cancel()
        streamsJob = viewModelScope.launch {
            _streamsLoading.value = true
            _streams.value = emptyList()
            _streamErrors.value = emptyList()
            _subtitles.value = emptyList()
            val streamTimeout = timeoutOverrideSeconds ?: settings.value.streamTimeoutSeconds
            val subTimeout = settings.value.networkTimeoutSeconds

            // Resolve subtitles concurrently so they never delay playable streams
            launch {
                val foundSubs = container.catalogRepository.fetchSubtitles(meta.type, videoId, subTimeout)
                _subtitles.value = foundSubs
            }

            // Stream results progressively as each add-on finishes
            container.catalogRepository.fetchStreamsProgressive(meta.type, videoId, streamTimeout)
                .collect { (foundStreams, errors) ->
                    _streams.value = foundStreams
                    _streamErrors.value = errors
                }
            _streamsLoading.value = false
        }
    }

    fun launchPlayback(stream: StreamItem) {
        val pending = _pendingStreamMeta.value ?: return
        val (meta, episode, _) = pending
        val combinedSubs = (stream.subtitles + _subtitles.value).distinctBy { it.url }
        val epIndex = if (episode != null) meta.videos.indexOfFirst { it.id == episode.id } else -1
        _activeStreamContext.value = PlaybackRequest(
            contentId = meta.id,
            type = meta.type,
            title = meta.name,
            episodeId = episode?.id,
            episodeLabel = episode?.let { "${it.codeLabel} · ${it.title}" },
            poster = meta.poster,
            background = episode?.thumbnail ?: meta.background,
            stream = stream,
            allStreams = _streams.value.filter { it.isPlayableInMedia3 },
            subtitles = combinedSubs,
            episodes = meta.videos,
            currentEpisodeIndex = epIndex
        )
    }

    fun switchPlaybackStream(stream: StreamItem) {
        val current = _activeStreamContext.value ?: return
        val combinedSubs = (stream.subtitles + current.subtitles).distinctBy { it.url }
        _activeStreamContext.value = current.copy(stream = stream, subtitles = combinedSubs)
    }

    suspend fun getSavedPositionMs(contentId: String, episodeId: String?): Long {
        if (!settings.value.resumePlayback) return 0L
        val progress = container.libraryRepository.getProgressForPlayback(activeProfileId.value, contentId, episodeId)
        return if (progress != null && !progress.completed) progress.positionMs else 0L
    }

    fun savePlaybackProgress(
        request: PlaybackRequest,
        positionMs: Long,
        durationMs: Long
    ) {
        if (!settings.value.autoProgressUpdates) return
        if (positionMs < 1_000L && durationMs <= 0L) return
        viewModelScope.launch {
            container.libraryRepository.saveProgress(
                profileId = activeProfileId.value,
                contentId = request.contentId,
                type = request.type,
                episodeId = request.episodeId,
                episodeLabel = request.episodeLabel,
                title = request.title,
                poster = request.poster,
                background = request.background,
                positionMs = positionMs,
                durationMs = durationMs
            )
        }
    }

    fun clearMetaCache() {
        viewModelScope.launch {
            container.catalogRepository.clearMetaCache()
            refreshDiagnostics()
            showToast("Metadata cache cleared")
        }
    }

    fun refreshDiagnostics() {
        viewModelScope.launch {
            _metaCacheCount.value = container.catalogRepository.getMetaCacheCount()
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppViewModel(container) as T
        }
    }
}

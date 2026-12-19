package com.velamedia.tv.data.catalog

import com.velamedia.tv.core.models.CatalogDefinition
import com.velamedia.tv.core.models.CatalogRow
import com.velamedia.tv.core.models.InstalledAddon
import com.velamedia.tv.core.models.MetaDetail
import com.velamedia.tv.core.models.MetaSummary
import com.velamedia.tv.core.models.ResourceResult
import com.velamedia.tv.core.models.StreamItem
import com.velamedia.tv.core.models.SubtitleItem
import com.velamedia.tv.core.network.StremioHttpClient
import com.velamedia.tv.core.network.StremioProtocolParser
import com.velamedia.tv.core.storage.MetaCacheDao
import com.velamedia.tv.core.storage.MetaCacheEntity
import com.velamedia.tv.data.addons.AddonRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class DiscoverCatalogOption(
    val addon: InstalledAddon,
    val catalog: CatalogDefinition
) {
    val key: String get() = "${addon.manifestUrl}::${catalog.type}::${catalog.id}"
    val label: String get() = "${catalog.displayName} (${catalog.type.replaceFirstChar { it.uppercase() }})"
}

class CatalogRepository(
    private val addonRepository: AddonRepository,
    private val httpClient: StremioHttpClient,
    private val metaCacheDao: MetaCacheDao
) {
    companion object {
        private const val META_CACHE_TTL_MS = 6L * 60L * 60L * 1000L // 6 hours
    }

    suspend fun loadHomeCatalogRows(timeoutSeconds: Int): List<CatalogRow> = coroutineScope {
        val addons = addonRepository.getEnabledAddons()
        val eligible = addons.flatMap { addon ->
            addon.manifest.catalogs
                .filter { !it.requiresExtra("search") && !it.requiresExtra("genre") }
                .map { catalog -> addon to catalog }
        }
        eligible.take(14).map { (addon, catalog) ->
            async {
                val key = "${addon.manifestUrl}::${catalog.type}::${catalog.id}"
                when (val result = httpClient.fetchCatalog(addon, catalog.type, catalog.id, emptyMap(), timeoutSeconds)) {
                    is ResourceResult.Success -> CatalogRow(
                        rowKey = key,
                        title = catalog.displayName,
                        addonName = addon.manifest.name,
                        manifestUrl = addon.manifestUrl,
                        type = catalog.type,
                        catalogId = catalog.id,
                        items = result.data.distinctBy { "${it.type}:${it.id}" },
                        supportsSkip = catalog.supportsSkip()
                    )
                    is ResourceResult.Error -> CatalogRow(
                        rowKey = key,
                        title = catalog.displayName,
                        addonName = addon.manifest.name,
                        manifestUrl = addon.manifestUrl,
                        type = catalog.type,
                        catalogId = catalog.id,
                        items = emptyList(),
                        supportsSkip = catalog.supportsSkip(),
                        error = result.message
                    )
                }
            }
        }.awaitAll().filter { it.items.isNotEmpty() || it.error != null }
    }

    suspend fun getDiscoverCatalogOptions(): List<DiscoverCatalogOption> {
        val addons = addonRepository.getEnabledAddons()
        return addons.flatMap { addon ->
            addon.manifest.catalogs
                .filter { !it.requiresExtra("search") }
                .map { DiscoverCatalogOption(addon, it) }
        }
    }

    suspend fun loadDiscoverPage(
        option: DiscoverCatalogOption,
        genre: String?,
        sort: String?,
        skip: Int,
        timeoutSeconds: Int
    ): ResourceResult<List<MetaSummary>> {
        val extras = linkedMapOf<String, String>()
        if (!genre.isNullOrBlank() && option.catalog.supportsExtra("genre")) {
            extras["genre"] = genre
        }
        if (!sort.isNullOrBlank() && option.catalog.supportsExtra("sort")) {
            extras["sort"] = sort
        }
        if (skip > 0 && option.catalog.supportsSkip()) {
            extras["skip"] = skip.toString()
        }
        return httpClient.fetchCatalog(
            addon = option.addon,
            type = option.catalog.type,
            catalogId = option.catalog.id,
            extras = extras,
            timeoutSeconds = timeoutSeconds
        )
    }

    fun searchProgressive(
        query: String,
        timeoutSeconds: Int
    ): Flow<List<MetaSummary>> = flow {
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val addons = addonRepository.getEnabledAddons()
        val targets = addons.flatMap { addon ->
            addon.manifest.searchableCatalogs().map { catalog -> addon to catalog }
        }
        if (targets.isEmpty()) {
            emit(emptyList())
            return@flow
        }

        val accumulated = linkedMapOf<String, MetaSummary>()
        coroutineScope {
            val deferreds = targets.map { (addon, catalog) ->
                async {
                    httpClient.fetchCatalog(
                        addon = addon,
                        type = catalog.type,
                        catalogId = catalog.id,
                        extras = mapOf("search" to trimmed),
                        timeoutSeconds = timeoutSeconds
                    )
                }
            }
            for (d in deferreds) {
                val res = d.await()
                if (res is ResourceResult.Success) {
                    res.data.forEach { item ->
                        val dedupKey = "${item.type}:${item.id}"
                        accumulated.putIfAbsent(dedupKey, item)
                    }
                    emit(accumulated.values.toList())
                }
            }
        }
        emit(accumulated.values.toList())
    }

    suspend fun getSearchCapableAddonCount(): Int =
        addonRepository.getEnabledAddons().count { it.manifest.searchableCatalogs().isNotEmpty() }

    suspend fun fetchMetaDetail(
        type: String,
        contentId: String,
        timeoutSeconds: Int,
        forceRefresh: Boolean = false
    ): ResourceResult<MetaDetail> {
        if (!forceRefresh) {
            val cached = metaCacheDao.get(type, contentId)
            if (cached != null && (System.currentTimeMillis() - cached.cachedAt) < META_CACHE_TTL_MS) {
                StremioProtocolParser.parseMetaDetail(cached.jsonPayload, cached.sourceAddonName)
                    .getOrNull()?.let { return ResourceResult.Success(it) }
            }
        }

        val matchingAddons = addonRepository.getEnabledAddons()
            .filter { it.manifest.supportsResource("meta", type, contentId) }

        if (matchingAddons.isEmpty()) {
            return ResourceResult.Error("No installed add-on provides metadata for '$type' ($contentId).")
        }

        var lastError = "Unable to load metadata."
        for (addon in matchingAddons) {
            when (val result = httpClient.fetchMeta(addon, type, contentId, timeoutSeconds)) {
                is ResourceResult.Success -> {
                    cacheMeta(result.data)
                    return result
                }
                is ResourceResult.Error -> lastError = "${addon.manifest.name}: ${result.message}"
            }
        }
        return ResourceResult.Error(lastError)
    }

    suspend fun fetchStreams(
        type: String,
        videoId: String,
        timeoutSeconds: Int
    ): Pair<List<StreamItem>, List<String>> = coroutineScope {
        val matchingAddons = addonRepository.getEnabledAddons()
            .filter { it.manifest.supportsResource("stream", type, videoId) }

        if (matchingAddons.isEmpty()) {
            return@coroutineScope emptyList<StreamItem>() to listOf("No installed add-on supports streams for this item.")
        }

        val responses = matchingAddons.map { addon ->
            async { addon.manifest.name to httpClient.fetchStreams(addon, type, videoId, timeoutSeconds) }
        }.awaitAll()

        val streams = mutableListOf<StreamItem>()
        val errors = mutableListOf<String>()
        responses.forEach { (addonName, res) ->
            when (res) {
                is ResourceResult.Success -> streams.addAll(res.data)
                is ResourceResult.Error -> errors.add("$addonName: ${res.message}")
            }
        }
        // Deduplicate exact matching URLs while preserving provider order
        val deduped = streams.distinctBy { it.url ?: it.infoHash ?: it.externalUrl ?: it.id }
        deduped to errors
    }

    /**
     * Emits cumulative (streams, errors) progressively as each matching add-on completes,
     * so fast providers appear immediately without waiting for slow or timed-out add-ons.
     */
    fun fetchStreamsProgressive(
        type: String,
        videoId: String,
        timeoutSeconds: Int
    ): Flow<Pair<List<StreamItem>, List<String>>> = channelFlow {
        val matchingAddons = addonRepository.getEnabledAddons()
            .filter { it.manifest.supportsResource("stream", type, videoId) }

        if (matchingAddons.isEmpty()) {
            send(emptyList<StreamItem>() to listOf("No installed add-on supports streams for this item."))
            return@channelFlow
        }

        val lock = Any()
        val streams = mutableListOf<StreamItem>()
        val errors = mutableListOf<String>()
        matchingAddons.forEach { addon ->
            launch {
                val res = httpClient.fetchStreams(addon, type, videoId, timeoutSeconds)
                val snapshot = synchronized(lock) {
                    when (res) {
                        is ResourceResult.Success -> streams.addAll(res.data)
                        is ResourceResult.Error -> errors.add("${addon.manifest.name}: ${res.message}")
                    }
                    streams.distinctBy { it.url ?: it.infoHash ?: it.externalUrl ?: it.id } to errors.toList()
                }
                send(snapshot)
            }
        }
    }

    suspend fun fetchSubtitles(
        type: String,
        videoId: String,
        timeoutSeconds: Int
    ): List<SubtitleItem> = coroutineScope {
        val matchingAddons = addonRepository.getEnabledAddons()
            .filter { it.manifest.supportsResource("subtitles", type, videoId) }
        matchingAddons.map { addon ->
            async {
                when (val res = httpClient.fetchSubtitles(addon, type, videoId, timeoutSeconds)) {
                    is ResourceResult.Success -> res.data
                    is ResourceResult.Error -> emptyList()
                }
            }
        }.awaitAll().flatten().distinctBy { it.url }
    }

    suspend fun clearMetaCache() = metaCacheDao.clearAll()

    suspend fun getMetaCacheCount(): Int = metaCacheDao.count()

    private suspend fun cacheMeta(meta: MetaDetail) {
        val obj = JSONObject().apply {
            put("id", meta.id)
            put("type", meta.type)
            put("name", meta.name)
            meta.originalTitle?.let { put("originalTitle", it) }
            meta.poster?.let { put("poster", it) }
            meta.background?.let { put("background", it) }
            meta.logo?.let { put("logo", it) }
            meta.description?.let { put("description", it) }
            meta.releaseInfo?.let { put("releaseInfo", it) }
            meta.runtime?.let { put("runtime", it) }
            meta.rating?.let { put("imdbRating", it) }
            meta.certification?.let { put("certification", it) }
            meta.country?.let { put("country", it) }
            meta.language?.let { put("language", it) }
            put("genres", JSONArray(meta.genres))
            put("cast", JSONArray(meta.cast))
            put("director", JSONArray(meta.director))
            val videosArr = JSONArray()
            meta.videos.forEach { v ->
                videosArr.put(
                    JSONObject().apply {
                        put("id", v.id)
                        put("title", v.title)
                        put("season", v.season)
                        put("episode", v.episode)
                        v.overview?.let { put("overview", it) }
                        v.thumbnail?.let { put("thumbnail", it) }
                        v.released?.let { put("released", it) }
                    }
                )
            }
            put("videos", videosArr)
        }
        val wrapped = JSONObject().put("meta", obj).toString()
        metaCacheDao.upsert(
            MetaCacheEntity(
                type = meta.type,
                contentId = meta.id,
                jsonPayload = wrapped,
                sourceAddonName = meta.sourceAddonName,
                cachedAt = System.currentTimeMillis()
            )
        )
    }
}

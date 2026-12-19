package com.velamedia.tv.core.models

/**
 * Stremio-compatible Add-on Protocol domain models.
 * Follows https://nuvio.tv/docs/addon-protocol
 */
data class AddonManifest(
    val id: String,
    val version: String,
    val name: String,
    val description: String = "",
    val logo: String? = null,
    val background: String? = null,
    val types: List<String> = emptyList(),
    val idPrefixes: List<String> = emptyList(),
    val resources: List<ManifestResource> = emptyList(),
    val catalogs: List<CatalogDefinition> = emptyList(),
    val behaviorHints: BehaviorHints = BehaviorHints()
) {
    fun supportsResource(
        resourceName: String,
        type: String? = null,
        id: String? = null
    ): Boolean {
        val matching = resources.filter { it.name.equals(resourceName, ignoreCase = true) }
        if (matching.isEmpty()) return false
        return matching.any { res ->
            val resTypes = res.types.ifEmpty { types }
            val typeOk = type == null || resTypes.isEmpty() || resTypes.any { it.equals(type, ignoreCase = true) }
            val prefixes = res.idPrefixes.ifEmpty { idPrefixes }
            val prefixOk = id == null || prefixes.isEmpty() || prefixes.any { id.startsWith(it) }
            typeOk && prefixOk
        }
    }

    fun searchableCatalogs(): List<CatalogDefinition> = catalogs.filter { it.supportsSearch() }
}

data class ManifestResource(
    val name: String,
    val types: List<String> = emptyList(),
    val idPrefixes: List<String> = emptyList()
)

data class CatalogDefinition(
    val type: String,
    val id: String,
    val name: String = "",
    val extra: List<CatalogExtra> = emptyList(),
    val extraSupported: List<String> = emptyList(),
    val extraRequired: List<String> = emptyList()
) {
    val displayName: String
        get() = name.ifBlank { id.replaceFirstChar { it.uppercase() } }

    fun supportsExtra(name: String): Boolean =
        extra.any { it.name.equals(name, ignoreCase = true) } ||
            extraSupported.any { it.equals(name, ignoreCase = true) }

    fun requiresExtra(name: String): Boolean =
        extra.any { it.name.equals(name, ignoreCase = true) && it.isRequired } ||
            extraRequired.any { it.equals(name, ignoreCase = true) }

    fun supportsSearch(): Boolean = supportsExtra("search")
    fun supportsSkip(): Boolean = supportsExtra("skip")
    fun genreOptions(): List<String> =
        extra.firstOrNull { it.name.equals("genre", ignoreCase = true) }?.options ?: emptyList()

    fun sortOptions(): List<String> =
        extra.firstOrNull { it.name.equals("sort", ignoreCase = true) }?.options ?: emptyList()
}

data class CatalogExtra(
    val name: String,
    val isRequired: Boolean = false,
    val options: List<String> = emptyList(),
    val optionsLimit: Int? = null
)

data class BehaviorHints(
    val configurable: Boolean = false,
    val configurationRequired: Boolean = false,
    val adult: Boolean = false,
    val p2p: Boolean = false
)

data class InstalledAddon(
    val manifestUrl: String,
    val manifest: AddonManifest,
    val enabled: Boolean = true,
    val priority: Int = 0,
    val lastSyncedAt: Long = 0L,
    val lastError: String? = null
) {
    /**
     * Base URL excluding /manifest.json while preserving any path configuration segment.
     */
    val transportBaseUrl: String
        get() {
            val withoutQuery = manifestUrl.substringBefore("?")
            return withoutQuery.removeSuffix("/manifest.json").trimEnd('/')
        }

    val querySuffix: String
        get() = if (manifestUrl.contains("?")) "?" + manifestUrl.substringAfter("?") else ""

    val configureUrl: String?
        get() = if (manifest.behaviorHints.configurable || manifest.behaviorHints.configurationRequired) {
            "$transportBaseUrl/configure$querySuffix"
        } else null
}

data class MetaSummary(
    val id: String,
    val type: String,
    val name: String,
    val poster: String? = null,
    val posterShape: String = "poster",
    val background: String? = null,
    val logo: String? = null,
    val description: String? = null,
    val releaseInfo: String? = null,
    val imdbRating: String? = null,
    val genres: List<String> = emptyList(),
    val addonName: String? = null
)

data class MetaDetail(
    val id: String,
    val type: String,
    val name: String,
    val originalTitle: String? = null,
    val poster: String? = null,
    val background: String? = null,
    val logo: String? = null,
    val description: String? = null,
    val releaseInfo: String? = null,
    val runtime: String? = null,
    val genres: List<String> = emptyList(),
    val rating: String? = null,
    val ratingSource: String? = null,
    val certification: String? = null,
    val cast: List<String> = emptyList(),
    val director: List<String> = emptyList(),
    val country: String? = null,
    val language: String? = null,
    val videos: List<VideoEpisode> = emptyList(),
    val sourceAddonName: String? = null,
    val trailerStreamUrl: String? = null
) {
    val isSeries: Boolean
        get() = type.equals("series", ignoreCase = true) ||
            type.equals("anime", ignoreCase = true) ||
            videos.isNotEmpty()

    val seasonNumbers: List<Int>
        get() = videos.map { it.season }.distinct().sorted()
}

data class VideoEpisode(
    val id: String,
    val title: String,
    val season: Int,
    val episode: Int,
    val overview: String? = null,
    val thumbnail: String? = null,
    val released: String? = null,
    val introStartMs: Long? = null,
    val introEndMs: Long? = null,
    val outroStartMs: Long? = null
) {
    val codeLabel: String
        get() = if (season > 0) "S%02dE%02d".format(season, episode) else "Ep $episode"
}

enum class StreamKind {
    DIRECT_HTTP,
    HLS,
    DASH,
    EXTERNAL_URL,
    UNSUPPORTED_TORRENT,
    UNSUPPORTED_YOUTUBE,
    UNSUPPORTED_OTHER
}

data class StreamItem(
    val id: String,
    val providerName: String,
    val name: String,
    val title: String,
    val url: String? = null,
    val externalUrl: String? = null,
    val infoHash: String? = null,
    val ytId: String? = null,
    val qualityLabel: String? = null,
    val resolution: String? = null,
    val codec: String? = null,
    val audioInfo: String? = null,
    val language: String? = null,
    val fileSizeBytes: Long? = null,
    val fileName: String? = null,
    val headers: Map<String, String> = emptyMap(),
    val notWebReady: Boolean = false,
    val bingeGroup: String? = null,
    val subtitles: List<SubtitleItem> = emptyList(),
    val kind: StreamKind = StreamKind.UNSUPPORTED_OTHER,
    val unsupportedReason: String? = null
) {
    val isPlayableInMedia3: Boolean
        get() = (kind == StreamKind.DIRECT_HTTP || kind == StreamKind.HLS || kind == StreamKind.DASH) &&
            !url.isNullOrBlank()

    val formattedSize: String?
        get() {
            val bytes = fileSizeBytes ?: return null
            if (bytes <= 0) return null
            val gb = bytes / (1024.0 * 1024.0 * 1024.0)
            return if (gb >= 1.0) "%.2f GB".format(gb) else "%.0f MB".format(bytes / (1024.0 * 1024.0))
        }
}

data class SubtitleItem(
    val id: String,
    val url: String,
    val lang: String,
    val label: String? = null,
    val providerName: String? = null
) {
    val displayLabel: String
        get() = label?.takeIf { it.isNotBlank() } ?: lang.uppercase()
}

data class CatalogRow(
    val rowKey: String,
    val title: String,
    val addonName: String,
    val manifestUrl: String,
    val type: String,
    val catalogId: String,
    val items: List<MetaSummary>,
    val supportsSkip: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed interface ResourceResult<out T> {
    data class Success<T>(val data: T) : ResourceResult<T>
    data class Error(val message: String, val cause: Throwable? = null) : ResourceResult<Nothing>
}

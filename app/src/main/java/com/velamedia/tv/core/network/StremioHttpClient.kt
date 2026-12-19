package com.velamedia.tv.core.network

import com.velamedia.tv.core.models.AddonManifest
import com.velamedia.tv.core.models.InstalledAddon
import com.velamedia.tv.core.models.MetaDetail
import com.velamedia.tv.core.models.MetaSummary
import com.velamedia.tv.core.models.ResourceResult
import com.velamedia.tv.core.models.StreamItem
import com.velamedia.tv.core.models.SubtitleItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URI
import java.net.URLEncoder
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

class StremioHttpClient(
    private val baseClient: OkHttpClient
) {
    /**
     * Normalizes user-entered manifest URLs (including stremio:// scheme) and validates HTTPS rules.
     */
    fun normalizeAndValidateManifestUrl(
        rawInput: String,
        allowLocalHttp: Boolean
    ): Result<String> = runCatching {
        var trimmed = rawInput.trim()
        require(trimmed.isNotBlank()) { "Please enter a manifest URL." }

        if (trimmed.startsWith("stremio://", ignoreCase = true)) {
            trimmed = "https://" + trimmed.removePrefix("stremio://").removePrefix("STREMIO://")
        }

        val uri = URI(trimmed)
        val scheme = uri.scheme?.lowercase()
        require(scheme == "https" || scheme == "http") {
            "Manifest URL must start with https:// (or stremio://)."
        }

        val host = uri.host?.lowercase() ?: error("Manifest URL is missing a valid host.")
        val isLocalHost = host == "localhost" || host == "127.0.0.1" || host == "10.0.2.2" ||
            host.startsWith("192.168.") || host.startsWith("10.")

        if (scheme == "http" && !(allowLocalHttp || isLocalHost)) {
            error("HTTPS is required by default. Enable 'Allow Local HTTP' in Advanced Settings for local servers.")
        }

        val query = uri.rawQuery?.let { "?$it" } ?: ""
        val path = (uri.rawPath ?: "").trimEnd('/')
        val finalPath = when {
            path.endsWith("/manifest.json", ignoreCase = true) -> path
            path.isBlank() -> "/manifest.json"
            else -> "$path/manifest.json"
        }
        val port = if (uri.port != -1) ":${uri.port}" else ""
        "$scheme://$host$port$finalPath$query"
    }

    suspend fun fetchManifest(
        manifestUrl: String,
        timeoutSeconds: Int
    ): ResourceResult<Pair<AddonManifest, String>> = executeGet(manifestUrl, timeoutSeconds) { body ->
        StremioProtocolParser.parseManifest(body).map { it to body }
    }

    suspend fun fetchCatalog(
        addon: InstalledAddon,
        type: String,
        catalogId: String,
        extras: Map<String, String> = emptyMap(),
        timeoutSeconds: Int
    ): ResourceResult<List<MetaSummary>> {
        val url = buildCatalogUrl(addon, type, catalogId, extras)
        return executeGet(url, timeoutSeconds) { body ->
            StremioProtocolParser.parseCatalog(body, addon.manifest.name)
        }
    }

    suspend fun fetchMeta(
        addon: InstalledAddon,
        type: String,
        id: String,
        timeoutSeconds: Int
    ): ResourceResult<MetaDetail> {
        val url = "${addon.transportBaseUrl}/meta/${encodeSegment(type)}/${encodeSegment(id)}.json${addon.querySuffix}"
        return executeGet(url, timeoutSeconds) { body ->
            StremioProtocolParser.parseMetaDetail(body, addon.manifest.name)
        }
    }

    suspend fun fetchStreams(
        addon: InstalledAddon,
        type: String,
        videoId: String,
        timeoutSeconds: Int
    ): ResourceResult<List<StreamItem>> {
        val url = "${addon.transportBaseUrl}/stream/${encodeSegment(type)}/${encodeSegment(videoId)}.json${addon.querySuffix}"
        return executeGet(url, timeoutSeconds) { body ->
            StremioProtocolParser.parseStreams(body, addon.manifest.name)
        }
    }

    suspend fun fetchSubtitles(
        addon: InstalledAddon,
        type: String,
        videoId: String,
        timeoutSeconds: Int
    ): ResourceResult<List<SubtitleItem>> {
        val url = "${addon.transportBaseUrl}/subtitles/${encodeSegment(type)}/${encodeSegment(videoId)}.json${addon.querySuffix}"
        return executeGet(url, timeoutSeconds) { body ->
            StremioProtocolParser.parseSubtitles(body, addon.manifest.name)
        }
    }

    fun buildCatalogUrl(
        addon: InstalledAddon,
        type: String,
        catalogId: String,
        extras: Map<String, String>
    ): String {
        val encodedType = encodeSegment(type)
        val encodedCatalog = encodeSegment(catalogId)
        val cleanExtras = extras.filterValues { it.isNotBlank() }
        val extraPath = if (cleanExtras.isEmpty()) {
            ""
        } else {
            val joined = cleanExtras.entries.joinToString("&") { (k, v) ->
                "${encodeSegment(k)}=${encodeSegment(v)}"
            }
            "/$joined"
        }
        return "${addon.transportBaseUrl}/catalog/$encodedType/$encodedCatalog$extraPath.json${addon.querySuffix}"
    }

    private suspend fun <T> executeGet(
        url: String,
        timeoutSeconds: Int,
        parser: (String) -> Result<T>
    ): ResourceResult<T> = withContext(Dispatchers.IO) {
        val client = baseClient.newBuilder()
            .connectTimeout(timeoutSeconds.toLong(), TimeUnit.SECONDS)
            .readTimeout(timeoutSeconds.toLong(), TimeUnit.SECONDS)
            .callTimeout((timeoutSeconds + 5).toLong(), TimeUnit.SECONDS)
            .build()

        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("User-Agent", "VELA-TV/1.0 (AndroidTV; StremioProtocol)")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext ResourceResult.Error(
                        "HTTP ${response.code}: ${response.message.ifBlank { "Request failed" }}"
                    )
                }
                if (body.isBlank()) {
                    return@withContext ResourceResult.Error("Server returned an empty response.")
                }
                parser(body).fold(
                    onSuccess = { ResourceResult.Success(it) },
                    onFailure = { ResourceResult.Error(it.message ?: "Invalid JSON response.", it) }
                )
            }
        } catch (e: UnknownHostException) {
            ResourceResult.Error("Cannot reach server. Check your network connection or host name.", e)
        } catch (e: SocketTimeoutException) {
            ResourceResult.Error("Request timed out after ${timeoutSeconds}s.", e)
        } catch (e: IOException) {
            ResourceResult.Error("Network error: ${e.message ?: "connection failed"}", e)
        } catch (e: IllegalArgumentException) {
            ResourceResult.Error("Invalid URL or response: ${e.message}", e)
        }
    }

    private fun encodeSegment(value: String): String =
        URLEncoder.encode(value, "UTF-8")
            .replace("+", "%20")
            .replace("%3A", ":")
}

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
        val safeTimeout = timeoutSeconds.coerceIn(5, 120).toLong()
        val client = baseClient.newBuilder()
            .connectTimeout(safeTimeout.coerceAtMost(30L), TimeUnit.SECONDS)
            .readTimeout(safeTimeout, TimeUnit.SECONDS)
            .writeTimeout(safeTimeout.coerceAtMost(30L), TimeUnit.SECONDS)
            .callTimeout(safeTimeout + 15L, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()

        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json, text/plain;q=0.9, */*;q=0.8")
            .header("Accept-Language", "en-US,en;q=0.9")
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 13; Android TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36")
            .build()

        var lastError: ResourceResult.Error? = null
        for (attempt in 0..1) {
            try {
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val transient = response.code in listOf(502, 503, 504)
                        val err = ResourceResult.Error(
                            "HTTP ${response.code}: ${response.message.ifBlank { "Request failed" }}"
                        )
                        if (transient && attempt == 0) {
                            lastError = err
                        } else {
                            return@withContext err
                        }
                    } else if (body.isBlank()) {
                        return@withContext ResourceResult.Error("Server returned an empty response.")
                    } else {
                        return@withContext parser(body).fold(
                            onSuccess = { ResourceResult.Success(it) },
                            onFailure = { ResourceResult.Error(it.message ?: "Invalid JSON response.", it) }
                        )
                    }
                }
            } catch (e: UnknownHostException) {
                return@withContext ResourceResult.Error("Cannot reach server. Check your network connection or host name.", e)
            } catch (e: SocketTimeoutException) {
                return@withContext ResourceResult.Error("Request timed out after ${safeTimeout}s.", e)
            } catch (e: IOException) {
                if (attempt == 0) {
                    lastError = ResourceResult.Error("Network error: ${e.message ?: "connection failed"}", e)
                } else {
                    return@withContext ResourceResult.Error("Network error: ${e.message ?: "connection failed"}", e)
                }
            } catch (e: IllegalArgumentException) {
                return@withContext ResourceResult.Error("Invalid URL or response: ${e.message}", e)
            }
        }
        lastError ?: ResourceResult.Error("Request failed.")
    }

    private fun encodeSegment(value: String): String =
        URLEncoder.encode(value, "UTF-8")
            .replace("+", "%20")
            .replace("%3A", ":")
}

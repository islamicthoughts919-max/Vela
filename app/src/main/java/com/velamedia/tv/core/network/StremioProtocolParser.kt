package com.velamedia.tv.core.network

import com.velamedia.tv.core.models.AddonManifest
import com.velamedia.tv.core.models.BehaviorHints
import com.velamedia.tv.core.models.CatalogDefinition
import com.velamedia.tv.core.models.CatalogExtra
import com.velamedia.tv.core.models.ManifestResource
import com.velamedia.tv.core.models.MetaDetail
import com.velamedia.tv.core.models.MetaSummary
import com.velamedia.tv.core.models.StreamItem
import com.velamedia.tv.core.models.StreamKind
import com.velamedia.tv.core.models.SubtitleItem
import com.velamedia.tv.core.models.VideoEpisode
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Strict, crash-resilient parser for the Stremio-compatible Add-on Protocol.
 * Uses Android's built-in org.json to safely accept polymorphic resource definitions
 * (string or object), optional fields, and varying addon schemas without throwing.
 */
object StremioProtocolParser {

    fun parseManifest(jsonString: String): Result<AddonManifest> = runCatching {
        val obj = JSONObject(jsonString)
        val id = obj.optString("id").trim()
        val version = obj.optString("version").trim()
        val name = obj.optString("name").trim()

        require(id.isNotBlank()) { "Manifest is missing required 'id' field." }
        require(name.isNotBlank()) { "Manifest is missing required 'name' field." }
        require(version.isNotBlank()) { "Manifest is missing required 'version' field." }

        val description = obj.optString("description").trim()
        val logo = obj.optNullableString("logo")
        val background = obj.optNullableString("background")
        val types = obj.optJSONArray("types").toStringList()
        val idPrefixes = obj.optJSONArray("idPrefixes").toStringList()

        val resourcesArray = obj.optJSONArray("resources")
        val resources = mutableListOf<ManifestResource>()
        if (resourcesArray != null) {
            for (i in 0 until resourcesArray.length()) {
                when (val entry = resourcesArray.opt(i)) {
                    is String -> if (entry.isNotBlank()) {
                        resources.add(ManifestResource(name = entry.trim()))
                    }
                    is JSONObject -> {
                        val rName = entry.optString("name").trim()
                        if (rName.isNotBlank()) {
                            resources.add(
                                ManifestResource(
                                    name = rName,
                                    types = entry.optJSONArray("types").toStringList(),
                                    idPrefixes = entry.optJSONArray("idPrefixes").toStringList()
                                )
                            )
                        }
                    }
                }
            }
        }

        val catalogsArray = obj.optJSONArray("catalogs")
        val catalogs = mutableListOf<CatalogDefinition>()
        if (catalogsArray != null) {
            for (i in 0 until catalogsArray.length()) {
                val cObj = catalogsArray.optJSONObject(i) ?: continue
                val cType = cObj.optString("type").trim()
                val cId = cObj.optString("id").trim()
                if (cType.isBlank() || cId.isBlank()) continue
                val extrasArray = cObj.optJSONArray("extra")
                val extras = mutableListOf<CatalogExtra>()
                if (extrasArray != null) {
                    for (j in 0 until extrasArray.length()) {
                        val eObj = extrasArray.optJSONObject(j) ?: continue
                        val eName = eObj.optString("name").trim()
                        if (eName.isBlank()) continue
                        extras.add(
                            CatalogExtra(
                                name = eName,
                                isRequired = eObj.optBoolean("isRequired", false),
                                options = eObj.optJSONArray("options").toStringList(),
                                optionsLimit = if (eObj.has("optionsLimit") && !eObj.isNull("optionsLimit")) {
                                    eObj.optInt("optionsLimit")
                                } else null
                            )
                        )
                    }
                }
                catalogs.add(
                    CatalogDefinition(
                        type = cType,
                        id = cId,
                        name = cObj.optString("name").trim(),
                        extra = extras,
                        extraSupported = cObj.optJSONArray("extraSupported").toStringList(),
                        extraRequired = cObj.optJSONArray("extraRequired").toStringList()
                    )
                )
            }
        }

        val hintsObj = obj.optJSONObject("behaviorHints")
        val hints = BehaviorHints(
            configurable = hintsObj?.optBoolean("configurable", false) ?: false,
            configurationRequired = hintsObj?.optBoolean("configurationRequired", false) ?: false,
            adult = hintsObj?.optBoolean("adult", false) ?: false,
            p2p = hintsObj?.optBoolean("p2p", false) ?: false
        )

        AddonManifest(
            id = id,
            version = version,
            name = name,
            description = description,
            logo = logo,
            background = background,
            types = types,
            idPrefixes = idPrefixes,
            resources = resources,
            catalogs = catalogs,
            behaviorHints = hints
        )
    }

    fun parseCatalog(jsonString: String, addonName: String? = null): Result<List<MetaSummary>> = runCatching {
        val obj = JSONObject(jsonString)
        val metas = obj.optJSONArray("metas") ?: return@runCatching emptyList()
        val results = mutableListOf<MetaSummary>()
        for (i in 0 until metas.length()) {
            val m = metas.optJSONObject(i) ?: continue
            val id = m.optString("id").trim()
            val name = m.optString("name").trim()
            val type = m.optString("type").trim()
            if (id.isBlank() || name.isBlank() || type.isBlank()) continue
            val genres = m.optJSONArray("genres").toStringList()
                .ifEmpty { m.optJSONArray("genre").toStringList() }
            results.add(
                MetaSummary(
                    id = id,
                    type = type,
                    name = name,
                    poster = m.optNullableString("poster"),
                    posterShape = m.optString("posterShape", "poster").ifBlank { "poster" },
                    background = m.optNullableString("background"),
                    logo = m.optNullableString("logo"),
                    description = m.optNullableString("description"),
                    releaseInfo = m.optNullableString("releaseInfo") ?: m.optNullableString("year"),
                    imdbRating = m.optRatingString(),
                    genres = genres,
                    addonName = addonName
                )
            )
        }
        results
    }

    fun parseMetaDetail(jsonString: String, addonName: String? = null): Result<MetaDetail> = runCatching {
        val root = JSONObject(jsonString)
        val m = root.optJSONObject("meta") ?: error("Meta response is missing 'meta' object.")
        val id = m.optString("id").trim()
        val name = m.optString("name").trim()
        val type = m.optString("type").trim()
        require(id.isNotBlank() && name.isNotBlank()) { "Meta response missing id or name." }

        val genres = m.optJSONArray("genres").toStringList()
            .ifEmpty { m.optJSONArray("genre").toStringList() }
        val cast = m.optJSONArray("cast").toStringList()
        val director = m.optJSONArray("director").toStringList()
            .ifEmpty { m.optNullableString("director")?.let { listOf(it) } ?: emptyList() }

        val videos = mutableListOf<VideoEpisode>()
        val vArr = m.optJSONArray("videos")
        if (vArr != null) {
            for (i in 0 until vArr.length()) {
                val v = vArr.optJSONObject(i) ?: continue
                val vid = v.optString("id").trim()
                if (vid.isBlank()) continue
                val season = if (v.has("season") && !v.isNull("season")) v.optInt("season", 1) else 1
                val episode = when {
                    v.has("episode") && !v.isNull("episode") -> v.optInt("episode", i + 1)
                    v.has("number") && !v.isNull("number") -> v.optInt("number", i + 1)
                    else -> i + 1
                }
                videos.add(
                    VideoEpisode(
                        id = vid,
                        title = v.optString("title").ifBlank { v.optString("name") }
                            .ifBlank { "Episode $episode" },
                        season = season,
                        episode = episode,
                        overview = v.optNullableString("overview") ?: v.optNullableString("description"),
                        thumbnail = v.optNullableString("thumbnail"),
                        released = v.optNullableString("released")?.take(10)
                    )
                )
            }
        }

        val rating = m.optRatingString()
        val trailerUrl = m.optJSONArray("trailerStreams")?.optJSONObject(0)?.optNullableString("url")

        MetaDetail(
            id = id,
            type = type.ifBlank { "movie" },
            name = name,
            originalTitle = m.optNullableString("originalTitle"),
            poster = m.optNullableString("poster"),
            background = m.optNullableString("background"),
            logo = m.optNullableString("logo"),
            description = m.optNullableString("description"),
            releaseInfo = m.optNullableString("releaseInfo") ?: m.optNullableString("year"),
            runtime = m.optNullableString("runtime"),
            genres = genres,
            rating = rating,
            ratingSource = if (!rating.isNullOrBlank()) "IMDb" else null,
            certification = m.optNullableString("certification") ?: m.optNullableString("rated"),
            cast = cast,
            director = director,
            country = m.optNullableString("country"),
            language = m.optNullableString("language"),
            videos = videos.sortedWith(compareBy({ it.season }, { it.episode })),
            sourceAddonName = addonName,
            trailerStreamUrl = trailerUrl
        )
    }

    fun parseStreams(jsonString: String, providerName: String): Result<List<StreamItem>> = runCatching {
        val root = JSONObject(jsonString)
        val arr = root.optJSONArray("streams") ?: return@runCatching emptyList()
        val list = mutableListOf<StreamItem>()
        for (i in 0 until arr.length()) {
            val s = arr.optJSONObject(i) ?: continue
            val rawName = s.optString("name").trim()
            val rawTitle = s.optString("description").trim().ifBlank { s.optString("title").trim() }
            val url = s.optNullableString("url")
            val externalUrl = s.optNullableString("externalUrl")
            val infoHash = s.optNullableString("infoHash")
            val ytId = s.optNullableString("ytId")

            val hints = s.optJSONObject("behaviorHints")
            val notWebReady = hints?.optBoolean("notWebReady", false) ?: false
            val bingeGroup = hints?.optNullableString("bingeGroup")
            val fileName = hints?.optNullableString("filename")
            val videoSize = hints?.optLong("videoSize", -1L)?.takeIf { it > 0L }

            val headers = mutableMapOf<String, String>()
            val reqHeaders = hints?.optJSONObject("proxyHeaders")?.optJSONObject("request")
            if (reqHeaders != null) {
                val keys = reqHeaders.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = reqHeaders.optString(k)
                    if (k.isNotBlank() && v.isNotBlank()) {
                        headers[k] = v
                    }
                }
            }

            val embeddedSubs = mutableListOf<SubtitleItem>()
            val subArr = s.optJSONArray("subtitles")
            if (subArr != null) {
                for (j in 0 until subArr.length()) {
                    val sub = subArr.optJSONObject(j) ?: continue
                    val subUrl = sub.optNullableString("url") ?: continue
                    val subLang = sub.optString("lang").ifBlank { "und" }
                    embeddedSubs.add(
                        SubtitleItem(
                            id = sub.optString("id").ifBlank { "${subLang}_$j" },
                            url = subUrl,
                            lang = subLang,
                            label = sub.optNullableString("label"),
                            providerName = providerName
                        )
                    )
                }
            }

            val (kind, unsupportedReason) = classifyStream(url, externalUrl, infoHash, ytId)
            val combinedText = listOfNotNull(rawName, rawTitle, fileName).joinToString(" ")
            val resolution = extractToken(combinedText, RESOLUTION_REGEX)
            val codec = extractToken(combinedText, CODEC_REGEX)
            val audio = extractToken(combinedText, AUDIO_REGEX)
            val language = extractLanguage(combinedText)

            list.add(
                StreamItem(
                    id = "${providerName}_${i}_${UUID.randomUUID().toString().take(8)}",
                    providerName = providerName,
                    name = rawName.ifBlank { providerName },
                    title = rawTitle.ifBlank { fileName ?: "" },
                    url = url,
                    externalUrl = externalUrl,
                    infoHash = infoHash,
                    ytId = ytId,
                    qualityLabel = resolution ?: if (rawName.isNotBlank()) rawName.lineSequence().firstOrNull() else null,
                    resolution = resolution,
                    codec = codec,
                    audioInfo = audio,
                    language = language,
                    fileSizeBytes = videoSize,
                    fileName = fileName,
                    headers = headers,
                    notWebReady = notWebReady,
                    bingeGroup = bingeGroup,
                    subtitles = embeddedSubs,
                    kind = kind,
                    unsupportedReason = unsupportedReason
                )
            )
        }
        list
    }

    fun parseSubtitles(jsonString: String, providerName: String): Result<List<SubtitleItem>> = runCatching {
        val root = JSONObject(jsonString)
        val arr = root.optJSONArray("subtitles") ?: return@runCatching emptyList()
        val list = mutableListOf<SubtitleItem>()
        for (i in 0 until arr.length()) {
            val s = arr.optJSONObject(i) ?: continue
            val url = s.optNullableString("url") ?: continue
            val lang = s.optString("lang").ifBlank { "und" }
            list.add(
                SubtitleItem(
                    id = s.optString("id").ifBlank { "${providerName}_${lang}_$i" },
                    url = url,
                    lang = lang,
                    label = s.optNullableString("label") ?: s.optNullableString("name"),
                    providerName = providerName
                )
            )
        }
        list
    }

    private fun classifyStream(
        url: String?,
        externalUrl: String?,
        infoHash: String?,
        ytId: String?
    ): Pair<StreamKind, String?> {
        if (!url.isNullOrBlank()) {
            val lower = url.lowercase()
            return when {
                lower.startsWith("magnet:") -> StreamKind.UNSUPPORTED_TORRENT to
                    "Magnet/BitTorrent links require a P2P torrent engine, which is not included in VELA TV."
                lower.contains(".m3u8") -> StreamKind.HLS to null
                lower.contains(".mpd") -> StreamKind.DASH to null
                lower.startsWith("https://") || lower.startsWith("http://") -> StreamKind.DIRECT_HTTP to null
                else -> StreamKind.UNSUPPORTED_OTHER to
                    "Unsupported stream protocol. Only HTTP(S), HLS, and DASH streams play in Media3."
            }
        }
        if (!infoHash.isNullOrBlank()) {
            return StreamKind.UNSUPPORTED_TORRENT to
                "This stream provides a torrent infoHash. Direct P2P torrent streaming is not supported."
        }
        if (!ytId.isNullOrBlank()) {
            return StreamKind.UNSUPPORTED_YOUTUBE to
                "This stream references a YouTube video ID rather than a direct Media3 stream."
        }
        if (!externalUrl.isNullOrBlank()) {
            return StreamKind.EXTERNAL_URL to null
        }
        return StreamKind.UNSUPPORTED_OTHER to "This source did not supply a playable stream URL."
    }

    private fun extractToken(text: String, regex: Regex): String? =
        regex.find(text)?.value?.uppercase()?.replace("HEVC", "H.265")?.replace("AVC", "H.264")

    private fun extractLanguage(text: String): String? =
        LANG_REGEX.find(text)?.value?.replaceFirstChar { it.uppercase() }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        val result = mutableListOf<String>()
        for (i in 0 until length()) {
            val v = optString(i).trim()
            if (v.isNotBlank() && v != "null") result.add(v)
        }
        return result
    }

    private fun JSONObject.optNullableString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        val v = optString(key).trim()
        return v.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
    }

    private fun JSONObject.optRatingString(): String? {
        val raw = opt("imdbRating") ?: return null
        return when (raw) {
            is Number -> "%.1f".format(raw.toDouble())
            is String -> raw.trim().takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) && it != "0" }
            else -> null
        }
    }

    private val RESOLUTION_REGEX = Regex("\\b(4K|2160p|1440p|1080p|720p|480p|SD)\\b", RegexOption.IGNORE_CASE)
    private val CODEC_REGEX = Regex("\\b(H\\.?265|HEVC|H\\.?264|AVC|AV1|VP9|HDR10\\+?|HDR|Dolby\\s?Vision|DV)\\b", RegexOption.IGNORE_CASE)
    private val AUDIO_REGEX = Regex("\\b(Atmos|TrueHD|DTS-HD|DTS|EAC3|DD\\+|DDP5\\.1|AC3|AAC|5\\.1|7\\.1|Stereo)\\b", RegexOption.IGNORE_CASE)
    private val LANG_REGEX = Regex("\\b(English|Spanish|French|German|Italian|Portuguese|Japanese|Korean|Hindi|Arabic|Multi)\\b", RegexOption.IGNORE_CASE)
}

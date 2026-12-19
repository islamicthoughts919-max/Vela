package com.velamedia.tv

import com.velamedia.tv.core.models.StreamKind
import com.velamedia.tv.core.network.StremioHttpClient
import com.velamedia.tv.core.network.StremioProtocolParser
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StremioProtocolTest {

    @Test
    fun parsesManifestWithStringAndObjectResources() {
        val json = """
            {
              "id": "org.example.demo",
              "version": "1.2.3",
              "name": "Example Catalog",
              "description": "Test add-on",
              "types": ["movie", "series"],
              "idPrefixes": ["tt"],
              "resources": [
                "catalog",
                { "name": "meta", "types": ["movie"], "idPrefixes": ["tt"] },
                { "name": "stream", "types": ["movie", "series"] }
              ],
              "catalogs": [
                {
                  "type": "movie",
                  "id": "top",
                  "name": "Top Movies",
                  "extra": [
                    { "name": "genre", "options": ["Action", "Sci-Fi"] },
                    { "name": "skip" },
                    { "name": "search" }
                  ]
                }
              ],
              "behaviorHints": { "configurable": true }
            }
        """.trimIndent()

        val manifest = StremioProtocolParser.parseManifest(json).getOrThrow()
        assertEquals("org.example.demo", manifest.id)
        assertEquals("1.2.3", manifest.version)
        assertTrue(manifest.supportsResource("catalog"))
        assertTrue(manifest.supportsResource("meta", "movie", "tt12345"))
        assertFalse(manifest.supportsResource("meta", "series", "tt12345"))
        assertTrue(manifest.behaviorHints.configurable)
        assertEquals(listOf("Action", "Sci-Fi"), manifest.catalogs.first().genreOptions())
        assertTrue(manifest.catalogs.first().supportsSearch())
        assertTrue(manifest.catalogs.first().supportsSkip())
    }

    @Test
    fun classifiesDirectHlsAndTorrentStreamsAccurately() {
        val json = """
            {
              "streams": [
                { "name": "StreamA\n1080p", "url": "https://cdn.example.com/video.m3u8", "description": "HEVC 5.1 English" },
                { "name": "TorrentSource", "infoHash": "abcdef1234567890" },
                { "name": "External", "externalUrl": "https://example.com/watch" }
              ]
            }
        """.trimIndent()

        val streams = StremioProtocolParser.parseStreams(json, "TestProvider").getOrThrow()
        assertEquals(3, streams.size)

        assertEquals(StreamKind.HLS, streams[0].kind)
        assertTrue(streams[0].isPlayableInMedia3)
        assertEquals("1080P", streams[0].resolution)
        assertEquals("H.265", streams[0].codec)
        assertEquals("5.1", streams[0].audioInfo)

        assertEquals(StreamKind.UNSUPPORTED_TORRENT, streams[1].kind)
        assertFalse(streams[1].isPlayableInMedia3)
        assertNotNull(streams[1].unsupportedReason)

        assertEquals(StreamKind.EXTERNAL_URL, streams[2].kind)
        assertFalse(streams[2].isPlayableInMedia3)
    }

    @Test
    fun normalizesStremioSchemeAndValidatesHttps() {
        val client = StremioHttpClient(OkHttpClient())
        val normalized = client.normalizeAndValidateManifestUrl(
            "stremio://addon.example.com/cfg123/manifest.json?token=abc",
            allowLocalHttp = false
        ).getOrThrow()
        assertEquals("https://addon.example.com/cfg123/manifest.json?token=abc", normalized)

        val httpBlocked = client.normalizeAndValidateManifestUrl(
            "http://public.example.com/manifest.json",
            allowLocalHttp = false
        )
        assertTrue(httpBlocked.isFailure)

        val localAllowed = client.normalizeAndValidateManifestUrl(
            "http://localhost:7000/manifest.json",
            allowLocalHttp = false
        )
        assertTrue(localAllowed.isSuccess)
    }
}

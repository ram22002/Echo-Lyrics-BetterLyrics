package dev.brahmkshatriya.echo.extension

import dev.brahmkshatriya.echo.models.Lyrics
import io.ktor.client.HttpClient
import dev.brahmkshatriya.echo.models.Track

/**
 * bLyrics (BetterLyrics) API: a title/artist query returns Apple-style TTML.
 * https://lyrics-api.boidu.dev
 */
internal class BlyricsSource : LyricsSource {

    private val throttle = Throttle(300)

    override suspend fun search(http: HttpClient, track: Track, settings: LyricsSettings?): List<Lyrics> {
        val query = track.query()
        if (query.title.isBlank() || query.artist.isBlank()) return emptyList()
        if (query.durationSec <= 0) return emptyList()
        val url = requestUrl(track, settings)
        throttle.await()
        val ttml = runCatching { fetchTtml(http, url) }.getOrNull() ?: return emptyList()
        if (ttml.isBlank()) return emptyList()
        return listOf(
            Lyrics(
                id = "blyrics:" + candidateId(query.title, query.artist, query.durationSec),
                title = track.title,
                subtitle = "${query.artist} • word synced",
                content = null,
                extras = mapOf("url" to url),
            ),
        )
    }

    override suspend fun load(http: HttpClient, lyrics: Lyrics, settings: LyricsSettings?): Lyrics {
        val url = lyrics.extras["url"] ?: throw LyricsException("bLyrics candidate is missing its query")
        throttle.await()
        val ttml = fetchTtml(http, url)
        val lines = Ttml.parse(ttml)
        if (lines.isEmpty()) throw LyricsException("bLyrics returned no usable lyrics")
        return lyrics.copy(content = timed(lines, wordLevel = lines.any { it.words.size > 1 }))
    }

    private suspend fun fetchTtml(http: HttpClient, url: String): String {
        val body = Http.get(http, url)
        val root = Http.json(body).obj() ?: return ""
        return root.str("ttml").orEmpty()
    }

    private fun requestUrl(track: Track, settings: LyricsSettings?): String {
        val base = settings?.getString(KEY_ENDPOINT)?.trim().orEmpty().ifEmpty { BASE_URL }
        val query = track.query()
        return buildString {
            append(base)
            append("?s=").append(Http.encode(track.title))
            append("&a=").append(Http.encode(query.artist))
            if (query.durationSec > 0) append("&d=").append(query.durationSec)
            if (query.album.isNotBlank()) append("&al=").append(Http.encode(query.album))
        }
    }

    companion object {
        const val KEY_ENDPOINT = "endpoint"
        private const val BASE_URL = "https://lyrics-api.boidu.dev/getLyrics"
    }
}

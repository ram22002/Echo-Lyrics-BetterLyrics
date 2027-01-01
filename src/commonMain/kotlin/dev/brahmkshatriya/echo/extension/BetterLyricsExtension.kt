package dev.brahmkshatriya.echo.extension

import dev.brahmkshatriya.echo.Extension
import dev.brahmkshatriya.echo.dsl.extension
import dev.brahmkshatriya.echo.models.toFeedPage

/**
 * Echo Wasm entry point for BetterLyrics (bLyrics).
 */
@Extension("echo_lyrics_betterlyrics")
val echo_lyrics_betterlyrics = extension {
    val endpoint by settings.text(
        key = BlyricsSource.KEY_ENDPOINT,
        title = "API endpoint",
        default = "",
        summary = "Leave blank for https://lyrics-api.boidu.dev/getLyrics",
    )
    val lyricsSettings = LyricsSettings(
        strings = mapOf(BlyricsSource.KEY_ENDPOINT to { endpoint.value }),
        booleans = emptyMap(),
        ints = emptyMap(),
    )
    val source: LyricsSource = BlyricsSource()

    lyrics {
        forTrack { track, _ ->
            source.search(http, track, lyricsSettings).toFeedPage()
        }
        load { lyrics ->
            val loaded = source.load(http, lyrics, lyricsSettings)
            if (loaded.content == null) throw LyricsException("No lyrics available for this candidate")
            loaded
        }
    }
}

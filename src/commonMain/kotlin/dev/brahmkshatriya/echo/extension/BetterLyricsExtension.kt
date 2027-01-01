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
        key = BetterLyricsSource.KEY_ENDPOINT,
        title = "API endpoint",
        default = "",
        summary = "Leave blank for https://lyrics-api.boidu.dev/getLyrics",
    )
    val lyricsSettings = LyricsSettings(
        strings = mapOf(BetterLyricsSource.KEY_ENDPOINT to { endpoint.value }),
        booleans = mapOf(),
        ints = mapOf(),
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

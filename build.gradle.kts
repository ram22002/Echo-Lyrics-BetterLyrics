plugins {
    id("dev.brahmkshatriya.echo.wasm") version "1.1.1"
}

echoExtensionRepo {
    packageId = "dev.brahmkshatriya.echo.extension.echo_lyrics_betterlyrics"
    version = "1.1.1"
    versionCode = 2
    minEchoVersion = "0.1.0"
    author("ram22002", "https://github.com/ram22002")
    repoUrl = "https://github.com/ram22002/Echo-Lyrics-BetterLyrics"
    license = "GPL-3.0"

    extension("echo_lyrics_betterlyrics") {
        name = "BetterLyrics (bLyrics)"
        description = "BetterLyrics TTML with word level timing."
        icon = "icon.png"
        tags("lyrics")

        permissions {
            http("lyrics-api.boidu.dev")
        }
    }
}

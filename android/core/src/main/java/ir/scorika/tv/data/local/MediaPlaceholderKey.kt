package ir.scorika.tv.data.local

/** Stable semantic key shared by Mobile and TV renderers. */
enum class MediaPlaceholderKey { SONG, VIDEO, ALBUM, ARTIST, PLAYLIST }

/** Central content-to-placeholder contract; Android resources stay in each app's renderer. */
fun ContentType.toMediaPlaceholderKey(): MediaPlaceholderKey = when (this) {
    ContentType.SONG -> MediaPlaceholderKey.SONG
    ContentType.VIDEO -> MediaPlaceholderKey.VIDEO
    ContentType.ALBUM -> MediaPlaceholderKey.ALBUM
    ContentType.ARTIST -> MediaPlaceholderKey.ARTIST
    ContentType.PLAYLIST -> MediaPlaceholderKey.PLAYLIST
}

package ir.scorika.core.data.local

/** Stable semantic key shared by Mobile and TV renderers. */
enum class MediaPlaceholderKey { SONG, BOOK, AUTHOR }
/** Central content-to-placeholder contract; Android resources stay in each app's renderer. */
fun ContentType.toMediaPlaceholderKey(): MediaPlaceholderKey = when (this) {
    ContentType.SONG -> MediaPlaceholderKey.SONG
    ContentType.BOOK -> MediaPlaceholderKey.BOOK
    ContentType.AUTHOR -> MediaPlaceholderKey.AUTHOR
}

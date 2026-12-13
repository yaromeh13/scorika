package ir.scorika.tv.data.local

/**
 * Numeric values remain aligned with the legacy s_api.php item_type contract.
 * Removed media IDs stay reserved so existing Video and Playlist IDs never shift.
 */
enum class ContentType(val value: Int) {
    SONG(0),
    BOOK(1),
    AUTHOR(2);
    val apiKey: String
        get() = when (this) {
            SONG -> "song"
            BOOK -> "book"
            AUTHOR -> "author"
        }
}

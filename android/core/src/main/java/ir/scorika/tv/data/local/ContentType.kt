package ir.scorika.tv.data.local

/**
 * Numeric values remain aligned with the legacy h_api.php item_type contract.
 * Removed media IDs stay reserved so existing Video and Album IDs never shift.
 */
enum class ContentType(val value: Int) {
    SONG(0),
    VIDEO(3),
    ALBUM(4),
    PLAYLIST(6);

    val apiKey: String
        get() = when (this) {
            SONG -> "song"
            VIDEO -> "video"
            ALBUM -> "album"
            PLAYLIST -> "playlist"
        }
}

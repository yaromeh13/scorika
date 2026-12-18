package ir.scorika.core.data.local

/**
 * Numeric values remain aligned with the canonical s_api.php item_type contract.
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

package ir.scorika.core.data.local

/**
 * Canonical Scorika account-content IDs shared with webapp/s_api.php.
 * Do not add playback-only media types here.
 */
enum class AccountContentType(val value: Int, val apiKey: String) {
    SONG(0, "song"),
    BOOK(1, "book"),
    AUTHOR(2, "author");

    companion object {
        fun fromValue(value: Int): AccountContentType? =
            entries.firstOrNull { it.value == value }

        fun fromApiKey(apiKey: String): AccountContentType? =
            entries.firstOrNull { it.apiKey == apiKey }
    }
}

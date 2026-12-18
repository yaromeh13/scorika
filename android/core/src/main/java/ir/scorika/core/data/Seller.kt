package ir.scorika.core.data

/**
 * A purchase destination exposed by the Scorika API.
 * Seller names are keyed by locale language code (for example, "fa" or "en").
 */
data class Seller(
    val name: Map<String, String> = emptyMap(),
    val url: String? = null
)

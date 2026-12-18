package ir.scorika.core.util

import ir.scorika.core.data.MediaMeta

/**
 * Single source of truth for artwork-key priority and Scorika image URLs.
 * This class is UI-independent: consuming app modules perform the actual image loading.
 */
object ImageResolver {

    // Match index.html: media artwork is served from the CDN, not the API host.
    private const val THUMB_BASE = "https://scorika.ir/image/"

    private fun clean(value: String?): String? =
        value?.trim()?.takeIf { it.isNotEmpty() }

    fun thumb(value: String?): String =
        clean(value)?.let {
            if (it.startsWith("https://", ignoreCase = true) ||
                it.startsWith("http://", ignoreCase = true)
            ) it else THUMB_BASE + it
        }.orEmpty()

    fun song(meta: MediaMeta?): String = thumb(meta?.tmb)

    /** Book artwork uses the first item of the legacy tmb array (now meta.tmb). */
    fun book(meta: Map<String, Any?>): String =
        thumb(firstThumbnail(meta["tmb"]))

    private fun firstThumbnail(value: Any?): String? =
        when (value) {
            is String -> value
            is List<*> -> value.firstOrNull() as? String
            else -> null
        }

    /**
     * Author card thumbnail follows Hamrahang's artist thumbnail rule:
     * use tmb (the first legacy tmb[] item), not the wide art image.
     */
    fun authorThumb(meta: Map<String, Any?>): String? {
        return clean(firstThumbnail(meta["tmb"]))?.let(::thumb)
    }

    /** Author detail artwork keeps the wide art first, with tmb as fallback. */
    fun author(meta: Map<String, Any?>): String? =
        clean(meta["art"] as? String)?.let(::thumb) ?: authorThumb(meta)

    fun playlist(meta: MediaMeta?): String = thumb(meta?.tmb)

    /**
     * Hero wide background is intentionally independent from card thumbnails:
     * meta.art first, then meta.tmv, and no other fallback.
     */
    fun hero(meta: MediaMeta?): String? =
        clean(meta?.art)?.let(::thumb)
            ?: clean(meta?.tmv)?.let(::thumb)

    /**
     * Owner artwork priority: owner.meta.ico -> owner.meta.tmb -> source icon.
     * The source icon is optional because current MediaSource payloads do not
     * declare a source-specific icon field.
     */
    private fun ownerIconUrl(key: String): String {
        if (key.startsWith("https://") || key.startsWith("http://")) return key
        if (key.contains(".")) return thumb(key)

        // Web convention: the last three characters encode the extension.
        if (key.length > 3) {
            val extension = key.takeLast(3).lowercase()
            val base = key.dropLast(3)
            if (base.isNotEmpty() && extension.all { it.isLetterOrDigit() }) {
                return thumb("$base.$extension")
            }
        }
        return thumb("$key.jpg")
    }
}

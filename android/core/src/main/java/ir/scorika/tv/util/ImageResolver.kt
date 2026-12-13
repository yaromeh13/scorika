package ir.scorika.tv.util

import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.data.SourceOwner
import ir.scorika.tv.data.artist.ArtistMeta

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
        clean(value)?.let { THUMB_BASE + it  }.orEmpty()

    fun song(meta: MediaMeta?): String = thumb(meta?.tmb)

    /** Book detail artwork uses the same tmb key as Book cards. */
    fun book(meta: Map<String, Any?>): String =
        thumb(meta["tmb"] as? String)

    /**
     * Author detail artwork follows the existing Artist detail priority:
     * wide art first, then the portrait thumbnail. Author tmb may be a string
     * or the array form used by the API.
     */
    fun author(meta: Map<String, Any?>): String? {
        val art = clean(meta["art"] as? String)
        if (art != null) return thumb(art)

        val thumbnail = when (val value = meta["tmb"]) {
            is String -> value
            is List<*> -> value.firstOrNull() as? String
            else -> null
        }
        return clean(thumbnail)?.let(::thumb)
    }

    fun artist(meta: ArtistMeta?): String = thumb(meta?.tmb)

    /** Artist Hero foreground artwork: meta.art only; the portrait thumbnail remains separate. */
    fun artistArt(meta: ArtistMeta?): String? =
        clean(meta?.art)?.let(::thumb)

    /** Artist detail background: wide art first, portrait thumbnail as fallback. */
    fun artistBackground(meta: ArtistMeta?): String? =
        artistArt(meta) ?: clean(meta?.tmb)?.let(::thumb)

    fun album(meta: MediaMeta?): String = thumb(meta?.tmb)

    fun playlist(meta: MediaMeta?): String = thumb(meta?.tmb)

    fun video(meta: MediaMeta?): String =
        thumb(clean(meta?.cvr) ?: meta?.tmb)

    /**
     * Hero wide background is intentionally independent from card thumbnails:
     * meta.art first, then meta.tmv, and no other fallback.
     */
    fun hero(meta: MediaMeta?): String? =
        clean(meta?.art)?.let(::thumb)
            ?: clean(meta?.tmv)?.let(::thumb)

    fun hero(meta: ArtistMeta?): String? =
        clean(meta?.art)?.let(::thumb)
            ?: clean(meta?.tmv)?.let(::thumb)

    /**
     * Owner artwork priority: owner.meta.ico -> owner.meta.tmb -> source icon.
     * The source icon is optional because current MediaSource payloads do not
     * declare a source-specific icon field.
     */
    fun owner(owner: SourceOwner?, sourceIcon: String? = null): String? {
        val ico = clean(owner?.meta?.ico)
        if (ico != null) return ownerIconUrl(ico)

        val tmb = clean(owner?.meta?.tmb)
        if (tmb != null) return thumb(tmb)

        val photo = clean(owner?.meta?.photo)
        if (photo != null) {
            return if (photo.startsWith("https://") || photo.startsWith("http://")) photo else thumb(photo)
        }

        val source = clean(sourceIcon) ?: return null
        return if (source.startsWith("https://") || source.startsWith("http://")) {
            source
        } else {
            thumb(source)
        }
    }

    private fun ownerIconUrl(key: String): String {
        if (key.startsWith("https://") || key.startsWith("http://")) return key
        if (key.contains(".")) return THUMB_BASE + key

        // Web convention: the last three characters encode the extension.
        if (key.length > 3) {
            val extension = key.takeLast(3).lowercase()
            val base = key.dropLast(3)
            if (base.isNotEmpty() && extension.all { it.isLetterOrDigit() }) {
                return THUMB_BASE + base + "." + extension
            }
        }
        return THUMB_BASE + key + ".jpg"
    }

}

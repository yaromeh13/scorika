package ir.scorika.tv.domain.podcast

import ir.scorika.tv.data.LyricsEntry
import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.data.MediaSource
import ir.scorika.tv.data.ParentMini
import ir.scorika.tv.domain.LocalizedTitle
import ir.scorika.tv.domain.artist.Artist
import ir.scorika.tv.util.ImageResolver

data class Podcast(
    val id: String,
    override val name: String?,
    override val names: Map<String, String> = emptyMap(),
    val url: String? = null,
    val artists: List<Artist> = emptyList(),
    val parents: List<ParentMini> = emptyList(),
    val meta: MediaMeta? = null,
    val sources: List<MediaSource> = emptyList(),
    val lyrics: List<LyricsEntry> = emptyList()
) : LocalizedTitle {
    val thumb: String get() = ImageResolver.podcast(meta)
    val heroBackground: String? get() = ImageResolver.hero(meta)
}

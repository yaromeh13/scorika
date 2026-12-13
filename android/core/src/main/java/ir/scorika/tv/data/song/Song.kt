package ir.scorika.tv.domain.song

import ir.scorika.tv.data.LyricsEntry
import ir.scorika.tv.data.MediaSource
import ir.scorika.tv.data.ParentMini
import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.domain.LocalizedTitle
import ir.scorika.tv.domain.artist.Artist
import ir.scorika.tv.util.ImageResolver

data class Song(
    val id: String,
    override val name: String? = null,
    override val names: Map<String, String> = emptyMap(),
    val artists: List<Artist> = emptyList(),
    val bookIds: List<String> = emptyList(),
    val authorIds: List<String> = emptyList(),
    val parents: List<ParentMini> = emptyList(),
    val meta: MediaMeta? = null,
    val sources: List<MediaSource> = emptyList(),
    val lyrics: List<LyricsEntry> = emptyList()
) : LocalizedTitle {
    val thumb: String get() = ImageResolver.song(meta)
    val heroBackground: String? get() = thumb
}

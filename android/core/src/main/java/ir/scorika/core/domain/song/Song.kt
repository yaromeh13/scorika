package ir.scorika.core.domain.song

import ir.scorika.core.data.LyricsEntry
import ir.scorika.core.data.MediaSource
import ir.scorika.core.data.MediaMeta
import ir.scorika.core.data.Seller
import ir.scorika.core.domain.LocalizedTitle
import ir.scorika.core.util.ImageResolver

data class Song(
    val id: String,
    val name: String? = null,
    override val names: Map<String, String> = emptyMap(),
    val bookIds: List<String> = emptyList(),
    val authorIds: List<String> = emptyList(),
    val meta: MediaMeta? = null,
    val sources: List<MediaSource> = emptyList(),
    val xmlSources: List<String> = emptyList(),
    val lyrics: List<LyricsEntry> = emptyList(),
    val seller: List<Seller> = emptyList()
) : LocalizedTitle {
    val thumb: String get() = ImageResolver.song(meta)
    val heroBackground: String? get() = thumb
}

package ir.scorika.tv.domain.video

import ir.scorika.tv.data.LyricsEntry
import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.data.MediaSource
import ir.scorika.tv.data.local.ContentType
import ir.scorika.tv.domain.LocalizedTitle
import ir.scorika.tv.domain.artist.Artist
import ir.scorika.tv.util.ImageResolver

data class Video(
    val id: String,
    override val name: String?,
    override val names: Map<String, String> = emptyMap(),
    val url: String? = null,
    val artists: List<Artist> = emptyList(),
    val songs: List<String> = emptyList(),
    val meta: MediaMeta? = null,
    val sources: List<MediaSource> = emptyList(),
    val lyrics: List<LyricsEntry> = emptyList()
) : LocalizedTitle {
    val contentType: ContentType get() = ContentType.VIDEO
    val thumb: String get() = ImageResolver.video(meta)
    val heroBackground: String? get() = thumb
}

package ir.scorika.tv.data.song

import ir.scorika.tv.data.LyricsEntry
import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.data.MediaSource
import ir.scorika.tv.data.ParentMini
import ir.scorika.tv.data.video.VideoArtistDto

data class SongDto(
    val id: String?,
    val name: String?,
    val names: Map<String, String>? = null,
    val artists: List<VideoArtistDto>? = null,
    val parents: List<ParentMini>? = null,
    val meta: MediaMeta? = null,
    val sources: List<MediaSource>? = null,
    val lyrics: List<LyricsEntry>? = null,
    val trk: Int? = null
)

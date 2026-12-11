package ir.scorika.tv.data.video

import ir.scorika.tv.data.LyricsEntry
import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.data.MediaSource
import ir.scorika.tv.data.song.SongDto

data class VideoDto(
    val id: String?,
    val name: String?,
    val names: Map<String, String>? = null,
    val url: String? = null,
    val artists: List<VideoArtistDto>? = null,
    val songs: List<SongDto>? = null,
    val meta: MediaMeta? = null,
    val sources: List<MediaSource>? = null,
    val lyrics: List<LyricsEntry>? = null
)

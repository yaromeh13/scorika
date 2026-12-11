package ir.scorika.tv.data.album

import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.data.GenreInfo
import ir.scorika.tv.data.video.VideoArtistDto
import ir.scorika.tv.data.song.SongDto

data class AlbumDto(
    val id: String,
    val name: String? = null,
    val url: String? = null,
    val names: Map<String, String>? = null,
    val artists: List<VideoArtistDto>? = null,
    val songs: List<SongDto>? = null,
    val meta: MediaMeta? = null,
    val genres: List<GenreInfo>? = null,
    val full: Boolean? = null
)

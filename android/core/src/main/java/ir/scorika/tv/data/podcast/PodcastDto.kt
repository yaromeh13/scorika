package ir.scorika.tv.data.podcast

import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.data.MediaSource
import ir.scorika.tv.data.ParentMini
import ir.scorika.tv.data.video.VideoArtistDto

data class PodcastDto(
    val id: String?,
    val name: String?,
    val names: Map<String, String>? = null,
    val url: String?,
    val artists: List<VideoArtistDto>?,
    val parents: List<ParentMini>?,
    val meta: MediaMeta?,
    val sources: List<MediaSource>?
)

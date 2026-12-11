package ir.scorika.tv.data.live

import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.data.MediaSource
import ir.scorika.tv.data.SourceOwner
import ir.scorika.tv.domain.LocalizedTitle
import ir.scorika.tv.util.ImageResolver

data class LiveItem(
    val id: String,
    override val name: String?,
    override val names: Map<String, String>?,
    val meta: MediaMeta?,
    val sources: List<MediaSource>,
    val url: String? = null,
    val genres: List<LiveGenre> = emptyList(),
    val languages: List<String> = emptyList(),
    val owner: SourceOwner? = null,
    val mediaType: String = "audio"
) : LocalizedTitle {
    val isVideo: Boolean
        get() = mediaType.equals("video", ignoreCase = true)

    val thumb: String
        get() = ImageResolver.thumb(
            if (isVideo) meta?.tmv?.takeIf { it.isNotBlank() } ?: meta?.tmb
            else meta?.tmb
        )
}

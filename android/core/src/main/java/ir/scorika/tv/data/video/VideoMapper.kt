package ir.scorika.tv.domain.video

import ir.scorika.tv.data.video.VideoDto
import ir.scorika.tv.data.MediaMeta

object VideoMapper {
    fun map(dto: VideoDto): Video {
        val meta = dto.meta ?: MediaMeta(type = "video")
        return Video(
            id = dto.id ?: "",
            name = dto.name,
            names = dto.names ?: emptyMap(),
            url = dto.url,
            songs = dto.songs?.mapNotNull { it.id } ?: emptyList(),
            meta = meta.copy(type = meta.type ?: "video"),
            sources = dto.sources ?: emptyList()
        )
    }

    fun mapList(list: List<VideoDto>): List<Video> = list.map(::map)
}

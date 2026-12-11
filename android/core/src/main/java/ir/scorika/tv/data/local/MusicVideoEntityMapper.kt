package ir.scorika.tv.data.local

import ir.scorika.tv.data.local.entity.MusicVideoEntity
import ir.scorika.tv.data.local.entity.VideoEntity
import ir.scorika.tv.data.video.VideoDto
import ir.scorika.tv.domain.artist.Artist
import ir.scorika.tv.domain.musicvideo.MusicVideo

object MusicVideoEntityMapper {
    fun fromDto(dto: VideoDto, isFull: Boolean): MusicVideoEntity =
        VideoEntityMapper.fromDto(dto, isFull).toMusicVideoEntity()

    fun merge(old: MusicVideoEntity, dto: VideoDto, isFull: Boolean): MusicVideoEntity =
        VideoEntityMapper.merge(old.toVideoEntity(), dto, isFull).toMusicVideoEntity()

    fun toDomain(entity: MusicVideoEntity, artists: List<Artist>): MusicVideo =
        VideoEntityMapper.toDomain(entity.toVideoEntity(), artists)

    fun jsonToIds(json: String): List<String> = VideoEntityMapper.jsonToIds(json)

    private fun MusicVideoEntity.toVideoEntity() = VideoEntity(
        id = id, name = name, names = names, artistIds = artistIds,
        songIds = songIds, meta = meta, sources = sources, lyrics = lyrics,
        isFull = isFull, updatedAt = updatedAt
    )

    private fun VideoEntity.toMusicVideoEntity() = MusicVideoEntity(
        id = id, name = name, names = names, artistIds = artistIds,
        songIds = songIds, meta = meta, sources = sources, lyrics = lyrics,
        isFull = isFull, updatedAt = updatedAt
    )
}

package ir.scorika.tv.domain.favorite

import ir.scorika.tv.data.favorite.FavoriteResponseDto
import ir.scorika.tv.data.favorite.FavoriteSection
import ir.scorika.tv.domain.album.AlbumMapper
import ir.scorika.tv.domain.artist.ArtistMapper
import ir.scorika.tv.domain.song.SongMapper
import ir.scorika.tv.domain.video.VideoMapper

object FavoriteMapper {

    fun map(dto: FavoriteResponseDto): List<FavoriteSection> {
        val videos = VideoMapper.mapList(dto.videos)

        return listOf(
            FavoriteSection.Artists(ArtistMapper.mapList(dto.artists)),
            FavoriteSection.Songs(SongMapper.mapList(dto.songs)),
            FavoriteSection.Albums(AlbumMapper.mapList(dto.albums)),
            FavoriteSection.Videos(videos),
        ).filter { section ->
            when (section) {
                is FavoriteSection.Artists -> section.items.isNotEmpty()
                is FavoriteSection.Songs -> section.items.isNotEmpty()
                is FavoriteSection.Albums -> section.items.isNotEmpty()
                is FavoriteSection.Videos -> section.items.isNotEmpty()
            }
        }
    }
}

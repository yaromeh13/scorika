package ir.scorika.tv.data.favorite

import ir.scorika.tv.data.album.AlbumDto
import ir.scorika.tv.data.artist.ArtistDto
import ir.scorika.tv.data.song.SongDto
import ir.scorika.tv.data.video.VideoDto

data class FavoriteResponseDto(

    val songs: List<SongDto> = emptyList(),

    val videos: List<VideoDto> = emptyList(),

    val musicvideos: List<VideoDto> = emptyList(),

    val artists: List<ArtistDto> = emptyList(),

    val albums: List<AlbumDto> = emptyList()

)
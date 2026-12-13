package ir.scorika.tv.data.search

import ir.scorika.tv.domain.album.Album
import ir.scorika.tv.domain.artist.Artist
import ir.scorika.tv.domain.song.Song
import ir.scorika.tv.domain.video.Video

sealed class SearchSection {

    data class Artists(val items: List<Artist>) : SearchSection()
    data class Songs(val items: List<Song>) : SearchSection()
    data class Albums(val items: List<Album>) : SearchSection()
    data class Videos(val items: List<Video>) : SearchSection()

}

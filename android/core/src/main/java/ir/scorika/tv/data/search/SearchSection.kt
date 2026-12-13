package ir.scorika.tv.data.search

import ir.scorika.tv.domain.album.Album
import ir.scorika.tv.domain.author.Author
import ir.scorika.tv.domain.song.Song
import ir.scorika.tv.domain.video.Video

sealed class SearchSection {

    data class Authors(val items: List<Author>) : SearchSection()
    data class Songs(val items: List<Song>) : SearchSection()
    data class Albums(val items: List<Album>) : SearchSection()
    data class Videos(val items: List<Video>) : SearchSection()

}

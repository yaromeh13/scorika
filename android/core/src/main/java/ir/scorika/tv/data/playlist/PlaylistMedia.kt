package ir.scorika.tv.data.playlist

import ir.scorika.tv.domain.song.Song


sealed class PlaylistMedia {
    data class SongItem(val value: Song) : PlaylistMedia()

}

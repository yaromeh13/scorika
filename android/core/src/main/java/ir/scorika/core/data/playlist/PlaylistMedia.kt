package ir.scorika.core.data.playlist

import ir.scorika.core.domain.song.Song


sealed class PlaylistMedia {
    data class SongItem(val value: Song) : PlaylistMedia()

}

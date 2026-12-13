package ir.scorika.tv.data.playlist

import ir.scorika.tv.domain.song.Song
import ir.scorika.tv.domain.video.Video

sealed class PlaylistMedia {
    data class SongItem(val value: Song) : PlaylistMedia()
    data class VideoItem(val value: Video) : PlaylistMedia()
}

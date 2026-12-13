package ir.scorika.tv.data.playlist

import ir.scorika.tv.domain.song.Song
import ir.scorika.tv.domain.video.Video
import ir.scorika.tv.data.live.LiveItem

sealed class PlaylistMedia {
    data class SongItem(val value: Song) : PlaylistMedia()
    data class VideoItem(val value: Video) : PlaylistMedia()
    data class LiveChannelItem(val value: LiveItem) : PlaylistMedia()
}

package ir.scorika.tv.player

import android.R
import ir.scorika.tv.data.LyricsEntry
import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.data.MediaSource
import ir.scorika.tv.domain.album.Album
import ir.scorika.tv.domain.artist.Artist
import ir.scorika.tv.domain.song.Song

data class PlaybackInfoState(

    val visible: Boolean = false,
    val mediaId: String? = null,
    val mediaType: MediaType? = null,
    val artwork: Any? = null,
    val title: String = "",
    val song: Song? = null,
    val album: Album? = null,
    val artists: List<Artist> = emptyList(),
    val lyrics: String? = null,
    val lyricsEntries: List<LyricsEntry> = emptyList(),
    val liked: Boolean = false,
    val favorite: Boolean = false,
    val downloaded: Boolean = false,
    val metadata: MediaMeta? = null,
    val sources: List<MediaSource> = emptyList(),
    val selectedSource: MediaSource? = null
)
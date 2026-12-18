package ir.scorika.core.player

import ir.scorika.core.data.LyricsEntry
import ir.scorika.core.data.MediaMeta
import ir.scorika.core.data.MediaSource

data class PlaybackInfoState(

    val visible: Boolean = false,
    val mediaId: String? = null,
    val mediaType: MediaType? = null,
    val artwork: Any? = null,
    val title: String = "",
    val lyrics: String? = null,
    val lyricsEntries: List<LyricsEntry> = emptyList(),
    val liked: Boolean = false,
    val favorite: Boolean = false,
    val downloaded: Boolean = false,
    val metadata: MediaMeta? = null,
    val sources: List<MediaSource> = emptyList(),
    val selectedSource: MediaSource? = null
)
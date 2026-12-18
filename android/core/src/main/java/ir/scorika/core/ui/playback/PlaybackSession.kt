package ir.scorika.tv.playback

import ir.scorika.core.player.MediaType
import java.util.UUID

data class PlaybackSession(
    val id: String,
    val title: String,
    val source: PlaybackSource,
    val items: List<PlaybackItem>,
    val currentIndex: Int,
    val mediaType: MediaType,
    /** Whether the selected item should begin playback as soon as it is prepared. */
    val autoPlay: Boolean = true,
    /** Stable identity used to reject stale queue-metadata lookups. */
    val sessionId: String = UUID.randomUUID().toString(),
)
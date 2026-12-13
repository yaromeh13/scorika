package ir.scorika.tv.playback

import ir.scorika.tv.domain.artist.Artist
import ir.scorika.tv.data.local.ContentType
import ir.scorika.tv.player.PlayerMedia

data class PlaybackItem(
    val id: String,
    val title: String,
    val artwork: Any?,
    val artists: List<Artist>,
    val contentType: ContentType = ContentType.SONG,
    val playCount: Long? = null,
    /**
     * Ready-made media payload for sources that must not be resolved from the server,
     * such as phone-local files.
     */
    val preparedMedia: PlayerMedia? = null,
    /** Public API ID used for account actions; queue IDs may remain namespaced. */
    val publicId: String? = null
)

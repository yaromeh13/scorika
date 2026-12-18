package ir.scorika.core.data.home

import ir.scorika.core.data.MediaMeta
import ir.scorika.core.data.Seller
import ir.scorika.core.data.song.SongDto

/**
 * Promoted cards are grouped by their canonical server table.
 * Each card keeps its globally unique position to rebuild the mixed feed.
 */
data class HomeFeedResponse(
    val song: List<HomeFeedItemDto> = emptyList(),
)

data class HomeFeedItemDto(
    val position: Int,
    val id: String,
    val name: String? = null,
    val names: Map<String, String>? = null,
    val meta: MediaMeta? = null,
    val seller: List<Seller>? = null
) {
    fun toSongDto(contentType: String) = SongDto(
        id = id,
        name = name,
        names = names,
        meta = meta?.copy(type = contentType) ?: MediaMeta(type = contentType),
        seller = seller
    )

}

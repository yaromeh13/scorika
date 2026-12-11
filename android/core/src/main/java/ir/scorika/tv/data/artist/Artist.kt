package ir.scorika.tv.domain.artist

import ir.scorika.tv.data.artist.ArtistMeta
import ir.scorika.tv.domain.LocalizedTitle
import ir.scorika.tv.util.ImageResolver

data class Artist(
    val id: String,
    override val name: String? = null,
    override val names: Map<String, String> = emptyMap(),
    val meta: ArtistMeta? = null,
    val albumIds: List<String> = emptyList(),
    val songIds: List<String> = emptyList(),
    val musicVideoIds: List<String> = emptyList(),
    val videoIds: List<String> = emptyList(),
    val podcastIds: List<String> = emptyList()
) : LocalizedTitle {
    val thumb: String get() = ImageResolver.artist(meta)
    val heroBackground: String? get() = ImageResolver.artistBackground(meta)
}

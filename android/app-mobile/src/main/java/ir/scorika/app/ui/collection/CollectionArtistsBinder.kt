package ir.scorika.app.ui.collection

import android.content.Context
import ir.scorika.app.R
import ir.scorika.app.ui.home.CardStyle
import ir.scorika.app.ui.home.HomeCard
import ir.scorika.app.ui.home.HomeSection
import ir.scorika.tv.data.local.ContentType
import ir.scorika.tv.domain.artist.Artist
import ir.scorika.tv.playback.PlaybackSource
import ir.scorika.tv.util.displayTitle

/**
 * Builds the artist-card section used by Collection Detail.
 *
 * Data is supplied by the collection loader; this binder only maps artists
 * to the same circular HomeCard model used by the Home Artists row.
 */
internal object CollectionArtistsBinder {

    fun createSection(context: Context, artists: List<Artist>): HomeSection? {
        val cards = artists.distinctBy { it.id }.map { artist ->
            HomeCard(
                id = artist.id,
                title = artist.displayTitle(),
                subtitle = "",
                image = artist.thumb,
                contentType = null
            )
        }
        if (cards.isEmpty()) return null

        return HomeSection(
            id = "collection_artists",
            title = context.getString(ir.scorika.core.R.string.Artists),
            source = PlaybackSource.HOME,
            style = CardStyle.CIRCLE,
            cards = cards
        )
    }
}

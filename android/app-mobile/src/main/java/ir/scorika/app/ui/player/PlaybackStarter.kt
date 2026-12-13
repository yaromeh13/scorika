package ir.scorika.app.ui.player

import android.content.Context
import android.widget.Toast
import ir.scorika.app.R
import ir.scorika.app.ui.home.HomeSection
import ir.scorika.tv.data.local.ContentType
import ir.scorika.tv.playback.PlaybackItem
import ir.scorika.tv.playback.PlaybackManager
import ir.scorika.tv.playback.PlaybackSession
import ir.scorika.tv.player.MediaType
import ir.scorika.tv.player.PlayerManager

object PlaybackStarter {

    /** Plays the clicked card with the rest of its section as the queue. */
    fun open(
        context: Context,
        section: HomeSection,
        index: Int,
        @Suppress("UNUSED_PARAMETER") launchVideoActivity: Boolean = true,
        autoPlay: Boolean = true
    ) {
        val selectedCard = section.cards.getOrNull(index)
        val selectedItem = selectedCard?.let(::toPlaybackItem)
        if (selectedItem == null) {
            Toast.makeText(context, R.string.coming_soon, Toast.LENGTH_SHORT).show()
            return
        }

        val items = section.cards.mapNotNull { card -> toPlaybackItem(card) }
        val currentIndex = items.indexOfFirst { it.id == selectedItem.id }
        if (currentIndex < 0) {
            Toast.makeText(context, R.string.coming_soon, Toast.LENGTH_SHORT).show()
            return
        }

        // The manager does not restart the item that is already loaded; resume it instead.
        val alreadyLoaded = PlayerManager.getCurrentMedia()?.id == selectedItem.id
        PlaybackManager.start(
            PlaybackSession(
                id = section.id,
                title = section.title,
                source = section.source,
                items = items,
                currentIndex = currentIndex,
                mediaType = MediaType.AUDIO,
                autoPlay = autoPlay
            )
        )
        if (alreadyLoaded) {
            if (autoPlay) PlayerManager.resume() else PlayerManager.pause()
        }
    }

    fun toPlaybackItem(card: ir.scorika.app.ui.home.HomeCard): PlaybackItem? {
        val contentType = card.contentType ?: return null
        return PlaybackItem(
            id = card.id,
            title = card.title,
            artwork = card.image,
            contentType = contentType,
            playCount = card.playCount
        )
    }
}

package ir.scorika.app.ui.player

import android.content.Context
import android.content.Intent
import android.widget.Toast
import ir.scorika.app.R
import ir.scorika.app.ui.home.HomeSection
import ir.scorika.tv.data.local.ContentType
import ir.scorika.tv.playback.PlaybackItem
import ir.scorika.tv.playback.PlaybackManager
import ir.scorika.tv.playback.PlaybackSession
import ir.scorika.tv.player.MediaType
import ir.scorika.tv.player.PlayerMedia
import ir.scorika.tv.player.PlayerManager

object PlaybackStarter {

    /** Plays the clicked card with the rest of its section as the queue. */
    fun open(
        context: Context,
        section: HomeSection,
        index: Int,
        launchVideoActivity: Boolean = true,
        autoPlay: Boolean = true
    ) {
        if (section.cards.getOrNull(index)?.contentType == null) {
            Toast.makeText(context, R.string.coming_soon, Toast.LENGTH_SHORT).show()
            return
        }
        val selectedCard = section.cards[index]
        val video = selectedCard.contentType == ContentType.VIDEO
        val items = section.cards.mapNotNull { card -> toPlaybackItem(card) }
        // The manager does not restart the item that is already loaded; resume it instead.
        val alreadyLoaded = PlayerManager.getCurrentMedia()?.id == items[index].id
        PlaybackManager.start(
            PlaybackSession(
                id = section.id,
                title = section.title,
                source = section.source,
                items = items,
                currentIndex = index,
                mediaType = if (video) MediaType.VIDEO else MediaType.AUDIO,
                autoPlay = autoPlay
            )
        )
        if (alreadyLoaded) {
            if (autoPlay) PlayerManager.resume() else PlayerManager.pause()
        }
        if (video && launchVideoActivity) context.startActivity(Intent(context, VideoActivity::class.java))

    }

    fun toPlaybackItem(card: ir.scorika.app.ui.home.HomeCard): PlaybackItem? {
        val contentType = card.contentType ?: return null
        return PlaybackItem(
            id = card.id,
            title = card.title,
            artwork = card.image,
            artists = card.artists,
            contentType = contentType,
            playCount = card.playCount
        )
    }
}

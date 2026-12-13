package ir.scorika.app.ui.home

import android.content.Context
import android.graphics.drawable.Drawable
import android.graphics.drawable.LayerDrawable
import android.widget.ImageView
import androidx.annotation.DrawableRes
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import ir.scorika.tv.data.local.ContentType
import ir.scorika.tv.data.local.MediaPlaceholderKey
import ir.scorika.tv.data.local.toMediaPlaceholderKey

/** Default cover art icons mirrored from the Android TV app. */
object CardPlaceholders {

    /** The placeholder for a card, with its centered preview icon tinted. */
    fun drawable(context: Context, section: HomeSection, card: HomeCard): Drawable {
        val drawable = requireNotNull(context.getDrawable(forCard(section, card))).mutate()
        if (drawable is LayerDrawable && drawable.numberOfLayers > 1) {
            // Tint only the centered preview icon; keep the dark placeholder surface unchanged.
            drawable.getDrawable(1).mutate().setTint(0xFF9697A1.toInt())
        }
        return drawable
    }

    /** Shared artwork request of grid cards and list rows, cropped to the given box. */
    fun loadArtwork(
        target: ImageView,
        url: String?,
        placeholder: Drawable,
        circle: Boolean,
        width: Int,
        height: Int,
        fitCenter: Boolean = false
    ) {
        val radius = (8 * target.resources.displayMetrics.density).toInt()
        Glide.with(target)
            .load(url?.takeIf { it.isNotBlank() })
            .placeholder(placeholder)
            .error(placeholder)
            .fallback(placeholder)
            // Book covers retain their full artwork, matching the web app's centered,
            // aspect-preserving image layout. Other card types keep their existing crop.
            .override(width, height)
            // Books use the ImageView's FIT_CENTER scale type without a bitmap crop.
            // Other cards retain the existing CenterCrop transformation.
            .apply {
                if (fitCenter) {
                    transform(RoundedCorners(radius))
                } else {
                    transform(
                        if (circle) CircleCrop() else CenterCrop(),
                        if (circle) CircleCrop() else RoundedCorners(radius)
                    )
                }
            }
            .into(target)
    }

    @DrawableRes
    fun forCard(section: HomeSection, card: HomeCard): Int {
        if (section.style == CardStyle.BOOK ||
            (section.source == ir.scorika.tv.playback.PlaybackSource.ARTIST && card.contentType == null)
        ) return ir.scorika.core.R.drawable.bg_placeholder_book
        if (section.style == CardStyle.CIRCLE) return ir.scorika.core.R.drawable.bg_placeholder_artist
        val key = card.contentType?.toMediaPlaceholderKey()
        return when (key) {
            MediaPlaceholderKey.SONG -> ir.scorika.core.R.drawable.bg_placeholder_song
            MediaPlaceholderKey.VIDEO -> ir.scorika.core.R.drawable.bg_placeholder_video
            MediaPlaceholderKey.ALBUM -> ir.scorika.core.R.drawable.bg_placeholder_album
            MediaPlaceholderKey.PLAYLIST -> ir.scorika.core.R.drawable.bg_placeholder_playlist
            MediaPlaceholderKey.ARTIST -> ir.scorika.core.R.drawable.bg_placeholder_artist
            null -> when (section.style) {
                CardStyle.WIDE -> ir.scorika.core.R.drawable.bg_placeholder_video
                CardStyle.CIRCLE -> ir.scorika.core.R.drawable.bg_placeholder_artist
                CardStyle.SQUARE -> ir.scorika.core.R.drawable.bg_placeholder_song
                CardStyle.BOOK -> ir.scorika.core.R.drawable.bg_placeholder_book
            }
        }
    }
}

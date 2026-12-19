package ir.scorika.app.ui.songs

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.MaterialColors
import ir.scorika.app.MainActivity
import ir.scorika.app.R
import java.util.Locale

/** Lists bundled MusicXML scores from the shared APK assets/source directory. */
class SongsFragment : Fragment() {

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: android.view.ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val context = requireContext()
        val surface = MaterialColors.getColor(
            requireActivity().window.decorView,
            com.google.android.material.R.attr.colorSurface
        )
        val onSurface = MaterialColors.getColor(
            requireActivity().window.decorView,
            com.google.android.material.R.attr.colorOnSurface
        )

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(12))
            setBackgroundColor(surface)
        }
        content.addView(TextView(context).apply {
            text = getString(R.string.nav_songs)
            textSize = 23f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(onSurface)
        }, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(18)
        })

        val scoreFiles = context.assets.list(ASSET_DIRECTORY)
            .orEmpty()
            .filter { filename ->
                val extension = filename.substringAfterLast('.', "").lowercase(Locale.ROOT)
                extension == "musicxml" || extension == "xml"
            }
            .sortedBy { it.lowercase(Locale.ROOT) }

        if (scoreFiles.isEmpty()) {
            content.addView(TextView(context).apply {
                text = getString(R.string.songs_test_score_subtitle)
                textSize = 13f
                setTextColor(onSurface)
                alpha = 0.72f
            }, LinearLayout.LayoutParams(-1, -2))
        } else {
            scoreFiles.forEach { filename ->
                val assetPath = "$ASSET_DIRECTORY/$filename"
                content.addView(
                    createScoreCard(
                        filename = filename,
                        assetPath = assetPath,
                        surface = surface,
                        onSurface = onSurface
                    ),
                    LinearLayout.LayoutParams(-1, -2).apply {
                        bottomMargin = dp(10)
                    }
                )
            }
        }

        return ScrollView(context).apply {
            isFillViewport = true
            setBackgroundColor(surface)
            addView(content)
        }
    }

    private fun createScoreCard(
        filename: String,
        assetPath: String,
        surface: Int,
        onSurface: Int
    ): View {
        val context = requireContext()
        val card = MaterialCardView(context).apply {
            radius = dp(14).toFloat()
            cardElevation = dp(1).toFloat()
            strokeWidth = dp(1)
            setStrokeColor(onSurface and 0x22FFFFFF)
            setCardBackgroundColor(surface)
            isClickable = true
            isFocusable = true
        }
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }
        row.addView(ImageView(context).apply {
            setImageResource(R.drawable.ic_nav_song)
            imageTintList = android.content.res.ColorStateList.valueOf(onSurface)
            contentDescription = getString(R.string.nav_songs)
        }, LinearLayout.LayoutParams(dp(46), dp(46)))

        val labels = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }
        labels.addView(TextView(context).apply {
            text = filename
            textSize = 15f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(onSurface)
            textDirection = View.TEXT_DIRECTION_LTR
            maxLines = 2
        })
        labels.addView(TextView(context).apply {
            text = getString(R.string.songs_test_score_subtitle)
            textSize = 12f
            setTextColor(onSurface)
            alpha = 0.72f
            setPadding(0, dp(5), 0, 0)
        })
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f).apply {
            marginStart = dp(12)
        })
        card.addView(row)

        // Keep the exact asset-relative path: the player reads this same file
        // through AssetManager and follows its normal MusicXML import/render path.
        card.setOnClickListener {
            (activity as? MainActivity)?.openMusicXmlPlayer(assetPath, filename)
        }
        return card
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private companion object {
        const val ASSET_DIRECTORY = "source"
    }
}

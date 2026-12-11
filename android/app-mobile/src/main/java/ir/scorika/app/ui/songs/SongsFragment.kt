package ir.scorika.app.ui.songs

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.MaterialColors
import ir.scorika.app.MainActivity
import ir.scorika.app.R

/** Local score list. The bundled MusicXML file is the first sample in this library. */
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

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(12))
            setBackgroundColor(surface)
        }
        root.addView(TextView(context).apply {
            text = getString(R.string.nav_songs)
            textSize = 23f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(onSurface)
        }, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(18)
        })

        val card = MaterialCardView(context).apply {
            radius = dp(14).toFloat()
            cardElevation = dp(1).toFloat()
            strokeWidth = dp(1)
            strokeColor = onSurface and 0x22FFFFFF
            setCardBackgroundColor(MaterialColors.getColor(
                this,
                com.google.android.material.R.attr.colorSurfaceVariant,
                surface
            ))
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
        val labels = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        labels.addView(TextView(context).apply {
            text = SAMPLE_FILE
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
        card.setOnClickListener {
            (activity as? MainActivity)?.openMusicXmlPlayer(
                SAMPLE_ASSET,
                SAMPLE_FILE
            )
        }
        root.addView(card, LinearLayout.LayoutParams(-1, -2))
        return root
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private companion object {
        const val SAMPLE_FILE = "piano for kids - old macdonald.musicxml"
        const val SAMPLE_ASSET = "source/piano for kids - old macdonald.musicxml"
    }
}

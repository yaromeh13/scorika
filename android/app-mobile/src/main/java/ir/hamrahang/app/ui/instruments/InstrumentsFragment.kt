package ir.hamrahang.app.ui.instruments

import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import ir.hamrahang.core.instruments.InstrumentCatalog
import ir.hamrahang.core.instruments.InstrumentInfo

/**
 * Instruments tab: catalog of instrument widgets.
 * CPiano is one entry; tapping opens [CPianoFragment].
 */
class InstrumentsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val ctx = requireContext()
        val density = resources.displayMetrics.density

        val scroll = ScrollView(ctx).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isFillViewport = true
        }

        val content = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * density).toInt()
            setPadding(pad, pad, pad, pad)
        }

        val heading = TextView(ctx).apply {
            text = "Instruments"
            setTextColor(0xFFEEEEEE.toInt())
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            setPadding(0, 0, 0, (12 * density).toInt())
        }
        content.addView(heading)

        val grid = GridLayout(ctx).apply {
            columnCount = 2
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        InstrumentCatalog.all.forEach { info ->
            grid.addView(createInstrumentCard(info, density))
        }

        content.addView(grid)
        scroll.addView(content)
        return scroll
    }

    private fun createInstrumentCard(info: InstrumentInfo, density: Float): View {
        val ctx = requireContext()
        val margin = (8 * density).toInt()

        val card = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(0xFF1E1E1E.toInt())
            val pad = (12 * density).toInt()
            setPadding(pad, pad, pad, pad)
            isClickable = true
            isFocusable = true
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(margin, margin, margin, margin)
            }
            setOnClickListener { openInstrument(info.id) }
        }

        val iconSize = (72 * density).toInt()
        val icon = ImageView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(iconSize, iconSize)
            val resId = ctx.resources.getIdentifier(
                info.iconDrawableName,
                "drawable",
                ctx.packageName
            )
            if (resId != 0) {
                setImageResource(resId)
            } else {
                setBackgroundColor(0xFF333333.toInt())
            }
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        val title = TextView(ctx).apply {
            text = info.titleEn
            setTextColor(0xFFDDDDDD.toInt())
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            gravity = Gravity.CENTER
            setPadding(0, (8 * density).toInt(), 0, 0)
        }

        val subtitle = TextView(ctx).apply {
            text = info.titleFa
            setTextColor(0xFF888888.toInt())
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            gravity = Gravity.CENTER
        }

        card.addView(icon)
        card.addView(title)
        card.addView(subtitle)
        return card
    }

    private fun openInstrument(id: String) {
        val fragment = when (id) {
            InstrumentCatalog.ID_CPIANO -> CPianoFragment()
            else -> return
        }
        parentFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(ir.hamrahang.app.R.id.fragmentContainer, fragment)
            .addToBackStack("instrument_$id")
            .commit()
    }
}

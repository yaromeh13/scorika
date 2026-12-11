package ir.scorika.app.ui.instruments

import android.content.res.Configuration
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import ir.scorika.core.instruments.InstrumentCardView
import ir.scorika.core.instruments.InstrumentCatalog

/**
 * Instruments tab: shared Core instrument cards.
 * Portrait uses a two-column grid; landscape uses one horizontally scrollable row.
 */
class InstrumentsFragment : Fragment() {

    private var instrumentRoot: FrameLayout? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return FrameLayout(requireContext()).also { root ->
            instrumentRoot = root
            renderForConfiguration(root, resources.configuration)
        }
    }

    private fun renderForConfiguration(
        root: FrameLayout,
        configuration: Configuration
    ) {
        root.removeAllViews()

        val ctx = requireContext()
        val density = resources.displayMetrics.density
        val isLandscape =
            configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

        if (isLandscape) {
            val centeredContent = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER_VERTICAL
                )
                val horizontalPadding = (16 * density).toInt()
                setPadding(horizontalPadding, 0, horizontalPadding, 0)
            }

            centeredContent.addView(createHeading(ctx, density, centered = true))

            val horizontalScroll = HorizontalScrollView(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                isFillViewport = false
                isHorizontalScrollBarEnabled = true
                overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            }

            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val margin = (8 * density).toInt()
            val cardWidth = (132 * density).toInt()
            InstrumentCatalog.all.forEach { info ->
                val card = InstrumentCardView(ctx, info).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        cardWidth,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        setMargins(margin, margin, margin, margin)
                    }
                    setOnClickListener { openInstrument(info.id) }
                }
                row.addView(card)
            }

            horizontalScroll.addView(row)
            centeredContent.addView(horizontalScroll)
            root.addView(centeredContent)
        } else {
            val scroll = ScrollView(ctx).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
                isFillViewport = true
            }

            val content = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                val pad = (16 * density).toInt()
                setPadding(pad, pad, pad, pad)
            }

            content.addView(createHeading(ctx, density))

            val grid = GridLayout(ctx).apply {
                columnCount = 2
                alignmentMode = GridLayout.ALIGN_MARGINS
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            val margin = (8 * density).toInt()
            InstrumentCatalog.all.forEach { info ->
                val card = InstrumentCardView(ctx, info).apply {
                    layoutParams = GridLayout.LayoutParams().apply {
                        width = 0
                        height = GridLayout.LayoutParams.WRAP_CONTENT
                        columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                        setMargins(margin, margin, margin, margin)
                    }
                    setOnClickListener { openInstrument(info.id) }
                }
                grid.addView(card)
            }

            content.addView(grid)
            scroll.addView(content)
            root.addView(scroll)
        }
    }

    private fun createHeading(
        context: android.content.Context,
        density: Float,
        centered: Boolean = false
    ) = TextView(context).apply {
        text = getString(ir.scorika.core.R.string.instruments_title)
        setTextColor(0xFFEEEEEE.toInt())
        textSize = 22f
        gravity = if (centered) Gravity.CENTER else Gravity.START
        setPadding(0, 0, 0, (12 * density).toInt())
    }

    fun onHostConfigurationChanged(newConfig: Configuration) {
        instrumentRoot?.let { renderForConfiguration(it, newConfig) }
    }

    override fun onDestroyView() {
        instrumentRoot = null
        super.onDestroyView()
    }

    private fun openInstrument(id: String) {
        val fragment = when (id) {
            InstrumentCatalog.ID_CPIANO -> CPianoFragment()
            else -> return
        }
        parentFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(ir.scorika.app.R.id.fragmentContainer, fragment)
            .addToBackStack("instrument_$id")
            .commit()
    }
}

package ir.scorika.app.ui.instruments

import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import ir.scorika.core.instruments.InstrumentCardView
import ir.scorika.core.instruments.InstrumentCatalog

/**
 * Instruments tab: shared Core instrument cards.
 * CPiano is one entry; tapping opens [CPianoFragment].
 */
class InstrumentsFragment : Fragment() {

    private var instrumentGrid: GridLayout? = null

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
            text = getString(ir.scorika.core.R.string.instruments_title)
            setTextColor(0xFFEEEEEE.toInt())
            textSize = 22f
            setPadding(0, 0, 0, (12 * density).toInt())
        }
        content.addView(heading)

        val columns = if (
            resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        ) 5 else 2

        val grid = GridLayout(ctx).apply {
            columnCount = columns
            alignmentMode = GridLayout.ALIGN_MARGINS
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        instrumentGrid = grid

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
        return scroll
    }

    fun onHostConfigurationChanged(newConfig: Configuration) {
        instrumentGrid?.columnCount = if (
            newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE
        ) 5 else 2
    }

    override fun onDestroyView() {
        instrumentGrid = null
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

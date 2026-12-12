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
import com.google.android.material.appbar.MaterialToolbar
import ir.scorika.core.instruments.InstrumentCardView
import ir.scorika.core.instruments.InstrumentCatalog

/**
 * Instruments tab: shared Core instrument cards.
 * Uses the app's standard detail top bar in both orientations.
 * Portrait uses a two-column grid; landscape uses one horizontally scrollable row.
 */
class InstrumentsFragment : Fragment() {

    private var instrumentRoot: FrameLayout? = null
    private var toolbar: MaterialToolbar? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val ctx = requireContext()
        val density = resources.displayMetrics.density
        val root = FrameLayout(ctx)
        instrumentRoot = root

        val content = FrameLayout(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ).apply {
                topMargin = (56 * density).toInt()
            }
        }
        renderContent(content, resources.configuration)
        root.addView(content)

        toolbar = MaterialToolbar(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                (56 * density).toInt(),
                Gravity.TOP
            )
            setBackgroundColor(
                com.google.android.material.color.MaterialColors.getColor(
                    this,
                    com.google.android.material.R.attr.colorSurface,
                    0xFF121212.toInt()
                )
            )
            if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                setNavigationIcon(null)
            } else {
                setNavigationIcon(ir.scorika.app.R.drawable.ic_back_chevron)
            }
            navigationContentDescription = getString(ir.scorika.app.R.string.back)
            setNavigationOnClickListener {
                parentFragmentManager.popBackStack()
            }

            // A centered custom title keeps the same alignment in portrait and landscape.
            val title = TextView(ctx).apply {
                text = getString(ir.scorika.core.R.string.instruments_title)
                setTextColor(0xFFFFFFFF.toInt())
                textSize = 20f
                gravity = Gravity.CENTER
                maxLines = 1
            }
            addView(
                title,
                androidx.appcompat.widget.Toolbar.LayoutParams(
                    androidx.appcompat.widget.Toolbar.LayoutParams.WRAP_CONTENT,
                    androidx.appcompat.widget.Toolbar.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER
                )
            )
        }
        root.addView(toolbar)
        updateBackNavigation(resources.configuration.orientation)
        return root
    }

    private fun renderContent(
        content: FrameLayout,
        configuration: Configuration
    ) {
        content.removeAllViews()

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
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    Gravity.CENTER
                )
                val horizontalPadding = (16 * density).toInt()
                setPadding(horizontalPadding, 0, horizontalPadding, 0)
            }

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
            content.addView(centeredContent)
        } else {
            val scroll = ScrollView(ctx).apply {
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
                isFillViewport = true
            }

            val contentColumn = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                val pad = (16 * density).toInt()
                setPadding(pad, pad, pad, pad)
            }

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

            contentColumn.addView(grid)
            scroll.addView(contentColumn)
            content.addView(scroll)
        }
    }

    fun onHostConfigurationChanged(newConfig: Configuration) {
        updateBackNavigation(newConfig.orientation)
        instrumentRoot?.let { root ->
            val content = root.getChildAt(0) as? FrameLayout ?: return
            renderContent(content, newConfig)
        }
    }

    private fun updateBackNavigation(orientation: Int) {
        toolbar?.navigationIcon = if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            null
        } else {
            androidx.appcompat.content.res.AppCompatResources.getDrawable(
                requireContext(),
                ir.scorika.app.R.drawable.ic_back_chevron
            )
        }
    }

    override fun onDestroyView() {
        instrumentRoot = null
        toolbar = null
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

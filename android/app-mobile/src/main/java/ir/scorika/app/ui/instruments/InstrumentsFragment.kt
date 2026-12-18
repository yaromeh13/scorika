package ir.scorika.app.ui.instruments

import android.content.res.Configuration
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageButton
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import ir.scorika.core.instruments.InstrumentCardView
import ir.scorika.core.instruments.InstrumentCatalog

/**
 * Instruments tab: shared Core instrument cards.
 * Uses the app's standard detail top bar in both orientations.
 * Portrait uses a two-column grid; landscape uses one horizontally scrollable row.
 */
class InstrumentsFragment : Fragment() {

    private var instrumentRoot: FrameLayout? = null
    private var backButton: ImageButton? = null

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
                topMargin = (64 * density).toInt()
            }
        }
        renderContent(content, resources.configuration)
        root.addView(content)

        val header = FrameLayout(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                (64 * density).toInt(),
                Gravity.TOP
            )
            setBackgroundColor(
                com.google.android.material.color.MaterialColors.getColor(
                    this,
                    com.google.android.material.R.attr.colorSurface,
                    0xFF121212.toInt()
                )
            )
        }

        val back = ImageButton(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                (44 * density).toInt(),
                (44 * density).toInt(),
                Gravity.START or Gravity.CENTER_VERTICAL
            ).apply {
                marginStart = (8 * density).toInt()
            }
            val selectableBackground = android.util.TypedValue()
            if (ctx.theme.resolveAttribute(
                    android.R.attr.selectableItemBackgroundBorderless,
                    selectableBackground,
                    true
                ) && selectableBackground.resourceId != 0
            ) {
                setBackgroundResource(selectableBackground.resourceId)
            }
            contentDescription = getString(ir.scorika.app.R.string.back)
            setPadding(
                (10 * density).toInt(),
                (10 * density).toInt(),
                (10 * density).toInt(),
                (10 * density).toInt()
            )
            scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
            setImageResource(ir.scorika.app.R.drawable.ic_back_chevron)
            setOnClickListener {
                (activity as? ir.scorika.app.MainActivity)?.navigateBack()
            }
        }.also { backButton = it }
        header.addView(back)

        val title = TextView(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
            text = getString(ir.scorika.core.R.string.instruments_title)
            setTextColor(android.graphics.Color.WHITE)
            textSize = 24f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
            maxLines = 1
        }
        header.addView(title)
        root.addView(header)
        setHeaderBackVisible(
            resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE
        )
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
        setHeaderBackVisible(newConfig.orientation != Configuration.ORIENTATION_LANDSCAPE)
        instrumentRoot?.let { root ->
            val content = root.getChildAt(0) as? FrameLayout ?: return
            renderContent(content, newConfig)
        }
    }

    fun setHeaderBackVisible(visible: Boolean) {
        backButton?.visibility = if (visible) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        instrumentRoot = null
        backButton = null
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

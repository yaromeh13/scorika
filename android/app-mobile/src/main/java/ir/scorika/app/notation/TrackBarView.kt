package ir.scorika.app.notation

import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import ir.scorika.core.music.playback.GeneralMidiInstruments
import ir.scorika.core.music.playback.PlaybackBar
import ir.scorika.core.music.playback.PlannedTrack

/**
 * Native track timeline. The track controls stay in a fixed column; only measure blocks scroll.
 */
class TrackBarView(context: android.content.Context) : LinearLayout(context) {

    data class TrackRow(
        val id: String,
        val name: String,
        var program: Int,
        var muted: Boolean,
        var solo: Boolean,
    )

    var onSeekBar: ((PlaybackBar) -> Unit)? = null
    var onSelectTrack: ((String) -> Unit)? = null
    var onMuteChanged: ((String, Boolean) -> Unit)? = null
    var onSoloChanged: ((String, Boolean) -> Unit)? = null
    var onInstrumentClick: ((String, Int) -> Unit)? = null

    private val infoColumn = LinearLayout(context).apply {
        orientation = VERTICAL
        setBackgroundColor(Color.rgb(27, 27, 27))
    }
    private val timelineRows = LinearLayout(context).apply {
        orientation = VERTICAL
        setBackgroundColor(Color.rgb(21, 21, 21))
    }
    private val timelineScroll = HorizontalScrollView(context).apply {
        isFillViewport = false
        isHorizontalScrollBarEnabled = true
        overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        addView(timelineRows, android.widget.FrameLayout.LayoutParams(android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT))
    }
    private val rows = mutableListOf<TrackRow>()
    private var bars: List<PlaybackBar> = emptyList()
    private var activeTrackId: String? = null
    private var activeBarIndex = -1
    private var showMeasureNumbers = true
    private var landscape = false
    private val infoRows = mutableListOf<LinearLayout>()
    private val barViews = mutableListOf<MutableList<View>>()

    init {
        orientation = HORIZONTAL
        layoutDirection = View.LAYOUT_DIRECTION_LTR
        setBackgroundColor(Color.rgb(17, 17, 17))
        addView(infoColumn, LayoutParams(dp(140), LayoutParams.WRAP_CONTENT))
        addView(timelineScroll, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
        updateLayoutForOrientation(resources.configuration.orientation)
    }

    fun updateLayoutForOrientation(orientation: Int) {
        landscape = orientation == Configuration.ORIENTATION_LANDSCAPE
        infoColumn.layoutParams = infoColumn.layoutParams.apply {
            width = dp(if (landscape) 280 else 140)
        }
        rebuild()
    }

    fun setContent(tracks: List<PlannedTrack>, playableBars: List<PlaybackBar>) {
        rows.clear()
        tracks.forEach { planned ->
            val sourceProgram = planned.track.sourceInstrument?.midiProgram?.minus(1)
                ?.takeIf { it in 0..127 } ?: planned.resolvedInstrument?.program ?: 0
            rows += TrackRow(
                planned.track.id,
                planned.track.name,
                sourceProgram,
                planned.settings.muted,
                planned.settings.solo
            )
        }
        bars = playableBars
        activeTrackId = rows.firstOrNull()?.id
        activeBarIndex = -1
        rebuild()
    }

    fun selectedTrackInstrument(): Pair<String, Int>? {
        val selected = rows.firstOrNull { it.id == activeTrackId } ?: return null
        return selected.id to selected.program
    }

    fun updateTrackProgram(trackId: String, program: Int) {
        rows.firstOrNull { it.id == trackId }?.let {
            it.program = program.coerceIn(0, 127)
            rebuild()
        }
    }

    fun setShowMeasureNumbers(show: Boolean) {
        if (showMeasureNumbers == show) return
        showMeasureNumbers = show
        barViews.forEach { row ->
            row.forEach { block ->
                (block as? FrameLayout)?.getChildAt(0)?.visibility =
                    if (show && (block.tag as? Boolean == true)) View.VISIBLE else View.GONE
            }
        }
    }

    fun setPlaybackPosition(quarter: Double) {
        val matched = bars.indexOfLast { bar ->
            quarter >= bar.startQuarter && quarter < bar.startQuarter + bar.durationQuarter
        }
        val next = if (matched < 0 && bars.isNotEmpty() &&
            quarter >= bars.last().startQuarter + bars.last().durationQuarter
        ) bars.lastIndex else matched
        if (next != activeBarIndex) {
            activeBarIndex = next
            updateBarHighlights()
            scrollToActiveBar(next)
        }
    }

    /**
     * Keep the playing measure visible in the independently scrolling track timeline.
     * The fixed track-info column is deliberately excluded from this scroll operation.
     */
    private fun scrollToActiveBar(index: Int) {
        if (index !in bars.indices) return

        timelineScroll.post {
            val viewportWidth = timelineScroll.width
            val contentWidth = timelineRows.width
            if (viewportWidth <= 0 || contentWidth <= viewportWidth) return@post

            val barWidth = dp(33) // 32dp block + 1dp right margin
            val barLeft = index * barWidth
            val barRight = barLeft + dp(32)
            val currentLeft = timelineScroll.scrollX.toFloat()
            val safeLeft = currentLeft + viewportWidth * 0.12f
            val safeRight = currentLeft + viewportWidth * 0.72f

            if (barLeft < safeLeft || barRight > safeRight) {
                val target = (barLeft - viewportWidth * 0.65f)
                    .toInt()
                    .coerceIn(0, (contentWidth - viewportWidth).coerceAtLeast(0))
                timelineScroll.smoothScrollTo(target, 0)
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateLayoutForOrientation(newConfig.orientation)
    }

    private fun rebuild() {
        val previousScrollX = timelineScroll.scrollX
        infoColumn.removeAllViews()
        timelineRows.removeAllViews()
        infoRows.clear()
        barViews.clear()

        rows.forEachIndexed { index, track ->
            val info = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutDirection = View.LAYOUT_DIRECTION_LTR
                setPadding(dp(4), 0, dp(4), 0)
                minimumHeight = dp(28)
                setBackgroundColor(if (track.id == activeTrackId) 0xFF252525.toInt() else 0xFF1B1B1B.toInt())
                setOnClickListener {
                    activeTrackId = track.id
                    onSelectTrack?.invoke(track.id)
                    updateTrackSelection()
                }
            }

            info.addView(TextView(context).apply {
                text = (index + 1).toString()
                gravity = Gravity.CENTER
                textSize = 11f
                setTextColor(0xFFBBBBBB.toInt())
            }, LayoutParams(dp(20), LayoutParams.MATCH_PARENT))

            info.addView(TextView(context).apply {
                text = track.name
                textSize = 12f
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                setTextColor(if (track.id == activeTrackId) Color.RED else 0xFFBBBBBB.toInt())
                visibility = if (landscape) View.VISIBLE else View.GONE
            }, LayoutParams(dp(60), LayoutParams.MATCH_PARENT))

            val actions = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER
            }
            val visual = visualButtonStates(track)
            actions.addView(actionButton("S", visual.first, 0xFF2D8CFF.toInt()) {
                if (track.muted) {
                    track.muted = false
                    track.solo = true
                } else {
                    track.solo = !track.solo
                }
                if (rows.isNotEmpty() && rows.all { it.solo } && rows.none { it.muted }) {
                    rows.forEach { it.solo = false }
                }
                rows.forEach { onSoloChanged?.invoke(it.id, it.solo) }
                rows.forEach { onMuteChanged?.invoke(it.id, it.muted) }
                rebuild()
            })
            actions.addView(actionButton("M", visual.second, 0xFFE74C3C.toInt()) {
                track.muted = !track.muted
                onMuteChanged?.invoke(track.id, track.muted)
                rebuild()
            })
            info.addView(actions, LayoutParams(dp(60), LayoutParams.MATCH_PARENT))

            if (landscape) {
                val instrument = TextView(context).apply {
                    text = GeneralMidiInstruments.name(track.program)
                    textSize = 11f
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(6), 0, dp(2), 0)
                    setTextColor(0xFFBBBBBB.toInt())
                    setOnClickListener {
                        activeTrackId = track.id
                        updateTrackSelection()
                        onInstrumentClick?.invoke(track.id, track.program)
                    }
                }
                info.addView(instrument, LayoutParams(0, LayoutParams.MATCH_PARENT, 1f))
            } else {
                val instrument = ImageView(context).apply {
                    setImageResource(ir.scorika.core.R.drawable.ic_instrument)
                    imageTintList = android.content.res.ColorStateList.valueOf(0xFFBBBBBB.toInt())
                    scaleType = ImageView.ScaleType.CENTER_INSIDE
                    contentDescription = GeneralMidiInstruments.name(track.program)
                    setOnClickListener {
                        activeTrackId = track.id
                        updateTrackSelection()
                        onInstrumentClick?.invoke(track.id, track.program)
                    }
                }
                info.addView(instrument, LayoutParams(dp(36), LayoutParams.MATCH_PARENT))
            }
            infoColumn.addView(info, LayoutParams(LayoutParams.MATCH_PARENT, dp(28)))
            infoRows += info

            val timelineRow = LinearLayout(context).apply {
                orientation = HORIZONTAL
                layoutDirection = View.LAYOUT_DIRECTION_LTR
                minimumHeight = dp(28)
            }
            val rowBlocks = mutableListOf<View>()
            bars.forEachIndexed { barPosition, bar ->
                val measureNumber = bar.measureNumber
                val numericMeasureNumber = measureNumber.toIntOrNull()
                val hasNumber = numericMeasureNumber != null &&
                    numericMeasureNumber > 1 && numericMeasureNumber % 5 == 0
                val block = FrameLayout(context).apply {
                    background = blockBackground(index, bar.index == activeBarIndex)
                    isClickable = true
                    isFocusable = true
                    tag = hasNumber
                    contentDescription = "Measure ${bar.measureNumber}"
                    addView(TextView(context).apply {
                        text = if (hasNumber) measureNumber.toString() else ""
                        gravity = Gravity.CENTER
                        textSize = 9f
                        setTextColor(Color.WHITE)
                        visibility = if (showMeasureNumbers && hasNumber) View.VISIBLE else View.GONE
                        setShadowLayer(dp(1).toFloat(), 0f, 0f, Color.BLACK)
                    }, FrameLayout.LayoutParams(
                        LayoutParams.MATCH_PARENT,
                        LayoutParams.MATCH_PARENT
                    ))
                    setOnClickListener { onSeekBar?.invoke(bar) }
                }
                timelineRow.addView(block, LayoutParams(dp(32), dp(28)).apply {
                    rightMargin = dp(1)
                    bottomMargin = dp(1)
                })
                rowBlocks += block
            }
            timelineRows.addView(timelineRow, LayoutParams(LayoutParams.WRAP_CONTENT, dp(28)))
            barViews += rowBlocks
        }
        updateTrackSelection()
        timelineScroll.post { timelineScroll.scrollTo(previousScrollX, 0) }
    }

    private fun visualButtonStates(track: TrackRow): Pair<Boolean, Boolean> {
        if (track.muted) return false to true
        if (track.solo) return true to false
        if (rows.any { it.solo }) return false to true
        if (rows.any { it.muted }) return true to false
        return false to false
    }

    private fun actionButton(label: String, enabled: Boolean, activeColor: Int, click: () -> Unit): TextView =
        TextView(context).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = 11f
            setTextColor(if (enabled) Color.WHITE else 0xFFBBBBBB.toInt())
            background = GradientDrawable().apply {
                cornerRadius = dp(3).toFloat()
                setColor(if (enabled) activeColor else 0x00000000)
                setStroke(dp(1), if (enabled) activeColor else 0x55333333)
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
            layoutParams = LayoutParams(dp(27), dp(24)).apply {
                marginStart = dp(1)
                marginEnd = dp(1)
            }
        }

    private fun blockBackground(row: Int, active: Boolean): GradientDrawable {
        val colors = intArrayOf(
            0xFFE5C928.toInt(),
            0xFF3977D5.toInt(),
            0xFF3D9A55.toInt(),
            0xFFE58B32.toInt()
        )
        val rowColor = colors.getOrNull(row) ?: 0xFF151515.toInt()
        return GradientDrawable().apply {
            setColor(if (active) Color.RED else rowColor)
            setStroke(dp(1), 0x55333333)
        }
    }

    private fun updateTrackSelection() {
        infoRows.forEachIndexed { index, row ->
            val selected = rows.getOrNull(index)?.id == activeTrackId
            row.setBackgroundColor(if (selected) 0xFF252525.toInt() else 0xFF1B1B1B.toInt())
            (row.getChildAt(1) as? TextView)?.setTextColor(
                if (selected && landscape) Color.RED else 0xFFBBBBBB.toInt()
            )
        }
    }

    private fun updateBarHighlights() {
        barViews.forEachIndexed { rowIndex, row ->
            row.forEachIndexed { index, view ->
                view.background = blockBackground(rowIndex, index == activeBarIndex)
            }
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}

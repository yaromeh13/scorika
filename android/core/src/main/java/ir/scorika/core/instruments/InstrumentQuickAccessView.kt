package ir.scorika.core.instruments

import android.content.Context
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import ir.scorika.core.R
import ir.scorika.core.audio.AudioEngineHolder

/** Shared channel-zero GM program so Home and instrument screens stay in sync. */
object InstrumentProgramState {
    @Volatile
    var channelZeroProgram: Int = 0
        private set

    fun select(program: Int) {
        val selected = program.coerceIn(0, 127)
        AudioEngineHolder.engine.setProgram(channel = 0, program = selected)
        channelZeroProgram = selected
    }
}

/** The five one-tap GM instruments shared by Home and instrument screens. */
enum class QuickInstrument(
    val program: Int,
    val titleRes: Int,
    val loadedMessageRes: Int,
) {
    VIOLIN(40, R.string.quick_instrument_violin, R.string.quick_instrument_violin_loaded),
    FLUTE(73, R.string.quick_instrument_flute, R.string.quick_instrument_flute_loaded),
    GRAND_PIANO(0, R.string.quick_instrument_grand_piano, R.string.quick_instrument_grand_piano_loaded),
    MARIMBA(12, R.string.quick_instrument_marimba, R.string.quick_instrument_marimba_loaded),
    VIBRAPHONE(11, R.string.quick_instrument_vibraphone, R.string.quick_instrument_vibraphone_loaded),
}

/**
 * Reusable quick instrument strip. Selecting an item changes channel 0's GM
 * program, shows its localized confirmation, and notifies the hosting screen.
 */
class InstrumentQuickAccessView(
    context: Context,
    private val onInstrumentSelected: ((QuickInstrument) -> Unit)? = null,
) : LinearLayout(context) {

    init {
        val density = resources.displayMetrics.density
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
        layoutDirection = LAYOUT_DIRECTION_LTR
        setPadding((6 * density).toInt(), (4 * density).toInt(), (6 * density).toInt(), (4 * density).toInt())
        minimumHeight = (QUICK_ACCESS_HEIGHT_DP * density).toInt()

        QuickInstrument.values().forEach { instrument ->
            val item = LinearLayout(context).apply {
                orientation = VERTICAL
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                background = null
                layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f)
                contentDescription = context.getString(instrument.titleRes)
                setOnClickListener {
                    InstrumentProgramState.select(instrument.program)
                    Toast.makeText(
                        context,
                        context.getString(instrument.loadedMessageRes),
                        Toast.LENGTH_SHORT
                    ).show()
                    onInstrumentSelected?.invoke(instrument)
                }
            }

            item.addView(ImageView(context).apply {
                layoutParams = LayoutParams((28 * density).toInt(), (28 * density).toInt())
                setImageResource(R.drawable.ic_piano)
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = null
                importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            })

            item.addView(TextView(context).apply {
                layoutParams = LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = (3 * density).toInt()
                }
                text = context.getString(instrument.titleRes)
                setTextColor(0xFFE0E0E0.toInt())
                textSize = 11f
                gravity = Gravity.CENTER
                maxLines = 1
            })

            addView(item)
        }
    }

    companion object {
        const val QUICK_ACCESS_HEIGHT_DP = 72
    }
}

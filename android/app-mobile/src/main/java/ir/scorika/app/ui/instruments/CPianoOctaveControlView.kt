package ir.scorika.app.ui.instruments

import android.content.Context
import android.content.res.ColorStateList
import android.util.TypedValue
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

/** Shared octave preference and slider UI for CPiano screens. */
object CPianoOctavePreferences {
    private const val PREFS_NAME = "cpiano_preferences"
    private const val KEY_SELECTED_OCTAVE = "selected_octave"
    const val DEFAULT_OCTAVE = 4
    const val MIN_OCTAVE = 1
    const val MAX_OCTAVE = 8

    fun get(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_SELECTED_OCTAVE, DEFAULT_OCTAVE)
            .coerceIn(MIN_OCTAVE, MAX_OCTAVE)

    fun set(context: Context, octave: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_SELECTED_OCTAVE, octave.coerceIn(MIN_OCTAVE, MAX_OCTAVE))
            .apply()
    }
}

/** Reusable 1..8 octave slider matching the CPiano instrument screen. */
class CPianoOctaveControlView(
    context: Context,
    initialOctave: Int = CPianoOctavePreferences.DEFAULT_OCTAVE,
    private val onOctaveChanged: (Int) -> Unit
) : LinearLayout(context) {

    private val seekBar: SeekBar

    init {
        val density = resources.displayMetrics.density
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        val padH = (16 * density).toInt()
        val padV = (8 * density).toInt()
        setPadding(padH, padV, padH, padV)

        fun endpointLabel(value: String) = TextView(context).apply {
            text = value
            setTextColor(0xFF888888.toInt())
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        }

        val blue = 0xFF2196F3.toInt()
        seekBar = SeekBar(context).apply {
            max = CPianoOctavePreferences.MAX_OCTAVE - CPianoOctavePreferences.MIN_OCTAVE
            progress = initialOctave.coerceIn(
                CPianoOctavePreferences.MIN_OCTAVE,
                CPianoOctavePreferences.MAX_OCTAVE
            ) - CPianoOctavePreferences.MIN_OCTAVE
            thumbTintList = ColorStateList.valueOf(blue)
            progressTintList = ColorStateList.valueOf(blue)
            progressBackgroundTintList = ColorStateList.valueOf(0xFFBBDEFB.toInt())
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply {
                marginStart = (8 * density).toInt()
                marginEnd = (8 * density).toInt()
            }
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) {
                        onOctaveChanged(progress + CPianoOctavePreferences.MIN_OCTAVE)
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
        }

        addView(endpointLabel(CPianoOctavePreferences.MIN_OCTAVE.toString()))
        addView(seekBar)
        addView(endpointLabel(CPianoOctavePreferences.MAX_OCTAVE.toString()))
    }

    fun setOctave(octave: Int) {
        val progress = octave.coerceIn(
            CPianoOctavePreferences.MIN_OCTAVE,
            CPianoOctavePreferences.MAX_OCTAVE
        ) - CPianoOctavePreferences.MIN_OCTAVE
        if (seekBar.progress != progress) seekBar.progress = progress
    }
}

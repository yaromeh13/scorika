package ir.scorika.app.ui.instruments

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import ir.scorika.core.audio.AudioEngineHolder
import ir.scorika.core.instruments.CPianoView
import ir.scorika.app.ui.MoreSheetDialogFragment
import ir.scorika.app.MainActivity

/**
 * Full-screen host for the reusable [CPianoView] widget + octave slider.
 * Routes note events into the shared [AudioEngineHolder].
 */
class CPianoFragment : Fragment() {

    private var pianoView: CPianoView? = null
    private var selectedOctave: Int = 4
    private var backButton: ImageButton? = null
    private var synthSettingsButton: ImageButton? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selectedOctave = savedInstanceState?.getInt(KEY_OCTAVE, DEFAULT_OCTAVE)
            ?: DEFAULT_OCTAVE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_OCTAVE, pianoView?.octave ?: selectedOctave)
        super.onSaveInstanceState(outState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val ctx = requireContext()
        val density = resources.displayMetrics.density

        val root = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.TRANSPARENT)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val toolbar = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val pad = (12 * density).toInt()
            setPadding(pad, pad, pad, pad)
        }

        val back = ImageButton(ctx).apply {
            setImageResource(ir.scorika.app.R.drawable.ic_back_chevron)
            setBackgroundColor(Color.TRANSPARENT)
            contentDescription = getString(ir.scorika.app.R.string.back)
            setPadding((8 * density).toInt(), (8 * density).toInt(), (8 * density).toInt(), (8 * density).toInt())
            layoutParams = LinearLayout.LayoutParams((40 * density).toInt(), (40 * density).toInt())
            setOnClickListener {
                parentFragmentManager.popBackStack()
            }
        }.also { backButton = it }

        val title = TextView(ctx).apply {
            text = getString(ir.scorika.core.R.string.instrument_cpiano_name)
            setTextColor(0xFFEEEEEE.toInt())
            textSize = 18f
            val lp = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
            gravity = Gravity.CENTER
            textAlignment = View.TEXT_ALIGNMENT_CENTER
            layoutParams = lp
        }

        val selectInstrument = ImageButton(ctx).apply {
            setImageResource(ir.scorika.core.R.drawable.ic_general)
            imageTintList = ColorStateList.valueOf(0xFFF1F1F4.toInt())
            setBackgroundColor(Color.TRANSPARENT)
            contentDescription = getString(ir.scorika.app.R.string.instrument_select)
            setPadding((8 * density).toInt(), (8 * density).toInt(), (8 * density).toInt(), (8 * density).toInt())
            layoutParams = LinearLayout.LayoutParams((40 * density).toInt(), (40 * density).toInt())
            setOnClickListener {
                MoreSheetDialogFragment.showInstrumentOptions(parentFragmentManager)
            }
        }.also { synthSettingsButton = it }

        toolbar.addView(back)
        toolbar.addView(title)
        toolbar.addView(selectInstrument)
        root.addView(toolbar)

        val piano = CPianoView(ctx).apply {
            octave = selectedOctave
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            noteListener = object : ir.scorika.core.instruments.NoteListener {
                override fun onNoteOn(midiNote: Int, velocity: Float) {
                    AudioEngineHolder.engine.noteOn(channel = 0, midiNote = midiNote, velocity = velocity)
                }

                override fun onNoteOff(midiNote: Int) {
                    AudioEngineHolder.engine.noteOff(channel = 0, midiNote = midiNote)
                }
            }
        }
        pianoView = piano
        root.addView(piano)

        val sliderRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val padH = (16 * density).toInt()
            val padV = (8 * density).toInt()
            setPadding(padH, padV, padH, padV)
        }

        val labelStart = TextView(ctx).apply {
            text = "1"
            setTextColor(0xFF888888.toInt())
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        }

        val blue = 0xFF2196F3.toInt()
        val seekBar = SeekBar(ctx).apply {
            max = 7
            progress = selectedOctave - 1
            thumbTintList = ColorStateList.valueOf(blue)
            progressTintList = ColorStateList.valueOf(blue)
            progressBackgroundTintList = ColorStateList.valueOf(0xFFBBDEFB.toInt())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = (8 * density).toInt()
                marginEnd = (8 * density).toInt()
            }
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    selectedOctave = progress + 1
                    piano.octave = selectedOctave
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }

        val labelEnd = TextView(ctx).apply {
            text = "8"
            setTextColor(0xFF888888.toInt())
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        }

        sliderRow.addView(labelStart)
        sliderRow.addView(seekBar)
        sliderRow.addView(labelEnd)
        root.addView(sliderRow)

        updateBackNavigation(resources.configuration.orientation)
        return root
    }

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.setSynthSettingsShortcutVisible(true)
    }

    override fun onPause() {
        (activity as? MainActivity)?.setSynthSettingsShortcutVisible(false)
        super.onPause()
    }

    fun onHostConfigurationChanged(configuration: android.content.res.Configuration) {
        updateBackNavigation(configuration.orientation)
        synthSettingsButton?.visibility = if (
            configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        ) View.GONE else View.VISIBLE
    }

    private fun updateBackNavigation(orientation: Int) {
        val landscape = orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        backButton?.visibility = if (landscape) View.GONE else View.VISIBLE
        synthSettingsButton?.visibility = if (landscape) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        // CPianoView releases only the notes it owns when detached. Do not send
        // allNotesOff here: that would also stop score playback on other channels.
        pianoView = null
        backButton = null
        synthSettingsButton = null
        super.onDestroyView()
    }

    private companion object {
        const val KEY_OCTAVE = "cpiano_selected_octave"
        const val DEFAULT_OCTAVE = 4
    }
}

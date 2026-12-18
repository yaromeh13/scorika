package ir.scorika.app.ui.instruments

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import ir.scorika.core.audio.AudioEngineHolder
import ir.scorika.core.instruments.CPianoView
import ir.scorika.core.instruments.InstrumentQuickAccessView
import ir.scorika.core.instruments.InstrumentProgramState
import ir.scorika.app.ui.MoreSheetDialogFragment
import ir.scorika.app.MainActivity

/**
 * Full-screen host for the reusable [CPianoView], quick instrument strip, and octave slider.
 * Routes note events into the shared [AudioEngineHolder].
 */
class CPianoFragment : Fragment() {

    private var pianoView: CPianoView? = null
    private var selectedOctave: Int = 4
    private var selectedProgram: Int = 0
    private var backButton: ImageButton? = null
    private var synthSettingsButton: ImageButton? = null
    private var octaveControl: CPianoOctaveControlView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val storedOctave = CPianoOctavePreferences.get(requireContext())
        selectedOctave = savedInstanceState?.getInt(KEY_OCTAVE, storedOctave) ?: storedOctave
        selectedProgram = savedInstanceState?.getInt(KEY_PROGRAM, InstrumentProgramState.channelZeroProgram)
            ?: InstrumentProgramState.channelZeroProgram

        parentFragmentManager.setFragmentResultListener(
            MoreSheetDialogFragment.RESULT_TRACK_INSTRUMENT,
            this
        ) { _, result ->
            if (result.getString(MoreSheetDialogFragment.RESULT_TRACK_ID) == CPianoTrackId) {
                selectedProgram = result.getInt(MoreSheetDialogFragment.RESULT_TRACK_PROGRAM, 0)
                    .coerceIn(0, 127)
                InstrumentProgramState.select(selectedProgram)
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_OCTAVE, pianoView?.octave ?: selectedOctave)
        outState.putInt(KEY_PROGRAM, selectedProgram)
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

        val header = FrameLayout(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (64 * density).toInt()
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
                parentFragmentManager.popBackStack()
            }
        }.also { backButton = it }
        header.addView(back)

        val title = TextView(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
            text = getString(ir.scorika.core.R.string.instrument_cpiano_name)
            setTextColor(Color.WHITE)
            textSize = 24f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
            maxLines = 1
        }
        header.addView(title)

        val selectInstrument = ImageButton(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
                (44 * density).toInt(),
                (44 * density).toInt(),
                Gravity.END or Gravity.CENTER_VERTICAL
            ).apply {
                marginEnd = (8 * density).toInt()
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
            contentDescription = getString(ir.scorika.app.R.string.instrument_select)
            setPadding(
                (10 * density).toInt(),
                (10 * density).toInt(),
                (10 * density).toInt(),
                (10 * density).toInt()
            )
            scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
            setImageResource(ir.scorika.core.R.drawable.ic_general)
            imageTintList = ColorStateList.valueOf(Color.WHITE)
            setOnClickListener {
                showInstrumentOptions()
            }
        }.also { synthSettingsButton = it }
        header.addView(selectInstrument)

        root.addView(header)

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

        val quickAccess = InstrumentQuickAccessView(ctx) { instrument ->
            selectedProgram = instrument.program
        }
        root.addView(quickAccess)

        val slider = CPianoOctaveControlView(ctx, selectedOctave) { octave ->
            selectedOctave = octave
            CPianoOctavePreferences.set(ctx, octave)
            piano.octave = octave
        }
        octaveControl = slider
        root.addView(slider)

        updateBackNavigation(resources.configuration.orientation)
        return root
    }

    /** Opens the shared synth options with CPiano's current GM program as context. */
    fun showInstrumentOptions() {
        MoreSheetDialogFragment.showInstrumentOptions(
            parentFragmentManager,
            CPianoTrackId,
            selectedProgram
        )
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
        octaveControl = null
        backButton = null
        synthSettingsButton = null
        super.onDestroyView()
    }

    private companion object {
        const val KEY_OCTAVE = "cpiano_selected_octave"
        const val KEY_PROGRAM = "cpiano_selected_program"
        const val CPianoTrackId = "cpiano"
    }
}

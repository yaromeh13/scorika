package ir.scorika.app.ui.player

import android.graphics.Color
import android.content.res.Configuration
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.google.android.material.color.MaterialColors
import ir.scorika.app.R
import ir.scorika.app.MainActivity
import ir.scorika.app.notation.ScoreCanvasView
import ir.scorika.app.notation.TrackBarView
import ir.scorika.app.playback.ScorePlaybackController
import ir.scorika.app.playback.ScorePlaybackStatus
import ir.scorika.core.audio.AudioEngineHolder
import ir.scorika.core.audio.NoOpAudioEngine
import ir.scorika.core.music.parser.MusicXmlImporter
import ir.scorika.core.music.playback.CoreTransport
import ir.scorika.core.music.playback.TransportSnapshot
import ir.scorika.core.music.playback.PlaybackPlanBuilder
import ir.scorika.core.music.playback.GeneralMidiInstruments
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withContext

/** Dedicated native MusicXML score player. Loading a score never starts playback. */
class MusicXmlPlayerFragment : Fragment() {

    private lateinit var scoreView: ScoreCanvasView
    private lateinit var statusText: TextView
    private lateinit var detailText: TextView
    private lateinit var playButton: ImageButton
    private lateinit var progress: ProgressBar
    private lateinit var transportProgress: ProgressBar
    private lateinit var transportTime: TextView
    private lateinit var repeatButton: ImageButton
    private lateinit var tempoText: TextView
    private lateinit var tempoDownButton: Button
    private lateinit var tempoUpButton: Button
    private var headerBackButton: Button? = null
    private lateinit var trackBarView: TrackBarView
    private lateinit var trackBarBody: ScrollView
    private lateinit var scoreScrollBody: ScrollView
    private lateinit var trackBarToggle: TextView
    private var trackBarExpanded = false
    private var selectedTempo = ScorePlaybackController.DEFAULT_TEMPO_BPM
    private var repeatEnabled = false
    private var transportSubscription: AutoCloseable? = null
    private var playback: ScorePlaybackController? = null
    private var stateJob: Job? = null
    private var loadJob: Job? = null

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.setSynthSettingsShortcutVisible(true)
    }

    override fun onPause() {
        (activity as? MainActivity)?.setSynthSettingsShortcutVisible(false)
        super.onPause()
    }

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: android.view.ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val context = requireContext()
        val surface = MaterialColors.getColor(
            requireActivity().window.decorView,
            com.google.android.material.R.attr.colorSurface
        )
        val onSurface = MaterialColors.getColor(
            requireActivity().window.decorView,
            com.google.android.material.R.attr.colorOnSurface
        )

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(surface)
        }
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(8), dp(16), dp(8))
        }
        val back = Button(context).apply {
            text = "‹"
            textSize = 28f
            contentDescription = getString(R.string.back)
            setOnClickListener { parentFragmentManager.popBackStack() }
        }.also { button ->
            headerBackButton = button
            button.visibility = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) View.GONE else View.VISIBLE
        }
        header.addView(back, LinearLayout.LayoutParams(dp(48), dp(48)))
        header.addView(TextView(context).apply {
            text = requireArguments().getString(ARG_TITLE).orEmpty()
            textSize = 15f
            setTextColor(onSurface)
            maxLines = 2
            setPadding(dp(8), 0, 0, 0)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(header, LinearLayout.LayoutParams(-1, -2))

        statusText = TextView(context).apply {
            text = getString(R.string.musicxml_loading)
            textSize = 13f
            setTextColor(onSurface)
            setPadding(dp(16), dp(4), dp(16), dp(4))
        }
        root.addView(statusText, LinearLayout.LayoutParams(-1, -2))
        detailText = TextView(context).apply {
            textSize = 12f
            setTextColor(onSurface)
            alpha = 0.72f
            setPadding(dp(16), 0, dp(16), dp(8))
        }
        root.addView(detailText, LinearLayout.LayoutParams(-1, -2))

        progress = ProgressBar(context).apply { isIndeterminate = true }
        root.addView(progress, LinearLayout.LayoutParams(-2, -2).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            topMargin = dp(12)
            bottomMargin = dp(12)
        })

        scoreView = ScoreCanvasView(context).apply {
            setBackgroundColor(Color.WHITE)
        }
        val horizontal = HorizontalScrollView(context).apply {
            isFillViewport = false
            addView(scoreView, android.view.ViewGroup.LayoutParams(-2, -2))
        }
        scoreScrollBody = ScrollView(context).apply {
            isFillViewport = true
            addView(horizontal, android.view.ViewGroup.LayoutParams(-2, -2))
        }
        // Score and track-bar occupy the same layer, matching the web app's staff/track switch.
        val scoreLayer = android.widget.FrameLayout(context)
        scoreLayer.addView(scoreScrollBody, android.widget.FrameLayout.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.MATCH_PARENT
        ))

        trackBarToggle = TextView(context).apply {
            text = getString(R.string.musicxml_track_bar) + "  ▾"
            textSize = 13f
            gravity = Gravity.CENTER_VERTICAL
            setTextColor(Color.WHITE)
            setPadding(dp(12), 0, dp(12), 0)
            setBackgroundColor(Color.rgb(35, 35, 35))
            visibility = View.GONE
            setOnClickListener {
                trackBarExpanded = !trackBarExpanded
                trackBarBody.visibility = if (trackBarExpanded) View.VISIBLE else View.GONE
                scoreScrollBody.visibility = if (trackBarExpanded) View.GONE else View.VISIBLE
                trackBarToggle.text = getString(R.string.musicxml_track_bar) + if (trackBarExpanded) "  ▴" else "  ▾"
            }
        }
        root.addView(trackBarToggle, LinearLayout.LayoutParams(-1, dp(32)))

        trackBarView = TrackBarView(context)
        trackBarView.onSeekBar = { bar ->
            playback?.seekToQuarter(bar.startQuarter)
        }
        trackBarView.onSelectTrack = { /* selection is reflected by the native track row */ }
        trackBarView.onMuteChanged = { trackId, muted ->
            playback?.setTrackMuted(trackId, muted)
        }
        trackBarView.onSoloChanged = { trackId, solo ->
            playback?.setTrackSolo(trackId, solo)
        }
        trackBarView.onInstrumentClick = { trackId, program ->
            showTrackInstrumentChooser(trackId, program)
        }
        trackBarBody = ScrollView(context).apply {
            isFillViewport = false
            visibility = View.GONE
            addView(trackBarView, android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        scoreLayer.addView(trackBarBody, android.widget.FrameLayout.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.MATCH_PARENT
        ))
        root.addView(scoreLayer, LinearLayout.LayoutParams(-1, 0, 1f))

        // Persistent, single-line transport: rendered before MusicXML parsing.
        val controls = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            setPadding(dp(8), dp(6), dp(8), dp(8))
            setBackgroundColor(Color.rgb(24, 35, 54))
        }
        playButton = ImageButton(context).apply {
            setImageResource(R.drawable.ic_play)
            imageTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            contentDescription = getString(R.string.musicxml_play)
            setBackgroundColor(Color.TRANSPARENT)
            isEnabled = false
            scaleType = android.widget.ImageView.ScaleType.CENTER
            setOnClickListener {
                val engine = AudioEngineHolder.engine
                if (engine === NoOpAudioEngine) {
                    statusText.setText(R.string.musicxml_audio_unavailable)
                } else {
                    val current = playback
                    if (current != null) {
                        if (CoreTransport.current().isPlaying) current.pause()
                        else if (!current.play()) statusText.setText(R.string.musicxml_load_failed)
                    }
                }
            }
        }
        repeatButton = ImageButton(context).apply {
            setImageResource(R.drawable.ic_player_repeat)
            imageTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            contentDescription = "Repeat"
            setBackgroundColor(Color.TRANSPARENT)
            scaleType = android.widget.ImageView.ScaleType.CENTER
            visibility = View.GONE
            setOnClickListener {
                repeatEnabled = !repeatEnabled
                imageTintList = android.content.res.ColorStateList.valueOf(
                    if (repeatEnabled) Color.rgb(55, 145, 255) else Color.WHITE
                )
                playback?.setRepeatEnabled(repeatEnabled)
                CoreTransport.update(CoreTransport.current().copy(repeatEnabled = repeatEnabled))
            }
        }
        tempoDownButton = Button(context).apply {
            text = "−"
            minWidth = 0
            isAllCaps = false
            visibility = View.GONE
            setOnClickListener {
                selectedTempo = (selectedTempo - 5).coerceIn(40, 240)
                tempoText.text = "$selectedTempo BPM"
                playback?.setTempoBpm(selectedTempo)
                CoreTransport.update(CoreTransport.current().copy(tempoBpm = selectedTempo))
            }
        }
        tempoText = TextView(context).apply {
            text = "$selectedTempo BPM"
            textDirection = View.TEXT_DIRECTION_LTR
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            minWidth = dp(34)
            visibility = repeatButton.visibility
        }
        tempoUpButton = Button(context).apply {
            text = "+"
            minWidth = 0
            isAllCaps = false
            visibility = repeatButton.visibility
            setOnClickListener {
                selectedTempo = (selectedTempo + 5).coerceIn(40, 240)
                tempoText.text = "$selectedTempo BPM"
                playback?.setTempoBpm(selectedTempo)
                CoreTransport.update(CoreTransport.current().copy(tempoBpm = selectedTempo))
            }
        }
        transportProgress = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 1000
            progress = 0
            progressTintList = android.content.res.ColorStateList.valueOf(Color.rgb(55, 145, 255))
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(0x55777777)
        }
        transportTime = TextView(context).apply {
            text = "00:00 / 00:00"
            textDirection = View.TEXT_DIRECTION_LTR
            textSize = 11f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(6), 0, dp(2), 0)
        }

        controls.addView(playButton, LinearLayout.LayoutParams(dp(44), dp(44)))
        controls.addView(repeatButton, LinearLayout.LayoutParams(dp(40), dp(44)))
        controls.addView(tempoDownButton, LinearLayout.LayoutParams(dp(32), dp(40)))
        controls.addView(tempoText, LinearLayout.LayoutParams(dp(36), dp(40)))
        controls.addView(tempoUpButton, LinearLayout.LayoutParams(dp(32), dp(40)))
        controls.addView(transportProgress, LinearLayout.LayoutParams(0, dp(6), 1f).apply {
            marginStart = dp(6)
        })
        controls.addView(transportTime, LinearLayout.LayoutParams(dp(92), -2))
        root.addView(controls, LinearLayout.LayoutParams(-1, -2))
        updateTransportOrientation(resources.configuration.orientation)
        return root
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateTransportOrientation(newConfig.orientation)
        headerBackButton?.visibility =
            if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) View.GONE else View.VISIBLE
        if (::trackBarView.isInitialized) {
            trackBarView.updateLayoutForOrientation(newConfig.orientation)
        }
    }

    private fun updateTransportOrientation(orientation: Int) {
        if (!::repeatButton.isInitialized || !::tempoDownButton.isInitialized ||
            !::tempoText.isInitialized || !::tempoUpButton.isInitialized
        ) return
        val showAdvancedControls = orientation == Configuration.ORIENTATION_LANDSCAPE
        val visibility = if (showAdvancedControls) View.VISIBLE else View.GONE
        repeatButton.visibility = visibility
        tempoDownButton.visibility = visibility
        tempoText.visibility = visibility
        tempoUpButton.visibility = visibility
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        CoreTransport.update(
            TransportSnapshot(title = requireArguments().getString(ARG_TITLE).orEmpty())
        )
        transportSubscription = CoreTransport.subscribe(::renderTransport)
        loadScore()
    }

    override fun onDestroyView() {
        loadJob?.cancel()
        stateJob?.cancel()
        transportSubscription?.close()
        transportSubscription = null
        playback?.close()
        playback = null
        CoreTransport.update(TransportSnapshot())
        super.onDestroyView()
    }

    private fun loadScore() {
        val asset = requireArguments().getString(ARG_ASSET).orEmpty()
        val appContext = requireContext().applicationContext
        loadJob = viewLifecycleOwner.lifecycleScope.launch {
            try {
                val score = withContext(Dispatchers.IO) {
                    appContext.assets.open(asset).use { input ->
                        MusicXmlImporter().import(input, asset.substringAfterLast('/'))
                    }
                }
                val plan = PlaybackPlanBuilder.build(score)
                scoreView.score = score
                trackBarView.setContent(plan.tracks, plan.playableBars)
                trackBarToggle.visibility = View.VISIBLE
                trackBarBody.visibility = if (trackBarExpanded) View.VISIBLE else View.GONE
                scoreScrollBody.visibility = if (trackBarExpanded) View.GONE else View.VISIBLE
                progress.visibility = View.GONE
                playButton.isEnabled = plan.events.isNotEmpty()
                detailText.text = getString(
                    R.string.musicxml_ready_summary,
                    plan.notes.size,
                    plan.tracks.size,
                    selectedTempo
                )
                if (score.tempoChanges.isEmpty()) {
                    statusText.text = getString(
                        R.string.musicxml_tempo_default,
                        selectedTempo
                    )
                } else {
                    statusText.setText(R.string.musicxml_loaded)
                }
                playback = ScorePlaybackController(
                    score = score,
                    plan = plan,
                    engineProvider = { AudioEngineHolder.engine },
                    defaultTempoBpm = selectedTempo,
                ).also { it.setRepeatEnabled(repeatEnabled) }
                stateJob = viewLifecycleOwner.lifecycleScope.launch {
                    playback?.state?.collect { state ->
                        scoreView.activeNoteIds = state.activeNoteIds.map { it.substringBefore("@play:") }.toSet()
                        playButton.isEnabled = plan.events.isNotEmpty()
                        if (state.status == ScorePlaybackStatus.PLAYING) {
                            statusText.setText(R.string.musicxml_playing)
                        } else if (state.status == ScorePlaybackStatus.PAUSED) {
                            statusText.setText(R.string.musicxml_paused)
                        } else if (state.status == ScorePlaybackStatus.COMPLETED) {
                            statusText.setText(R.string.musicxml_completed)
                        }
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Throwable) {
                progress.visibility = View.GONE
                statusText.setText(R.string.musicxml_load_failed)
                detailText.text = failure.message.orEmpty()
            }
        }
    }


    private fun renderTransport(state: TransportSnapshot) {
        if (!::transportProgress.isInitialized || !::transportTime.isInitialized) return
        val duration = state.durationMillis.coerceAtLeast(0L)
        val position = state.positionMillis.coerceIn(0L, duration.coerceAtLeast(0L))
        transportProgress.progress = if (duration > 0L) {
            ((position * 1000L) / duration).toInt().coerceIn(0, 1000)
        } else 0
        transportTime.text = "${formatTime(position)} / ${formatTime(duration)}"
        if (::trackBarView.isInitialized) {
            trackBarView.setPlaybackPosition(state.positionQuarter)
        }
        if (::playButton.isInitialized) {
            playButton.setImageResource(
                if (state.isPlaying) R.drawable.ic_pause else R.drawable.ic_play
            )
            playButton.contentDescription = getString(
                if (state.isPlaying) R.string.musicxml_pause else R.string.musicxml_play
            )
            playButton.isEnabled = state.isReady
        }
        if (::repeatButton.isInitialized) {
            repeatEnabled = state.repeatEnabled
            repeatButton.isSelected = repeatEnabled
            repeatButton.imageTintList = android.content.res.ColorStateList.valueOf(
                if (repeatEnabled) Color.rgb(55, 145, 255) else Color.WHITE
            )
        }
        if (::tempoText.isInitialized && selectedTempo != state.tempoBpm) {
            selectedTempo = state.tempoBpm
            tempoText.text = "$selectedTempo BPM"
        }
    }

    private fun showTrackInstrumentChooser(trackId: String, selectedProgram: Int) {
        val names = GeneralMidiInstruments.names
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.musicxml_select_instrument)
            .setSingleChoiceItems(names.toTypedArray(), selectedProgram.coerceIn(0, 127)) { dialog, which ->
                playback?.setTrackInstrument(trackId, which)
                trackBarView.updateTrackProgram(trackId, which)
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun formatTime(milliseconds: Long): String {
        val totalSeconds = (milliseconds / 1000L).coerceAtLeast(0L)
        return java.util.Locale.US.let {
            String.format(it, "%02d:%02d", totalSeconds / 60L, totalSeconds % 60L)
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val ARG_ASSET = "musicxml_asset"
        private const val ARG_TITLE = "musicxml_title"

        fun newInstance(assetPath: String, title: String) = MusicXmlPlayerFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_ASSET, assetPath)
                putString(ARG_TITLE, title)
            }
        }
    }
}

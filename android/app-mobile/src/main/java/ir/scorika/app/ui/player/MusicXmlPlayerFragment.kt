package ir.scorika.app.ui.player

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.color.MaterialColors
import ir.scorika.app.R
import ir.scorika.app.notation.ScoreCanvasView
import ir.scorika.app.playback.ScorePlaybackController
import ir.scorika.app.playback.ScorePlaybackStatus
import ir.scorika.core.audio.AudioEngineHolder
import ir.scorika.core.audio.NoOpAudioEngine
import ir.scorika.core.music.parser.MusicXmlImporter
import ir.scorika.core.music.playback.CoreTransport
import ir.scorika.core.music.playback.TransportSnapshot
import ir.scorika.core.music.playback.PlaybackPlanBuilder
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
    private lateinit var playButton: Button
    private lateinit var pauseButton: Button
    private lateinit var progress: ProgressBar
    private lateinit var transportProgress: ProgressBar
    private lateinit var transportTime: TextView
    private lateinit var repeatButton: Button
    private lateinit var tempoText: TextView
    private var selectedTempo = ScorePlaybackController.DEFAULT_TEMPO_BPM
    private var repeatEnabled = false
    private var transportSubscription: AutoCloseable? = null
    private var playback: ScorePlaybackController? = null
    private var stateJob: Job? = null
    private var loadJob: Job? = null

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
        val vertical = ScrollView(context).apply {
            isFillViewport = true
            addView(horizontal, android.view.ViewGroup.LayoutParams(-2, -2))
        }
        root.addView(vertical, LinearLayout.LayoutParams(-1, 0, 1f))

        // Persistent transport: rendered immediately, independently of MusicXML parsing.
        val controls = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            setPadding(dp(10), dp(6), dp(10), dp(8))
            setBackgroundColor(Color.rgb(24, 35, 54))
        }
        val transportRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_LTR
        }
        playButton = Button(context).apply {
            text = getString(R.string.musicxml_play)
            isEnabled = false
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
        pauseButton = Button(context).apply {
            visibility = View.GONE
            isEnabled = false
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
            setPadding(dp(8), 0, dp(4), 0)
        }
        transportRow.addView(playButton, LinearLayout.LayoutParams(dp(64), dp(44)))
        transportRow.addView(transportProgress, LinearLayout.LayoutParams(0, dp(6), 1f).apply {
            marginStart = dp(8)
        })
        transportRow.addView(transportTime, LinearLayout.LayoutParams(dp(94), -2))
        controls.addView(transportRow, LinearLayout.LayoutParams(-1, dp(48)))

        val optionsRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_LTR
        }
        repeatButton = Button(context).apply {
            text = "Repeat: Off"
            isAllCaps = false
            setOnClickListener {
                repeatEnabled = !repeatEnabled
                text = if (repeatEnabled) "Repeat: On" else "Repeat: Off"
                playback?.setRepeatEnabled(repeatEnabled)
                CoreTransport.update(CoreTransport.current().copy(repeatEnabled = repeatEnabled))
            }
        }
        val tempoDown = Button(context).apply {
            text = "−"
            setOnClickListener {
                selectedTempo = (selectedTempo - 5).coerceIn(40, 240)
                tempoText.text = "$selectedTempo BPM"
                playback?.setTempoBpm(selectedTempo)
                CoreTransport.update(CoreTransport.current().copy(tempoBpm = selectedTempo))
            }
        }
        tempoText = TextView(context).apply {
            text = "$selectedTempo BPM"
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            minWidth = dp(76)
        }
        val tempoUp = Button(context).apply {
            text = "+"
            setOnClickListener {
                selectedTempo = (selectedTempo + 5).coerceIn(40, 240)
                tempoText.text = "$selectedTempo BPM"
                playback?.setTempoBpm(selectedTempo)
                CoreTransport.update(CoreTransport.current().copy(tempoBpm = selectedTempo))
            }
        }
        optionsRow.addView(repeatButton, LinearLayout.LayoutParams(0, dp(42), 1f))
        optionsRow.addView(tempoDown, LinearLayout.LayoutParams(dp(44), dp(42)))
        optionsRow.addView(tempoText, LinearLayout.LayoutParams(dp(80), dp(42)))
        optionsRow.addView(tempoUp, LinearLayout.LayoutParams(dp(44), dp(42)))
        controls.addView(optionsRow, LinearLayout.LayoutParams(-1, dp(42)))
        root.addView(controls, LinearLayout.LayoutParams(-1, -2))
        return root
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
                progress.visibility = View.GONE
                playButton.isEnabled = plan.events.isNotEmpty()
                detailText.text = getString(
                    R.string.musicxml_ready_summary,
                    plan.notes.size,
                    plan.tracks.size,
                    ScorePlaybackController.DEFAULT_TEMPO_BPM
                )
                if (score.tempoChanges.isEmpty()) {
                    statusText.text = getString(
                        R.string.musicxml_tempo_default,
                        ScorePlaybackController.DEFAULT_TEMPO_BPM
                    )
                } else {
                    statusText.setText(R.string.musicxml_loaded)
                }
                if (score.repeats.isNotEmpty()) {
                    detailText.append("\n")
                    detailText.append(getString(R.string.musicxml_repeat_not_applied))
                }

                playback = ScorePlaybackController(
                    score = score,
                    plan = plan,
                    engineProvider = { AudioEngineHolder.engine },
                    defaultTempoBpm = selectedTempo,
                ).also { it.setRepeatEnabled(repeatEnabled) }
                stateJob = viewLifecycleOwner.lifecycleScope.launch {
                    playback?.state?.collect { state ->
                        scoreView.activeNoteIds = state.activeNoteIds
                        playButton.isEnabled = state.status != ScorePlaybackStatus.PLAYING &&
                            plan.events.isNotEmpty()
                        pauseButton.isEnabled = state.status == ScorePlaybackStatus.PLAYING
                        playButton.text = getString(
                            if (state.status == ScorePlaybackStatus.PLAYING) R.string.musicxml_pause
                            else if (state.status == ScorePlaybackStatus.PAUSED) R.string.musicxml_resume
                            else R.string.musicxml_play
                        )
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
        if (::playButton.isInitialized) {
            playButton.text = getString(
                if (state.isPlaying) R.string.musicxml_pause
                else if (state.isPaused) R.string.musicxml_resume
                else R.string.musicxml_play
            )
            playButton.isEnabled = state.isReady
        }
        if (::repeatButton.isInitialized) {
            repeatEnabled = state.repeatEnabled
            repeatButton.text = if (repeatEnabled) "Repeat: On" else "Repeat: Off"
        }
        if (::tempoText.isInitialized && selectedTempo != state.tempoBpm) {
            selectedTempo = state.tempoBpm
            tempoText.text = "$selectedTempo BPM"
        }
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

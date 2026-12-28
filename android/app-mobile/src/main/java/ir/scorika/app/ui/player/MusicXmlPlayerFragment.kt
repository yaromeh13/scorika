package ir.scorika.app.ui.player

import android.graphics.Color
import android.content.Context
import android.net.Uri
import android.content.res.Configuration
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.color.MaterialColors
import ir.scorika.app.R
import ir.scorika.app.MainActivity
import ir.scorika.app.ui.MoreSheetDialogFragment
import ir.scorika.app.notation.ScoreCanvasView
import ir.scorika.app.notation.TrackBarView
import ir.scorika.app.playback.ScorePlaybackController
import ir.scorika.core.data.song.SongRepository
import ir.scorika.core.data.local.ContentType
import ir.scorika.core.data.local.DatabaseProvider
import ir.scorika.tv.data.local.playback.PlaybackHistoryRepository
import ir.scorika.app.audio.SynthAudioPreferences
import ir.scorika.app.playback.ScorePlaybackStatus
import ir.scorika.core.audio.AudioEngineHolder
import ir.scorika.core.audio.NoOpAudioEngine
import ir.scorika.core.music.parser.MusicXmlImporter
import ir.scorika.core.music.playback.CoreTransport
import ir.scorika.core.music.playback.TransportSnapshot
import ir.scorika.core.music.playback.PlaybackPlanBuilder
import ir.scorika.core.music.playback.PlaybackBar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/** Dedicated native MusicXML score player. Loading a score never starts playback. */
class MusicXmlPlayerFragment : Fragment() {

    private lateinit var scoreView: ScoreCanvasView
    private lateinit var playButton: ImageButton
    private lateinit var progress: ProgressBar
    private lateinit var transportProgress: ProgressBar
    private lateinit var transportTime: TextView
    private lateinit var repeatButton: ImageButton
    private lateinit var tempoText: TextView
    private var headerBackButton: ImageButton? = null
    private var headerSettingsButton: ImageButton? = null
    private lateinit var trackBarView: TrackBarView
    private lateinit var trackBarBody: ScrollView
    private lateinit var scoreScrollBody: ScrollView
    private lateinit var scoreHorizontalScroll: HorizontalScrollView
    private lateinit var trackBarToggle: TextView
    private var trackBarExpanded = false
    private var followPlayback = true
    private var lastAutoScrollX: Float? = null
    private var lastTransportQuarter: Double? = null
    private var lastTransportCursorX: Float? = null
    private var selectedTempo = ScorePlaybackController.DEFAULT_TEMPO_BPM
    private var autoPlayWhenScoreLoads = false
    private var repeatEnabled = false
    private var sustainEnabled = false
    private var playableBars: List<PlaybackBar> = emptyList()
    private var transportMeasureOverlay: View? = null
    private var showMeasureLines = false
    private val synthPreferences by lazy {
        requireContext().applicationContext.getSharedPreferences("synth_audio_settings", android.content.Context.MODE_PRIVATE)
    }
    private val synthPreferencesListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == "show_measure_lines") updateMeasureLineVisibility()
        if (key == "show_track_bar_measure_numbers") updateTrackBarMeasureNumberVisibility()
    }
    private var transportSubscription: AutoCloseable? = null
    private var playback: ScorePlaybackController? = null
    private var stateJob: Job? = null
    private var loadJob: Job? = null
    private var songHistoryRecorded = false

    override fun onStart() {
        super.onStart()
        synthPreferences.registerOnSharedPreferenceChangeListener(synthPreferencesListener)
        updateMeasureLineVisibility()
    }

    override fun onStop() {
        synthPreferences.unregisterOnSharedPreferenceChangeListener(synthPreferencesListener)
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.setSynthSettingsShortcutVisible(true)
    }

    override fun onPause() {
        (activity as? MainActivity)?.setSynthSettingsShortcutVisible(false)
        super.onPause()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        parentFragmentManager.setFragmentResultListener(
            MoreSheetDialogFragment.RESULT_TRACK_INSTRUMENT,
            this
        ) { _, result ->
            val trackId = result.getString(MoreSheetDialogFragment.RESULT_TRACK_ID) ?: return@setFragmentResultListener
            val program = result.getInt(MoreSheetDialogFragment.RESULT_TRACK_PROGRAM)
            playback?.setTrackInstrument(trackId, program)
            if (::trackBarView.isInitialized) trackBarView.updateTrackProgram(trackId, program)
        }
    }

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: android.view.ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val context = requireContext()
        showMeasureLines = SynthAudioPreferences.getShowMeasureLines(context)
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
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        val back = ImageButton(context).apply {
            setImageResource(R.drawable.ic_back_chevron)
            setBackgroundColor(Color.TRANSPARENT)
            contentDescription = getString(R.string.back)
            setPadding(dp(8), dp(8), dp(8), dp(8))
            setOnClickListener { parentFragmentManager.popBackStack() }
        }.also { button ->
            headerBackButton = button
            button.visibility = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) View.GONE else View.VISIBLE
        }
        header.addView(back, LinearLayout.LayoutParams(dp(40), dp(40)))
        header.addView(TextView(context).apply {
            text = requireArguments().getString(ARG_TITLE).orEmpty()
            textSize = 18f
            setTextColor(0xFFEEEEEE.toInt())
            maxLines = 1
            gravity = Gravity.CENTER
            textAlignment = View.TEXT_ALIGNMENT_CENTER
        }, LinearLayout.LayoutParams(0, -2, 1f))
        val settings = ImageButton(context).apply {
            setImageResource(ir.scorika.core.R.drawable.ic_general)
            imageTintList = android.content.res.ColorStateList.valueOf(0xFFF1F1F4.toInt())
            setBackgroundColor(Color.TRANSPARENT)
            contentDescription = getString(R.string.instrument_select)
            setPadding(dp(8), dp(8), dp(8), dp(8))
            setOnClickListener {
                showInstrumentOptions()
            }
        }.also { button ->
            headerSettingsButton = button
            button.visibility = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) View.GONE else View.VISIBLE
        }
        header.addView(settings, LinearLayout.LayoutParams(dp(40), dp(40)))
        root.addView(header, LinearLayout.LayoutParams(-1, -2))

        progress = ProgressBar(context).apply { isIndeterminate = true }
        root.addView(progress, LinearLayout.LayoutParams(-2, -2).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            topMargin = dp(12)
            bottomMargin = dp(12)
        })

        scoreView = ScoreCanvasView(context).apply {
            setBackgroundColor(Color.WHITE)
            onNoteSeek = { quarter ->
                // The HorizontalScrollView also sees the initial touch. Re-enable
                // follow mode here so a note tap can move the score to its target.
                followPlayback = true
                lastAutoScrollX = null
                lastTransportQuarter = null
                playback?.seekToQuarter(quarter)
            }
        }
        followPlayback = true
        lastAutoScrollX = null
        lastTransportQuarter = null
        scoreHorizontalScroll = object : HorizontalScrollView(context) {
            override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    // A deliberate touch/drag takes control from playback-follow.
                    followPlayback = false
                    lastAutoScrollX = null
                    lastTransportCursorX = null
                }
                return super.onInterceptTouchEvent(event)
            }
        }.apply {
            isFillViewport = false
            addView(scoreView, android.view.ViewGroup.LayoutParams(-2, -2))
        }
        scoreScrollBody = ScrollView(context).apply {
            isFillViewport = true
            addView(scoreHorizontalScroll, android.view.ViewGroup.LayoutParams(-2, -2))
        }
        // Score and track-bar occupy the same layer, matching the web app's staff/track switch.
        val scoreLayer = android.widget.FrameLayout(context)
        scoreLayer.addView(scoreScrollBody, android.widget.FrameLayout.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.MATCH_PARENT
        ))

        trackBarToggle = TextView(context).apply {
            text = getString(R.string.musicxml_track_bar)
            textSize = 13f
            gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL
            setTextColor(Color.WHITE)
            setPadding(dp(12), 0, dp(12), 0)
            setBackgroundColor(Color.rgb(35, 35, 35))
            visibility = View.GONE
            setOnClickListener {
                trackBarExpanded = !trackBarExpanded
                trackBarBody.visibility = if (trackBarExpanded) View.VISIBLE else View.GONE
                scoreScrollBody.visibility = if (trackBarExpanded) View.GONE else View.VISIBLE
                trackBarToggle.text = getString(
                    if (trackBarExpanded) R.string.musicxml_score else R.string.musicxml_track_bar
                )
            }
        }
        root.addView(trackBarToggle, LinearLayout.LayoutParams(-1, dp(32)))

        trackBarView = TrackBarView(context).apply {
            setShowMeasureNumbers(SynthAudioPreferences.getShowTrackBarMeasureNumbers(context))
        }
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
            setPadding(dp(4), 0, dp(4), 0)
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
                    showToast(R.string.musicxml_audio_unavailable)
                } else {
                    val current = playback
                    if (current != null) {
                        if (CoreTransport.current().isPlaying) {
                            current.pause()
                            showToast(R.string.musicxml_pause)
                        } else {
                            followPlayback = true
                            lastAutoScrollX = null
                            lastTransportCursorX = null
                            if (current.play()) {
                                showToast(R.string.musicxml_play)
                            } else {
                                showToast(R.string.musicxml_load_failed)
                            }
                        }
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
        tempoText = TextView(context).apply {
            text = "$selectedTempo BPM"
            textDirection = View.TEXT_DIRECTION_LTR
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            minWidth = dp(34)
            visibility = repeatButton.visibility
            isClickable = true
            isFocusable = true
            setOnClickListener { showTempoOptions() }
        }
        val progressBackground = android.graphics.drawable.GradientDrawable().apply {
            setColor(0x55777777)
            cornerRadius = 0f
        }
        val progressFill = android.graphics.drawable.GradientDrawable().apply {
            setColor(Color.rgb(55, 145, 255))
            cornerRadius = 0f
        }
        transportProgress = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 1000
            progress = 0
            minHeight = 0
            progressDrawable = android.graphics.drawable.LayerDrawable(arrayOf(
                progressBackground,
                android.graphics.drawable.ClipDrawable(
                    progressFill, Gravity.LEFT, android.graphics.drawable.ClipDrawable.HORIZONTAL
                )
            )).apply {
                setId(0, android.R.id.background)
                setId(1, android.R.id.progress)
            }
        }
        transportTime = TextView(context).apply {
            text = "00:00 / 00:00"
            textDirection = View.TEXT_DIRECTION_LTR
            textSize = 11f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL or Gravity.RIGHT
            setPadding(0, 0, dp(8), 0)
            setShadowLayer(dp(2).toFloat(), 0f, 0f, Color.BLACK)
        }
        val progressPanel = android.widget.FrameLayout(context).apply {
            addView(transportProgress, android.widget.FrameLayout.LayoutParams(
                -1, -1
            ))
            val measureOverlay = object : View(context) {
                private val dividerPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0x88777777.toInt()
                    strokeWidth = dp(1).toFloat()
                }

                override fun onDraw(canvas: android.graphics.Canvas) {
                    super.onDraw(canvas)
                    if (!showMeasureLines) return
                    val count = playableBars.size
                    if (count < 2 || width <= 0) return
                    for (index in 1 until count) {
                        val x = width * index.toFloat() / count
                        canvas.drawLine(x, 0f, x, height.toFloat(), dividerPaint)
                    }
                }
            }.apply {
                isClickable = true
                contentDescription = "Seek by measure"
                setOnTouchListener { view, event ->
                    when (event.action) {
                        MotionEvent.ACTION_DOWN -> true
                        MotionEvent.ACTION_UP -> {
                            val bars = playableBars
                            if (bars.isNotEmpty() && view.width > 0) {
                                val fraction = (event.x / view.width).coerceIn(0f, 0.999999f)
                                val index = (fraction * bars.size).toInt().coerceIn(0, bars.lastIndex)
                                playback?.seekToQuarter(bars[index].startQuarter)
                            }
                            view.performClick()
                            true
                        }
                        MotionEvent.ACTION_CANCEL -> true
                        else -> true
                    }
                }
            }
            transportMeasureOverlay = measureOverlay
            measureOverlay.visibility = View.VISIBLE
            addView(measureOverlay, android.widget.FrameLayout.LayoutParams(-1, -1))
            addView(transportTime, android.widget.FrameLayout.LayoutParams(
                -1, -1
            ))
        }

        controls.addView(playButton, LinearLayout.LayoutParams(dp(44), -1))
        controls.addView(progressPanel, LinearLayout.LayoutParams(0, -1, 1f).apply {
            marginStart = dp(4)
            marginEnd = dp(4)
        })
        controls.addView(tempoText, LinearLayout.LayoutParams(dp(68), -1))
        controls.addView(repeatButton, LinearLayout.LayoutParams(dp(44), -1))
        root.addView(controls, LinearLayout.LayoutParams(-1, dp(44)))
        updateTransportOrientation(resources.configuration.orientation)
        return root
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateTransportOrientation(newConfig.orientation)
        val headerVisibility = if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) View.GONE else View.VISIBLE
        headerBackButton?.visibility = headerVisibility
        headerSettingsButton?.visibility = headerVisibility
        if (::trackBarView.isInitialized) {
            trackBarView.updateLayoutForOrientation(newConfig.orientation)
        }
    }

    private fun updateTransportOrientation(orientation: Int) {
        if (!::repeatButton.isInitialized || !::tempoText.isInitialized) return
        val showAdvancedControls = orientation == Configuration.ORIENTATION_LANDSCAPE
        val visibility = if (showAdvancedControls) View.VISIBLE else View.GONE
        repeatButton.visibility = visibility
        tempoText.visibility = visibility
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sustainEnabled = false
        (activity as? MainActivity)?.setSustainShortcutEnabled(false)
        autoPlayWhenScoreLoads = requireArguments().getBoolean(ARG_AUTO_PLAY, false)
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
        sustainEnabled = false
        (activity as? MainActivity)?.setSustainShortcutEnabled(false)
        CoreTransport.update(TransportSnapshot())
        super.onDestroyView()
    }

    private fun loadScore() {
        val asset = requireArguments().getString(ARG_ASSET).orEmpty()
        val songId = requireArguments().getString(ARG_SONG_ID).orEmpty()
        if (asset.isBlank() && songId.isBlank()) {
            progress.visibility = View.GONE
            playButton.isEnabled = false
            trackBarToggle.visibility = View.GONE
            return
        }

        val appContext = requireContext().applicationContext
        loadJob = viewLifecycleOwner.lifecycleScope.launch {
            try {
                val score = withContext(Dispatchers.IO) {
                    if (songId.isNotBlank()) {
                        // getSong refreshes stale full metadata when online and falls back
                        // to the last full Room record when offline.
                        val song = SongRepository().getSong(songId)
                        val sources = song.xmlSources
                        if (sources.isEmpty()) {
                            throw IllegalStateException("Song has no MusicXML sources")
                        }
                        // Prepare every source before parsing the first one. This keeps
                        // later source selection offline-ready and never trusts Room alone.
                        val localFiles = downloadSongXmlSources(appContext, songId, sources)
                        val first = localFiles.firstOrNull()
                            ?: throw IllegalStateException("Song MusicXML source unavailable")
                        first.inputStream().use { input ->
                            MusicXmlImporter().import(input, sources.first().substringAfterLast('/'))
                        }
                    } else {
                        appContext.assets.open(asset).use { input ->
                            MusicXmlImporter().import(input, asset.substringAfterLast('/'))
                        }
                    }
                }
                val plan = PlaybackPlanBuilder.build(score)
                // A Song becomes Recently Played only after its MusicXML has loaded
                // and a playback plan can be built successfully. History is local
                // metadata; a history write must never block score access.
                if (songId.isNotBlank() && !songHistoryRecorded) {
                    val mediaId = songId.toLongOrNull()
                    if (mediaId != null) {
                        try {
                            withContext(Dispatchers.IO) {
                                PlaybackHistoryRepository(
                                    DatabaseProvider.database().playbackHistoryDao()
                                ).record(
                                    mediaId = mediaId,
                                    type = ContentType.SONG.value,
                                    userId = 0
                                )
                            }
                            songHistoryRecorded = true
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            // Keep the successfully loaded score usable if history storage fails.
                        }
                    }
                }
                scoreView.score = score
                playableBars = plan.playableBars
                scoreView.playbackBars = playableBars
                transportMeasureOverlay?.invalidate()
                trackBarView.setContent(plan.tracks, playableBars)
                updateTrackBarMeasureNumberVisibility()
                trackBarToggle.visibility = View.VISIBLE
                trackBarBody.visibility = if (trackBarExpanded) View.VISIBLE else View.GONE
                scoreScrollBody.visibility = if (trackBarExpanded) View.GONE else View.VISIBLE
                progress.visibility = View.GONE
                playButton.isEnabled = plan.events.isNotEmpty()
                playback = ScorePlaybackController(
                    score = score,
                    plan = plan,
                    engineProvider = { AudioEngineHolder.engine },
                    defaultTempoBpm = ScorePlaybackController.DEFAULT_TEMPO_BPM,
                ).also { controller ->
                    // Each score starts at its own MusicXML tempo (or the app default).
                    selectedTempo = controller.tempoBpmAt(0.0)
                    tempoText.text = "$selectedTempo BPM"
                    controller.setRepeatEnabled(repeatEnabled)
                }
                stateJob = viewLifecycleOwner.lifecycleScope.launch {
                    var previousStatus = ScorePlaybackStatus.READY
                    playback?.state?.collect { state ->
                        scoreView.activeNoteIds = state.activeNoteIds.map { it.substringBefore("@play:") }.toSet()
                        playButton.isEnabled = plan.events.isNotEmpty()
                        if (state.status == ScorePlaybackStatus.COMPLETED &&
                            previousStatus != ScorePlaybackStatus.COMPLETED
                        ) {
                            showToast(R.string.musicxml_completed)
                        }
                        previousStatus = state.status
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Throwable) {
                progress.visibility = View.GONE
                playButton.isEnabled = false
                showToast(R.string.musicxml_load_failed)
            }
        }
    }

    /**
     * Revalidates every source on Player entry. ETag/Last-Modified allow a cheap
     * conditional request; without validators the file is downloaded again so a
     * same-name server replacement cannot silently remain stale.
     */
    private fun downloadSongXmlSources(
        context: Context,
        songId: String,
        filenames: List<String>
    ): List<File> {
        // APK assets/source is read-only. Keep downloaded scores in its writable,
        // app-private counterpart so all MusicXML files share the same source folder.
        val songDirectory = File(context.filesDir, "source")
        if (!songDirectory.exists() && !songDirectory.mkdirs()) {
            throw IllegalStateException("Cannot create MusicXML source directory")
        }
        val safeSongId = Uri.encode(songId)
        val preferences = context.getSharedPreferences("song_xml_cache", Context.MODE_PRIVATE)

        return filenames.distinct().map { rawName ->
            val filename = rawName.trim()
            require(
                filename.isNotEmpty() &&
                    filename != "." &&
                    filename != ".." &&
                    !filename.contains('/') &&
                    !filename.contains('\\')
            ) { "Invalid MusicXML filename" }

            val target = File(songDirectory, "${safeSongId}_$filename")
            require(target.canonicalFile.parentFile == songDirectory.canonicalFile) {
                "Invalid MusicXML storage path"
            }

            // Preserve offline files created by the previous per-Song cache layout.
            val legacyDirectory = File(File(context.filesDir, "songs"), safeSongId)
            val legacyFile = File(legacyDirectory, filename)
            if (!target.isFile && legacyFile.isFile && legacyFile.length() > 0L &&
                legacyFile.canonicalFile.parentFile == legacyDirectory.canonicalFile
            ) {
                val legacyCopy = File(songDirectory, ".${target.name}.legacy.part")
                try {
                    legacyFile.copyTo(legacyCopy, overwrite = true)
                    if (!legacyCopy.renameTo(target)) {
                        throw IllegalStateException("Cannot migrate cached MusicXML file")
                    }
                } finally {
                    if (legacyCopy.exists()) legacyCopy.delete()
                }
            }

            val key = Uri.encode("$songId:$filename")
            val etagKey = "etag:$key"
            val modifiedKey = "modified:$key"
            val etag = preferences.getString(etagKey, null)
            val lastModified = preferences.getLong(modifiedKey, 0L)

            try {
                val url = URL("https://scorika.ir/audio/${Uri.encode(filename)}")
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 15000
                    readTimeout = 30000
                    useCaches = false
                    if (target.isFile && etag != null) setRequestProperty("If-None-Match", etag)
                    if (target.isFile && lastModified > 0L) {
                        setIfModifiedSince(lastModified)
                    }
                }
                try {
                    val status = connection.responseCode
                    if (status == HttpURLConnection.HTTP_NOT_MODIFIED && target.isFile && target.length() > 0L) {
                        return@map target
                    }
                    if (status !in 200..299) {
                        throw IllegalStateException("MusicXML download failed: HTTP $status")
                    }

                    val temporary = File(songDirectory, ".${target.name}.part")
                    val backup = File(songDirectory, ".${target.name}.bak")
                    try {
                        connection.inputStream.use { input ->
                            FileOutputStream(temporary).use { output -> input.copyTo(output) }
                        }
                        if (!temporary.isFile || temporary.length() <= 0L) {
                            throw IllegalStateException("Downloaded MusicXML file is empty")
                        }
                        // Replace only after the complete response has been written.
                        // Keep the previous offline copy until the new file is in place.
                        if (backup.exists() && !backup.delete()) {
                            throw IllegalStateException("Cannot clear old MusicXML backup")
                        }
                        val hadTarget = target.exists()
                        if (hadTarget && !target.renameTo(backup)) {
                            throw IllegalStateException("Cannot back up cached MusicXML file")
                        }
                        if (!temporary.renameTo(target)) {
                            if (hadTarget) backup.renameTo(target)
                            throw IllegalStateException("Cannot install downloaded MusicXML file")
                        }
                        if (backup.exists()) backup.delete()
                        val responseEtag = connection.getHeaderField("ETag")
                        if (responseEtag.isNullOrBlank()) preferences.edit().remove(etagKey).apply()
                        else preferences.edit().putString(etagKey, responseEtag).apply()
                        val responseModified = connection.getHeaderFieldDate("Last-Modified", 0L)
                        if (responseModified > 0L) {
                            preferences.edit().putLong(modifiedKey, responseModified).apply()
                        } else {
                            preferences.edit().remove(modifiedKey).apply()
                        }
                    } finally {
                        if (temporary.exists()) temporary.delete()
                        if (backup.exists() && !target.exists()) backup.renameTo(target)
                        if (backup.exists() && target.exists()) backup.delete()
                    }
                } finally {
                    connection.disconnect()
                }
                target
            } catch (failure: Exception) {
                // A failed refresh must not destroy a previously completed offline copy.
                if (target.isFile && target.length() > 0L) target else throw failure
            }
        }
    }

    private fun updateMeasureLineVisibility() {
        showMeasureLines = SynthAudioPreferences.getShowMeasureLines(requireContext())
        transportMeasureOverlay?.invalidate()
    }

    /**
     * Runtime switch for Track Bar measure labels.
     * Can be called from Android Studio's debugger and later wired to a UI control.
     */
    fun setTrackBarMeasureNumbersEnabled(enabled: Boolean) {
        SynthAudioPreferences.setShowTrackBarMeasureNumbers(requireContext(), enabled)
        updateTrackBarMeasureNumberVisibility()
    }

    private fun updateTrackBarMeasureNumberVisibility() {
        if (::trackBarView.isInitialized) {
            trackBarView.setShowMeasureNumbers(
                SynthAudioPreferences.getShowTrackBarMeasureNumbers(requireContext())
            )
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
        if (::scoreView.isInitialized) {
            scoreView.playbackPositionQuarter = state.positionQuarter
            val previousQuarter = lastTransportQuarter
            val isSeek = previousQuarter != null &&
                kotlin.math.abs(state.positionQuarter - previousQuarter) > 0.5
            lastTransportQuarter = state.positionQuarter

            if (followPlayback && (state.isPlaying || isSeek) &&
                ::scoreHorizontalScroll.isInitialized
            ) {
                val scroll = scoreHorizontalScroll
                val cursorX = scoreView.xForQuarter(state.positionQuarter)
                if (cursorX != null && scroll.width > 0 && scroll.visibility == View.VISIBLE) {
                    val previousCursorX = lastTransportCursorX
                    val movedBackward = previousCursorX != null &&
                        cursorX < previousCursorX - 1f
                    lastTransportCursorX = cursorX

                    val density = resources.displayMetrics.density
                    val cursorPixels = cursorX * density
                    val viewportWidth = scroll.width.toFloat()
                    val visibleLeft = scroll.scrollX.toFloat()
                    val outsideSafeArea = cursorPixels < visibleLeft + viewportWidth * 0.12f ||
                        cursorPixels > visibleLeft + viewportWidth * 0.72f
                    val previousAutoPixels = lastAutoScrollX?.times(density)
                    val movedEnough = previousAutoPixels == null || isSeek || movedBackward ||
                        kotlin.math.abs(cursorPixels - previousAutoPixels) > viewportWidth * 0.45f
                    if (outsideSafeArea && movedEnough) {
                        val target = (cursorPixels - viewportWidth * 0.65f)
                            .toInt()
                            .coerceIn(0, (scoreView.width - scroll.width).coerceAtLeast(0))
                        scroll.smoothScrollTo(target, scroll.scrollY)
                        lastAutoScrollX = cursorX
                    }
                }
            } else if (!state.isPlaying && !isSeek) {
                lastTransportCursorX = null
            }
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

    private fun showTempoOptions() {
        val context = requireContext()
        val density = resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        val value = TextView(context).apply {
            text = "$selectedTempo BPM"
            textDirection = View.TEXT_DIRECTION_LTR
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            minWidth = dp(104)
        }
        fun changeTempo(delta: Int) {
            selectedTempo = (selectedTempo + delta).coerceIn(40, 240)
            value.text = "$selectedTempo BPM"
            tempoText.text = "$selectedTempo BPM"
            playback?.setTempoBpm(selectedTempo)
            CoreTransport.update(CoreTransport.current().copy(tempoBpm = selectedTempo))
        }
        val minus = Button(context).apply {
            text = "−"
            minWidth = dp(48)
            isAllCaps = false
            setOnClickListener { changeTempo(-5) }
        }
        val plus = Button(context).apply {
            text = "+"
            minWidth = dp(48)
            isAllCaps = false
            setOnClickListener { changeTempo(5) }
        }
        val content = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(12), dp(20), dp(20))
            addView(minus, LinearLayout.LayoutParams(dp(56), dp(48)))
            addView(value, LinearLayout.LayoutParams(0, dp(48), 1f))
            addView(plus, LinearLayout.LayoutParams(dp(56), dp(48)))
        }
        ir.scorika.app.ui.PlayerOptionsPanel.show(
            requireActivity(),
            getString(R.string.musicxml_tempo_settings),
            content
        )
    }

    fun toggleSustain() {
        val controller = playback ?: return
        val enabled = !sustainEnabled
        if (!controller.setSustainEnabled(enabled)) return
        sustainEnabled = enabled
        (activity as? MainActivity)?.setSustainShortcutEnabled(enabled)
    }

    fun showInstrumentOptions() {
        val selected = if (::trackBarView.isInitialized) {
            trackBarView.selectedTrackInstrument()
        } else {
            null
        }
        MoreSheetDialogFragment.showInstrumentOptions(
            parentFragmentManager,
            selected?.first,
            selected?.second ?: 0
        )
    }

    private fun showTrackInstrumentChooser(trackId: String, selectedProgram: Int) {
        MoreSheetDialogFragment.showTrackInstrumentPicker(
            parentFragmentManager,
            trackId,
            selectedProgram
        )
    }

    private fun showToast(messageRes: Int) {
        Toast.makeText(requireContext(), getString(messageRes), Toast.LENGTH_SHORT).show()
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
        private const val ARG_SONG_ID = "musicxml_song_id"
        private const val ARG_AUTO_PLAY = "musicxml_auto_play"

        fun newInstance(assetPath: String, title: String) = MusicXmlPlayerFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_ASSET, assetPath)
                putString(ARG_TITLE, title)
            }
        }

        /** Route-only catalog entry. The ID and auto-play choice are retained for later XML loading. */
        fun newSongInstance(songId: String, title: String, autoPlay: Boolean) = MusicXmlPlayerFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_SONG_ID, songId)
                putString(ARG_TITLE, title)
                putBoolean(ARG_AUTO_PLAY, autoPlay)
            }
        }
    }
}

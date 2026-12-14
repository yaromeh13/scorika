package ir.scorika.app.ui.player

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import ir.scorika.app.R
import java.util.Locale

/** Immersive landscape playback for manually curated Home advertisements. */
class AdvertisePlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var playPauseOverlay: ImageButton
    private lateinit var progress: ProgressBar
    private lateinit var time: TextView
    private lateinit var seekPreview: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var hidePlayPauseTask: Runnable? = null
    private var seekGestureActive = false
    private var seekGestureMoved = false
    private var seekGestureStartX = 0f
    private var seekGestureStartPosition = 0L
    private var seekGestureTargetPosition = 0L
    private val seekTouchSlop by lazy { ViewConfiguration.get(this).scaledTouchSlop }

    private val progressTask = object : Runnable {
        override fun run() {
            updatePlaybackChrome()
            handler.postDelayed(this, PROGRESS_UPDATE_MS)
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            updatePlayPauseIcon()
            if (isPlaying) schedulePlayPauseHide()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            updatePlaybackChrome()
            updatePlayPauseIcon()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            )

        val videoUrl = intent.getStringExtra(EXTRA_VIDEO_URL).orEmpty()
        if (videoUrl.isBlank()) {
            finish()
            return
        }

        setContentView(R.layout.activity_advertise_player)
        playerView = findViewById(R.id.advertisePlayerView)
        playPauseOverlay = findViewById(R.id.advertisePlayPause)
        progress = findViewById(R.id.advertisePlaybackProgress)
        time = findViewById(R.id.advertisePlaybackTime)
        seekPreview = findViewById(R.id.advertiseSeekPreview)

        playerView.useController = false
        playerView.setOnClickListener { togglePlaybackFromVideoTap() }
        playerView.setOnTouchListener { _, event -> handleSeekTouch(event) }
        playPauseOverlay.setOnClickListener { togglePlaybackFromVideoTap() }
        findViewById<ImageButton>(R.id.advertiseBack).setOnClickListener { finish() }

        val buyUrl = intent.getStringExtra(EXTRA_BUY_URL).orEmpty()
        findViewById<TextView>(R.id.advertiseBuyButton).apply {
            visibility = if (buyUrl.isNotBlank()) View.VISIBLE else View.GONE
            setOnClickListener {
                if (buyUrl.isNotBlank()) {
                    runCatching {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(buyUrl)))
                    }
                }
            }
        }

        player = ExoPlayer.Builder(this).build().also { exoPlayer ->
            exoPlayer.addListener(playerListener)
            playerView.player = exoPlayer
            exoPlayer.setMediaItem(MediaItem.fromUri(videoUrl))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
        updatePlaybackChrome()
        updatePlayPauseIcon()
    }

    /**
     * Horizontal drag seeking sampled from Hamrahang's VideoDetailFragment.
     * A full player-surface width represents +/- 60 seconds from the touch-down position.
     */
    private fun handleSeekTouch(event: MotionEvent): Boolean {
        val current = player ?: return false
        val duration = current.duration
        if (duration <= 0L || duration == androidx.media3.common.C.TIME_UNSET) return false

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                seekGestureActive = true
                seekGestureMoved = false
                seekGestureStartX = event.x
                seekGestureStartPosition = current.currentPosition.coerceIn(0L, duration)
                seekGestureTargetPosition = seekGestureStartPosition
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (!seekGestureActive) return false
                val deltaX = event.x - seekGestureStartX
                if (!seekGestureMoved && kotlin.math.abs(deltaX) > seekTouchSlop) {
                    seekGestureMoved = true
                }
                if (seekGestureMoved) {
                    val surfaceWidth = playerView.width.coerceAtLeast(1)
                    val deltaMs = (
                        deltaX / surfaceWidth.toFloat() * SEEK_RANGE_MS
                    ).toLong()
                    seekGestureTargetPosition =
                        (seekGestureStartPosition + deltaMs).coerceIn(0L, duration)
                    seekPreview.text = formatSeekPreview(seekGestureTargetPosition, duration)
                    seekPreview.visibility = View.VISIBLE
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                if (!seekGestureActive) return false
                if (seekGestureMoved) {
                    current.seekTo(seekGestureTargetPosition)
                } else {
                    // The touch was a tap rather than a drag; preserve the existing
                    // tap-to-toggle playback behavior because the gesture consumed DOWN.
                    togglePlaybackFromVideoTap()
                }
                finishSeekGesture()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                if (seekGestureActive) finishSeekGesture()
                return true
            }
        }
        return seekGestureActive
    }

    private fun finishSeekGesture() {
        seekGestureActive = false
        seekGestureMoved = false
        seekPreview.visibility = View.GONE
    }

    private fun formatSeekPreview(positionMs: Long, durationMs: Long): String {
        val totalSeconds = positionMs.coerceAtLeast(0L) / 1000L
        return if (durationMs >= ONE_HOUR_MS) {
            val hours = totalSeconds / 3600L
            val minutes = (totalSeconds % 3600L) / 60L
            val seconds = totalSeconds % 60L
            "%02d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            formatTime(positionMs)
        }
    }

    private fun togglePlaybackFromVideoTap() {
        val current = player ?: return
        if (current.isPlaying) current.pause() else current.play()
        showPlayPauseOverlay()
        if (current.isPlaying) schedulePlayPauseHide()
    }

    private fun updatePlayPauseIcon() {
        val current = player ?: return
        playPauseOverlay.setImageResource(
            if (current.isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        )
    }

    private fun showPlayPauseOverlay() {
        hidePlayPauseTask?.let(handler::removeCallbacks)
        playPauseOverlay.visibility = View.VISIBLE
    }

    private fun schedulePlayPauseHide() {
        hidePlayPauseTask?.let(handler::removeCallbacks)
        val task = Runnable {
            if (player?.isPlaying == true) playPauseOverlay.visibility = View.GONE
        }
        hidePlayPauseTask = task
        handler.postDelayed(task, PLAY_PAUSE_OVERLAY_MS)
    }

    private fun updatePlaybackChrome() {
        val current = player ?: return
        val duration = current.duration.takeIf { it > 0L } ?: 0L
        val position = current.currentPosition.coerceAtLeast(0L).coerceAtMost(duration)
        progress.progress = if (duration > 0L) {
            ((position * 1000L) / duration).toInt().coerceIn(0, 1000)
        } else {
            0
        }
        val includeHours = duration >= ONE_HOUR_MS
        time.text = "${formatPlaybackTime(position, includeHours)}/${formatPlaybackTime(duration, includeHours)}"
    }

    // Same time formatting used by Hamrahang VideoDetailFragment.
    private fun formatPlaybackTime(timeMs: Long, includeHours: Boolean): String {
        val totalSeconds = timeMs.coerceAtLeast(0L) / 1000L
        val seconds = totalSeconds % 60L
        return if (includeHours) {
            val hours = totalSeconds / 3600L
            val minutes = (totalSeconds % 3600L) / 60L
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            val minutes = totalSeconds / 60L
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    override fun onStart() {
        super.onStart()
        player?.play()
        handler.removeCallbacks(progressTask)
        handler.post(progressTask)
    }

    override fun onStop() {
        handler.removeCallbacks(progressTask)
        player?.pause()
        super.onStop()
    }

    override fun onDestroy() {
        hidePlayPauseTask?.let(handler::removeCallbacks)
        player?.removeListener(playerListener)
        player?.release()
        player = null
        if (::playerView.isInitialized) playerView.player = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_VIDEO_URL = "advertise_video_url"
        const val EXTRA_BUY_URL = "advertise_buy_url"
        private const val PROGRESS_UPDATE_MS = 250L
        private const val PLAY_PAUSE_OVERLAY_MS = 900L
        private const val SEEK_RANGE_MS = 60_000L
        private const val ONE_HOUR_MS = 60L * 60L * 1000L
    }
}

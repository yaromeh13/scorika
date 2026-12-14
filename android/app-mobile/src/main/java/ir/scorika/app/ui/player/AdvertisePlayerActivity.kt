package ir.scorika.app.ui.player

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import ir.scorika.app.R

/** Immersive landscape playback for manually curated Home advertisements. */
class AdvertisePlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var playPauseOverlay: ImageButton
    private lateinit var progress: ProgressBar
    private lateinit var time: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var hidePlayPauseTask: Runnable? = null

    private val progressTask = object : Runnable {
        override fun run() {
            updatePlaybackChrome()
            handler.postDelayed(this, PROGRESS_UPDATE_MS)
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            updatePlayPauseIcon()
            if (!isPlaying) showPlayPauseOverlay()
            else schedulePlayPauseHide()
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

        playerView.useController = false
        playerView.setOnClickListener { togglePlaybackFromVideoTap() }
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
        val remaining = (duration - position).coerceAtLeast(0L)
        time.text = "${formatTime(position)} / -${formatTime(remaining)}"
    }

    private fun formatTime(milliseconds: Long): String {
        val totalSeconds = milliseconds / 1000L
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return "%d:%02d".format(minutes, seconds)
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
    }
}

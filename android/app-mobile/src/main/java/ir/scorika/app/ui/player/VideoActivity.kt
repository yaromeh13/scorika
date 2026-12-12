package ir.scorika.app.ui.player

import android.content.ComponentName
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import ir.scorika.app.MainActivity
import ir.scorika.app.R
import ir.scorika.app.databinding.ActivityVideoBinding
import ir.scorika.app.playback.MobilePlaybackService
import java.util.concurrent.Executor

/** Full-screen video surface controlled through the mobile MediaSession. */
class VideoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVideoBinding
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private val directExecutor = Executor { command -> command.run() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVideoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding.videoBack.setOnClickListener { finish() }
        binding.videoMenu.setOnClickListener { binding.playerView.showController() }
        binding.videoSearch.setOnClickListener { openMainTab(R.id.nav_search) }
        binding.videoSettings.setOnClickListener { openMainTab(R.id.nav_settings) }
        applyOrientationLayout()
    }

    private fun applyOrientationLayout() {
        val landscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        binding.root.orientation =
            if (landscape) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        binding.videoSidebar.visibility = if (landscape) View.VISIBLE else View.GONE
        binding.videoSidebar.layoutParams = if (landscape) {
            LinearLayout.LayoutParams(
                (64 * resources.displayMetrics.density).toInt(),
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        } else {
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0)
        }
        binding.playerView.layoutParams = if (landscape) {
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        } else {
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        WindowInsetsControllerCompat(window, binding.root).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (landscape) hide(WindowInsetsCompat.Type.systemBars())
            else show(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun openMainTab(tabId: Int) {
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(MainActivity.EXTRA_OPEN_TAB, tabId)
            }
        )
        finish()
    }

    override fun onStart() {
        super.onStart()
        val token = SessionToken(this, ComponentName(this, MobilePlaybackService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()
        controllerFuture = future
        future.addListener({
            if (controllerFuture === future) {
                runCatching { future.get() }.onSuccess { controller ->
                    mediaController = controller
                    binding.playerView.player = controller
                }
            }
        }, directExecutor)
        binding.playerView.keepScreenOn = true
    }

    override fun onStop() {
        val returningToInline = intent.getBooleanExtra(EXTRA_RETURN_TO_INLINE, false)
        if (!isChangingConfigurations && !(returningToInline && isFinishing)) {
            mediaController?.pause()
        }
        binding.playerView.player = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
        super.onStop()
    }

    companion object {
        const val EXTRA_RETURN_TO_INLINE = "return_to_inline"
    }
}

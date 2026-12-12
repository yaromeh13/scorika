package ir.scorika.app

import ir.scorika.app.R

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.ViewConfiguration
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.bumptech.glide.Glide
import com.google.android.material.color.MaterialColors
import com.google.common.util.concurrent.ListenableFuture
import ir.scorika.app.databinding.ActivityMainBinding
import ir.scorika.app.playback.MobilePlaybackService
import ir.scorika.app.ui.PlaceholderFragments
import ir.scorika.app.ui.SettingsFragment
import ir.scorika.app.ui.LoginFragment
import ir.scorika.app.ui.device.DeviceLibraryFragment
import ir.scorika.app.ui.songs.SongsFragment
import ir.scorika.app.ui.player.MusicXmlPlayerFragment
import ir.scorika.app.ui.library.LibraryFragment
import ir.scorika.app.ui.home.HomeFragment
import ir.scorika.app.ui.home.SeeAllFragment
import ir.scorika.app.ui.home.HomeSection
import ir.scorika.app.ui.home.DetailPlaybackQueueStore
import ir.scorika.app.ui.artist.ArtistFragment
import ir.scorika.app.ui.artist.ArtistSongsFragment
import ir.scorika.app.ui.collection.CollectionDetailFragment
import ir.scorika.app.ui.instruments.InstrumentsFragment
import ir.scorika.tv.data.live.LiveItem
import ir.scorika.app.ui.live.LiveDetailFragment
import ir.scorika.app.ui.player.ArtworkAtmosphere
import ir.scorika.app.ui.player.NowPlayingFragment
import ir.scorika.app.ui.player.LyricsDetailFragment
import ir.scorika.app.ui.video.VideoDetailFragment
import ir.scorika.app.ui.player.VideoActivity
import ir.scorika.tv.playback.PlaybackManager
import ir.scorika.tv.data.local.ContentType
import ir.scorika.tv.player.MediaType
import ir.scorika.tv.player.PlaybackInfoState
import ir.scorika.tv.player.PlaybackState
import ir.scorika.tv.player.PlayerManager
import ir.scorika.tv.player.PlayerState
import ir.scorika.tv.utils.AppState
import kotlinx.coroutines.launch
import java.util.concurrent.Executor
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private val directExecutor = Executor { command -> command.run() }
    private var currentTab = R.id.nav_home
    private var playerMenu = false
    private var discAnimator: ObjectAnimator? = null
    private var miniPlayerWantsVisible = false
    private var playerUiOpen = false
    private var suppressNavCallback = false
    private var playerDragConsumed = false
    private var systemTopInset = 0
    private var systemLeftInset = 0
    private var systemRightInset = 0

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        val player = supportFragmentManager.findFragmentByTag(TAG_NOW_PLAYING) as? NowPlayingFragment
        if (playerDragConsumed) {
            player?.handlePlayerDrag(event)
            if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
                playerDragConsumed = false
            }
            return true
        }
        val intercepted = player?.handlePlayerDrag(event) == true
        if (intercepted) {
            // Cancel the child click/scroll that received ACTION_DOWN before taking over the drag.
            val cancel = MotionEvent.obtain(event).apply { action = MotionEvent.ACTION_CANCEL }
            super.dispatchTouchEvent(cancel)
            cancel.recycle()
            playerDragConsumed = true
            return true
        }
        return super.dispatchTouchEvent(event)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        // Transparent system bars so status + device nav pick up the same
        // colorSurface drawn by the activity root (same trick Material apps use).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(AppState.language)
        )

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        paintNavSurface()

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            systemTopInset = bars.top
            systemLeftInset = bars.left
            systemRightInset = bars.right
            applyContentInsets()
            // Keep the fixed left rail inside display-cutout/system safe areas.
            binding.landscapeBar.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )
            // Keep a compact 56dp navigation content area and add the
            // system navigation inset outside that usable content height.
            val bottomNavParams = binding.bottomNav.layoutParams
            bottomNavParams.height = (56 * resources.displayMetrics.density).toInt() + bars.bottom
            binding.bottomNav.layoutParams = bottomNavParams
            binding.bottomNav.setPadding(
                binding.bottomNav.paddingLeft,
                binding.bottomNav.paddingTop,
                binding.bottomNav.paddingRight,
                bars.bottom
            )
            insets
        }

        currentTab = savedInstanceState?.getInt(KEY_TAB, R.id.nav_home)
            ?: intent.getIntExtra(EXTRA_OPEN_TAB, R.id.nav_home)
        playerMenu = savedInstanceState?.getBoolean(KEY_PLAYER_MENU) == true && isLandscape()

        binding.bottomNav.setOnItemSelectedListener { item ->
            if (suppressNavCallback) return@setOnItemSelectedListener true
            currentTab = item.itemId
            showTab(item.itemId)
            true
        }
        binding.bottomNav.setOnItemReselectedListener { item ->
            // Orientation sync sets selectedItemId while the bar becomes visible again;
            // that would otherwise collapse See All / any nested screen.
            if (suppressNavCallback) return@setOnItemReselectedListener
            if (item.itemId == currentTab) {
                popToTabRoot()
            } else {
                // The bar still remembers this item after a tab without a
                // portrait icon (Library) was shown, so open it as a new choice.
                item.isChecked = true
                currentTab = item.itemId
                showTab(currentTab)
            }
        }

        bindLandscapeBar()
        binding.landDisc.setOnClickListener { openPlayerScreen() }

        if (savedInstanceState == null) {
            showTab(R.id.nav_home)
        } else if (supportFragmentManager.findFragmentById(R.id.fragmentContainer) == null) {
            showTab(currentTab)
        }

        applyOrientationUi(animateMini = false)
        bindMiniPlayer()
        supportFragmentManager.addOnBackStackChangedListener {
            val playerOpen = supportFragmentManager.findFragmentByTag(TAG_NOW_PLAYING) != null ||
                supportFragmentManager.findFragmentByTag(TAG_MUSICXML_PLAYER) != null
            if (!playerOpen && playerUiOpen) {
                playerUiOpen = false
                restoreChrome()
            }
            binding.root.post {
                applyOrientationUi(animateMini = false)
                applyContentInsets()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val requestedTab = intent.getIntExtra(EXTRA_OPEN_TAB, 0)
        if (requestedTab != 0) {
            selectTab(requestedTab)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_TAB, currentTab)
        outState.putBoolean(KEY_PLAYER_MENU, playerMenu)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyOrientationUi(animateMini = true)

        // MainActivity handles configChanges itself, so forward orientation updates
        // to screens that need to switch between layout/ and layout-land resources.
        // Home and Library are included while hidden (another tab or See All on
        // top), otherwise they come back with the previous orientation's sizes.
        supportFragmentManager.fragments
            .filterIsInstance<HomeFragment>()
            .filter { it.isAdded }
            .forEach { home ->
                home.onHostConfigurationChanged(newConfig)
            }

        supportFragmentManager.fragments
            .filterIsInstance<LibraryFragment>()
            .filter { it.isAdded }
            .forEach { library ->
                library.onHostConfigurationChanged(newConfig)
            }

        supportFragmentManager.fragments
            .filterIsInstance<InstrumentsFragment>()
            .filter { it.isAdded }
            .forEach { instruments ->
                instruments.onHostConfigurationChanged(newConfig)
            }

        supportFragmentManager.fragments
            .filterIsInstance<ArtistFragment>()
            .filter { it.isAdded && !it.isHidden }
            .forEach { artist ->
                artist.onHostConfigurationChanged(newConfig)
            }

        supportFragmentManager.fragments
            .filterIsInstance<CollectionDetailFragment>()
            .filter { it.isAdded && !it.isHidden }
            .forEach { collection ->
                collection.onHostConfigurationChanged(newConfig)
            }

        supportFragmentManager.fragments
            .filterIsInstance<VideoDetailFragment>()
            .filter { it.isAdded && !it.isHidden }
            .forEach { video ->
                video.onHostConfigurationChanged(newConfig)
            }
        applyContentInsets()
    }

    override fun onResume() {
        super.onResume()
        updateSystemBarsForOrientation()
        ViewCompat.requestApplyInsets(binding.root)
        // Returning from VideoActivity or after player UI closed.
        val playerOpen = supportFragmentManager.findFragmentByTag(TAG_NOW_PLAYING) != null ||
            supportFragmentManager.findFragmentByTag(TAG_MUSICXML_PLAYER) != null
        if (playerUiOpen && !playerOpen) {
            // Still open if we are about to show VideoActivity only while resumed? Video leaves this activity paused.
            // When we resume and no now-playing fragment, restore chrome unless we just launched video in same frame.
            if (!isFinishing) {
                playerUiOpen = false
                restoreChrome()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val token = SessionToken(this, ComponentName(this, MobilePlaybackService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()
        controllerFuture = future
        future.addListener({
            if (controllerFuture === future) {
                runCatching { future.get() }.onSuccess { mediaController = it }
            }
        }, directExecutor)
    }

    override fun onStop() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
        super.onStop()
    }

    override fun onDestroy() {
        discAnimator?.cancel()
        discAnimator = null
        super.onDestroy()
    }

    private fun showTab(itemId: Int) {
        popToTabRoot()
        val tag = "tab_$itemId"
        val manager = supportFragmentManager
        val transaction = manager.beginTransaction().setReorderingAllowed(true)
        manager.fragments.forEach { transaction.hide(it) }
        val existing = manager.findFragmentByTag(tag)
        if (existing != null) {
            transaction.show(existing)
        } else {
            transaction.add(R.id.fragmentContainer, createTab(itemId), tag)
        }
        transaction.commitNow()
    }

    private fun createTab(itemId: Int): Fragment = when (itemId) {
        R.id.nav_device -> DeviceLibraryFragment()
        R.id.nav_songs -> SongsFragment()
        R.id.nav_live -> InstrumentsFragment()
        R.id.nav_search -> PlaceholderFragments.SearchFragment()
        R.id.nav_library -> LibraryFragment()
        R.id.nav_settings -> SettingsFragment()
        else -> HomeFragment()
    }

    private fun isLandscape(): Boolean =
        resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    /**
     * Scorika uses the whole device display in landscape. System bars are
     * available in portrait, but stay hidden in landscape and can be revealed
     * temporarily with an edge swipe.
     */
    private fun updateSystemBarsForOrientation() {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (isLandscape()) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun bindLandscapeBar() {
        binding.landBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.landMenu.setOnClickListener {
            playerMenu = !playerMenu
            refreshLandscapeIcons()
        }
        binding.landDevice.setOnClickListener { selectTab(R.id.nav_device) }
        binding.landSongs.setOnClickListener { selectTab(R.id.nav_songs) }
        binding.landSearch.setOnClickListener { selectTab(R.id.nav_search) }
        binding.landSettings.setOnClickListener { selectTab(R.id.nav_settings) }
        binding.landSlot1.setOnClickListener { onLandSlot(1) }
        binding.landSlot2.setOnClickListener { onLandSlot(2) }
        binding.landSlot3.setOnClickListener { onLandSlot(3) }
        binding.landSlot4.setOnClickListener { onLandSlot(4) }
        binding.landSlot5.setOnClickListener { onLandSlot(5) }
    }

    private fun onLandSlot(slot: Int) {
        if (playerMenu) {
            when (slot) {
                1 -> PlaybackManager.toggleRepeat()
                2 -> PlaybackManager.previous()
                3 -> togglePlayback()
                4 -> PlaybackManager.next()
                5 -> PlaybackManager.toggleShuffle()
            }
            refreshLandscapeIcons()
            return
        }
        val tab = when (slot) {
            1 -> R.id.nav_home
            2 -> R.id.nav_live
            4 -> R.id.nav_library
            else -> return
        }
        selectTab(tab)
    }

    /** Used by the Back button of tab screens. */
    fun openHomeTab() {
        selectTab(R.id.nav_home)
    }

    private fun selectTab(tabId: Int) {
        currentTab = tabId
        showTab(tabId)
        refreshLandscapeIcons()
        if (!isLandscape()) {
            if (binding.bottomNav.menu.findItem(tabId) != null) {
                binding.bottomNav.selectedItemId = tabId
            }
            syncBottomNavChecked()
        }
    }

    /** Highlights the current tab, or nothing when it has no portrait icon. */
    private fun syncBottomNavChecked() {
        val menu = binding.bottomNav.menu
        val current = menu.findItem(currentTab)
        if (current != null) {
            current.isChecked = true
            return
        }
        // An exclusive group always keeps one item checked; lift that to clear it.
        menu.setGroupCheckable(0, true, false)
        for (index in 0 until menu.size()) menu.getItem(index).isChecked = false
        menu.setGroupCheckable(0, true, true)
    }

    private fun applyOrientationUi(animateMini: Boolean = true) {
        val landscape = isLandscape()
        updateSystemBarsForOrientation()
        binding.root.orientation =
            if (landscape) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        val railWidth = (64 * resources.displayMetrics.density).toInt()
        binding.mainColumn.layoutParams = if (landscape) {
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        } else {
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        binding.landscapeBar.layoutParams = if (landscape) {
            LinearLayout.LayoutParams(railWidth, ViewGroup.LayoutParams.MATCH_PARENT)
        } else {
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0)
        }
        if (!landscape) playerMenu = false
        // In landscape the app column and the fixed left rail are siblings;
        // the rail never overlays the page or its transport controls.
        binding.bottomNav.visibility = if (landscape) View.GONE else View.VISIBLE
        binding.landscapeBar.visibility = if (landscape) View.VISIBLE else View.GONE
        val hasSession = miniPlayerWantsVisible || PlayerState.playbackInfo.value.visible
        if (landscape) {
            refreshLandscapeIcons()
            updateDiscArtwork(PlayerState.playbackInfo.value.artwork, PlayerState.playbackInfo.value.visible)
            syncDiscRotation(PlayerState.uiState.value.playbackState)
            setMiniPlayerVisible(false, animateMini)
        } else {
            if (binding.bottomNav.menu.findItem(currentTab) != null) {
                suppressNavCallback = true
                if (binding.bottomNav.selectedItemId != currentTab) {
                    binding.bottomNav.selectedItemId = currentTab
                }
                suppressNavCallback = false
            }
            syncBottomNavChecked()
            stopDiscRotation()
            if (!playerUiOpen) {
                setMiniPlayerVisible(hasSession, animateMini)
            } else {
                setMiniPlayerVisible(false, animateMini)
            }
        }
        if (!playerUiOpen) {
            setProgressVisible(hasSession, animateMini)
        } else {
            setProgressVisible(false, animateMini)
        }
    }

    private fun refreshLandscapeIcons() {
        if (!isLandscape()) return
        tintButton(binding.landMenu, R.drawable.ic_nav_menu, playerMenu)
        tintButton(binding.landSearch, ir.scorika.core.R.drawable.ic_search, currentTab == R.id.nav_search)
        tintButton(binding.landSettings, R.drawable.ic_nav_settings, currentTab == R.id.nav_settings)

        if (playerMenu) {
            binding.landDevice.visibility = View.GONE
            binding.landSongs.visibility = View.GONE
            val state = PlayerState.uiState.value
            val playing = state.playbackState == PlaybackState.PLAYING
            listOf(
                binding.landSlot1,
                binding.landSlot2,
                binding.landSlot3,
                binding.landSlot4,
                binding.landSlot5
            ).forEach { it.visibility = View.VISIBLE }
            tintButton(
                binding.landSlot1,
                if (state.repeatMode == Player.REPEAT_MODE_ONE) R.drawable.ic_player_repeat_one
                else R.drawable.ic_player_repeat,
                state.repeatMode != Player.REPEAT_MODE_OFF
            )
            tintButton(binding.landSlot2, R.drawable.ic_player_previous, true)
            tintButton(binding.landSlot3, if (playing) R.drawable.ic_pause else R.drawable.ic_play, true)
            tintButton(binding.landSlot4, R.drawable.ic_player_next, true)
            tintButton(binding.landSlot5, R.drawable.ic_player_shuffle, state.shuffle)
            binding.landSlot1.contentDescription = getString(R.string.nav_repeat)
            binding.landSlot2.contentDescription = getString(R.string.nav_previous)
            binding.landSlot3.contentDescription = getString(R.string.play_pause)
            binding.landSlot4.contentDescription = getString(R.string.nav_next)
            binding.landSlot5.contentDescription = getString(R.string.nav_shuffle)
        } else {
            binding.landDevice.visibility = View.VISIBLE
            binding.landSongs.visibility = View.VISIBLE
            binding.landSlot3.visibility = View.GONE
            binding.landSlot5.visibility = View.GONE
            tintButton(binding.landDevice, R.drawable.ic_nav_folder, currentTab == R.id.nav_device)
            tintButton(binding.landSongs, R.drawable.ic_nav_song, currentTab == R.id.nav_songs)
            tintButton(binding.landSlot1, R.drawable.ic_nav_home, currentTab == R.id.nav_home)
            tintButton(binding.landSlot2, ir.scorika.core.R.drawable.ic_instrument, currentTab == R.id.nav_live)
            tintButton(binding.landSlot4, ir.scorika.core.R.drawable.ic_library, currentTab == R.id.nav_library)
            binding.landSlot1.contentDescription = getString(R.string.nav_home)
            binding.landSlot2.contentDescription = getString(R.string.nav_live)
            binding.landSlot4.contentDescription = getString(R.string.nav_library)
        }
    }

    private fun tintButton(button: ImageButton, icon: Int, active: Boolean) {
        button.setImageDrawable(
            ContextCompat.getDrawable(this, icon)?.mutate()?.apply {
                setTint(if (active) Color.WHITE else 0x80FFFFFF.toInt())
            }
        )
    }

    private fun updateDiscArtwork(artwork: Any?, hasSession: Boolean) {
        if (!hasSession || artwork == null) {
            binding.landDisc.setImageResource(R.mipmap.ic_launcher)
            binding.landDisc.rotation = 0f
            return
        }
        Glide.with(binding.landDisc)
            .load(artwork)
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .circleCrop()
            .into(binding.landDisc)
    }

    private fun syncDiscRotation(state: PlaybackState) {
        if (!isLandscape()) {
            stopDiscRotation()
            return
        }
        if (state == PlaybackState.PLAYING) startDiscRotation() else stopDiscRotation()
    }

    private fun startDiscRotation() {
        if (discAnimator == null) {
            discAnimator = ObjectAnimator.ofFloat(binding.landDisc, View.ROTATION, 0f, 360f).apply {
                duration = 12_000L
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                start()
                pause()
            }
        }
        discAnimator?.resume()
    }

    private fun stopDiscRotation() {
        discAnimator?.pause()
    }

    private fun setMiniPlayerVisible(show: Boolean, animate: Boolean) {
        val view = binding.miniPlayer
        val distance = 56f * resources.displayMetrics.density
        if (!animate) {
            view.animate().cancel()
            view.isVisible = show
            view.alpha = 1f
            view.translationY = 0f
            return
        }
        if (show) {
            // Already fully shown.
            if (view.isVisible && view.alpha >= 0.99f && view.translationY == 0f) return
            view.animate().cancel()
            view.isVisible = true
            // Start from below and faded, then rise in.
            if (view.alpha >= 0.99f && view.translationY == 0f) {
                view.alpha = 0f
                view.translationY = distance
            }
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(360L)
                .setInterpolator(DecelerateInterpolator())
                .withEndAction(null)
                .start()
        } else {
            // Already hidden or hiding.
            if (!view.isVisible) return
            view.animate().cancel()
            view.animate()
                .alpha(0f)
                .translationY(distance)
                .setDuration(320L)
                .setInterpolator(AccelerateInterpolator())
                .withEndAction {
                    view.isVisible = false
                    view.alpha = 1f
                    view.translationY = 0f
                }
                .start()
        }
    }

    private fun updateProgressBar(position: Long, duration: Long) {
        val bar = binding.playbackProgress
        if (duration <= 0L) {
            bar.progress = 0
            return
        }
        bar.progress = ((position.coerceAtLeast(0L) * 1000L) / duration).toInt().coerceIn(0, 1000)
    }

    private fun openPlayerScreen() {
        val info = PlayerState.playbackInfo.value
        if (!info.visible) return
        playerUiOpen = true
        setMiniPlayerVisible(false, animate = true)
        setProgressVisible(false, animate = true)
        if (info.mediaType == MediaType.VIDEO) {
            startActivity(Intent(this, VideoActivity::class.java))
            return
        }
        if (supportFragmentManager.findFragmentByTag(TAG_NOW_PLAYING) != null) return
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .add(R.id.fragmentContainer, NowPlayingFragment(), TAG_NOW_PLAYING)
            .addToBackStack(TAG_NOW_PLAYING)
            .commit()
    }

    private fun restoreChrome() {
        val hasSession = miniPlayerWantsVisible || PlayerState.playbackInfo.value.visible
        if (isLandscape()) {
            setMiniPlayerVisible(false, animate = true)
        } else {
            setMiniPlayerVisible(hasSession, animate = true)
        }
        setProgressVisible(hasSession, animate = true)
    }

    private fun setProgressVisible(show: Boolean, animate: Boolean) {
        val view = binding.playbackProgress
        if (!animate) {
            view.animate().cancel()
            view.isVisible = show
            view.alpha = 1f
            return
        }
        if (show) {
            if (view.isVisible && view.alpha >= 0.99f) return
            view.animate().cancel()
            view.isVisible = true
            if (view.alpha >= 0.99f) view.alpha = 0f
            view.animate()
                .alpha(1f)
                .setDuration(280L)
                .setInterpolator(DecelerateInterpolator())
                .withEndAction(null)
                .start()
        } else {
            if (!view.isVisible) return
            view.animate().cancel()
            view.animate()
                .alpha(0f)
                .setDuration(240L)
                .setInterpolator(AccelerateInterpolator())
                .withEndAction {
                    view.isVisible = false
                    view.alpha = 1f
                }
                .start()
        }
    }

    private fun togglePlayback() {
        val controller = mediaController
        if (controller == null) PlayerManager.toggle()
        else if (controller.isPlaying) controller.pause()
        else controller.play()
    }

    private fun popToTabRoot() {
        supportFragmentManager.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
    }

    fun openLogin() {
        if (supportFragmentManager.backStackEntryCount > 0) return
        val current = supportFragmentManager.fragments.firstOrNull {
            it.isVisible && it.id == R.id.fragmentContainer
        } ?: return
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .hide(current)
            .add(R.id.fragmentContainer, LoginFragment(), "mobile_login")
            .addToBackStack("mobile_login")
            .commit()
        binding.root.post { applyContentInsets() }
    }

    fun openSection(sectionId: String) {
        if (supportFragmentManager.backStackEntryCount > 0) return
        val current = supportFragmentManager.fragments.firstOrNull { it.isVisible } ?: return
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .hide(current)
            .add(R.id.fragmentContainer, SeeAllFragment.newInstance(sectionId))
            .addToBackStack(null)
            .commit()
    }

    /** Search results use the shared See All screen; Back returns to the search input. */
    fun openSearchResults(query: String) {
        if (supportFragmentManager.backStackEntryCount > 0) return
        val current = supportFragmentManager.fragments.firstOrNull { it.isVisible } ?: return
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .hide(current)
            .add(R.id.fragmentContainer, SeeAllFragment.newSearch(query))
            .addToBackStack(null)
            .commit()
    }

    /** Opens the existing See All result UI with a server-owned taxonomy ID filter. */
    fun openTaxonomyResults(type: String, id: Int, title: String) {
        if (type != "genre" && type != "mode" || id <= 0) return
        if (supportFragmentManager.backStackEntryCount > 0) return
        val current = supportFragmentManager.fragments.firstOrNull { it.isVisible } ?: return
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .hide(current)
            .add(R.id.fragmentContainer, SeeAllFragment.newTaxonomy(type, id, title))
            .addToBackStack(null)
            .commit()
    }

    fun openAlbum(albumId: String) {
        openCollectionDetail(CollectionDetailFragment.newAlbum(albumId), "album_$albumId")
    }

    fun openPlaylist(playlistId: String) {
        openCollectionDetail(CollectionDetailFragment.newPlaylist(playlistId), "playlist_$playlistId")
    }

    fun openAudioDetail(
        mediaId: String,
        type: ContentType,
        section: HomeSection? = null,
        index: Int = 0,
        queueToken: String? = null
    ) {
        val id = mediaId.trim()
        if (id.isEmpty()) return
        val activeQueueToken = queueToken ?: section?.let { DetailPlaybackQueueStore.putSection(it, index) }
        val fragment = when (type) {
            ContentType.SONG -> CollectionDetailFragment.newSong(id, activeQueueToken)
            ContentType.PODCAST -> CollectionDetailFragment.newPodcast(id, activeQueueToken)
            else -> {
                DetailPlaybackQueueStore.remove(activeQueueToken)
                return
            }
        }
        val tag = if (type == ContentType.SONG) "song_$id" else "podcast_$id"
        openCollectionDetail(fragment, tag)
    }

    fun openLiveDetail(
        liveId: String,
        selected: LiveItem? = null,
        ownerItems: List<LiveItem> = emptyList()
    ) {
        val id = liveId.trim()
        if (id.isEmpty()) return
        val queueToken = selected?.let { DetailPlaybackQueueStore.putLive(it, ownerItems) }
        openCollectionDetail(CollectionDetailFragment.newLiveAudio(id, queueToken), "live_$id")
    }

    fun openVideoDetail(
        mediaId: String,
        title: String,
        subtitle: String,
        artwork: String?,
        contentType: ContentType = ContentType.VIDEO
    ) {
        val id = mediaId.trim()
        if (id.isEmpty()) return
        openCollectionDetail(
            VideoDetailFragment.newInstance(id, title, subtitle, artwork, contentType),
            "video_inline_$id"
        )
    }

    fun openStaticLyrics(title: String, body: String) {
        if (body.isBlank()) return
        openCollectionDetail(LyricsDetailFragment.newStatic(title, body), "lyrics_detail")
    }

    fun openPlayerLyrics() {
        openCollectionDetail(LyricsDetailFragment.newPlayer(), "player_lyrics_detail")
    }

    /** Opens the selected bundled or imported MusicXML file in its dedicated score player. */
    fun openMusicXmlPlayer(assetPath: String, title: String) {
        val current = supportFragmentManager.fragments.firstOrNull {
            it.isVisible && it.id == R.id.fragmentContainer
        } ?: return
        playerUiOpen = true
        setMiniPlayerVisible(false, animate = true)
        setProgressVisible(false, animate = true)
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .hide(current)
            .add(
                R.id.fragmentContainer,
                MusicXmlPlayerFragment.newInstance(assetPath, title),
                TAG_MUSICXML_PLAYER
            )
            .addToBackStack(TAG_MUSICXML_PLAYER)
            .commit()
        binding.root.post {
            applyOrientationUi(animateMini = false)
            applyContentInsets()
        }
    }

    private fun openCollectionDetail(fragment: Fragment, tag: String) {
        val current = supportFragmentManager.fragments.firstOrNull {
            it.isVisible && it.id == R.id.fragmentContainer
        } ?: return
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .hide(current)
            .add(R.id.fragmentContainer, fragment, tag)
            .addToBackStack(tag)
            .commit()
        binding.root.post { applyContentInsets() }
    }

    fun openArtist(artistId: String) {
        val id = artistId.trim()
        if (id.isEmpty()) return
        val current = supportFragmentManager.fragments.firstOrNull {
            it.isVisible && it.id == R.id.fragmentContainer
        } ?: return
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .hide(current)
            .add(R.id.fragmentContainer, ArtistFragment.newInstance(id), "artist_$id")
            .addToBackStack("artist_$id")
            .commit()
        binding.root.post { applyContentInsets() }
    }

    fun openArtistSongs(artistId: String) {
        val id = artistId.trim()
        if (id.isEmpty()) return
        val current = supportFragmentManager.fragments.firstOrNull {
            it.isVisible && it.id == R.id.fragmentContainer
        } ?: return
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .hide(current)
            .add(R.id.fragmentContainer, ArtistSongsFragment.newInstance(id), "artist_songs_$id")
            .addToBackStack("artist_songs_$id")
            .commit()
        binding.root.post { applyContentInsets() }
    }

    private fun applyContentInsets() {
        val immersiveDetail = isLandscape() && supportFragmentManager.fragments.any {
            it.isVisible && (it is CollectionDetailFragment || it is VideoDetailFragment)
        }
        val immersiveArtist = supportFragmentManager.fragments.any {
            it.isVisible && it is ArtistFragment
        }
        binding.content.setPadding(
            systemLeftInset,
            if (isLandscape() || immersiveArtist || immersiveDetail) 0 else systemTopInset,
            systemRightInset,
            0
        )
    }

    private fun bindMiniPlayer() {
        binding.miniPlayPause.setOnClickListener {
            val controller = mediaController
            if (controller == null) {
                PlayerManager.toggle()
            } else if (controller.isPlaying) {
                controller.pause()
            } else {
                controller.play()
            }
        }
        binding.miniPlayer.setOnClickListener { openPlayerScreen() }
        bindMiniPlayerSwipe()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    PlayerState.playbackInfo.collect { info ->
                        miniPlayerWantsVisible = info.visible
                        binding.miniTitle.text = info.title
                        Glide.with(binding.miniArtwork)
                            .load(info.artwork)
                            .placeholder(R.drawable.bg_artwork_placeholder)
                            .error(R.drawable.bg_artwork_placeholder)
                            .centerCrop()
                            .into(binding.miniArtwork)
                        ArtworkAtmosphere.applySolidColor(binding.miniPlayer, info.artwork.takeIf { info.visible })
                        if (isLandscape()) {
                            updateDiscArtwork(info.artwork, info.visible)
                        }
                        if (playerUiOpen) {
                            setMiniPlayerVisible(false, animate = true)
                            setProgressVisible(false, animate = true)
                        } else if (isLandscape()) {
                            setMiniPlayerVisible(false, animate = true)
                            setProgressVisible(info.visible, animate = true)
                        } else {
                            setMiniPlayerVisible(info.visible, animate = true)
                            setProgressVisible(info.visible, animate = true)
                        }
                    }
                }
                launch {
                    PlayerState.uiState.collect { state ->
                        val playing = state.playbackState == PlaybackState.PLAYING
                        binding.miniPlayPause.setImageResource(
                            if (playing) R.drawable.ic_pause else R.drawable.ic_play
                        )
                        updateProgressBar(state.position, state.duration)
                        if (isLandscape()) {
                            syncDiscRotation(state.playbackState)
                            if (playerMenu) refreshLandscapeIcons()
                        }
                    }
                }
            }
        }
    }

    /** Swiping the mini player sideways stops playback and removes it. */
    @SuppressLint("ClickableViewAccessibility")
    private fun bindMiniPlayerSwipe() {
        val slop = ViewConfiguration.get(this).scaledTouchSlop
        val density = resources.displayMetrics.density
        var startX = 0f
        var startY = 0f
        var swiping = false
        var velocity: VelocityTracker? = null

        binding.miniPlayer.setOnTouchListener { view, event ->
            // The view moves with the finger, so measure in screen coordinates.
            val screen = MotionEvent.obtain(event).apply { setLocation(event.rawX, event.rawY) }
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                startX = event.rawX
                startY = event.rawY
                swiping = false
                velocity?.recycle()
                velocity = VelocityTracker.obtain()
            }
            velocity?.addMovement(screen)
            screen.recycle()

            when (event.actionMasked) {
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - startX
                    val dy = event.rawY - startY
                    if (!swiping && abs(dx) > slop && abs(dx) > abs(dy)) {
                        swiping = true
                        view.animate().cancel()
                        // Drop the pending click so releasing does not open the player.
                        val cancel = MotionEvent.obtain(event).apply { action = MotionEvent.ACTION_CANCEL }
                        view.onTouchEvent(cancel)
                        cancel.recycle()
                        view.parent.requestDisallowInterceptTouchEvent(true)
                    }
                    if (swiping) {
                        view.translationX = dx
                        view.alpha = 1f - (abs(dx) / view.width).coerceAtMost(0.7f)
                    }
                    swiping
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    val wasSwiping = swiping
                    swiping = false
                    velocity?.computeCurrentVelocity(1000)
                    val speed = velocity?.xVelocity ?: 0f
                    velocity?.recycle()
                    velocity = null
                    if (wasSwiping) {
                        val dx = view.translationX
                        val flung = abs(speed) > 800f * density && speed * dx > 0f
                        val dismiss = event.actionMasked == MotionEvent.ACTION_UP &&
                            (abs(dx) > view.width * 0.35f || flung)
                        if (dismiss) {
                            view.animate()
                                .translationX(if (dx > 0f) view.width.toFloat() else -view.width.toFloat())
                                .alpha(0f)
                                .setDuration(180L)
                                .setInterpolator(AccelerateInterpolator())
                                .withEndAction {
                                    view.isVisible = false
                                    view.translationX = 0f
                                    view.alpha = 1f
                                    stopPlayback()
                                }
                                .start()
                        } else {
                            view.animate().translationX(0f).alpha(1f).setDuration(200L)
                                .setInterpolator(DecelerateInterpolator())
                                .withEndAction(null)
                                .start()
                        }
                    }
                    wasSwiping
                }
                // Taps keep going to the click listener.
                else -> false
            }
        }
    }

    /** Ends the session: clears the queue and the notification and hides the player chrome. */
    private fun stopPlayback() {
        PlaybackManager.clearSession()
        PlayerManager.stop()
        PlayerManager.getPlayer(applicationContext).clearMediaItems()
        PlayerState.updatePlaybackInfo { PlaybackInfoState() }
    }

    /** Material BottomNav uses its own surface container; force app surface. */
    private fun paintNavSurface() {
        val surface = MaterialColors.getColor(
            this,
            com.google.android.material.R.attr.colorSurface,
            0xFF121212.toInt()
        )
        binding.root.setBackgroundColor(surface)
        binding.content.setBackgroundColor(surface)
        binding.bottomNav.setBackgroundColor(surface)
        binding.landscapeBar.setBackgroundColor(surface)
    }

    companion object {
        const val EXTRA_OPEN_TAB = "ir.scorika.app.extra.OPEN_TAB"
        private const val KEY_TAB = "current_tab"
        private const val KEY_PLAYER_MENU = "player_menu"
        private const val TAG_NOW_PLAYING = "now_playing"
        private const val TAG_MUSICXML_PLAYER = "musicxml_player"
    }
}

package ir.scorika.app

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.activity.OnBackPressedCallback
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
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.bumptech.glide.Glide
import com.google.android.material.color.MaterialColors
import com.google.common.util.concurrent.ListenableFuture
import ir.scorika.app.adaptive.WindowInfoProvider
import ir.scorika.app.adaptive.WindowWidthSizeClass
import ir.scorika.app.databinding.ActivityMainBinding
import ir.scorika.app.playback.MobilePlaybackService
import ir.scorika.app.ui.LoginFragment
import ir.scorika.app.ui.MoreSheetDialogFragment
import ir.scorika.app.ui.PlaceholderFragments
import ir.scorika.app.ui.SettingsFragment
import ir.scorika.app.ui.collection.CollectionDetailFragment
import ir.scorika.app.ui.home.HomeFragment
import ir.scorika.app.ui.home.SeeAllFragment
import ir.scorika.app.ui.instruments.CPianoFragment
import ir.scorika.app.ui.instruments.InstrumentsFragment
import ir.scorika.app.ui.library.LibraryFragment
import ir.scorika.app.ui.player.ArtworkAtmosphere
import ir.scorika.app.ui.player.LyricsDetailFragment
import ir.scorika.app.ui.player.MusicXmlPlayerFragment
import ir.scorika.app.ui.player.NowPlayingFragment
import ir.scorika.app.ui.songs.SongsFragment
import ir.scorika.core.player.PlaybackInfoState
import ir.scorika.core.player.PlaybackState
import ir.scorika.core.player.PlayerManager
import ir.scorika.core.player.PlayerState
import ir.scorika.tv.playback.PlaybackManager
import ir.scorika.tv.utils.AppState
import kotlinx.coroutines.launch
import java.util.concurrent.Executor
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val windowInfoProvider by lazy { WindowInfoProvider(this) }
    val windowInfo get() = windowInfoProvider.state
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private val directExecutor = Executor { command -> command.run() }
    private var currentTab = R.id.nav_home
    private var settingsReturnTab = R.id.nav_home
    private var instrumentsReturnTab = R.id.nav_home
    private lateinit var appBackCallback: OnBackPressedCallback
    private var synthSettingsShortcutRequested = false
    private var sustainShortcutEnabled = false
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
        windowInfoProvider.attach(binding.root)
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
        settingsReturnTab = savedInstanceState?.getInt(KEY_SETTINGS_RETURN_TAB, R.id.nav_home)
            ?: R.id.nav_home
        instrumentsReturnTab = savedInstanceState?.getInt(KEY_INSTRUMENTS_RETURN_TAB, R.id.nav_home)
            ?: R.id.nav_home

        appBackCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateBack()
            }
        }
        onBackPressedDispatcher.addCallback(this, appBackCallback)

        binding.bottomNav.setOnItemSelectedListener { item ->
            if (suppressNavCallback) return@setOnItemSelectedListener true
            val previousTab = currentTab
            currentTab = item.itemId
            if (currentTab == R.id.nav_settings && previousTab != R.id.nav_settings) {
                settingsReturnTab = previousTab
            }
            if (currentTab == R.id.nav_live && previousTab != R.id.nav_live) {
                instrumentsReturnTab = previousTab
            }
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
                val previousTab = currentTab
                currentTab = item.itemId
                if (currentTab == R.id.nav_settings && previousTab != R.id.nav_settings) {
                    settingsReturnTab = previousTab
                }
                if (currentTab == R.id.nav_live && previousTab != R.id.nav_live) {
                    instrumentsReturnTab = previousTab
                }
                showTab(currentTab)
            }
        }

        bindLandscapeBar()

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
                refreshNavigationRailIcons()
                refreshSynthSettingsShortcut()
                applyContentInsets()
            }
        }
        // Re-apply Activity chrome whenever the measured window crosses a size
        // breakpoint, including split-screen and freeform resize without rotation.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                windowInfo.collect {
                    applyOrientationUi(animateMini = true)
                }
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
        outState.putInt(KEY_SETTINGS_RETURN_TAB, settingsReturnTab)
        outState.putInt(KEY_INSTRUMENTS_RETURN_TAB, instrumentsReturnTab)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        windowInfoProvider.refresh(newConfig)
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
            .filterIsInstance<CPianoFragment>()
            .filter { it.isAdded }
            .forEach { piano ->
                piano.onHostConfigurationChanged(newConfig)
            }

        supportFragmentManager.fragments
            .filterIsInstance<CollectionDetailFragment>()
            .filter { it.isAdded && !it.isHidden }
            .forEach { collection ->
                collection.onHostConfigurationChanged(newConfig)
            }

        applyContentInsets()
    }

    override fun onResume() {
        super.onResume()
        updateSystemBarsForOrientation()
        ViewCompat.requestApplyInsets(binding.root)
        // Returning after the player UI is closed.
        val playerOpen = supportFragmentManager.findFragmentByTag(TAG_NOW_PLAYING) != null ||
            supportFragmentManager.findFragmentByTag(TAG_MUSICXML_PLAYER) != null
        if (playerUiOpen && !playerOpen) {
            // If no player fragment remains, restore the normal app chrome.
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
        windowInfoProvider.detach()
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
        refreshSynthSettingsShortcut()
    }

    private fun createTab(itemId: Int): Fragment = when (itemId) {
        R.id.nav_browse -> SeeAllFragment.newBrowse()
        R.id.nav_songs -> SongsFragment()
        R.id.nav_live -> InstrumentsFragment()
        R.id.nav_search -> PlaceholderFragments.SearchFragment()
        R.id.nav_library -> LibraryFragment()
        R.id.nav_settings -> SettingsFragment()
        else -> HomeFragment()
    }

    private fun isLandscape(): Boolean = windowInfoProvider.current.isLandscape

    /** Expanded windows use a rail even when the device is held in portrait. */
    private fun usesNavigationRail(): Boolean =
        isLandscape() || windowInfoProvider.current.widthSizeClass == WindowWidthSizeClass.EXPANDED

    /**
     * Scorika uses the full app window in landscape. System bars are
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
        binding.landBack.setOnClickListener { navigateBack() }
        binding.landMenu.setOnClickListener {
            MoreSheetDialogFragment.showNavigationMenu(supportFragmentManager)
        }
        binding.landExplore.setOnClickListener { openNavigationTab(R.id.nav_browse) }
        binding.landSynthSettings.setOnClickListener {
            val current = supportFragmentManager.fragments.firstOrNull {
                it.isAdded && !it.isHidden && it.id == R.id.fragmentContainer
            }
            if (current is MusicXmlPlayerFragment) {
                current.showInstrumentOptions()
            } else if (current is CPianoFragment) {
                current.showInstrumentOptions()
            } else {
                MoreSheetDialogFragment.showInstrumentOptions(supportFragmentManager)
            }
        }
        binding.landSustain.setOnClickListener {
            val current = supportFragmentManager.fragments.firstOrNull {
                it.isAdded && !it.isHidden && it.id == R.id.fragmentContainer
            }
            (current as? MusicXmlPlayerFragment)?.toggleSustain()
        }
    }

    fun setSynthSettingsShortcutVisible(visible: Boolean) {
        synthSettingsShortcutRequested = visible
        binding.landSynthSettings.visibility = if (usesNavigationRail() && visible) View.VISIBLE else View.GONE
        binding.landSustain.visibility = if (isLandscape() && visible) View.VISIBLE else View.GONE
    }

    fun setSustainShortcutEnabled(enabled: Boolean) {
        sustainShortcutEnabled = enabled
        binding.landSustain.isSelected = enabled
        binding.landSustain.alpha = if (enabled) 1f else 0.45f
    }

    private fun refreshSynthSettingsShortcut() {
        val visibleRoot = supportFragmentManager.fragments.firstOrNull {
            it.isAdded && !it.isHidden && it.id == R.id.fragmentContainer
        }
        val show = when (visibleRoot) {
            is CPianoFragment, is MusicXmlPlayerFragment -> true
            is InstrumentsFragment -> visibleRoot.childFragmentManager.fragments.any {
                it is CPianoFragment && it.isAdded && !it.isHidden
            }
            else -> false
        }
        setSynthSettingsShortcutVisible(show)
    }

    /** Used by navigation actions hosted in the shared More bottom sheet. */
    fun openNavigationTab(tabId: Int) {
        selectTab(tabId)
    }

    /** Used by the Back button of tab screens. */
    fun openHomeTab() {
        selectTab(R.id.nav_home)
    }

    private fun selectTab(tabId: Int) {
        if (tabId == R.id.nav_settings && currentTab != R.id.nav_settings) {
            settingsReturnTab = currentTab
        }
        if (tabId == R.id.nav_live && currentTab != R.id.nav_live) {
            instrumentsReturnTab = currentTab
        }
        currentTab = tabId
        showTab(tabId)
        refreshNavigationRailIcons()
        if (!usesNavigationRail()) {
            if (binding.bottomNav.menu.findItem(tabId) != null) {
                binding.bottomNav.selectedItemId = tabId
            }
            syncBottomNavChecked()
        }
    }

    /** Handles Back consistently for Settings, nested screens, the landscape rail, and Android. */
    fun navigateBack() {
        if (supportFragmentManager.backStackEntryCount == 0) {
            val targetTab = when (currentTab) {
                R.id.nav_settings ->
                    settingsReturnTab.takeIf { it != R.id.nav_settings } ?: R.id.nav_home
                R.id.nav_live ->
                    instrumentsReturnTab.takeIf { it != R.id.nav_live } ?: R.id.nav_home
                else -> null
            }
            if (targetTab != null) {
                selectTab(targetTab)
                return
            }
        }

        // Let FragmentManager and any other registered callbacks handle nested routes first.
        appBackCallback.isEnabled = false
        try {
            onBackPressedDispatcher.onBackPressed()
        } finally {
            appBackCallback.isEnabled = true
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
        val useRail = usesNavigationRail()
        updateSystemBarsForOrientation()
        binding.root.orientation =
            if (useRail) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        val railWidth = (64 * resources.displayMetrics.density).toInt()
        binding.mainColumn.layoutParams = if (useRail) {
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        } else {
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        binding.landscapeBar.layoutParams = if (useRail) {
            LinearLayout.LayoutParams(railWidth, ViewGroup.LayoutParams.MATCH_PARENT)
        } else {
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0)
        }
        // The rail is a sibling of the app column; it never overlays page content.
        binding.bottomNav.visibility = if (useRail) View.GONE else View.VISIBLE
        binding.bottomNavDivider.visibility = if (useRail) View.GONE else View.VISIBLE
        binding.landscapeBar.visibility = if (useRail) View.VISIBLE else View.GONE
        (supportFragmentManager.findFragmentByTag("tab_${R.id.nav_settings}") as? SettingsFragment)
            ?.setHeaderBackVisible(!landscape)
        (supportFragmentManager.findFragmentByTag("tab_${R.id.nav_live}") as? InstrumentsFragment)
            ?.setHeaderBackVisible(!landscape)

        val hasSession = miniPlayerWantsVisible || PlayerState.playbackInfo.value.visible
        if (useRail) {
            refreshNavigationRailIcons()
            // Keep the mini-player in expanded portrait windows; retain the
            // existing full-screen behavior for actual landscape windows.
            setMiniPlayerVisible(!landscape && !playerUiOpen && hasSession, animateMini)
        } else {
            if (binding.bottomNav.menu.findItem(currentTab) != null) {
                suppressNavCallback = true
                if (binding.bottomNav.selectedItemId != currentTab) {
                    binding.bottomNav.selectedItemId = currentTab
                }
                suppressNavCallback = false
            }
            syncBottomNavChecked()
            setMiniPlayerVisible(!playerUiOpen && hasSession, animateMini)
        }
    }

    private fun refreshNavigationRailIcons() {
        if (!usesNavigationRail()) return
        tintButton(binding.landMenu, R.drawable.ic_nav_menu, false)
        binding.landSynthSettings.visibility =
            if (synthSettingsShortcutRequested) View.VISIBLE else View.GONE
        binding.landSustain.visibility =
            if (isLandscape() && synthSettingsShortcutRequested) View.VISIBLE else View.GONE

        binding.landSustain.isSelected = sustainShortcutEnabled
        binding.landSustain.alpha = if (sustainShortcutEnabled) 1f else 0.45f

        binding.landBack.visibility =
            if (currentTab == R.id.nav_home && supportFragmentManager.backStackEntryCount == 0) {
                View.GONE
            } else {
                View.VISIBLE
            }

    }

    private fun tintButton(button: ImageButton, icon: Int, active: Boolean) {
        button.setImageDrawable(
            ContextCompat.getDrawable(this, icon)?.mutate()?.apply {
                setTint(if (active) Color.WHITE else 0x80FFFFFF.toInt())
            }
        )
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

    private fun openPlayerScreen() {
        val info = PlayerState.playbackInfo.value
        if (!info.visible) return
        playerUiOpen = true
        setMiniPlayerVisible(false, animate = true)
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

    fun openBook(bookId: String) {
        val id = bookId.trim()
        if (id.isEmpty()) return
        openCollectionDetail(CollectionDetailFragment.newBook(id), "book_$id")
    }

    fun openStaticLyrics(title: String, body: String) {
        if (body.isBlank()) return
        openCollectionDetail(LyricsDetailFragment.newStatic(title, body), "lyrics_detail")
    }

    fun openPlayerLyrics() {
        openCollectionDetail(LyricsDetailFragment.newPlayer(), "player_lyrics_detail")
    }

    /** Opens the native MusicXML player route for a catalog Song without loading its file yet. */
    fun openSongMusicXmlPlayer(songId: String, title: String, autoPlay: Boolean) {
        val id = songId.trim()
        if (id.isEmpty()) return
        val current = supportFragmentManager.fragments.firstOrNull {
            it.isVisible && it.id == R.id.fragmentContainer
        } ?: return
        playerUiOpen = true
        setMiniPlayerVisible(false, animate = true)
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .hide(current)
            .add(
                R.id.fragmentContainer,
                MusicXmlPlayerFragment.newSongInstance(id, title, autoPlay),
                TAG_MUSICXML_PLAYER
            )
            .addToBackStack(TAG_MUSICXML_PLAYER)
            .commit()
        binding.root.post {
            applyOrientationUi(animateMini = false)
            applyContentInsets()
        }
    }

    /** Opens the selected bundled or imported MusicXML file in its dedicated score player. */
    fun openMusicXmlPlayer(assetPath: String, title: String) {
        val current = supportFragmentManager.fragments.firstOrNull {
            it.isVisible && it.id == R.id.fragmentContainer
        } ?: return
        playerUiOpen = true
        setMiniPlayerVisible(false, animate = true)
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

    fun openAuthor(authorId: String) {
        val id = authorId.trim()
        if (id.isEmpty()) return
        openCollectionDetail(CollectionDetailFragment.newAuthor(id), "author_$id")
    }

    private fun applyContentInsets() {
        val immersiveDetail = isLandscape() && supportFragmentManager.fragments.any {
            it.isVisible && it is CollectionDetailFragment
        }
        binding.content.setPadding(
            systemLeftInset,
            if (isLandscape() || immersiveDetail) 0 else systemTopInset,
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
                        if (playerUiOpen) {
                            setMiniPlayerVisible(false, animate = true)
                        } else if (isLandscape()) {
                            setMiniPlayerVisible(false, animate = true)
                        } else {
                            setMiniPlayerVisible(info.visible, animate = true)
                        }
                    }
                }
                launch {
                    PlayerState.uiState.collect { state ->
                        val playing = state.playbackState == PlaybackState.PLAYING
                        binding.miniPlayPause.setImageResource(
                            if (playing) R.drawable.ic_pause else R.drawable.ic_play
                        )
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
        private const val KEY_SETTINGS_RETURN_TAB = "settings_return_tab"
        private const val KEY_INSTRUMENTS_RETURN_TAB = "instruments_return_tab"
        private const val TAG_NOW_PLAYING = "now_playing"
        private const val TAG_MUSICXML_PLAYER = "musicxml_player"
    }
}

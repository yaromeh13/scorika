package ir.scorika.app.ui

import android.Manifest
import android.app.Dialog
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import ir.scorika.app.ui.home.CardPlaceholders
import com.google.android.material.imageview.ShapeableImageView
import ir.scorika.core.util.ImageResolver
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import ir.scorika.app.R
import ir.scorika.app.audio.AudioBootstrap
import ir.scorika.app.audio.SynthAudioPreferences
import ir.scorika.app.MainActivity
import ir.scorika.app.ui.home.HomeSection
import ir.scorika.app.ui.home.HomeCard
import ir.scorika.app.ui.home.CatalogItemKind
import ir.scorika.core.data.local.ContentType
import ir.scorika.core.data.local.AccountContentType
import ir.scorika.core.data.favorite.AccountFavoriteManager
import ir.scorika.core.data.local.DatabaseProvider
import ir.scorika.core.data.taxonomy.TaxonomyRepository
import ir.scorika.core.data.local.SearchHistoryStore
import ir.scorika.tv.data.local.playback.PlaybackHistoryRepository
import ir.scorika.core.data.auth.AuthDevice
import ir.scorika.core.data.auth.AuthRequest
import ir.scorika.core.data.auth.AuthSessionManager
import ir.scorika.core.data.auth.AuthSessionStore
import ir.scorika.core.network.ApiClient
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SwitchCompat
import android.graphics.Color
import java.text.DateFormat
import java.util.Date
import ir.scorika.core.data.MediaSource
import ir.scorika.core.data.Seller
import ir.scorika.core.data.song.SongRepository
import ir.scorika.core.data.book.BookRepository
import ir.scorika.core.data.author.AuthorRepository
import ir.scorika.tv.playback.PlaybackItem
import ir.scorika.core.player.PlayerManager
import ir.scorika.core.player.PlayerState
import ir.scorika.tv.playback.PlaybackManager
import ir.scorika.core.audio.SoundFontPickerView
import ir.scorika.core.audio.AudioEngineHolder
import ir.scorika.core.domain.author.Author
import ir.scorika.core.music.playback.GeneralMidiInstruments

/**
 * One shared More surface for catalog entries and the now-playing screen.
 * The Material bottom sheet owns drag-to-dismiss and its enter/exit motion.
 */
class MoreSheetDialogFragment : BottomSheetDialogFragment() {

    private data class ItemData(
        val id: String,
        val title: String,
        val artwork: String?,
        val type: String,
        val playCount: Long?,
        val bookCount: Int? = null,
        val songCount: Int? = null,
        val release: String?,
        val relatedBookIds: List<String> = emptyList(),
        val relatedAuthorIds: List<String> = emptyList(),
        val seller: List<Seller> = emptyList(),
        val audioPath: String? = null
    )

    private var item: ItemData? = null
    private var clearOptionsMode = false
    private var devicesMode = false
    private var downloadMode = false
    private var playbackSourcesMode = false
    private var instrumentMode = false
    private var soundFontMode = false
    private var trackInstrumentMode = false
    private var instrumentTrackId: String? = null
    private var selectedTrackProgram = 0
    private var navigationMenuMode = false
    private var openSellersOnLoad = false
    private var devices: List<AuthDevice> = emptyList()
    private var devicesList: LinearLayout? = null
    private var devicesRefreshButton: TextView? = null
    private var content: LinearLayout? = null
    private var detailJob: Job? = null
    private var relationsJob: Job? = null
    private var loadedSources: List<MediaSource>? = null
    private var pendingDownload: Triple<MediaSource, ItemData, Int>? = null

    private val storagePermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = pendingDownload
        pendingDownload = null
        if (granted && pending != null) {
            enqueueDownload(pending.first, pending.second, pending.third)
        } else if (pending != null) {
            showMessage(getString(R.string.more_download_permission_denied))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        clearOptionsMode = savedInstanceState?.getBoolean(KEY_CLEAR_OPTIONS)
            ?: requireArguments().getBoolean(ARG_CLEAR_OPTIONS)
        devicesMode = savedInstanceState?.getBoolean(KEY_DEVICES)
            ?: requireArguments().getBoolean(ARG_DEVICES)
        downloadMode = savedInstanceState?.getBoolean(KEY_DOWNLOAD)
            ?: requireArguments().getBoolean(ARG_DOWNLOAD)
        playbackSourcesMode = savedInstanceState?.getBoolean(KEY_PLAYBACK_SOURCES)
            ?: requireArguments().getBoolean(ARG_PLAYBACK_SOURCES)
        instrumentMode = savedInstanceState?.getBoolean(KEY_INSTRUMENT_MODE)
            ?: requireArguments().getBoolean(ARG_INSTRUMENT_MODE)
        soundFontMode = savedInstanceState?.getBoolean(KEY_SOUNDFONT_MODE)
            ?: requireArguments().getBoolean(ARG_SOUNDFONT_MODE)
        trackInstrumentMode = savedInstanceState?.getBoolean(KEY_TRACK_INSTRUMENT_MODE)
            ?: requireArguments().getBoolean(ARG_TRACK_INSTRUMENT_MODE)
        instrumentTrackId = savedInstanceState?.getString(KEY_INSTRUMENT_TRACK_ID)
            ?: requireArguments().getString(ARG_INSTRUMENT_TRACK_ID)
        selectedTrackProgram = savedInstanceState?.getInt(KEY_SELECTED_TRACK_PROGRAM, 0)
            ?: requireArguments().getInt(ARG_SELECTED_TRACK_PROGRAM, 0)
        navigationMenuMode = savedInstanceState?.getBoolean(KEY_NAVIGATION_MENU)
            ?: requireArguments().getBoolean(ARG_NAVIGATION_MENU)
        openSellersOnLoad = savedInstanceState?.getBoolean(KEY_OPEN_SELLERS)
            ?: requireArguments().getBoolean(ARG_OPEN_SELLERS)
        item = savedInstanceState?.getBundle(KEY_SAVED_ITEM)?.let(::readItem)
            ?: if (clearOptionsMode || devicesMode || instrumentMode || navigationMenuMode || trackInstrumentMode) null else readItem(requireArguments())
    }

    override fun onDestroyView() {
        detailJob?.cancel()
        detailJob = null
        relationsJob?.cancel()
        relationsJob = null
        content = null
        devicesList = null
        devicesRefreshButton = null
        super.onDestroyView()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        item?.let { outState.putBundle(KEY_SAVED_ITEM, bundleFor(it)) }
        outState.putBoolean(KEY_CLEAR_OPTIONS, clearOptionsMode)
        outState.putBoolean(KEY_DEVICES, devicesMode)
        outState.putBoolean(KEY_DOWNLOAD, downloadMode)
        outState.putBoolean(KEY_PLAYBACK_SOURCES, playbackSourcesMode)
        outState.putBoolean(KEY_INSTRUMENT_MODE, instrumentMode)
        outState.putBoolean(KEY_SOUNDFONT_MODE, soundFontMode)
        outState.putBoolean(KEY_TRACK_INSTRUMENT_MODE, trackInstrumentMode)
        outState.putString(KEY_INSTRUMENT_TRACK_ID, instrumentTrackId)
        outState.putInt(KEY_SELECTED_TRACK_PROGRAM, selectedTrackProgram)
        outState.putBoolean(KEY_NAVIGATION_MENU, navigationMenuMode)
        outState.putBoolean(KEY_OPEN_SELLERS, openSellersOnLoad)
        super.onSaveInstanceState(outState)
    }

    override fun onStart() {
        super.onStart()
        applyDialogWindowBounds()
        applyDialogSystemBars()
    }

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        applyDialogWindowBounds()
        applyDialogSystemBars()
    }

    /**
     * In landscape the activity keeps a 64dp navigation rail on the left.
     * Anchor the More window to the right and leave that rail uncovered.
     */
    private fun applyDialogWindowBounds() {
        val dialogWindow = dialog?.window ?: return
        val landscape = resources.configuration.orientation ==
            android.content.res.Configuration.ORIENTATION_LANDSCAPE
        if (landscape) {
            val decor = activity?.window?.decorView
            val screenWidth = decor?.width
                ?.takeIf { it > 0 }
                ?: resources.displayMetrics.widthPixels
            val navigationRailWidth = activity
                ?.findViewById<View>(R.id.landscapeBar)
                ?.width
                ?.takeIf { it > 0 }
                ?: dp(64)
            val contentWidth = (screenWidth - navigationRailWidth).coerceAtLeast(0)

            dialogWindow.setLayout(
                contentWidth,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            // The navigation rail is a sibling of mainColumn on the left.
            // Keep the dialog window aligned with mainColumn's right edge.
            dialogWindow.setGravity(android.view.Gravity.RIGHT or android.view.Gravity.BOTTOM)
        } else {
            dialogWindow.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            dialogWindow.setGravity(android.view.Gravity.BOTTOM)
        }
    }

    /**
     * BottomSheetDialog owns a separate window, so the activity's immersive
     * landscape setting does not automatically apply to it.
     */
    private fun applyDialogSystemBars() {
        val dialogWindow = dialog?.window ?: return
        val controller = WindowInsetsControllerCompat(
            dialogWindow,
            dialogWindow.decorView
        )
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (resources.configuration.orientation ==
            android.content.res.Configuration.ORIENTATION_LANDSCAPE
        ) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return BottomSheetDialog(requireContext()).apply {
            setOnShowListener { dialog ->
                val sheet = (dialog as? BottomSheetDialog)
                    ?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
                sheet?.setBackgroundResource(R.drawable.bg_more_sheet)
                sheet?.let {
                    val landscape = resources.configuration.orientation ==
                        android.content.res.Configuration.ORIENTATION_LANDSCAPE
                    it.layoutParams = it.layoutParams.apply {
                        height = if (landscape) {
                            ViewGroup.LayoutParams.MATCH_PARENT
                        } else {
                            (resources.displayMetrics.heightPixels * 0.86f).toInt()
                        }
                    }
                    it.requestLayout()
                    val behavior = BottomSheetBehavior.from(it)
                    behavior.isDraggable = true
                    behavior.isHideable = true
                    behavior.skipCollapsed = true
                    if (landscape) behavior.expandedOffset = 0
                    behavior.state = BottomSheetBehavior.STATE_EXPANDED
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_more_sheet, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        content = view.findViewById(R.id.moreSheetContent)
        setHeaderBackAction(onClick = null)
        when {
            clearOptionsMode -> renderClearOptions(view)
            devicesMode -> renderDevices(view)
            navigationMenuMode -> renderNavigationMenu(view)
            trackInstrumentMode -> renderTrackInstrumentPicker(view)
            instrumentMode -> if (soundFontMode) renderSoundFonts(view) else renderInstrumentOptions(view)
            downloadMode -> renderDownload(view)
            else -> {
                render(view, fetchDetails = !playbackSourcesMode)
                if (playbackSourcesMode) item?.let { data ->
                    content?.let { renderPlaybackSources(data, it) }
                }
            }
        }
    }

    private fun renderDownload(root: View) {
        val data = item ?: return
        render(root, fetchDetails = false)
        val body = content ?: return
        showDownloadSources(data, body)
    }


    private fun switchToNavigationMenu() {
        navigationMenuMode = true
        clearOptionsMode = false
        devicesMode = false
        downloadMode = false
        playbackSourcesMode = false
        instrumentMode = false
        soundFontMode = false
        item = null
        detailJob?.cancel()
        view?.let(::renderNavigationMenu)
    }

    private fun renderNavigationMenu(root: View) {
        root.findViewById<ImageView>(R.id.moreSheetArtwork).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetSubtitle).visibility = View.GONE
        root.findViewById<LinearLayout>(R.id.moreSheetMeta).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetTitle).apply {
            text = getString(R.string.nav_menu)
            gravity = android.view.Gravity.CENTER
            (parent as? View)?.let { header ->
                (header.layoutParams as? ViewGroup.MarginLayoutParams)?.let {
                    it.marginStart = 0
                    header.layoutParams = it
                }
            }
        }
        setHeaderBackAction(onClick = null)
        val body = content ?: return
        body.removeAllViews()
        body.orientation = LinearLayout.HORIZONTAL
        body.layoutDirection = View.LAYOUT_DIRECTION_LTR
        body.gravity = android.view.Gravity.CENTER
        val options = listOf(
            Triple(R.drawable.ic_nav_home, R.string.nav_home, R.id.nav_home),
            Triple(ir.scorika.core.R.drawable.ic_library, R.string.nav_browse, R.id.nav_browse),
            Triple(ir.scorika.core.R.drawable.ic_instrument, R.string.nav_live, R.id.nav_live),
            Triple(ir.scorika.core.R.drawable.ic_search, R.string.nav_search, R.id.nav_search),
            Triple(ir.scorika.core.R.drawable.ic_setting, R.string.nav_settings, R.id.nav_settings)
        )
        options.forEach { (icon, label, tab) ->
            val entry = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                gravity = android.view.Gravity.CENTER
                isClickable = true
                isFocusable = true
                setPadding(dp(4), dp(12), dp(4), dp(12))
                applyTouchRipple(this)
                addView(ImageView(context).apply {
                    setImageResource(icon)
                    setColorFilter(0xFFF5F5F7.toInt())
                    layoutParams = LinearLayout.LayoutParams(dp(36), dp(36))
                })
                addView(TextView(context).apply {
                    text = getString(label)
                    textSize = 12f
                    setTextColor(0xFFF5F5F7.toInt())
                    gravity = android.view.Gravity.CENTER
                    maxLines = 1
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = dp(8) }
                })
                setOnClickListener {
                    (activity as? MainActivity)?.openNavigationTab(tab)
                    dismiss()
                }
            }
            body.addView(entry, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
    }

    private fun switchToInstrumentOptions(trackId: String? = null, selectedProgram: Int = 0) {
        navigationMenuMode = false
        instrumentMode = true
        soundFontMode = false
        clearOptionsMode = false
        devicesMode = false
        downloadMode = false
        playbackSourcesMode = false
        trackInstrumentMode = false
        instrumentTrackId = trackId
        selectedTrackProgram = selectedProgram.coerceIn(0, 127)
        item = null
        loadedSources = null
        detailJob?.cancel()
        view?.let(::renderInstrumentOptions)
    }

    private fun switchToSoundFonts() {
        navigationMenuMode = false
        instrumentMode = true
        soundFontMode = true
        clearOptionsMode = false
        devicesMode = false
        downloadMode = false
        playbackSourcesMode = false
        trackInstrumentMode = false
        instrumentTrackId = null
        item = null
        loadedSources = null
        detailJob?.cancel()
        relationsJob?.cancel()
        view?.let(::renderSoundFonts)
    }

    private fun switchToTrackInstrumentPicker(trackId: String, selectedProgram: Int) {
        trackInstrumentMode = true
        instrumentMode = false
        soundFontMode = false
        navigationMenuMode = false
        clearOptionsMode = false
        devicesMode = false
        downloadMode = false
        playbackSourcesMode = false
        instrumentTrackId = trackId
        selectedTrackProgram = selectedProgram.coerceIn(0, 127)
        item = null
        detailJob?.cancel()
        view?.let(::renderTrackInstrumentPicker)
    }

    private fun renderTrackInstrumentPicker(root: View) {
        root.findViewById<ImageView>(R.id.moreSheetArtwork).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetSubtitle).visibility = View.GONE
        root.findViewById<LinearLayout>(R.id.moreSheetMeta).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetTitle).apply {
            text = getString(R.string.musicxml_select_instrument)
            gravity = android.view.Gravity.CENTER
            (parent as? View)?.let { header ->
                (header.layoutParams as? ViewGroup.MarginLayoutParams)?.let {
                    it.marginStart = 0
                    header.layoutParams = it
                }
            }
        }
        setHeaderBackAction(onClick = null)
        val body = content ?: return
        body.orientation = LinearLayout.VERTICAL
        body.removeAllViews()
        GeneralMidiInstruments.names.forEachIndexed { program, name ->
            val row = addActionRow(
                body,
                ir.scorika.core.R.drawable.ic_instrument,
                name
            ) {
                parentFragmentManager.setFragmentResult(
                    RESULT_TRACK_INSTRUMENT,
                    bundleOf(
                        RESULT_TRACK_ID to instrumentTrackId,
                        RESULT_TRACK_PROGRAM to program
                    )
                )
                dismiss()
            }
            if (program == selectedTrackProgram) {
                (row.getChildAt(1) as? TextView)?.setTextColor(0xFF3991FF.toInt())
            }
        }
    }

    private fun renderInstrumentOptions(root: View) {
        root.findViewById<ImageView>(R.id.moreSheetArtwork).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetSubtitle).visibility = View.GONE
        root.findViewById<LinearLayout>(R.id.moreSheetMeta).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetTitle).apply {
            text = getString(R.string.instrument_synth_settings_title)
            gravity = android.view.Gravity.CENTER
            (parent as? View)?.let { header ->
                (header.layoutParams as? ViewGroup.MarginLayoutParams)?.let {
                    it.marginStart = 0
                    header.layoutParams = it
                }
            }
        }
        setHeaderBackAction(onClick = null)
        val body = content ?: return
        body.orientation = LinearLayout.VERTICAL
        body.removeAllViews()
        addSampleRateSelector(body)
        addActionRow(
            body,
            ir.scorika.core.R.drawable.ic_instrument,
            getString(R.string.more_change_instrument)
        ) {
            val trackId = instrumentTrackId
            if (trackId != null) {
                switchToTrackInstrumentPicker(trackId, selectedTrackProgram)
            } else {
                soundFontMode = true
                renderSoundFonts(root)
            }
        }
        val engine = AudioEngineHolder.engine
        addEffectSwitchRow(
            body,
            getString(R.string.instrument_reverb),
            engine.isReverbEnabled(),
            engine::setReverbEnabled
        )
        addEffectSwitchRow(
            body,
            getString(R.string.instrument_chorus),
            engine.isChorusEnabled(),
            engine::setChorusEnabled
        )
        addEffectSwitchRow(
            body,
            getString(R.string.instrument_show_measure_lines),
            SynthAudioPreferences.getShowMeasureLines(requireContext()),
        ) { enabled ->
            SynthAudioPreferences.setShowMeasureLines(requireContext(), enabled)
        }
        addEffectSwitchRow(
            body,
            getString(R.string.instrument_show_track_bar_measure_numbers),
            SynthAudioPreferences.getShowTrackBarMeasureNumbers(requireContext()),
        ) { enabled ->
            SynthAudioPreferences.setShowTrackBarMeasureNumbers(requireContext(), enabled)
        }
    }


    private fun addSampleRateSelector(parent: LinearLayout) {
        val appContext = requireContext().applicationContext
        val selectedRate = SynthAudioPreferences.getSampleRate(appContext)

        addSynthChoiceRow(
            parent = parent,
            title = getString(R.string.instrument_sample_rate),
            values = listOf(44100, 48000),
            selected = selectedRate,
            width = 156,
            label = { rate ->
                getString(if (rate == 44100) R.string.instrument_sample_rate_44100
                    else R.string.instrument_sample_rate_48000)
            },
            onSelect = { rate, setSelected, setEnabled ->
                viewLifecycleOwner.lifecycleScope.launch {
                    val success = withContext(Dispatchers.IO) {
                        AudioBootstrap.applySampleRate(appContext, rate)
                    }
                    if (!isAdded) return@launch
                    setEnabled(true)
                    if (success) {
                        setSelected(rate)
                    } else {
                        showMessage(getString(R.string.instrument_sample_rate_failed))
                    }
                }
            }
        )

        val selectedInterpolation = SynthAudioPreferences.getInterpolation(appContext)
        addSynthChoiceRow(
            parent = parent,
            title = getString(R.string.instrument_interpolation),
            values = listOf(
                dev.kotlinds.fluidsynthkmp.Interpolation.FAST,
                dev.kotlinds.fluidsynthkmp.Interpolation.NORMAL,
                dev.kotlinds.fluidsynthkmp.Interpolation.HIGH
            ),
            selected = selectedInterpolation,
            width = 186,
            label = { mode ->
                when (mode) {
                    dev.kotlinds.fluidsynthkmp.Interpolation.FAST -> "FAST"
                    dev.kotlinds.fluidsynthkmp.Interpolation.NORMAL -> "NORMAL"
                    dev.kotlinds.fluidsynthkmp.Interpolation.HIGH -> "HIGH"
                    else -> mode.toString()
                }
            },
            onSelect = { mode, setSelected, setEnabled ->
                setEnabled(false)
                viewLifecycleOwner.lifecycleScope.launch {
                    val success = withContext(Dispatchers.IO) {
                        AudioBootstrap.applyInterpolation(appContext, mode)
                    }
                    if (!isAdded) return@launch
                    setEnabled(true)
                    if (success) {
                        setSelected(mode)
                    } else {
                        showMessage(getString(R.string.instrument_interpolation_failed))
                    }
                }
            }
        )
    }

    private fun <T> addSynthChoiceRow(
        parent: LinearLayout,
        title: String,
        values: List<T>,
        selected: T,
        width: Int,
        label: (T) -> String,
        onSelect: (T, (T) -> Unit, (Boolean) -> Unit) -> Unit,
    ) {
        var current = selected
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_LOCALE
            gravity = android.view.Gravity.CENTER_VERTICAL
            minimumHeight = dp(58)
            setPaddingRelative(dp(12), dp(8), dp(12), dp(8))
            background = ContextCompat.getDrawable(context, R.drawable.bg_settings_card)
        }
        row.addView(TextView(requireContext()).apply {
            text = title
            textSize = 14f
            setTextColor(0xFFF5F5F7.toInt())
            gravity = android.view.Gravity.CENTER_VERTICAL or android.view.Gravity.START
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        val options = linkedMapOf<T, TextView>()
        val selector = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
        }
        fun updateSelection(value: T) {
            current = value
            options.forEach { (key, view) -> view.isSelected = key == value }
        }
        values.forEach { value ->
            val option = TextView(requireContext()).apply {
                text = label(value)
                textSize = 12f
                setTextColor(0xFFF5F5F7.toInt())
                gravity = android.view.Gravity.CENTER
                minWidth = dp(48)
                minHeight = dp(40)
                background = ContextCompat.getDrawable(context, R.drawable.bg_settings_segment)
                isSelected = value == current
                layoutParams = LinearLayout.LayoutParams(0, dp(40), 1f).apply {
                    marginStart = dp(3)
                }
                setOnClickListener {
                    if (value == current || options.values.any { !it.isEnabled }) return@setOnClickListener
                    options.values.forEach { it.isEnabled = false }
                    onSelect(value, ::updateSelection) { enabled ->
                        options.values.forEach { it.isEnabled = enabled }
                    }
                }
            }
            options[value] = option
            selector.addView(option)
        }
        row.addView(selector, LinearLayout.LayoutParams(dp(width), ViewGroup.LayoutParams.WRAP_CONTENT))
        parent.addView(row, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(8) })
    }

    private fun addEffectSwitchRow(
        parent: LinearLayout,
        label: String,
        initiallyEnabled: Boolean,
        onCheckedChange: (Boolean) -> Unit
    ) {
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_LOCALE
            gravity = android.view.Gravity.CENTER_VERTICAL
            minimumHeight = dp(58)
            setPaddingRelative(dp(12), dp(8), dp(12), dp(8))
            applyTouchRipple(this)
            addView(ImageView(context).apply {
                setImageResource(ir.scorika.core.R.drawable.ic_general)
                setColorFilter(0xFF9697A1.toInt())
                layoutParams = LinearLayout.LayoutParams(dp(26), dp(26)).apply {
                    marginEnd = dp(14)
                }
            })
            addView(TextView(context).apply {
                text = label
                textSize = 17f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setTextColor(0xFFF5F5F7.toInt())
                gravity = android.view.Gravity.CENTER_VERTICAL or android.view.Gravity.START
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(SwitchCompat(context).apply {
                isChecked = initiallyEnabled
                contentDescription = label
                setOnCheckedChangeListener { _, checked -> onCheckedChange(checked) }
            })
        }
        row.setOnClickListener {
            val toggle = row.getChildAt(2) as? SwitchCompat ?: return@setOnClickListener
            toggle.isChecked = !toggle.isChecked
        }
        parent.addView(row, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(2) })
    }

    private fun renderSoundFonts(root: View) {
        root.findViewById<ImageView>(R.id.moreSheetArtwork).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetSubtitle).visibility = View.GONE
        root.findViewById<LinearLayout>(R.id.moreSheetMeta).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetTitle).apply {
            text = getString(R.string.more_change_instrument)
            (parent as? View)?.let { header ->
                (header.layoutParams as? ViewGroup.MarginLayoutParams)?.let {
                    it.marginStart = 0
                    header.layoutParams = it
                }
            }
        }
        val body = content ?: return
        body.orientation = LinearLayout.VERTICAL
        body.removeAllViews()
        setHeaderBackAction {
            soundFontMode = false
            renderInstrumentOptions(root)
        }
        addSectionTitle(body, getString(ir.scorika.core.R.string.soundfont_available_title))
        body.addView(
            SoundFontPickerView(requireContext()).apply {
                onSelectionResult = { entry, success ->
                    if (success) {
                        showMessage(getString(R.string.soundfont_selected, entry.displayName))
                        dismiss()
                    } else {
                        showMessage(getString(R.string.soundfont_load_failed, entry.displayName))
                    }
                }
            },
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
    }

    private fun renderClearOptions(root: View) {
        root.findViewById<ImageView>(R.id.moreSheetArtwork).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetSubtitle).visibility = View.GONE
        root.findViewById<LinearLayout>(R.id.moreSheetMeta).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetTitle).apply {
            text = getString(R.string.settings_clear_title)
            (parent as? View)?.let { header ->
                (header.layoutParams as? ViewGroup.MarginLayoutParams)?.let {
                    it.marginStart = 0
                    header.layoutParams = it
                }
            }
        }
        setHeaderBackAction(onClick = null)
        val body = content ?: return
        body.removeAllViews()

        addActionRow(body, R.drawable.ic_action_clear, getString(R.string.settings_clear_recent)) {
            clearLocalData(0)
        }
        addActionRow(body, ir.scorika.core.R.drawable.ic_search, getString(R.string.settings_clear_search)) {
            clearLocalData(1)
        }
        addActionRow(body, R.drawable.ic_favorite, getString(R.string.settings_clear_favorites)) {
            clearLocalData(2)
        }
        addActionRow(body, R.drawable.ic_action_clear, getString(R.string.settings_clear_taxonomy)) {
            clearLocalData(3)
        }
    }

    private fun switchToDevices() {
        devicesMode = true
        clearOptionsMode = false
        item = null
        loadedSources = null
        detailJob?.cancel()
        view?.let(::renderDevices)
    }

    private fun renderDevices(root: View) {
        root.findViewById<ImageView>(R.id.moreSheetArtwork).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetSubtitle).visibility = View.GONE
        root.findViewById<LinearLayout>(R.id.moreSheetMeta).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetTitle).apply {
            text = getString(R.string.settings_devices_title)
            (parent as? View)?.let { header ->
                (header.layoutParams as? ViewGroup.MarginLayoutParams)?.let {
                    it.marginStart = 0
                    header.layoutParams = it
                }
            }
        }
        setHeaderBackAction(onClick = null)
        val body = content ?: return
        body.removeAllViews()
        devicesList = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL }
        body.addView(devicesList, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        devicesRefreshButton = TextView(requireContext()).apply {
            text = getString(R.string.settings_devices_refresh)
            textSize = 14f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(0xFFF5F5F7.toInt())
            gravity = android.view.Gravity.CENTER
            minHeight = dp(48)
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = dp(10).toFloat()
                setColor(0xFF30313A.toInt())
                setStroke(dp(1), 0x44FFFFFF)
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { loadDevices() }
        }
        body.addView(devicesRefreshButton, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(48)
        ).apply { topMargin = dp(14) })
        renderDeviceRows()
        loadDevices()
    }

    private fun renderDeviceRows(message: String? = null) {
        val list = devicesList ?: return
        list.removeAllViews()
        if (message != null || devices.isEmpty()) {
            list.addView(TextView(requireContext()).apply {
                text = message ?: getString(R.string.settings_devices_empty)
                textSize = 14f
                setTextColor(0xFFBFC0C8.toInt())
                setPadding(dp(8), dp(18), dp(8), dp(18))
                gravity = android.view.Gravity.CENTER
            })
            return
        }
        val currentDid = AuthSessionStore.deviceId(requireContext())
        devices.forEach { device ->
            val isCurrent = device.is_current || device.did == currentDid
            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutDirection = View.LAYOUT_DIRECTION_LOCALE
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPaddingRelative(dp(12), dp(12), dp(12), dp(12))
                background = android.graphics.drawable.GradientDrawable().apply {
                    cornerRadius = dp(12).toFloat()
                    setColor(if (isCurrent) 0x1429B765 else 0x0AFFFFFF)
                    setStroke(dp(1), if (isCurrent) 0x6629B765 else 0x22FFFFFF)
                }
            }
            val type = (device.device_type ?: device.device_label.orEmpty()).lowercase()
            val iconRes = when {
                type.contains("tv") || type.contains("smart") || type.contains("webos") ||
                    type.contains("tizen") -> R.drawable.ic_device_tv
                type.contains("web") || type.contains("desktop") || type.contains("browser") ||
                    type.contains("pc") -> R.drawable.ic_device_desktop
                else -> R.drawable.ic_device_phone
            }
            row.addView(ImageView(requireContext()).apply {
                setImageResource(iconRes)
                setColorFilter(0xFFD0D2DA.toInt())
                layoutParams = LinearLayout.LayoutParams(dp(28), dp(28)).apply {
                    marginEnd = dp(12)
                }
            })
            val info = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                layoutDirection = View.LAYOUT_DIRECTION_LOCALE
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            info.addView(TextView(requireContext()).apply {
                text = buildString {
                    append(device.device_label?.takeIf { it.isNotBlank() }
                        ?: device.device_type?.takeIf { it.isNotBlank() }
                        ?: getString(R.string.settings_devices))
                    if (isCurrent) append(" · ").append(getString(R.string.settings_device_this_device))
                }
                textSize = 14f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setTextColor(0xFFF1F1F4.toInt())
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                textAlignment = View.TEXT_ALIGNMENT_VIEW_START
                gravity = android.view.Gravity.CENTER_VERTICAL or android.view.Gravity.START
            })
            val metaParts = mutableListOf<String>()
            device.device_type?.takeIf { it.isNotBlank() }?.let(metaParts::add)
            device.ip?.takeIf { it.isNotBlank() }?.let {
                metaParts.add(getString(R.string.settings_device_ip, it))
            }
            device.last_active?.takeIf { it > 0L }?.let {
                val date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                    .format(Date(it * 1000L))
                metaParts.add(getString(R.string.settings_device_last_active, date))
            }
            info.addView(TextView(requireContext()).apply {
                text = metaParts.joinToString(" · ")
                textSize = 11f
                setTextColor(0xFF9B9DA8.toInt())
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
                textAlignment = View.TEXT_ALIGNMENT_VIEW_START
                gravity = android.view.Gravity.START
                setPaddingRelative(0, dp(4), 0, 0)
            })
            row.addView(info)
            if (isCurrent) {
                row.addView(TextView(requireContext()).apply {
                    text = getString(R.string.settings_device_current)
                    textSize = 11f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    setTextColor(0xFF39C978.toInt())
                    setPadding(dp(10), dp(6), dp(10), dp(6))
                    background = android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                        cornerRadius = dp(30).toFloat()
                        setColor(0x2229B765)
                        setStroke(dp(1), 0x6639C978)
                    }
                })
            } else {
                row.addView(TextView(requireContext()).apply {
                    text = getString(R.string.settings_device_sign_out)
                    textSize = 12f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    setTextColor(0xFFFFD6D6.toInt())
                    gravity = android.view.Gravity.CENTER
                    setPadding(dp(10), dp(8), dp(10), dp(8))
                    background = android.graphics.drawable.GradientDrawable().apply {
                        cornerRadius = dp(8).toFloat()
                        setColor(0x447F1D1D)
                        setStroke(dp(1), 0x887F1D1D.toInt())
                    }
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { confirmRevokeDevice(device) }
                })
            }
            list.addView(row, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(9) })
        }
    }

    private fun loadDevices() {
        val context = context ?: return
        devicesRefreshButton?.apply {
            isEnabled = false
            alpha = 0.55f
            text = getString(R.string.settings_devices_loading)
        }
        renderDeviceRows(getString(R.string.settings_devices_loading))
        viewLifecycleOwner.lifecycleScope.launch {
            val token = AuthSessionManager.refreshSession(context)
            val response = if (token.isNullOrBlank()) null else runCatching {
                ApiClient.api.deviceAction(
                    authorization = "Bearer $token",
                    body = AuthRequest(
                        a = "list_devices",
                        did = AuthSessionStore.deviceId(context)
                    )
                )
            }.getOrNull()
            if (!isAdded || !devicesMode) return@launch
            devicesRefreshButton?.apply {
                isEnabled = true
                alpha = 1f
                text = getString(R.string.settings_devices_refresh)
            }
            val responseDevices = response?.devices
            if (response != null && response.error.isNullOrBlank() && responseDevices != null) {
                devices = responseDevices
                renderDeviceRows()
            } else {
                renderDeviceRows(getString(R.string.settings_devices_failed))
            }
        }
    }

    private fun confirmRevokeDevice(device: AuthDevice) {
        val targetDid = device.did?.takeIf { it.isNotBlank() } ?: return
        if (targetDid == AuthSessionStore.deviceId(requireContext()) || device.is_current) return
        val context = requireContext()
        val dialog = AlertDialog.Builder(context)
            .setTitle(R.string.settings_device_sign_out_title)
            .setMessage(R.string.settings_device_sign_out_message)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.settings_device_sign_out) { _, _ ->
                revokeDevice(targetDid)
            }
            .create()
        AppDialogStyle.apply(dialog, context, Color.parseColor("#B3261E"))
        dialog.show()
    }

    private fun revokeDevice(targetDid: String) {
        val context = context ?: return
        if (targetDid == AuthSessionStore.deviceId(context)) return
        viewLifecycleOwner.lifecycleScope.launch {
            val token = AuthSessionManager.refreshSession(context)
            val response = if (token.isNullOrBlank()) null else runCatching {
                ApiClient.api.deviceAction(
                    authorization = "Bearer $token",
                    body = AuthRequest(a = "revoke_device", did = targetDid)
                )
            }.getOrNull()
            if (!isAdded || !devicesMode) return@launch
            if (response?.ok == true) {
                devices = devices.filterNot { it.did == targetDid }
                renderDeviceRows()
                Toast.makeText(context, R.string.settings_device_signed_out, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, R.string.settings_device_sign_out_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearLocalData(action: Int) {
        val context = requireContext()
        viewLifecycleOwner.lifecycleScope.launch {
            val success = runCatching {
                when (action) {
                    0 -> PlaybackHistoryRepository(
                        DatabaseProvider.database().playbackHistoryDao()
                    ).clear()
                    1 -> SearchHistoryStore.clear(context)
                    2 -> DatabaseProvider.database().favoriteDao().clearAll()
                    3 -> TaxonomyRepository.clearCacheAndRefresh()
                }
            }.isSuccess
            if (!isAdded) return@launch
            val messageRes = when {
                !success -> R.string.settings_clear_failed
                action == 3 -> R.string.settings_clear_taxonomy_success
                else -> R.string.settings_clear_success
            }
            showMessage(getString(messageRes))
            dismiss()
        }
    }

    private fun switchToClearOptions() {
        clearOptionsMode = true
        item = null
        loadedSources = null
        detailJob?.cancel()
        view?.let(::renderClearOptions)
    }

    private fun render(root: View, fetchDetails: Boolean = true) {
        val data = item ?: return
        root.findViewById<TextView>(R.id.moreSheetTitle).text = data.title
        val subtitleView = root.findViewById<TextView>(R.id.moreSheetSubtitle)
        subtitleView.text = getString(
            when (data.type) {
                AccountContentType.SONG.apiKey -> ir.scorika.core.R.string.Song
                AccountContentType.BOOK.apiKey -> ir.scorika.core.R.string.Book
                AccountContentType.AUTHOR.apiKey -> ir.scorika.core.R.string.Author
                else -> ir.scorika.core.R.string.More
            }
        )
        bindCatalogCounts(root, data)

        val artworkView = root.findViewById<ShapeableImageView>(R.id.moreSheetArtwork)
        val isBook = data.type == AccountContentType.BOOK.apiKey
        val isAuthor = data.type == AccountContentType.AUTHOR.apiKey
        val artworkSize = dp(64)
        artworkView.layoutParams = artworkView.layoutParams.apply {
            width = if (isBook) dp(48) else artworkSize
            height = artworkSize
        }
        artworkView.scaleType = ImageView.ScaleType.CENTER_CROP
        artworkView.shapeAppearanceModel = com.google.android.material.shape.ShapeAppearanceModel
            .builder(
                requireContext(),
                0,
                if (isAuthor) R.style.CircleImage else R.style.SquareImage
            )
            .build()

        val artworkPlaceholder = when (data.type) {
            AccountContentType.BOOK.apiKey -> ir.scorika.core.R.drawable.bg_placeholder_book
            AccountContentType.AUTHOR.apiKey -> ir.scorika.core.R.drawable.bg_placeholder_author
            else -> ir.scorika.core.R.drawable.bg_placeholder_song
        }
        CardPlaceholders.loadArtwork(
            target = artworkView,
            url = data.artwork,
            placeholder = requireNotNull(requireContext().getDrawable(artworkPlaceholder)).mutate(),
            circle = isAuthor,
            width = if (isBook) dp(48) else artworkSize,
            height = artworkSize,
        )

        setHeaderBackAction(onClick = null)
        val body = content ?: return
        body.orientation = LinearLayout.VERTICAL
        body.removeAllViews()

        renderMenu(body, data)
        loadRelatedCatalogRows(item ?: data, body)

        val contentView = root.findViewById<View>(R.id.moreSheetCard)
        contentView.alpha = 0f
        contentView.translationY = 18f * resources.displayMetrics.density
        contentView.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(220L)
            .start()

        if (fetchDetails && loadedSources == null) loadTrackDetails(data, root)
    }

    private fun bindCatalogCounts(root: View, data: ItemData) {
        val countsContainer = root.findViewById<LinearLayout>(R.id.moreSheetMeta)
        countsContainer.removeAllViews()
        countsContainer.visibility = View.GONE

        val numberFormat = java.text.NumberFormat.getIntegerInstance()
        val entries = when (data.type) {
            AccountContentType.BOOK.apiKey -> listOf(
                data.songCount to ir.scorika.core.R.drawable.ic_song
            )
            AccountContentType.AUTHOR.apiKey -> listOf(
                data.songCount to ir.scorika.core.R.drawable.ic_song,
                data.bookCount to ir.scorika.core.R.drawable.ic_book
            )
            else -> emptyList()
        }.filter { (count, _) -> count != null && count > 0 }

        if (entries.isEmpty()) return

        val separator = TextView(requireContext()).apply {
            text = "·"
            setTextColor(0xFF99FFFFFF.toInt())
            textSize = 13f
            gravity = android.view.Gravity.CENTER
            includeFontPadding = false
        }
        countsContainer.addView(
            separator,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = dp(7)
                marginEnd = dp(7)
            }
        )

        entries.forEachIndexed { index, (count, iconRes) ->
            if (index > 0) {
                countsContainer.addView(
                    View(requireContext()),
                    LinearLayout.LayoutParams(dp(10), 1)
                )
            }
            val countView = TextView(requireContext()).apply {
                text = numberFormat.format(count)
                setTextColor(0xFF99FFFFFF.toInt())
                textSize = 12f
                gravity = android.view.Gravity.CENTER_VERTICAL
                includeFontPadding = false
            }
            countsContainer.addView(
                countView,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )

            val icon = ImageView(requireContext()).apply {
                setImageResource(iconRes)
                imageTintList = android.content.res.ColorStateList.valueOf(0xFF99FFFFFF.toInt())
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            countsContainer.addView(
                icon,
                LinearLayout.LayoutParams(dp(14), dp(14)).apply {
                    marginStart = dp(3)
                }
            )
        }
        countsContainer.visibility = View.VISIBLE
    }

    private data class LoadedDetails(
        val title: String,
        val artwork: String?,
        val sources: List<MediaSource>,
        val playCount: Long?,
        val release: String?,
        val relatedBookIds: List<String>,
        val relatedAuthorIds: List<String>,
        val seller: List<Seller>,
        val audioPath: String?,
        val bookCount: Int? = null,
        val songCount: Int? = null
    )

    private fun loadTrackDetails(data: ItemData, root: View) {
        detailJob?.cancel()
        detailJob = viewLifecycleOwner.lifecycleScope.launch {
            val details = try {
                when (data.type) {
                    AccountContentType.SONG.apiKey -> {
                        val repository = SongRepository()
                        val song = try {
                            repository.getByIds(listOf(data.id), requireFull = true).single()
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            repository.getByIds(listOf(data.id)).singleOrNull() ?: return@launch
                        }
                        LoadedDetails(
                            title = song.title,
                            artwork = song.thumb,
                            sources = song.sources,
                            playCount = song.meta?.ncp,
                            release = song.meta?.rls,
                            relatedBookIds = song.bookIds,
                            relatedAuthorIds = song.authorIds,
                            seller = song.seller,
                            audioPath = song.meta?.adu
                        )
                    }
                    AccountContentType.BOOK.apiKey -> {
                        val repository = BookRepository()
                        val cached = repository.getByIds(listOf(data.id)).singleOrNull()
                        val book = try {
                            repository.getBook(data.id)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            cached ?: return@launch
                        }
                        LoadedDetails(
                            title = book.title,
                            artwork = ImageResolver.book(book.meta),
                            sources = emptyList(),
                            playCount = null,
                            release = null,
                            relatedBookIds = emptyList(),
                            relatedAuthorIds = book.authorIds,
                            seller = book.seller,
                            audioPath = book.meta["adu"] as? String,
                            songCount = SongRepository().getByIds(book.songIds).size
                        )
                    }
                    AccountContentType.AUTHOR.apiKey -> {
                        val author = AuthorRepository().getAuthor(data.id)
                        val books = BookRepository().getByIds(author.bookIds)
                        // Match Collection Detail: count only Songs explicitly related to this Author.
                        val songs = SongRepository().getByIds(author.songIds)
                            .filter { author.id in it.authorIds }
                        LoadedDetails(
                            title = author.title,
                            artwork = ImageResolver.author(author.meta),
                            sources = emptyList(),
                            playCount = null,
                            release = null,
                            relatedBookIds = author.bookIds,
                            relatedAuthorIds = emptyList(),
                            seller = emptyList(),
                            audioPath = null,
                            bookCount = books.size,
                            songCount = songs.size
                        )
                    }
                    else -> null
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                null
            } ?: return@launch

            if (item?.id != data.id || !isAdded || view == null) return@launch
            loadedSources = details.sources
            item = data.copy(
                title = details.title.ifBlank { data.title },
                artwork = details.artwork?.takeIf { it.isNotBlank() } ?: data.artwork,
                playCount = data.playCount ?: details.playCount,
                bookCount = data.bookCount ?: details.bookCount,
                songCount = data.songCount ?: details.songCount,
                release = data.release ?: details.release,
                relatedBookIds = data.relatedBookIds.ifEmpty { details.relatedBookIds },
                relatedAuthorIds = data.relatedAuthorIds.ifEmpty { details.relatedAuthorIds },
                seller = data.seller.ifEmpty { details.seller },
                audioPath = data.audioPath ?: details.audioPath
            )
            render(root, fetchDetails = false)
            if (openSellersOnLoad) {
                openSellersOnLoad = false
                val updated = item ?: data
                if (updated.seller.any { !it.url.isNullOrBlank() }) {
                    content?.let { showRelatedSellers(updated, it) }
                }
            }
        }
    }



    /** One canonical More menu for Songs, Books, and Authors. */
    private fun renderMenu(
        body: LinearLayout,
        data: ItemData,
        type: AccountContentType
    ) {
        val mediaId = data.id.toLongOrNull()
        val bookmarkRow = addActionRow(body, R.drawable.ic_bookmark_outline, getString(R.string.collection_bookmark)) {
            if (mediaId == null || mediaId <= 0L) return@addActionRow
            viewLifecycleOwner.lifecycleScope.launch {
                val added = runCatching {
                    AccountFavoriteManager.toggle(requireContext(), mediaId, type)
                }.getOrElse {
                    showMessage(getString(R.string.more_action_failed))
                    return@launch
                }
                showMessage(getString(if (added) R.string.more_liked else R.string.more_unliked))
                body.removeAllViews()
                renderMenu(body, item ?: data, type)
                loadRelatedCatalogRows(item ?: data, body)
            }
        }
        if (mediaId != null && mediaId > 0L) {
            viewLifecycleOwner.lifecycleScope.launch {
                val bookmarked = runCatching {
                    AccountFavoriteManager.isFavorite(mediaId, type)
                }.getOrDefault(false)
                val icon = bookmarkRow.getChildAt(0) as? ImageView
                val label = bookmarkRow.getChildAt(1) as? TextView
                icon?.setImageResource(if (bookmarked) R.drawable.ic_bookmark else R.drawable.ic_bookmark_outline)
                label?.text = getString(if (bookmarked) R.string.collection_bookmarked else R.string.collection_bookmark)
            }
        }

        if (
            (type == AccountContentType.SONG || type == AccountContentType.BOOK) &&
            data.seller.any { !it.url.isNullOrBlank() }
        ) {
            addActionRow(
                body,
                ir.scorika.core.R.drawable.ic_seller,
                getString(ir.scorika.core.R.string.Buy)
            ) {
                showRelatedSellers(data, body)
            }
        }


        val audioPath = data.audioPath
            ?.trim()
            ?.takeIf(String::isNotEmpty)
            ?.takeIf {
                type == AccountContentType.BOOK || type == AccountContentType.SONG
            }
            ?.takeIf { AudioDownloadLink.fromRelativePath(it) != null }
        if (audioPath != null) {
            addActionRow(
                body,
                ir.scorika.core.R.drawable.ic_audio,
                getString(ir.scorika.core.R.string.audio_download_file)
            ) {
                openAudioDownload(audioPath)
            }
        }

        val destinationIcon = when (type) {
            AccountContentType.BOOK -> ir.scorika.core.R.drawable.ic_book
            AccountContentType.AUTHOR -> ir.scorika.core.R.drawable.ic_author
            AccountContentType.SONG -> ir.scorika.core.R.drawable.ic_song
        }
        val destinationTitle = when (type) {
            AccountContentType.BOOK -> getString(ir.scorika.core.R.string.more_go_to_book_title, data.title)
            AccountContentType.AUTHOR -> getString(ir.scorika.core.R.string.more_go_to_book_title, data.title)
            AccountContentType.SONG -> getString(ir.scorika.core.R.string.more_go_to_book_title, data.title)
        }
        addActionRow(body, destinationIcon, destinationTitle) {
            openAccountContentPage(data, type)
        }

        addActionRow(body, R.drawable.ic_share, getString(R.string.more_share)) {
            val shareText = data.title + "\nhttps://scorika.ir/" + type.apiKey + "/" + data.id
            val send = Intent(Intent.ACTION_SEND).apply {
                setType("text/plain")
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(send, getString(R.string.more_share)))
        }
        addActionRow(body, android.R.drawable.ic_dialog_alert, getString(R.string.more_report)) {
            showMessage(getString(R.string.more_report_unavailable))
        }
    }

    /**
     * Resolve the Song's related Books and Authors from Core repositories.
     * Book destinations use the Core book icon and the localized catalog title;
     * Authors are opened through a list, matching the previous Go to Artist flow.
     */
    private fun loadRelatedCatalogRows(data: ItemData, body: LinearLayout) {
        val bookIds = if (data.type == AccountContentType.SONG.apiKey) data.relatedBookIds else emptyList()
        val authorIds = if (
            data.type == AccountContentType.SONG.apiKey ||
            data.type == AccountContentType.BOOK.apiKey
        ) data.relatedAuthorIds else emptyList()
        relationsJob?.cancel()
        relationsJob = viewLifecycleOwner.lifecycleScope.launch {
            val books = if (bookIds.isEmpty()) emptyList() else runCatching {
                val repository = BookRepository()
                repository.ensureCachedByIds(bookIds)
                repository.getByIds(bookIds)
            }.getOrDefault(emptyList())
            val authors = if (authorIds.isEmpty()) emptyList() else runCatching {
                val repository = AuthorRepository()
                repository.ensureCachedByIds(authorIds)
                repository.getByIds(authorIds)
            }.getOrDefault(emptyList())

            if (!isAdded || view == null || item?.id != data.id) return@launch

            books.forEach { book ->
                val title = book.title.ifBlank { book.id }
                val row = addActionRow(
                    body,
                    ir.scorika.core.R.drawable.ic_book,
                    getString(ir.scorika.core.R.string.more_go_to_book_title, title)
                ) {
                    val host = activity as? MainActivity ?: return@addActionRow
                    dismiss()
                    host.window.decorView.post { host.openBook(book.id) }
                }
                body.removeView(row)
                body.addView(row, (body.childCount - 2).coerceAtLeast(0))
            }

            if (authors.isNotEmpty()) {
                val authorsRow = addActionRow(
                    body,
                    ir.scorika.core.R.drawable.ic_author,
                    getString(ir.scorika.core.R.string.more_go_to_authors)
                ) {
                    showRelatedAuthors(data, body, authors)
                }
                body.removeView(authorsRow)
                body.addView(authorsRow, (body.childCount - 2).coerceAtLeast(0))
            }

        }
    }

    private fun showRelatedAuthors(
        data: ItemData,
        body: LinearLayout,
        authors: List<Author>
    ) {
        body.removeAllViews()
        setHeaderBackAction(reverseAfterLocalization = true) {
            body.removeAllViews()
            setHeaderBackAction(onClick = null)
            renderMenu(body, data)
            loadRelatedCatalogRows(data, body)
        }
        addSectionTitle(body, getString(ir.scorika.core.R.string.more_go_to_authors))
        authors.forEach { author ->
            val title = author.title.ifBlank { author.id }
            addActionRow(body, ir.scorika.core.R.drawable.ic_author, title) {
                val host = activity as? MainActivity ?: return@addActionRow
                dismiss()
                host.window.decorView.post { host.openAuthor(author.id) }
            }
        }
    }

    private fun showRelatedSellers(data: ItemData, body: LinearLayout) {
        relationsJob?.cancel()
        relationsJob = null
        val sellers = data.seller.filter { !it.url.isNullOrBlank() }
        body.removeAllViews()
        setHeaderBackAction {
            body.removeAllViews()
            setHeaderBackAction(onClick = null)
            renderMenu(body, data)
            loadRelatedCatalogRows(data, body)
        }
        addSectionTitle(body, getString(ir.scorika.core.R.string.Sellers))
        if (sellers.isEmpty()) {
            addInfoRow(body, getString(R.string.more_no_sellers), null)
            return
        }
        sellers.forEach { seller ->
            addActionRow(
                body,
                ir.scorika.core.R.drawable.ic_seller,
                localizedSellerName(seller)
            ) {
                openSeller(seller)
            }
        }
    }

    private fun localizedSellerName(seller: Seller): String {
        val language = resources.configuration.locales[0].language
        return seller.name[language]?.takeIf(String::isNotBlank)
            ?: seller.name["en"]?.takeIf(String::isNotBlank)
            ?: seller.name.values.firstOrNull(String::isNotBlank)
            ?: seller.url?.let { Uri.parse(it).host }?.takeIf(String::isNotBlank)
            ?: getString(ir.scorika.core.R.string.Sellers)
    }

    private fun openAudioDownload(relativePath: String?) {
        val uri = AudioDownloadLink.fromRelativePath(relativePath)
        if (uri == null) {
            showMessage(getString(R.string.more_buy_open_failed))
            return
        }
        try {
            dismiss()
            AudioDownloadLink.openLandingPage(requireContext(), uri)
        } catch (_: Exception) {
            showMessage(getString(R.string.more_buy_open_failed))
        }
    }

    private fun openSeller(seller: Seller) {
        val url = seller.url?.takeIf(String::isNotBlank) ?: return
        try {
            val baseUri = Uri.parse(url)
            if (baseUri.scheme != "https" && baseUri.scheme != "http") {
                showMessage(getString(R.string.more_buy_open_failed))
                return
            }
            // Android's Uri.Builder uses appendQueryParameter (there is no
            // setQueryParameter). Remove any previous source value first so the
            // Scorika attribution is present exactly once while other query data
            // and repeated parameters remain unchanged.
            val uriBuilder = baseUri.buildUpon().clearQuery()
            baseUri.queryParameterNames.forEach { name ->
                if (!name.equals("utm_source", ignoreCase = true)) {
                    baseUri.getQueryParameters(name).forEach { value ->
                        uriBuilder.appendQueryParameter(name, value)
                    }
                }
            }
            val attributedUri = uriBuilder
                .appendQueryParameter("utm_source", "scorika")
                .build()
            dismiss()
            startActivity(Intent(Intent.ACTION_VIEW, attributedUri))
        } catch (_: Exception) {
            showMessage(getString(R.string.more_buy_open_failed))
        }
    }

    private fun openAccountContentPage(data: ItemData, type: AccountContentType) {
        val host = activity as? MainActivity ?: return
        val autoPlay = if (type == AccountContentType.SONG) {
            MusicXmlAutoPlayPreferences.isEnabled(requireContext())
        } else false
        dismiss()
        host.window.decorView.post {
            when (type) {
                AccountContentType.BOOK -> host.openBook(data.id)
                AccountContentType.AUTHOR -> host.openAuthor(data.id)
                AccountContentType.SONG -> host.openSongMusicXmlPlayer(data.id, data.title, autoPlay)
            }
        }
    }

    private fun renderMenu(body: LinearLayout, data: ItemData) {
        val accountType = AccountContentType.fromApiKey(data.type) ?: return
        renderMenu(body, data, accountType)
    }


    private fun setHeaderBackAction(
        reverseAfterLocalization: Boolean = false,
        onClick: (() -> Unit)? = null
    ) {
        view?.findViewById<ImageView>(R.id.moreSheetBackButton)?.apply {
            // The drawable is auto-mirrored for the selected app language.
            // The Authors subpage intentionally reverses that localized result.
            scaleX = if (reverseAfterLocalization && onClick != null) -1f else 1f
            visibility = if (onClick == null) View.GONE else View.VISIBLE
            setOnClickListener { onClick?.invoke() }
        }
    }

    private fun addSourceRow(
        parent: LinearLayout,
        quality: String,
        selected: Boolean,
        actionIcon: Int,
        onClick: () -> Unit
    ): LinearLayout {
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            isClickable = true
            minimumHeight = dp(56)
            setPadding(dp(10), dp(10), dp(10), dp(10))
            applyTouchRipple(this)
        }
        row.addView(TextView(requireContext()).apply {
            text = quality
            textSize = 11f
            setTextColor(0xFFE5E7EB.toInt())
            setPadding(dp(8), dp(5), dp(8), dp(5))
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = dp(7).toFloat()
                setColor(0x33FFFFFF)
                setStroke(dp(1), 0x55FFFFFF)
            }
        })
        row.addView(ImageView(requireContext()).apply {
            setImageResource(if (selected) R.drawable.ic_more_check else actionIcon)
            setColorFilter(if (selected) 0xFF80CBC4.toInt() else 0xFFBFC5CE.toInt())
            layoutParams = LinearLayout.LayoutParams(dp(22), dp(22)).apply {
                marginStart = dp(10)
            }
        })
        row.setOnClickListener { onClick() }
        parent.addView(row, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(4)
        })
        return row
    }

    private fun addActionRow(
        parent: LinearLayout,
        iconRes: Int,
        label: String,
        onClick: () -> Unit
    ): LinearLayout {
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_LOCALE
            gravity = android.view.Gravity.CENTER_VERTICAL
            isClickable = true
            minimumHeight = dp(52)
            setPaddingRelative(dp(12), dp(10), dp(12), dp(10))
            applyTouchRipple(this)

            addView(ImageView(context).apply {
                setImageResource(iconRes)
                setColorFilter(0xFF9697A1.toInt())
                layoutParams = LinearLayout.LayoutParams(dp(26), dp(26)).apply {
                    // Keep the icon-to-label gap on the logical end side in both RTL and LTR.
                    marginEnd = dp(14)
                }
            })

            addView(TextView(context).apply {
                text = label
                textSize = 17f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setTextColor(0xFFF5F5F7.toInt())
                gravity = android.view.Gravity.CENTER_VERTICAL or android.view.Gravity.START
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            })
        }
        row.setOnClickListener { onClick() }
        parent.addView(row, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(2)
        })
        return row
    }

    private fun applyTouchRipple(view: View) {
        val attributes = requireContext().obtainStyledAttributes(
            intArrayOf(android.R.attr.selectableItemBackground)
        )
        val ripple = attributes.getDrawable(0)
        attributes.recycle()
        view.background = ripple
    }

    private fun renderPlaybackSources(data: ItemData, body: LinearLayout) {
        body.removeAllViews()
        setHeaderBackAction {
            body.removeAllViews()
            setHeaderBackAction(onClick = null)
            renderMenu(body, data)
        }
        addSectionTitle(body, getString(R.string.more_playback_sources))
        val media = PlayerManager.getCurrentMedia()
        val sources = media?.sources.orEmpty()
        val selectedUrl = PlayerState.playbackInfo.value.selectedSource?.url
        if (sources.isEmpty()) {
            addInfoRow(body, getString(R.string.more_no_sources), null)
            return
        }
        sources.forEachIndexed { index, source ->
            val selected = source.url == selectedUrl
            val bit = source.bit?.toIntOrNull() ?: 0
            val quality = if (bit <= 0) {
                source.type ?: getString(R.string.more_source_number, index + 1)
            } else {
                bit.toString() + "k"
            }
            val row = addSourceRow(body, quality, selected, R.drawable.ic_disk) {
                if (!selected) {
                    PlayerManager.switchToSource(source)
                    dismiss()
                }
            }
            row.alpha = if (selected) 1f else 0.86f
        }
    }

    private fun showDownloadSources(data: ItemData, body: LinearLayout) {
        body.removeAllViews()
        setHeaderBackAction {
            body.removeAllViews()
            setHeaderBackAction(onClick = null)
            renderMenu(body, data)
        }
        addSectionTitle(body, getString(R.string.more_download_sources))
        viewLifecycleOwner.lifecycleScope.launch {
            val sources = runCatching { loadSources(data) }
                .getOrDefault(emptyList())
                .sortedByDescending { it.bit?.toIntOrNull() ?: 0 }
            if (item?.id != data.id || !isAdded) return@launch
            if (sources.isEmpty()) {
                addInfoRow(body, getString(R.string.more_no_sources), null)
                return@launch
            }
            sources.forEachIndexed { index, source ->
                val bit = source.bit?.toIntOrNull() ?: 0
                val quality = if (bit <= 0) {
                    source.type ?: getString(R.string.more_source_number, index + 1)
                } else {
                    bit.toString() + "k"
                }
                addSourceRow(body, quality, false, R.drawable.ic_download) {
                    downloadSource(source, data, index)
                }
            }
        }
    }

    private suspend fun loadSources(data: ItemData): List<MediaSource> {
        return if (data.type == "song") {
            SongRepository().getByIds(listOf(data.id), requireFull = true).single().sources
        } else emptyList()
    }

    private fun downloadSource(source: MediaSource, data: ItemData, index: Int) {
        if (
            Build.VERSION.SDK_INT <= 28 &&
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingDownload = Triple(source, data, index)
            storagePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            return
        }
        enqueueDownload(source, data, index)
    }

    private fun enqueueDownload(source: MediaSource, data: ItemData, index: Int) {
        try {
            val base = data.title.ifBlank { "scorika-" + data.id }
            val safeBase = base.filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '_' }
                .trim().ifBlank { "scorika-" + data.id }
            val filename = safeBase + "-" + (source.bit ?: index.toString()) + ".mp3"
            val request = DownloadManager.Request(Uri.parse(source.url))
                .setTitle(base)
                .setDescription(getString(R.string.more_download))
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setAllowedOverMetered(true)
                .setDestinationInExternalPublicDir(
                    android.os.Environment.DIRECTORY_DOWNLOADS,
                    filename
                )
            val manager = requireContext().getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
            showMessage(getString(R.string.more_download_started))
            dismiss()
        } catch (_: Exception) {
            showMessage(getString(R.string.more_download_failed))
        }
    }

    private fun bodyRefresh() {
        val root = view ?: return
        render(root)
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun addSectionTitle(parent: LinearLayout, title: String) {
        parent.addView(TextView(requireContext()).apply {
            text = title
            setTextColor(0x99FFFFFF.toInt())
            textSize = 12f
            setPadding(0, dp(14), 0, dp(6))
        })
    }

    private fun addInfoRow(parent: LinearLayout, label: String, onClick: (() -> Unit)?) {
        parent.addView(TextView(requireContext()).apply {
            text = label
            textSize = 14f
            setTextColor(0xFFF5F5F7.toInt())
            setPadding(dp(12), dp(12), dp(12), dp(12))
            if (onClick != null) {
                isClickable = true
                applyTouchRipple(this)
                setOnClickListener { onClick() }
            }
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun readItem(bundle: Bundle): ItemData = ItemData(
        id = bundle.getString(ARG_ID).orEmpty(),
        title = bundle.getString(ARG_TITLE).orEmpty(),
        artwork = bundle.getString(ARG_ARTWORK),
        type = bundle.getString(ARG_TYPE).orEmpty(),
        playCount = (bundle.get(ARG_PLAY_COUNT) as? Number)?.toLong(),
        bookCount = (bundle.get(ARG_BOOK_COUNT) as? Number)?.toInt(),
        songCount = (bundle.get(ARG_SONG_COUNT) as? Number)?.toInt(),
        release = bundle.getString(ARG_RELEASE),
        relatedBookIds = bundle.getStringArrayList(ARG_RELATED_BOOK_IDS).orEmpty(),
        audioPath = bundle.getString(ARG_AUDIO_PATH),
        relatedAuthorIds = bundle.getStringArrayList(ARG_RELATED_AUTHOR_IDS).orEmpty(),
    )

    private fun updateItemForDownload(next: ItemData) {
        item = next
        downloadMode = true
        clearOptionsMode = false
        devicesMode = false
        loadedSources = null
        detailJob?.cancel()
        view?.let(::renderDownload)
    }

    private fun updateItemForPlaybackSources(next: ItemData) {
        item = next
        playbackSourcesMode = true
        downloadMode = false
        clearOptionsMode = false
        devicesMode = false
        loadedSources = null
        detailJob?.cancel()
        view?.let { root ->
            render(root, fetchDetails = false)
            content?.let { renderPlaybackSources(next, it) }
        }
    }

    private fun updateItem(next: ItemData) {
        item = next
        loadedSources = null
        detailJob?.cancel()
        relationsJob?.cancel()
        view?.let { root ->
            val card = root.findViewById<View>(R.id.moreSheetCard)
            card.animate().cancel()
            card.alpha = 0f
            card.translationY = dp(12).toFloat()
            render(root)
        }
    }

    companion object {
        private const val TAG = "scorika_more_sheet"
        const val RESULT_FOLLOWED = "followed"
        const val RESULT_TRACK_INSTRUMENT = "track_instrument_selected"
        const val RESULT_TRACK_ID = "track_id"
        const val RESULT_TRACK_PROGRAM = "track_program"

        private const val KEY_SAVED_ITEM = "saved_more_item"
        private const val KEY_CLEAR_OPTIONS = "saved_clear_options"
        private const val KEY_DEVICES = "saved_devices_mode"
        private const val KEY_DOWNLOAD = "saved_download_mode"
        private const val KEY_PLAYBACK_SOURCES = "saved_playback_sources_mode"
        private const val KEY_INSTRUMENT_MODE = "saved_instrument_mode"
        private const val KEY_SOUNDFONT_MODE = "saved_soundfont_mode"
        private const val KEY_TRACK_INSTRUMENT_MODE = "saved_track_instrument_mode"
        private const val KEY_INSTRUMENT_TRACK_ID = "saved_instrument_track_id"
        private const val KEY_SELECTED_TRACK_PROGRAM = "saved_selected_track_program"
        private const val KEY_NAVIGATION_MENU = "saved_navigation_menu_mode"
        private const val KEY_OPEN_SELLERS = "saved_open_sellers"
        private const val ARG_CLEAR_OPTIONS = "clear_options"
        private const val ARG_DEVICES = "devices_mode"
        private const val ARG_DOWNLOAD = "download_mode"
        private const val ARG_PLAYBACK_SOURCES = "playback_sources_mode"
        private const val ARG_INSTRUMENT_MODE = "instrument_mode"
        private const val ARG_SOUNDFONT_MODE = "soundfont_mode"
        private const val ARG_TRACK_INSTRUMENT_MODE = "track_instrument_mode"
        private const val ARG_INSTRUMENT_TRACK_ID = "instrument_track_id"
        private const val ARG_SELECTED_TRACK_PROGRAM = "selected_track_program"
        private const val ARG_NAVIGATION_MENU = "navigation_menu_mode"
        private const val ARG_OPEN_SELLERS = "open_sellers"
        private const val ARG_ID = "item_id"
        private const val ARG_TITLE = "item_title"
        private const val ARG_ARTWORK = "item_artwork"
        private const val ARG_TYPE = "item_type"
        private const val ARG_PLAY_COUNT = "item_play_count"
        private const val ARG_BOOK_COUNT = "item_book_count"
        private const val ARG_SONG_COUNT = "item_song_count"
        private const val ARG_RELEASE = "item_release"
        private const val ARG_AUDIO_PATH = "item_audio_path"
        private const val ARG_RELATED_BOOK_IDS = "related_book_ids"
        private const val ARG_RELATED_AUTHOR_IDS = "related_author_ids"

        private fun bundleFor(item: ItemData) = bundleOf(
            ARG_ID to item.id,
            ARG_TITLE to item.title,
            ARG_ARTWORK to item.artwork,
            ARG_TYPE to item.type,
            ARG_PLAY_COUNT to item.playCount,
            ARG_BOOK_COUNT to item.bookCount,
            ARG_SONG_COUNT to item.songCount,
            ARG_RELEASE to item.release,
            ARG_AUDIO_PATH to item.audioPath,
            ARG_RELATED_BOOK_IDS to ArrayList(item.relatedBookIds),
            ARG_RELATED_AUTHOR_IDS to ArrayList(item.relatedAuthorIds),
        )

        private fun from(item: PlaybackItem): ItemData {
            val info = PlayerState.playbackInfo.value
            val isCurrent = item.id == info.mediaId || item.id == PlayerManager.getCurrentMedia()?.id
            return ItemData(
                id = item.publicId ?: item.id,
                title = item.title,
                artwork = item.artwork?.toString(),
                type = item.contentType.apiKey,
                playCount = item.playCount ?: if (isCurrent) info.metadata?.ncp else null,
                release = if (isCurrent) info.metadata?.rls else null,
                audioPath = if (isCurrent) info.metadata?.adu else null,
            )
        }

        fun showForCard(
            manager: FragmentManager,
            card: HomeCard,
            section: HomeSection
        ) {
            if (manager.isStateSaved || card.id.isBlank() || card.isLoadMore) return
            val type = when (card.catalogKind) {
                CatalogItemKind.SONG -> AccountContentType.SONG
                CatalogItemKind.BOOK -> AccountContentType.BOOK
                CatalogItemKind.AUTHOR -> AccountContentType.AUTHOR
                null -> when {
                    card.contentType == ContentType.SONG -> AccountContentType.SONG
                    section.source == ir.scorika.tv.playback.PlaybackSource.AUTHOR ||
                        section.id == "mobile_search_book" ||
                        section.id == "home_book" ||
                        section.id == "home_favorite_books" ||
                        section.id.startsWith("author_books_") -> AccountContentType.BOOK
                    section.id == "mobile_search_author" ||
                        section.id == "home_author" ||
                        section.id == "home_favorite_authors" ||
                        section.id == "book_authors" -> AccountContentType.AUTHOR
                    else -> null
                }
            } ?: return
            showAccountContent(
                manager, card.id, card.title, card.image, type,
                relatedBookIds = card.relatedBookIds,
                relatedAuthorIds = card.relatedAuthorIds
            )
        }

        fun showAccountContent(
            manager: FragmentManager,
            id: String,
            title: String,
            artwork: String?,
            type: AccountContentType,
            relatedBookIds: List<String> = emptyList(),
            relatedAuthorIds: List<String> = emptyList(),
            openSellers: Boolean = false
        ) {
            if (manager.isStateSaved || id.isBlank()) return
            val next = ItemData(
                id = id,
                title = title,
                artwork = artwork,
                type = type.apiKey,
                playCount = null,
                release = null,
                relatedBookIds = relatedBookIds,
                relatedAuthorIds = relatedAuthorIds
            )
            val current = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (current != null && current.isAdded) {
                current.openSellersOnLoad = openSellers
                current.updateItem(next)
            } else {
                MoreSheetDialogFragment().apply {
                    arguments = bundleFor(next).apply {
                        putBoolean(ARG_OPEN_SELLERS, openSellers)
                    }
                }.show(manager, TAG)
            }
        }

        fun showPlaybackSources(manager: FragmentManager, item: PlaybackItem) {
            if (manager.isStateSaved) return
            val next = from(item)
            val existing = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (existing != null && existing.isAdded) {
                existing.updateItemForPlaybackSources(next)
            } else {
                MoreSheetDialogFragment().apply {
                    arguments = bundleFor(next).apply {
                        putBoolean(ARG_PLAYBACK_SOURCES, true)
                    }
                }.show(manager, TAG)
            }
        }

        fun show(
            manager: FragmentManager,
            item: PlaybackItem,
            section: HomeSection? = null,
            index: Int = 0,
            originQueueToken: String? = null
        ) {
            if (manager.isStateSaved) return
            val next = from(item)
            val current = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (current != null && current.isAdded) {
                current.updateItem(next)
                return
            }
            MoreSheetDialogFragment().apply {
                arguments = bundleFor(next).apply {
                }
            }.show(manager, TAG)
        }

        fun showNavigationMenu(manager: FragmentManager) {
            if (manager.isStateSaved) return
            val current = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (current != null && current.isAdded) {
                if (current.navigationMenuMode) current.dismiss() else current.switchToNavigationMenu()
                return
            }
            MoreSheetDialogFragment().apply {
                arguments = bundleOf(ARG_NAVIGATION_MENU to true)
            }.show(manager, TAG)
        }

        fun showTrackInstrumentPicker(
            manager: FragmentManager,
            trackId: String,
            selectedProgram: Int
        ) {
            if (manager.isStateSaved) return
            val current = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (current != null && current.isAdded) {
                current.switchToTrackInstrumentPicker(trackId, selectedProgram)
                return
            }
            MoreSheetDialogFragment().apply {
                arguments = bundleOf(
                    ARG_TRACK_INSTRUMENT_MODE to true,
                    ARG_INSTRUMENT_TRACK_ID to trackId,
                    ARG_SELECTED_TRACK_PROGRAM to selectedProgram
                )
            }.show(manager, TAG)
        }

        fun showInstrumentOptions(
            manager: FragmentManager,
            trackId: String? = null,
            selectedProgram: Int = 0
        ) {
            if (manager.isStateSaved) return
            val current = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (current != null && current.isAdded) {
                current.switchToInstrumentOptions(trackId, selectedProgram)
                return
            }
            MoreSheetDialogFragment().apply {
                arguments = bundleOf(
                    ARG_INSTRUMENT_MODE to true,
                    ARG_INSTRUMENT_TRACK_ID to trackId,
                    ARG_SELECTED_TRACK_PROGRAM to selectedProgram
                )
            }.show(manager, TAG)
        }

        fun showSoundFonts(manager: FragmentManager) {
            if (manager.isStateSaved) return
            val current = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (current != null && current.isAdded) {
                current.switchToSoundFonts()
                return
            }
            MoreSheetDialogFragment().apply {
                arguments = bundleOf(
                    ARG_INSTRUMENT_MODE to true,
                    ARG_SOUNDFONT_MODE to true
                )
            }.show(manager, TAG)
        }

        fun showClearOptions(manager: FragmentManager) {
            if (manager.isStateSaved) return
            val current = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (current != null && current.isAdded) {
                current.switchToClearOptions()
                return
            }
            MoreSheetDialogFragment().apply {
                arguments = bundleOf(ARG_CLEAR_OPTIONS to true)
            }.show(manager, TAG)
        }

        fun showDevices(manager: FragmentManager) {
            if (manager.isStateSaved) return
            val current = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (current != null && current.isAdded) {
                current.switchToDevices()
                return
            }
            MoreSheetDialogFragment().apply {
                arguments = bundleOf(ARG_DEVICES to true)
            }.show(manager, TAG)
        }

        fun showCurrent(manager: FragmentManager) {
            val info = PlayerState.playbackInfo.value
            val current = PlaybackManager.currentItem.value
            val item = current ?: PlaybackItem(
                id = info.mediaId ?: return,
                publicId = info.mediaId,
                title = info.title,
                artwork = info.artwork,
                contentType = ContentType.SONG
            )
            show(manager, item)
        }

        fun showDownloadCurrent(manager: FragmentManager) {
            if (manager.isStateSaved) return
            val info = PlayerState.playbackInfo.value
            val current = PlaybackManager.currentItem.value
            val playbackItem = current ?: PlaybackItem(
                id = info.mediaId ?: return,
                publicId = info.mediaId,
                title = info.title,
                artwork = info.artwork,
                contentType = ContentType.SONG
            )
            val next = from(playbackItem)
            val existing = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (existing != null && existing.isAdded) {
                existing.updateItemForDownload(next)
            } else {
                MoreSheetDialogFragment().apply {
                    arguments = bundleFor(next).apply { putBoolean(ARG_DOWNLOAD, true) }
                }.show(manager, TAG)
            }
        }

    }
}

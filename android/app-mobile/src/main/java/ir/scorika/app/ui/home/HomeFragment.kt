package ir.scorika.app.ui.home

import android.content.res.Configuration
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.view.isVisible
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import ir.scorika.app.MainActivity
import ir.scorika.app.R
import ir.scorika.app.databinding.FragmentHomeBinding
import ir.scorika.app.ui.MusicXmlAutoPlayPreferences
import ir.scorika.app.ui.MoreSheetDialogFragment
import ir.scorika.app.ui.instruments.CPianoOctaveControlView
import ir.scorika.app.ui.instruments.CPianoOctavePreferences
import ir.scorika.app.ui.player.PlaybackStarter
import ir.scorika.app.ui.player.AdvertisePlayerActivity
import ir.scorika.core.audio.AudioEngineHolder
import ir.scorika.core.instruments.CPianoView
import ir.scorika.core.instruments.InstrumentQuickAccessView
import ir.scorika.core.instruments.QuickInstrument
import ir.scorika.core.instruments.NoteListener
import ir.scorika.core.data.local.ContentType
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private val viewModel: HomeViewModel by activityViewModels()
    private var shortcutsAdapter: LibraryShortcutsAdapter? = null
    private var landscapeShortcutsAdapter: LibraryShortcutsAdapter? = null
    private var homeSectionsAdapter: SectionAdapter? = null
    private var sectionsView: RecyclerView? = null
    private var landscapePiano: CPianoView? = null
    private var pianoSizeGlobalLayoutListener: ViewTreeObserver.OnGlobalLayoutListener? = null
    private var homePianoAdapter: HomePianoAdapter? = null
    private var homeOctaveAdapter: HomeOctaveAdapter? = null
    private var homeInstrumentQuickAccessAdapter: HomeInstrumentQuickAccessAdapter? = null
    private var landscapeInstrumentQuickAccess: InstrumentQuickAccessView? = null
    private var selectedHomeProgram: Int = 0
    private var landscapeOctaveControl: CPianoOctaveControlView? = null
    private var selectedHomeOctave: Int = DEFAULT_OCTAVE
    private var orientationRefreshRunnable: Runnable? = null
    private var latestHomeSections: List<HomeSection> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentHomeBinding.bind(view)
        selectedHomeOctave = CPianoOctavePreferences.get(requireContext())
        val onCardClick: (HomeSection, Int) -> Unit = { section, index ->
            if (section.id == "home_advertise") {
                section.cards.getOrNull(index)?.let { card ->
                    startActivity(
                        Intent(requireContext(), AdvertisePlayerActivity::class.java)
                            .putExtra(AdvertisePlayerActivity.EXTRA_VIDEO_URL, card.videoUrl)
                            .putExtra(AdvertisePlayerActivity.EXTRA_BUY_URL, card.purchaseUrl)
                    )
                }
            } else if (section.style == CardStyle.CIRCLE) {
                section.cards.getOrNull(index)?.let { card ->
                    val host = activity as? MainActivity
                    if (section.id == "home_author") host?.openAuthor(card.id)
                    else host?.openAuthor(card.id)
                }
            } else {
                val card = section.cards.getOrNull(index)
                val type = card?.contentType
                if (card != null && type != null) {
                    when {
                        type == ContentType.SONG ->
                            (activity as? MainActivity)?.openSongMusicXmlPlayer(
                                card.id, card.title,
                                MusicXmlAutoPlayPreferences.isEnabled(requireContext())
                            )
                        type == ContentType.BOOK ||
                            card.catalogKind == CatalogItemKind.BOOK ||
                            section.id == "home_book" ->
                            (activity as? MainActivity)?.openBook(card.id)
                        else -> PlaybackStarter.open(requireContext(), section, index)
                    }
                } else if (card != null) {
                    when {
                        section.id == "home_book" || section.id == "home_favorite_books" ->
                        (activity as? MainActivity)?.openBook(card.id)
                    }
                }
            }
        }
        val onCardBuy: (HomeSection, Int) -> Unit = { section, index ->
            section.cards.getOrNull(index)?.purchaseUrl
                ?.takeIf(String::isNotBlank)
                ?.let { url ->
                    runCatching {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                }
        }
        val onCardMore: (HomeSection, Int) -> Unit = { section, index ->
            section.cards.getOrNull(index)?.let { card ->
                MoreSheetDialogFragment.showForCard(parentFragmentManager, card, section)
            }
        }
        val onSeeAll: (HomeSection) -> Unit = { section ->
            (activity as? MainActivity)?.openSection(section.id)
        }
        val sectionsAdapter = SectionAdapter(onCardClick, onCardBuy, onCardMore, onSeeAll, SectionAdapter.newCardPool())
        homeSectionsAdapter = sectionsAdapter

        val onShortcutClick: (LibraryCategory) -> Unit = { category ->
            (activity as? MainActivity)?.openSection(category.sectionId)
        }
        val portraitShortcuts = LibraryShortcutsAdapter(onClick = onShortcutClick)
        val landscapeShortcuts = LibraryShortcutsAdapter(onClick = onShortcutClick)
        shortcutsAdapter = portraitShortcuts
        landscapeShortcutsAdapter = landscapeShortcuts

        val brandAdapter = HomeBrandAdapter()
        val pianoAdapter = HomePianoAdapter(selectedHomeOctave)
        homePianoAdapter = pianoAdapter
        val octaveAdapter = HomeOctaveAdapter(selectedHomeOctave, ::updateHomeOctave)
        homeOctaveAdapter = octaveAdapter
        val instrumentQuickAccessAdapter = HomeInstrumentQuickAccessAdapter { instrument ->
            selectedHomeProgram = instrument.program
        }
        homeInstrumentQuickAccessAdapter = instrumentQuickAccessAdapter
        sectionsView = binding.sections
        binding.sections.itemAnimator = null
        binding.sections.layoutManager = LinearLayoutManager(requireContext())
        binding.sections.adapter = ConcatAdapter(
            brandAdapter, pianoAdapter, instrumentQuickAccessAdapter, octaveAdapter, portraitShortcuts, sectionsAdapter
        )
        val pianoSizeListener = ViewTreeObserver.OnGlobalLayoutListener {
            updatePortraitPianoSize(binding.sections)
        }
        pianoSizeGlobalLayoutListener = pianoSizeListener
        binding.sections.viewTreeObserver.addOnGlobalLayoutListener(pianoSizeListener)
        binding.sections.post {
            if (binding.sections.isAttachedToWindow) {
                updatePortraitPianoSize(binding.sections)
            }
        }

        val landscapeQuickAccess = InstrumentQuickAccessView(requireContext()) { instrument ->
            selectedHomeProgram = instrument.program
        }
        landscapeInstrumentQuickAccess = landscapeQuickAccess
        binding.landscapeInstrumentQuickAccessContainer.addView(
            landscapeQuickAccess,
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        val landscapeControl = CPianoOctaveControlView(
            requireContext(), selectedHomeOctave, ::updateHomeOctave
        )
        landscapeOctaveControl = landscapeControl
        binding.landscapeOctaveContainer.addView(
            landscapeControl,
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        binding.landscapeShortcuts.apply {
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
            itemAnimator = null
            adapter = landscapeShortcuts
        }
        landscapePiano = createPianoView().also { piano ->
            binding.landscapePianoContainer.addView(
                piano,
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        binding.retry.setOnClickListener { viewModel.refresh() }
        configureHomeLayout(binding)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.data.collect { data ->
                    latestHomeSections = data.toHomePreview(requireContext())
                        .filterNot { it.id == "home_promoted" }
                        .map { section ->
                            when (section.id) {
                                "home_promoted" -> section.copy(
                                    presentation = SectionPresentation(
                                        showHeader = false,
                                        showSeeAll = false,
                                        topSpacingDp = 16
                                    )
                                )
                                "home_book" -> section.copy(
                                    presentation = SectionPresentation(
                                        showHeader = false,
                                        showSeeAll = false,
                                        topSpacingDp = 16
                                    )
                                )
                                "home_author" -> section.copy(
                                    presentation = SectionPresentation(
                                        showHeader = false,
                                        showSeeAll = false
                                    )
                                )
                                else -> section
                            }
                        }
                    sectionsAdapter.submit(if (isLandscape()) emptyList() else latestHomeSections)
                    binding.loading.isVisible = data.loading && data.isEmpty
                    binding.empty.isVisible = false
                }
            }
        }
    }

    private fun createPianoView(): CPianoView = CPianoView(requireContext()).apply {
        octave = selectedHomeOctave
        setPadding(
            (8 * resources.displayMetrics.density).toInt(),
            (8 * resources.displayMetrics.density).toInt(),
            (8 * resources.displayMetrics.density).toInt(),
            (8 * resources.displayMetrics.density).toInt()
        )
        noteListener = object : NoteListener {
            override fun onNoteOn(midiNote: Int, velocity: Float) {
                AudioEngineHolder.engine.noteOn(channel = 0, midiNote = midiNote, velocity = velocity)
            }

            override fun onNoteOff(midiNote: Int) {
                AudioEngineHolder.engine.noteOff(channel = 0, midiNote = midiNote)
            }
        }
    }

    private fun isLandscape(): Boolean =
        (activity as? MainActivity)?.windowInfo?.value?.isLandscape
            ?: (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE)

    /** Sizes the portrait piano to the remaining Home viewport, keeping 4% side margins. */
    private fun updatePortraitPianoSize(recycler: RecyclerView) {
        if (isLandscape() || !recycler.isLaidOut || recycler.width <= 0 || recycler.height <= 0) return

        val contentWidth = recycler.width - recycler.paddingLeft - recycler.paddingRight
        val contentHeight = recycler.height - recycler.paddingTop - recycler.paddingBottom
        val brandHeight = recycler.findViewHolderForAdapterPosition(0)
            ?.itemView?.height
            ?.takeIf { it > 0 }
            ?: return

        val pianoWidth = (contentWidth * 0.96f).toInt()
        val octaveControlHeight = (HomeOctaveAdapter.HEIGHT_DP * resources.displayMetrics.density).toInt()
        val quickAccessHeight = (InstrumentQuickAccessView.QUICK_ACCESS_HEIGHT_DP * resources.displayMetrics.density).toInt()
        val pianoHeight = contentHeight - brandHeight - quickAccessHeight - octaveControlHeight
        if (pianoWidth <= 0 || pianoHeight <= 0) return

        homePianoAdapter?.updateSize(pianoWidth, pianoHeight)
    }

    private fun configureHomeLayout(binding: FragmentHomeBinding) {
        val landscape = isLandscape()
        binding.sections.isVisible = !landscape
        binding.landscapeHome.isVisible = landscape
        if (landscape) {
            homeSectionsAdapter?.submit(emptyList())
        } else {
            homeSectionsAdapter?.submit(latestHomeSections)
            binding.sections.scrollToPosition(0)
        }
    }

    override fun onResume() {
        super.onResume()
        if (isAdded) updateHomeOctave(CPianoOctavePreferences.get(requireContext()))
    }

    private fun updateHomeOctave(octave: Int) {
        val selected = octave.coerceIn(
            CPianoOctavePreferences.MIN_OCTAVE,
            CPianoOctavePreferences.MAX_OCTAVE
        )
        selectedHomeOctave = selected
        CPianoOctavePreferences.set(requireContext(), selected)
        homePianoAdapter?.setOctave(selected)
        landscapePiano?.octave = selected
        homeOctaveAdapter?.setOctave(selected)
        landscapeOctaveControl?.setOctave(selected)
    }

    fun onHostConfigurationChanged(newConfig: Configuration) {
        val recycler = sectionsView ?: return
        orientationRefreshRunnable?.let(recycler::removeCallbacks)
        val targetOrientation = newConfig.orientation
        val refresh = Runnable {
            if (sectionsView !== recycler || !isAdded) return@Runnable
            orientationRefreshRunnable = null
            if (resources.configuration.orientation != targetOrientation) return@Runnable
            val view = view ?: return@Runnable
            configureHomeLayout(FragmentHomeBinding.bind(view))
        }
        orientationRefreshRunnable = refresh
        recycler.post(refresh)
    }

    override fun onDestroyView() {
        sectionsView?.let { view ->
            orientationRefreshRunnable?.let(view::removeCallbacks)
            pianoSizeGlobalLayoutListener?.let { listener ->
                val observer = view.viewTreeObserver
                if (observer.isAlive) observer.removeOnGlobalLayoutListener(listener)
            }
        }
        orientationRefreshRunnable = null
        pianoSizeGlobalLayoutListener = null
        homePianoAdapter = null
        homeOctaveAdapter = null
        homeInstrumentQuickAccessAdapter = null
        landscapeInstrumentQuickAccess = null
        landscapeOctaveControl = null
        sectionsView = null
        shortcutsAdapter = null
        landscapeShortcutsAdapter = null
        homeSectionsAdapter = null
        landscapePiano = null
        latestHomeSections = emptyList()
        super.onDestroyView()
    }

    private companion object {
        const val DEFAULT_OCTAVE = 4
    }
}


/** Displays the Scorika/Hamrahang Music brand above the piano on portrait Home only. */
private class HomeBrandAdapter : RecyclerView.Adapter<HomeBrandAdapter.Holder>() {
    class Holder(view: View) : RecyclerView.ViewHolder(view)

    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val density = parent.resources.displayMetrics.density
        val image = ImageView(parent.context).apply {
            layoutParams = LinearLayout.LayoutParams(
                (220 * density).toInt(),
                (76 * density).toInt()
            ).apply {
                gravity = android.view.Gravity.CENTER_HORIZONTAL
            }
            setImageResource(ir.scorika.core.R.drawable.hamrah_music)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = null
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        val container = LinearLayout(parent.context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER_HORIZONTAL
            setPadding(0, (16 * density).toInt(), 0, (8 * density).toInt())
            addView(image)
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return Holder(container)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) = Unit
}

/** Places the reusable five-instrument strip between the Home piano and octave slider. */
private class HomeInstrumentQuickAccessAdapter(
    private val onSelected: (QuickInstrument) -> Unit
) : RecyclerView.Adapter<HomeInstrumentQuickAccessAdapter.Holder>() {
    class Holder(val control: InstrumentQuickAccessView) : RecyclerView.ViewHolder(control)

    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val control = InstrumentQuickAccessView(parent.context, onSelected).apply {
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (InstrumentQuickAccessView.QUICK_ACCESS_HEIGHT_DP * resources.displayMetrics.density).toInt()
            )
        }
        return Holder(control)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) = Unit
}

/** Places the shared octave slider directly below the instrument shortcuts on Home. */
private class HomeOctaveAdapter(
    initialOctave: Int,
    private val onChanged: (Int) -> Unit
) : RecyclerView.Adapter<HomeOctaveAdapter.Holder>() {
    class Holder(val control: CPianoOctaveControlView) : RecyclerView.ViewHolder(control)

    private var selectedOctave = initialOctave
    private var attachedControl: CPianoOctaveControlView? = null

    fun setOctave(octave: Int) {
        selectedOctave = octave
        attachedControl?.setOctave(octave)
    }

    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val control = CPianoOctaveControlView(parent.context, selectedOctave, onChanged).apply {
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (HEIGHT_DP * resources.displayMetrics.density).toInt()
            )
        }
        attachedControl = control
        return Holder(control)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        attachedControl = holder.control
        holder.control.setOctave(selectedOctave)
    }

    override fun onViewRecycled(holder: Holder) {
        if (attachedControl === holder.control) attachedControl = null
        super.onViewRecycled(holder)
    }

    companion object {
        const val HEIGHT_DP = 56
    }
}

/** Keeps the existing native piano widget immediately after the Home brand. */
private class HomePianoAdapter(initialOctave: Int) : RecyclerView.Adapter<HomePianoAdapter.Holder>() {
    class Holder(val container: FrameLayout, val piano: CPianoView) :
        RecyclerView.ViewHolder(container)

    private var pianoWidth = 0
    private var pianoHeight = 0
    private var selectedOctave = initialOctave

    fun setOctave(octave: Int) {
        selectedOctave = octave
        if (itemCount > 0) notifyItemChanged(0)
    }

    fun updateSize(width: Int, height: Int) {
        if (pianoWidth == width && pianoHeight == height) return
        pianoWidth = width
        pianoHeight = height
        notifyItemChanged(0)
    }

    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val density = parent.resources.displayMetrics.density
        val piano = CPianoView(parent.context).apply {
            octave = selectedOctave
            setPadding(
                (8 * density).toInt(), (8 * density).toInt(),
                (8 * density).toInt(), (8 * density).toInt()
            )
            noteListener = object : NoteListener {
                override fun onNoteOn(midiNote: Int, velocity: Float) {
                    AudioEngineHolder.engine.noteOn(channel = 0, midiNote = midiNote, velocity = velocity)
                }

                override fun onNoteOff(midiNote: Int) {
                    AudioEngineHolder.engine.noteOff(channel = 0, midiNote = midiNote)
                }
            }
        }
        val container = FrameLayout(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                pianoHeight
            )
            addView(
                piano,
                FrameLayout.LayoutParams(pianoWidth, pianoHeight, android.view.Gravity.CENTER)
            )
        }
        return Holder(container, piano)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.piano.octave = selectedOctave
        holder.container.layoutParams = RecyclerView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            pianoHeight
        )
        holder.piano.layoutParams = FrameLayout.LayoutParams(
            pianoWidth,
            pianoHeight,
            android.view.Gravity.CENTER
        )
    }
}

package ir.scorika.app.ui.home

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import ir.scorika.app.MainActivity
import ir.scorika.app.R
import ir.scorika.app.databinding.FragmentHomeBinding
import ir.scorika.app.ui.MusicXmlAutoPlayPreferences
import ir.scorika.app.ui.player.PlaybackStarter
import ir.scorika.core.audio.AudioEngineHolder
import ir.scorika.core.instruments.CPianoView
import ir.scorika.core.instruments.NoteListener
import ir.scorika.tv.data.local.ContentType
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private val viewModel: HomeViewModel by activityViewModels()
    private var shortcutsAdapter: LibraryShortcutsAdapter? = null
    private var pianoAdapter: HomePianoAdapter? = null
    private var homeSectionsAdapter: SectionAdapter? = null
    private var sectionsView: RecyclerView? = null
    private var orientationRefreshRunnable: Runnable? = null
    private var latestHomeSections: List<HomeSection> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentHomeBinding.bind(view)
        val onCardClick: (HomeSection, Int) -> Unit = { section, index ->
            if (section.style == CardStyle.CIRCLE) {
                section.cards.getOrNull(index)?.let { card ->
                    val host = activity as? MainActivity
                    if (section.id == "home_author") host?.openAuthor(card.id)
                    else host?.openArtist(card.id)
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
                        type == ContentType.PLAYLIST ->
                            (activity as? MainActivity)?.openPlaylist(card.id)
                        type == ContentType.ALBUM ->
                            (activity as? MainActivity)?.openAlbum(card.id)
                        type == ContentType.VIDEO ->
                            (activity as? MainActivity)?.openVideoDetail(
                                card.id, card.title, card.subtitle, card.image, type
                            )
                        else -> PlaybackStarter.open(requireContext(), section, index)
                    }
                } else if (card != null) {
                    when {
                        section.id == "home_book" -> (activity as? MainActivity)?.openBook(card.id)
                        section.id.contains("album", ignoreCase = true) ->
                            (activity as? MainActivity)?.openAlbum(card.id)
                        section.id.contains("playlist", ignoreCase = true) ->
                            (activity as? MainActivity)?.openPlaylist(card.id)
                    }
                }
            }
        }
        val onSeeAll: (HomeSection) -> Unit = { section ->
            (activity as? MainActivity)?.openSection(section.id)
        }
        val sectionsAdapter = SectionAdapter(onCardClick, onSeeAll, SectionAdapter.newCardPool())
        homeSectionsAdapter = sectionsAdapter

        val shortcuts = LibraryShortcutsAdapter { category ->
            (activity as? MainActivity)?.openSection(category.sectionId)
        }
        shortcutsAdapter = shortcuts
        val piano = HomePianoAdapter()
        pianoAdapter = piano
        sectionsView = binding.sections

        binding.sections.itemAnimator = null
        binding.sections.adapter = ConcatAdapter(piano, shortcuts, sectionsAdapter)
        configureHomeLayout(binding.sections)
        binding.retry.setOnClickListener { viewModel.refresh() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.data.collect { data ->
                    latestHomeSections = data.toHomePreview(requireContext())
                        .filterNot { it.id == "home_promoted" }
                    sectionsAdapter.submit(
                        if (isLandscape()) emptyList() else latestHomeSections
                    )
                    binding.loading.isVisible = data.loading && data.isEmpty
                    binding.empty.isVisible = false
                }
            }
        }
    }

    private fun isLandscape(): Boolean =
        resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    private fun configureHomeLayout(recycler: RecyclerView) {
        val landscape = isLandscape()
        recycler.layoutManager = LinearLayoutManager(
            requireContext(),
            if (landscape) RecyclerView.HORIZONTAL else RecyclerView.VERTICAL,
            false
        )
        recycler.setPadding(
            0, 0, 0,
            if (landscape) 0 else (16 * resources.displayMetrics.density).toInt()
        )
        pianoAdapter?.updateOrientation(landscape)
        shortcutsAdapter?.updateOrientation(landscape)
        homeSectionsAdapter?.submit(if (landscape) emptyList() else latestHomeSections)
        if (!landscape) recycler.scrollToPosition(0)
    }

    /**
     * Activity configChanges forwards orientation here once. Fragment
     * onConfigurationChanged is not used as a second path.
     */
    fun onHostConfigurationChanged(newConfig: Configuration) {
        val recycler = sectionsView ?: return
        orientationRefreshRunnable?.let(recycler::removeCallbacks)
        val targetOrientation = newConfig.orientation
        val refresh = Runnable {
            if (sectionsView !== recycler || !isAdded) return@Runnable
            orientationRefreshRunnable = null
            if (resources.configuration.orientation != targetOrientation) return@Runnable
            configureHomeLayout(recycler)
            if (isLandscape()) recycler.scrollToPosition(0)
        }
        orientationRefreshRunnable = refresh
        recycler.post(refresh)
    }

    override fun onDestroyView() {
        sectionsView?.let { view ->
            orientationRefreshRunnable?.let(view::removeCallbacks)
        }
        orientationRefreshRunnable = null
        sectionsView = null
        shortcutsAdapter = null
        pianoAdapter = null
        homeSectionsAdapter = null
        latestHomeSections = emptyList()
        super.onDestroyView()
    }
}

/** CPiano occupies the left side of the landscape Home screen. */
private class HomePianoAdapter : RecyclerView.Adapter<HomePianoAdapter.Holder>() {

    private var landscape = false

    class Holder(val piano: CPianoView) : RecyclerView.ViewHolder(piano)

    fun updateOrientation(isLandscape: Boolean) {
        if (landscape != isLandscape) {
            landscape = isLandscape
            notifyItemChanged(0)
        }
    }

    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val density = parent.resources.displayMetrics.density
        val width = if (landscape) (parent.width * 0.64f).toInt()
            else ViewGroup.LayoutParams.MATCH_PARENT
        val height = if (landscape) parent.height
            else (300 * density).toInt()
        val piano = CPianoView(parent.context).apply {
            octave = DEFAULT_OCTAVE
            layoutParams = RecyclerView.LayoutParams(width, height)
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
        return Holder(piano)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) = Unit

    private companion object {
        const val DEFAULT_OCTAVE = 4
    }
}

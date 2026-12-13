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
    private var homeSectionsAdapter: SectionAdapter? = null
    private var sectionsView: RecyclerView? = null
    private var orientationRefreshRunnable: Runnable? = null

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
        val cardPool = SectionAdapter.newCardPool()
        val sectionsAdapter = SectionAdapter(onCardClick, onSeeAll, cardPool)
        homeSectionsAdapter = sectionsAdapter
        val shortcutsAdapter = LibraryShortcutsAdapter { category ->
            (activity as? MainActivity)?.openSection(category.sectionId)
        }
        this.shortcutsAdapter = shortcutsAdapter
        sectionsView = binding.sections
        binding.sections.layoutManager = LinearLayoutManager(requireContext())
        binding.sections.itemAnimator = null
        val pianoAdapter = HomePianoAdapter()
        binding.sections.adapter = ConcatAdapter(pianoAdapter, shortcutsAdapter, sectionsAdapter)
        binding.retry.setOnClickListener { viewModel.refresh() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.data.collect { data ->
                    val homeSections = data.toHomePreview(requireContext())
                        .filterNot { it.id == "home_promoted" }
                    // Sections that arrive above the first row must not push a
                    // page resting at the top out of view.
                    val atTop = !binding.sections.canScrollVertically(-1)
                    sectionsAdapter.submit(homeSections)
                    if (atTop) binding.sections.scrollToPosition(0)
                    binding.loading.isVisible = data.loading && data.isEmpty
                    binding.empty.isVisible = false
                }
            }
        }
    }

    /**
     * Activity configChanges forwards orientation here once. Fragment
     * onConfigurationChanged is not used as a second path. Pending refreshes
     * are replaced so rapid rotations apply only the latest configuration.
     */
    fun onHostConfigurationChanged(newConfig: Configuration) {
        val sections = sectionsView ?: return
        orientationRefreshRunnable?.let(sections::removeCallbacks)

        val targetOrientation = newConfig.orientation
        val refresh = Runnable {
            if (sectionsView !== sections || !isAdded) return@Runnable
            orientationRefreshRunnable = null
            if (resources.configuration.orientation != targetOrientation) return@Runnable

            shortcutsAdapter?.updateOrientation()
            homeSectionsAdapter?.refreshCardWidths()
        }
        orientationRefreshRunnable = refresh
        // Coalesce rapid rotations: only the most recently posted orientation runs.
        sections.post(refresh)
    }

    override fun onDestroyView() {
        sectionsView?.let { view ->
            orientationRefreshRunnable?.let(view::removeCallbacks)
        }
        orientationRefreshRunnable = null
        sectionsView = null
        shortcutsAdapter = null
        homeSectionsAdapter = null
        super.onDestroyView()
    }
}


/** Native CPiano widget shown at the top of the Home feed instead of promoted cards. */
private class HomePianoAdapter : RecyclerView.Adapter<HomePianoAdapter.Holder>() {

    class Holder(val piano: CPianoView) : RecyclerView.ViewHolder(piano)

    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val density = parent.resources.displayMetrics.density
        val piano = CPianoView(parent.context).apply {
            octave = DEFAULT_OCTAVE
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (300 * density).toInt()
            )
            setPadding(
                (8 * density).toInt(),
                (8 * density).toInt(),
                (8 * density).toInt(),
                (8 * density).toInt()
            )
            noteListener = object : NoteListener {
                override fun onNoteOn(midiNote: Int, velocity: Float) {
                    AudioEngineHolder.engine.noteOn(
                        channel = 0,
                        midiNote = midiNote,
                        velocity = velocity
                    )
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

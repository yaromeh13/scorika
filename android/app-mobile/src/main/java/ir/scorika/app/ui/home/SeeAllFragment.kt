package ir.scorika.app.ui.home

import android.content.res.Configuration
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.widget.AppCompatImageButton
import androidx.appcompat.widget.Toolbar
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import com.google.android.material.tabs.TabLayout
import ir.scorika.app.R
import ir.scorika.app.adaptive.DeviceType
import ir.scorika.app.MainActivity
import ir.scorika.app.databinding.FragmentSeeAllBinding
import ir.scorika.app.ui.AccountSyncAction
import ir.scorika.app.ui.MusicXmlAutoPlayPreferences
import ir.scorika.app.ui.player.PlaybackStarter
import ir.scorika.app.ui.search.SearchCategory
import ir.scorika.app.ui.search.SearchState
import ir.scorika.app.ui.search.SearchViewModel
import ir.scorika.app.ui.search.toCategories
import ir.scorika.app.ui.search.SEARCH_SONGS_SECTION_ID
import ir.scorika.app.ui.search.SEARCH_BOOKS_SECTION_ID
import ir.scorika.app.ui.search.SEARCH_AUTHORS_SECTION_ID
import ir.scorika.app.ui.MoreSheetDialogFragment
import ir.scorika.app.ui.PaginationPreferences
import ir.scorika.core.data.auth.AuthSessionStore
import ir.scorika.core.data.local.ContentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.Normalizer
import java.util.Locale

/** Shared full-list screen for Home sections and search results. */
class SeeAllFragment : Fragment(R.layout.fragment_see_all) {

    private val viewModel: HomeViewModel by activityViewModels()
    private var binding: FragmentSeeAllBinding? = null
    private var section: HomeSection? = null
    /** The user's choice lasts only while this screen stays open; it is never saved. */
    private val chosenLayouts = mutableMapOf<String, SeeAllLayout>()
    private var layoutButtonView: AppCompatImageButton? = null
    private var syncButtonView: AppCompatImageButton? = null
    private var syncProgressView: ProgressBar? = null
    private var toolbarActionsView: FrameLayout? = null
    private var toolbarEndGroupView: LinearLayout? = null
    private var syncingLibrary = false
    private val searchViewModel: SearchViewModel by viewModels()
    private val browseViewModel: BrowseViewModel by viewModels()
    private var browseMode = false
    private var searchQuery: String? = null
    private var taxonomyType: String? = null
    private var taxonomyId: Int? = null
    private var categories: List<SearchCategory> = emptyList()
    /** Null is the All tab of search results. */
    private var selectedCategoryId: String? = null
    /** Independent in-memory query for each Browse tab. */
    private val browseSearchQueries = mutableMapOf<String, String>()
    private var syncingBrowseSearchInput = false
    private var tabKeys: List<String?> = emptyList()
    private var updatingTabs = false
    private var homePage = 1
    private var homeHasMore = false
    private var homeLoading = false
    private var homeAdditionalCards: List<HomeCard> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val bound = FragmentSeeAllBinding.bind(view)
        binding = bound
        (activity as? MainActivity)?.let { host ->
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    host.windowInfo.collect {
                        section?.let { current -> bound.grid.post { bindContent(current) } }
                        updateLayoutButton()
                        updateBrowseTabsPlacement()
                    }
                }
            }
        }
        searchQuery = requireArguments().getString(ARG_QUERY)
        browseMode = requireArguments().getBoolean(ARG_BROWSE)
        taxonomyType = requireArguments().getString(ARG_TAXONOMY_TYPE)
        taxonomyId = requireArguments().getInt(ARG_TAXONOMY_ID).takeIf { it > 0 }
        val sectionId = requireArguments().getString(ARG_SECTION_ID).orEmpty()
        tabKeys = emptyList()
        bound.browseSearchBox.isVisible = browseMode
        bound.browseSearchInput.doAfterTextChanged { editable ->
            if (!browseMode || syncingBrowseSearchInput) return@doAfterTextChanged
            val id = selectedCategoryId ?: SEARCH_SONGS_SECTION_ID
            browseSearchQueries[id] = editable?.toString().orEmpty()
            showBrowseCategory()
        }

        // The grid gets its new width only after the layout pass that follows a
        // rotation (or when this screen is shown again), so size cells from it.
        bound.grid.addOnLayoutChangeListener { grid, left, _, right, _, oldLeft, _, oldRight, _ ->
            if (oldRight - oldLeft > 0 && right - left != oldRight - oldLeft) {
                grid.post { section?.let(::bindContent) }
            }
        }

        bound.toolbar.setNavigationOnClickListener {
            if (browseMode && parentFragmentManager.backStackEntryCount == 0) {
                (activity as? MainActivity)?.openHomeTab()
            } else {
                parentFragmentManager.popBackStack()
            }
        }
        val buttonSize = (48 * resources.displayMetrics.density).toInt()
        val showLibrarySync = sectionId in FAVORITE_LIBRARY_SECTION_IDS
        val syncButton = AppCompatImageButton(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(buttonSize, buttonSize)
            scaleType = android.widget.ImageView.ScaleType.CENTER
            setImageResource(R.drawable.ic_action_sync)
            imageTintList = android.content.res.ColorStateList.valueOf(
                MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface)
            )
            contentDescription = getString(R.string.settings_sync)
            val selectableBackground = TypedValue()
            if (context.theme.resolveAttribute(
                    android.R.attr.selectableItemBackgroundBorderless,
                    selectableBackground,
                    true
                )
            ) {
                setBackgroundResource(selectableBackground.resourceId)
            }
            setOnClickListener { syncLibrary() }
            isVisible = showLibrarySync
        }
        syncButtonView = syncButton
        val syncProgress = ProgressBar(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(buttonSize, buttonSize)
            isIndeterminate = true
            isVisible = false
        }
        syncProgressView = syncProgress
        // Use a real ImageButton like DeviceLibrary so the View handles drawable direction.
        val buttonView = AppCompatImageButton(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(buttonSize, buttonSize)
            scaleType = android.widget.ImageView.ScaleType.CENTER
            imageTintList = android.content.res.ColorStateList.valueOf(
                MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface)
            )
            val selectableBackground = TypedValue()
            if (context.theme.resolveAttribute(
                    android.R.attr.selectableItemBackgroundBorderless,
                    selectableBackground,
                    true
                )
            ) {
                setBackgroundResource(selectableBackground.resourceId)
            }
            setOnClickListener { toggleLayout() }
        }
        buttonView.isVisible = false
        layoutButtonView = buttonView

        // Keep both actions in one custom Toolbar child. Toolbar reverses the
        // order of separate custom children in RTL, so managing them individually
        // requires fragile locale-dependent insertion order. A single group lets
        // its own layout direction control the logical order consistently.
        val syncSlot = FrameLayout(requireContext()).apply {
            isVisible = showLibrarySync
            addView(
                syncButton,
                FrameLayout.LayoutParams(buttonSize, buttonSize, Gravity.CENTER)
            )
            addView(
                syncProgress,
                FrameLayout.LayoutParams(buttonSize, buttonSize, Gravity.CENTER)
            )
        }
        // Use physical edges inside this group. The Toolbar itself already
        // positions the group at END; using START/END again here can leave the
        // inner actions in LTR order when the app locale is RTL.
        val isRtl = resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL
        val syncGravity = if (isRtl) Gravity.RIGHT else Gravity.LEFT
        val layoutGravity = if (isRtl) Gravity.LEFT else Gravity.RIGHT
        val toolbarActions = FrameLayout(requireContext()).apply {
            addView(
                syncSlot,
                FrameLayout.LayoutParams(
                    buttonSize,
                    buttonSize,
                    syncGravity or Gravity.CENTER_VERTICAL
                )
            )
            addView(
                buttonView,
                FrameLayout.LayoutParams(
                    buttonSize,
                    buttonSize,
                    layoutGravity or Gravity.CENTER_VERTICAL
                )
            )
        }
        toolbarActionsView = toolbarActions
        val toolbarEndGroup = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = bound.toolbar.layoutDirection
            addView(
                toolbarActions,
                LinearLayout.LayoutParams(
                    if (showLibrarySync) buttonSize * 2 else buttonSize,
                    buttonSize
                )
            )
        }
        toolbarEndGroupView = toolbarEndGroup
        bound.toolbar.addView(
            toolbarEndGroup,
            Toolbar.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                buttonSize,
                Gravity.END or Gravity.CENTER_VERTICAL
            )
        )
        updateBrowseTabsPlacement()
        bound.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                if (!updatingTabs) onTabChosen(tab.position)
            }
            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })
        bound.retry.setOnClickListener {
            if (browseMode) browseTypeForCategory(selectedCategoryId)?.let(browseViewModel::retry)
            else searchViewModel.retry()
        }
        bound.searchError.setOnClickListener {
            if (browseMode) {
                browseTypeForCategory(selectedCategoryId)?.let(browseViewModel::retry)
            } else {
                val current = searchViewModel.state.value
                val pageType = searchTypeForCategory(selectedCategoryId)
                if (current.failed) searchViewModel.retry()
                else if (pageType != null && pageType in current.pageFailed) {
                    searchViewModel.loadMore(pageType)
                }
            }
        }
        bound.grid.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if ((dx == 0 && dy == 0) || !PaginationPreferences.isAutoEnabled(requireContext())) return
                val manager = recyclerView.layoutManager as? LinearLayoutManager ?: return
                if (browseMode && selectedCategoryId != null) {
                    if (manager.findLastVisibleItemPosition() >= manager.itemCount - 4) {
                        browseTypeForCategory(selectedCategoryId)?.let(browseViewModel::loadMore)
                    }
                } else if ((searchQuery != null || taxonomyType != null) && selectedCategoryId != null) {
                    if (manager.findLastVisibleItemPosition() >= manager.itemCount - 4) {
                        searchTypeForCategory(selectedCategoryId)?.let(searchViewModel::loadMore)
                    }
                } else if (section?.id?.let(PAGED_HOME_SECTION_IDS::contains) == true &&
                    manager.findLastVisibleItemPosition() >= manager.itemCount - 4
                ) {
                    loadHomeMore()
                }
            }
        })

        if (browseMode) {
            bound.toolbar.title = getString(ir.scorika.core.R.string.Browse)
            updateBrowseTabsPlacement()
            selectedCategoryId = SEARCH_SONGS_SECTION_ID
            browseViewModel.start()
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    browseViewModel.state.collect { renderBrowse(it) }
                }
            }
            return
        }
        if (searchQuery != null || taxonomyType != null) {
            bound.toolbar.title = searchQuery
                ?: requireArguments().getString(ARG_TAXONOMY_TITLE).orEmpty()
            if (taxonomyType != null && taxonomyId != null) {
                searchViewModel.startTaxonomy(taxonomyType!!, taxonomyId!!, requireContext().applicationContext)
            } else {
                searchViewModel.start(searchQuery.orEmpty(), requireContext().applicationContext)
            }
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    searchViewModel.state.collect { renderSearch(it) }
                }
            }
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.data.collect { data ->
                    val loaded = data.toUi(requireContext())
                            .firstOrNull { it.id == sectionId } ?: return@collect
                        val next = if (sectionId in PAGED_HOME_SECTION_IDS) {
                            if (homePage == 1) homeHasMore = viewModel.hasMore(sectionId)
                            loaded.copy(
                                cards = loaded.cards.take(PaginationPreferences.PAGE_SIZE) + homeAdditionalCards
                            )
                        } else loaded
                        section = next
                        bound.toolbar.title = next.title
                        bound.empty.isVisible = next.cards.isEmpty()
                        bound.grid.isVisible = next.cards.isNotEmpty()
                        updateLayoutButton()
                        if (next.cards.isEmpty()) bound.grid.adapter = null
                        else bound.grid.post { bindContent(next) }
                }
            }
        }
    }

    private fun syncLibrary() {
        if (syncingLibrary) return
        syncingLibrary = true
        syncButtonView?.isEnabled = false
        syncButtonView?.isVisible = false
        syncProgressView?.isVisible = true
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val success = AccountSyncAction.sync(requireContext())
                if (!isAdded) return@launch
                when {
                    success -> {
                        Toast.makeText(
                            requireContext(),
                            R.string.settings_sync_success,
                            Toast.LENGTH_SHORT
                        ).show()
                        viewModel.refresh()
                    }
                    else -> {
                        val message = if (
                            AuthSessionStore.isLoggedIn(requireContext())
                        ) {
                            R.string.settings_sync_failed
                        } else {
                            R.string.settings_sync_sign_in
                        }
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (isAdded) {
                    Toast.makeText(
                        requireContext(),
                        R.string.settings_sync_failed,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } finally {
                syncingLibrary = false
                if (isAdded) {
                    syncProgressView?.isVisible = false
                    syncButtonView?.isEnabled = true
                    syncButtonView?.isVisible = true
                }
            }
        }
    }

    /**
     * Browse's category tabs share the toolbar row only on handheld landscape.
     * Other screens and all other window classes keep the tabs below the toolbar.
     */
    private fun updateBrowseTabsPlacement() {
        val bound = binding ?: return
        val toolbar = bound.toolbar
        val group = toolbarEndGroupView ?: return
        val tabs = bound.tabs
        val window = (activity as? MainActivity)?.windowInfo?.value
        val moveToToolbar = browseMode && window?.let {
            it.deviceType == DeviceType.HANDHELD && it.isLandscape
        } == true

        if (moveToToolbar && tabs.parent !== group) {
            (tabs.parent as? ViewGroup)?.removeView(tabs)
            group.addView(
                tabs,
                0,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    (48 * resources.displayMetrics.density).toInt()
                )
            )
        } else if (!moveToToolbar && tabs.parent === group) {
            group.removeView(tabs)
            val contentColumn = toolbar.parent as? ViewGroup
            val toolbarIndex = contentColumn?.indexOfChild(toolbar) ?: -1
            if (contentColumn != null && toolbarIndex >= 0) {
                contentColumn.addView(
                    tabs,
                    toolbarIndex + 1,
                    LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                )
            }
        }

        group.layoutDirection = toolbar.layoutDirection
        toolbarActionsView?.layoutDirection = toolbar.layoutDirection
        if (browseMode) {
            toolbar.title = getString(ir.scorika.core.R.string.Browse)
        }
        group.requestLayout()
    }

    private fun onTabChosen(position: Int) {
        val bound = binding ?: return
        bound.grid.adapter = null
        bound.grid.layoutManager = null
        if (browseMode) {
            selectedCategoryId = tabKeys.getOrNull(position)
            val query = selectedCategoryId?.let(browseSearchQueries::get).orEmpty()
            if (bound.browseSearchInput.text?.toString() != query) {
                syncingBrowseSearchInput = true
                bound.browseSearchInput.setText(query)
                bound.browseSearchInput.setSelection(query.length)
                syncingBrowseSearchInput = false
            }
            showBrowseCategory()
        } else if (searchQuery != null || taxonomyType != null) {
            selectedCategoryId = tabKeys.getOrNull(position)
            showSelectedCategory()
        }
    }

    private fun showTabs(keys: List<String?>, titles: List<String>, selected: Int, mode: Int) {
        val tabs = binding?.tabs ?: return
        updatingTabs = true
        if (keys != tabKeys) {
            tabKeys = keys
            tabs.removeAllTabs()
            tabs.tabMode = mode
            titles.forEach { tabs.addTab(tabs.newTab().setText(it), false) }
        }
        tabs.getTabAt(selected)?.let { if (!it.isSelected) it.select() }
        updatingTabs = false
        tabs.isVisible = keys.isNotEmpty()
    }

    private fun renderSearch(state: SearchState) {
        val bound = binding ?: return
        categories = state.toCategories(requireContext())
        // Keep category models canonical; the selected tab adds its continuation item below.
        val empty = categories.isEmpty()
        bound.loading.isVisible = state.loading && empty
        bound.empty.isVisible = !state.loading && empty
        bound.empty.setText(if (state.failed) R.string.search_failed else R.string.search_no_results)
        val selectedType = searchTypeForCategory(selectedCategoryId)
        val selectedPageFailed = selectedType != null && selectedType in state.pageFailed
        val selectedPageLoading = selectedType != null && selectedType in state.loadingTypes
        bound.searchError.isVisible = !state.loading &&
            ((state.failed && !empty) || selectedPageFailed || selectedPageLoading)
        bound.searchError.setText(
            when {
                selectedPageLoading -> R.string.search_loading_more
                selectedPageFailed -> R.string.search_page_failed
                else -> R.string.search_partial_failed
            }
        )
        // Initial failures can be retried independently even when the other source has results.
        bound.retry.isVisible = !state.loading && state.failed && empty
        bound.searchError.isClickable = !selectedPageLoading && (state.failed || selectedPageFailed)
        // Keep the chosen tab while a later response may still bring its results.
        if (!state.loading && categories.none { it.section.id == selectedCategoryId }) {
            selectedCategoryId = null
        }
        val keys = if (empty) emptyList() else listOf<String?>(null) + categories.map { it.section.id }
        val titles = if (empty) emptyList() else
            listOf(getString(R.string.search_tab_all)) + categories.map { getString(it.tabTitle) }
        showTabs(keys, titles, keys.indexOf(selectedCategoryId).coerceAtLeast(0), TabLayout.MODE_SCROLLABLE)
        showSelectedCategory()
    }

    private fun renderBrowse(state: BrowseState) {
        binding?.browseSearchBox?.isVisible = true
        val keys = listOf(SEARCH_SONGS_SECTION_ID, SEARCH_BOOKS_SECTION_ID, SEARCH_AUTHORS_SECTION_ID)
        val titles = listOf(
            getString(R.string.library_songs),
            getString(R.string.search_tab_books),
            getString(R.string.search_tab_authors)
        )
        showTabs(keys, titles, keys.indexOf(selectedCategoryId).coerceAtLeast(0), TabLayout.MODE_SCROLLABLE)
        showBrowseCategory()
    }

    private fun browseTypeForCategory(id: String?): String? = when (id) {
        SEARCH_SONGS_SECTION_ID -> SEARCH_SONGS_SECTION_ID
        SEARCH_BOOKS_SECTION_ID -> SEARCH_BOOKS_SECTION_ID
        SEARCH_AUTHORS_SECTION_ID -> SEARCH_AUTHORS_SECTION_ID
        else -> null
    }

    private fun showBrowseCategory() {
        val bound = binding ?: return
        val id = selectedCategoryId ?: SEARCH_SONGS_SECTION_ID
        val tab = browseViewModel.state.value.tabs[id] ?: return
        val titleAndStyle = when (id) {
            SEARCH_BOOKS_SECTION_ID -> getString(R.string.search_tab_books) to CardStyle.BOOK
            SEARCH_AUTHORS_SECTION_ID -> getString(R.string.search_tab_authors) to CardStyle.CIRCLE
            else -> getString(R.string.library_songs) to CardStyle.SQUARE
        }
        val query = browseSearchQueries[id].orEmpty()
        // Filter only cards already loaded for this tab; pagination remains independent.
        val filteredCards = filterBrowseCards(tab.cards, query)
        val base = HomeSection(
            id = id,
            title = titleAndStyle.first,
            source = ir.scorika.tv.playback.PlaybackSource.SEARCH,
            style = titleAndStyle.second,
            cards = filteredCards
        )
        val showMore = tab.hasMore && !tab.loading &&
            (!PaginationPreferences.isAutoEnabled(requireContext()) || tab.failed || query.isNotBlank())
        val display = if (showMore && tab.cards.isNotEmpty()) {
            // Keep the continuation action available even when this page has no matches.
            val more = tab.cards.last().copy(
                id = "browse_more_$id",
                title = getString(if (tab.failed) R.string.search_retry else ir.scorika.core.R.string.More),
                subtitle = "",
                image = null,
                isLoadMore = true
            )
            base.copy(cards = base.cards + more)
        } else base

        section = display
        bound.loading.isVisible = tab.loading && tab.page == 0
        bound.empty.isVisible = !tab.loading && filteredCards.isEmpty() && !showMore
        bound.empty.setText(
            when {
                query.isNotBlank() && filteredCards.isEmpty() -> R.string.collection_search_no_results
                tab.failed -> R.string.search_failed
                else -> R.string.search_no_results
            }
        )
        bound.retry.isVisible = !tab.loading && tab.failed && tab.cards.isEmpty()
        bound.searchError.isVisible = tab.page > 0 && (tab.loading || tab.failed)
        bound.searchError.setText(
            if (tab.loading) R.string.search_loading_more else R.string.search_page_failed
        )
        bound.searchError.isClickable = !tab.loading && tab.failed
        bound.grid.isVisible = display.cards.isNotEmpty()
        if (display.cards.isNotEmpty()) {
            updateLayoutButton()
            bound.grid.post { bindContent(display) }
        } else {
            layoutButtonView?.isVisible = false
            bound.grid.adapter = null
        }
    }


    /** Shared matching behavior for the already-loaded cards in the active Browse tab. */
    private fun filterBrowseCards(cards: List<HomeCard>, query: String): List<HomeCard> {
        val tokens = normalizeBrowseText(query).split(' ').filter(String::isNotBlank)
        if (tokens.isEmpty()) return cards
        return cards.filter { card ->
            val searchable = normalizeBrowseText(
                listOf(card.title, card.subtitle, card.searchText, card.id).joinToString(" ")
            )
            tokens.all(searchable::contains)
        }
    }

    private fun normalizeBrowseText(value: String): String {
        val decomposed = Normalizer.normalize(value, Normalizer.Form.NFD)
        val withoutMarks = decomposed.filter { char ->
            val type = Character.getType(char)
            type != Character.NON_SPACING_MARK.toInt() &&
                type != Character.COMBINING_SPACING_MARK.toInt() &&
                type != Character.ENCLOSING_MARK.toInt() &&
                char !in '\u064B'..'\u065F' && char != '\u0640'
        }
        return buildString {
            withoutMarks.forEach { char ->
                append(
                    when (char) {
                        'ي', 'ى' -> 'ی'
                        'ك' -> 'ک'
                        in '۰'..'۹' -> ('0'.code + char.code - '۰'.code).toChar()
                        in '٠'..'٩' -> ('0'.code + char.code - '٠'.code).toChar()
                        else -> char
                    }
                )
            }
        }.lowercase(Locale.ROOT)
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")
    }

    private fun searchTypeForCategory(id: String?): String? = when (id) {
        "mobile_search_song" -> "songs"
        "mobile_search_book" -> "books"
        "mobile_search_author" -> "authors"
        "mobile_search_video" -> "video"
        "mobile_search_author" -> "authors"
        else -> null
    }

    private fun showSelectedCategory() {
        val bound = binding ?: return
        val category = categories.firstOrNull { it.section.id == selectedCategoryId }
        val type = searchTypeForCategory(selectedCategoryId)
        val currentState = searchViewModel.state.value
        val next = category?.section?.let { full ->
            if (type != null &&
                currentState.hasMore[type] == true &&
                type !in currentState.loadingTypes &&
                (!PaginationPreferences.isAutoEnabled(requireContext()) || type in currentState.pageFailed)) {
                val moreCard = full.cards.last().copy(
                    id = "search_more_$type",
                    title = getString(
                        if (type in currentState.pageFailed) R.string.search_retry
                        else ir.scorika.core.R.string.More
                    ),
                    subtitle = "",
                    image = null,
                    isLoadMore = true
                )
                full.copy(cards = full.cards + moreCard)
            } else full
        }
        section = next
        bound.grid.isVisible = categories.isNotEmpty()
        if (next != null) {
            updateLayoutButton()
            bound.grid.post { bindContent(next) }
        } else {
            layoutButtonView?.isVisible = false
            if (selectedCategoryId == null) bindAllResults() else bound.grid.adapter = null
        }
    }

    /** The All tab: a short list preview of every category. */
    private fun bindAllResults() {
        val list = binding?.grid ?: return
        val state = list.layoutManager?.onSaveInstanceState()
        val adapters = categories.flatMap { category ->
            val full = category.section
            listOf<RecyclerView.Adapter<out RecyclerView.ViewHolder>>(
                CategoryHeaderAdapter(full.title) {
                    binding?.tabs?.getTabAt(tabKeys.indexOf(full.id))?.select()
                },
                MediaListAdapter(
                    section = full.copy(cards = full.cards.take(SEARCH_PREVIEW_LIMIT)),
                    // Preview rows keep their positions, so the queue is the complete category.
                    onClick = { _, index -> onItemClick(full, index) },
                    onMore = { _, index -> onItemMore(full, index) },
                    adaptive = true
                )
            )
        }
        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = ConcatAdapter(adapters)
        state?.let { list.layoutManager?.onRestoreInstanceState(it) }
    }

    private fun onItemMore(clicked: HomeSection, index: Int) {
        clicked.cards.getOrNull(index)?.let { card ->
            MoreSheetDialogFragment.showForCard(parentFragmentManager, card, clicked)
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        binding?.toolbar?.post {
            toolbarEndGroupView?.layoutDirection = binding?.toolbar?.layoutDirection
                ?: View.LAYOUT_DIRECTION_LOCALE
            toolbarActionsView?.layoutDirection = binding?.toolbar?.layoutDirection
                ?: View.LAYOUT_DIRECTION_LOCALE
            toolbarActionsView?.requestLayout()
            updateLayoutButton()
            updateBrowseTabsPlacement()
        }
        val current = section ?: return
        binding?.grid?.post { bindContent(current) }
    }

    private fun bindContent(section: HomeSection) {
        val bound = binding ?: return
        // A posted bind can arrive after the user has switched tabs.
        if (!isAdded || section !== this.section || section.cards.isEmpty()) return
        val list = bound.grid
        val displaySection = if (
            section.id in PAGED_HOME_SECTION_IDS &&
            homeHasMore &&
            !homeLoading &&
            !PaginationPreferences.isAutoEnabled(requireContext()) &&
            section.cards.isNotEmpty()
        ) {
            val moreCard = section.cards.last().copy(
                id = "home_more_${section.id}",
                title = getString(ir.scorika.core.R.string.More),
                subtitle = "",
                image = null,
                isLoadMore = true
            )
            section.copy(cards = section.cards + moreCard)
        } else section
        when (presentationLayoutFor(section.id)) {
            SeeAllLayout.LIST -> {
                val state = list.layoutManager?.onSaveInstanceState()
                list.layoutManager = LinearLayoutManager(requireContext())
                list.adapter = MediaListAdapter(
                    section = displaySection,
                    onClick = ::onItemClick,
                    onMore = ::onItemMore,
                    adaptive = true
                )
                state?.let { list.layoutManager?.onRestoreInstanceState(it) }
                return
            }
            SeeAllLayout.HORIZONTAL -> {
                val width = list.width - list.paddingLeft - list.paddingRight
                val height = list.height - list.paddingTop - list.paddingBottom
                if (width <= 0 || height <= 0) {
                    list.post { bindContent(section) }
                    return
                }
                val cardWidth = horizontalCardWidth(width, height, section.style)
                val state = list.layoutManager?.onSaveInstanceState()
                list.layoutManager = LinearLayoutManager(
                    requireContext(),
                    LinearLayoutManager.HORIZONTAL,
                    false
                )
                list.adapter = CardAdapter(
                    section = displaySection,
                    cardWidth = cardWidth,
                    onClick = ::onItemClick,
                    fillCell = false
                )
                state?.let { list.layoutManager?.onRestoreInstanceState(it) }
                return
            }
            SeeAllLayout.GRID -> Unit
        }

        val width = list.width - list.paddingLeft - list.paddingRight
        if (width <= 0) {
            list.post { bindContent(section) }
            return
        }
        val columns = CardMetrics.seeAllColumns(resources.configuration, section.style)
        val cellWidth = (width / columns).coerceAtLeast(1)
        val state = list.layoutManager?.onSaveInstanceState()
        list.layoutManager = GridLayoutManager(requireContext(), columns)
        list.adapter = CardAdapter(
            section = displaySection,
            cardWidth = cellWidth,
            onClick = ::onItemClick,
            fillCell = true
        )
        state?.let { list.layoutManager?.onRestoreInstanceState(it) }
        list.post { list.adapter?.notifyDataSetChanged() }
    }

    private fun layoutFor(sectionId: String): SeeAllLayout =
        chosenLayouts[sectionId] ?: defaultSeeAllLayout(sectionId)

    /** Grid sections become horizontal carousels only on handheld landscape windows. */
    private fun presentationLayoutFor(sectionId: String): SeeAllLayout {
        val window = (activity as? MainActivity)?.windowInfo?.value
        return resolveSeeAllPresentationLayout(
            selected = layoutFor(sectionId),
            deviceType = window?.deviceType ?: DeviceType.OTHER,
            isLandscape = window?.isLandscape == true
        )
    }

    /** Fits cards to the available height while keeping part of the next card visible. */
    private fun horizontalCardWidth(widthPx: Int, heightPx: Int, style: CardStyle): Int {
        val density = resources.displayMetrics.density
        val availableImageHeight = (heightPx - (54f * density).toInt()).coerceAtLeast(1)
        val heightLimitedImageWidth = (availableImageHeight / style.heightRatio).toInt()
        val widthLimitedCard = (widthPx / 2.3f).toInt()
        val horizontalCardPadding = (12f * density).toInt()
        return minOf(
            heightLimitedImageWidth + horizontalCardPadding,
            widthLimitedCard
        ).coerceAtLeast(1)
    }

    private fun toggleLayout() {
        val current = section ?: return
        val list = binding?.grid ?: return
        val first = (list.layoutManager as? LinearLayoutManager)
            ?.findFirstVisibleItemPosition() ?: RecyclerView.NO_POSITION
        chosenLayouts[current.id] = if (layoutFor(current.id) == SeeAllLayout.LIST) {
            SeeAllLayout.GRID
        } else {
            SeeAllLayout.LIST
        }
        updateLayoutButton()
        bindContent(current)
        if (first != RecyclerView.NO_POSITION) {
            (list.layoutManager as? LinearLayoutManager)?.scrollToPositionWithOffset(first, 0)
        }
    }

    /** The button shows the layout it switches to. */
    private fun updateLayoutButton() {
        val current = section ?: return
        val buttonView = layoutButtonView ?: return
        val isList = presentationLayoutFor(current.id) == SeeAllLayout.LIST
        val iconRes = if (isList) R.drawable.ic_view_grid else R.drawable.ic_view_list
        buttonView.apply {
            setImageResource(iconRes)
            contentDescription = getString(
                if (isList) R.string.see_all_show_grid else R.string.see_all_show_list
            )
            isVisible = current.cards.isNotEmpty()
        }
    }

    /** Load the next API page from the current Home section's own source. */
    private fun loadHomeMore() {
        val current = section ?: return
        if (homeLoading || !homeHasMore || current.id !in PAGED_HOME_SECTION_IDS) return
        homeLoading = true
        bindContent(current)
        val requestedPage = homePage + 1
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val result = viewModel.loadHomePage(current.id, requestedPage)
                val pageSection = HomeData(sections = listOf(result.first))
                    .toUi(requireContext())
                    .firstOrNull()
                val incoming = pageSection?.cards.orEmpty()
                val knownIds = current.cards.map { it.id }.toSet()
                val unique = incoming.filterNot { it.id in knownIds }
                homeAdditionalCards = homeAdditionalCards + unique
                homePage = requestedPage
                homeHasMore = result.second
                section = current.copy(cards = current.cards + unique)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                android.util.Log.w("SeeAllFragment", "Home page failed", error)
            } finally {
                homeLoading = false
                section?.let(::bindContent)
            }
        }
    }

    /** Click and auto-play behavior shared by the list and the grid. */
    private fun onItemClick(clicked: HomeSection, index: Int) {
        val selectedCard = clicked.cards.getOrNull(index)
        if (selectedCard?.isLoadMore == true) {
            if (browseMode) {
                browseTypeForCategory(clicked.id)?.let(browseViewModel::loadMore)
            } else if (searchQuery != null || taxonomyType != null) {
                searchTypeForCategory(clicked.id)?.let(searchViewModel::loadMore)
            } else {
                loadHomeMore()
            }
            return
        }
        if (clicked.style == CardStyle.CIRCLE) {
            clicked.cards.getOrNull(index)?.let { card ->
                val host = activity as? MainActivity
                when (clicked.id) {
                    "home_author", "mobile_search_author", "home_favorite_authors" -> host?.openAuthor(card.id)
                    else -> host?.openAuthor(card.id)
                }
            }
        } else {
            val card = clicked.cards.getOrNull(index)
            val type = card?.contentType
            if (card != null && type != null) {
                when {
                    type == ContentType.SONG ->
                        (activity as? MainActivity)?.openSongMusicXmlPlayer(
                            card.id, card.title,
                            MusicXmlAutoPlayPreferences.isEnabled(requireContext())
                        )

                    else -> PlaybackStarter.open(requireContext(), clicked, index)
                }
            } else if (card != null) {
                when {
                    clicked.id == "home_book" || clicked.id == "mobile_search_book" || clicked.id == "home_favorite_books" ->
                        (activity as? MainActivity)?.openBook(card.id)
                }
            }
        }
    }

    override fun onDestroyView() {
        binding = null
        layoutButtonView = null
        syncButtonView = null
        syncProgressView = null
        toolbarActionsView = null
        toolbarEndGroupView = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_SECTION_ID = "section_id"
        private const val ARG_QUERY = "search_query"
        private const val ARG_TAXONOMY_TYPE = "taxonomy_type"
        private const val ARG_TAXONOMY_ID = "taxonomy_id"
        private const val ARG_TAXONOMY_TITLE = "taxonomy_title"
        private const val ARG_BROWSE = "browse_mode"
        private const val SEARCH_PREVIEW_LIMIT = 5
        private val FAVORITE_LIBRARY_SECTION_IDS = setOf(
            "home_favorite_songs",
            "home_favorite_books",
            "home_favorite_authors"
        )
        private val PAGED_HOME_SECTION_IDS = setOf(
            "home_song",
            "home_latest_songs",
            "home_author",
            "home_videos",
        )

        fun newInstance(sectionId: String) = SeeAllFragment().apply {
            arguments = bundleOf(ARG_SECTION_ID to sectionId)
        }

        fun newBrowse() = SeeAllFragment().apply {
            arguments = bundleOf(ARG_BROWSE to true)
        }

        fun newSearch(query: String) = SeeAllFragment().apply {
            arguments = bundleOf(ARG_QUERY to query)
        }

        fun newTaxonomy(type: String, id: Int, title: String) = SeeAllFragment().apply {
            arguments = bundleOf(
                ARG_TAXONOMY_TYPE to type,
                ARG_TAXONOMY_ID to id,
                ARG_TAXONOMY_TITLE to title
            )
        }
    }
}

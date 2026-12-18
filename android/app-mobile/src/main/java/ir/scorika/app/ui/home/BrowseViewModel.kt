package ir.scorika.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.scorika.app.ui.search.SEARCH_AUTHORS_SECTION_ID
import ir.scorika.app.ui.search.SEARCH_BOOKS_SECTION_ID
import ir.scorika.app.ui.search.SEARCH_SONGS_SECTION_ID
import ir.scorika.core.data.PageResult
import ir.scorika.core.data.author.AuthorRepository
import ir.scorika.core.data.book.BookRepository
import ir.scorika.core.data.local.ContentType
import ir.scorika.core.data.song.SongRepository
import ir.scorika.core.domain.author.Author
import ir.scorika.core.domain.resolveAuthorCardTitle
import ir.scorika.core.domain.book.Book
import ir.scorika.core.domain.song.Song
import ir.scorika.core.util.ImageResolver
import ir.scorika.core.util.displayTitle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BrowseTabState(
    val cards: List<HomeCard> = emptyList(),
    /** Last successfully loaded page; zero means no successful page yet. */
    val page: Int = 0,
    val hasMore: Boolean = false,
    val loading: Boolean = false,
    val failed: Boolean = false
)

data class BrowseState(
    val tabs: Map<String, BrowseTabState> = mapOf(
        SEARCH_SONGS_SECTION_ID to BrowseTabState(),
        SEARCH_BOOKS_SECTION_ID to BrowseTabState(),
        SEARCH_AUTHORS_SECTION_ID to BrowseTabState()
    )
)

/** Independent latest-catalog pagination for Browse's Song, Book and Author tabs. */
class BrowseViewModel : ViewModel() {
    private val songs = SongRepository()
    private val books = BookRepository()
    private val authors = AuthorRepository()

    private val mutableState = MutableStateFlow(BrowseState())
    val state = mutableState.asStateFlow()
    private var started = false

    fun start() {
        if (started) return
        started = true
        listOf(
            SEARCH_SONGS_SECTION_ID,
            SEARCH_BOOKS_SECTION_ID,
            SEARCH_AUTHORS_SECTION_ID
        ).forEach(::loadNext)
    }

    fun loadMore(sectionId: String) = loadNext(sectionId)

    fun retry(sectionId: String) = loadNext(sectionId)

    private fun loadNext(sectionId: String) {
        val current = mutableState.value.tabs[sectionId] ?: return
        if (current.loading || (!current.failed && current.page > 0 && !current.hasMore)) return
        val requestedPage = if (current.failed && current.page == 0) 1 else current.page + 1
        mutableState.update { state ->
            state.copy(tabs = state.tabs + (sectionId to current.copy(loading = true, failed = false)))
        }
        viewModelScope.launch {
            try {
                val page = when (sectionId) {
                    SEARCH_SONGS_SECTION_ID -> {
                        val result = songs.getLatestSongsPage(requestedPage, PageResult.PAGE_SIZE)
                        result.items.map { it.toBrowseCard() } to result.hasMore
                    }
                    SEARCH_BOOKS_SECTION_ID -> {
                        val result = books.getLatestBooksPage(requestedPage, PageResult.PAGE_SIZE)
                        result.items.map { it.toBrowseCard() } to result.hasMore
                    }
                    SEARCH_AUTHORS_SECTION_ID -> {
                        val result = authors.getLatestAuthorsPage(requestedPage, PageResult.PAGE_SIZE)
                        result.items.map { it.toBrowseCard() } to result.hasMore
                    }
                    else -> return@launch
                }
                mutableState.update { state ->
                    val old = state.tabs[sectionId] ?: BrowseTabState()
                    val merged = (old.cards + page.first).distinctBy { it.id }
                    state.copy(
                        tabs = state.tabs + (
                            sectionId to old.copy(
                                cards = merged,
                                page = requestedPage,
                                hasMore = page.second,
                                loading = false,
                                failed = false
                            )
                        )
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableState.update { state ->
                    val old = state.tabs[sectionId] ?: BrowseTabState()
                    state.copy(tabs = state.tabs + (sectionId to old.copy(loading = false, failed = true)))
                }
            }
        }
    }

    private fun Song.toBrowseCard() = HomeCard(
        id = id,
        title = displayTitle(),
        subtitle = "",
        image = thumb,
        contentType = ContentType.SONG,
        playCount = meta?.ncp,
        catalogKind = CatalogItemKind.SONG,
        relatedBookIds = bookIds,
        relatedAuthorIds = authorIds
    )

    private fun Book.toBrowseCard() = HomeCard(
        id = id,
        title = displayTitle().ifBlank { id },
        subtitle = "",
        image = ImageResolver.book(meta),
        contentType = null,
        catalogKind = CatalogItemKind.BOOK,
        relatedAuthorIds = authorIds
    )

    private fun Author.toBrowseCard(): HomeCard {
        val title = resolveAuthorCardTitle(names)
        return HomeCard(
            id = id,
            title = title.primary.ifBlank { id },
            subtitle = title.secondary.orEmpty(),
            image = ImageResolver.authorThumb(meta),
            contentType = null,
            catalogKind = CatalogItemKind.AUTHOR
        )
    }
}

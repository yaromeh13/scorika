package ir.scorika.app.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ir.scorika.tv.data.home.HomeRepository
import ir.scorika.core.data.home.HomeFeedEntry
import ir.scorika.core.data.home.HomeFeedRepository
import ir.scorika.core.data.home.AdvertiseRepository
import ir.scorika.core.data.local.entity.AdvertiseEntity
import ir.scorika.core.data.local.AccountContentType
import ir.scorika.core.data.local.DatabaseProvider
import ir.scorika.core.data.book.BookRepository
import ir.scorika.core.data.song.SongRepository
import ir.scorika.core.data.author.AuthorRepository
import ir.scorika.core.domain.book.Book
import ir.scorika.core.domain.song.Song
import ir.scorika.core.domain.author.Author
import ir.scorika.core.domain.home.HomeFeedSection
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Raw data only; titles are resolved by the UI so they follow the current language. */
data class HomeData(
    val loading: Boolean = true,
    val sections: List<HomeFeedSection> = emptyList(),
    val promotedFeed: List<HomeFeedEntry> = emptyList(),
    val advertisements: List<AdvertiseEntity> = emptyList(),
    val accountFavoriteSongs: List<Song> = emptyList(),
    val accountFavoriteBooks: List<Book> = emptyList(),
    val accountFavoriteAuthors: List<Author> = emptyList()
) {
    val isEmpty: Boolean
        get() = sections.isEmpty() && accountFavoriteSongs.isEmpty() && accountFavoriteBooks.isEmpty() &&
            accountFavoriteAuthors.isEmpty() && advertisements.isEmpty() && promotedFeed.none { it.content != null }
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HomeRepository()
    private val homeFeedRepository = HomeFeedRepository()
    private val advertiseRepository = AdvertiseRepository()
    private val accountFavoriteDao = DatabaseProvider.database().accountFavoriteDao()
    private val bookRepository = BookRepository()
    private val songRepository = SongRepository()
    private val authorRepository = AuthorRepository()

    private val _data = MutableStateFlow(HomeData())
    val data = _data.asStateFlow()
    private val _homeHasMore = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val homeHasMore = _homeHasMore.asStateFlow()

    private var job: Job? = null

    init {
        refresh()
    }

    /** Loads a page from the endpoint belonging to the requested Home section. */
    suspend fun loadHomePage(sectionId: String, page: Int): Pair<HomeFeedSection, Boolean> {
        val result = repository.getHomePage(sectionId, page)
        _homeHasMore.update { it + (sectionId to result.second) }
        return result
    }

    fun hasMore(sectionId: String): Boolean = _homeHasMore.value[sectionId] == true

    private suspend fun loadInitialHomePage(sectionId: String): HomeFeedSection? {
        val (section, hasMore) = repository.getHomePage(sectionId, 1)
        _homeHasMore.update { it + (sectionId to hasMore) }
        val hasItems = when (section) {
            is HomeFeedSection.Songs -> section.items.isNotEmpty()
            is HomeFeedSection.Authors -> section.items.isNotEmpty()
            is HomeFeedSection.Books -> section.items.isNotEmpty()
            else -> false
        }
        return section.takeIf { hasItems }
    }

    fun refresh() {
        job?.cancel()
        _data.value = HomeData()
        _homeHasMore.value = emptyMap()
        job = viewModelScope.launch {
            // Startup feed refresh: each remote section below runs independently.
            // To add, remove or reorder Home sections, edit this list.
            val sources: List<Flow<Loadable>> = listOf(
                //remote { loadInitialHomePage("home_song") },
                //remote { loadInitialHomePage("home_latest_songs") },
                remote { loadInitialHomePage("home_book") },
                remote { loadInitialHomePage("home_author") },
                local(repository.observePlaybackHistorySongsRow()),

            )

            val sections = combine(sources) { results -> results.toList() }

            val accountFavoriteSongs = accountFavoriteDao
                .observeFavorites(AccountContentType.SONG.value, 0)
                .mapLatest { rows ->
                    rows.mapNotNull { row ->
                        try {
                            songRepository.getSong(row.mediaId.toString())
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            null
                        }
                    }
                }
                .onStart { emit(emptyList()) }
                .catch { emit(emptyList()) }

            val accountFavoriteBooks = accountFavoriteDao
                .observeFavorites(AccountContentType.BOOK.value, 0)
                .mapLatest { rows ->
                    rows.mapNotNull { row ->
                        try {
                            bookRepository.getBook(row.mediaId.toString())
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            null
                        }
                    }
                }
                .onStart { emit(emptyList()) }
                .catch { emit(emptyList()) }

            val accountFavoriteAuthors = accountFavoriteDao
                .observeFavorites(AccountContentType.AUTHOR.value, 0)
                .mapLatest { rows ->
                    rows.mapNotNull { row ->
                        try {
                            authorRepository.getAuthor(row.mediaId.toString())
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            null
                        }
                    }
                }
                .onStart { emit(emptyList()) }
                .catch { emit(emptyList()) }

            val accountCatalog = combine(
                accountFavoriteSongs,
                accountFavoriteBooks,
                accountFavoriteAuthors
            ) { songs, books, authors ->
                Triple(songs, books, authors)
            }

            val homeState = combine(sections, accountCatalog) { results, catalog ->
                HomeData(
                    loading = results.any { it.pending },
                    sections = results.mapNotNull { it.section },
                    accountFavoriteSongs = catalog.first,
                    accountFavoriteBooks = catalog.second,
                    accountFavoriteAuthors = catalog.third
                )
            }

            val promotedFeed = flow {
                emit(emptyList<HomeFeedEntry>())
                emit(homeFeedRepository.getPromotedFeed())
            }.catch { emit(emptyList()) }

            val advertisements = advertiseRepository.observe()
                .onStart { emit(emptyList()) }
                .catch { emit(emptyList()) }

            combine(homeState, promotedFeed, advertisements) { state, promoted, ads ->
                state.copy(promotedFeed = promoted, advertisements = ads)
            }.collect { _data.value = it }
        }
    }

    private class Loadable(val section: HomeFeedSection?, val pending: Boolean = false)

    private fun remote(load: suspend () -> HomeFeedSection?): Flow<Loadable> = flow {
        emit(Loadable(null, pending = true))
        val section = try {
            load()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        emit(Loadable(section))
    }

    private fun local(source: Flow<HomeFeedSection?>): Flow<Loadable> = flow {
        emit(Loadable(null))
        source.collect { emit(Loadable(it)) }
    }.catch { emit(Loadable(null)) }
}

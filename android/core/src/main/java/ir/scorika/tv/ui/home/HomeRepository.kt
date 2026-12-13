package ir.scorika.tv.data.home

import ir.scorika.tv.data.artist.ArtistRepository
import ir.scorika.tv.data.author.AuthorRepository
import ir.scorika.tv.data.book.BookRepository
import ir.scorika.tv.data.album.AlbumRepository
import ir.scorika.tv.favorite.FavoriteManager
import ir.scorika.tv.data.local.ContentType
import ir.scorika.tv.data.local.DatabaseProvider
import ir.scorika.tv.data.local.playback.PlaybackHistoryRepository
import ir.scorika.tv.data.video.VideoRepository
import ir.scorika.tv.data.song.SongRepository
import ir.scorika.tv.playback.PlaybackSource
import ir.scorika.tv.domain.home.HomeFeedSection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest

class HomeRepository(
    private val songRepository: SongRepository = SongRepository(),
    private val authorRepository: AuthorRepository = AuthorRepository(),
    private val bookRepository: BookRepository = BookRepository()
) {

    private val playbackHistoryRepository =
        PlaybackHistoryRepository(
            DatabaseProvider
                .database()
                .playbackHistoryDao()
        )

    // Recently Played Songs
    //==================================================

// PLAYBACK HISTORY - SONGS
    //==================================================

    fun observePlaybackHistorySongsRow(): Flow<HomeFeedSection?> {

        return playbackHistoryRepository
            .observeLastPlayed(
                type = ContentType.SONG.value,
                userId = 0,
                limit = 30
            )
            .map { history ->

                if (history.isEmpty()) {
                    return@map null
                }

                val songs =
                    songRepository.getByIds(
                        history.map {
                            it.mediaId.toString()
                        }
                    )

                if (songs.isEmpty()) {
                    return@map null
                }

                HomeFeedSection.Songs(

                    title = "Recently Played",

                    items = songs,

                    sessionId = "home_history_songs",

                    sessionTitle = "Recently Played",

                    sessionSource = PlaybackSource.HOME

                )

            }

    }

    // Top Songs
    //==================================================
    suspend fun buildTopSongsRow(): HomeFeedSection? {

        return try {
            val songs = songRepository.getTopSongs()
            if (songs.isEmpty())
                null
            else

                HomeFeedSection.Songs(

                    title = "Top Songs",

                    items = songs,

                    sessionId = "home_song",

                    sessionTitle = "Top Songs",

                    sessionSource = PlaybackSource.HOME

                )

        } catch (e: Exception) {

            null

        }

    }

    /** One source-aware page for the mobile Top Songs See All flow. */
    suspend fun getTopSongsPage(page: Int): Pair<HomeFeedSection, Boolean> {
        val result = songRepository.getTopSongsPage(page)
        return HomeFeedSection.Songs(
            title = "Top Songs",
            items = result.items,
            sessionId = "home_song",
            sessionTitle = "Top Songs",
            sessionSource = PlaybackSource.HOME
        ) to result.hasMore
    }

    /** Source-aware Home paging. Each section keeps its own endpoint, type filter and API order. */
    suspend fun getHomePage(sectionId: String, page: Int): Pair<HomeFeedSection, Boolean> {
        require(page >= 1)
        return when (sectionId) {
            "home_song" -> {
                val result = songRepository.getTopSongsPage(page)
                HomeFeedSection.Songs("Top Songs", result.items, "home_song", "Top Songs", PlaybackSource.HOME) to result.hasMore
            }
            "home_latest_songs" -> {
                val result = songRepository.getLatestSongsPage(page)
                HomeFeedSection.Songs(null, result.items, "home_latest_songs", "Latest Songs", PlaybackSource.HOME) to result.hasMore
            }
            "home_author" -> {
                val result = authorRepository.getTopAuthorsPage(page)
                HomeFeedSection.Authors(null, result.items, "home_author", "Authors", PlaybackSource.HOME) to result.hasMore
            }
            "home_book" -> {
                val result = bookRepository.getTopBooksPage(page)
                HomeFeedSection.Books(null, result.items, "home_book", "Books", PlaybackSource.HOME) to result.hasMore
            }

            else -> error("Home section is not API-paginated: $sectionId")
        }
    }

    /** Latest songs are fetched from /song/latest; preserve the API date/act ordering. */
    suspend fun buildLatestSongsRow(): HomeFeedSection? {
        return try {
            val songs = songRepository.getLatestSongs()
            if (songs.isEmpty()) null
            else HomeFeedSection.Songs(
                title = null,
                items = songs,
                sessionId = "home_latest_songs",
                sessionTitle = "Latest Songs",
                sessionSource = PlaybackSource.HOME
            )
        } catch (e: Exception) {
            null
        }
    }

    /** Regular Videos are fetched with t=video, synchronized to Room, and returned in API order. */


    //==================================================
    // FAVORITES - HOME ROWS
    //==================================================

    fun observeFavoriteSongsRow(): Flow<HomeFeedSection?> =
        FavoriteManager.observeFavorites(ContentType.SONG).mapLatest { favorites ->
            val items = songRepository.getByIds(favorites.map { it.mediaId.toString() })
            if (items.isEmpty()) null else HomeFeedSection.Songs(
                title = "Favorite Songs",
                items = items,
                sessionId = "home_favorite_songs",
                sessionTitle = "Favorite Songs",
                sessionSource = PlaybackSource.HOME
            )
        }

}



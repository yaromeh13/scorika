package ir.scorika.tv.data.search

import ir.scorika.tv.data.album.AlbumRepository
import ir.scorika.tv.data.book.BookRepository
import ir.scorika.tv.data.author.AuthorRepository
import ir.scorika.tv.data.local.DatabaseUpdater
import ir.scorika.tv.data.podcast.PodcastRepository
import ir.scorika.tv.data.video.VideoRepository
import ir.scorika.tv.data.musicvideo.MusicVideoRepository
import ir.scorika.tv.network.ApiClient

class SearchRepository(
    private val albumRepository: AlbumRepository = AlbumRepository(),
    private val videoRepository: VideoRepository = VideoRepository(),
    private val musicVideoRepository: MusicVideoRepository = MusicVideoRepository(),
    private val podcastRepository: PodcastRepository = PodcastRepository(),
    private val bookRepository: BookRepository = BookRepository(),
    private val authorRepository: AuthorRepository = AuthorRepository()
) {
    suspend fun search(
        query: String,
        type: String = SearchApiContract.DEFAULT_TYPE,
        page: Int = SearchApiContract.FIRST_PAGE,
        taxonomyType: String? = null,
        taxonomyId: Int? = null,
        authorization: String? = null
    ): SearchDto {
        val term = query.trim()
        require(type in SearchApiContract.TYPES) { "Unsupported search category: $type" }
        require(page >= SearchApiContract.FIRST_PAGE) { "Search page must be 1 or greater" }
        require(taxonomyType == null || taxonomyType == "genre" || taxonomyType == "mode") {
            "Unsupported taxonomy filter: $taxonomyType"
        }
        require((taxonomyType == null) == (taxonomyId == null) && (taxonomyId == null || taxonomyId > 0)) {
            "Taxonomy type and positive ID must be provided together"
        }
        if (term.isEmpty() && taxonomyId == null) return SearchDto()

        val response = ApiClient.api.search(
            query = term,
            category = type.takeUnless { it == SearchApiContract.DEFAULT_TYPE },
            pageNumber = page,
            taxonomyType = taxonomyType,
            taxonomyId = taxonomyId,
            taxonomyScope = if (taxonomyType == "genre") "tree" else null,
            authorization = authorization
        )

        // Each page contains only the requested category, except the initial All page.
        response.books?.let { if (it.isNotEmpty()) it.forEach { dto -> bookRepository.cacheMini(dto) } }
        response.authors?.let { if (it.isNotEmpty()) it.forEach { dto -> authorRepository.cacheMini(dto) } }
        response.artists?.let { if (it.isNotEmpty()) DatabaseUpdater.artist.syncMini(it) }
        response.albums?.let { if (it.isNotEmpty()) DatabaseUpdater.album.syncMini(it) }
        response.songs?.let { if (it.isNotEmpty()) DatabaseUpdater.song.syncMini(it) }
        response.videos?.let { if (it.isNotEmpty()) videoRepository.sync(it) }
        response.musicvideos?.let { if (it.isNotEmpty()) musicVideoRepository.sync(it) }
        response.podcasts?.let { if (it.isNotEmpty()) podcastRepository.sync(it) }

        return response
    }
}

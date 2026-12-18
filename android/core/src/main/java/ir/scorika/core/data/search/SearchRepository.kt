package ir.scorika.core.data.search

import ir.scorika.core.data.author.AuthorRepository
import ir.scorika.core.data.book.BookRepository
import ir.scorika.core.data.local.DatabaseUpdater
import ir.scorika.core.network.ApiClient

class SearchRepository(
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
        response.songs?.let { if (it.isNotEmpty()) DatabaseUpdater.song.syncMini(it) }
        return response
    }
}

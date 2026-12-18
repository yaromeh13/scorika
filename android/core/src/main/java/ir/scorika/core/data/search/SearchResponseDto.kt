package ir.scorika.core.data.search

import ir.scorika.core.data.author.AuthorDto
import ir.scorika.core.data.book.BookDto
import ir.scorika.core.data.song.SongDto

data class SearchResponseDto(
    val search: SearchDto
)

data class SearchDto(
    val q: String? = null,
    val books: List<BookDto>? = null,
    val authors: List<AuthorDto>? = null,
    val songs: List<SongDto>? = null,
    val pagination: Map<String, SearchPaginationDto>? = null
)

data class SearchPaginationDto(
    val page: Int = SearchApiContract.FIRST_PAGE,
    val per_page: Int = SearchApiContract.PAGE_SIZE,
    val has_more: Boolean = false
)

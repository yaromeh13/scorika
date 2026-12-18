package ir.scorika.core.data.author

import ir.scorika.core.data.book.BookDto
import ir.scorika.core.data.song.SongDto

data class AuthorDto(
    val id: String? = null,
    val name: String? = null,
    val url: String? = null,
    val names: Map<String, String>? = null,
    val meta: Map<String, Any?>? = null,
    val books: List<BookDto>? = null,
    val songs: List<SongDto>? = null,
    val full: Boolean? = null
)

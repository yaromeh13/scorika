package ir.scorika.core.data.book

import ir.scorika.core.data.Seller
import ir.scorika.core.data.song.SongDto

data class BookAuthorDto(
    val id: String? = null,
    val name: String? = null,
    val url: String? = null,
    val names: Map<String, String>? = null,
    val meta: Map<String, Any?>? = null
)

data class BookDto(
    val id: String? = null,
    val name: String? = null,
    val url: String? = null,
    val names: Map<String, String>? = null,
    val meta: Map<String, Any?>? = null,
    val authors: List<BookAuthorDto>? = null,
    val songs: List<SongDto>? = null,
    val full: Boolean? = null,
    val seller: List<Seller>? = null
)

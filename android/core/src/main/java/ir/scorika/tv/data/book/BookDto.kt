package ir.scorika.tv.data.book

import ir.scorika.tv.data.song.SongDto
import ir.scorika.tv.data.Seller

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

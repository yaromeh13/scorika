package ir.scorika.core.data.song

import ir.scorika.core.data.LyricsEntry
import ir.scorika.core.data.MediaMeta
import ir.scorika.core.data.MediaSource
import ir.scorika.core.data.Seller
import ir.scorika.core.data.author.AuthorDto
import ir.scorika.core.data.book.BookDto

data class SongDto(
    val id: String?,
    val name: String?,
    val names: Map<String, String>? = null,
    val books: List<BookDto>? = null,
    val authors: List<AuthorDto>? = null,
    val meta: MediaMeta? = null,
    val sources: List<MediaSource>? = null,
    /** Full MusicXML filename list returned by the Scorika Song detail API (xmls). */
    val xmls: List<String>? = null,
    val lyrics: List<LyricsEntry>? = null,
    val trk: Int? = null,
    val seller: List<Seller>? = null
)

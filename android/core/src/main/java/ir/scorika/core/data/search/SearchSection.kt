package ir.scorika.core.data.search

import ir.scorika.core.domain.author.Author
import ir.scorika.core.domain.song.Song
import ir.scorika.core.domain.book.Book



sealed class SearchSection {

    data class Authors(val items: List<Author>) : SearchSection()
    data class Songs(val items: List<Song>) : SearchSection()
    data class Books(val items: List<Book>) : SearchSection()

}

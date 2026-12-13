package ir.scorika.tv.data.search

import ir.scorika.tv.domain.author.Author
import ir.scorika.tv.domain.song.Song
import ir.scorika.tv.domain.book.Book



sealed class SearchSection {

    data class Authors(val items: List<Author>) : SearchSection()
    data class Songs(val items: List<Song>) : SearchSection()
    data class Books(val items: List<Book>) : SearchSection()

}

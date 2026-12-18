package ir.scorika.core.data.local

import ir.scorika.core.data.author.AuthorDto
import ir.scorika.core.data.local.SongEntityMapper
import ir.scorika.core.data.book.BookDto
import ir.scorika.core.data.song.SongDto
import org.junit.Assert.assertEquals
import org.junit.Test

class SongCatalogRelationsTest {

    @Test
    fun fullSongRelationsArePersistedAndRestored() {
        val dto = SongDto(
            id = "song-1",
            name = "Test song",
            books = listOf(BookDto(id = "book-2", name = "Test book")),
            authors = listOf(AuthorDto(id = "author-3", name = "Test author"))
        )

        val entity = SongEntityMapper.fromDto(dto, isFull = true)
        val song = SongEntityMapper.toDomain(entity)

        assertEquals(listOf("book-2"), song.bookIds)
        assertEquals(listOf("author-3"), song.authorIds)
    }

    @Test
    fun summaryWithoutRelationsDoesNotEraseCachedDetailRelations() {
        val full = SongEntityMapper.fromDto(
            SongDto(
                id = "song-1",
                name = "Test song",
                books = listOf(BookDto(id = "book-2")),
                authors = listOf(AuthorDto(id = "author-3"))
            ),
            isFull = true
        )

        val merged = SongEntityMapper.merge(
            full,
            SongDto(id = "song-1", name = "Updated title"),
            isFull = false
        )
        val song = SongEntityMapper.toDomain(merged)

        assertEquals(listOf("book-2"), song.bookIds)
        assertEquals(listOf("author-3"), song.authorIds)
    }

    @Test
    fun explicitEmptyRelationsClearCachedRelations() {
        val full = SongEntityMapper.fromDto(
            SongDto(
                id = "song-1",
                name = "Test song",
                books = listOf(BookDto(id = "book-2")),
                authors = listOf(AuthorDto(id = "author-3"))
            ),
            isFull = true
        )

        val merged = SongEntityMapper.merge(
            full,
            SongDto(id = "song-1", name = "Test song", books = emptyList(), authors = emptyList()),
            isFull = true
        )
        val song = SongEntityMapper.toDomain(merged)

        assertEquals(emptyList<String>(), song.bookIds)
        assertEquals(emptyList<String>(), song.authorIds)
    }
}

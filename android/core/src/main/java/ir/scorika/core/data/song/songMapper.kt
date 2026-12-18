package ir.scorika.tv.domain.song

import ir.scorika.core.data.song.SongDto
import ir.scorika.core.domain.song.Song

object SongMapper {
    fun map(dto: SongDto): Song = Song(
        id = dto.id ?: "",
        name = dto.name,
        names = dto.names ?: emptyMap(),
        bookIds = dto.books.orEmpty().mapNotNull { it.id },
        authorIds = dto.authors.orEmpty().mapNotNull { it.id },
        meta = dto.meta,
        sources = dto.sources ?: emptyList(),
        seller = dto.seller ?: emptyList()
    )

    fun mapList(list: List<SongDto>): List<Song> = list.map(::map)
}

package ir.scorika.tv.domain.song

import ir.scorika.tv.data.song.SongDto

object SongMapper {
    fun map(dto: SongDto): Song = Song(
        id = dto.id ?: "",
        name = dto.name,
        names = dto.names ?: emptyMap(),
        bookIds = dto.books.orEmpty().mapNotNull { it.id },
        authorIds = dto.authors.orEmpty().mapNotNull { it.id },
        parents = dto.parents ?: emptyList(),
        meta = dto.meta,
        sources = dto.sources ?: emptyList(),
        seller = dto.seller ?: emptyList()
    )

    fun mapList(list: List<SongDto>): List<Song> = list.map(::map)
}

package ir.scorika.core.data.local

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ir.scorika.core.data.author.AuthorDto
import ir.scorika.core.data.local.entity.AuthorEntity
import ir.scorika.core.domain.author.Author

object AuthorEntityMapper {
    private val gson = Gson()
    private val stringMapType = object : TypeToken<Map<String, String>>() {}.type
    private val anyMapType = object : TypeToken<Map<String, Any?>>() {}.type
    private val stringListType = object : TypeToken<List<String>>() {}.type

    fun fromDto(dto: AuthorDto, isFull: Boolean) = AuthorEntity(
        id = requireNotNull(dto.id),
        name = dto.name,
        url = dto.url,
        names = gson.toJson(dto.names.orEmpty()),
        meta = gson.toJson(dto.meta.orEmpty()),
        bookIds = gson.toJson(dto.books.orEmpty().mapNotNull { it.id }),
        songIds = gson.toJson(dto.songs.orEmpty().mapNotNull { it.id }),
        isFull = isFull,
        updatedAt = System.currentTimeMillis()
    )

    fun merge(old: AuthorEntity, dto: AuthorDto, isFull: Boolean) = old.copy(
        name = dto.name ?: old.name,
        url = dto.url ?: old.url,
        names = dto.names?.let { gson.toJson(it) } ?: old.names,
        meta = dto.meta?.let { gson.toJson(it) } ?: old.meta,
        bookIds = dto.books?.let { gson.toJson(it.mapNotNull { book -> book.id }) } ?: old.bookIds,
        songIds = dto.songs?.let { gson.toJson(it.mapNotNull { song -> song.id }) } ?: old.songIds,
        isFull = old.isFull || isFull,
        updatedAt = System.currentTimeMillis()
    )

    fun toDomain(entity: AuthorEntity) = Author(
        id = entity.id,
        name = entity.name,
        url = entity.url,
        names = gson.fromJson(entity.names, stringMapType),
        meta = gson.fromJson(entity.meta, anyMapType),
        bookIds = gson.fromJson(entity.bookIds, stringListType),
        songIds = gson.fromJson(entity.songIds, stringListType)
    )
}

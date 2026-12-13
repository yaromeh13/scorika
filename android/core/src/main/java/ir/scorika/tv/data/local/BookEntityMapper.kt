package ir.scorika.tv.data.local

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ir.scorika.tv.data.book.BookDto
import ir.scorika.tv.data.local.entity.BookEntity
import ir.scorika.tv.domain.book.Book

object BookEntityMapper {
    private val gson = Gson()
    private val stringMapType = object : TypeToken<Map<String, String>>() {}.type
    private val anyMapType = object : TypeToken<Map<String, Any?>>() {}.type
    private val stringListType = object : TypeToken<List<String>>() {}.type

    fun fromDto(dto: BookDto, isFull: Boolean) = BookEntity(
        id = requireNotNull(dto.id),
        name = dto.name,
        url = dto.url,
        names = gson.toJson(dto.names.orEmpty()),
        meta = gson.toJson(dto.meta.orEmpty()),
        authorIds = gson.toJson(dto.authors.orEmpty().mapNotNull { it.id }),
        songIds = gson.toJson(dto.songs.orEmpty().mapNotNull { it.id }),
        isFull = isFull,
        updatedAt = System.currentTimeMillis()
    )

    fun merge(old: BookEntity, dto: BookDto, isFull: Boolean) = old.copy(
        name = dto.name ?: old.name,
        url = dto.url ?: old.url,
        names = dto.names?.let(gson::toJson) ?: old.names,
        meta = dto.meta?.let(gson::toJson) ?: old.meta,
        authorIds = dto.authors?.let { gson.toJson(it.mapNotNull(BookAuthorId::id)) } ?: old.authorIds,
        songIds = dto.songs?.let { gson.toJson(it.mapNotNull { song -> song.id }) } ?: old.songIds,
        isFull = old.isFull || isFull,
        updatedAt = System.currentTimeMillis()
    )

    fun toDomain(entity: BookEntity) = Book(
        id = entity.id,
        name = entity.name,
        url = entity.url,
        names = gson.fromJson(entity.names, stringMapType),
        meta = gson.fromJson(entity.meta, anyMapType),
        authorIds = gson.fromJson(entity.authorIds, stringListType),
        songIds = gson.fromJson(entity.songIds, stringListType)
    )

    private object BookAuthorId {
        fun id(author: ir.scorika.tv.data.book.BookAuthorDto): String? = author.id
    }
}

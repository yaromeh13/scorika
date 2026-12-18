package ir.scorika.core.data.local

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ir.scorika.core.data.Seller
import ir.scorika.core.data.book.BookDto
import ir.scorika.core.data.local.entity.BookEntity
import ir.scorika.core.domain.book.Book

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
        updatedAt = System.currentTimeMillis(),
        seller = gson.toJson(dto.seller.orEmpty())
    )

    fun merge(old: BookEntity, dto: BookDto, isFull: Boolean) = old.copy(
        name = dto.name ?: old.name,
        url = dto.url ?: old.url,
        names = dto.names?.let { gson.toJson(it) } ?: old.names,
        meta = dto.meta?.let { incoming ->
            val merged = incoming.toMutableMap()
            val oldAudioPath = runCatching {
                gson.fromJson<Map<String, Any?>>(old.meta, anyMapType)?.get("adu") as? String
            }.getOrNull()
            val incomingAudioPath = merged["adu"] as? String
            if (incomingAudioPath.isNullOrBlank() && !oldAudioPath.isNullOrBlank()) {
                merged["adu"] = oldAudioPath
            }
            gson.toJson(merged)
        } ?: old.meta,
        authorIds = dto.authors?.let { authors -> gson.toJson(authors.mapNotNull { it.id }) } ?: old.authorIds,
        songIds = dto.songs?.let { gson.toJson(it.mapNotNull { song -> song.id }) } ?: old.songIds,
        seller = dto.seller?.let { gson.toJson(it) } ?: old.seller,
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
        songIds = gson.fromJson(entity.songIds, stringListType),
        seller = gson.fromJson(entity.seller, object : TypeToken<List<Seller>>() {}.type)
    )
}

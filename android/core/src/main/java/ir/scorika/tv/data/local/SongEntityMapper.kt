package ir.scorika.tv.data.local

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ir.scorika.tv.data.LyricsEntry
import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.data.MediaSource
import ir.scorika.tv.data.ParentMini
import ir.scorika.tv.data.Seller
import ir.scorika.tv.data.local.entity.SongEntity
import ir.scorika.tv.data.song.SongDto
import ir.scorika.tv.domain.song.Song

object SongEntityMapper {
    private val gson = Gson()
    private val namesType = object : TypeToken<Map<String, String>>() {}.type

    fun fromDto(dto: SongDto, isFull: Boolean) = SongEntity(
        id = dto.id ?: "",
        name = dto.name,
        names = gson.toJson(dto.names ?: emptyMap<String, String>()),
        bookIds = gson.toJson(dto.books?.mapNotNull { it.id } ?: emptyList<String>()),
        authorIds = gson.toJson(dto.authors?.mapNotNull { it.id } ?: emptyList<String>()),
        parentIds = gson.toJson(dto.parents ?: emptyList<ParentMini>()),
        meta = gson.toJson(dto.meta),
        sources = gson.toJson(dto.sources ?: emptyList<MediaSource>()),
        xmlSources = gson.toJson(dto.xmls ?: emptyList<String>()),
        lyrics = gson.toJson(dto.lyrics ?: emptyList<LyricsEntry>()),
        isFull = isFull && dto.xmls != null,
        updatedAt = System.currentTimeMillis(),
        seller = gson.toJson(dto.seller ?: emptyList<Seller>())
    )

    fun merge(old: SongEntity, dto: SongDto, isFull: Boolean): SongEntity = old.copy(
        name = dto.name ?: old.name,
        names = if (dto.names != null) gson.toJson(dto.names) else old.names,
        bookIds = dto.books?.let { gson.toJson(it.mapNotNull { book -> book.id }) } ?: old.bookIds,
        authorIds = dto.authors?.let { gson.toJson(it.mapNotNull { author -> author.id }) } ?: old.authorIds,
        parentIds = dto.parents?.let { gson.toJson(it) } ?: old.parentIds,
        meta = gson.toJson(mergeMeta(jsonToMeta(old.meta), dto.meta)),
        sources = dto.sources?.let { gson.toJson(it) } ?: old.sources,
        // null means a summary response omitted XML metadata; [] from a full
        // response is authoritative and clears the previous source list.
        xmlSources = dto.xmls?.let { gson.toJson(it) } ?: old.xmlSources,
        lyrics = dto.lyrics?.let { gson.toJson(it) } ?: old.lyrics,
        seller = dto.seller?.let { gson.toJson(it) } ?: old.seller,
        // A full detail response is complete only when the canonical xmls key is present.
        // Summary responses keep the previous full state unchanged.
        isFull = if (isFull) dto.xmls != null else old.isFull,
        updatedAt = System.currentTimeMillis()
    )

    fun toDomain(entity: SongEntity) = Song(
        id = entity.id,
        name = entity.name,
        names = jsonToNames(entity.names),
        bookIds = jsonToIds(entity.bookIds),
        authorIds = jsonToIds(entity.authorIds),
        parents = jsonToParents(entity.parentIds),
        meta = jsonToMeta(entity.meta),
        sources = jsonToSources(entity.sources),
        xmlSources = jsonToStringList(entity.xmlSources),
        lyrics = jsonToLyrics(entity.lyrics),
        seller = jsonToSeller(entity.seller)
    )

    fun toEntityList(list: List<SongDto>, isFull: Boolean) = list.map { fromDto(it, isFull) }
    fun toDomainList(list: List<SongEntity>) = list.map { toDomain(it) }

    fun jsonToIds(json: String): List<String> =
        if (json.isBlank()) emptyList() else gson.fromJson(json, object : TypeToken<List<String>>() {}.type)

    fun jsonToParents(json: String): List<ParentMini> =
        if (json.isBlank()) emptyList() else gson.fromJson(json, object : TypeToken<List<ParentMini>>() {}.type)

    fun jsonToNames(json: String): Map<String, String> =
        if (json.isBlank()) emptyMap() else gson.fromJson<Map<String, String>>(json, namesType)

    fun jsonToMeta(json: String): MediaMeta? =
        if (json.isBlank()) null else gson.fromJson(json, MediaMeta::class.java)

    fun jsonToLyrics(json: String): List<LyricsEntry> =
        if (json.isBlank()) emptyList() else gson.fromJson(json, object : TypeToken<List<LyricsEntry>>() {}.type)

    fun jsonToSeller(json: String): List<Seller> =
        if (json.isBlank()) emptyList() else gson.fromJson(json, object : TypeToken<List<Seller>>() {}.type)

    fun jsonToStringList(json: String): List<String> =
        if (json.isBlank()) emptyList() else gson.fromJson(json, object : TypeToken<List<String>>() {}.type)

    fun jsonToSources(json: String): List<MediaSource> =
        if (json.isBlank()) emptyList() else gson.fromJson(json, object : TypeToken<List<MediaSource>>() {}.type)

    private fun mergeMeta(old: MediaMeta?, new: MediaMeta?): MediaMeta? {
        if (new == null) return old
        return new.copy(
            type = new.type ?: old?.type, act = new.act ?: old?.act,
            tmb = new.tmb ?: old?.tmb, pic = new.pic ?: old?.pic, art = new.art ?: old?.art,
            lrc = new.lrc ?: old?.lrc, des = new.des ?: old?.des,
            gnr = new.gnr ?: old?.gnr, mod = new.mod ?: old?.mod, lan = new.lan ?: old?.lan,
            rls = new.rls ?: old?.rls, lik = new.lik ?: old?.lik,
            ncp = new.ncp ?: old?.ncp, dur = new.dur ?: old?.dur,
            tmv = new.tmv ?: old?.tmv, cvr = new.cvr ?: old?.cvr,
            gal = new.gal ?: old?.gal,
            adu = new.adu?.takeIf(String::isNotBlank) ?: old?.adu
        )
    }
}

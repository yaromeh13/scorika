package ir.scorika.core.data

import com.google.gson.JsonElement

data class GenreInfo(
    val id: Int? = null,
    val slug: String? = null,
    val name: String? = null
)

data class MediaMeta(
    val type: String? = null,
    val act: Int? = null,
    /** Primary image, equivalent to the first item of the legacy tmb array. */
    val tmb: String? = null,
    /** Full legacy tmb array, equivalent to the old pic field. */
    val pic: List<String>? = null,
    val art: String? = null,
    // The web API may return lyric references as either a string or an array.
    val lrc: JsonElement? = null,
    val des: String? = null,
    val gnr: List<Int>? = null,
    val mod: List<Int>? = null,
    val genres: List<GenreInfo>? = null,
    val lan: String? = null,
    /** Release date exposed by the catalog API as meta.rd. */
    val rd: String? = null,
    val rls: String? = null,
    val lik: Long? = null,
    val ncp: Long? = null,
    val dur: Long? = null,
    val tmv: String? = null,
    val cvr: String? = null,
    val gal: List<String>? = null,
    /** Relative audio download path supplied by Hamrahang (meta.adu). */
    val adu: String? = null
)

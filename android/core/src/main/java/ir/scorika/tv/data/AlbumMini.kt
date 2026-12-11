package ir.scorika.tv.data

import ir.scorika.tv.domain.LocalizedTitle

data class AlbumMini(
    val id: String? = null,
    override val name: String? = null,
    override val names: Map<String, String>? = null,
    val thumb: String? = null
) : LocalizedTitle

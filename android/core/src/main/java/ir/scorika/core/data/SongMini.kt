package ir.scorika.core.data

import ir.scorika.core.domain.LocalizedTitle

data class SongMini(
    val id: String? = null,
    val name: String? = null,
    override val names: Map<String, String>? = null,
    val thumb: String? = null
) : LocalizedTitle

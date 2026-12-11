package ir.scorika.tv.data

import ir.scorika.tv.domain.LocalizedTitle

data class ParentMini(
    val type: String,
    val id: String,
    override val name: String? = null,
    override val names: Map<String, String>? = null,
    val meta: MediaMeta? = null
) : LocalizedTitle

package ir.scorika.core.domain.author

import ir.scorika.core.domain.LocalizedTitle

data class Author(
    val id: String,
    val name: String?,
    val url: String?,
    override val names: Map<String, String>,
    val meta: Map<String, Any?>,
    val bookIds: List<String>,
    val songIds: List<String>
) : LocalizedTitle

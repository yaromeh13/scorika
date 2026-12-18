package ir.scorika.core.domain.book

import ir.scorika.core.data.Seller
import ir.scorika.core.domain.LocalizedTitle

data class Book(
    val id: String,
    val name: String?,
    val url: String?,
    override val names: Map<String, String>,
    val meta: Map<String, Any?>,
    val authorIds: List<String>,
    val songIds: List<String>,
    val seller: List<Seller> = emptyList()
) : LocalizedTitle

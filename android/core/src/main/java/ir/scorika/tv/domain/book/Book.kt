package ir.scorika.tv.domain.book

import ir.scorika.tv.data.Seller
import ir.scorika.tv.domain.LocalizedTitle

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

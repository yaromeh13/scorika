package ir.scorika.tv.domain.author

data class Author(
    val id: String,
    val name: String?,
    val url: String?,
    val names: Map<String, String>,
    val meta: Map<String, Any?>,
    val bookIds: List<String>,
    val songIds: List<String>
)

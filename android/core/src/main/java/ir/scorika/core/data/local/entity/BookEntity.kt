package ir.scorika.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local cache of the public Book object returned by Scorika's s_api.
 * IDs are public API IDs (the same values sent to Favorites), not raw SQL IDs.
 */
@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val name: String?,
    val url: String?,
    val names: String,
    val meta: String,
    val authorIds: String,
    val songIds: String,
    val isFull: Boolean,
    val updatedAt: Long,
    @ColumnInfo(defaultValue = "'[]'") val seller: String = "[]"
)

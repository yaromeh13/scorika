package ir.scorika.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local cache of the public Author object returned by Scorika's s_api.
 * IDs are public API IDs (the same values sent to Favorites), not raw SQL IDs.
 */
@Entity(tableName = "authors")
data class AuthorEntity(
    @PrimaryKey val id: String,
    val name: String?,
    val url: String?,
    val names: String,
    val meta: String,
    val bookIds: String,
    val songIds: String,
    val isFull: Boolean,
    val updatedAt: Long
)

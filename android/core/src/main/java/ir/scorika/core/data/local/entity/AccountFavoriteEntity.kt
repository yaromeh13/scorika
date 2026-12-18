package ir.scorika.core.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Account favorites use the API contract Song=0, Book=1, Author=2.
 * Kept separate from local playback favorites to avoid numeric ID collisions.
 */
@Entity(
    tableName = "account_favorites",
    indices = [
        Index(value = ["mediaId", "type", "userId"], unique = true)
    ]
)
data class AccountFavoriteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mediaId: Long,
    val type: Int,
    val userId: Long = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val remoteId: String? = null,
    val synced: Boolean = false,
    val deleted: Boolean = false
)

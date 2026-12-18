package ir.scorika.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ir.scorika.core.data.local.entity.AccountFavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountFavoriteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AccountFavoriteEntity)

    @Query("""
        SELECT * FROM account_favorites
        WHERE mediaId = :mediaId AND type = :type AND userId = :userId
        LIMIT 1
    """)
    suspend fun find(mediaId: Long, type: Int, userId: Long = 0): AccountFavoriteEntity?

    @Query("""
        SELECT * FROM account_favorites
        WHERE userId = :userId AND deleted = 0
        ORDER BY createdAt DESC
    """)
    suspend fun getAllFavorites(userId: Long = 0): List<AccountFavoriteEntity>

    @Query("""
        SELECT * FROM account_favorites
        WHERE userId = :userId AND type = :type AND deleted = 0
        ORDER BY createdAt DESC
    """)
    fun observeFavorites(type: Int, userId: Long = 0): Flow<List<AccountFavoriteEntity>>

    @Query("""
        SELECT * FROM account_favorites
        WHERE userId = :userId AND deleted = 1
        ORDER BY createdAt ASC
    """)
    suspend fun getDeletedFavorites(userId: Long = 0): List<AccountFavoriteEntity>

    @Query("DELETE FROM account_favorites WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("""
        UPDATE account_favorites SET synced = :synced
        WHERE id = :id
    """)
    suspend fun setSynced(id: Long, synced: Boolean)
}

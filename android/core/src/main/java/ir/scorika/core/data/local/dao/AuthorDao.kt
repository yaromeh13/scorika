package ir.scorika.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ir.scorika.core.data.local.entity.AuthorEntity

@Dao
interface AuthorDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(author: AuthorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(authors: List<AuthorEntity>)

    @Query("SELECT * FROM authors")
    suspend fun getAll(): List<AuthorEntity>

    @Query("SELECT * FROM authors WHERE id = :id LIMIT 1")
    suspend fun get(id: String): AuthorEntity?

    @Query("SELECT * FROM authors WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<String>): List<AuthorEntity>

    @Query("DELETE FROM authors")
    suspend fun clear()
}

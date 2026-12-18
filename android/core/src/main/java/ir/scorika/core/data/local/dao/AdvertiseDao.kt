package ir.scorika.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import ir.scorika.core.data.local.entity.AdvertiseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AdvertiseDao {
    @Query("SELECT * FROM advertise WHERE act <> 0 ORDER BY pos ASC, name ASC")
    fun observeActive(): Flow<List<AdvertiseEntity>>

    @Query("SELECT * FROM advertise WHERE act <> 0 ORDER BY pos ASC, name ASC")
    suspend fun getActive(): List<AdvertiseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<AdvertiseEntity>)

    @Query("DELETE FROM advertise")
    suspend fun clear()
}

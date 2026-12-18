package ir.scorika.tv.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey val id: String,
    val name: String?,
    val names: String,
    @ColumnInfo(defaultValue = "'[]'") val bookIds: String = "[]",
    @ColumnInfo(defaultValue = "'[]'") val authorIds: String = "[]",
    val parentIds: String,
    val meta: String,
    val sources: String,
    @ColumnInfo(defaultValue = "'[]'") val xmlSources: String = "[]",
    @ColumnInfo(defaultValue = "'[]'") val lyrics: String = "[]",
    val isFull: Boolean,
    val updatedAt: Long,
    @ColumnInfo(defaultValue = "'[]'") val seller: String = "[]"
)

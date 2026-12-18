package ir.scorika.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "advertise")
data class AdvertiseEntity(
    @PrimaryKey val name: String,
    val pos: Int,
    val act: Int,
    val vdo: String,
    val tmb: String,
    val seller: String
)

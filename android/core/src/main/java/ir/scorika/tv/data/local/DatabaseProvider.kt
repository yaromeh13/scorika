package ir.scorika.tv.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    private lateinit var db: AppDatabase

    fun init(context: Context) {
        db = Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "scorika.db"
        ).build()
    }

    fun database() = db
}

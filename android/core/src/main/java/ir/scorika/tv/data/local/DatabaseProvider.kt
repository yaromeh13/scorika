package ir.scorika.tv.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("ALTER TABLE songs ADD COLUMN bookIds TEXT NOT NULL DEFAULT '[]'")
            database.execSQL("ALTER TABLE songs ADD COLUMN authorIds TEXT NOT NULL DEFAULT '[]'")
        }
    }

    private lateinit var db: AppDatabase

    fun init(context: Context) {
        db = Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "scorika.db"
        ).addMigrations(MIGRATION_1_2).build()
    }

    fun database() = db
}

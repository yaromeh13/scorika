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

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // v2 rows predate the API's independent Song↔Book and Song↔Author
            // relations. Force one detail refresh so Room receives those IDs.
            database.execSQL("UPDATE songs SET isFull = 0")
        }
    }

    private lateinit var db: AppDatabase

    fun init(context: Context) {
        db = Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "scorika.db"
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()
    }

    fun database() = db
}

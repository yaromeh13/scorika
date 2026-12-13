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

    private val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("DROP TABLE IF EXISTS podcasts")
            database.execSQL("DROP TABLE IF EXISTS musicvideos")
            database.execSQL("DELETE FROM favorites WHERE type IN (1, 2)")
            database.execSQL("DELETE FROM playback_history WHERE type IN (1, 2)")
            database.execSQL("DELETE FROM playlist_items WHERE itemType IN ('podcast', 'musicvideo')")
            database.execSQL("DELETE FROM home_feed_items WHERE type IN ('podcast', 'musicvideo')")
            database.execSQL("DELETE FROM home_feed_cache WHERE feedKey = 'promoted'")

            database.execSQL("""
                CREATE TABLE artists_new (
                    id TEXT NOT NULL,
                    name TEXT,
                    names TEXT NOT NULL,
                    meta TEXT NOT NULL,
                    albumIds TEXT NOT NULL,
                    songIds TEXT NOT NULL,
                    videoIds TEXT NOT NULL,
                    isFull INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL,
                    PRIMARY KEY(id)
                )
            """.trimIndent())
            database.execSQL("""
                INSERT INTO artists_new (id, name, names, meta, albumIds, songIds, videoIds, isFull, updatedAt)
                SELECT id, name, names, meta, albumIds, songIds, videoIds, isFull, updatedAt
                FROM artists
            """.trimIndent())
            database.execSQL("DROP TABLE artists")
            database.execSQL("ALTER TABLE artists_new RENAME TO artists")
        }
    }

    private val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Live stations are no longer part of Scorika. Remove only their cached
            // rows and references; local playlists and other media remain intact.
            database.execSQL("DROP TABLE IF EXISTS live")
            database.execSQL("DELETE FROM favorites WHERE type = 7")
            database.execSQL("DELETE FROM playback_history WHERE type = 7")
            database.execSQL("DELETE FROM playlist_items WHERE itemType = 'live'")
            database.execSQL("DELETE FROM home_feed_items WHERE type = 'live'")
        }
    }

    private lateinit var db: AppDatabase

    fun init(context: Context) {
        db = Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "scorika.db"
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5).build()
    }

    fun database() = db
}

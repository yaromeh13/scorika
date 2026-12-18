package ir.scorika.core.data.local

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

    private val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Remove the legacy performer cache from databases created by older app versions.
            database.execSQL("DROP TABLE IF EXISTS artists")

            database.execSQL("""
                CREATE TABLE songs_new (
                    id TEXT NOT NULL,
                    name TEXT,
                    names TEXT NOT NULL,
                    bookIds TEXT NOT NULL DEFAULT '[]',
                    authorIds TEXT NOT NULL DEFAULT '[]',
                    parentIds TEXT NOT NULL,
                    meta TEXT NOT NULL,
                    sources TEXT NOT NULL,
                    lyrics TEXT NOT NULL DEFAULT '[]',
                    isFull INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL,
                    PRIMARY KEY(id)
                )
            """.trimIndent())
            database.execSQL("""
                INSERT INTO songs_new (id, name, names, bookIds, authorIds, parentIds, meta, sources, lyrics, isFull, updatedAt)
                SELECT id, name, names, bookIds, authorIds, parentIds, meta, sources, lyrics, isFull, updatedAt
                FROM songs
            """.trimIndent())
            database.execSQL("DROP TABLE songs")
            database.execSQL("ALTER TABLE songs_new RENAME TO songs")

            database.execSQL("""
                CREATE TABLE albums_new (
                    id TEXT NOT NULL,
                    name TEXT,
                    names TEXT NOT NULL,
                    songIds TEXT NOT NULL,
                    meta TEXT NOT NULL,
                    isFull INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL,
                    PRIMARY KEY(id)
                )
            """.trimIndent())
            database.execSQL("""
                INSERT INTO albums_new (id, name, names, songIds, meta, isFull, updatedAt)
                SELECT id, name, names, songIds, meta, isFull, updatedAt
                FROM albums
            """.trimIndent())
            database.execSQL("DROP TABLE albums")
            database.execSQL("ALTER TABLE albums_new RENAME TO albums")

            database.execSQL("""
                CREATE TABLE videos_new (
                    id TEXT NOT NULL,
                    name TEXT,
                    names TEXT NOT NULL,
                    songIds TEXT NOT NULL,
                    meta TEXT NOT NULL,
                    sources TEXT NOT NULL,
                    lyrics TEXT NOT NULL DEFAULT '[]',
                    isFull INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL,
                    PRIMARY KEY(id)
                )
            """.trimIndent())
            database.execSQL("""
                INSERT INTO videos_new (id, name, names, songIds, meta, sources, lyrics, isFull, updatedAt)
                SELECT id, name, names, songIds, meta, sources, lyrics, isFull, updatedAt
                FROM videos
            """.trimIndent())
            database.execSQL("DROP TABLE videos")
            database.execSQL("ALTER TABLE videos_new RENAME TO videos")
        }
    }

    private val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("DROP TABLE IF EXISTS owners")
        }
    }

    private val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("DROP TABLE IF EXISTS albums")
            database.execSQL("DELETE FROM favorites WHERE type = 4")
            database.execSQL("DELETE FROM playback_history WHERE type = 4")
            database.execSQL("DELETE FROM playlist_items WHERE itemType = 'album'")
            database.execSQL("DELETE FROM home_feed_items WHERE type = 'album'")
            database.execSQL("DELETE FROM home_feed_cache WHERE feedKey = 'promoted'")
        }
    }

    private val MIGRATION_8_9 = object : Migration(8, 9) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("DROP TABLE IF EXISTS videos")
            database.execSQL("DELETE FROM home_feed_items WHERE type = 'video'")
            database.execSQL("DELETE FROM home_feed_cache WHERE feedKey = 'promoted'")
        }
    }

    private val MIGRATION_9_10 = object : Migration(9, 10) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Keep cached Song metadata and add the canonical MusicXML filename list.
            database.execSQL("ALTER TABLE songs ADD COLUMN xmlSources TEXT NOT NULL DEFAULT '[]'")
            // Existing full rows predate the XML filename contract; refresh them once.
            database.execSQL("UPDATE songs SET isFull = 0")
        }
    }

    private val MIGRATION_10_11 = object : Migration(10, 11) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Some v10 installations may have marked a Song full before the API
            // exposed the canonical xmls field. Force those rows through one refresh.
            database.execSQL(
                "UPDATE songs SET isFull = 0 WHERE xmlSources IS NULL OR TRIM(xmlSources) = '' OR xmlSources = '[]'"
            )
        }
    }

    private val MIGRATION_11_12 = object : Migration(11, 12) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("ALTER TABLE songs ADD COLUMN seller TEXT NOT NULL DEFAULT '[]'")
            database.execSQL("ALTER TABLE books ADD COLUMN seller TEXT NOT NULL DEFAULT '[]'")
        }
    }

    private val MIGRATION_12_13 = object : Migration(12, 13) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS advertise (
                    name TEXT NOT NULL PRIMARY KEY,
                    pos INTEGER NOT NULL,
                    act INTEGER NOT NULL,
                    vdo TEXT NOT NULL,
                    tmb TEXT NOT NULL,
                    seller TEXT NOT NULL
                )
            """.trimIndent())
        }
    }

    private lateinit var db: AppDatabase

    fun init(context: Context) {
        db = Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "scorika.db"
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13).build()
    }

    fun database() = db
}

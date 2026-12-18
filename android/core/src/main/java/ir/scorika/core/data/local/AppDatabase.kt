package ir.scorika.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ir.scorika.core.data.local.dao.AccountFavoriteDao
import ir.scorika.core.data.local.dao.AdvertiseDao
import ir.scorika.core.data.local.dao.AuthorDao
import ir.scorika.core.data.local.dao.BookDao
import ir.scorika.core.data.local.dao.HomeFeedDao
import ir.scorika.core.data.local.dao.PlaylistDao
import ir.scorika.core.data.local.dao.TaxonomyCacheDao
import ir.scorika.core.data.local.entity.AccountFavoriteEntity
import ir.scorika.core.data.local.entity.AdvertiseEntity
import ir.scorika.core.data.local.entity.AuthorEntity
import ir.scorika.core.data.local.entity.BookEntity
import ir.scorika.core.data.local.entity.HomeFeedCacheEntity
import ir.scorika.core.data.local.entity.HomeFeedItemEntity
import ir.scorika.core.data.local.entity.PlaylistEntity
import ir.scorika.core.data.local.entity.PlaylistItemEntity
import ir.scorika.core.data.local.entity.TaxonomyCacheEntity
import ir.scorika.tv.data.local.dao.FavoriteDao
import ir.scorika.tv.data.local.dao.PlaybackHistoryDao
import ir.scorika.tv.data.local.dao.SongDao
import ir.scorika.tv.data.local.dao.UserDao
import ir.scorika.tv.data.local.entity.FavoriteEntity
import ir.scorika.tv.data.local.entity.SongEntity
import ir.scorika.tv.data.local.entity.UserEntity
import ir.scorika.tv.data.local.playback.PlaybackHistoryEntity

/**
 * Scorika's Room database. Account-synced catalog types are Song, Book and
 * Author; the remaining tables support local collections and playback.
 */
@Database(
    entities = [
        SongEntity::class,
        AdvertiseEntity::class,
        BookEntity::class,
        AuthorEntity::class,
        PlaybackHistoryEntity::class,
        FavoriteEntity::class,
        AccountFavoriteEntity::class,
        UserEntity::class,
        PlaylistEntity::class,
        PlaylistItemEntity::class,
        HomeFeedItemEntity::class,
        HomeFeedCacheEntity::class,
        TaxonomyCacheEntity::class
    ],
    version = 13,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun advertiseDao(): AdvertiseDao
    abstract fun bookDao(): BookDao
    abstract fun authorDao(): AuthorDao
    abstract fun playbackHistoryDao(): PlaybackHistoryDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun accountFavoriteDao(): AccountFavoriteDao
    abstract fun userDao(): UserDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun homeFeedDao(): HomeFeedDao
    abstract fun taxonomyCacheDao(): TaxonomyCacheDao
}

package ir.scorika.tv.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ir.scorika.tv.data.local.dao.AccountFavoriteDao
import ir.scorika.tv.data.local.dao.AlbumDao
import ir.scorika.tv.data.local.dao.ArtistDao
import ir.scorika.tv.data.local.dao.AuthorDao
import ir.scorika.tv.data.local.dao.BookDao
import ir.scorika.tv.data.local.dao.FavoriteDao
import ir.scorika.tv.data.local.dao.HomeFeedDao
import ir.scorika.tv.data.local.dao.LiveDao
import ir.scorika.tv.data.local.dao.MusicVideoDao
import ir.scorika.tv.data.local.dao.OwnerDao
import ir.scorika.tv.data.local.dao.PlaybackHistoryDao
import ir.scorika.tv.data.local.dao.PlaylistDao
import ir.scorika.tv.data.local.dao.PodcastDao
import ir.scorika.tv.data.local.dao.SongDao
import ir.scorika.tv.data.local.dao.TaxonomyCacheDao
import ir.scorika.tv.data.local.dao.UserDao
import ir.scorika.tv.data.local.dao.VideoDao
import ir.scorika.tv.data.local.entity.AccountFavoriteEntity
import ir.scorika.tv.data.local.entity.AlbumEntity
import ir.scorika.tv.data.local.entity.ArtistEntity
import ir.scorika.tv.data.local.entity.AuthorEntity
import ir.scorika.tv.data.local.entity.BookEntity
import ir.scorika.tv.data.local.entity.FavoriteEntity
import ir.scorika.tv.data.local.entity.HomeFeedCacheEntity
import ir.scorika.tv.data.local.entity.HomeFeedItemEntity
import ir.scorika.tv.data.local.entity.LiveEntity
import ir.scorika.tv.data.local.entity.MusicVideoEntity
import ir.scorika.tv.data.local.entity.OwnerEntity
import ir.scorika.tv.data.local.entity.PlaylistEntity
import ir.scorika.tv.data.local.entity.PlaylistItemEntity
import ir.scorika.tv.data.local.entity.PodcastEntity
import ir.scorika.tv.data.local.entity.SongEntity
import ir.scorika.tv.data.local.entity.TaxonomyCacheEntity
import ir.scorika.tv.data.local.entity.UserEntity
import ir.scorika.tv.data.local.entity.VideoEntity
import ir.scorika.tv.data.local.playback.PlaybackHistoryEntity

/**
 * Scorika's Room database.
 *
 * The canonical API-backed catalog is Song/Book/Author. Legacy playback and
 * collection tables remain registered temporarily while their repositories
 * are migrated; they are not part of the account content-type contract.
 */
@Database(
    entities = [
        SongEntity::class,
        BookEntity::class,
        AuthorEntity::class,
        PodcastEntity::class,
        ArtistEntity::class,
        AlbumEntity::class,
        VideoEntity::class,
        MusicVideoEntity::class,
        PlaybackHistoryEntity::class,
        FavoriteEntity::class,
        AccountFavoriteEntity::class,
        UserEntity::class,
        OwnerEntity::class,
        PlaylistEntity::class,
        PlaylistItemEntity::class,
        LiveEntity::class,
        HomeFeedItemEntity::class,
        HomeFeedCacheEntity::class,
        TaxonomyCacheEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun bookDao(): BookDao
    abstract fun authorDao(): AuthorDao
    abstract fun podcastDao(): PodcastDao
    abstract fun artistDao(): ArtistDao
    abstract fun albumDao(): AlbumDao
    abstract fun videoDao(): VideoDao
    abstract fun musicVideoDao(): MusicVideoDao
    abstract fun playbackHistoryDao(): PlaybackHistoryDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun accountFavoriteDao(): AccountFavoriteDao
    abstract fun userDao(): UserDao
    abstract fun ownerDao(): OwnerDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun liveDao(): LiveDao
    abstract fun homeFeedDao(): HomeFeedDao
    abstract fun taxonomyCacheDao(): TaxonomyCacheDao
}

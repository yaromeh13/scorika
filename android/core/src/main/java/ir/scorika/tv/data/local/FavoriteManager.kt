package ir.scorika.tv.favorite

import ir.scorika.tv.data.local.ContentType
import ir.scorika.tv.data.local.DatabaseProvider
import ir.scorika.tv.data.local.entity.FavoriteRepository
import ir.scorika.tv.data.favorite.AccountFavoriteManager
import ir.scorika.tv.data.local.AccountContentType
import ir.scorika.tv.player.MediaType
import ir.scorika.tv.player.PlayerMedia
import ir.scorika.tv.domain.video.Video

object FavoriteManager {

    @Volatile
    private var accessToken: String? = null

    fun setAccessToken(token: String?) {
        accessToken = token?.takeIf { it.isNotBlank() }
    }

    private val repository by lazy {

        FavoriteRepository(
            DatabaseProvider
                .database()
                .favoriteDao()
        )

    }

    suspend fun add(
        mediaId: Long,
        type: ContentType,
        userId: Long = 0
    ) {

        repository.add(
            mediaId = mediaId,
            type = type,
            userId = userId
        )
        if (type == ContentType.SONG) {
            AccountFavoriteManager.setFavorite(
                accessToken, mediaId, AccountContentType.SONG, true, userId
            )
        }

    }

    suspend fun remove(
        mediaId: Long,
        type: ContentType,
        userId: Long = 0
    ) {

        repository.remove(
            mediaId = mediaId,
            type = type,
            userId = userId
        )
        if (type == ContentType.SONG) {
            AccountFavoriteManager.setFavorite(
                accessToken, mediaId, AccountContentType.SONG, false, userId
            )
        }

    }

    suspend fun toggle(
        mediaId: Long,
        type: ContentType,
        userId: Long = 0
    ): Boolean {

        val added = repository.toggle(
            mediaId = mediaId,
            type = type,
            userId = userId
        )
        if (type == ContentType.SONG) {
            AccountFavoriteManager.setFavorite(
                accessToken, mediaId, AccountContentType.SONG, added, userId
            )
        }
        return added

    }

    suspend fun isFavorite(
        mediaId: Long,
        type: ContentType,
        userId: Long = 0
    ): Boolean {

        return repository.isFavorite(
            mediaId = mediaId,
            type = type,
            userId = userId
        )

    }

    fun observeFavorites(
        type: ContentType,
        userId: Long = 0
    ) =
        repository.observeFavorites(
            type = type,
            userId = userId
        )

    suspend fun getFavorites(
        type: ContentType,
        userId: Long = 0
    ) =
        repository.getFavorites(
            type = type,
            userId = userId
        )

    suspend fun clear(
        userId: Long = 0
    ) {

        repository.clear(userId)

    }

    suspend fun clearAll() {

        repository.clearAll()

    }

    suspend fun syncWithServer(
        accessToken: String,
        userId: Long = 0
    ): Result<Int> {
        setAccessToken(accessToken)
        val syncRepository = ir.scorika.tv.data.favorite.FavoriteSyncRepository(
            DatabaseProvider.database().accountFavoriteDao()
        )
        return syncRepository.pullAndSync(accessToken, userId)
    }

    fun contentTypeOf(video: Video): ContentType = video.contentType

    fun contentTypeOf(media: PlayerMedia): ContentType =
        media.contentType ?: contentTypeOf(media.type)

    fun contentTypeOf(
        mediaType: MediaType
    ): ContentType {
        return when (mediaType) {
            MediaType.AUDIO -> ContentType.SONG
            MediaType.VIDEO -> ContentType.VIDEO
        }
    }

}
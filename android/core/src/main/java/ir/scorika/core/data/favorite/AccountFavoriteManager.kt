package ir.scorika.core.data.favorite

import android.content.Context
import ir.scorika.core.data.auth.AuthSessionStore
import ir.scorika.core.data.local.AccountContentType
import ir.scorika.core.data.local.DatabaseProvider
import ir.scorika.core.data.local.entity.AccountFavoriteEntity
import ir.scorika.core.network.ApiClient

/**
 * Local-first account favorites for the canonical Song/Book/Author API types.
 * Pending removals are retained as tombstones until the server confirms them.
 */
object AccountFavoriteManager {
    private val dao get() = DatabaseProvider.database().accountFavoriteDao()

    suspend fun isFavorite(
        mediaId: Long,
        type: AccountContentType,
        userId: Long = 0
    ): Boolean = dao.find(mediaId, type.value, userId)?.deleted == false

    suspend fun toggle(
        context: Context,
        mediaId: Long,
        type: AccountContentType,
        userId: Long = 0
    ): Boolean {
        require(mediaId > 0L) { "Account favorite ID must be positive" }
        val adding = !isFavorite(mediaId, type, userId)
        setFavorite(AuthSessionStore.accessToken(context), mediaId, type, adding, userId)
        return adding
    }

    /** Updates local state first, then attempts the explicit server action when a token exists. */
    suspend fun setFavorite(
        accessToken: String?,
        mediaId: Long,
        type: AccountContentType,
        favorite: Boolean,
        userId: Long = 0
    ) {
        require(mediaId > 0L) { "Account favorite ID must be positive" }
        val existing = dao.find(mediaId, type.value, userId)
        if (favorite) {
            if (existing != null && !existing.deleted) return
            dao.insert(
                existing?.copy(
                    deleted = false,
                    synced = false,
                    remoteId = mediaId.toString()
                ) ?: AccountFavoriteEntity(
                    mediaId = mediaId,
                    type = type.value,
                    userId = userId,
                    remoteId = mediaId.toString()
                )
            )
        } else {
            if (existing?.deleted == true) return
            dao.insert(
                existing?.copy(deleted = true, synced = false)
                    ?: AccountFavoriteEntity(
                        mediaId = mediaId,
                        type = type.value,
                        userId = userId,
                        remoteId = mediaId.toString(),
                        deleted = true
                    )
            )
        }

        val token = accessToken?.takeIf { it.isNotBlank() } ?: return
        runCatching {
            val response = ApiClient.api.favoriteAccountAction(
                authorization = "Bearer $token",
                body = UacRequest(
                    UacAction(
                        a = if (favorite) "fav_add" else "fav_remove",
                        p = type.apiKey,
                        q = listOf(mediaId.toString())
                    )
                )
            )
            check(response.error == null) { response.error ?: "Favorite update failed" }
            if (favorite) {
                dao.find(mediaId, type.value, userId)?.let { dao.insert(it.copy(synced = true)) }
            } else {
                dao.find(mediaId, type.value, userId)?.let { dao.delete(it.id) }
            }
        }
    }
}

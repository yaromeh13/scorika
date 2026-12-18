package ir.scorika.core.data.favorite

import ir.scorika.core.data.local.AccountContentType
import ir.scorika.core.data.local.dao.AccountFavoriteDao
import ir.scorika.core.data.local.entity.AccountFavoriteEntity
import ir.scorika.core.network.ApiClient
import kotlin.collections.forEach
import kotlin.collections.orEmpty

/**
 * Synchronization for Scorika's three account content types:
 * Song=0, Book=1, Author=2.
 */
class FavoriteSyncRepository(
    private val dao: AccountFavoriteDao
) {
    suspend fun pullAndSync(
        accessToken: String,
        userId: Long = 0
    ): Result<Int> = runCatching {
        require(accessToken.isNotBlank()) { "Missing access token" }

        val authorization = "Bearer $accessToken"
        val pulled = ApiClient.api.favoriteAccountAction(
            authorization = authorization,
            body = UacRequest(UacAction(a = "get_favorites"))
        )
        check(pulled.error == null) { pulled.error ?: "Favorite fetch failed" }

        val addedFromServer = mergeIntoLocal(pulled.favorites.orEmpty(), userId)

        val localItems = dao.getAllFavorites(userId)
            .groupBy { it.type }
            .mapNotNull { (typeValue, rows) ->
                val type = AccountContentType.fromValue(typeValue) ?: return@mapNotNull null
                type.apiKey to rows.map { it.mediaId.toString() }.distinct()
            }
            .toMap()

        val pushed = ApiClient.api.favoriteAccountAction(
            authorization = authorization,
            body = UacRequest(UacAction(a = "sync_favorites", items = localItems))
        )
        check(pushed.error == null) { pushed.error ?: "Favorite sync failed" }

        val addedAfterPush = mergeIntoLocal(pushed.favorites.orEmpty(), userId)

        // Add-only sync cannot represent removals. Send queued tombstones with
        // the API's explicit fav_remove action, then delete them only on success.
        dao.getDeletedFavorites(userId).forEach { deleted ->
            val type = AccountContentType.fromValue(deleted.type) ?: return@forEach
            val response = ApiClient.api.favoriteAccountAction(
                authorization = authorization,
                body = UacRequest(
                    UacAction(
                        a = "fav_remove",
                        p = type.apiKey,
                        q = listOf(deleted.remoteId ?: deleted.mediaId.toString())
                    )
                )
            )
            check(response.error == null) { response.error ?: "Favorite removal failed" }
            dao.delete(deleted.id)
        }

        addedAfterPush + addedFromServer
    }

    private suspend fun mergeIntoLocal(
        serverFavorites: Map<String, List<String>>,
        userId: Long
    ): Int {
        var added = 0
        serverFavorites.forEach { (typeName, ids) ->
            val type = AccountContentType.fromApiKey(typeName) ?: return@forEach
            ids.forEach idLoop@{ publicId ->
                val mediaId = publicId.toLongOrNull() ?: return@idLoop
                val existing = dao.find(mediaId, type.value, userId)
                if (existing == null) {
                    dao.insert(
                        AccountFavoriteEntity(
                            mediaId = mediaId,
                            type = type.value,
                            userId = userId,
                            remoteId = publicId,
                            synced = true
                        )
                    )
                    added++
                }
            }
        }
        return added
    }
}

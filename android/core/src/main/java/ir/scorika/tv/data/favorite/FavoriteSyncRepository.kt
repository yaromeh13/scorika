package ir.scorika.tv.data.favorite

import ir.scorika.tv.data.local.AccountContentType
import ir.scorika.tv.data.local.dao.AccountFavoriteDao
import ir.scorika.tv.data.local.entity.AccountFavoriteEntity
import ir.scorika.tv.network.ApiClient

/**
 * Add-only synchronization for Scorika's three account content types:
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

        mergeIntoLocal(pushed.favorites.orEmpty(), userId) + addedFromServer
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

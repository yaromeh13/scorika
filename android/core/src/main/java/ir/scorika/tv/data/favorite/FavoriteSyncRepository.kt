package ir.scorika.tv.data.favorite

import ir.scorika.tv.data.local.AccountContentType
import ir.scorika.tv.data.local.dao.FavoriteDao
import ir.scorika.tv.data.local.entity.FavoriteEntity
import ir.scorika.tv.network.ApiClient

/**
 * Add-only synchronization for Scorika's three account content types:
 * Song=0, Book=1, Author=2.
 */
class FavoriteSyncRepository(
    private val dao: FavoriteDao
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

        // The legacy local favorites table still stores playback ContentType IDs:
        // 1=Podcast and 2=Music Video. Those collide with the account API's
        // Book=1 and Author=2, so only Song can be pushed from this table
        // until account favorites have their own storage/API-facing UI.
        val localItems = dao.getAllFavorites(userId)
            .filter { it.type == AccountContentType.SONG.value }
            .takeIf { it.isNotEmpty() }
            ?.let { rows -> mapOf(AccountContentType.SONG.apiKey to rows.map { it.mediaId.toString() }.distinct()) }
            .orEmpty()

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
                        FavoriteEntity(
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

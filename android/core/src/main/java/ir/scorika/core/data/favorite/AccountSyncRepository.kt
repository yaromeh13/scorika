package ir.scorika.core.data.favorite

import android.content.Context
import ir.scorika.core.data.auth.HistorySyncItem
import ir.scorika.core.data.local.AccountContentType
import ir.scorika.core.data.local.DatabaseProvider
import ir.scorika.core.data.local.entity.AccountFavoriteEntity
import ir.scorika.tv.data.local.playback.PlaybackHistoryEntity
import ir.scorika.core.network.ApiClient
import kotlin.collections.orEmpty

/**
 * Synchronizes only the user data exposed by Scorika's current uac API.
 * Favorites support Song/Book/Author; playback history is Song-only.
 * Local playlists remain a separate app feature and are not account-synced here.
 */
class AccountSyncRepository(@Suppress("UNUSED_PARAMETER") context: Context) {
    private val database get() = DatabaseProvider.database()

    suspend fun pullServerData(accessToken: String) {
        val authorization = "Bearer $accessToken"

        runCatching {
            val response = ApiClient.api.favoriteAccountAction(
                authorization = authorization,
                body = UacRequest(UacAction(a = "get_favorites"))
            )
            if (response.error == null) mergeFavorites(response.favorites.orEmpty())
        }

        runCatching {
            val response = ApiClient.api.favoriteAccountAction(
                authorization = authorization,
                body = UacRequest(UacAction(a = "get_history"))
            )
            if (response.error == null) mergeHistory(response.history.orEmpty())
        }
    }

    suspend fun hasLocalDataToSync(): Boolean {
        // Account favorites use their own table and the canonical API IDs.
        val hasAccountFavorites = database.accountFavoriteDao()
            .getAllFavorites(0)
            .any { AccountContentType.fromValue(it.type) != null }
        val hasPendingFavoriteRemovals = database.accountFavoriteDao()
            .getDeletedFavorites(0)
            .isNotEmpty()
        if (hasAccountFavorites || hasPendingFavoriteRemovals) return true

        return database.playbackHistoryDao()
            .getLastPlayed(AccountContentType.SONG.value, 0, 50)
            .isNotEmpty()
    }

    suspend fun syncLocalData(accessToken: String): Boolean {
        val favoritesResult = FavoriteSyncRepository(database.accountFavoriteDao())
            .pullAndSync(accessToken, 0)

        val historyResult = runCatching {
            val pulledHistory = ApiClient.api.favoriteAccountAction(
                authorization = "Bearer $accessToken",
                body = UacRequest(UacAction(a = "get_history"))
            )
            if (pulledHistory.error == null) mergeHistory(pulledHistory.history.orEmpty())

            val items = database.playbackHistoryDao()
                .getLastPlayed(AccountContentType.SONG.value, 0, 50)
                .mapNotNull { row ->
                    if (row.mediaId <= 0L) null
                    else HistorySyncItem(
                        id = row.mediaId,
                        type = AccountContentType.SONG.apiKey,
                        at = (row.lastPlayed / 1000L).coerceAtLeast(1L)
                    )
                }

            if (items.isNotEmpty()) {
                val response = ApiClient.api.favoriteAccountAction(
                    authorization = "Bearer $accessToken",
                    body = UacRequest(UacAction(a = "sync_history", items = items))
                )
                check(response.error == null) { response.error ?: "History sync failed" }
            }
        }

        return favoritesResult.isSuccess && historyResult.isSuccess
    }

    private suspend fun mergeFavorites(favorites: Map<String, List<String>>) {
        val dao = database.accountFavoriteDao()
        favorites.forEach { (typeName, ids) ->
            val type = AccountContentType.fromApiKey(typeName) ?: return@forEach
            ids.forEach idLoop@{ publicId ->
                val id = publicId.toLongOrNull() ?: return@idLoop
                if (dao.find(id, type.value, 0) == null) {
                    dao.insert(
                        AccountFavoriteEntity(
                            mediaId = id,
                            type = type.value,
                            userId = 0,
                            remoteId = publicId,
                            synced = true
                        )
                    )
                }
            }
        }
    }

    private suspend fun mergeHistory(history: List<HistorySyncItem>) {
        val dao = database.playbackHistoryDao()
        history.forEach { item ->
            if (item.type != AccountContentType.SONG.apiKey || item.id <= 0L) return@forEach
            val timestamp = (item.at * 1000L).coerceAtLeast(1L)
            val existing = dao.find(item.id, AccountContentType.SONG.value, 0)
            if (existing == null) {
                dao.insert(
                    PlaybackHistoryEntity(
                        mediaId = item.id,
                        type = AccountContentType.SONG.value,
                        userId = 0,
                        lastPlayed = timestamp
                    )
                )
            } else if (timestamp > existing.lastPlayed) {
                dao.updateLastPlayed(
                    item.id,
                    AccountContentType.SONG.value,
                    0,
                    timestamp
                )
            }
        }
    }
}

package ir.scorika.core.data.home

import androidx.room.withTransaction
import com.google.gson.Gson
import ir.scorika.core.data.local.DatabaseProvider
import ir.scorika.core.data.local.dao.AdvertiseDao
import ir.scorika.core.data.local.dao.HomeFeedDao
import ir.scorika.core.data.local.entity.AdvertiseEntity
import ir.scorika.core.data.local.entity.HomeFeedCacheEntity
import ir.scorika.core.network.ApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

/**
 * Advertise is an independent, non-playlist Home source.
 * The full active response is cached locally for 24 hours.
 */
class AdvertiseRepository(
    private val dao: AdvertiseDao =
        DatabaseProvider.database().advertiseDao(),
    private val cacheDao: HomeFeedDao = DatabaseProvider.database().homeFeedDao()
) {
    companion object {
        const val CACHE_KEY = "advertise"
        const val TTL_MILLIS = 24L * 60L * 60L * 1000L
        private val gson = Gson()
    }

    fun observe(): Flow<List<AdvertiseEntity>> = dao.observeActive()

    suspend fun refreshIfExpired(
        forceRefresh: Boolean = false,
        now: Long = System.currentTimeMillis()
    ) {
        val cache = cacheDao.getCache(CACHE_KEY)
        if (!forceRefresh && cache?.lastFetchedAt != null &&
            now - cache.lastFetchedAt < TTL_MILLIS
        ) return

        try {
            val response = ApiClient.api.getAdvertise()
            val entities = response.ads
                .filter { it.act != 0 }
                .map { item ->
                    require(item.name.isNotBlank()) { "Advertise name is empty" }
                    require(item.data.vdo.isNotBlank()) { "Advertise video URL is empty" }
                    require(item.data.tmb.isNotBlank()) { "Advertise thumbnail URL is empty" }
                    AdvertiseEntity(
                        name = item.name,
                        pos = item.pos,
                        act = item.act,
                        vdo = item.data.vdo,
                        tmb = item.data.tmb,
                        seller = gson.toJson(item.data.sel)
                    )
                }
                .sortedWith(compareBy<AdvertiseEntity> { it.pos }.thenBy { it.name })

            DatabaseProvider.database().withTransaction {
                dao.clear()
                if (entities.isNotEmpty()) dao.insertAll(entities)
                cacheDao.putCache(
                    HomeFeedCacheEntity(
                        feedKey = CACHE_KEY,
                        lastFetchedAt = System.currentTimeMillis()
                    )
                )
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            // Keep the last valid local list and its last successful timestamp.
        }
    }
}

package ir.scorika.tv.data.artist

import ir.scorika.tv.data.PageResult
import ir.scorika.tv.data.local.ArtistEntityMapper
import ir.scorika.tv.data.local.DatabaseProvider
import ir.scorika.tv.data.local.DatabaseUpdater
import ir.scorika.tv.data.musicvideo.MusicVideoRepository
import ir.scorika.tv.domain.artist.Artist
import ir.scorika.tv.network.ApiClient
import kotlinx.coroutines.CancellationException

class ArtistRepository {

    companion object {
        private const val CACHE_TIME = 3L * 24 * 60 * 60 * 1000
    }

    private val dao = DatabaseProvider.database().artistDao()

    //==================================================
    // Home
    //==================================================

    suspend fun getTopArtists(): List<Artist> {
        return try {
            val items = ApiClient.api.getTopArtists()
            items.forEach { DatabaseUpdater.artist.syncMini(it) }
            getByIds(items.map { it.id })
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            ArtistEntityMapper.toDomainList(dao.getAll())
        }
    }

    suspend fun getTopArtistsPage(
        page: Int,
        pageSize: Int = PageResult.PAGE_SIZE
    ): PageResult<Artist> {
        require(page >= 1)
        val response = try {
            ApiClient.api.getTopArtists(pageNumber = page, perPage = pageSize)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (page != 1) throw error
            val cached = getTopArtists()
            return PageResult(cached.take(pageSize), cached.size > pageSize)
        }
        val hasMore = response.size > pageSize
        val items = response.take(pageSize)
        items.forEach { DatabaseUpdater.artist.syncMini(it) }
        return PageResult(getByIds(items.map { it.id }), hasMore)
    }

    //==================================================
    // Detail
    //==================================================

    suspend fun getArtist(id: String): Artist {
        val local = dao.get(id)
        if (local != null &&
            System.currentTimeMillis() - local.updatedAt < CACHE_TIME
        ) {
            return ArtistEntityMapper.toDetails(local)
        }

        try {
            val response = ApiClient.api.getArtist(id)
            val artist = response.artist

            // Related albums and tracks are included in the detail response.
            artist.albums?.forEach { DatabaseUpdater.album.syncMini(it) }
            artist.songs?.forEach { DatabaseUpdater.song.syncMini(it) }
            artist.podcasts?.forEach { DatabaseUpdater.podcast.syncMini(it) }

            // Keep each video category in its own Room table.
            MusicVideoRepository().sync(artist.musicvideos ?: emptyList())
            artist.videos?.forEach { DatabaseUpdater.video.syncMini(it) }

            DatabaseUpdater.artist.syncFull(artist)

            return ArtistEntityMapper.toDetails(
                dao.get(id) ?: error("Artist sync failed for id=$id")
            )
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (local != null) return ArtistEntityMapper.toDetails(local)
            throw error
        }
    }

    suspend fun getByIds(ids: List<String>): List<Artist> {
        if (ids.isEmpty()) return emptyList()
        val map = dao.getByIds(ids).associateBy { it.id }
        return ids.mapNotNull { id -> map[id]?.let(ArtistEntityMapper::toDomain) }
    }
}

package ir.scorika.tv.data.video

import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.Flow
import ir.scorika.tv.data.PageResult
import ir.scorika.tv.data.artist.ArtistRepository
import ir.scorika.tv.data.local.DatabaseProvider
import ir.scorika.tv.data.local.DatabaseUpdater
import ir.scorika.tv.data.local.VideoEntityMapper
import ir.scorika.tv.domain.video.Video
import ir.scorika.tv.network.ApiClient
import kotlinx.coroutines.CancellationException

class VideoRepository {

    companion object {
        private const val CACHE_TIME = 3L * 24 * 60 * 60 * 1000
    }

    private val dao = DatabaseProvider.database().videoDao()
    private val artistRepository = ArtistRepository()
    private var latestCache: List<Video>? = null
    private var latestCacheAt: Long = 0L

    suspend fun sync(items: List<VideoDto>) {
        items.forEach { dto ->
            dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
            dto.songs?.forEach { DatabaseUpdater.song.syncMini(it) }
            DatabaseUpdater.video.syncMini(normalize(dto))
        }
    }

    suspend fun getVideo(id: String): Video {
        val local = dao.get(id)
        if (local != null &&
            System.currentTimeMillis() - local.updatedAt < CACHE_TIME
        ) return toDomain(local)

        val dto = try {
            normalize(ApiClient.api.getVideo(id).video)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (local != null) return toDomain(local)
            throw error
        }

        dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
        dto.songs?.forEach { DatabaseUpdater.song.syncMini(it) }
        DatabaseUpdater.video.syncFull(dto)

        return toDomain(dao.get(id) ?: error("Video sync failed for id=$id"))
    }

    /**
     * Emits cached detail immediately and optionally emits an upgraded Full record.
     * Mini remains a valid detail fallback when the API cannot be reached.
     */
    fun observeForDetail(id: String): Flow<Video> = flow {
        var local = dao.get(id)
        if (local != null) {
            emit(toDomain(local!!))
            if (local!!.isFull) return@flow
        }

        val cached = local

        try {
            val dto = normalize(ApiClient.api.getVideo(id).video)
            dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
            dto.songs?.forEach { DatabaseUpdater.song.syncMini(it) }
            DatabaseUpdater.video.syncFull(dto)
            local = dao.get(id)
            val updated = local
            if (updated != null && updated != cached) emit(toDomain(updated))
            else if (updated == null && cached == null) error("Detail data unavailable for id=$id")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            if (local == null) throw error
            // The already emitted Mini is sufficient to keep Detail usable offline.
        }
    }


    /**
     * Refresh regular videos through /video/latest?t=video and synchronize them
     * into the Video Room table. Fall back to the ordered local cache offline.
     */

    suspend fun getAll(): List<Video> = dao.getAll().map { toDomain(it) }

    suspend fun getByIds(
        ids: List<String>,
        requireFull: Boolean = false
    ): List<Video> {
        if (ids.isEmpty()) return emptyList()
        if (requireFull) {
            return ids.map { id ->
                var entity = dao.get(id)
                if (entity?.isFull != true) {
                    val dto = try {
                        normalize(ApiClient.api.getVideo(id).video)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        if (entity?.isFull != true) {
                            throw IllegalStateException("Full video metadata unavailable for id=$id", error)
                        }
                        null
                    }
                    if (dto != null) {
                        dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
                        dto.songs?.forEach { DatabaseUpdater.song.syncMini(it) }
                        DatabaseUpdater.video.syncFull(dto)
                        entity = dao.get(id)
                    }
                }
                toDomain(entity?.takeIf { it.isFull }
                    ?: error("Full video metadata unavailable for id=$id"))
            }
        }
        val entities = dao.getByIds(ids).associateBy { it.id }
        return ids.mapNotNull { id -> entities[id]?.let { toDomain(it) } }
    }

    private suspend fun toDomain(entity: ir.scorika.tv.data.local.entity.VideoEntity): Video {
        val artists = artistRepository.getByIds(VideoEntityMapper.jsonToIds(entity.artistIds))
        return VideoEntityMapper.toDomain(entity, artists)
    }

    private fun normalize(dto: VideoDto): VideoDto {
        val meta = dto.meta ?: ir.scorika.tv.data.MediaMeta(type = "video")
        return dto.copy(meta = meta.copy(type = "video"))
    }
}

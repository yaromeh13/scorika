package ir.scorika.tv.data.local

import ir.scorika.tv.data.ParentMini
import com.google.gson.Gson
import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.data.MediaSource
import ir.scorika.tv.data.SourceOwner
import ir.scorika.tv.data.album.AlbumDto
import ir.scorika.tv.data.artist.ArtistDto
import ir.scorika.tv.data.video.VideoDto
import ir.scorika.tv.data.song.SongDto
import ir.scorika.tv.data.local.entity.OwnerEntity
import ir.scorika.tv.data.local.VideoEntityMapper

object DatabaseUpdater {

    private val ownerDao = DatabaseProvider.database().ownerDao()
    private val ownerGson = Gson()

    /** The web client keeps the first cached owner for each public ID. */
    internal suspend fun syncSourceOwners(sources: List<MediaSource>?) {
        ownerDao.insertIfAbsent(
            OwnerEntity(id = 0L, name = "Scorika", meta = "{}", updatedAt = 0L)
        )

        sources.orEmpty().forEach { source ->
            val owner = source.owner ?: source.user
                ?.takeIf { it >= 0L }
                ?.let { SourceOwner(id = it, name = if (it == 0L) "Scorika" else "User #$it") }
                ?: return@forEach

            if (owner.id < 0L) return@forEach
            ownerDao.insertIfAbsent(
                OwnerEntity(
                    id = owner.id,
                    name = owner.name?.takeIf { it.isNotBlank() }
                        ?: if (owner.id == 0L) "Scorika" else "User #${owner.id}",
                    meta = owner.meta?.let { ownerGson.toJson(it) } ?: "{}",
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }


    //==================================================
    // Song
    //==================================================

    object song : EntityUpdater<SongDto> {

        private val dao =
            DatabaseProvider
                .database()
                .songDao()

        override suspend fun syncMini(
            dto: SongDto
        ) {
            sync(dto, false)
        }

        override suspend fun syncFull(
            dto: SongDto
        ) {
            sync(dto, true)
        }

        private suspend fun sync(
            dto: SongDto,
            isFull: Boolean
        ) {
            val id = dto.id ?: return
            val local = dao.get(id)
            val finalIsFull = (local?.isFull == true) || isFull
            val entity =
                if (local == null) {
                    SongEntityMapper.fromDto(
                        dto,
                        finalIsFull
                    )
                } else {
                    SongEntityMapper.merge(
                        local,
                        dto,
                        finalIsFull
                    )
                }
            dao.insert(entity)
            DatabaseUpdater.syncSourceOwners(dto.sources)
        }
    }

    // Parents

    suspend fun syncParents(
        parents: List<ParentMini>?
    ) {

        parents?.forEach { parent ->

            when (parent.type) {

                "album" -> {

                    album.syncMini(

                        AlbumDto(
                            id = parent.id,
                            name = parent.name,
                            names = parent.names,
                            meta = parent.meta?.copy(type = parent.type)
                                ?: MediaMeta(type = parent.type)
                        )

                    )

                }

                "video" -> {

                    video.syncMini(

                        VideoDto(
                            id = parent.id,
                            name = parent.name,
                            names = parent.names,
                            meta = parent.meta?.copy(type = parent.type)
                                ?: MediaMeta(type = parent.type)
                        )

                    )

                }


            }

        }

    }
    //==================================================
    // Artist
    //==================================================

    object artist : EntityUpdater<ArtistDto> {

        private val dao =
            DatabaseProvider
                .database()
                .artistDao()

        override suspend fun syncMini(
            dto: ArtistDto
        ) {

            sync(dto, false)

        }

        override suspend fun syncFull(
            dto: ArtistDto
        ) {

            sync(dto, true)

        }

        private suspend fun sync(
            dto: ArtistDto,
            isFull: Boolean
        ) {
            val id = dto.id ?: return
            val local = dao.get(id)
            val finalIsFull = (local?.isFull == true) || isFull
            val entity =
                if (local == null) {
                    ArtistEntityMapper.fromDto(
                        dto,
                        finalIsFull
                    )
                } else {
                    ArtistEntityMapper.merge(
                        old = local,
                        dto = dto,
                        isFull = finalIsFull
                    )
                }
            dao.insert(entity)
        }
    }

    // Album

    object album : EntityUpdater<AlbumDto> {

        private val dao =
            DatabaseProvider
                .database()
                .albumDao()
        override suspend fun syncMini(
            dto: AlbumDto
        ) {
            sync(dto, false)
        }

        override suspend fun syncFull(
            dto: AlbumDto
        ) {
            sync(dto, true)
        }

        private suspend fun sync(
            dto: AlbumDto,
            isFull: Boolean
        ) {
            val id = dto.id ?: return
            val local = dao.get(id)
            val finalIsFull = (local?.isFull == true) || isFull
            val entity =
                if (local == null) {
                    AlbumEntityMapper.fromDto(
                        dto,
                        finalIsFull
                    )
                } else {
                    AlbumEntityMapper.merge(
                        old = local,
                        dto = dto,
                        isFull = finalIsFull
                    )
                }
            dao.insert(entity)
        }
    }

    // Regular videos are stored in the Video Room table.

    object video : EntityUpdater<VideoDto> {
        private val dao = DatabaseProvider.database().videoDao()

        override suspend fun syncMini(dto: VideoDto) = sync(dto, false)
        override suspend fun syncFull(dto: VideoDto) = sync(dto, true)

        private suspend fun sync(dto: VideoDto, isFull: Boolean) {
            val normalized = dto.copy(meta = (dto.meta ?: MediaMeta()).copy(type = dto.meta?.type ?: "video"))
            val id = normalized.id ?: return
            val local = dao.get(id)
            val full = (local?.isFull == true) || isFull
            val entity = if (local == null) {
                VideoEntityMapper.fromDto(normalized, full)
            } else {
                VideoEntityMapper.merge(local, normalized, full)
            }
            dao.insert(entity)
            DatabaseUpdater.syncSourceOwners(normalized.sources)
        }
    }

}

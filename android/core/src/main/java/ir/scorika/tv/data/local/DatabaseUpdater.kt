package ir.scorika.tv.data.local

import ir.scorika.tv.data.ParentMini
import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.data.video.VideoDto
import ir.scorika.tv.data.song.SongDto
import ir.scorika.tv.data.local.VideoEntityMapper

object DatabaseUpdater {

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
        }
    }

    // Parents

    suspend fun syncParents(
        parents: List<ParentMini>?
    ) {

        parents?.forEach { parent ->

            when (parent.type) {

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
        }
    }

}

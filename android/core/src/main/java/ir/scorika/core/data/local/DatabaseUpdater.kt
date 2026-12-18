package ir.scorika.core.data.local

import ir.scorika.core.data.song.SongDto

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
            val entity =
                if (local == null) {
                    SongEntityMapper.fromDto(
                        dto,
                        isFull
                    )
                } else {
                    // Pass the response kind, not the resulting cached flag.
                    // The mapper preserves an existing full row for summaries and
                    // validates xmls explicitly for full-detail responses.
                    SongEntityMapper.merge(
                        local,
                        dto,
                        isFull
                    )
                }
            dao.insert(entity)
        }
    }


}

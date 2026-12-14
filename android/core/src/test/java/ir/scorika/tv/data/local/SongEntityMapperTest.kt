package ir.scorika.tv.data.local

import ir.scorika.tv.data.Seller
import ir.scorika.tv.data.song.SongDto
import org.junit.Assert.assertEquals
import org.junit.Test

class SongEntityMapperTest {

    @Test
    fun fullSongPersistsAllMusicXmlFilenames() {
        val filenames = listOf(
            "ghasedakha - tab-tab-abasi.musicxml",
            "alternate-score.xml"
        )

        val entity = SongEntityMapper.fromDto(
            SongDto(id = "42", name = "Song", xmls = filenames),
            isFull = true
        )

        assertEquals(filenames, SongEntityMapper.jsonToStringList(entity.xmlSources))
        assertEquals(filenames, SongEntityMapper.toDomain(entity).xmlSources)
        @Test
    fun songSellerNamesAndUrlSurviveRoomMappingAndPartialRefresh() {
        val sellers = listOf(
            Seller(
                name = mapOf("en" to "Digikala", "fa" to "دیجی‌کالا"),
                url = "https://www.digikala.com/product/example"
            )
        )
        val old = SongEntityMapper.fromDto(
            SongDto(id = "42", name = "Song", seller = sellers),
            isFull = false
        )
        val refreshed = SongEntityMapper.merge(
            old,
            SongDto(id = "42", name = "Song", seller = null),
            isFull = false
        )

        assertEquals(sellers, SongEntityMapper.jsonToSeller(refreshed.seller))
        assertEquals(sellers, SongEntityMapper.toDomain(refreshed).seller)
    }

}

    @Test
    fun fullResponseWithoutXmlsDoesNotMarkSongFull() {
        val entity = SongEntityMapper.fromDto(
            SongDto(id = "42", name = "Song", xmls = null),
            isFull = true
        )

        assertEquals(false, entity.isFull)
        assertEquals(emptyList<String>(), SongEntityMapper.jsonToStringList(entity.xmlSources))
    }

    @Test
    fun fullResponseWithoutXmlsInvalidatesPreviousFullFlag() {
        val old = SongEntityMapper.fromDto(
            SongDto(id = "42", name = "Song", xmls = listOf("score.musicxml")),
            isFull = true
        )
        val updated = SongEntityMapper.merge(
            old,
            SongDto(id = "42", name = "Song", xmls = null),
            isFull = true
        )

        assertEquals(false, updated.isFull)
        // Keep the last known source list while forcing a fresh detail response.
        assertEquals(listOf("score.musicxml"), SongEntityMapper.jsonToStringList(updated.xmlSources))
    }

    @Test
    fun omittedXmlListKeepsCachedSourcesButExplicitEmptyListClearsThem() {
        val old = SongEntityMapper.fromDto(
            SongDto(
                id = "42",
                name = "Song",
                xmls = listOf("old-score.musicxml")
            ),
            isFull = true
        )

        val omitted = SongEntityMapper.merge(
            old,
            SongDto(id = "42", name = "Song", xmls = null),
            isFull = false
        )
        val explicitlyEmpty = SongEntityMapper.merge(
            old,
            SongDto(id = "42", name = "Song", xmls = emptyList()),
            isFull = true
        )

        assertEquals(listOf("old-score.musicxml"), SongEntityMapper.jsonToStringList(omitted.xmlSources))
        assertEquals(emptyList<String>(), SongEntityMapper.jsonToStringList(explicitlyEmpty.xmlSources))
        assertEquals(true, explicitlyEmpty.isFull)
    }
}

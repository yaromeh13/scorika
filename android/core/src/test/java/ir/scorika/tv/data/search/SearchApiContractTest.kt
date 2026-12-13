package ir.scorika.tv.data.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchApiContractTest {
    @Test
    fun categoriesMatchScorikaSearchEndpoint() {
        assertEquals("category", SearchApiContract.QUERY_CATEGORY)
        assertEquals("all", SearchApiContract.DEFAULT_TYPE)
        assertEquals(setOf("all", "songs", "books", "authors", "live"), SearchApiContract.TYPES)
        assertTrue("books" in SearchApiContract.TYPES)
        assertTrue("authors" in SearchApiContract.TYPES)
        assertFalse("album" in SearchApiContract.TYPES)
        assertFalse("artist" in SearchApiContract.TYPES)
    }

    @Test
    fun liveSearchKeepsItsSeparateMediaTypeParameter() {
        assertEquals("t", SearchApiContract.QUERY_TYPE)
        assertEquals("live", SearchApiContract.LIVE_TYPE)
    }
}

package ir.scorika.core.data.search

import ir.scorika.core.data.search.SearchApiContract
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchApiContractTest {
    @Test
    fun categoriesMatchScorikaSearchEndpoint() {
        assertEquals("category", SearchApiContract.QUERY_CATEGORY)
        assertEquals("all", SearchApiContract.DEFAULT_TYPE)
        assertEquals(setOf("all", "songs", "books", "authors"), SearchApiContract.TYPES)
        assertTrue("books" in SearchApiContract.TYPES)
        assertTrue("authors" in SearchApiContract.TYPES)
        assertFalse("album" in SearchApiContract.TYPES)
        assertFalse("artist" in SearchApiContract.TYPES)
    }

}

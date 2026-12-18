package ir.scorika.core.data.local

import ir.scorika.core.data.local.AccountContentType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccountContentTypeTest {
    @Test
    fun idsMatchTheWebApiContract() {
        assertEquals(0, AccountContentType.SONG.value)
        assertEquals(1, AccountContentType.BOOK.value)
        assertEquals(2, AccountContentType.AUTHOR.value)
    }

    @Test
    fun apiKeysAndNumericIdsRoundTrip() {
        AccountContentType.entries.forEach { type ->
            assertEquals(type, AccountContentType.fromValue(type.value))
            assertEquals(type, AccountContentType.fromApiKey(type.apiKey))
        }
        assertNull(AccountContentType.fromValue(3))
        assertNull(AccountContentType.fromApiKey("video"))
    }
}

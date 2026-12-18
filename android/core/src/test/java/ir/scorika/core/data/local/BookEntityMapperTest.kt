package ir.scorika.core.data.local

import ir.scorika.core.data.Seller
import ir.scorika.core.data.local.BookEntityMapper
import ir.scorika.core.data.book.BookDto
import org.junit.Assert.assertEquals
import org.junit.Test

class BookEntityMapperTest {

    @Test
    fun bookSellerNamesAndUrlSurviveRoomMapping() {
        val sellers = listOf(
            Seller(
                name = mapOf("en" to "Digikala", "fa" to "دیجی‌کالا"),
                url = "https://www.digikala.com/product/example"
            )
        )
        val entity = BookEntityMapper.fromDto(
            BookDto(id = "18", name = "Book", seller = sellers),
            isFull = false
        )

        assertEquals(sellers, BookEntityMapper.toDomain(entity).seller)
    }

    @Test
    fun omittedSellerOnBookRefreshKeepsCachedSeller() {
        val sellers = listOf(
            Seller(name = mapOf("en" to "Seller"), url = "https://example.com/item")
        )
        val old = BookEntityMapper.fromDto(
            BookDto(id = "18", name = "Book", seller = sellers),
            isFull = false
        )
        val refreshed = BookEntityMapper.merge(
            old,
            BookDto(id = "18", name = "Book", seller = null),
            isFull = false
        )

        assertEquals(sellers, BookEntityMapper.toDomain(refreshed).seller)
    }
}

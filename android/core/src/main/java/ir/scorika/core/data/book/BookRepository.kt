package ir.scorika.core.data.book

import ir.scorika.core.data.PageResult
import ir.scorika.core.data.author.AuthorDto
import ir.scorika.core.data.author.AuthorRepository
import ir.scorika.core.data.local.BookEntityMapper
import ir.scorika.core.data.local.DatabaseProvider
import ir.scorika.core.data.local.DatabaseUpdater
import ir.scorika.core.domain.book.Book
import ir.scorika.core.network.ApiClient
import kotlinx.coroutines.CancellationException
import kotlin.collections.orEmpty

class BookRepository {
    companion object {
        private const val CACHE_TIME = 3L * 24 * 60 * 60 * 1000
    }

    private val dao = DatabaseProvider.database().bookDao()

    suspend fun cacheMini(dto: BookDto) {
        val id = dto.id ?: return
        val old = dao.get(id)
        dao.insert(
            if (old == null) BookEntityMapper.fromDto(dto, dto.full == true)
            else BookEntityMapper.merge(old, dto, dto.full == true)
        )
    }

    /**
     * Ensure every referenced Book has at least a local summary row.
     * Fetch only IDs absent from Room; do not recursively load their Songs.
     */
    suspend fun ensureCachedByIds(ids: List<String>) {
        if (ids.isEmpty()) return
        val existing = dao.getByIds(ids).mapTo(mutableSetOf()) { it.id }
        ids.distinct().filterNot { it in existing }.forEach { id ->
            try {
                val dto = ApiClient.api.getBook(id).book
                cacheMini(dto.copy(full = false))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // A missing related summary must not make an otherwise cached Song unusable.
            }
        }
    }

    suspend fun getBook(id: String): Book {
        val local = dao.get(id)
        if (local != null && System.currentTimeMillis() - local.updatedAt < CACHE_TIME && local.isFull) {
            return BookEntityMapper.toDomain(local)
        }
        try {
            val dto = ApiClient.api.getBook(id).book
            dto.authors.orEmpty().forEach { author ->
                AuthorRepository().cacheMini(
                    AuthorDto(
                        id = author.id,
                        name = author.name,
                        url = author.url,
                        names = author.names,
                        meta = author.meta
                    )
                )
            }
            cacheMini(dto.copy(full = true))
            dto.songs.orEmpty().forEach { song ->
                DatabaseUpdater.song.syncMini(song)
            }
            return BookEntityMapper.toDomain(dao.get(id) ?: error("Book cache missing: $id"))
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            val cached = dao.get(id)
            if (cached?.isFull == true) return BookEntityMapper.toDomain(cached)
            throw error
        }
    }

    suspend fun getLatestBooksPage(page: Int, pageSize: Int = PageResult.PAGE_SIZE): PageResult<Book> =
        fetchPage(page, pageSize) { ApiClient.api.getBooks(page, pageSize) }

    suspend fun getTopBooksPage(page: Int, pageSize: Int = PageResult.PAGE_SIZE): PageResult<Book> =
        fetchPage(page, pageSize) { ApiClient.api.getTopBooks(page, pageSize) }

    suspend fun getPromotedBooksPage(page: Int, pageSize: Int = PageResult.PAGE_SIZE): PageResult<Book> =
        fetchPage(page, pageSize) { ApiClient.api.getPromotedBooks(page, pageSize) }

    private suspend fun fetchPage(
        page: Int,
        pageSize: Int,
        request: suspend () -> List<BookDto>
    ): PageResult<Book> {
        require(page >= 1)
        val rows = try {
            request()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (page != 1) throw error
            return PageResult(dao.getAll().map(BookEntityMapper::toDomain).take(pageSize), false)
        }
        val hasMore = rows.size > pageSize
        val items = rows.take(pageSize)
        items.forEach { cacheMini(it) }
        return PageResult(getByIds(items.mapNotNull { it.id }), hasMore)
    }

    suspend fun getByIds(ids: List<String>): List<Book> {
        if (ids.isEmpty()) return emptyList()
        val byId = dao.getByIds(ids).associateBy { it.id }
        return ids.mapNotNull { byId[it]?.let(BookEntityMapper::toDomain) }
    }
}

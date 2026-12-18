package ir.scorika.core.data.author

import ir.scorika.core.data.PageResult
import ir.scorika.core.data.book.BookRepository
import ir.scorika.core.data.local.AuthorEntityMapper
import ir.scorika.core.data.local.DatabaseProvider
import ir.scorika.core.data.local.DatabaseUpdater
import ir.scorika.core.domain.author.Author
import ir.scorika.core.network.ApiClient
import kotlinx.coroutines.CancellationException
import kotlin.collections.orEmpty

class AuthorRepository {
    companion object {
        private const val CACHE_TIME = 3L * 24 * 60 * 60 * 1000
    }

    private val dao = DatabaseProvider.database().authorDao()

    suspend fun cacheMini(dto: AuthorDto) {
        val id = dto.id ?: return
        val old = dao.get(id)
        dao.insert(
            if (old == null) AuthorEntityMapper.fromDto(dto, dto.full == true)
            else AuthorEntityMapper.merge(old, dto, dto.full == true)
        )
    }

    /**
     * Ensure every referenced Author has at least a local summary row.
     * Fetch only IDs absent from Room; do not recursively load their Songs.
     */
    suspend fun ensureCachedByIds(ids: List<String>) {
        if (ids.isEmpty()) return
        val existing = dao.getByIds(ids).mapTo(mutableSetOf()) { it.id }
        ids.distinct().filterNot { it in existing }.forEach { id ->
            try {
                val dto = ApiClient.api.getAuthor(id).author
                cacheMini(dto.copy(full = false))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // A missing related summary must not make an otherwise cached Song unusable.
            }
        }
    }

    suspend fun getAuthor(id: String): Author {
        val local = dao.get(id)
        if (local != null && System.currentTimeMillis() - local.updatedAt < CACHE_TIME && local.isFull) {
            return AuthorEntityMapper.toDomain(local)
        }
        try {
            val dto = ApiClient.api.getAuthor(id).author
            dto.books.orEmpty().forEach { book ->
                book.id?.let { BookRepository().cacheMini(book) }
            }
            dto.songs.orEmpty().forEach { song ->
                DatabaseUpdater.song.syncMini(song)
            }
            cacheMini(dto.copy(full = true))
            return AuthorEntityMapper.toDomain(dao.get(id) ?: error("Author cache missing: $id"))
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (local != null) return AuthorEntityMapper.toDomain(local)
            throw error
        }
    }

    suspend fun getTopAuthorsPage(page: Int, pageSize: Int = PageResult.PAGE_SIZE): PageResult<Author> =
        fetchPage(page, pageSize) { ApiClient.api.getTopAuthors(page, pageSize) }

    suspend fun getLatestAuthorsPage(page: Int, pageSize: Int = PageResult.PAGE_SIZE): PageResult<Author> =
        fetchPage(page, pageSize) { ApiClient.api.getAuthors(page, pageSize) }

    suspend fun getPromotedAuthorsPage(page: Int, pageSize: Int = PageResult.PAGE_SIZE): PageResult<Author> =
        fetchPage(page, pageSize) { ApiClient.api.getPromotedAuthors(page, pageSize) }

    private suspend fun fetchPage(
        page: Int,
        pageSize: Int,
        request: suspend () -> List<AuthorDto>
    ): PageResult<Author> {
        require(page >= 1)
        val rows = try {
            request()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (page != 1) throw error
            return PageResult(dao.getAll().map(AuthorEntityMapper::toDomain).take(pageSize), false)
        }
        val hasMore = rows.size > pageSize
        val items = rows.take(pageSize)
        items.forEach { cacheMini(it) }
        return PageResult(getByIds(items.mapNotNull { it.id }), hasMore)
    }

    suspend fun getByIds(ids: List<String>): List<Author> {
        if (ids.isEmpty()) return emptyList()
        val byId = dao.getByIds(ids).associateBy { it.id }
        return ids.mapNotNull { byId[it]?.let(AuthorEntityMapper::toDomain) }
    }
}

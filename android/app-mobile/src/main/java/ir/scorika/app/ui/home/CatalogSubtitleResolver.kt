package ir.scorika.app.ui.home

import ir.scorika.core.data.author.AuthorRepository
import ir.scorika.core.data.book.BookRepository
import ir.scorika.core.domain.resolveLocalizedTitle

/**
 * Resolves the catalog relationships shown beneath compact list rows.
 * Song rows show Books first and Authors second; Book rows show Authors.
 */
internal object CatalogSubtitleResolver {
    suspend fun resolve(cards: List<HomeCard>): Map<HomeCard, String> {
        val catalogCards = cards.filter { it.catalogKind != null && !it.isLoadMore }
        if (catalogCards.isEmpty()) return emptyMap()

        val bookIds = catalogCards.flatMap { it.relatedBookIds }.distinct()
        val authorIds = catalogCards.flatMap { it.relatedAuthorIds }.distinct()

        val bookRepository = BookRepository()
        val authorRepository = AuthorRepository()

        bookRepository.ensureCachedByIds(bookIds)
        authorRepository.ensureCachedByIds(authorIds)

        val booksById = bookRepository.getByIds(bookIds).associateBy { it.id }
        val authorsById = authorRepository.getByIds(authorIds).associateBy { it.id }

        return catalogCards.associateWith { card ->
            val titles = when (card.catalogKind) {
                CatalogItemKind.SONG -> card.relatedBookIds.mapNotNull { id ->
                    booksById[id]?.let { resolveLocalizedTitle(it.names) }
                } + card.relatedAuthorIds.mapNotNull { id ->
                    authorsById[id]?.let { resolveLocalizedTitle(it.names) }
                }
                CatalogItemKind.BOOK -> card.relatedAuthorIds.mapNotNull { id ->
                    authorsById[id]?.let { resolveLocalizedTitle(it.names) }
                }
                CatalogItemKind.AUTHOR -> listOf(card.subtitle)
                null -> emptyList()
            }
            titles.filter(String::isNotBlank).distinct().joinToString(" · ")
        }
    }

}

package ir.scorika.app.ui.home

import ir.scorika.tv.data.author.AuthorRepository
import ir.scorika.tv.data.book.BookRepository
import ir.scorika.tv.utils.AppState
import java.util.Locale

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
                    booksById[id]?.let { localizedTitle(it.name, it.names) }
                } + card.relatedAuthorIds.mapNotNull { id ->
                    authorsById[id]?.let { localizedTitle(it.name, it.names) }
                }
                CatalogItemKind.BOOK -> card.relatedAuthorIds.mapNotNull { id ->
                    authorsById[id]?.let { localizedTitle(it.name, it.names) }
                }
                CatalogItemKind.AUTHOR, null -> emptyList()
            }
            titles.filter(String::isNotBlank).distinct().joinToString(" · ")
        }
    }

    private fun localizedTitle(name: String?, names: Map<String, String>): String? {
        val language = AppState.language.trim().lowercase(Locale.ROOT)
        val baseLanguage = language.substringBefore('-').substringBefore('_')
        return names[language]?.trim()?.takeIf(String::isNotEmpty)
            ?: names[baseLanguage]?.trim()?.takeIf(String::isNotEmpty)
            ?: name?.trim()?.takeIf(String::isNotEmpty)
            ?: names.values.firstOrNull(String::isNotBlank)
    }
}

package ir.scorika.app.ui.search

import android.content.Context
import ir.scorika.app.R
import ir.scorika.app.ui.home.CardStyle
import ir.scorika.app.ui.home.HomeCard
import ir.scorika.app.ui.home.CatalogItemKind
import ir.scorika.app.ui.home.HomeSection
import ir.scorika.core.data.book.BookDto
import ir.scorika.core.data.author.AuthorDto
import ir.scorika.core.data.local.ContentType
import ir.scorika.core.data.song.SongDto
import ir.scorika.tv.playback.PlaybackSource
import ir.scorika.core.util.ImageResolver
import ir.scorika.core.domain.resolveLocalizedTitle
import ir.scorika.core.domain.resolveAuthorCardTitle

const val SEARCH_SONGS_SECTION_ID = "mobile_search_song"
const val SEARCH_BOOKS_SECTION_ID = "mobile_search_book"
const val SEARCH_AUTHORS_SECTION_ID = "mobile_search_author"

data class SearchCategory(val tabTitle: Int, val section: HomeSection)

fun SearchState.toCategories(context: Context): List<SearchCategory> = buildList {
    fun addCategory(tab: Int, id: String, title: Int, style: CardStyle, cards: List<HomeCard>) {
        if (cards.isEmpty()) return
        add(
            SearchCategory(
                tab,
                HomeSection(
                    id = id,
                    title = context.getString(title),
                    source = PlaybackSource.SEARCH,
                    style = style,
                    cards = cards
                )
            )
        )
    }
    data?.let { found ->
        addCategory(
            R.string.search_tab_tracks, SEARCH_SONGS_SECTION_ID, R.string.library_songs,
            CardStyle.SQUARE, found.songs.orEmpty().mapNotNull { it.toCard(ContentType.SONG) }
        )
        addCategory(
            R.string.search_tab_books, SEARCH_BOOKS_SECTION_ID, ir.scorika.core.R.string.Top_Books,
            CardStyle.BOOK, found.books.orEmpty().mapNotNull { it.toCard() }
        )
        addCategory(
            R.string.search_tab_authors, SEARCH_AUTHORS_SECTION_ID, ir.scorika.core.R.string.Top_Authors,
            CardStyle.CIRCLE, found.authors.orEmpty().mapNotNull { it.toCard() }
        )
    }
}

private fun BookDto.toCard(): HomeCard? {
    val id = id?.takeIf(String::isNotBlank) ?: return null
    val title = resolveLocalizedTitle(names)
    return HomeCard(
        id, title.ifBlank { id }, "", ImageResolver.book(meta.orEmpty()), null,
        catalogKind = CatalogItemKind.BOOK,
        relatedAuthorIds = authors.orEmpty().mapNotNull { it.id }
    )
}

private fun AuthorDto.toCard(): HomeCard? {
    val id = id?.takeIf(String::isNotBlank) ?: return null
    val title = resolveAuthorCardTitle(names)
    return HomeCard(
        id, title.primary.ifBlank { id }, title.secondary.orEmpty(),
        ImageResolver.authorThumb(meta.orEmpty()), null,
        catalogKind = CatalogItemKind.AUTHOR
    )
}

private fun SongDto.toCard(type: ContentType): HomeCard? {
    val id = id?.takeIf(String::isNotBlank) ?: return null
    val title = resolveLocalizedTitle(names)
    return HomeCard(
        id, title.ifBlank { id }, "", ImageResolver.song(meta), type,
        playCount = meta?.ncp,
        catalogKind = CatalogItemKind.SONG,
        relatedBookIds = books.orEmpty().mapNotNull { it.id },
        relatedAuthorIds = authors.orEmpty().mapNotNull { it.id }
    )
}


package ir.scorika.app.ui.home

import android.content.Context
import androidx.annotation.StringRes
import ir.scorika.app.R
import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.data.local.ContentType
import ir.scorika.tv.domain.home.HomeFeedSection
import ir.scorika.tv.data.home.HomeFeedContent
import ir.scorika.tv.playback.PlaybackSource
import ir.scorika.tv.util.ImageResolver
import ir.scorika.tv.util.displayTitle

enum class CardStyle(val heightRatio: Float) {
    SQUARE(1f),
    CIRCLE(1f),
    WIDE(9f / 16f),
    BOOK(4f / 3f)
}

enum class LibraryCategory(
    val sectionId: String,
    @StringRes val titleRes: Int,
    val iconRes: Int,
    @androidx.annotation.ColorRes val accentColorRes: Int
) {
    SONGS("home_favorite_songs", ir.scorika.core.R.string.Songs, ir.scorika.core.R.drawable.ic_song, ir.scorika.core.R.color.library_shortcut_song),
    BOOKS("home_favorite_books", ir.scorika.core.R.string.Books, ir.scorika.core.R.drawable.ic_book, ir.scorika.core.R.color.library_shortcut_book),
    AUTHORS("home_favorite_authors", ir.scorika.core.R.string.Authors, ir.scorika.core.R.drawable.ic_author, ir.scorika.core.R.color.library_shortcut_author),
}

enum class CatalogItemKind { SONG, BOOK, AUTHOR }

data class HomeCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val image: String?,
    /** Null for non-playable collection entries such as authors. */
    val contentType: ContentType?,
    val videoUrl: String? = null,
    val purchaseUrl: String? = null,
    val playCount: Long? = null,
    /** Original one-based position in a mixed server feed, when applicable. */
    val feedPosition: Int? = null,
    /** Synthetic search continuation item; never treated as real media. */
    val isLoadMore: Boolean = false,
    /** Additional localized names used by local detail filtering. */
    val searchText: String = "",
    /** Catalog identity and relation IDs used by every compact list presentation. */
    val catalogKind: CatalogItemKind? = null,
    val relatedBookIds: List<String> = emptyList(),
    val relatedAuthorIds: List<String> = emptyList()
)

/**
 * Controls optional UI elements for a section without affecting its data or behavior.
 * Each screen can provide its own presentation when projecting shared section data.
 */
data class SectionPresentation(
    val showHeader: Boolean = true,
    val showSeeAll: Boolean = true,
    /** Extra space above the cards, in dp. */
    val topSpacingDp: Int = 0
)

data class HomeSection(
    val id: String,
    val title: String,
    val source: PlaybackSource,
    val style: CardStyle,
    val cards: List<HomeCard>,
    val presentation: SectionPresentation = SectionPresentation()
)

sealed interface DetailPlaybackQueue {
    data class Section(val section: HomeSection, val index: Int) : DetailPlaybackQueue
}

/** Keeps the originating row queue while its selected item is shown in a detail page. */
object DetailPlaybackQueueStore {
    private val queues = java.util.concurrent.ConcurrentHashMap<String, DetailPlaybackQueue>()

    fun putSection(section: HomeSection, index: Int): String {
        val token = java.util.UUID.randomUUID().toString()
        queues[token] = DetailPlaybackQueue.Section(
            section = section,
            index = index.coerceIn(0, (section.cards.size - 1).coerceAtLeast(0))
        )
        return token
    }

    fun get(token: String?): DetailPlaybackQueue? = token?.let(queues::get)

    fun duplicate(token: String?): String? {
        val queue = get(token) ?: return null
        val copy = java.util.UUID.randomUUID().toString()
        queues[copy] = queue
        return copy
    }

    fun remove(token: String?) {
        if (!token.isNullOrBlank()) queues.remove(token)
    }
}

fun HomeData.toUi(context: Context): List<HomeSection> = buildList {
    if (promotedFeed.isNotEmpty()) {
        val promotedCards = promotedFeed.mapNotNull { entry ->
            when (val item = entry.content) {
                is HomeFeedContent.SongItem -> HomeCard(
                    item.value.id, item.value.displayTitle(), "",
                    cardArtwork(item.value.meta, CardStyle.WIDE), ContentType.SONG, playCount = item.value.meta?.ncp,
                    feedPosition = entry.position,
                    catalogKind = CatalogItemKind.SONG,
                    relatedBookIds = item.value.bookIds,
                    relatedAuthorIds = item.value.authorIds
                )

                null -> null
            }
        }
        if (promotedCards.isNotEmpty()) {
            add(
                HomeSection(
                    id = "home_promoted",
                    title = context.getString(ir.scorika.core.R.string.Promoted),
                    source = PlaybackSource.HOME,
                    style = CardStyle.WIDE,
                    cards = promotedCards
                )
            )
        }
    }
    var advertiseAdded = false
    sections
        .filterNot { row -> LibraryCategory.entries.any { it.sectionId == row.sessionId } }
        .forEach { row ->
            row.toUi(context).takeIf { it.cards.isNotEmpty() }?.let(::add)
            if (row.sessionId == "home_book" && advertisements.isNotEmpty()) {
                add(advertiseSection())
                advertiseAdded = true
            }
        }
    if (!advertiseAdded && advertisements.isNotEmpty()) add(advertiseSection())
    LibraryCategory.entries.forEach { category ->
        add(librarySection(category, context))
    }
}

/** Ordered favorites shown by the mobile Library tab. IDs stay identical to Home so See All can reuse its normal data path. */
fun HomeData.toLibrarySections(context: Context): List<HomeSection> {
    val sectionsById = toUi(context).associateBy { it.id }
    val orderedIds = listOf(
        LibraryCategory.SONGS.sectionId,
        LibraryCategory.BOOKS.sectionId,
        LibraryCategory.AUTHORS.sectionId,
    )
    return orderedIds.mapNotNull { sectionsById[it] }
        .filter { it.cards.isNotEmpty() }
}

/** Home shows at most this many cards in every section. See All and Library keep the full list. */
const val HOME_PREVIEW_CARD_LIMIT = 10
private const val HOME_LIST_PREVIEW_CARD_LIMIT = 5
private val HOME_LIST_SECTION_IDS = setOf("home_history_songs", "home_favorite_songs")

/** Home shows at most [HOME_PREVIEW_CARD_LIMIT] cards per section, including favorites. */
fun HomeData.toHomePreview(context: Context): List<HomeSection> =
    toUi(context).mapNotNull { section ->
        val limit = if (section.id in HOME_LIST_SECTION_IDS) HOME_LIST_PREVIEW_CARD_LIMIT
            else HOME_PREVIEW_CARD_LIMIT
        val preview = section.copy(cards = section.cards.take(limit))
        val savedCollection = LibraryCategory.entries.any { it.sectionId == section.id }
        if (section.id == LibraryCategory.AUTHORS.sectionId) null
        else if (savedCollection) preview.takeIf { it.cards.isNotEmpty() } else preview
    }

private fun HomeData.advertiseSection(): HomeSection = HomeSection(
    id = "home_advertise",
    title = "",
    source = PlaybackSource.HOME,
    style = CardStyle.WIDE,
    cards = advertisements.map { ad ->
        val buyUrl = runCatching {
            org.json.JSONArray(ad.seller).optJSONObject(0)?.optString("url")
        }.getOrNull()
        HomeCard(
            id = ad.name,
            title = "",
            subtitle = "",
            image = ad.tmb,
            contentType = null,
            videoUrl = ad.vdo,
            purchaseUrl = buyUrl
        )
    },
    presentation = SectionPresentation(showHeader = false, showSeeAll = false, topSpacingDp = 12)
)

private fun HomeData.librarySection(
    category: LibraryCategory,
    context: Context
): HomeSection {
    val feedSection = sections.firstOrNull { it.sessionId == category.sectionId }
    if (feedSection != null) return feedSection.toUi(context)

    val cards = when (category) {
        LibraryCategory.SONGS -> accountFavoriteSongs.map { song ->
            HomeCard(
                song.id,
                song.displayTitle(),
                "",
                cardArtwork(song.meta, CardStyle.SQUARE),
                ContentType.SONG,
                playCount = song.meta?.ncp,
                catalogKind = CatalogItemKind.SONG,
                relatedBookIds = song.bookIds,
                relatedAuthorIds = song.authorIds
            )
        }
        LibraryCategory.AUTHORS -> accountFavoriteAuthors.map { author ->
            HomeCard(
                author.id,
                author.name?.takeIf(String::isNotBlank)
                    ?: author.names.values.firstOrNull(String::isNotBlank)
                    ?: author.id,
                "",
                ImageResolver.authorThumb(author.meta),
                null,
                catalogKind = CatalogItemKind.AUTHOR
            )
        }
        LibraryCategory.BOOKS -> accountFavoriteBooks.map { book ->
            HomeCard(
                book.id,
                book.name?.takeIf(String::isNotBlank)
                    ?: book.names.values.firstOrNull(String::isNotBlank)
                    ?: book.id,
                "",
                bookArtwork(book.meta),
                null,
                catalogKind = CatalogItemKind.BOOK,
                relatedAuthorIds = book.authorIds
            )
        }
        else -> emptyList()
    }
    val titleRes = when (category) {
        LibraryCategory.SONGS -> ir.scorika.core.R.string.Favorite_songs
        LibraryCategory.BOOKS -> R.string.favorite_books
        LibraryCategory.AUTHORS -> R.string.favorite_authors
    }
    val style = when (category) {
        LibraryCategory.BOOKS -> CardStyle.BOOK
        LibraryCategory.AUTHORS -> CardStyle.CIRCLE
        else -> CardStyle.SQUARE
    }
    return HomeSection(
        id = category.sectionId,
        title = context.getString(titleRes),
        source = PlaybackSource.HOME,
        style = style,
        cards = cards.distinctBy { it.id }
    )
}

private fun HomeFeedSection.toUi(context: Context): HomeSection {
    val style: CardStyle
    val cards: List<HomeCard>
    when (this) {
        is HomeFeedSection.Songs -> {
            style = CardStyle.SQUARE
            cards = items.map {
                HomeCard(
                    it.id, it.displayTitle(), "", cardArtwork(it.meta, CardStyle.SQUARE),
                    ContentType.SONG, playCount = it.meta?.ncp,
                    catalogKind = CatalogItemKind.SONG,
                    relatedBookIds = it.bookIds,
                    relatedAuthorIds = it.authorIds
                )
            }
        }
        is HomeFeedSection.Authors -> {
            style = CardStyle.CIRCLE
            cards = items.map {
                HomeCard(
                    it.id,
                    it.name?.takeIf(String::isNotBlank)
                        ?: it.names.values.firstOrNull(String::isNotBlank)
                        ?: it.id,
                    "",
                    ImageResolver.authorThumb(it.meta),
                    null,
                    catalogKind = CatalogItemKind.AUTHOR
                )
            }
        }
        is HomeFeedSection.Books -> {
            style = CardStyle.BOOK
            cards = items.map {
                HomeCard(
                    it.id,
                    it.name?.takeIf(String::isNotBlank)
                        ?: it.names.values.firstOrNull(String::isNotBlank)
                        ?: it.id,
                    "",
                    bookArtwork(it.meta),
                    null,
                    catalogKind = CatalogItemKind.BOOK,
                    relatedAuthorIds = it.authorIds
                )
            }
        }
        else -> {
            style = CardStyle.WIDE
            cards = emptyList()
        }
    }
    val titleRes = sectionTitle(sessionId)
    return HomeSection(
        id = sessionId,
        title = titleRes?.let { context.getString(it) } ?: title ?: sessionTitle,
        source = sessionSource,
        style = style,
        cards = cards
    )
}

private fun bookArtwork(meta: Map<String, Any?>): String? =
    ImageResolver.book(meta).takeIf(String::isNotBlank)

/**
 * Select card artwork from the actual image ratio chosen by the section.
 * Keep this separate from detail and player artwork rules.
 */
private fun cardArtwork(meta: MediaMeta?, style: CardStyle): String? {
    val keys = when (style) {
        CardStyle.WIDE -> sequenceOf(meta?.tmv, meta?.tmb, meta?.cvr, meta?.art)
            .plus(meta?.gal.orEmpty().asSequence())
        CardStyle.SQUARE, CardStyle.CIRCLE, CardStyle.BOOK -> sequenceOf(meta?.tmb)
    }
    val key = keys.firstOrNull { !it.isNullOrBlank() } ?: return null
    return ImageResolver.thumb(key).takeIf(String::isNotBlank)
}

/** Core section titles are English; translate the known ones. */
@StringRes
private fun sectionTitle(id: String): Int? = when (id) {
    "home_history_songs" -> ir.scorika.core.R.string.Recently_played
    "home_song" -> ir.scorika.core.R.string.Top_songs
    "home_latest_songs" -> ir.scorika.core.R.string.Latest_songs
    "home_author" -> ir.scorika.core.R.string.Top_Authors
    "home_book" -> ir.scorika.core.R.string.Top_Books
    "home_favorite_songs" -> ir.scorika.core.R.string.Favorite_songs
    else -> null
}

package ir.scorika.app.ui.home

import android.content.Context
import androidx.annotation.StringRes
import ir.scorika.app.R
import ir.scorika.tv.data.MediaMeta
import ir.scorika.tv.data.local.ContentType
import ir.scorika.tv.data.local.entity.PlaylistEntity
import ir.scorika.tv.domain.artist.Artist
import ir.scorika.tv.domain.home.HomeFeedSection
import ir.scorika.tv.data.home.HomeFeedContent
import ir.scorika.tv.domain.video.Video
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
    BOOKS("home_favorite_books", ir.scorika.core.R.string.Books, ir.scorika.core.R.drawable.ic_book, ir.scorika.core.R.color.library_shortcut_album),
    AUTHORS("home_favorite_authors", ir.scorika.core.R.string.Authors, ir.scorika.core.R.drawable.ic_artist, ir.scorika.core.R.color.library_shortcut_artist),
}

data class HomeCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val image: String?,
    /** Null for items that cannot be played yet (artist, album, playlist). */
    val contentType: ContentType?,
    val artists: List<Artist> = emptyList(),
    val playCount: Long? = null,
    /** Original one-based position in a mixed server feed, when applicable. */
    val feedPosition: Int? = null,
    /** Synthetic search continuation item; never treated as real media. */
    val isLoadMore: Boolean = false,
    /** Additional localized names used by local detail filtering. */
    val searchText: String = ""
)

data class HomeSection(
    val id: String,
    val title: String,
    val source: PlaybackSource,
    val style: CardStyle,
    val cards: List<HomeCard>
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
                    item.value.id, item.value.displayTitle(), names(item.value.artists),
                    cardArtwork(item.value.meta, CardStyle.WIDE), ContentType.SONG, item.value.artists, item.value.meta?.ncp,
                    feedPosition = entry.position
                )
                is HomeFeedContent.VideoItem -> videoCard(item.value, ContentType.VIDEO, CardStyle.WIDE).copy(feedPosition = entry.position)
                is HomeFeedContent.AlbumItem -> HomeCard(
                    item.value.id, item.value.displayTitle(), "", cardArtwork(item.value.meta, CardStyle.WIDE), ContentType.ALBUM,
                    feedPosition = entry.position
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
    sections
        .filterNot { row -> LibraryCategory.entries.any { it.sectionId == row.sessionId } }
        .forEach { add(it.toUi(context)) }
    playlistSection(context, "home_playlists", ir.scorika.core.R.string.Your_playlists, playlists)?.let(::add)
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

/** Home shows at most [HOME_PREVIEW_CARD_LIMIT] cards per section, including favorites. */
fun HomeData.toHomePreview(context: Context): List<HomeSection> =
    toUi(context).mapNotNull { section ->
        val preview = section.copy(cards = section.cards.take(HOME_PREVIEW_CARD_LIMIT))
        val savedCollection = LibraryCategory.entries.any { it.sectionId == section.id }
        if (section.id == LibraryCategory.AUTHORS.sectionId || section.id == LibraryCategory.BOOKS.sectionId) null
        else if (savedCollection) preview.takeIf { it.cards.isNotEmpty() } else preview
    }

private fun HomeData.librarySection(
    category: LibraryCategory,
    context: Context
): HomeSection {
    val feedSection = sections.firstOrNull { it.sessionId == category.sectionId }
    if (feedSection != null) return feedSection.toUi(context)

    val cards = when (category) {
        LibraryCategory.AUTHORS -> accountFavoriteAuthors.map { author ->
            HomeCard(
                author.id,
                author.name?.takeIf(String::isNotBlank)
                    ?: author.names.values.firstOrNull(String::isNotBlank)
                    ?: author.id,
                "",
                null,
                null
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
                null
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

private fun playlistSection(
    context: Context,
    id: String,
    @StringRes title: Int,
    items: List<PlaylistEntity>
): HomeSection? {
    if (items.isEmpty()) return null
    return HomeSection(
        id = id,
        title = context.getString(title),
        source = PlaybackSource.HOME,
        style = CardStyle.SQUARE,
        cards = items.map { HomeCard(it.localId, it.name, "", it.thumbnail, ContentType.PLAYLIST) }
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
                    it.id, it.displayTitle(), names(it.artists), cardArtwork(it.meta, CardStyle.SQUARE),
                    ContentType.SONG, it.artists, it.meta?.ncp
                )
            }
        }
        is HomeFeedSection.Videos -> {
            style = CardStyle.WIDE
            cards = items.map { videoCard(it, ContentType.VIDEO, CardStyle.WIDE) }
        }
        is HomeFeedSection.Artists -> {
            style = CardStyle.CIRCLE
            cards = items.map { HomeCard(it.id, it.displayTitle(), "", it.thumb, ContentType.ARTIST) }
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
                    null,
                    null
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
                    null
                )
            }
        }
        is HomeFeedSection.Albums -> {
            style = CardStyle.SQUARE
            cards = items.map {
                HomeCard(it.id, it.displayTitle(), "", cardArtwork(it.meta, CardStyle.SQUARE), ContentType.ALBUM)
            }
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
    (meta["tmb"] as? String)?.takeIf(String::isNotBlank)?.let(ImageResolver::thumb)

private fun videoCard(video: Video, type: ContentType, style: CardStyle) = HomeCard(
    video.id, video.displayTitle(), names(video.artists), cardArtwork(video.meta, style),
    type, video.artists, video.meta?.ncp
)

/**
 * Select card artwork from the actual image ratio chosen by the section.
 * Keep this separate from Video.thumb/heroBackground so detail and player
 * artwork rules remain unchanged.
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

private fun names(artists: List<Artist>): String =
    artists.joinToString(" - ") { it.displayTitle() }

/** Core section titles are English; translate the known ones. */
@StringRes
private fun sectionTitle(id: String): Int? = when (id) {
    "home_history_songs" -> ir.scorika.core.R.string.Recently_played
    "home_history_videos" -> ir.scorika.core.R.string.Recently_played_videos
    "home_song" -> ir.scorika.core.R.string.Top_songs
    "home_latest_songs" -> ir.scorika.core.R.string.Latest_songs
    "home_videos" -> ir.scorika.core.R.string.Videos
    "home_artist" -> ir.scorika.core.R.string.Artists
    "home_author" -> R.string.home_authors_title
    "home_book" -> R.string.home_books_title
    "home_latest_albums" -> ir.scorika.core.R.string.Latest_albums
    "home_favorite_songs" -> ir.scorika.core.R.string.Favorite_songs
    "home_favorite_artists" -> ir.scorika.core.R.string.Favorite_artists
    "home_favorite_videos" -> ir.scorika.core.R.string.Favorite_videos
    "home_favorite_albums" -> ir.scorika.core.R.string.Favorite_albums
    else -> null
}

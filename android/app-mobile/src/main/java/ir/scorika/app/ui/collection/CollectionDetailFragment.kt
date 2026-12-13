package ir.scorika.app.ui.collection

import android.os.Bundle
import android.content.res.Configuration
import android.view.View
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.view.Gravity
import android.graphics.drawable.LayerDrawable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ImageSpan
import androidx.core.os.ConfigurationCompat
import androidx.core.view.doOnLayout
import androidx.core.widget.NestedScrollView
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterInside
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import ir.scorika.app.R
import ir.scorika.app.MainActivity
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import ir.scorika.app.databinding.FragmentCollectionDetailBinding
import ir.scorika.app.ui.home.CardStyle
import ir.scorika.app.ui.home.CardAdapter
import ir.scorika.app.ui.home.CardMetrics
import ir.scorika.app.ui.home.HomeCard
import ir.scorika.app.ui.home.HomeSection
import ir.scorika.app.ui.home.DetailPlaybackQueue
import ir.scorika.app.ui.home.DetailPlaybackQueueStore
import ir.scorika.app.ui.home.MediaListAdapter
import ir.scorika.app.ui.player.ArtworkAtmosphere
import ir.scorika.app.ui.player.LyricsTypography
import ir.scorika.app.ui.MoreSheetDialogFragment
import ir.scorika.app.ui.player.PlaybackStarter
import ir.scorika.tv.util.formatCompactCount
import ir.scorika.tv.util.ImageResolver
import ir.scorika.tv.data.album.AlbumRepository
import ir.scorika.tv.data.book.BookRepository
import ir.scorika.tv.data.author.AuthorRepository
import ir.scorika.tv.data.artist.ArtistRepository
import ir.scorika.tv.data.local.ContentType
import ir.scorika.tv.data.local.AccountContentType
import ir.scorika.tv.data.favorite.AccountFavoriteManager
import ir.scorika.tv.lyrics.LyricsEngine
import ir.scorika.tv.lyrics.LyricsParser
import ir.scorika.tv.lyrics.LyricsScope
import ir.scorika.tv.data.playlist.PlaylistMedia
import ir.scorika.tv.data.playlist.PlaylistRepository
import ir.scorika.tv.data.video.VideoRepository
import ir.scorika.tv.data.song.SongRepository
import ir.scorika.tv.domain.artist.Artist
import ir.scorika.tv.favorite.FavoriteManager
import ir.scorika.tv.network.ApiClient
import ir.scorika.tv.playback.PlaybackItem
import ir.scorika.tv.playback.PlaybackSource
import ir.scorika.tv.util.displayTitle
import ir.scorika.tv.util.formatDisplayDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import java.text.NumberFormat
import java.text.Normalizer
import java.util.Locale

/** Shared detail surface for Scorika Books and Authors. */
class CollectionDetailFragment : Fragment(R.layout.fragment_collection_detail) {

    private var _binding: FragmentCollectionDetailBinding? = null
    private val binding get() = _binding!!
    private var section: HomeSection? = null
    private var collectionFavoriteId: Long? = null
    private var collectionFavoriteType: ContentType? = null
    private var collectionAccountFavoriteType: AccountContentType? = null
    private var bookmarked = false
    private var collectionTitleText = ""
    private var collectionArtworkUrl: String? = null
    private var collectionArtworkIsBook = false
    private var collectionArtists: List<Artist> = emptyList()
    private var artistsSection: HomeSection? = null
    private var artistCardsAreAuthors = false
    private var artistsPortraitWidth = -1
    private var artistsLandscapeWidth = -1
    private var artistsPortraitLayoutListener: View.OnLayoutChangeListener? = null
    private var artistsLandscapeLayoutListener: View.OnLayoutChangeListener? = null
    private var collectionType: ContentType? = null
    private var detailLyricsBody: String? = null
    private val lyricsEngine = LyricsEngine()
    private var detailPlaybackQueueToken: String? = null
    private var detailPlaybackQueue: DetailPlaybackQueue? = null
    private var contentLoaded = false
    private var allBookCards: List<HomeCard> = emptyList()
    private var allSongCards: List<HomeCard> = emptyList()
    private var bookSearchQuery = ""
    private var songSearchQuery = ""
    private var syncingSearchInputs = false
    private var showTrackSectionTitle = true
    private var booksAdapterPortrait: MediaListAdapter? = null
    private var booksAdapterLandscape: MediaListAdapter? = null
    private var tracksAdapterPortrait: MediaListAdapter? = null
    private var tracksAdapterLandscape: MediaListAdapter? = null
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCollectionDetailBinding.bind(view)

        binding.toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }
        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_more) {
                showCollectionMore()
                true
            } else {
                false
            }
        }
        binding.books.layoutManager = LinearLayoutManager(requireContext())
        binding.books.isNestedScrollingEnabled = false
        binding.booksLand.layoutManager = LinearLayoutManager(requireContext())
        binding.booksLand.isNestedScrollingEnabled = false
        binding.tracks.layoutManager = LinearLayoutManager(requireContext())
        binding.tracks.isNestedScrollingEnabled = false
        binding.tracksLand.layoutManager = LinearLayoutManager(requireContext())
        binding.tracksLand.isNestedScrollingEnabled = false
        bindSearchInputs()

        binding.landBack.setOnClickListener { parentFragmentManager.popBackStack() }
        binding.landMore.setOnClickListener { showCollectionMore() }
        binding.bookmark.setOnClickListener { toggleBookmark() }
        binding.bookmarkLand.setOnClickListener { toggleBookmark() }
        binding.detailLyrics.setOnClickListener { openLyricsDetail() }
        binding.detailLyricsLand.setOnClickListener { openLyricsDetail() }

        applyOrientationLayout(resources.configuration.orientation)
        loadCollection()
    }

    private fun openLyricsDetail() {
        val body = detailLyricsBody ?: return
        (activity as? ir.scorika.app.MainActivity)?.openStaticLyrics(collectionTitleText, body)
    }

    fun onHostConfigurationChanged(newConfig: Configuration) {
        if (_binding != null) applyOrientationLayout(newConfig.orientation)
    }

    private fun applyOrientationLayout(orientation: Int) {
        val landscapeDetail = orientation == Configuration.ORIENTATION_LANDSCAPE
        binding.content.isVisible = contentLoaded && !landscapeDetail
        binding.landscapeRoot.isVisible = contentLoaded && landscapeDetail
        binding.toolbar.isVisible = !landscapeDetail

        if (landscapeDetail) {
            // The landscape root may have been GONE before rotation, so a plain
            // post() can run while its parent still has a 0x0 size and lock the
            // artwork view to 1x1. Wait until the container has been measured.
            val artwork = binding.collectionArtworkLand
            val container = artwork.parent as? View ?: return
            container.doOnLayout { laidOutContainer ->
                val availableWidth = laidOutContainer.width -
                    laidOutContainer.paddingLeft - laidOutContainer.paddingRight
                val availableHeight = laidOutContainer.height -
                    laidOutContainer.paddingTop - laidOutContainer.paddingBottom
                val side = minOf(availableWidth, availableHeight)
                if (side <= 0) return@doOnLayout
                val artworkWidth = if (collectionArtworkIsBook) side * 3 / 4 else side
                val params = artwork.layoutParams as? android.widget.FrameLayout.LayoutParams
                    ?: return@doOnLayout
                if (params.width != artworkWidth || params.height != side) {
                    params.width = artworkWidth
                    params.height = side
                    params.gravity = Gravity.CENTER
                    artwork.layoutParams = params
                }
            }
        }

        // Bind only the RecyclerView belonging to the currently visible layout.
        // The other orientation's root is GONE and therefore may never receive
        // a layout pass while this screen is open.
        if (contentLoaded && artistsSection != null) {
            bindVisibleArtistsRecycler(landscapeDetail)
        }
    }

    private fun refreshContentVisibility() {
        contentLoaded = true
        binding.loading.isVisible = false
        binding.error.isVisible = false
        applyOrientationLayout(resources.configuration.orientation)
    }

    private fun loadCollection() {
        val id = requireArguments().getString(ARG_ID).orEmpty()
        val kind = requireArguments().getString(ARG_KIND).orEmpty()
        detailPlaybackQueueToken = requireArguments().getString(ARG_QUEUE_TOKEN)
        detailPlaybackQueue = DetailPlaybackQueueStore.get(detailPlaybackQueueToken)
        if (id.isBlank()) {
            showError()
            return
        }

        contentLoaded = false
        viewLifecycleOwner.lifecycleScope.launch {
            binding.loading.isVisible = true
            binding.content.isVisible = false
            binding.landscapeRoot.isVisible = false
            binding.error.isVisible = false
            applyOrientationLayout(resources.configuration.orientation)
            try {
                when (kind) {
                    KIND_ALBUM -> loadAlbum(id)
                    KIND_BOOK -> loadBook(id)
                    KIND_AUTHOR -> loadAuthor(id)
                    KIND_PLAYLIST -> loadPlaylist(id)
                    KIND_SONG -> loadSong(id)
                    else -> showError()
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                android.util.Log.e("CollectionDetail", "Failed to load $kind id=$id", error)
                showError()
            }
        }
    }

    /**
     * Scorika's canonical collection detail. Unlike legacy Album, Book is not
     * a playback ContentType; its tracks are Songs and its authors are metadata.
     */
    private suspend fun loadBook(id: String) {
        val book = BookRepository().getBook(id)
        val songs = SongRepository().getByIds(book.songIds)
        val authors = AuthorRepository().getByIds(book.authorIds)
        val authorNames = authors.joinToString(" · ") { author ->
            author.name?.takeIf { it.isNotBlank() }
                ?: author.names.values.firstOrNull { it.isNotBlank() }
                ?: author.id
        }

        collectionArtists = emptyList()
        bindAuthorsSection(authors)
        collectionType = null
        collectionFavoriteId = null
        collectionFavoriteType = null
        collectionAccountFavoriteType = null
        bookmarked = false

        val title = book.name?.takeIf { it.isNotBlank() }
            ?: book.names.values.firstOrNull { it.isNotBlank() }
            ?: getString(R.string.collection_book_title)

        val duration = (book.meta["dur"] as? Number)?.toLong()
        val playCount = (book.meta["ncp"] as? Number)?.toLong()
        val description = (book.meta["des"] as? String)

        bindHeader(
            title = title,
            subtitle = authorNames,
            artwork = ImageResolver.book(book.meta),
            audioCount = songs.size,
            durationSeconds = duration,
            playCount = playCount,
            artworkPlaceholder = ir.scorika.core.R.drawable.bg_placeholder_book,
            artworkFitCenter = true
        )
        bindAbout(description = description)
        bindAccountBookmark(book.id.toLongOrNull(), AccountContentType.BOOK)

        val cards = songs.map { song ->
            HomeCard(
                id = song.id,
                title = song.displayTitle(),
                subtitle = song.artists.joinToString(" · ") { it.displayTitle() },
                image = song.thumb,
                contentType = ContentType.SONG,
                artists = song.artists,
                playCount = song.meta?.ncp,
                searchText = song.names.values.joinToString(" ")
            )
        }
        binding.tracksTitle.text = getString(ir.scorika.core.R.string.Songs)
        binding.tracksTitleLand.text = getString(ir.scorika.core.R.string.Songs)
        bindTracks(
            HomeSection(
                id = "book_$id",
                title = title,
                source = PlaybackSource.ALBUM,
                style = CardStyle.SQUARE,
                cards = cards
            )
        )
    }

    private suspend fun loadAuthor(id: String) {
        val author = AuthorRepository().getAuthor(id)
        val books = BookRepository().getByIds(author.bookIds)
        // A Book's authors do not automatically become the authors of its Songs.
        // Filter by each Song's own song2author relation, including when Author IDs are cached.
        val songs = SongRepository().getByIds(author.songIds)
            .filter { author.id in it.authorIds }
        val title = author.name?.takeIf { it.isNotBlank() }
            ?: author.names.values.firstOrNull { it.isNotBlank() }
            ?: author.id

        collectionArtists = emptyList()
        artistsSection = null
        artistCardsAreAuthors = false
        collectionType = null
        bindHeader(
            title = title,
            subtitle = "",
            artwork = ImageResolver.author(author.meta),
            audioCount = 0,
            showCount = false,
            artworkPlaceholder = ir.scorika.core.R.drawable.bg_placeholder_artist
        )
        bindAbout()
        bindAccountBookmark(author.id.toLongOrNull(), AccountContentType.AUTHOR)

        val bookCards = books.map { book ->
            val bookTitle = book.name?.takeIf { it.isNotBlank() }
                ?: book.names.values.firstOrNull { it.isNotBlank() }
                ?: book.id
            HomeCard(
                id = book.id,
                title = bookTitle,
                subtitle = "",
                image = ImageResolver.book(book.meta),
                contentType = null,
                searchText = book.names.values.joinToString(" ")
            )
        }
        val songCards = songs.map { song ->
            HomeCard(
                id = song.id,
                title = song.displayTitle(),
                subtitle = song.artists.joinToString(" · ") { it.displayTitle() },
                image = song.thumb,
                contentType = ContentType.SONG,
                artists = song.artists,
                playCount = song.meta?.ncp,
                searchText = song.names.values.joinToString(" ")
            )
        }
        bindAuthorLists(id, bookCards, songCards)
    }

    private fun bindAuthorLists(id: String, bookCards: List<HomeCard>, songCards: List<HomeCard>) {
        resetSearchQueries()
        val bookSection = HomeSection(
            id = "author_books_$id",
            title = getString(ir.scorika.core.R.string.Books),
            source = PlaybackSource.ARTIST,
            style = CardStyle.BOOK,
            cards = bookCards
        )
        val songSection = HomeSection(
            id = "author_songs_$id",
            title = getString(ir.scorika.core.R.string.Songs),
            source = PlaybackSource.ARTIST,
            style = CardStyle.SQUARE,
            cards = songCards
        )

        allBookCards = bookCards
        allSongCards = songCards
        showTrackSectionTitle = true
        binding.booksTitle.text = bookSection.title
        binding.booksTitleLand.text = bookSection.title
        binding.tracksTitle.text = songSection.title
        binding.tracksTitleLand.text = songSection.title

        booksAdapterPortrait = bookCards.takeIf { it.isNotEmpty() }?.let { createTracksAdapter(bookSection) }
        booksAdapterLandscape = bookCards.takeIf { it.isNotEmpty() }?.let { createTracksAdapter(bookSection) }
        tracksAdapterPortrait = songCards.takeIf { it.isNotEmpty() }?.let { createTracksAdapter(songSection) }
        tracksAdapterLandscape = songCards.takeIf { it.isNotEmpty() }?.let { createTracksAdapter(songSection) }

        binding.books.adapter = booksAdapterPortrait
        binding.booksLand.adapter = booksAdapterLandscape
        binding.tracks.adapter = tracksAdapterPortrait
        binding.tracksLand.adapter = tracksAdapterLandscape

        val hasBooks = bookCards.isNotEmpty()
        val hasSongs = songCards.isNotEmpty()
        binding.booksTitle.isVisible = hasBooks
        binding.booksTitleLand.isVisible = hasBooks
        binding.tracksTitle.isVisible = hasSongs
        binding.tracksTitleLand.isVisible = hasSongs

        val sectionGap = if (hasBooks && hasSongs) (24 * resources.displayMetrics.density).toInt() else 0
        (binding.tracksTitle.layoutParams as android.view.ViewGroup.MarginLayoutParams).also {
            it.topMargin = sectionGap
        }.let { binding.tracksTitle.layoutParams = it }
        (binding.tracksTitleLand.layoutParams as android.view.ViewGroup.MarginLayoutParams).also {
            it.topMargin = sectionGap
        }.let { binding.tracksTitleLand.layoutParams = it }

        applyBookFilter()
        applySongFilter()
        refreshContentVisibility()
    }

    private suspend fun loadAlbum(id: String) {
        val album = AlbumRepository().getAlbum(id)
        val songs = SongRepository().getByIds(album.songs)
        val artists = ArtistRepository().getByIds(album.artists)
        val artistNames = artists.joinToString(" · ") { it.displayTitle() }
        collectionArtists = (artists + songs.flatMap { it.artists }).distinctBy { it.id }
        collectionType = ContentType.ALBUM
        bindArtistsSection(collectionArtists)

        bindHeader(
            title = album.displayTitle(),
            subtitle = artistNames,
            artwork = album.thumb,
            audioCount = songs.size,
            durationSeconds = album.meta?.dur,
            playCount = album.meta?.ncp
        )
        bindBookmark(album.id.toLongOrNull(), ContentType.ALBUM)
        bindAbout(
            releaseDate = album.meta?.rls,
            genres = album.meta?.genres.orEmpty().mapNotNull { it.name?.trim()?.takeIf(String::isNotEmpty) },
            description = album.meta?.des
        )

        val cards = songs.map { song ->
            HomeCard(
                id = song.id,
                title = song.displayTitle(),
                subtitle = song.artists.joinToString(" · ") { it.displayTitle() },
                image = song.thumb,
                contentType = ContentType.SONG,
                artists = song.artists,
                playCount = song.meta?.ncp
            )
        }
        bindTracks(
            HomeSection(
                id = "album_$id",
                title = album.displayTitle(),
                source = PlaybackSource.ALBUM,
                style = CardStyle.SQUARE,
                cards = cards
            )
        )
    }

    private suspend fun loadSong(id: String) {
        SongRepository().observeForDetail(id).collect { item ->
            bindSingleMedia(
                item.id, item.displayTitle(), item.artists, item.thumb, ContentType.SONG,
                item.meta?.ncp, item.meta?.dur, item.meta?.rls,
                item.meta?.genres.orEmpty().mapNotNull { it.name?.trim()?.takeIf(String::isNotEmpty) },
                item.meta?.des, LyricsParser.selectEntry(item.lyrics, "fa")?.body
            )
        }
    }

    private suspend fun bindSingleMedia(
        id: String, title: String, artists: List<Artist>, artwork: String?, type: ContentType,
        playCount: Long?, durationSeconds: Long?, releaseDate: String?,
        genres: List<String>, description: String?, lyricsBody: String?
    ) {
        val subtitle = artists.joinToString(" · ") { it.displayTitle() }
        collectionArtists = artists.distinctBy { it.id }
        collectionType = type
        bindArtistsSection(collectionArtists)
        bindHeader(
            title, subtitle, artwork, audioCount = 0,
            durationSeconds = durationSeconds, showCount = false, playCount = playCount
        )
        bindBookmark(id.toLongOrNull(), type)
        detailLyricsBody = lyricsBody?.takeIf { it.isNotBlank() }
        bindLyricsPreview()
        bindAbout(releaseDate = releaseDate, genres = genres, description = description)
        section = HomeSection(
            id = "${type.name.lowercase()}_$id", title = title, source = PlaybackSource.HOME,
            style = CardStyle.SQUARE,
            cards = listOf(HomeCard(id, title, subtitle, artwork, type, artists, playCount))
        )
        binding.booksTitle.isVisible = false
        binding.booksTitleLand.isVisible = false
        binding.books.isVisible = false
        binding.booksLand.isVisible = false
        binding.tracksTitle.isVisible = false
        binding.tracksTitleLand.isVisible = false
        binding.tracks.isVisible = false
        binding.tracksLand.isVisible = false
        refreshContentVisibility()
    }


    private suspend fun loadPlaylist(id: String) {
        val repository = PlaylistRepository(requireContext())
        val playlist = repository.getPlaylist(id)
            ?: repository.getFavoritePlaylists(listOf(id.removePrefix("remote_"))).firstOrNull()
            ?: error("Playlist not found")

        val mediaItems = repository.getPlaylistContent(playlist.localId)
        val playlistItems = mediaItems.mapNotNull { media ->
            when (media) {
                is PlaylistMedia.SongItem -> {
                    val song = media.value
                    HomeCard(
                        id = song.id,
                        title = song.displayTitle(),
                        subtitle = song.artists.joinToString(" · ") { it.displayTitle() },
                        image = song.thumb,
                        contentType = ContentType.SONG,
                        artists = song.artists,
                        playCount = song.meta?.ncp
                    )
                }
                is PlaylistMedia.VideoItem -> {
                    val video = media.value
                    HomeCard(
                        id = video.id,
                        title = video.displayTitle(),
                        subtitle = video.artists.joinToString(" · ") { it.displayTitle() },
                        image = video.thumb,
                        contentType = ContentType.VIDEO,
                        artists = video.artists
                    )
                }
            }
        }
        val audioCount = playlistItems.count { it.contentType == ContentType.SONG }
        val videoCount = playlistItems.count { it.contentType == ContentType.VIDEO }

        collectionArtists = playlistItems
            .flatMap { it.artists }
            .distinctBy { it.id }
        collectionType = ContentType.PLAYLIST
        bindArtistsSection(collectionArtists)
        bindHeader(
            title = playlist.name,
            subtitle = "",
            artwork = playlist.thumbnail,
            audioCount = audioCount,
            videoCount = videoCount
        )
        val favoriteId = playlist.remoteId?.toLongOrNull()
            ?: playlist.localId.removePrefix("remote_").toLongOrNull()
        bindBookmark(favoriteId, ContentType.PLAYLIST)
        // Render the collection and its artist row before making the optional
        // network request for the playlist description.
        bindAbout()
        bindTracks(
            HomeSection(
                id = "playlist_${playlist.localId}",
                title = playlist.name,
                source = PlaybackSource.PLAYLIST,
                style = CardStyle.SQUARE,
                cards = playlistItems
            )
        )

        val playlistDescription = playlist.remoteId?.let { remoteId ->
            runCatching { ApiClient.api.getPlaylist(remoteId).playlist?.meta?.des }.getOrNull()
        }
        if (_binding != null) bindAbout(description = playlistDescription)
    }

    private fun bindHeader(
        title: String,
        subtitle: String,
        artwork: String?,
        audioCount: Int,
        videoCount: Int = 0,
        durationSeconds: Long? = null,
        metaLabel: String? = null,
        showCount: Boolean = true,
        playCount: Long? = null,
        artworkPlaceholder: Int? = null,
        artworkFitCenter: Boolean = false
    ) {
        collectionArtworkIsBook = artworkFitCenter
        collectionTitleText = title
        collectionArtworkUrl = artwork
        binding.collectionTitle.text = title
        binding.collectionTitleLand.text = title
        binding.collectionSubtitle.text = subtitle
        binding.collectionSubtitleLand.text = subtitle
        binding.collectionSubtitle.isVisible = subtitle.isNotBlank()
        binding.collectionSubtitleLand.isVisible = subtitle.isNotBlank()
        binding.toolbar.title = title
        val countText = SpannableStringBuilder()
        val numberFormat = NumberFormat.getIntegerInstance()
        fun appendIcon(iconRes: Int, sizeDp: Int = 14) {
            val drawable = requireNotNull(requireContext().getDrawable(iconRes)).mutate()
            val iconSize = (sizeDp * resources.displayMetrics.density).toInt()
            drawable.setBounds(0, 0, iconSize, iconSize)
            drawable.setTint(0xFF99FFFFFF.toInt())
            val start = countText.length
            countText.append(" ")
            countText.setSpan(
                VerticallyCenteredImageSpan(drawable),
                start,
                countText.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        fun appendSeparator() {
            if (countText.isNotEmpty()) countText.append("   ")
        }
        fun appendCount(count: Int, iconRes: Int) {
            if (count <= 0) return
            appendSeparator()
            countText.append(numberFormat.format(count))
            appendIcon(iconRes)
        }
        if (showCount) {
            appendCount(audioCount, ir.scorika.core.R.drawable.ic_song)
            appendCount(videoCount, ir.scorika.core.R.drawable.ic_video)
        }
        durationSeconds?.takeIf { it > 0L }?.let { duration ->
            appendSeparator()
            appendIcon(R.drawable.ic_time, sizeDp = 24)
            countText.append(" ")
            countText.append(formatCollectionDuration(duration))
        }
        formatCompactCount(playCount)?.let { formattedCount ->
            appendSeparator()
            appendIcon(R.drawable.ic_play, sizeDp = 24)
            countText.append(" ")
            countText.append(formattedCount)
        }
        metaLabel?.trim()?.takeIf { it.isNotEmpty() }?.let { label ->
            appendSeparator()
            countText.append(label)
        }
        binding.collectionMeta.text = countText
        binding.collectionMetaLand.text = SpannableStringBuilder(countText)
        binding.collectionMeta.isVisible = countText.isNotEmpty()
        binding.collectionMetaLand.isVisible = countText.isNotEmpty()
        val placeholderRes = artworkPlaceholder ?: when (collectionType) {
            ContentType.ALBUM -> ir.scorika.core.R.drawable.bg_placeholder_album
            ContentType.PLAYLIST -> ir.scorika.core.R.drawable.bg_placeholder_playlist
            ContentType.ARTIST -> ir.scorika.core.R.drawable.bg_placeholder_artist
            ContentType.VIDEO -> ir.scorika.core.R.drawable.bg_placeholder_video
            ContentType.SONG, null -> ir.scorika.core.R.drawable.bg_placeholder_song
        }
        fun newArtworkPlaceholder(): LayerDrawable {
            val drawable = requireNotNull(
                requireContext().getDrawable(placeholderRes)
            ).mutate() as LayerDrawable
            if (drawable.numberOfLayers > 1) {
                drawable.getDrawable(1).mutate().setTint(0xFF9697A1.toInt())
            }
            return drawable
        }

        // Each ImageView must own its own drawable instance. A Drawable has a
        // single callback, so sharing one placeholder between both views can
        // prevent the icon from being drawn in one of the orientations.
        binding.collectionArtwork.background = newArtworkPlaceholder()
        binding.collectionArtworkLand.background = newArtworkPlaceholder()

        // Book covers are portrait artwork (3:4), not square thumbnails. Keep
        // their complete image visible instead of cropping the cover edges.
        val artworkSize = (260 * resources.displayMetrics.density).toInt()
        val artworkHeight = if (artworkFitCenter) artworkSize * 4 / 3 else artworkSize
        binding.collectionArtwork.layoutParams = binding.collectionArtwork.layoutParams.apply {
            width = artworkSize
            height = artworkHeight
        }

        val artworkUrl = artwork?.takeIf { it.isNotBlank() }
        val artworkCornerRadius = (8 * resources.displayMetrics.density).toInt()
        Glide.with(binding.collectionArtwork)
            .load(artworkUrl)
            .apply { if (artworkFitCenter) fitCenter() else centerCrop() }
            .into(binding.collectionArtwork)
        Glide.with(binding.collectionArtworkLand)
            .load(artworkUrl)
            .apply {
                if (artworkFitCenter) {
                    fitCenter().transform(RoundedCorners(artworkCornerRadius))
                } else {
                    transform(CenterCrop(), RoundedCorners(artworkCornerRadius))
                }
            }
            .into(binding.collectionArtworkLand)

        // Match the player: derive the whole screen's color atmosphere from its thumbnail.
        ArtworkAtmosphere.apply(requireView(), artwork)
    }

    private fun bindLyricsPreview() {
        // Same engine as the player and the full lyrics page (CARD scope hides intro lines).
        lyricsEngine.load(detailLyricsBody)
        val lines = lyricsEngine.frame(
            positionMs = 0L,
            preferences = LyricsEngine.defaultPreferences(LyricsScope.CARD),
            scope = LyricsScope.CARD
        ).lines.take(10)
        val text = lines.joinToString("\n") { it.text }
        binding.detailLyrics.text = text
        binding.detailLyricsLand.text = text
        val lyricsTypeface = LyricsTypography.forText(requireContext(), text)
        binding.detailLyrics.typeface = lyricsTypeface
        binding.detailLyricsLand.typeface = lyricsTypeface
        binding.detailLyricsSection.isVisible = text.isNotBlank()
        binding.detailLyricsSectionLand.isVisible = text.isNotBlank()
    }

    /**
     * Reuses Home's circular artist cards and sizing so Collection looks and
     * behaves exactly like the Artists row on Home.
     */
    private fun clearPendingArtistLayoutListeners() {
        _binding?.artistsCards?.let { recycler ->
            artistsPortraitLayoutListener?.let(recycler::removeOnLayoutChangeListener)
        }
        _binding?.artistsCardsLand?.let { recycler ->
            artistsLandscapeLayoutListener?.let(recycler::removeOnLayoutChangeListener)
        }
        artistsPortraitLayoutListener = null
        artistsLandscapeLayoutListener = null
    }

    /**
     * Reuses Home's circular artist cards and sizing so Collection looks and
     * behaves exactly like the Artists row on Home.
     */
    private fun bindArtistsSection(artists: List<Artist>) {
        clearPendingArtistLayoutListeners()
        val uniqueArtists = artists.distinctBy { it.id }
        val visible = uniqueArtists.isNotEmpty()
        binding.artistsSection.isVisible = visible
        binding.artistsSectionLand.isVisible = visible

        if (!visible) {
            artistsSection = null
            artistsPortraitWidth = -1
            artistsLandscapeWidth = -1
            binding.artistsCards.adapter = null
            binding.artistsCardsLand.adapter = null
            return
        }

        artistsSection = CollectionArtistsBinder.createSection(
            context = requireContext(),
            artists = uniqueArtists
        )
        artistsPortraitWidth = -1
        artistsLandscapeWidth = -1
        binding.artistsCards.adapter = null
        binding.artistsCardsLand.adapter = null
    }

    /** Uses the existing circular collection-person row for Scorika Authors. */
    private fun bindAuthorsSection(authors: List<ir.scorika.tv.domain.author.Author>) {
        clearPendingArtistLayoutListeners()
        artistCardsAreAuthors = true
        binding.artistsTitle.text = getString(R.string.collection_authors_title)
        binding.artistsTitleLand.text = getString(R.string.collection_authors_title)
        val cards = authors.distinctBy { it.id }.map { author ->
            HomeCard(
                id = author.id,
                title = author.name?.takeIf { it.isNotBlank() }
                    ?: author.names.values.firstOrNull { it.isNotBlank() }
                    ?: author.id,
                subtitle = "",
                image = null,
                contentType = null
            )
        }
        val visible = cards.isNotEmpty()
        binding.artistsSection.isVisible = visible
        binding.artistsSectionLand.isVisible = visible
        artistsSection = if (visible) HomeSection(
            id = "book_authors",
            title = getString(R.string.collection_authors_title),
            source = PlaybackSource.HOME,
            style = CardStyle.CIRCLE,
            cards = cards
        ) else null
        artistsPortraitWidth = -1
        artistsLandscapeWidth = -1
        binding.artistsCards.adapter = null
        binding.artistsCardsLand.adapter = null
    }

    /**
     * Attach the Home-style artist adapter immediately. If this layout has not
     * been measured yet, use the screen width as a temporary estimate and
     * correct the card width when the RecyclerView receives its real bounds.
     */
    private fun bindVisibleArtistsRecycler(landscape: Boolean) {
        val artistSection = artistsSection ?: return
        val recycler = if (landscape) binding.artistsCardsLand else binding.artistsCards
        val inactiveRecycler = if (landscape) binding.artistsCards else binding.artistsCardsLand

        // Only the active orientation keeps a resize listener.
        clearPendingArtistLayoutListeners()
        inactiveRecycler.adapter = null

        recycler.layoutManager = recycler.layoutManager ?: LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )

        fun updateAdapter(availableWidth: Int) {
            if (_binding == null || !contentLoaded || artistsSection !== artistSection) return
            val currentlyLandscape =
                resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            if (currentlyLandscape != landscape || availableWidth <= 0) return

            val cardWidth = (
                availableWidth / CardMetrics.visibleCards(resources.configuration, CardStyle.CIRCLE)
            ).toInt().coerceAtLeast(1)
            val previousWidth = if (landscape) artistsLandscapeWidth else artistsPortraitWidth
            if (recycler.adapter != null && previousWidth == cardWidth) return

            recycler.adapter = CardAdapter(
                section = artistSection,
                cardWidth = cardWidth,
                onClick = { _, index ->
                    artistSection.cards.getOrNull(index)?.let { card ->
                        val host = activity as? ir.scorika.app.MainActivity
                        if (artistCardsAreAuthors) host?.openAuthor(card.id)
                        else host?.openArtist(card.id)
                    }
                }
            )
            if (landscape) artistsLandscapeWidth = cardWidth
            else artistsPortraitWidth = cardWidth
        }

        val horizontalPadding = recycler.paddingLeft + recycler.paddingRight

        // In landscape the artist row belongs to the details column's
        // NestedScrollView, not to the full screen (the first column is artwork).
        var detailsScroll: NestedScrollView? = null
        var ancestor: android.view.ViewParent? = recycler.parent
        while (ancestor != null) {
            if (ancestor is NestedScrollView) {
                detailsScroll = ancestor
                break
            }
            ancestor = ancestor.parent
        }

        val measuredWidth = recycler.width - horizontalPadding
        val detailsColumnWidth = detailsScroll?.let { scroll ->
            (scroll.width - scroll.paddingLeft - scroll.paddingRight) - horizontalPadding
        } ?: 0

        val initialAvailableWidth = when {
            measuredWidth > 0 -> measuredWidth
            landscape && detailsColumnWidth > 0 -> detailsColumnWidth
            landscape -> {
                // Match the XML column weights (artwork 0.9 : details 1.45),
                // excluding the horizontal padding around the two-column row.
                val rootWidth = binding.landscapeRoot.width
                    .takeIf { it > 0 } ?: resources.displayMetrics.widthPixels
                val outerPadding = (24 * resources.displayMetrics.density).toInt()
                val rowWidth = (rootWidth - outerPadding).coerceAtLeast(1)
                val detailsWidth = (rowWidth * 1.45f / (0.9f + 1.45f)).toInt()
                val scrollPadding = detailsScroll?.let { it.paddingLeft + it.paddingRight }
                    ?: (12 * resources.displayMetrics.density).toInt()
                detailsWidth - scrollPadding - horizontalPadding
            }
            else -> resources.displayMetrics.widthPixels - horizontalPadding
        }
        updateAdapter(initialAvailableWidth)

        // The temporary width is corrected as soon as the active row is measured.
        lateinit var listener: View.OnLayoutChangeListener
        listener = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            if (_binding == null || !contentLoaded || artistsSection !== artistSection) {
                recycler.removeOnLayoutChangeListener(listener)
                if (landscape) artistsLandscapeLayoutListener = null
                else artistsPortraitLayoutListener = null
                return@OnLayoutChangeListener
            }

            val currentlyLandscape =
                resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            if (currentlyLandscape != landscape) {
                recycler.removeOnLayoutChangeListener(listener)
                if (landscape) artistsLandscapeLayoutListener = null
                else artistsPortraitLayoutListener = null
                return@OnLayoutChangeListener
            }

            val available = recycler.width - recycler.paddingLeft - recycler.paddingRight
            if (available > 0) updateAdapter(available)
        }

        if (landscape) artistsLandscapeLayoutListener = listener
        else artistsPortraitLayoutListener = listener
        recycler.addOnLayoutChangeListener(listener)
    }

    private fun bindAbout(
        releaseDate: String? = null,
        genres: List<String> = emptyList(),
        description: String? = null
    ) {
        val releaseRaw = releaseDate?.trim().orEmpty()
        val release = formatDisplayDate(releaseRaw, currentLocale())
        val genreText = genres.filter { it.isNotBlank() }.distinct().joinToString(" · ")
        val details = description
            ?.replace("\r\n", "\n")
            ?.replace("\r", "\n")
            ?.trim()
            .orEmpty()

        binding.aboutReleaseDate.text = release
        binding.aboutReleaseDateLand.text = release
        binding.aboutReleaseRow.isVisible = releaseRaw.isNotEmpty()
        binding.aboutReleaseRowLand.isVisible = releaseRaw.isNotEmpty()

        binding.aboutGenres.text = genreText
        binding.aboutGenresLand.text = genreText
        binding.aboutGenresRow.isVisible = genreText.isNotEmpty()
        binding.aboutGenresRowLand.isVisible = genreText.isNotEmpty()

        // TextView renders embedded newline characters as separate lines/paragraphs.
        binding.aboutDescription.text = details
        binding.aboutDescriptionLand.text = details
        binding.aboutDescriptionRow.isVisible = details.isNotEmpty()
        binding.aboutDescriptionRowLand.isVisible = details.isNotEmpty()

        val hasAbout = releaseRaw.isNotEmpty() || genreText.isNotEmpty() || details.isNotEmpty()
        binding.aboutSection.isVisible = hasAbout
        binding.aboutSectionLand.isVisible = hasAbout
    }

    private fun showCollectionMore() {
        val id = collectionFavoriteId?.toString()
            ?: requireArguments().getString(ARG_ID).orEmpty()
        val type = collectionType ?: return
        if (id.isBlank()) return

        MoreSheetDialogFragment.show(
            parentFragmentManager,
            PlaybackItem(
                id = id,
                title = collectionTitleText,
                artwork = collectionArtworkUrl,
                artists = collectionArtists,
                contentType = type
            ),
            originQueueToken = detailPlaybackQueueToken
        )
    }

    private suspend fun bindBookmark(id: Long?, type: ContentType) {
        collectionFavoriteId = id
        collectionFavoriteType = type
        collectionAccountFavoriteType = null
        binding.bookmark.isVisible = id != null
        binding.bookmarkLand.isVisible = id != null
        if (id == null) return

        bookmarked = FavoriteManager.isFavorite(id, type)
        updateBookmarkButton()
    }

    private suspend fun bindAccountBookmark(id: Long?, type: AccountContentType) {
        collectionFavoriteId = id
        collectionFavoriteType = null
        collectionAccountFavoriteType = type
        binding.bookmark.isVisible = id != null
        binding.bookmarkLand.isVisible = id != null
        if (id == null) return

        bookmarked = AccountFavoriteManager.isFavorite(id, type)
        updateBookmarkButton()
    }

    private fun toggleBookmark() {
        val id = collectionFavoriteId ?: return
        val accountType = collectionAccountFavoriteType
        val type = collectionFavoriteType
        if (accountType == null && type == null) return
        binding.bookmark.isEnabled = false
        binding.bookmarkLand.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                bookmarked = if (accountType != null) {
                    AccountFavoriteManager.toggle(requireContext(), id, accountType)
                } else {
                    FavoriteManager.toggle(id, requireNotNull(type))
                }
                updateBookmarkButton()
            } catch (error: Exception) {
                android.util.Log.e("CollectionDetail", "Failed to update bookmark", error)
            } finally {
                _binding?.bookmark?.isEnabled = true
                _binding?.bookmarkLand?.isEnabled = true
            }
        }
    }

    private fun updateBookmarkButton() {
        listOfNotNull(_binding?.bookmark, _binding?.bookmarkLand).forEach { button ->
            button.setText(
                if (bookmarked) R.string.collection_bookmarked
                else R.string.collection_bookmark
            )
            button.setIconResource(
                if (bookmarked) R.drawable.ic_bookmark
                else R.drawable.ic_bookmark_outline
            )
        }
    }

    private fun bindTracks(next: HomeSection, showTitle: Boolean = true) {
        resetSearchQueries()
        section = next
        allBookCards = emptyList()
        bookSearchQuery = ""
        syncingSearchInputs = true
        binding.booksSearchInput.setText("")
        binding.booksLandSearchInput.setText("")
        syncingSearchInputs = false
        booksAdapterPortrait = null
        booksAdapterLandscape = null
        binding.booksTitle.isVisible = false
        binding.booksTitleLand.isVisible = false
        binding.booksSearchBox.isVisible = false
        binding.booksLandSearchBox.isVisible = false
        binding.booksSearchEmpty.isVisible = false
        binding.booksSearchEmptyLand.isVisible = false
        binding.books.isVisible = false
        binding.booksLand.isVisible = false
        binding.books.adapter = null
        binding.booksLand.adapter = null

        allSongCards = next.cards
        showTrackSectionTitle = showTitle
        tracksAdapterPortrait = next.cards.takeIf { it.isNotEmpty() }?.let { createTracksAdapter(next) }
        tracksAdapterLandscape = next.cards.takeIf { it.isNotEmpty() }?.let { createTracksAdapter(next) }
        binding.tracks.adapter = tracksAdapterPortrait
        binding.tracksLand.adapter = tracksAdapterLandscape
        binding.tracksTitle.text = next.title
        binding.tracksTitleLand.text = next.title
        applySongFilter()
        refreshContentVisibility()
    }

    private fun resetSearchQueries() {
        bookSearchQuery = ""
        songSearchQuery = ""
        syncingSearchInputs = true
        binding.booksSearchInput.setText("")
        binding.booksLandSearchInput.setText("")
        binding.tracksSearchInput.setText("")
        binding.tracksLandSearchInput.setText("")
        syncingSearchInputs = false
    }

    private fun bindSearchInputs() {
        binding.booksSearchInput.doAfterTextChanged { onBookSearchChanged(it?.toString().orEmpty(), false) }
        binding.booksLandSearchInput.doAfterTextChanged { onBookSearchChanged(it?.toString().orEmpty(), true) }
        binding.tracksSearchInput.doAfterTextChanged { onSongSearchChanged(it?.toString().orEmpty(), false) }
        binding.tracksLandSearchInput.doAfterTextChanged { onSongSearchChanged(it?.toString().orEmpty(), true) }
    }

    private fun onBookSearchChanged(query: String, fromLandscape: Boolean) {
        if (syncingSearchInputs) return
        bookSearchQuery = query
        syncingSearchInputs = true
        val paired = if (fromLandscape) binding.booksSearchInput else binding.booksLandSearchInput
        if (paired.text?.toString() != query) paired.setText(query)
        syncingSearchInputs = false
        applyBookFilter()
    }

    private fun onSongSearchChanged(query: String, fromLandscape: Boolean) {
        if (syncingSearchInputs) return
        songSearchQuery = query
        syncingSearchInputs = true
        val paired = if (fromLandscape) binding.tracksSearchInput else binding.tracksLandSearchInput
        if (paired.text?.toString() != query) paired.setText(query)
        syncingSearchInputs = false
        applySongFilter()
    }

    private fun applyBookFilter() {
        val filtered = filterCards(allBookCards, bookSearchQuery)
        booksAdapterPortrait?.submitCards(filtered)
        booksAdapterLandscape?.submitCards(filtered)
        val hasBooks = allBookCards.isNotEmpty()
        val noMatches = hasBooks && filtered.isEmpty() && bookSearchQuery.isNotBlank()
        binding.booksSearchBox.isVisible = hasBooks
        binding.booksLandSearchBox.isVisible = hasBooks
        binding.books.isVisible = filtered.isNotEmpty()
        binding.booksLand.isVisible = filtered.isNotEmpty()
        binding.booksSearchEmpty.isVisible = noMatches
        binding.booksSearchEmptyLand.isVisible = noMatches
    }

    private fun applySongFilter() {
        val filtered = filterCards(allSongCards, songSearchQuery)
        tracksAdapterPortrait?.submitCards(filtered)
        tracksAdapterLandscape?.submitCards(filtered)
        val hasSongs = allSongCards.isNotEmpty()
        val noMatches = hasSongs && filtered.isEmpty() && songSearchQuery.isNotBlank()
        binding.tracksSearchBox.isVisible = hasSongs
        binding.tracksLandSearchBox.isVisible = hasSongs
        binding.tracksTitle.isVisible = showTrackSectionTitle && hasSongs
        binding.tracksTitleLand.isVisible = showTrackSectionTitle && hasSongs
        binding.tracks.isVisible = filtered.isNotEmpty()
        binding.tracksLand.isVisible = filtered.isNotEmpty()
        binding.tracksSearchEmpty.isVisible = noMatches
        binding.tracksSearchEmptyLand.isVisible = noMatches
    }

    private fun filterCards(cards: List<HomeCard>, query: String): List<HomeCard> {
        val tokens = normalizeFilterText(query).split(' ').filter(String::isNotBlank)
        if (tokens.isEmpty()) return cards
        return cards.filter { card ->
            val searchable = normalizeFilterText(
                listOf(card.title, card.subtitle, card.searchText, card.id).joinToString(" ")
            )
            tokens.all { searchable.contains(it) }
        }
    }

    private fun normalizeFilterText(value: String): String {
        val decomposed = Normalizer.normalize(value, Normalizer.Form.NFD)
        val withoutMarks = decomposed.filter { char ->
            val type = Character.getType(char)
            type != Character.NON_SPACING_MARK.toInt() &&
                type != Character.COMBINING_SPACING_MARK.toInt() &&
                type != Character.ENCLOSING_MARK.toInt() &&
                char !in '\u064B'..'\u065F' && char != '\u0640'
        }
        val normalized = buildString {
            withoutMarks.forEach { char ->
                append(
                    when (char) {
                        'ي', 'ى' -> 'ی'
                        'ك' -> 'ک'
                        in '۰'..'۹' -> ('0'.code + char.code - '۰'.code).toChar()
                        in '٠'..'٩' -> ('0'.code + char.code - '٠'.code).toChar()
                        else -> char
                    }
                )
            }
        }.lowercase(Locale.ROOT)
        return normalized
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")
    }

    private fun createTracksAdapter(next: HomeSection) = MediaListAdapter(
        section = next,
        onClick = { clicked, index ->
            val card = clicked.cards.getOrNull(index)
            val type = card?.contentType
            when {
                card == null -> Unit
                type == ContentType.SONG ->
                    (activity as? ir.scorika.app.MainActivity)?.openSongMusicXmlPlayer(
                        card.id, card.title,
                        ir.scorika.app.ui.MusicXmlAutoPlayPreferences.isEnabled(requireContext())
                    )
                type == null -> (activity as? ir.scorika.app.MainActivity)?.openBook(card.id)
            }
        },
        onMore = { clicked, index ->
            val card = clicked.cards.getOrNull(index)
            val type = card?.contentType
            if (card != null && type != null) {
                MoreSheetDialogFragment.show(
                    parentFragmentManager,
                    PlaybackStarter.toPlaybackItem(card) ?: return@MediaListAdapter,
                    clicked,
                    index
                )
            }
        }
    )

    private fun formatCollectionDuration(totalSeconds: Long): String {
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            "${hours}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
        } else {
            "${minutes}:${seconds.toString().padStart(2, '0')}"
        }
    }

    private fun currentLocale(): Locale =
        ConfigurationCompat.getLocales(resources.configuration)[0] ?: Locale.getDefault()

    private fun showError() {
        _binding?.let {
            contentLoaded = false
            it.loading.isVisible = false
            it.content.isVisible = false
            it.landscapeRoot.isVisible = false
            it.toolbar.isVisible = resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE
            it.error.isVisible = true
        }
    }

    override fun onDestroyView() {
        clearPendingArtistLayoutListeners()
        booksAdapterPortrait = null
        booksAdapterLandscape = null
        tracksAdapterPortrait = null
        tracksAdapterLandscape = null
        allBookCards = emptyList()
        allSongCards = emptyList()
        _binding = null
        super.onDestroyView()
    }

    override fun onDestroy() {
        DetailPlaybackQueueStore.remove(detailPlaybackQueueToken)
        detailPlaybackQueueToken = null
        detailPlaybackQueue = null
        super.onDestroy()
    }

    companion object {
        private const val ARG_KIND = "collection_kind"
        private const val ARG_ID = "collection_id"
        private const val ARG_QUEUE_TOKEN = "detail_queue_token"
        private const val KIND_ALBUM = "album"
        private const val KIND_BOOK = "book"
        private const val KIND_AUTHOR = "author"
        private const val KIND_PLAYLIST = "playlist"
        private const val KIND_SONG = "song"

        fun newAlbum(id: String) = newInstance(KIND_ALBUM, id)
        fun newBook(id: String) = newInstance(KIND_BOOK, id)
        fun newAuthor(id: String) = newInstance(KIND_AUTHOR, id)
        fun newPlaylist(id: String) = newInstance(KIND_PLAYLIST, id)
        fun newSong(id: String, queueToken: String? = null) = newInstance(KIND_SONG, id, queueToken)

        private fun newInstance(kind: String, id: String, queueToken: String? = null) =
            CollectionDetailFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_KIND, kind)
                    putString(ARG_ID, id)
                    putString(ARG_QUEUE_TOKEN, queueToken)
                }
            }
    }
}

/** Draws metadata icons centered against the text's font metrics without changing line height. */
private class VerticallyCenteredImageSpan(drawable: Drawable) :
    ImageSpan(drawable, ImageSpan.ALIGN_BASELINE) {

    override fun getSize(
        paint: Paint,
        text: CharSequence,
        start: Int,
        end: Int,
        fm: Paint.FontMetricsInt?
    ): Int = drawable.bounds.width()

    override fun draw(
        canvas: Canvas,
        text: CharSequence,
        start: Int,
        end: Int,
        x: Float,
        top: Int,
        y: Int,
        bottom: Int,
        paint: Paint
    ) {
        val image = drawable
        val metrics = paint.fontMetricsInt
        val imageTop = y + (metrics.ascent + metrics.descent - image.bounds.height()) / 2
        canvas.save()
        canvas.translate(x, imageTop.toFloat())
        image.draw(canvas)
        canvas.restore()
    }
}

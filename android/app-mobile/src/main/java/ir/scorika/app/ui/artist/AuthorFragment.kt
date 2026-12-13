package ir.scorika.app.ui.artist

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import ir.scorika.app.MainActivity
import ir.scorika.app.R
import ir.scorika.app.databinding.FragmentSeeAllBinding
import ir.scorika.app.ui.MoreSheetDialogFragment
import ir.scorika.app.ui.AudioAutoPlayPreferences
import ir.scorika.app.ui.home.CardStyle
import ir.scorika.app.ui.home.HomeCard
import ir.scorika.app.ui.home.HomeSection
import ir.scorika.app.ui.home.MediaListAdapter
import ir.scorika.app.ui.player.PlaybackStarter
import ir.scorika.tv.data.author.AuthorRepository
import ir.scorika.tv.data.book.BookRepository
import ir.scorika.tv.data.local.ContentType
import ir.scorika.tv.data.song.SongRepository
import ir.scorika.tv.playback.PlaybackItem
import ir.scorika.tv.playback.PlaybackSource
import ir.scorika.tv.util.displayTitle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Native detail page for Scorika Authors.
 *
 * It intentionally uses the existing See All surface so the new catalog route
 * does not depend on the legacy Artist entity or its playback ContentType IDs.
 */
class AuthorFragment : Fragment(R.layout.fragment_see_all) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentSeeAllBinding.bind(view)
        val authorId = requireArguments().getString(ARG_AUTHOR_ID).orEmpty()

        binding.toolbar.setNavigationOnClickListener { parentFragmentManager.popBackStack() }
        binding.grid.layoutManager = LinearLayoutManager(requireContext())
        binding.grid.isVisible = false
        binding.empty.isVisible = false

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val author = AuthorRepository().getAuthor(authorId)
                val books = BookRepository().getByIds(author.bookIds)
                val songs = SongRepository().getByIds(author.songIds)
                val title = author.name?.takeIf { it.isNotBlank() }
                    ?: author.names.values.firstOrNull { it.isNotBlank() }
                    ?: authorId
                binding.toolbar.title = title

                val bookCards = books.map { book ->
                    val bookTitle = book.name?.takeIf { it.isNotBlank() }
                        ?: book.names.values.firstOrNull { it.isNotBlank() }
                        ?: book.id
                    HomeCard(
                        id = book.id,
                        title = bookTitle,
                        subtitle = getString(R.string.collection_book_title),
                        image = null,
                        contentType = null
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
                        playCount = song.meta?.ncp
                    )
                }
                val cards = bookCards + songCards
                val section = HomeSection(
                    id = "author_$authorId",
                    title = title,
                    source = PlaybackSource.ARTIST,
                    style = CardStyle.SQUARE,
                    cards = cards
                )
                binding.grid.adapter = MediaListAdapter(
                    section = section,
                    onClick = { clicked, index ->
                        val card = clicked.cards.getOrNull(index) ?: return@MediaListAdapter
                        if (card.contentType == null) {
                            (activity as? MainActivity)?.openBook(card.id)
                        } else if (!AudioAutoPlayPreferences.isEnabled(requireContext())) {
                            (activity as? MainActivity)?.openAudioDetail(
                                card.id, ContentType.SONG, clicked, index
                            )
                        } else {
                            PlaybackStarter.open(requireContext(), clicked, index)
                        }
                    },
                    onMore = { clicked, index ->
                        val card = clicked.cards.getOrNull(index) ?: return@MediaListAdapter
                        if (card.contentType == ContentType.SONG) {
                            MoreSheetDialogFragment.show(
                                parentFragmentManager,
                                PlaybackItem(
                                    id = card.id,
                                    title = card.title,
                                    artwork = card.image,
                                    artists = card.artists,
                                    contentType = ContentType.SONG,
                                    playCount = card.playCount
                                ),
                                clicked,
                                index
                            )
                        }
                    }
                )
                binding.grid.isVisible = cards.isNotEmpty()
                binding.empty.isVisible = cards.isEmpty()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                android.util.Log.e("AuthorFragment", "Failed to load author id=$authorId", error)
                binding.empty.isVisible = true
            }
        }
    }

    companion object {
        private const val ARG_AUTHOR_ID = "author_id"

        fun newInstance(id: String) = AuthorFragment().apply {
            arguments = Bundle().apply { putString(ARG_AUTHOR_ID, id) }
        }
    }
}

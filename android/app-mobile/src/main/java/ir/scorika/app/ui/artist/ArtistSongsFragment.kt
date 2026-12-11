package ir.scorika.app.ui.artist

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import ir.scorika.app.R
import ir.scorika.app.databinding.FragmentSeeAllBinding
import ir.scorika.app.ui.home.CardStyle
import ir.scorika.app.ui.home.HomeCard
import ir.scorika.app.ui.home.HomeSection
import ir.scorika.app.ui.home.MediaListAdapter
import ir.scorika.app.ui.MoreSheetDialogFragment
import ir.scorika.app.ui.AudioAutoPlayPreferences
import ir.scorika.app.MainActivity
import ir.scorika.app.ui.player.PlaybackStarter
import ir.scorika.tv.data.local.ContentType
import ir.scorika.tv.data.artist.ArtistRepository
import ir.scorika.tv.data.song.SongRepository
import ir.scorika.tv.playback.PlaybackItem
import ir.scorika.tv.playback.PlaybackSource
import ir.scorika.tv.util.displayTitle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ArtistSongsFragment : Fragment(R.layout.fragment_see_all) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentSeeAllBinding.bind(view)
        val artistId = requireArguments().getString(ARG_ARTIST_ID).orEmpty()

        binding.toolbar.setNavigationOnClickListener { parentFragmentManager.popBackStack() }
        binding.grid.layoutManager = LinearLayoutManager(requireContext())
        binding.grid.isVisible = false
        binding.empty.isVisible = false
        binding.empty.text = getString(R.string.artist_no_songs)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val artist = ArtistRepository().getArtist(artistId)
                val songs = SongRepository().getByIds(artist.songIds)
                binding.toolbar.title = getString(R.string.artist_all_songs, artist.displayTitle())

                val section = HomeSection(
                    id = "artist_all_songs_$artistId",
                    title = artist.displayTitle(),
                    source = PlaybackSource.ARTIST,
                    style = CardStyle.SQUARE,
                    cards = songs.map { song ->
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
                )
                binding.grid.adapter = MediaListAdapter(
                    section = section,
                    onClick = { clicked, index ->
                        val card = clicked.cards.getOrNull(index)
                        if (card != null && !AudioAutoPlayPreferences.isEnabled(requireContext())) {
                            (activity as? MainActivity)?.openAudioDetail(
                                card.id, ContentType.SONG, clicked, index
                            )
                        } else {
                            PlaybackStarter.open(requireContext(), clicked, index)
                        }
                    },
                    onMore = { clicked, index ->
                        val card = clicked.cards.getOrNull(index)
                        if (card != null) {
                            MoreSheetDialogFragment.show(
                                parentFragmentManager,
                                PlaybackItem(
                                    id = card.id,
                                    title = card.title,
                                    artwork = card.image,
                                    artists = card.artists,
                                    contentType = card.contentType ?: ContentType.SONG,
                                    playCount = card.playCount
                                ),
                                clicked,
                                index
                            )
                        }
                    }
                )
                binding.grid.isVisible = songs.isNotEmpty()
                binding.empty.isVisible = songs.isEmpty()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                binding.empty.isVisible = true
            }
        }
    }

    companion object {
        private const val ARG_ARTIST_ID = "artist_id"

        fun newInstance(id: String) = ArtistSongsFragment().apply {
            arguments = Bundle().apply { putString(ARG_ARTIST_ID, id) }
        }
    }
}

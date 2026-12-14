package ir.scorika.app.ui.library

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.scorika.app.MainActivity
import ir.scorika.app.R
import ir.scorika.app.ui.AccountSyncAction
import ir.scorika.app.ui.MusicXmlAutoPlayPreferences
import ir.scorika.app.ui.MoreSheetDialogFragment
import ir.scorika.app.ui.home.CardStyle
import ir.scorika.app.ui.home.HomeViewModel
import ir.scorika.app.ui.home.LibraryCategory
import ir.scorika.app.ui.home.SectionAdapter
import ir.scorika.app.ui.home.toLibrarySections
import ir.scorika.tv.data.local.ContentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class LibraryFragment : Fragment(R.layout.fragment_library_mobile) {

    private val viewModel: HomeViewModel by activityViewModels()
    private var sectionsAdapter: SectionAdapter? = null
    private var syncing = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val sections = view.findViewById<RecyclerView>(R.id.librarySections)
        val loading = view.findViewById<ProgressBar>(R.id.libraryLoading)
        val empty = view.findViewById<View>(R.id.libraryEmpty)
        val emptyText = view.findViewById<TextView>(R.id.libraryEmptyText)
        val refresh = view.findViewById<TextView>(R.id.libraryRefresh)
        val retry = view.findViewById<View>(R.id.libraryRetry)

        val adapter = SectionAdapter(
            onCardClick = ::onCardClick,
            onCardBuy = { section, index ->
                section.cards.getOrNull(index)?.purchaseUrl
                    ?.takeIf(String::isNotBlank)
                    ?.let { url ->
                        runCatching {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    }
            },
            onCardMore = { section, index ->
                section.cards.getOrNull(index)?.let { card ->
                    MoreSheetDialogFragment.showForCard(parentFragmentManager, card, section)
                }
            },
            onSeeAll = { section ->
                (activity as? MainActivity)?.openSection(section.id)
            }
        )
        sectionsAdapter = adapter
        sections.layoutManager = LinearLayoutManager(requireContext())
        sections.itemAnimator = null
        sections.adapter = adapter

        refresh.setOnClickListener { syncLibrary(refresh, loading) }
        retry.setOnClickListener { syncLibrary(refresh, loading) }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.data.collect { data ->
                    val librarySections = data.toLibrarySections(requireContext())
                    val atTop = !sections.canScrollVertically(-1)
                    adapter.submit(librarySections)
                    if (atTop) sections.scrollToPosition(0)
                    loading.isVisible = data.loading && data.isEmpty
                    empty.isVisible = !data.loading && librarySections.isEmpty()
                    sections.isVisible = librarySections.isNotEmpty()
                    if (librarySections.isEmpty() && data.loading) {
                        emptyText.setText(R.string.library_empty)
                    }
                }
            }
        }
    }

    private fun syncLibrary(refresh: View, loading: View) {
        if (syncing) return
        syncing = true
        refresh.isEnabled = false
        loading.isVisible = true
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val success = AccountSyncAction.sync(requireContext())
                if (!isAdded) return@launch
                when {
                    success -> {
                        Toast.makeText(requireContext(), R.string.settings_sync_success, Toast.LENGTH_SHORT).show()
                        viewModel.refresh()
                    }
                    else -> {
                        val message = if (ir.scorika.tv.data.auth.AuthSessionStore.isLoggedIn(requireContext())) {
                            R.string.settings_sync_failed
                        } else {
                            R.string.settings_sync_sign_in
                        }
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (isAdded) Toast.makeText(requireContext(), R.string.settings_sync_failed, Toast.LENGTH_SHORT).show()
            } finally {
                syncing = false
                if (isAdded) {
                    refresh.isEnabled = true
                    loading.isVisible = false
                }
            }
        }
    }

    private fun onCardClick(section: ir.scorika.app.ui.home.HomeSection, index: Int) {
        val card = section.cards.getOrNull(index) ?: return
        val host = activity as? MainActivity ?: return

        when (card.catalogKind) {
            ir.scorika.app.ui.home.CatalogItemKind.AUTHOR -> host.openAuthor(card.id)
            ir.scorika.app.ui.home.CatalogItemKind.BOOK -> host.openBook(card.id)
            ir.scorika.app.ui.home.CatalogItemKind.SONG -> host.openSongMusicXmlPlayer(
                card.id,
                card.title,
                MusicXmlAutoPlayPreferences.isEnabled(requireContext())
            )
            null -> when {
                section.style == CardStyle.CIRCLE -> host.openAuthor(card.id)
                card.contentType == ContentType.SONG -> host.openSongMusicXmlPlayer(
                    card.id,
                    card.title,
                    MusicXmlAutoPlayPreferences.isEnabled(requireContext())
                )
                section.id.contains("book", ignoreCase = true) -> host.openBook(card.id)
            }
        }
    }

    /** Forwarded by MainActivity, which handles orientation changes itself. */
    fun onHostConfigurationChanged(newConfig: Configuration) {
        view?.post { sectionsAdapter?.refreshCardWidths() }
    }

    override fun onDestroyView() {
        sectionsAdapter = null
        super.onDestroyView()
    }
}

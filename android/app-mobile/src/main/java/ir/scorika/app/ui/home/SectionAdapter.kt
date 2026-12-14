package ir.scorika.app.ui.home

import android.os.Handler
import android.os.Looper
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.abs
import ir.scorika.app.databinding.ItemSectionBinding

class SectionAdapter(
    private val onCardClick: (HomeSection, Int) -> Unit,
    private val onCardMore: (HomeSection, Int) -> Unit,
    private val onSeeAll: (HomeSection) -> Unit,
    /** Shared by the rows of one screen; card styles are separated by view type. */
    private val cardPool: RecyclerView.RecycledViewPool = newCardPool()
) : RecyclerView.Adapter<SectionAdapter.Holder>() {

    private var sections: List<HomeSection> = emptyList()
    private val scrollStates = mutableMapOf<String, Parcelable?>()
    private val autoAdvanceHandler = Handler(Looper.getMainLooper())

    class Holder(val binding: ItemSectionBinding) : RecyclerView.ViewHolder(binding.root) {
        var sectionId: String? = null
        var section: HomeSection? = null
        var boundSection: HomeSection? = null
        var cardWidth: Int = 0
        var autoAdvance: Runnable? = null
        var advertiseAdapter: AdvertisePagerAdapter? = null
        var pageCallback: ViewPager2.OnPageChangeCallback? = null
    }

    fun submit(newSections: List<HomeSection>) {
        if (newSections == sections) return
        val old = sections
        val result = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = old.size
            override fun getNewListSize() = newSections.size
            override fun areItemsTheSame(oldPosition: Int, newPosition: Int) =
                old[oldPosition].id == newSections[newPosition].id
            override fun areContentsTheSame(oldPosition: Int, newPosition: Int) =
                old[oldPosition] == newSections[newPosition]
            // A payload keeps the same row holder, and with it the card adapter.
            override fun getChangePayload(oldPosition: Int, newPosition: Int): Any =
                PAYLOAD_CONTENT
        })
        sections = newSections
        result.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding =
            ItemSectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        binding.cards.layoutManager =
            LinearLayoutManager(parent.context, LinearLayoutManager.HORIZONTAL, false)
        // Width-only updates change existing item layout params; no row animation.
        binding.cards.itemAnimator = null
        binding.cards.isNestedScrollingEnabled = false
        binding.cards.setHasFixedSize(true)
        // Set once: swapping pools while cards are attached would move them
        // into the wrong pool.
        binding.cards.setRecycledViewPool(cardPool)
        binding.cards.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val count = recyclerView.adapter?.itemCount ?: 0
                val manager = recyclerView.layoutManager as? LinearLayoutManager
                val first = if (binding.pageIndicator.isVisible) {
                    manager?.findFirstVisibleItemPosition() ?: 0
                } else manager?.findFirstVisibleItemPosition() ?: 0
                binding.pageIndicator.text = (0 until count).joinToString("  ") {
                    if (it == first.coerceAtLeast(0)) "●" else "○"
                }
            }
        })
        return Holder(binding)
    }

    override fun getItemCount(): Int = sections.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val section = sections[position]
        val binding = holder.binding
        val previousSectionId = holder.sectionId
        if (previousSectionId != null && previousSectionId != section.id) {
            scrollStates[previousSectionId] =
                binding.cards.layoutManager?.onSaveInstanceState()
        }

        holder.sectionId = section.id
        holder.section = section

        val showHeader = section.presentation.showHeader
        binding.sectionHeader.isVisible = showHeader
        binding.sectionTitle.isVisible = showHeader
        binding.sectionTitle.text = section.title
        binding.seeAll.isVisible = showHeader && section.presentation.showSeeAll
        binding.pageIndicator.isVisible = section.id == "home_advertise" && section.cards.size > 1
        binding.pageIndicator.text = (0 until section.cards.size).joinToString("  ") {
            if (it == 0) "●" else "○"
        }
        binding.seeAll.setOnClickListener { onSeeAll(section) }

        val density = binding.root.resources.displayMetrics.density
        val topPadding = (section.presentation.topSpacingDp * density).toInt()
        val isAdvertise = section.id == ADVERTISE_SECTION_ID
        val horizontalInset = (if (isAdvertise) ADVERTISE_HORIZONTAL_INSET_DP else 10f) * density
        binding.cards.setPadding(
            horizontalInset.toInt(),
            topPadding,
            horizontalInset.toInt(),
            binding.cards.paddingBottom
        )

        if (section.id == ADVERTISE_SECTION_ID) {
            bindAdvertiseCarousel(holder, section)
        } else {
            binding.advertisePager.isVisible = false
            binding.cards.isVisible = true
            binding.pageIndicator.isVisible = false
            updateCards(holder)
        }
        scheduleAutoAdvance(holder)
    }

    override fun onBindViewHolder(holder: Holder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty() && payloads.all { it == PAYLOAD_WIDTH }) {
            val section = sections[position]
            holder.sectionId = section.id
            holder.section = section
            if (section.id == ADVERTISE_SECTION_ID) bindAdvertiseCarousel(holder, section)
            else updateCards(holder)
            return
        }
        super.onBindViewHolder(holder, position, payloads)
    }

    private fun updateCards(holder: Holder) {
        val section = holder.section ?: return
        val adapterPosition = holder.bindingAdapterPosition
        if (adapterPosition == RecyclerView.NO_POSITION) return

        val currentSection = sections.getOrNull(adapterPosition) ?: return
        if (currentSection.id != section.id) return

        val cards = holder.binding.cards
        val bound = holder.boundSection
        val listSection = section.id in LIST_SECTION_IDS

        if (listSection) {
            val manager = cards.layoutManager as? LinearLayoutManager
            if (manager?.orientation != RecyclerView.VERTICAL) {
                cards.layoutManager = LinearLayoutManager(cards.context, RecyclerView.VERTICAL, false)
            }
            cards.setHasFixedSize(false)
            val params = cards.layoutParams
            if (params.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
                params.height = ViewGroup.LayoutParams.WRAP_CONTENT
                cards.layoutParams = params
            }

            val existing = cards.adapter as? MediaListAdapter
            val sameRow = existing != null && bound?.id == section.id
            if (sameRow) {
                if (bound != section) {
                    holder.boundSection = section
                    existing!!.submitCards(section.cards)
                }
                return
            }

            val state = if (bound?.id == section.id) {
                cards.layoutManager?.onSaveInstanceState()
            } else {
                scrollStates[section.id]
            }
            holder.boundSection = section
            holder.cardWidth = 0
            cards.adapter = MediaListAdapter(
                section = section,
                onClick = onCardClick,
                onMore = onCardMore
            )
            state?.let { cards.layoutManager?.onRestoreInstanceState(it) }
            return
        }

        val manager = cards.layoutManager as? LinearLayoutManager
        if (manager?.orientation != RecyclerView.HORIZONTAL) {
            cards.layoutManager = LinearLayoutManager(cards.context, RecyclerView.HORIZONTAL, false)
        }
        cards.setHasFixedSize(true)


        val density = cards.resources.displayMetrics.density
        // screenWidthDp is available before this nested RecyclerView is measured.
        val calculatedWidth = if (section.id == ADVERTISE_SECTION_ID) {
            ((cards.resources.configuration.screenWidthDp - ADVERTISE_HORIZONTAL_INSET_DP * 2f)
                .coerceAtLeast(1f) * density).toInt()
        } else {
            CardMetrics.homeCardWidthPx(
                cards.resources.configuration,
                density,
                section.style
            )
        }
        if (calculatedWidth <= 0) return

        val existing = cards.adapter as? CardAdapter
        val sameRow = existing != null && bound != null &&
            bound.id == section.id && bound.style == section.style

        // Same row: keep the adapter. New data is diffed; a rotation updates only
        // dimensions, so Glide requests and horizontal scroll remain untouched.
        if (sameRow) {
            if (bound != section) {
                // Keep a row that rests at its start there when cards are
                // inserted before the first one, such as new playback history.
                val horizontalManager = cards.layoutManager as LinearLayoutManager
                val atStart = horizontalManager.findFirstCompletelyVisibleItemPosition() == 0
                holder.boundSection = section
                existing!!.submit(section)
                if (atStart) horizontalManager.scrollToPosition(0)
            }
            // Ignore sub-threshold width changes.
            if (abs(calculatedWidth - holder.cardWidth) >=
                CardMetrics.widthChangeThresholdPx(density)
            ) {
                holder.cardWidth = calculatedWidth
                updateCardsRowHeight(cards, calculatedWidth, section)
                existing!!.updateCardWidth(calculatedWidth)
            }
            return
        }

        val state = if (bound?.id == section.id) {
            cards.layoutManager?.onSaveInstanceState()
        } else {
            scrollStates[section.id]
        }
        holder.boundSection = section
        holder.cardWidth = calculatedWidth
        updateCardsRowHeight(cards, calculatedWidth, section)
        cards.adapter = CardAdapter(section, calculatedWidth, onCardClick)
        state?.let { cards.layoutManager?.onRestoreInstanceState(it) }
    }

    fun refreshCardWidths() {
        if (itemCount > 0) notifyItemRangeChanged(0, itemCount, PAYLOAD_WIDTH)
    }

    private fun updateCardsRowHeight(
        cards: RecyclerView,
        cardWidth: Int,
        section: HomeSection
    ) {
        val desiredHeight = if (section.id == ADVERTISE_SECTION_ID) {
            (cardWidth * section.style.heightRatio).toInt() + cards.paddingTop + cards.paddingBottom
        } else {
            CardMetrics.cardItemHeightPx(
                cardWidth,
                section.style,
                cards.resources.displayMetrics.density
            ) + cards.paddingTop + cards.paddingBottom
        }
        val params = cards.layoutParams
        if (params.height != desiredHeight) {
            params.height = desiredHeight
            cards.layoutParams = params
        }
    }

    private fun bindAdvertiseCarousel(holder: Holder, section: HomeSection) {
        val binding = holder.binding
        val pager = binding.advertisePager
        binding.cards.isVisible = false
        pager.isVisible = true
        binding.pageIndicator.isVisible = section.cards.size > 1

        val density = binding.root.resources.displayMetrics.density
        val inset = (ADVERTISE_HORIZONTAL_INSET_DP * density).toInt()
        val params = pager.layoutParams as ViewGroup.MarginLayoutParams
        if (params.marginStart != inset || params.marginEnd != inset) {
            params.marginStart = inset
            params.marginEnd = inset
            pager.layoutParams = params
        }
        val availableWidth = (pager.resources.configuration.screenWidthDp * density - inset * 2)
            .coerceAtLeast(1f)
        val pagerHeight = availableWidth * section.style.heightRatio
        val height = pagerHeight.toInt().coerceAtLeast(1)
        if (params.height != height) {
            params.height = height
            pager.layoutParams = params
        }

        val existing = holder.advertiseAdapter
        if (existing == null) {
            holder.advertiseAdapter = AdvertisePagerAdapter(section, onCardClick)
            pager.adapter = holder.advertiseAdapter
            holder.pageCallback = object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    binding.pageIndicator.text = (0 until (pager.adapter?.itemCount ?: 0))
                        .joinToString("  ") { if (it == position) "●" else "○" }
                }
            }.also(pager::registerOnPageChangeCallback)
        } else if (holder.boundSection != section) {
            val current = pager.currentItem
            existing.submit(section)
            pager.setCurrentItem(current.coerceAtMost((section.cards.size - 1).coerceAtLeast(0)), false)
        }
        holder.boundSection = section
        binding.pageIndicator.text = (0 until section.cards.size).joinToString("  ") {
            if (it == pager.currentItem) "●" else "○"
        }
    }

    override fun onViewAttachedToWindow(holder: Holder) {
        super.onViewAttachedToWindow(holder)
        scheduleAutoAdvance(holder)
    }

    override fun onViewDetachedFromWindow(holder: Holder) {
        holder.autoAdvance?.let(autoAdvanceHandler::removeCallbacks)
        holder.autoAdvance = null
        super.onViewDetachedFromWindow(holder)
    }

    private fun scheduleAutoAdvance(holder: Holder) {
        holder.autoAdvance?.let(autoAdvanceHandler::removeCallbacks)
        holder.autoAdvance = null
        if (holder.sectionId != ADVERTISE_SECTION_ID || (holder.section?.cards?.size ?: 0) <= 1) return
        val task = object : Runnable {
            override fun run() {
                val pager = holder.binding.advertisePager
                val adapter = pager.adapter ?: return
                if (pager.isShown && adapter.itemCount > 1) {
                    val next = if (pager.currentItem >= adapter.itemCount - 1) 0
                        else pager.currentItem + 1
                    pager.setCurrentItem(next, true)
                }
                autoAdvanceHandler.postDelayed(this, ADVERTISE_AUTO_ADVANCE_MS)
            }
        }
        holder.autoAdvance = task
        autoAdvanceHandler.postDelayed(task, ADVERTISE_AUTO_ADVANCE_MS)
    }

    override fun onViewRecycled(holder: Holder) {
        holder.autoAdvance?.let(autoAdvanceHandler::removeCallbacks)
        holder.autoAdvance = null
        holder.sectionId?.let {
            if (it != ADVERTISE_SECTION_ID) {
                scrollStates[it] = holder.binding.cards.layoutManager?.onSaveInstanceState()
            }
        }
        holder.pageCallback?.let(holder.binding.advertisePager::unregisterOnPageChangeCallback)
        holder.pageCallback = null
        holder.advertiseAdapter = null
        holder.section = null
        holder.boundSection = null
        holder.cardWidth = 0
        super.onViewRecycled(holder)
    }

    companion object {
        private const val PAYLOAD_WIDTH = "section-width"
        private const val PAYLOAD_CONTENT = "section-content"
        private const val MAX_POOLED_CARDS_PER_STYLE = 24
        private const val ADVERTISE_SECTION_ID = "home_advertise"
        private const val ADVERTISE_HORIZONTAL_INSET_DP = 3f
        private const val ADVERTISE_AUTO_ADVANCE_MS = 5_000L
        private val LIST_SECTION_IDS = setOf("home_history_songs", "home_favorite_songs")

        fun newCardPool(): RecyclerView.RecycledViewPool =
            RecyclerView.RecycledViewPool().apply {
                CardStyle.entries.forEach {
                    setMaxRecycledViews(it.ordinal, MAX_POOLED_CARDS_PER_STYLE)
                }
            }
    }
}

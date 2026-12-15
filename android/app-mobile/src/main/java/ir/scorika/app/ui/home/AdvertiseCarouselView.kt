package ir.scorika.app.ui.home

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.core.view.isVisible
import androidx.viewpager2.widget.ViewPager2
import ir.scorika.app.databinding.ViewAdvertiseCarouselBinding

/**
 * Reusable advertisement carousel. Screens provide the data and click action;
 * this view owns paging, its indicator, sizing and automatic advancement.
 */
class AdvertiseCarouselView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private val binding = ViewAdvertiseCarouselBinding.inflate(
        LayoutInflater.from(context), this, true
    )
    private val handler = Handler(Looper.getMainLooper())

    private var section: HomeSection? = null
    private var onCardClick: ((HomeSection, Int) -> Unit)? = null
    private var onBuyClick: ((HomeSection, Int) -> Unit)? = null
    private var pagerAdapter: AdvertisePagerAdapter? = null
    private var autoAdvanceTask: Runnable? = null
    private val pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            updateIndicator()
        }
    }

    init {
        orientation = VERTICAL
        val horizontalInset = (10f * resources.displayMetrics.density).toInt()
        setPadding(horizontalInset, paddingTop, horizontalInset, paddingBottom)
        binding.advertisePager.orientation = ViewPager2.ORIENTATION_HORIZONTAL
        binding.advertisePager.registerOnPageChangeCallback(pageChangeCallback)
    }

    fun setSection(
        newSection: HomeSection?,
        onClick: ((HomeSection, Int) -> Unit)? = null,
        onBuy: ((HomeSection, Int) -> Unit)? = null
    ) {
        onCardClick = onClick
        onBuyClick = onBuy
        if (newSection == null || newSection.cards.isEmpty()) {
            section = null
            pagerAdapter = null
            binding.advertisePager.adapter = null
            binding.pageIndicator.isVisible = false
            visibility = GONE
            stopAutoAdvance()
            return
        }

        visibility = VISIBLE
        if (section == newSection && pagerAdapter != null) {
            updateIndicator()
            requestCarouselLayout()
            scheduleAutoAdvance()
            return
        }

        val previousItem = binding.advertisePager.currentItem
        section = newSection
        val existing = pagerAdapter
        if (existing == null) {
            pagerAdapter = AdvertisePagerAdapter(
                newSection,
                onClick = { clickedSection, index -> onCardClick?.invoke(clickedSection, index) },
                onBuyClick = { clickedSection, index -> onBuyClick?.invoke(clickedSection, index) }
            )
            binding.advertisePager.adapter = pagerAdapter
        } else {
            existing.submit(newSection)
        }

        binding.advertisePager.setCurrentItem(
            previousItem.coerceAtMost((newSection.cards.size - 1).coerceAtLeast(0)),
            false
        )
        binding.pageIndicator.isVisible = newSection.cards.size > 1
        updateIndicator()
        requestCarouselLayout()
        scheduleAutoAdvance()
    }

    fun requestCarouselLayout() {
        requestLayout()
        binding.advertisePager.post { updatePagerHeight() }
    }

    private fun updatePagerHeight(availableWidth: Int = width - paddingLeft - paddingRight) {
        val current = section ?: return
        if (availableWidth <= 0) return
        val targetHeight = (availableWidth * current.style.heightRatio).toInt().coerceAtLeast(1)
        val params = binding.advertisePager.layoutParams
        if (params.height != targetHeight) {
            params.height = targetHeight
            binding.advertisePager.layoutParams = params
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val measuredWidth = MeasureSpec.getSize(widthMeasureSpec)
        if (measuredWidth > 0) {
            updatePagerHeight(measuredWidth - paddingLeft - paddingRight)
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    private fun updateIndicator() {
        val count = pagerAdapter?.itemCount ?: 0
        val selected = binding.advertisePager.currentItem
        binding.pageIndicator.isVisible = count > 1
        binding.pageIndicator.text = (0 until count).joinToString("  ") {
            if (it == selected) "●" else "○"
        }
    }

    private fun stopAutoAdvance() {
        autoAdvanceTask?.let(handler::removeCallbacks)
        autoAdvanceTask = null
    }

    private fun scheduleAutoAdvance() {
        stopAutoAdvance()
        if (!isAttachedToWindow || !isShown || (pagerAdapter?.itemCount ?: 0) <= 1) return

        val task = object : Runnable {
            override fun run() {
                val adapter = binding.advertisePager.adapter
                if (isShown && adapter != null && adapter.itemCount > 1) {
                    val next = if (binding.advertisePager.currentItem >= adapter.itemCount - 1) 0
                        else binding.advertisePager.currentItem + 1
                    binding.advertisePager.setCurrentItem(next, true)
                }
                handler.postDelayed(this, AUTO_ADVANCE_MS)
            }
        }
        autoAdvanceTask = task
        handler.postDelayed(task, AUTO_ADVANCE_MS)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        scheduleAutoAdvance()
    }

    override fun onDetachedFromWindow() {
        stopAutoAdvance()
        super.onDetachedFromWindow()
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        if (isShown) scheduleAutoAdvance() else stopAutoAdvance()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updatePagerHeight()
    }

    private companion object {
        const val AUTO_ADVANCE_MS = 5_000L
    }
}

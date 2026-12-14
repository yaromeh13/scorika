package ir.scorika.app.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import ir.scorika.app.databinding.ItemAdvertisePageBinding

class AdvertisePagerAdapter(
    private var section: HomeSection,
    private val onClick: (HomeSection, Int) -> Unit,
    private val onBuyClick: (HomeSection, Int) -> Unit
) : RecyclerView.Adapter<AdvertisePagerAdapter.Holder>() {

    class Holder(val binding: ItemAdvertisePageBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun submit(newSection: HomeSection) {
        section = newSection
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemAdvertisePageBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return Holder(binding)
    }

    override fun getItemCount(): Int = section.cards.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val card = section.cards[position]
        val image = holder.binding.advertiseImage
        val width = (holder.itemView.parent as? ViewGroup)?.width
            ?.takeIf { it > 0 } ?: holder.itemView.resources.displayMetrics.widthPixels
        val height = (holder.itemView.parent as? ViewGroup)?.height
            ?.takeIf { it > 0 } ?: (width * section.style.heightRatio).toInt().coerceAtLeast(1)
        val placeholder = CardPlaceholders.drawable(holder.itemView.context, section, card)
        CardPlaceholders.loadArtwork(
            target = image,
            url = card.image,
            placeholder = placeholder,
            circle = false,
            width = width,
            height = height
        )
        val buyButton = holder.binding.advertiseBuyButton
        buyButton.isVisible = !card.purchaseUrl.isNullOrBlank()
        buyButton.setOnClickListener {
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) onBuyClick(section, index)
        }
        holder.itemView.setOnClickListener {
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) onClick(section, index)
        }
    }

    override fun onViewRecycled(holder: Holder) {
        com.bumptech.glide.Glide.with(holder.binding.advertiseImage)
            .clear(holder.binding.advertiseImage)
        super.onViewRecycled(holder)
    }
}

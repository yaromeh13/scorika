package ir.scorika.app.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.scorika.app.databinding.ItemLibraryShortcutsBinding
import ir.scorika.app.databinding.ItemLibraryShortcutBinding

class LibraryShortcutsAdapter(
    /** Kept for call-site compatibility; all three favorite shortcuts are always shown. */
    @Suppress("UNUSED_PARAMETER")
    private val showAllInPortrait: Boolean = false,
    private val onClick: (LibraryCategory) -> Unit
) : RecyclerView.Adapter<LibraryShortcutsAdapter.Holder>() {

    class Holder(val binding: ItemLibraryShortcutsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemLibraryShortcutsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        binding.shortcuts.isNestedScrollingEnabled = false
        return Holder(binding)
    }

    override fun getItemCount(): Int = 1

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val categories = LibraryCategory.entries.toList()
        holder.binding.shortcuts.layoutManager = GridLayoutManager(holder.itemView.context, 3)
        holder.binding.shortcuts.adapter = ShortcutItemsAdapter(categories, onClick)
    }

    /** Rebind after rotation so the three shortcuts retain their single-row layout. */
    fun updateOrientation() {
        notifyItemChanged(0)
    }

    private class ShortcutItemsAdapter(
        private val categories: List<LibraryCategory>,
        private val onClick: (LibraryCategory) -> Unit
    ) : RecyclerView.Adapter<ShortcutItemsAdapter.ItemHolder>() {

        class ItemHolder(val binding: ItemLibraryShortcutBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemHolder {
            val binding = ItemLibraryShortcutBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return ItemHolder(binding)
        }

        override fun getItemCount(): Int = categories.size

        override fun onBindViewHolder(holder: ItemHolder, position: Int) {
            val category = categories[position]
            val binding = holder.binding
            binding.title.setText(category.titleRes)
            binding.icon.setImageResource(category.iconRes)
            binding.root.setCardBackgroundColor(
                holder.itemView.context.getColor(category.accentColorRes)
            )

            // Each card uses its measured grid-cell width as its height.
            holder.itemView.post {
                val width = holder.itemView.width
                val params = holder.itemView.layoutParams
                if (width > 0 && params.height != width) {
                    params.height = width
                    holder.itemView.layoutParams = params
                }
            }
            holder.itemView.setOnClickListener { onClick(category) }
        }
    }
}

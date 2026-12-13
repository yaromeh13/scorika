package ir.scorika.app.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.scorika.app.databinding.ItemLibraryShortcutsBinding
import ir.scorika.app.databinding.ItemLibraryShortcutBinding

class LibraryShortcutsAdapter(
    private val onClick: (LibraryCategory) -> Unit
) : RecyclerView.Adapter<LibraryShortcutsAdapter.Holder>() {

    private var landscape = false

    class Holder(val binding: ItemLibraryShortcutsBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun updateOrientation(isLandscape: Boolean) {
        if (landscape != isLandscape) {
            landscape = isLandscape
            notifyItemChanged(0)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemLibraryShortcutsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        binding.shortcuts.isNestedScrollingEnabled = false
        val width = if (landscape) (parent.width * 0.36f).toInt()
            else ViewGroup.LayoutParams.MATCH_PARENT
        val height = if (landscape) parent.height
            else ViewGroup.LayoutParams.WRAP_CONTENT
        binding.root.layoutParams = RecyclerView.LayoutParams(width, height)
        return Holder(binding)
    }

    override fun getItemCount(): Int = 1

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val binding = holder.binding
        val categories = LibraryCategory.entries.toList()
        binding.root.setPadding(
            (if (landscape) 3 else 3) * holder.itemView.resources.displayMetrics.density.toInt(),
            (if (landscape) 3 else 16) * holder.itemView.resources.displayMetrics.density.toInt(),
            3 * holder.itemView.resources.displayMetrics.density.toInt(),
            3 * holder.itemView.resources.displayMetrics.density.toInt()
        )
        binding.shortcuts.layoutManager = if (landscape) {
            LinearLayoutManager(holder.itemView.context, RecyclerView.VERTICAL, false)
        } else {
            GridLayoutManager(holder.itemView.context, 3)
        }
        binding.shortcuts.adapter = ShortcutItemsAdapter(categories, onClick, landscape)
    }

    private class ShortcutItemsAdapter(
        private val categories: List<LibraryCategory>,
        private val onClick: (LibraryCategory) -> Unit,
        private val landscape: Boolean
    ) : RecyclerView.Adapter<ShortcutItemsAdapter.ItemHolder>() {

        class ItemHolder(val binding: ItemLibraryShortcutBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemHolder {
            val binding = ItemLibraryShortcutBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            val width = ViewGroup.LayoutParams.MATCH_PARENT
            val height = if (landscape) parent.height / categories.size
                else ViewGroup.LayoutParams.WRAP_CONTENT
            binding.root.layoutParams = RecyclerView.LayoutParams(width, height)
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

            if (!landscape) {
                holder.itemView.post {
                    val width = holder.itemView.width
                    val params = holder.itemView.layoutParams
                    if (width > 0 && params.height != width) {
                        params.height = width
                        holder.itemView.layoutParams = params
                    }
                }
            }
            holder.itemView.setOnClickListener { onClick(category) }
        }
    }
}

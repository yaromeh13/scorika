package ir.scorika.app.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.scorika.app.databinding.ItemLibraryShortcutsBinding
import ir.scorika.app.databinding.ItemLibraryShortcutBinding

class LibraryShortcutsAdapter(
    /** Retained for existing settings-screen call sites; all shortcuts remain visible. */
    @Suppress("UNUSED_PARAMETER")
    private val showAllInPortrait: Boolean = false,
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

    /** Compatibility overload for screens that do not use the Home landscape layout. */
    fun updateOrientation() {
        updateOrientation(false)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemLibraryShortcutsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        binding.shortcuts.isNestedScrollingEnabled = false
        binding.root.layoutParams = RecyclerView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            if (landscape) ViewGroup.LayoutParams.MATCH_PARENT
            else ViewGroup.LayoutParams.WRAP_CONTENT
        )
        val shortcutsParams = binding.shortcuts.layoutParams
        shortcutsParams.height = if (landscape) ViewGroup.LayoutParams.MATCH_PARENT
            else ViewGroup.LayoutParams.WRAP_CONTENT
        binding.shortcuts.layoutParams = shortcutsParams
        return Holder(binding)
    }

    override fun getItemCount(): Int = 1

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val binding = holder.binding
        val categories = LibraryCategory.entries.toList()
        val density = holder.itemView.resources.displayMetrics.density
        binding.root.setPadding(
            (3 * density).toInt(),
            ((if (landscape) 3 else 16) * density).toInt(),
            (3 * density).toInt(),
            (3 * density).toInt()
        )
        binding.shortcuts.layoutManager = if (landscape) {
            LinearLayoutManager(holder.itemView.context, RecyclerView.VERTICAL, false)
        } else {
            GridLayoutManager(holder.itemView.context, 3)
        }
        binding.shortcuts.adapter = ShortcutItemsAdapter(categories, onClick, landscape)

        if (landscape) {
            binding.root.post {
                val availableHeight = binding.shortcuts.height
                if (availableHeight <= 0) return@post
                val cellHeight = availableHeight / categories.size
                for (index in 0 until binding.shortcuts.childCount) {
                    val child = binding.shortcuts.getChildAt(index)
                    val params = child.layoutParams
                    if (params.height != cellHeight) {
                        params.height = cellHeight
                        child.layoutParams = params
                    }
                }
            }
        }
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
            binding.root.layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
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

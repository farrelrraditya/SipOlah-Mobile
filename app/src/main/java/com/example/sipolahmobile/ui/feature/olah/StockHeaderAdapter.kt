package com.example.sipolahmobile.ui.feature.olah

import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.sipolahmobile.data.local.model.StockItem
import com.example.sipolahmobile.databinding.ItemStockCardBinding
import com.example.sipolahmobile.databinding.ItemStockCellBinding
import com.example.sipolahmobile.util.WeightFormat

class StockHeaderAdapter : RecyclerView.Adapter<StockHeaderAdapter.StockHeaderViewHolder>() {

    private var stockItems: List<StockItem> = emptyList()

    fun submitList(items: List<StockItem>) {
        stockItems = items
        notifyItemChanged(0)
    }

    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StockHeaderViewHolder {
        val binding = ItemStockCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StockHeaderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StockHeaderViewHolder, position: Int) {
        holder.bind(stockItems)
    }

    class StockHeaderViewHolder(
        private val binding: ItemStockCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val cellAdapter = StockCellAdapter()

        init {
            val context = binding.root.context
            val gridLayoutManager = GridLayoutManager(context, 2)
            binding.rvStockGrid.layoutManager = gridLayoutManager
            binding.rvStockGrid.adapter = cellAdapter

            // Spacing 8dp antar sel
            val spacingInPixels = (8 * context.resources.displayMetrics.density).toInt()
            binding.rvStockGrid.addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(
                    outRect: Rect,
                    view: View,
                    parent: RecyclerView,
                    state: RecyclerView.State
                ) {
                    val pos = parent.getChildAdapterPosition(view)
                    if (pos != RecyclerView.NO_POSITION) {
                        val column = pos % 2
                        if (column == 0) {
                            outRect.right = spacingInPixels / 2
                        } else {
                            outRect.left = spacingInPixels / 2
                        }
                        if (pos >= 2) {
                            outRect.top = spacingInPixels
                        }
                    }
                }
            })
        }

        fun bind(items: List<StockItem>) {
            cellAdapter.submitList(items)
        }
    }
}

class StockCellAdapter : ListAdapter<StockItem, StockCellAdapter.StockCellViewHolder>(StockDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StockCellViewHolder {
        val binding = ItemStockCellBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StockCellViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StockCellViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class StockCellViewHolder(
        private val binding: ItemStockCellBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: StockItem) {
            binding.tvLabel.text = item.name
            binding.tvValue.text = WeightFormat.format(item.stockKg)
        }
    }

    object StockDiffCallback : DiffUtil.ItemCallback<StockItem>() {
        override fun areItemsTheSame(oldItem: StockItem, newItem: StockItem): Boolean =
            oldItem.wasteTypeId == newItem.wasteTypeId

        override fun areContentsTheSame(oldItem: StockItem, newItem: StockItem): Boolean =
            oldItem == newItem
    }
}

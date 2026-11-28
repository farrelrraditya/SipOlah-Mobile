package com.example.sipolahmobile.ui.feature.kumpul

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.sipolahmobile.data.local.model.DepositLine
import com.example.sipolahmobile.databinding.ItemNotaLineBinding
import com.example.sipolahmobile.util.RupiahFormat
import com.example.sipolahmobile.util.WeightFormat

class NotaLineAdapter : ListAdapter<DepositLine, NotaLineAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNotaLineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(private val binding: ItemNotaLineBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: DepositLine) {
            binding.tvWasteTypeName.text = item.wasteTypeName
            binding.tvWeightKg.text = WeightFormat.format(item.weightKg)
            binding.tvLineValue.text = RupiahFormat.format(item.lineValue)
        }
    }

    object DiffCallback : DiffUtil.ItemCallback<DepositLine>() {
        override fun areItemsTheSame(oldItem: DepositLine, newItem: DepositLine): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: DepositLine, newItem: DepositLine): Boolean = oldItem == newItem
    }
}

package com.example.sipolahmobile.ui.feature.kumpul

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.sipolahmobile.R
import com.example.sipolahmobile.data.local.model.DepositListItem
import com.example.sipolahmobile.databinding.ItemDepositBinding
import com.example.sipolahmobile.domain.model.DepositStatus
import com.example.sipolahmobile.util.DateFormatId
import com.example.sipolahmobile.util.RupiahFormat
import com.example.sipolahmobile.util.WeightFormat

class DepositAdapter(
    private val onPrimaryClick: (DepositListItem) -> Unit,
    private val onViewClick: (DepositListItem) -> Unit,
    private val onCancelClick: (DepositListItem) -> Unit
) : ListAdapter<DepositListItem, DepositAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemDepositBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val b = ItemDepositBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(b)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        val context = holder.itemView.context

        holder.binding.tvCode.text = item.code
        holder.binding.tvResident.text = item.residentName
        holder.binding.tvDate.text = DateFormatId.shortDate(item.queuedAt)

        when (item.status) {
            DepositStatus.MENUNGGU_PILAH -> {
                // Chip
                holder.binding.tvStatus.text = "Menunggu Pilah"
                holder.binding.tvStatus.setBackgroundResource(R.drawable.bg_chip_pilah)
                holder.binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.sip_primary))

                // Strip
                holder.binding.tvNotSorted.visibility = View.VISIBLE
                holder.binding.layoutWeightTotal.visibility = View.GONE

                // Buttons
                holder.binding.btnCancel.visibility = View.VISIBLE
                holder.binding.btnView.visibility = View.GONE
                holder.binding.btnPrimary.visibility = View.VISIBLE
                holder.binding.btnPrimary.text = "Lanjut Pilah"
            }
            DepositStatus.MENUNGGU_BAYAR -> {
                // Chip
                holder.binding.tvStatus.text = "Menunggu Bayar"
                holder.binding.tvStatus.setBackgroundResource(R.drawable.bg_chip_bayar)
                holder.binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.sip_warning_text))

                // Strip
                holder.binding.tvNotSorted.visibility = View.GONE
                holder.binding.layoutWeightTotal.visibility = View.VISIBLE
                holder.binding.tvWeight.text = WeightFormat.format(item.totalWeightKg)
                holder.binding.tvTotal.text = RupiahFormat.format(item.totalCost)

                // Buttons
                holder.binding.btnCancel.visibility = View.GONE
                holder.binding.btnView.visibility = View.VISIBLE
                holder.binding.btnView.text = "Lihat Nota"
                holder.binding.btnPrimary.visibility = View.VISIBLE
                holder.binding.btnPrimary.text = "Tandai Lunas"
            }
            DepositStatus.SELESAI -> {
                // Chip
                holder.binding.tvStatus.text = "Selesai"
                holder.binding.tvStatus.setBackgroundResource(R.drawable.bg_chip_selesai)
                holder.binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.sip_primary))

                // Strip
                holder.binding.tvNotSorted.visibility = View.GONE
                holder.binding.layoutWeightTotal.visibility = View.VISIBLE
                holder.binding.tvWeight.text = WeightFormat.format(item.totalWeightKg)
                holder.binding.tvTotal.text = RupiahFormat.format(item.totalCost)

                // Buttons
                holder.binding.btnCancel.visibility = View.GONE
                holder.binding.btnView.visibility = View.VISIBLE
                holder.binding.btnView.text = "Lihat Nota"
                holder.binding.btnPrimary.visibility = View.GONE
            }
        }

        holder.binding.btnPrimary.setOnClickListener { onPrimaryClick(item) }
        holder.binding.btnView.setOnClickListener { onViewClick(item) }
        holder.binding.btnCancel.setOnClickListener { onCancelClick(item) }
    }

    object DiffCallback : DiffUtil.ItemCallback<DepositListItem>() {
        override fun areItemsTheSame(oldItem: DepositListItem, newItem: DepositListItem) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: DepositListItem, newItem: DepositListItem) =
            oldItem == newItem
    }
}

package com.example.sipolahmobile.ui.feature.olah

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.sipolahmobile.R
import com.example.sipolahmobile.data.local.model.BatchListItem
import com.example.sipolahmobile.databinding.ItemBatchBinding
import com.example.sipolahmobile.domain.model.BatchStatus
import com.example.sipolahmobile.domain.model.ResultState
import com.example.sipolahmobile.util.RupiahFormat
import com.example.sipolahmobile.util.StockMath
import com.example.sipolahmobile.util.WeightFormat

enum class BatchAdapterMode {
    ACTIVE,
    HISTORY,
    RESULT
}

class BatchAdapter(
    var mode: BatchAdapterMode = BatchAdapterMode.ACTIVE,
    private val onFinishClick: (BatchListItem) -> Unit = {},
    private val onRecordResultClick: (BatchListItem) -> Unit = {},
    private val onPublishClick: (BatchListItem) -> Unit = {}
) : ListAdapter<BatchListItem, BatchAdapter.BatchViewHolder>(BatchDiffCallback) {

    fun setDisplayMode(newMode: BatchAdapterMode) {
        if (mode != newMode) {
            mode = newMode
            if (itemCount > 0) {
                notifyItemRangeChanged(0, itemCount)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BatchViewHolder {
        val binding = ItemBatchBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BatchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BatchViewHolder, position: Int) {
        holder.bind(getItem(position), mode, onFinishClick, onRecordResultClick, onPublishClick)
    }

    class BatchViewHolder(
        private val binding: ItemBatchBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            item: BatchListItem,
            mode: BatchAdapterMode,
            onFinishClick: (BatchListItem) -> Unit,
            onRecordResultClick: (BatchListItem) -> Unit,
            onPublishClick: (BatchListItem) -> Unit
        ) {
            val context = binding.root.context

            // 1. Data Utama
            binding.tvCode.text = item.code
            binding.tvType.text = item.typeName
            binding.tvPic.text = item.picName

            val roundedTotal = StockMath.round(item.totalMaterialKg)
            val totalKgStr = if (roundedTotal % 1.0 == 0.0) {
                roundedTotal.toLong().toString()
            } else {
                roundedTotal.toString()
            }
            binding.tvMaterial.text = context.getString(R.string.olah_format_n_kg_bahan, totalKgStr)

            // 2. Chip Status
            bindStatusChip(item)

            // 3. Konfigurasi Bagian Bawah Berdasarkan Mode
            when (mode) {
                BatchAdapterMode.ACTIVE -> {
                    binding.btnFinish.visibility = View.VISIBLE
                    binding.layoutStrip.visibility = View.GONE
                    binding.layoutResultStrip.visibility = View.GONE
                    binding.btnRecord.visibility = View.GONE
                    binding.btnPublish.visibility = View.GONE

                    binding.btnFinish.setOnClickListener { onFinishClick(item) }
                }
                BatchAdapterMode.HISTORY -> {
                    binding.btnFinish.visibility = View.GONE
                    binding.layoutStrip.visibility = View.VISIBLE
                    binding.layoutResultStrip.visibility = View.GONE
                    binding.btnRecord.visibility = View.GONE
                    binding.btnPublish.visibility = View.GONE

                    binding.tvStrip.text = when (item.resultState) {
                        ResultState.BELUM_DICATAT -> context.getString(R.string.olah_history_strip_belum_dicatat)
                        ResultState.DICATAT -> context.getString(R.string.olah_history_strip_dicatat)
                        ResultState.DIPUBLIKASIKAN -> context.getString(R.string.olah_history_strip_publikasi)
                    }
                }
                BatchAdapterMode.RESULT -> {
                    binding.btnFinish.visibility = View.GONE
                    binding.layoutStrip.visibility = View.GONE

                    when (item.resultState) {
                        ResultState.BELUM_DICATAT -> {
                            binding.layoutResultStrip.visibility = View.GONE
                            binding.btnRecord.visibility = View.VISIBLE
                            binding.btnPublish.visibility = View.GONE
                            binding.btnRecord.setOnClickListener { onRecordResultClick(item) }
                        }
                        ResultState.DICATAT -> {
                            binding.layoutResultStrip.visibility = View.VISIBLE
                            binding.tvResultWeight.text = WeightFormat.format(item.resultWeightKg ?: 0.0)
                            binding.tvResultValue.text = RupiahFormat.format(item.resultValue ?: 0L)

                            binding.btnRecord.visibility = View.GONE
                            binding.btnPublish.visibility = View.VISIBLE
                            binding.btnPublish.setOnClickListener { onPublishClick(item) }
                        }
                        ResultState.DIPUBLIKASIKAN -> {
                            binding.layoutResultStrip.visibility = View.VISIBLE
                            binding.tvResultWeight.text = WeightFormat.format(item.resultWeightKg ?: 0.0)
                            binding.tvResultValue.text = RupiahFormat.format(item.resultValue ?: 0L)

                            binding.btnRecord.visibility = View.GONE
                            binding.btnPublish.visibility = View.GONE
                        }
                    }
                }
            }
        }

        private fun bindStatusChip(item: BatchListItem) {
            val context = binding.root.context
            when {
                item.status == BatchStatus.DIOLAH -> {
                    binding.tvStatus.text = context.getString(R.string.olah_chip_diolah)
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_chip_diolah)
                    binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.sip_primary))
                }
                item.status == BatchStatus.SELESAI && item.resultState == ResultState.BELUM_DICATAT -> {
                    binding.tvStatus.text = context.getString(R.string.olah_chip_selesai)
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_chip_selesai)
                    binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.sip_primary))
                }
                item.status == BatchStatus.SELESAI && item.resultState == ResultState.DICATAT -> {
                    binding.tvStatus.text = context.getString(R.string.olah_chip_dicatat)
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_chip_dicatat)
                    binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.sip_primary))
                }
                item.resultState == ResultState.DIPUBLIKASIKAN -> {
                    binding.tvStatus.text = context.getString(R.string.olah_chip_publikasi)
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_chip_publikasi)
                    binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.sip_published_text))
                }
            }
        }
    }

    object BatchDiffCallback : DiffUtil.ItemCallback<BatchListItem>() {
        override fun areItemsTheSame(oldItem: BatchListItem, newItem: BatchListItem): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: BatchListItem, newItem: BatchListItem): Boolean =
            oldItem == newItem
    }
}

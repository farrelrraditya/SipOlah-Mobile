package com.example.sipolahmobile.ui.feature.kumpul

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sipolahmobile.R
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.databinding.DialogNotaDetailBinding
import com.example.sipolahmobile.domain.model.DepositStatus
import com.example.sipolahmobile.util.DateFormatId
import com.example.sipolahmobile.util.RupiahFormat
import kotlinx.coroutines.launch

class LihatNotaDialogFragment : DialogFragment() {

    private var _binding: DialogNotaDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var lineAdapter: NotaLineAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogNotaDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)

        lineAdapter = NotaLineAdapter()
        binding.rvLines.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLines.adapter = lineAdapter

        binding.btnClose.setOnClickListener { dismiss() }
        binding.btnCloseHeader.setOnClickListener { dismiss() }

        loadDetail()
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.let { window ->
            val displayMetrics = resources.displayMetrics
            val width = (displayMetrics.widthPixels * 0.90).toInt()
            val maxHeight = (displayMetrics.heightPixels * 0.80).toInt()
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    private fun loadDetail() {
        val depositId = arguments?.getLong(ARG_DEPOSIT_ID) ?: return
        val repo = (requireActivity().application as SipOlahApp).container.depositRepository

        lifecycleScope.launch {
            val detail = repo.getDepositDetail(depositId)
            if (detail != null) {
                val (header, lines) = detail

                // Header
                binding.tvNotaTitle.text = "Nota ${header.code}"
                binding.tvResidentName.text = header.residentName
                binding.tvDate.text = DateFormatId.shortDate(header.queuedAt)

                // Status Chip
                when (header.status) {
                    DepositStatus.MENUNGGU_PILAH -> {
                        binding.tvStatus.text = "Menunggu Pilah"
                        binding.tvStatus.setBackgroundResource(R.drawable.bg_chip_pilah)
                        binding.tvStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.sip_primary))
                        binding.layoutPaidAt.visibility = View.GONE
                    }
                    DepositStatus.MENUNGGU_BAYAR -> {
                        binding.tvStatus.text = "Menunggu Bayar"
                        binding.tvStatus.setBackgroundResource(R.drawable.bg_chip_bayar)
                        binding.tvStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.sip_warning_text))
                        binding.layoutPaidAt.visibility = View.GONE
                    }
                    DepositStatus.SELESAI -> {
                        binding.tvStatus.text = "Selesai"
                        binding.tvStatus.setBackgroundResource(R.drawable.bg_chip_selesai)
                        binding.tvStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.sip_primary))
                        if (header.paidAt != null) {
                            binding.layoutPaidAt.visibility = View.VISIBLE
                            binding.tvPaidAt.text = DateFormatId.shortDate(header.paidAt)
                        } else {
                            binding.layoutPaidAt.visibility = View.GONE
                        }
                    }
                }

                // Baris rincian sampah
                lineAdapter.submitList(lines)

                // Total Biaya
                binding.tvTotalCost.text = RupiahFormat.format(header.totalCost)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "LihatNotaDialogFragment"
        private const val ARG_DEPOSIT_ID = "arg_deposit_id"

        fun newInstance(depositId: Long): LihatNotaDialogFragment {
            return LihatNotaDialogFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_DEPOSIT_ID, depositId)
                }
            }
        }
    }
}

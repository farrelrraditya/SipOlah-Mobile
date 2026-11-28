package com.example.sipolahmobile.ui.feature.kumpul

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.example.sipolahmobile.R
import com.example.sipolahmobile.databinding.DialogMarkPaidBinding
import com.example.sipolahmobile.util.RupiahFormat

class TandaiLunasDialogFragment : DialogFragment() {

    private var _binding: DialogMarkPaidBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogMarkPaidBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val depositId = arguments?.getLong(ARG_DEPOSIT_ID) ?: return
        val code = arguments?.getString(ARG_CODE) ?: ""
        val residentName = arguments?.getString(ARG_RESIDENT_NAME) ?: ""
        val totalCost = arguments?.getLong(ARG_TOTAL_COST) ?: 0L

        binding.tvConfirmationMessage.text = "Konfirmasi pembayaran nota $code atas nama $residentName."
        binding.tvTotalBiaya.text = RupiahFormat.format(totalCost)

        binding.btnCloseHeader.setOnClickListener { dismiss() }
        binding.btnCancel.setOnClickListener { dismiss() }

        binding.btnConfirmPaid.setOnClickListener {
            binding.btnConfirmPaid.isEnabled = false
            dismiss()
            (activity as? KumpulActivity)?.onConfirmMarkPaid(depositId, code)
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.let { window ->
            val displayMetrics = resources.displayMetrics
            val width = (displayMetrics.widthPixels * 0.90).toInt()
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "TandaiLunasDialogFragment"
        private const val ARG_DEPOSIT_ID = "arg_deposit_id"
        private const val ARG_CODE = "arg_code"
        private const val ARG_RESIDENT_NAME = "arg_resident_name"
        private const val ARG_TOTAL_COST = "arg_total_cost"

        fun newInstance(
            depositId: Long,
            code: String,
            residentName: String,
            totalCost: Long
        ): TandaiLunasDialogFragment {
            return TandaiLunasDialogFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_DEPOSIT_ID, depositId)
                    putString(ARG_CODE, code)
                    putString(ARG_RESIDENT_NAME, residentName)
                    putLong(ARG_TOTAL_COST, totalCost)
                }
            }
        }
    }
}

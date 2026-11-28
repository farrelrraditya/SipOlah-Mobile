package com.example.sipolahmobile.ui.feature.antrian

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.example.sipolahmobile.R
import com.example.sipolahmobile.databinding.DialogQueueSavedBinding

class QueueSavedDialogFragment : DialogFragment() {

    private var _binding: DialogQueueSavedBinding? = null
    private val binding get() = _binding!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogQueueSavedBinding.inflate(LayoutInflater.from(context))

        val name = arguments?.getString(ARG_NAME) ?: ""
        val code = arguments?.getString(ARG_CODE) ?: ""
        val depositId = arguments?.getLong(ARG_DEPOSIT_ID) ?: -1L

        binding.tvMessage.text = getString(R.string.antrian_dialog_saved_message, name, code)

        binding.btnBackToKumpul.setOnClickListener {
            dismiss()
            (activity as? AntrianBaruActivity)?.onQueueDialogChoice(false, depositId, code)
        }

        binding.btnContinuePilah.setOnClickListener {
            dismiss()
            (activity as? AntrianBaruActivity)?.onQueueDialogChoice(true, depositId, code)
        }

        isCancelable = false

        return AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .setCancelable(false)
            .create().apply {
                setCanceledOnTouchOutside(false)
                window?.setBackgroundDrawableResource(android.R.color.transparent)
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "QueueSavedDialogFragment"
        private const val ARG_NAME = "arg_name"
        private const val ARG_CODE = "arg_code"
        private const val ARG_DEPOSIT_ID = "arg_deposit_id"

        fun newInstance(name: String, code: String, depositId: Long): QueueSavedDialogFragment {
            return QueueSavedDialogFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_NAME, name)
                    putString(ARG_CODE, code)
                    putLong(ARG_DEPOSIT_ID, depositId)
                }
            }
        }
    }
}

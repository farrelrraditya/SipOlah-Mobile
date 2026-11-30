package com.example.sipolahmobile.ui.feature.olah

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import com.example.sipolahmobile.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class OlahConfirmDialogFragment : DialogFragment() {

    companion object {
        const val TAG = "OlahConfirmDialogFragment"
        const val REQUEST_KEY_FINISH = "request_finish_batch"
        const val REQUEST_KEY_PUBLISH = "request_publish_batch"

        private const val ARG_REQUEST_KEY = "arg_request_key"
        private const val ARG_BATCH_ID = "arg_batch_id"
        private const val ARG_BATCH_CODE = "arg_batch_code"
        private const val ARG_TITLE = "arg_title"
        private const val ARG_MESSAGE = "arg_message"
        private const val ARG_POSITIVE = "arg_positive"
        private const val ARG_NEGATIVE = "arg_negative"

        const val RESULT_BATCH_ID = "result_batch_id"
        const val RESULT_BATCH_CODE = "result_batch_code"

        fun newInstance(
            requestKey: String,
            batchId: Long,
            batchCode: String,
            title: String,
            message: String,
            positiveText: String,
            negativeText: String
        ): OlahConfirmDialogFragment {
            return OlahConfirmDialogFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_REQUEST_KEY, requestKey)
                    putLong(ARG_BATCH_ID, batchId)
                    putString(ARG_BATCH_CODE, batchCode)
                    putString(ARG_TITLE, title)
                    putString(ARG_MESSAGE, message)
                    putString(ARG_POSITIVE, positiveText)
                    putString(ARG_NEGATIVE, negativeText)
                }
            }
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val args = requireArguments()
        val requestKey = args.getString(ARG_REQUEST_KEY).orEmpty()
        val batchId = args.getLong(ARG_BATCH_ID)
        val batchCode = args.getString(ARG_BATCH_CODE).orEmpty()
        val title = args.getString(ARG_TITLE).orEmpty()
        val message = args.getString(ARG_MESSAGE).orEmpty()
        val positiveText = args.getString(ARG_POSITIVE).orEmpty()
        val negativeText = args.getString(ARG_NEGATIVE).orEmpty()

        val dialog = MaterialAlertDialogBuilder(requireContext(), R.style.ThemeOverlay_SipOlah_Dialog)
            .setTitle(title)
            .setMessage(message)
            .setNegativeButton(negativeText) { _, _ -> dismiss() }
            .setPositiveButton(positiveText) { _, _ ->
                val result = Bundle().apply {
                    putLong(RESULT_BATCH_ID, batchId)
                    putString(RESULT_BATCH_CODE, batchCode)
                }
                setFragmentResult(requestKey, result)
            }
            .create()

        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE)
                ?.setTextColor(ContextCompat.getColor(requireContext(), R.color.sip_primary))
        }
        return dialog
    }
}

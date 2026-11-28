package com.example.sipolahmobile.ui.feature.kumpul

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.example.sipolahmobile.R

/**
 * Reusable confirmation dialog.
 */
class ConfirmDialogFragment(
    private val title: String? = null,
    private val message: String,
    private val positiveText: String? = null,
    private val negativeText: String? = null,
    private val onConfirm: () -> Unit
) : DialogFragment() {

    constructor(message: String, onConfirm: () -> Unit) : this(
        title = null,
        message = message,
        positiveText = null,
        negativeText = null,
        onConfirm = onConfirm
    )

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val t = title ?: getString(R.string.confirm)
        val pos = positiveText ?: getString(R.string.yes)
        val neg = negativeText ?: getString(R.string.no)
        return AlertDialog.Builder(requireContext())
            .setTitle(t)
            .setMessage(message)
            .setPositiveButton(pos) { _, _ ->
                onConfirm()
            }
            .setNegativeButton(neg) { _, _ -> dismiss() }
            .create()
    }

    companion object {
        const val TAG = "ConfirmDialogFragment"
    }
}

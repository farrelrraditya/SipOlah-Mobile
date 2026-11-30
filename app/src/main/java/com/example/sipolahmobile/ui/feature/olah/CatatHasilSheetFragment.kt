package com.example.sipolahmobile.ui.feature.olah

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.sipolahmobile.R
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.databinding.SheetRecordResultBinding
import com.example.sipolahmobile.util.RupiahTextWatcher
import com.example.sipolahmobile.util.ThreeDecimalInputFilter
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar

class CatatHasilSheetFragment : BottomSheetDialogFragment() {

    companion object {
        const val TAG = "CatatHasilSheetFragment"
        const val REQUEST_KEY = "request_record_result"
        const val RESULT_BATCH_CODE = "result_batch_code"
        const val RESULT_ALREADY_PROCESSED = "result_already_processed"

        private const val ARG_BATCH_ID = "arg_batch_id"
        private const val ARG_BATCH_CODE = "arg_batch_code"

        fun newInstance(batchId: Long, batchCode: String): CatatHasilSheetFragment {
            return CatatHasilSheetFragment().apply {
                arguments = bundleOf(
                    ARG_BATCH_ID to batchId,
                    ARG_BATCH_CODE to batchCode
                )
            }
        }
    }

    private var _binding: SheetRecordResultBinding? = null
    private val binding get() = _binding!!

    private val batchId: Long by lazy { requireArguments().getLong(ARG_BATCH_ID) }
    private val batchCode: String by lazy { requireArguments().getString(ARG_BATCH_CODE).orEmpty() }

    private val viewModel: CatatHasilViewModel by viewModels {
        val repo = (requireActivity().application as SipOlahApp).container.processingRepository
        object : AbstractSavedStateViewModelFactory(this, arguments) {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                key: String,
                modelClass: Class<T>,
                handle: SavedStateHandle
            ): T {
                return CatatHasilViewModel(repo, handle) as T
            }
        }
    }

    private var isUpdatingFromState = false

    override fun getTheme(): Int = R.style.ThemeOverlay_SipOlah_BottomSheet

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        return dialog
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.clearFlags(
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM
        )
        val sheet = dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        sheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.skipCollapsed = true
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = SheetRecordResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvTitle.text = getString(R.string.olah_catat_hasil_title, batchCode)
        binding.btnClose.setOnClickListener { dismiss() }

        binding.etWeight.filters = binding.etWeight.filters + ThreeDecimalInputFilter()
        binding.etValue.addTextChangedListener(RupiahTextWatcher(binding.etValue))

        binding.etWeight.doAfterTextChanged { editable ->
            if (!isUpdatingFromState) {
                viewModel.onWeightChanged(editable?.toString().orEmpty())
            }
        }
        binding.etWeight.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.onWeightFocusLost()
            }
        }

        binding.etValue.doAfterTextChanged { editable ->
            if (!isUpdatingFromState) {
                viewModel.onValueChanged(editable?.toString().orEmpty())
            }
        }
        binding.etValue.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                viewModel.onValueFocusLost()
            }
        }

        binding.btnSaveResult.setOnClickListener {
            viewModel.submit(batchId, batchCode)
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.weightText.observe(viewLifecycleOwner) { text ->
            if (binding.etWeight.text?.toString().orEmpty() != text) {
                isUpdatingFromState = true
                binding.etWeight.setText(text)
                binding.etWeight.setSelection(text.length)
                isUpdatingFromState = false
            }
        }

        viewModel.valueText.observe(viewLifecycleOwner) { text ->
            if (binding.etValue.text?.toString().orEmpty() != text) {
                isUpdatingFromState = true
                binding.etValue.setText(text)
                binding.etValue.setSelection(binding.etValue.text?.length ?: 0)
                isUpdatingFromState = false
            }
        }

        viewModel.weightErrorRes.observe(viewLifecycleOwner) { errRes ->
            binding.tilWeight.error = errRes?.let { getString(it) }
        }

        viewModel.valueErrorRes.observe(viewLifecycleOwner) { errRes ->
            binding.tilValue.error = errRes?.let { getString(it) }
        }

        viewModel.isSaving.observe(viewLifecycleOwner) { saving ->
            binding.btnSaveResult.isEnabled = !saving
            binding.btnSaveResult.text = if (saving) {
                ""
            } else {
                getString(R.string.olah_catat_hasil_submit)
            }
            binding.progressSaving.visibility = if (saving) View.VISIBLE else View.GONE
        }

        viewModel.uiEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { uiEvent ->
                when (uiEvent) {
                    is CatatHasilUiEvent.Success -> {
                        setFragmentResult(
                            REQUEST_KEY,
                            bundleOf(
                                RESULT_BATCH_CODE to uiEvent.batchCode,
                                RESULT_ALREADY_PROCESSED to false
                            )
                        )
                        dismiss()
                    }
                    is CatatHasilUiEvent.AlreadyProcessed -> {
                        setFragmentResult(
                            REQUEST_KEY,
                            bundleOf(
                                RESULT_BATCH_CODE to batchCode,
                                RESULT_ALREADY_PROCESSED to true
                            )
                        )
                        dismiss()
                    }
                    is CatatHasilUiEvent.ShowError -> {
                        Snackbar.make(binding.root, uiEvent.message, Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

package com.example.sipolahmobile.ui.feature.olah

import android.app.Dialog
import android.os.Bundle
import android.text.InputFilter
import android.text.Spanned
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ArrayAdapter
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.sipolahmobile.R
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.databinding.ItemBatchMaterialBinding
import com.example.sipolahmobile.databinding.SheetCreateBatchBinding
import com.example.sipolahmobile.util.WeightFormat
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar

class BuatBatchSheetFragment : BottomSheetDialogFragment() {

    companion object {
        const val TAG = "BuatBatchSheetFragment"
        const val REQUEST_KEY = "request_create_batch"
        const val RESULT_BATCH_CODE = "result_batch_code"
    }

    private var _binding: SheetCreateBatchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BuatBatchViewModel by viewModels {
        val repo = (requireActivity().application as SipOlahApp).container.processingRepository
        object : AbstractSavedStateViewModelFactory(this, arguments) {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                key: String,
                modelClass: Class<T>,
                handle: SavedStateHandle
            ): T {
                return BuatBatchViewModel(repo, handle) as T
            }
        }
    }

    private val materialRowBindings = mutableMapOf<Long, ItemBatchMaterialBinding>()
    private var renderedWasteTypeIds: List<Long> = emptyList()
    private var renderedTypeNames: List<String> = emptyList()
    private var renderedPicNames: List<String> = emptyList()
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
        _binding = SheetCreateBatchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnClose.setOnClickListener { dismiss() }
        binding.btnCreateBatch.setOnClickListener { viewModel.submit() }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            bindDropdowns(state)
            bindMaterialRows(state)

            binding.tvTotalWeight.text = WeightFormat.format(state.totalWeightKg)

            if (state.formError != null) {
                binding.tvFormError.text = state.formError
                binding.tvFormError.visibility = View.VISIBLE
            } else {
                binding.tvFormError.visibility = View.GONE
            }

            binding.btnCreateBatch.isEnabled = !state.isSaving && state.isSubmitEnabled
            binding.btnCreateBatch.text = if (state.isSaving) {
                ""
            } else {
                getString(R.string.olah_create_batch_submit)
            }
            binding.progressSaving.visibility = if (state.isSaving) View.VISIBLE else View.GONE
        }

        viewModel.uiEvent.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { uiEvent ->
                when (uiEvent) {
                    is CreateBatchUiEvent.Success -> {
                        setFragmentResult(
                            REQUEST_KEY,
                            bundleOf(RESULT_BATCH_CODE to uiEvent.batchCode)
                        )
                        dismiss()
                    }
                    is CreateBatchUiEvent.ShowError -> {
                        Snackbar.make(binding.root, uiEvent.message, Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun bindDropdowns(state: CreateBatchUiState) {
        val typeNames = state.processingTypes.map { it.name }
        if (typeNames != renderedTypeNames) {
            renderedTypeNames = typeNames
            val typeAdapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                typeNames
            )
            binding.actvType.setAdapter(typeAdapter)
        }
        binding.actvType.setOnItemClickListener { _, _, position, _ ->
            state.processingTypes.getOrNull(position)?.let { selected ->
                viewModel.selectProcessingType(selected.id)
            }
        }

        val selectedTypeName = state.processingTypes.firstOrNull { it.id == state.selectedTypeId }?.name.orEmpty()
        if (binding.actvType.text?.toString() != selectedTypeName) {
            binding.actvType.setText(selectedTypeName, false)
        }

        binding.tilType.error = state.typeError
        if (state.typeError == null) {
            binding.tilType.helperText = if (state.processingTypes.isEmpty()) {
                getString(R.string.olah_create_batch_helper_no_type)
            } else {
                null
            }
        }

        val picNames = state.pics.map { it.name }
        if (picNames != renderedPicNames) {
            renderedPicNames = picNames
            val picAdapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                picNames
            )
            binding.actvPic.setAdapter(picAdapter)
        }
        binding.actvPic.setOnItemClickListener { _, _, position, _ ->
            state.pics.getOrNull(position)?.let { selected ->
                viewModel.selectPic(selected.id)
            }
        }

        val selectedPicName = state.pics.firstOrNull { it.id == state.selectedPicId }?.name.orEmpty()
        if (binding.actvPic.text?.toString() != selectedPicName) {
            binding.actvPic.setText(selectedPicName, false)
        }

        binding.tilPic.error = state.picError
        if (state.picError == null) {
            binding.tilPic.helperText = if (state.pics.isEmpty()) {
                getString(R.string.olah_create_batch_helper_no_pic)
            } else {
                null
            }
        }
    }

    private fun bindMaterialRows(state: CreateBatchUiState) {
        val showMaterials = state.selectedTypeId != null && state.materialRows.isNotEmpty()
        binding.layoutMaterialsSection.visibility = if (showMaterials) View.VISIBLE else View.GONE

        val newIds = state.materialRows.map { it.wasteTypeId }
        if (newIds != renderedWasteTypeIds) {
            binding.containerMaterials.removeAllViews()
            materialRowBindings.clear()
            val inflater = LayoutInflater.from(requireContext())

            for (row in state.materialRows) {
                val rowBinding = ItemBatchMaterialBinding.inflate(
                    inflater,
                    binding.containerMaterials,
                    false
                )
                rowBinding.tvMaterialName.text = row.name
                rowBinding.etWeight.filters = rowBinding.etWeight.filters + ThreeDecimalInputFilter()
                isUpdatingFromState = true
                rowBinding.etWeight.setText(row.weightText)
                isUpdatingFromState = false
                rowBinding.etWeight.doAfterTextChanged { editable ->
                    if (!isUpdatingFromState) {
                        viewModel.onWeightChanged(row.wasteTypeId, editable?.toString().orEmpty())
                    }
                }
                materialRowBindings[row.wasteTypeId] = rowBinding
                binding.containerMaterials.addView(rowBinding.root)
            }
            renderedWasteTypeIds = newIds
        }

        for (row in state.materialRows) {
            val rowBinding = materialRowBindings[row.wasteTypeId] ?: continue
            rowBinding.tvMaterialStock.text = getString(
                R.string.olah_create_batch_stock_format,
                WeightFormat.format(row.stockKg)
            )
            rowBinding.tilWeight.error = row.error
            if (rowBinding.etWeight.text?.toString().orEmpty() != row.weightText) {
                isUpdatingFromState = true
                rowBinding.etWeight.setText(row.weightText)
                rowBinding.etWeight.setSelection(row.weightText.length)
                isUpdatingFromState = false
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        materialRowBindings.clear()
        renderedWasteTypeIds = emptyList()
        renderedTypeNames = emptyList()
        renderedPicNames = emptyList()
        _binding = null
    }

    private class ThreeDecimalInputFilter : InputFilter {
        private val pattern = Regex("^\\d*([.,]\\d{0,3})?$")

        override fun filter(
            source: CharSequence,
            start: Int,
            end: Int,
            dest: Spanned,
            dstart: Int,
            dend: Int
        ): CharSequence? {
            val result = StringBuilder(dest).replace(dstart, dend, source.subSequence(start, end).toString()).toString()
            return if (result.isEmpty() || pattern.matches(result)) null else ""
        }
    }
}

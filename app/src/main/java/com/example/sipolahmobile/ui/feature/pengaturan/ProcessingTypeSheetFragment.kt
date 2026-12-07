package com.example.sipolahmobile.ui.feature.pengaturan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.sipolahmobile.R
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.data.local.entity.ProcessingTypeEntity
import com.example.sipolahmobile.data.local.entity.WasteTypeEntity
import com.example.sipolahmobile.databinding.ItemProcessingTypeBinding
import com.example.sipolahmobile.databinding.SheetProcessingTypeBinding
import com.example.sipolahmobile.util.RupiahFormat
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ProcessingTypeSheetFragment : BottomSheetDialogFragment() {

    private var _binding: SheetProcessingTypeBinding? = null
    private val binding get() = _binding!!

    private var editingItem: ProcessingTypeEntity? = null
    private val checkBoxes = mutableMapOf<Long, CheckBox>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = SheetProcessingTypeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val masterRepo = (requireActivity().application as SipOlahApp).container.masterRepository
        binding.btnClose.setOnClickListener { dismiss() }

        val adapter = ProcessingTypeAdapter { item ->
            startEditMode(item, masterRepo)
        }

        binding.rvProcessingTypes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProcessingTypes.isNestedScrollingEnabled = false
        binding.rvProcessingTypes.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            masterRepo.syncWasteTypes()
            masterRepo.syncProcessingTypes()
        }
        viewLifecycleOwner.lifecycleScope.launch {
            masterRepo.getAllProcessingTypes().collectLatest { adapter.submitList(it) }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            masterRepo.getActiveWasteTypes().collectLatest { wasteTypes ->
                renderCompositionCheckboxes(wasteTypes)
            }
        }

        binding.btnCancelEdit.setOnClickListener {
            resetForm()
        }

        binding.btnSubmitProc.setOnClickListener {
            val name = binding.etProcName.text?.toString()?.trim().orEmpty()
            val value = binding.etProcValue.text?.toString()?.trim()?.toLongOrNull() ?: 0L
            val desc = binding.etProcDesc.text?.toString()?.trim().orEmpty()
            val unit = selectedUnit()
            val selectedIds = checkBoxes.filterValues { it.isChecked }.keys.toList()

            binding.tvProcError.visibility = View.GONE

            val currentEdit = editingItem
            if (currentEdit == null && name.isEmpty()) {
                showError(getString(R.string.pengaturan_proc_err_name))
                return@setOnClickListener
            }
            if (value <= 0L) {
                showError(getString(R.string.pengaturan_proc_err_value))
                return@setOnClickListener
            }
            if (selectedIds.isEmpty()) {
                showError(getString(R.string.pengaturan_proc_err_comp))
                return@setOnClickListener
            }

            binding.btnSubmitProc.isEnabled = false
            viewLifecycleOwner.lifecycleScope.launch {
                if (currentEdit != null) {
                    val res = masterRepo.updateProcessingType(
                        id = currentEdit.id,
                        unit = unit,
                        value = value,
                        desc = desc,
                        ingredientIds = selectedIds
                    )
                    if (res.isSuccess) {
                        Snackbar.make(
                            requireActivity().findViewById(android.R.id.content),
                            getString(R.string.pengaturan_proc_updated),
                            Snackbar.LENGTH_SHORT
                        ).show()
                        resetForm()
                    } else {
                        showError(res.exceptionOrNull()?.message ?: "Gagal memperbarui jenis olahan")
                    }
                } else {
                    val res = masterRepo.addProcessingType(
                        name = name,
                        unit = unit,
                        value = value,
                        desc = desc,
                        ingredientIds = selectedIds
                    )
                    if (res.isSuccess) {
                        Snackbar.make(
                            requireActivity().findViewById(android.R.id.content),
                            getString(R.string.pengaturan_proc_added),
                            Snackbar.LENGTH_SHORT
                        ).show()
                        resetForm()
                    } else {
                        showError(res.exceptionOrNull()?.message ?: getString(R.string.pengaturan_proc_err_name))
                    }
                }
                binding.btnSubmitProc.isEnabled = true
            }
        }
    }

    private fun renderCompositionCheckboxes(wasteTypes: List<WasteTypeEntity>) {
        val prevChecked = checkBoxes.filterValues { it.isChecked }.keys
        binding.containerCompositions.removeAllViews()
        checkBoxes.clear()
        wasteTypes.forEach { wt ->
            val cb = CheckBox(requireContext()).apply {
                text = wt.name
                isChecked = wt.id in prevChecked
            }
            checkBoxes[wt.id] = cb
            binding.containerCompositions.addView(cb)
        }
    }

    private fun startEditMode(
        item: ProcessingTypeEntity,
        masterRepo: com.example.sipolahmobile.data.repository.MasterRepository
    ) {
        editingItem = item
        binding.tvFormTitle.text = getString(R.string.pengaturan_proc_edit_title, item.name)
        binding.etProcName.setText(item.name)
        binding.etProcName.isEnabled = false
        binding.etProcValue.setText(item.valuePerUnit.toString())
        binding.etProcDesc.setText(item.description)
        when (item.unit) {
            "buah" -> binding.chipGroupUnit.check(R.id.chipUnitBuah)
            "liter" -> binding.chipGroupUnit.check(R.id.chipUnitLiter)
            else -> binding.chipGroupUnit.check(R.id.chipUnitKg)
        }
        binding.btnSubmitProc.setText(R.string.pengaturan_proc_btn_save)
        binding.btnCancelEdit.visibility = View.VISIBLE
        binding.tvProcError.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            val compIds = masterRepo.getCompositionIds(item.id).toSet()
            checkBoxes.forEach { (id, cb) ->
                cb.isChecked = id in compIds
            }
        }
    }

    private fun selectedUnit(): String = when (binding.chipGroupUnit.checkedChipId) {
        R.id.chipUnitBuah -> getString(R.string.pengaturan_proc_unit_buah)
        R.id.chipUnitLiter -> getString(R.string.pengaturan_proc_unit_liter)
        else -> getString(R.string.pengaturan_proc_unit_kg)
    }

    private fun showError(msg: String) {
        binding.tvProcError.text = msg
        binding.tvProcError.visibility = View.VISIBLE
        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
    }

    private fun resetForm() {
        editingItem = null
        binding.tvFormTitle.setText(R.string.pengaturan_proc_add_title)
        binding.etProcName.isEnabled = true
        binding.etProcName.text?.clear()
        binding.etProcValue.text?.clear()
        binding.etProcDesc.text?.clear()
        binding.chipGroupUnit.check(R.id.chipUnitKg)
        checkBoxes.values.forEach { it.isChecked = false }
        binding.btnSubmitProc.setText(R.string.pengaturan_proc_btn_add)
        binding.btnCancelEdit.visibility = View.GONE
        binding.tvProcError.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class ProcessingTypeAdapter(private val onEditClick: (ProcessingTypeEntity) -> Unit) :
        ListAdapter<ProcessingTypeEntity, ProcessingTypeAdapter.ViewHolder>(DiffCallback) {

        class ViewHolder(val binding: ItemProcessingTypeBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemProcessingTypeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = getItem(position)
            holder.binding.tvProcName.text = item.name
            holder.binding.tvProcValue.text = "${RupiahFormat.format(item.valuePerUnit)} / ${item.unit}"
            if (item.description.isNotBlank()) {
                holder.binding.tvProcDesc.text = item.description
                holder.binding.tvProcDesc.visibility = View.VISIBLE
            } else {
                holder.binding.tvProcDesc.visibility = View.GONE
            }
            holder.binding.btnEditProc.setOnClickListener { onEditClick(item) }
        }

        object DiffCallback : DiffUtil.ItemCallback<ProcessingTypeEntity>() {
            override fun areItemsTheSame(oldItem: ProcessingTypeEntity, newItem: ProcessingTypeEntity) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: ProcessingTypeEntity, newItem: ProcessingTypeEntity) =
                oldItem == newItem
        }
    }
}

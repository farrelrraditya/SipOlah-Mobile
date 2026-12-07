package com.example.sipolahmobile.ui.feature.pengaturan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.data.local.entity.WasteTypeEntity
import com.example.sipolahmobile.databinding.ItemWasteTypeBinding
import com.example.sipolahmobile.databinding.SheetWasteTypeBinding
import com.example.sipolahmobile.util.RupiahFormat
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class WasteTypeSheetFragment : BottomSheetDialogFragment() {

    private var _binding: SheetWasteTypeBinding? = null
    private val binding get() = _binding!!

    private var editingItem: WasteTypeEntity? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = SheetWasteTypeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val masterRepo = (requireActivity().application as SipOlahApp).container.masterRepository
        binding.btnClose.setOnClickListener { dismiss() }
        val adapter = WasteTypeAdapter { item ->
            editingItem = item
            binding.tvFormTitle.text = "Edit Tarif ${item.name}"
            binding.etWasteName.setText(item.name)
            binding.etWasteName.isEnabled = false
            binding.etWasteTariff.setText(item.tariffPerUnit.toString())
            binding.btnSubmitWaste.text = "Simpan Tarif"
        }

        binding.rvWasteTypes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvWasteTypes.isNestedScrollingEnabled = false
        binding.rvWasteTypes.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            masterRepo.syncWasteTypes()
        }
        viewLifecycleOwner.lifecycleScope.launch {
            masterRepo.getActiveWasteTypes().collectLatest { adapter.submitList(it) }
        }

        binding.btnSubmitWaste.setOnClickListener {
            val name = binding.etWasteName.text?.toString()?.trim().orEmpty()
            val tariffStr = binding.etWasteTariff.text?.toString()?.trim().orEmpty()
            val tariff = tariffStr.toLongOrNull() ?: 0L

            binding.tvWasteError.visibility = View.GONE

            if (tariff <= 0L) {
                binding.tvWasteError.text = "Tarif harus lebih dari 0"
                binding.tvWasteError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            val currentEdit = editingItem
            if (currentEdit == null && name.isEmpty()) {
                binding.tvWasteError.text = "Nama jenis sampah wajib diisi"
                binding.tvWasteError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            binding.btnSubmitWaste.isEnabled = false
            viewLifecycleOwner.lifecycleScope.launch {
                if (currentEdit != null) {
                    val res = masterRepo.updateTariff(currentEdit.id, tariff)
                    if (res.isSuccess) {
                        Snackbar.make(requireActivity().findViewById(android.R.id.content), "Tarif diperbarui", Snackbar.LENGTH_SHORT).show()
                        resetForm()
                    } else {
                        val msg = res.exceptionOrNull()?.message ?: "Gagal memperbarui tarif"
                        binding.tvWasteError.text = msg
                        binding.tvWasteError.visibility = View.VISIBLE
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                    }
                } else {
                    val res = masterRepo.addWasteType(name, "kg", tariff)
                    if (res.isSuccess) {
                        Snackbar.make(requireActivity().findViewById(android.R.id.content), "Jenis sampah ditambahkan", Snackbar.LENGTH_SHORT).show()
                        resetForm()
                    } else {
                        val msg = res.exceptionOrNull()?.message ?: "Gagal"
                        binding.tvWasteError.text = msg
                        binding.tvWasteError.visibility = View.VISIBLE
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                    }
                }
                binding.btnSubmitWaste.isEnabled = true
            }
        }
    }

    private fun resetForm() {
        editingItem = null
        binding.tvFormTitle.text = "Tambah Jenis Baru"
        binding.etWasteName.isEnabled = true
        binding.etWasteName.text?.clear()
        binding.etWasteTariff.text?.clear()
        binding.btnSubmitWaste.text = "Tambah Jenis"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class WasteTypeAdapter(private val onEditClick: (WasteTypeEntity) -> Unit) :
        ListAdapter<WasteTypeEntity, WasteTypeAdapter.ViewHolder>(DiffCallback) {

        class ViewHolder(val binding: ItemWasteTypeBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemWasteTypeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = getItem(position)
            holder.binding.tvWasteName.text = item.name
            holder.binding.tvWasteTariff.text = "${RupiahFormat.format(item.tariffPerUnit)} / ${item.unit}"
            holder.binding.btnEditTariff.setOnClickListener { onEditClick(item) }
        }

        object DiffCallback : DiffUtil.ItemCallback<WasteTypeEntity>() {
            override fun areItemsTheSame(oldItem: WasteTypeEntity, newItem: WasteTypeEntity) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: WasteTypeEntity, newItem: WasteTypeEntity) = oldItem == newItem
        }
    }
}

package com.example.sipolahmobile.ui.feature.pengaturan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.data.local.entity.PicEntity
import com.example.sipolahmobile.databinding.DialogPicBinding
import com.example.sipolahmobile.databinding.ItemPicBinding
import com.example.sipolahmobile.util.WhatsappValidator
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PicDialogFragment : DialogFragment() {

    private var _binding: DialogPicBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogPicBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        binding.btnClose.setOnClickListener { dismiss() }

        val masterRepo = (requireActivity().application as SipOlahApp).container.masterRepository
        val adapter = PicAdapter()
        binding.rvPic.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPic.isNestedScrollingEnabled = false
        binding.rvPic.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            masterRepo.syncPic()
        }
        viewLifecycleOwner.lifecycleScope.launch {
            masterRepo.getAllPic().collectLatest { adapter.submitList(it) }
        }

        binding.btnAddPic.setOnClickListener {
            val name = binding.etPicName.text?.toString()?.trim().orEmpty()
            val phone = binding.etPicWhatsapp.text?.toString()?.trim().orEmpty()

            binding.tvPicError.visibility = View.GONE

            if (name.isEmpty()) {
                binding.tvPicError.text = "Nama PIC wajib diisi"
                binding.tvPicError.visibility = View.VISIBLE
                return@setOnClickListener
            }
            if (phone.isEmpty()) {
                binding.tvPicError.text = "Nomor WhatsApp wajib diisi"
                binding.tvPicError.visibility = View.VISIBLE
                return@setOnClickListener
            }
            if (!WhatsappValidator.isValid(phone)) {
                binding.tvPicError.text = "Format nomor WhatsApp tidak valid"
                binding.tvPicError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            val norm = WhatsappValidator.normalize(phone)
            binding.btnAddPic.isEnabled = false

            lifecycleScope.launch {
                val res = masterRepo.addPic(name, norm)
                if (res.isSuccess) {
                    binding.etPicName.text?.clear()
                    binding.etPicWhatsapp.text?.clear()
                    Snackbar.make(requireActivity().findViewById(android.R.id.content), "PIC ditambahkan", Snackbar.LENGTH_SHORT).show()
                } else {
                    val msg = res.exceptionOrNull()?.message ?: "Gagal menambah PIC"
                    binding.tvPicError.text = msg
                    binding.tvPicError.visibility = View.VISIBLE
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                }
                binding.btnAddPic.isEnabled = true
            }
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.let { window ->
            val width = (resources.displayMetrics.widthPixels * 0.90).toInt()
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class PicAdapter : ListAdapter<PicEntity, PicAdapter.ViewHolder>(DiffCallback) {
        class ViewHolder(val binding: ItemPicBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemPicBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = getItem(position)
            holder.binding.tvPicName.text = item.name
            holder.binding.tvPicPhone.text = WhatsappValidator.formatDisplay(item.whatsapp)
        }

        object DiffCallback : DiffUtil.ItemCallback<PicEntity>() {
            override fun areItemsTheSame(oldItem: PicEntity, newItem: PicEntity) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: PicEntity, newItem: PicEntity) = oldItem == newItem
        }
    }
}

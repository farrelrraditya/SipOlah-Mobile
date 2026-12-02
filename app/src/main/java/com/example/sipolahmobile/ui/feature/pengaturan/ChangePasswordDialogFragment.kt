package com.example.sipolahmobile.ui.feature.pengaturan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.databinding.DialogChangePasswordBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class ChangePasswordDialogFragment : DialogFragment() {

    private var _binding: DialogChangePasswordBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogChangePasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)

        binding.btnClose.setOnClickListener { dismiss() }

        binding.btnSave.setOnClickListener {
            val oldPass = binding.etOldPass.text?.toString().orEmpty()
            val newPass = binding.etNewPass.text?.toString().orEmpty()
            val confirmPass = binding.etConfirmPass.text?.toString().orEmpty()

            binding.tvErrorOldPass.visibility = View.GONE
            binding.tvErrorNewPass.visibility = View.GONE
            binding.tvErrorConfirmPass.visibility = View.GONE

            if (oldPass.isEmpty()) {
                binding.tvErrorOldPass.text = "Password lama wajib diisi"
                binding.tvErrorOldPass.visibility = View.VISIBLE
                return@setOnClickListener
            }
            if (newPass.length < 6) {
                binding.tvErrorNewPass.text = "Password baru minimal 6 karakter"
                binding.tvErrorNewPass.visibility = View.VISIBLE
                return@setOnClickListener
            }
            if (newPass == oldPass) {
                binding.tvErrorNewPass.text = "Password baru harus berbeda"
                binding.tvErrorNewPass.visibility = View.VISIBLE
                return@setOnClickListener
            }
            if (newPass != confirmPass) {
                binding.tvErrorConfirmPass.text = "Konfirmasi password tidak cocok"
                binding.tvErrorConfirmPass.visibility = View.VISIBLE
                return@setOnClickListener
            }

            val authRepo = (requireActivity().application as SipOlahApp).container.authRepository
            binding.btnSave.isEnabled = false

            lifecycleScope.launch {
                val result = authRepo.changePassword(oldPass, newPass)
                if (result.isSuccess) {
                    dismiss()
                    Snackbar.make(requireActivity().findViewById(android.R.id.content), "Password berhasil diubah", Snackbar.LENGTH_SHORT).show()
                } else {
                    binding.tvErrorOldPass.text = result.exceptionOrNull()?.message ?: "Password lama salah"
                    binding.tvErrorOldPass.visibility = View.VISIBLE
                    binding.btnSave.isEnabled = true
                }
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
}
